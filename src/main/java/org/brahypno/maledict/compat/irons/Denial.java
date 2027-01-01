package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.changelib.HealthHelper.LedgerHealth;
import org.brahypno.maledict.common.effect.AbandonBody;
import org.brahypno.maledict.common.effect.StoppedProjectile;
import org.brahypno.maledict.common.erosion.Erosion;

import java.util.*;

public final class Denial {
    // Keep the domain usable without resolving Iron 3.15's IMagicSummon.
    interface BoundAlly {
        Entity getSummoner();
    }

    private static final UUID PENALTY = UUID.fromString("fc70d282-a76e-4ee8-a2ce-32b29b6f895d");
    private static final Map<UUID, Field> FIELDS = new HashMap<>();
    private static final Set<Entity> FROZEN = new HashSet<>();
    private static final Map<Mob, List<AttributeInstance>> WEAK = new HashMap<>();
    private static final Set<Mob> HASTED = new HashSet<>();
    private static List<Attribute> defenses;

    private record Field(ServerPlayer owner, ServerLevel world, Vec3 center, int radius, long end, int duration) {
        boolean contains(Entity e) {
            return e.level() == world && e.distanceToSqr(center) <= radius * radius;
        }

        boolean enemy(Entity e) {
            return e instanceof Mob mob && mob.isAlive() && !mob.isAlliedTo(owner) && !owner.isAlliedTo(mob)
                    && !(mob instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID()))
                    && (mob instanceof Enemy || mob.getTarget() == owner || boss(mob));
        }

        void sync(int left) {
            CrownPackets.domain(owner, center, radius, left);
        }
    }

    static void open(ServerPlayer p, int radius, int duration) {
        var field = new Field(p, p.serverLevel(), p.position(), radius, p.level().getGameTime() + duration, duration);
        FIELDS.put(p.getUUID(), field);
        field.sync(duration);
        field.world.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, .7f, .55f);
    }

    public static boolean inside(UUID owner, Entity target) {
        var f = FIELDS.get(owner);
        return f != null && f.contains(target);
    }

    static boolean hasted(Mob mob) { return HASTED.contains(mob); }

    private static boolean boss(Mob mob) {
        return mob.getType().is(Tags.EntityTypes.BOSSES) || mob instanceof LedgerHealth.Owner;
    }

    @SubscribeEvent
    public static void cast(SpellPreCastEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && AbandonBody.active(p)
                && (!inside(p.getUUID(), p) || !Transcendence.ID.equals(event.getSchoolType().getId())))
            event.setCanceled(true);
    }

    private static List<AttributeInstance> suppress(Mob mob) {
        if (defenses == null) {
            defenses = new ArrayList<>(List.of(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, AttributeRegistry.SPELL_RESIST.get()));
            ForgeRegistries.ATTRIBUTES.getEntries().forEach(entry -> {
                if (entry.getKey().location().getPath().endsWith("_magic_resist")) defenses.add(entry.getValue());
            });
        }
        List<AttributeInstance> changed = new ArrayList<>();
        for (var attr : defenses) {
            var instance = mob.getAttribute(attr);
            if (instance == null) continue;
            // Iron's resistance attributes are centered at 1. Preserve vulnerabilities.
            double value = instance.getValue();
            double neutral = attr == Attributes.ARMOR || attr == Attributes.ARMOR_TOUGHNESS ? 0 : 1;
            if (neutral > 0 && value <= neutral) continue;
            double penalty = neutral == 0 ? -.75 : -.75 * (value - neutral) / value;
            instance.addTransientModifier(new AttributeModifier(PENALTY, "Denial of Creation", penalty,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
            changed.add(instance);
        }
        return changed;
    }

    private static void release(Entity e) {
        if (e instanceof Mob mob) {
            HASTED.remove(mob);
            var changed = WEAK.remove(mob);
            if (changed != null) changed.forEach(a -> a.removeModifier(PENALTY));
        }
        thaw(e);
    }

    private static void thaw(Entity e) {
        if (!FROZEN.remove(e)) return;
        if (e instanceof Projectile shot) StoppedProjectile.resume(shot);
        CrownPackets.freeze(e, false);
    }

    @SubscribeEvent
    public static void leave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        var e = event.getEntity();
        release(e);
        if (e instanceof ServerPlayer) {
            Field field = FIELDS.remove(e.getUUID());
            if (field != null) field.sync(0);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        FIELDS.clear();
        FROZEN.clear();
        WEAK.clear();
        HASTED.clear();
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player && FROZEN.contains(event.getTarget()))
            CrownPackets.freeze(player, event.getTarget());
    }

    @SubscribeEvent
    public static void living(LivingEvent.LivingTickEvent event) {
        var mob = event.getEntity();
        if (mob.level().isClientSide || FROZEN.isEmpty() || !FROZEN.contains(mob) || !mob.isAlive()) return;
        // Keep damage cooldowns and status effects ticking without navigation, AI or travel.
        event.setCanceled(true);
        mob.baseTick();
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.level instanceof ServerLevel world)) return;
        if (FIELDS.isEmpty() && WEAK.isEmpty() && FROZEN.isEmpty() && HASTED.isEmpty()) return;
        Set<Entity> stopped = new HashSet<>();
        Set<Mob> weakened = new HashSet<>();
        HASTED.removeIf(m -> m.level() == world);
        for (var it = FIELDS.values().iterator(); it.hasNext();) {
            Field f = it.next();
            if (f.world != world) continue;
            int left = (int)(f.end - world.getGameTime());
            if (left <= 0 || !f.owner.isAlive() || f.owner.level() != world) {
                it.remove();
                f.sync(0);
                for (int i = 0; i < 24; i++) {
                    double angle = Math.PI * i / 12;
                    world.sendParticles(ParticleTypes.END_ROD, f.center.x + f.radius * Math.cos(angle),
                            f.center.y + .5, f.center.z + f.radius * Math.sin(angle), 4, .22, .6, .22, .065);
                }
                world.playSound(null, f.center.x, f.center.y, f.center.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1, .55f);
                continue;
            }
            if (left % 20 == 0) f.sync(left);
            var targets = new ArrayList<Mob>();
            var shots = new ArrayList<Projectile>();
            for (var e : world.getEntities(f.owner, new AABB(f.center, f.center).inflate(f.radius), f::contains)) {
                if (e instanceof Mob m && m instanceof BoundAlly summon && summon.getSummoner() == f.owner) {
                    HASTED.add(m);
                } else if (e instanceof Mob m && f.enemy(m)) {
                    targets.add(m);
                    weakened.add(m);
                    WEAK.computeIfAbsent(m, Denial::suppress);
                    if (m.isBlocking()) m.stopUsingItem();
                    if (!boss(m) || left > f.duration / 2) stopped.add(m);
                } else if (e instanceof Projectile p && f.enemy(p.getOwner()) && (p.canUpdate() || FROZEN.contains(p))) {
                    shots.add(p);
                    stopped.add(p);
                }
            }
            Erosion.domain(f.owner, targets);
            if (left % 10 == 0) {
                for (var summon : List.copyOf(HASTED)) {
                    if (((BoundAlly)summon).getSummoner() != f.owner) continue;
                    for (var shot : shots) {
                        if (!shot.isRemoved() && summon.distanceToSqr(shot) < 9 && summon.hasLineOfSight(shot)) {
                            summon.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                            world.sendParticles(ParticleTypes.END_ROD, shot.getX(), shot.getY(), shot.getZ(), 8, .15, .15, .15, .04);
                            shot.discard();
                            break;
                        }
                    }
                }
            }
        }
        for (var mob : List.copyOf(WEAK.keySet()))
            if (mob.level() == world && !weakened.contains(mob)) release(mob);
        for (var e : List.copyOf(FROZEN))
            if (e.level() == world && !stopped.contains(e)) thaw(e);
        for (var e : stopped) {
            if (e.isRemoved() || !FROZEN.add(e)) continue;
            if (e instanceof Projectile shot) StoppedProjectile.pause(shot);
            CrownPackets.freeze(e, true);
        }
    }
}
