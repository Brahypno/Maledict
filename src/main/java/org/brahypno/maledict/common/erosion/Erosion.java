package org.brahypno.maledict.common.erosion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.brahypno.maledict.compat.irons.DissolutionSpell;
import org.brahypno.maledict.common.item.curio.priestess.SoulEchoEntity;
import org.brahypno.maledict.network.ErosionPacket;
import org.brahypno.maledict.network.MaledictNetwork;
import org.brahypno.maledict.registry.MaledictMobEffects;

import java.util.Map;
import java.util.WeakHashMap;

import static org.brahypno.maledict.network.ErosionPacket.Kind.*;

public final class Erosion extends MobEffect {
    private static DeferredHolder<MobEffect, MobEffect> EFFECT;

    public static void register() {
        EFFECT = MaledictMobEffects.MOB_EFFECTS.register("blighted_erosion", Erosion::new);
        NeoForge.EVENT_BUS.register(Erosion.class);
    }
    private static final Map<LivingEntity, Mark> MARKS = new WeakHashMap<>();
    private static boolean resolving;

    private Erosion() {super(MobEffectCategory.HARMFUL, 0xC4A4CD);}

    private static final class Mark {
        final ErosionState state;
        Vec3 last;
        long sample, window, damageTick = -1;
        float walked, before;
        int stage = -1;

        Mark(LivingEntity target, ErosionState.Cast cast) {
            state = new ErosionState(cast);
            last = target.position();
            window = sample = target.level().getGameTime();
        }

        void sync(LivingEntity target) {
            if (stage == state.stage()) return;
            stage = state.stage();
            MaledictNetwork.erosion(target, STAGE, target.position(), stage);
        }
    }

    public static boolean valid(LivingEntity caster, LivingEntity target) {
        return target != caster && !(target instanceof SoulEchoEntity) && target.isAlive() && !target.isSpectator()
                && !caster.isAlliedTo(target) && !target.isAlliedTo(caster)
                && (!(caster instanceof ServerPlayer a && target instanceof ServerPlayer b) || a.canHarmPlayer(b));
    }

    public static void mark(LivingEntity target, LivingEntity caster, ErosionState.Cast cast, int duration) {
        if (!valid(caster, target)) return;
        target.addEffect(new MobEffectInstance(EFFECT, duration, 0, false, false, true), caster);
        if (!target.hasEffect(EFFECT)) return;
        Mark mark = MARKS.computeIfAbsent(target, t -> new Mark(t, cast));
        mark.state.refresh(cast);
        mark.sync(target);
    }

    public static void domain(ServerPlayer owner, java.util.List<? extends LivingEntity> targets) {
        long now = owner.level().getGameTime();
        var area = new java.util.IdentityHashMap<ErosionState, Float>();
        float total = 0;
        for (var target : targets) {
            Mark mark = MARKS.get(target);
            if (mark == null || !owner.getUUID().equals(mark.state.cast().owner())) continue;
            if (!mark.state.cast().area()) {
                mark.state.domainGrowth(1.5f, now);
            } else {
                float growth = mark.state.drainGrowth();
                total += growth;
                area.put(mark.state, growth);
            }
        }
        // Redistribute only original gains. Copies and legendary propagation cannot feed back.
        if (total > 0) for (var entry : area.entrySet())
            entry.getKey().domainGrowth(total - entry.getValue(), now);
    }

    public static void action(LivingEntity actor) {
        if (resolving || actor.level().isClientSide) return;
        Mark mark = MARKS.get(actor);
        if (mark != null) mark.state.action(actor.level().getGameTime());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attack(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        if (source.getDirectEntity() instanceof LivingEntity attacker && attacker != event.getEntity()
                && attacker == source.getEntity()) action(attacker);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void launch(EntityJoinLevelEvent event) {
        if (!event.loadedFromDisk() && event.getEntity() instanceof Projectile shot
                && shot.getOwner() instanceof LivingEntity owner) action(owner);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent.Pre event) {
        var target = event.getEntity();
        if (target.level().isClientSide || resolving || event.getNewDamage() <= 0) return;
        Mark mark = MARKS.get(target);
        if (mark != null) {
            mark.damageTick = target.level().getGameTime();
            mark.before = target.getHealth();
        }
    }

    // Called by the existing synced-health observer, after shields and the health write.
    public static void health(LivingEntity target, float health) {
        if (target.level().isClientSide || resolving) return;
        Mark mark = MARKS.get(target);
        if (mark == null || mark.damageTick != target.level().getGameTime()) return;
        mark.damageTick = -1;
        mark.state.hurt(mark.before - Math.max(0, health), target.level().getGameTime());
        mark.sync(target);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {return duration > 1;}

    @Override
    public boolean applyEffectTick(LivingEntity target, int amplifier) {
        if (!(target.level() instanceof ServerLevel world)) return true;
        Mark mark = MARKS.get(target);
        if (mark == null) return true;
        long now = world.getGameTime();
        if (!org.brahypno.maledict.compat.irons.Denial.inside(mark.state.cast().owner(), target))
            mark.state.drainGrowth();
        if (now - mark.sample >= 5) {
            if (now - mark.window >= 20) {
                mark.window = now;
                mark.walked = 0;
            }
            double length = target.position().subtract(mark.last).horizontalDistance();
            if (length < 5 && !target.isPassenger() && target.hurtTime == 0) {
                float credited = Math.min((float) length, 4 - mark.walked);
                mark.state.movement(credited, now);
                mark.walked += credited;
            }
            mark.last = target.position();
            mark.sample = now;
        }
        var collapse = mark.state.tick(now);
        if (collapse != null) collapse(world, target, collapse);
        if (MARKS.containsKey(target)) mark.sync(target);
        return true;
    }

    private static void collapse(ServerLevel world, LivingEntity target, ErosionState.Collapse hit) {
        var cast = hit.cast();
        LivingEntity owner = world.getEntity(cast.owner()) instanceof LivingEntity living ? living : null;
        if (owner != null && !valid(owner, target)) return;
        Vec3 center = target.getBoundingBox().getCenter();
        MaledictNetwork.erosion(target, BREAK, center, Math.round(100 * hit.wound() / Math.max(.01F, 2 * cast.base())));
        target.playSound(SoundEvents.DEEPSLATE_BREAK, 1.4F, .58F);
        target.playSound(SoundEvents.CALCITE_BREAK, 1.3F, 1.35F);
        if (hit.first() && cast.legendary() && cast.area()) {
            for (var other : world.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(5))) {
                Mark nearby = MARKS.get(other);
                if (other != target && target.distanceToSqr(other) <= 25 && nearby != null
                        && nearby.state.propagate(cast, world.getGameTime())) {
                    nearby.sync(other);
                    MaledictNetwork.erosion(other, LINK, center, 0);
                }
            }
        }
        resolving = true;
        try {
            DissolutionSpell.collapse(target, owner, cast.area(), cast.base() + hit.wound());
        } finally {
            resolving = false;
        }
    }

    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof LivingEntity target) {
            Mark mark = MARKS.get(target);
            if (mark != null) MaledictNetwork.trackErosion(viewer, new ErosionPacket(STAGE, target.getId(), target.position(), mark.stage));
        }
    }

    private static void clear(LivingEntity target) {
        if (!target.level().isClientSide && MARKS.remove(target) != null)
            MaledictNetwork.erosion(target, REMOVE, target.position(), 0);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void remove(MobEffectEvent.Remove event) {
        if (event.getEffect() == EFFECT) clear(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void expire(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() == EFFECT) clear(event.getEntity());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {clear(event.getEntity());}

    @SubscribeEvent
    public static void leave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity living) clear(living);
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof LivingEntity living
                && living.hasEffect(EFFECT) && !MARKS.containsKey(living)) living.removeEffect(EFFECT);
    }
}
