package org.brahypno.maledict.compat.irons;

import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.core.handlers.SoulWardHandler;
import com.sammy.malum.registry.common.AttributeRegistry;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import io.redspace.ironsspellbooks.network.SyncManaPacket;
import io.redspace.ironsspellbooks.setup.PacketDistributor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.eventbus.api.*;
import org.brahypno.maledict.common.item.curio.priestess.SoulEchoEntity;

import java.util.*;

final class Manifestation {
    static final int ARCANE = 0, SACRED = 1, WICKED = 2, ELDRITCH = 3,
            AERIAL = 4, EARTHEN = 5, AQUEOUS = 6, INFERNAL = 7;
    private static final Map<ServerPlayer, Manifestation> ACTIVE = new HashMap<>();
    private static final SoundEvent[] SOUNDS = {SoundEvents.AMETHYST_BLOCK_RESONATE, SoundEvents.BELL_RESONATE,
            SoundEvents.SOUL_ESCAPE, SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundEvents.PHANTOM_FLAP,
            SoundEvents.DEEPSLATE_BREAK, SoundEvents.PLAYER_SPLASH, SoundEvents.FIRECHARGE_USE};

    private final ServerPlayer player;
    private final int selected, prime;
    private int live, ticks, earth = 2, hoverTicks = 60;
    private boolean jump, fallingGuard = true, casting, secondary, repeated;
    private Mirage image;
    private int decoyTime, recover, sanctuary, rampart;
    private float share;
    private final Set<UUID> pursuit = new HashSet<>(), sheltered = new HashSet<>();
    private Vec3 sanctuaryCenter, rampartCenter;
    private final Map<String, Adaptation> water = new HashMap<>();
    private final Map<String, Cast> spells = new HashMap<>();
    private final Map<Entity, Cast> projectiles = new WeakHashMap<>();
    private Cast latest;
    private final List<Runnable> pending = new ArrayList<>();
    private LivingEntity melee, focus;
    private int attackTick, arcaneTime;
    private Cast empowered;
    private final CrownRules.Power power;
    private final CrownRules.Surge surge;
    private record Cast(String id, int cost) {}
    private static final class Adaptation { int ticks = 160, hits; }

    private Manifestation(ServerPlayer p, int level, CrownRules.Power power) {
        player = p;
        var c = CrownChoice.get(p);
        prime = level >= 8 ? c.prime() : -1;
        live = selected = c.mask(level);
        this.power = power;
        ticks = power.duration();
        share = power.decoyBlock();
        surge = new CrownRules.Surge(power);
    }

    static void begin(ServerPlayer p, int level, CrownRules.Power power) {
        clear(p);
        var state = new Manifestation(p, level, power);
        ACTIVE.put(p, state);
        state.visual(8, p.position(), p.position());
        state.sound(SoundEvents.BEACON_ACTIVATE, .75f);
        state.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.35f);
    }

    private boolean has(int i) { return ticks > 0 && (live & 1 << i) != 0; }
    private void spend(int i) { live &= ~(1 << i); }
    private void visual(int kind, Vec3 from, Vec3 to) {
        new CrownPackets.Visual(player.getId(), selected, live, prime, ticks, kind, from, to).send(player);
    }
    private void sound(SoundEvent sound, float pitch) {
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, .85f, pitch);
    }
    private void trigger(int i, Vec3 to) {
        visual(i, player.getBoundingBox().getCenter(), to);
        sound(SOUNDS[i], prime == i ? .82f : 1.14f);
    }

    private static void clear(ServerPlayer p) {
        var old = ACTIVE.remove(p);
        if (old != null) {
            if (old.image != null) old.image.dissolve();
            old.ticks = 0;
            old.visual(-1, p.position(), p.position());
        }
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) CrownPackets.sync(p);
    }
    @SubscribeEvent public static void leave(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) clear(p);
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) clear(p);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        var state = ACTIVE.get(p);
        if (state != null && (!p.isAlive() || state.update())) clear(p);
    }
    static void hover(ServerPlayer p, boolean held) {
        var state = ACTIVE.get(p);
        if (state != null && state.prime == AERIAL) state.jump = held;
    }

    private boolean update() {
        if (!pending.isEmpty()) {
            var actions = List.copyOf(pending);
            pending.clear();
            actions.forEach(Runnable::run);
        }
        if (recover > 0 && --recover == 0) {
            var ward = MalumPlayerDataCapability.getCapability(player).soulWardHandler;
            double cap = player.getAttributeValue(AttributeRegistry.SOUL_WARD_CAP.get());
            if (ward.soulWard < cap) {
                ward.soulWard = Math.min(cap, ward.soulWard + 1);
                MalumPlayerDataCapability.syncTrackingAndSelf(player);
            }
        }
        if (arcaneTime > 0 && (--arcaneTime == 0 || !focus.isAlive())) closeArcane();
        if (sanctuary > 0) {
            sanctuary--;
            for (var ally : player.serverLevel().players()) {
                if (sheltered.size() >= 3) break;
                if ((ally == player || player.isAlliedTo(ally)) && ally.distanceToSqr(sanctuaryCenter) <= 9
                        && sheltered.add(ally.getUUID()) && ally.getAbsorptionAmount() < 2 && !ally.hasEffect(MobEffects.ABSORPTION)) {
                    ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, sanctuary + 1, 0, false, false));
                    ally.setAbsorptionAmount(2);
                }
            }
        }
        if (rampart > 0) rampart--;
        if (ticks > 0) {
            var magic = MagicData.getPlayerMagicData(player);
            boolean channel = magic.isCasting() && (magic.getCastType() == CastType.LONG || magic.getCastType() == CastType.CONTINUOUS)
                    && !EightfoldSpell.ID.toString().equals(magic.getCastingSpellId());
            if (decoyTime > 0) decoyTime--;
            if (channel && !casting && has(ELDRITCH)) distract();
            casting = channel;
            if (channel && prime == AERIAL && jump && hoverTicks > 0 && !player.onGround()
                    && !player.isPassenger() && !player.isFallFlying() && !player.getAbilities().flying
                    && !player.isInWaterOrBubble() && player.getDeltaMovement().y <= 0) {
                if (hoverTicks-- == 60) trigger(AERIAL, player.position());
                player.setDeltaMovement(player.getDeltaMovement().multiply(1, 0, 1));
                player.fallDistance = 0;
                player.hurtMarked = true;
            }
            if (has(AQUEOUS)) {
                water.values().forEach(a -> a.ticks--);
                if (water.size() == (prime == AQUEOUS ? 2 : 1)
                        && water.values().stream().allMatch(a -> a.hits >= 2 || a.ticks <= 0)) spend(AQUEOUS);
            }
            boolean paused = Denial.inside(player.getUUID(), player);
            if (!paused) ticks--;
            if (ticks == 0 || live == 0 && decoyTime == 0 && (image == null || image.isRemoved())) {
                ticks = 0;
                if (image != null) image.dissolve();
                visual(-1, player.position(), player.position());
            } else if ((paused ? player.tickCount : ticks) % (paused ? 5 : 20) == 0) visual(-1, player.position(), player.position());
        }
        return ticks == 0 && recover == 0 && arcaneTime == 0 && sanctuary == 0 && rampart == 0 && pending.isEmpty();
    }

    private void distract() {
        var enemies = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(8),
                m -> m.getTarget() == player && m.distanceToSqr(player) <= 64 && m.isAlive());
        if (enemies.isEmpty()) return;
        enemies.sort(Comparator.comparingDouble(player::distanceToSqr));
        image = Mirage.distract(player, enemies, prime == ELDRITCH, power.decoyTicks());
        if (image == null) {
            enemies.forEach(m -> pursuit.add(m.getUUID()));
            decoyTime = power.decoyTicks();
        }
        spend(ELDRITCH);
        trigger(ELDRITCH, player.position());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void cast(SpellOnCastEvent e) {
        var s = ACTIVE.get(e.getEntity());
        if (s == null || !s.has(ARCANE) && s.arcaneTime == 0) return;
        s.latest = new Cast(e.getSpellId(), e.getCastSource().consumesMana() ? e.getManaCost() : 0);
        s.spells.put(e.getSpellId(), s.latest);
    }

    // Two casts of the same spell can be in flight simultaneously. Keep their identities
    // separate even when the second cast reaches its target before the first.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void launched(net.minecraftforge.event.entity.EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof net.minecraft.world.entity.projectile.Projectile shot)
                || !(shot.getOwner() instanceof ServerPlayer owner)) return;
        var s = ACTIVE.get(owner);
        if (s != null && s.latest != null && (s.has(ARCANE) || s.arcaneTime > 0))
            s.projectiles.put(shot, s.latest);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attack(AttackEntityEvent e) {
        var s = ACTIVE.get(e.getEntity());
        if (s != null && s.has(INFERNAL) && e.getTarget() instanceof LivingEntity living
                && s.player.getAttackStrengthScale(.5f) >= .9f) {
            s.melee = living;
            s.attackTick = s.player.tickCount;
        }
    }

    private boolean enemy(LivingEntity t) {
        return t != player && !(t instanceof Mirage || t instanceof SoulEchoEntity)
                && !player.isAlliedTo(t) && !t.isAlliedTo(player) && !t.isSpectator()
                && !(t instanceof OwnableEntity own && player.getUUID().equals(own.getOwnerUUID()))
                && (t instanceof Enemy || t instanceof Mob m && m.getTarget() == player);
    }

    private List<LivingEntity> nearby(LivingEntity center, int radius) {
        var list = player.level().getEntitiesOfClass(LivingEntity.class, center.getBoundingBox().inflate(radius),
                t -> t != center && t.isAlive() && enemy(t) && t.distanceToSqr(center) <= radius * radius && center.hasLineOfSight(t));
        list.sort(Comparator.comparingDouble(center::distanceToSqr));
        return list;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent e) {
        if (e.getAmount() <= 0) return;
        var source = e.getSource();
        var target = e.getEntity();
        var s = ACTIVE.get(source.getEntity());
        if (s != null && !s.secondary && s.enemy(target)) {
            if (source instanceof SpellDamageSource spell && spell.spell() != null)
                s.amplify(e, spell.spell().getSpellId());
            if (s.has(INFERNAL) && s.melee == target && source.is(DamageTypes.PLAYER_ATTACK)
                    && s.attackTick == s.player.tickCount) s.burn(target);
        }
        var defense = ACTIVE.get(target);
        if (defense != null && defense.ticks > 0 && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            defense.defend(e);
    }

    private void amplify(LivingDamageEvent e, String id) {
        var launch = projectiles.get(e.getSource().getDirectEntity());
        var cast = launch != null && launch.id.equals(id) ? launch : spells.get(id);
        if (cast == null) return;
        if (has(ARCANE)) {
            spend(ARCANE);
            empowered = cast;
            focus = e.getEntity();
            arcaneTime = 60;
            trigger(ARCANE, focus.getBoundingBox().getCenter());
        }
        if (arcaneTime <= 0 || cast != empowered || focus != e.getEntity()) return;
        e.setAmount(surge.amplify(e.getAmount(), focus.getHealth()));
    }

    private void closeArcane() {
        arcaneTime = 0;
        if (prime != ARCANE) return;
        int mana = surge.refund(empowered.cost);
        if (mana <= 0) return;
        var data = MagicData.getPlayerMagicData(player);
        data.setMana((float)Math.min(data.getMana() + mana, player.getAttributeValue(
                io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA.get())));
        if (Transcendence.MODERN) PacketDistributor.sendToPlayer(player, new SyncManaPacket(data));
        else LegacyIrons.syncMana(player, data);
        visual(0, focus.getBoundingBox().getCenter(), player.getBoundingBox().getCenter());
    }

    private void burn(LivingEntity target) {
        spend(INFERNAL);
        var ward = MalumPlayerDataCapability.getCapability(player).soulWardHandler;
        int cost = CrownRules.wardCost(ward.soulWard, prime == INFERNAL);
        if (cost > 0) {
            ward.soulWard -= cost;
            if (ward.soulWardProgress <= 0) ward.soulWardProgress = SoulWardHandler.getSoulWardCooldown(player);
            MalumPlayerDataCapability.syncTrackingAndSelf(player);
        }
        visual(INFERNAL, player.position().add(0, cost == 2 ? 5 : 3, 0), player.position());
        sound(SOUNDS[INFERNAL], .74f);
        if (cost == 2) sound(SoundEvents.GENERIC_EXPLODE, 1.26f);
        var victims = nearby(player, cost == 2 ? 5 : 3);
        victims.remove(target);
        victims.add(0, target);
        victims.stream().limit(cost == 2 ? 5 : 3).forEach(t -> pending.add(() -> hit(t, power.flare(cost > 0))));
    }

    private void hit(LivingEntity t, float damage) {
        if (!t.isAlive() || t.level() != player.level() || !enemy(t)) return;
        int time = t.invulnerableTime;
        secondary = true;
        try {
            t.invulnerableTime = 0;
            t.hurt(player.damageSources().indirectMagic(player, player), damage);
        } finally {
            t.invulnerableTime = time;
            secondary = false;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) clear(p);
        var s = ACTIVE.get(e.getSource().getEntity());
        if (s == null || !s.has(WICKED) || s.secondary || !s.enemy(e.getEntity())) return;
        if (e.getSource().getDirectEntity() != s.player && !(e.getSource() instanceof SpellDamageSource)
                && !(e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile)) return;
        if (s.nearby(e.getEntity(), 6).isEmpty()) return;
        s.spend(WICKED);
        s.pending.add(() -> s.shards(List.of(e.getEntity()), new HashSet<>(), s.prime == WICKED ? 3 : 1));
    }

    private void shards(List<LivingEntity> origins, Set<UUID> used, int waves) {
        List<LivingEntity> killed = new ArrayList<>();
        int left = 3;
        for (var center : origins) {
            for (var victim : nearby(center, 6)) {
                if (left <= 0 || !used.add(victim.getUUID())) continue;
                left--;
                visual(WICKED, center.getBoundingBox().getCenter(), victim.getBoundingBox().getCenter());
                hit(victim, power.shard());
                if (!victim.isAlive()) killed.add(victim);
            }
        }
        sound(SOUNDS[WICKED], 1.5f - waves * .2f);
        if (waves > 1 && !killed.isEmpty()) pending.add(() -> shards(killed, used, waves - 1));
    }

    private void defend(LivingDamageEvent e) {
        var src = e.getSource();
        float amount = e.getAmount();
        if (has(AERIAL) && fallingGuard && src.is(DamageTypes.FALL)) {
            fallingGuard = false;
            trigger(AERIAL, player.position());
            e.setAmount(Math.max(0, amount - power.fall()));
            return;
        }
        if (src.getEntity() == player || src.is(DamageTypeTags.BYPASSES_RESISTANCE)) return;
        if (decoyTime > 0 && src.getEntity() != null && pursuit.contains(src.getEntity().getUUID())) {
            float prevented = Math.min(share, amount / 2);
            amount -= prevented;
            share -= prevented;
            if (prime == ELDRITCH && share > 0 && !repeated) {
                repeated = true;
                pursuit.retainAll(Set.of(src.getEntity().getUUID()));
                decoyTime = power.decoyTicks();
            } else decoyTime = 0;
        }
        String kind = src.is(DamageTypeTags.IS_FIRE) ? "fire" : src.is(DamageTypeTags.IS_EXPLOSION) ? "blast"
                : src instanceof SpellDamageSource || src.is(DamageTypes.MAGIC) || src.is(DamageTypes.INDIRECT_MAGIC) ? "magic"
                : src.is(DamageTypeTags.IS_PROJECTILE) ? "projectile"
                : src.getDirectEntity() instanceof LivingEntity ? "melee" : null;
        var a = water.get(kind);
        if (a != null && a.ticks > 0 && a.hits < 2) {
            amount -= Math.min(power.adaptation(), amount * (a.hits++ == 0 ? .2f : .35f));
            trigger(AQUEOUS, player.position());
        }
        if (has(SACRED) && amount >= 4) {
            spend(SACRED);
            amount -= Math.min(power.sacred(), amount / 2);
            recover = 60;
            if (prime == SACRED) {
                sanctuaryCenter = player.position();
                sanctuary = 80;
            }
            trigger(SACRED, player.position());
        }
        if (has(AQUEOUS) && amount > 0 && kind != null && a == null && water.size() < (prime == AQUEOUS ? 2 : 1)) {
            water.put(kind, new Adaptation());
            trigger(AQUEOUS, player.position());
        }
        e.setAmount(amount);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void knockback(LivingKnockBackEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getStrength() <= 0) return;
        var s = ACTIVE.get(p);
        if (s != null && s.has(EARTHEN) && p.getLastHurtByMob() != null && s.enemy(p.getLastHurtByMob())
                && p.tickCount - p.getLastHurtByMobTimestamp() <= 1) {
            e.setStrength(e.getStrength() * .4f);
            if (--s.earth == 0) s.spend(EARTHEN);
            if (s.earth == 1 && s.prime == EARTHEN) {
                s.rampart = 100;
                s.rampartCenter = p.position();
            }
            s.trigger(EARTHEN, p.position());
            s.nearby(p, 3).stream().limit(2).forEach(t -> s.pending.add(() -> s.hit(t, s.power.counter())));
            return;
        }
        for (var other : ACTIVE.values()) {
            if (other.rampart > 0 && other.player != p && other.player.isAlliedTo(p)
                    && p.level() == other.player.level() && p.distanceToSqr(other.rampartCenter) <= 9
                    && p.getLastHurtByMob() != null && other.enemy(p.getLastHurtByMob())
                    && p.tickCount - p.getLastHurtByMobTimestamp() <= 1) {
                e.setStrength(e.getStrength() * .4f);
                break;
            }
        }
    }
}
