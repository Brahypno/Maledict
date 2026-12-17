package org.brahypno.maledict.common.entity.insatiate;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.*;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.entity.manylimb.Manylimb;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.common.realm.BlightedRealm;

import java.util.*;
import java.util.function.BiConsumer;

public final class Insatiate extends Monster implements VibrationSystem {
    public enum Action { ROAM, ALERT, HUNT, BRACE, RUSH, STUN, EAT, SEARCH }
    private static final Action[] ACTIONS = Action.values();
    private static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(Insatiate.class, EntityDataSerializers.INT);
    private final VibrationSystem.Data data = new VibrationSystem.Data();
    private final VibrationSystem.User ears = new Ears();
    private final DynamicGameEventListener<VibrationSystem.Listener> listener =
            new DynamicGameEventListener<>(new VibrationSystem.Listener(this));
    private final Map<UUID, Integer> heard = new HashMap<>();
    private Vec3 lastKnown = Vec3.ZERO;
    private Vec3 direction = Vec3.ZERO;
    private int remaining, lastContact, nextCharge, nextBite, started;

    public Insatiate(EntityType<? extends Insatiate> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 48).add(Attributes.ARMOR, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5).add(Attributes.MOVEMENT_SPEED, 0.26)
                .add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.FOLLOW_RANGE, 20);
    }

    public static boolean canSpawn(EntityType<Insatiate> type, ServerLevelAccessor level, MobSpawnType reason,
                                   BlockPos pos, RandomSource random) {
        var biome = level.getBiome(pos);
        return checkMonsterSpawnRules(type, level, reason, pos, random)
                && (reason != MobSpawnType.NATURAL || biome.is(BlightedRealm.WASTES)
                || biome.is(BlightedRealm.DESERT) || random.nextInt(4) == 0);
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.HOGLIN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
    @Override public VibrationSystem.Data getVibrationData() { return data; }
    @Override public VibrationSystem.User getVibrationUser() { return ears; }

    @Override public void updateDynamicGameEventListener(BiConsumer<DynamicGameEventListener<?>, ServerLevel> update) {
        if (level() instanceof ServerLevel server) update.accept(listener, server);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STATE, 0);
    }

    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(STATE)) started = tickCount;
    }

    public Action action() { return ACTIONS[entityData.get(STATE)]; }
    public int actionStart() { return started; }

    private void enter(Action action, int duration) {
        getNavigation().stop();
        entityData.set(STATE, action.ordinal());
        remaining = duration;
    }

    private boolean prey(LivingEntity e) {
        return e instanceof Manylimb || e.getType() == EntityType.SPIDER || e.getType() == EntityType.CAVE_SPIDER
                || e.getType() == EntityType.CHICKEN || e.getType() == EntityType.RABBIT;
    }

    private boolean edibleOrPlayer(LivingEntity e) {
        return (e instanceof Player || prey(e)) && canAttack(e);
    }

    private boolean occupied() {
        return switch (action()) {
            case EAT, STUN, RUSH, BRACE -> true;
            default -> false;
        };
    }

    private void track(LivingEntity target, Vec3 pos) {
        lastKnown = pos;
        lastContact = tickCount;
        setTarget(target);
        if (!occupied() && action() != Action.HUNT) enter(Action.HUNT, 0);
    }

    private final class Ears implements VibrationSystem.User {
        private final PositionSource source = new EntityPositionSource(Insatiate.this, 0.7F);
        @Override public PositionSource getPositionSource() { return source; }
        @Override public int getListenerRadius() { return 20; }
        @Override public boolean canReceiveVibration(ServerLevel world, BlockPos pos, GameEvent event, GameEvent.Context ctx) {
            if (isNoAi() || !isAlive() || occupied()) return false;
            if (event == GameEvent.PROJECTILE_SHOOT) return false;
            if (event == GameEvent.PROJECTILE_LAND) return getTarget() == null;
            return ctx.sourceEntity() instanceof LivingEntity e && edibleOrPlayer(e)
                    && (getTarget() == null || getTarget() == e);
        }

        @Override public void onReceiveVibration(ServerLevel world, BlockPos pos, GameEvent event,
                                                 Entity emitter, Entity owner, float distance) {
            if (occupied() || isNoAi()) return;
            Vec3 location = Vec3.atBottomCenterOf(pos);
            if (event != GameEvent.PROJECTILE_LAND && emitter instanceof LivingEntity e && edibleOrPlayer(e)) {
                if (getTarget() != null && getTarget() != e) return;
                Integer previous = heard.put(e.getUUID(), tickCount);
                if (getTarget() == e || previous != null && tickCount - previous <= 200) {
                    track(e, location);
                    return;
                }
            }
            if (getTarget() == null) {
                lastKnown = location;
                enter(Action.ALERT, 200);
                playSound(SoundEvents.HOGLIN_ANGRY, 0.7F, 0.75F);
            }
        }
    }

    @Override public void tick() {
        if (level() instanceof ServerLevel server) VibrationSystem.Ticker.tick(server, data, ears);
        super.tick();
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new Goal() {
            { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
            @Override public boolean canUse() { return action() != Action.ROAM; }
        });
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.75));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (!super.hurt(source, amount)) return false;
        if (!level().isClientSide && isAlive()) {
            if (action() == Action.EAT) enter(Action.ROAM, 0);
            if (source.getEntity() instanceof LivingEntity attacker && !(attacker instanceof Insatiate)
                    && canAttack(attacker)) track(attacker, attacker.position());
        }
        return true;
    }

    @Override public boolean killedEntity(ServerLevel server, LivingEntity victim) {
        boolean result = super.killedEntity(server, victim);
        if (prey(victim)) {
            setTarget(null);
            enter(Action.EAT, 40);
        }
        return result;
    }

    private void sniff() {
        var nearby = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4),
                e -> edibleOrPlayer(e) && distanceToSqr(e) <= 16);
        nearby.stream().filter(e -> getTarget() == null || getTarget() == e)
                .min(Comparator.comparingDouble(e -> distanceToSqr(e))).ifPresent(e -> track(e, e.position()));
    }

    private void face(Vec3 pos) {
        getLookControl().setLookAt(pos.x, getEyeY(), pos.z, 45, 30);
    }

    private void rush() {
        alignCharge();
        if (horizontalCollision) {
            enter(Action.STUN, 30);
            setDeltaMovement(0, getDeltaMovement().y, 0);
            playSound(SoundEvents.RAVAGER_STUNNED, 1, 0.8F);
            return;
        }
        for (var hit : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.2),
                e -> (e == getTarget() || edibleOrPlayer(e)) && canAttack(e) && hasLineOfSight(e))) {
            swing(InteractionHand.MAIN_HAND);
            hit.hurt(damageSources().mobAttack(this), 10);
            nextBite = tickCount + 20;
            if (action() == Action.RUSH) enter(Action.HUNT, 0);
            return;
        }
        if (remaining <= 0) {
            enter(Action.HUNT, 0);
            return;
        }
        setDeltaMovement(direction.x * 0.82, getDeltaMovement().y, direction.z * 0.82);
    }

    private void alignCharge() {
        float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        setYRot(yaw);
        setYBodyRot(yaw);
        setYHeadRot(yaw);
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 60 == 0) {
            heard.values().removeIf(t -> tickCount - t > 200);
            if (!occupied()) sniff();
        }
        if (remaining > 0) remaining--;
        switch (action()) {
            case EAT -> {
                if (remaining % 10 == 0) playSound(SoundEvents.GENERIC_EAT, 0.8F, 0.6F);
                if (remaining == 0) {
                    heal(6);
                    enter(Action.ROAM, 0);
                }
            }
            case STUN -> {
                if (remaining == 0) enter(Action.HUNT, 0);
            }
            case BRACE -> {
                alignCharge();
                face(position().add(direction));
                if (remaining == 0) {
                    enter(Action.RUSH, 16);
                    nextCharge = tickCount + 120;
                    rush();
                }
            }
            case RUSH -> rush();
            case ALERT, SEARCH -> {
                face(lastKnown);
                if (remaining == 0) enter(Action.ROAM, 0);
                else if (remaining % 10 == 0 && distanceToSqr(lastKnown) > 2)
                    getNavigation().moveTo(lastKnown.x, lastKnown.y, lastKnown.z, 0.9);
            }
            case HUNT -> hunt();
            case ROAM -> { }
        }
    }

    private void hunt() {
        var target = getTarget();
        if (target == null || target.level() != level() || !canAttack(target) || tickCount - lastContact >= 300) {
            setTarget(null);
            enter(Action.SEARCH, 80);
            return;
        }
        double distance = distanceToSqr(target);
        if (distance < 5 && hasLineOfSight(target)) {
            getNavigation().stop();
            face(target.position());
            if (tickCount >= nextBite) {
                swing(InteractionHand.MAIN_HAND);
                doHurtTarget(target);
                nextBite = tickCount + 20;
            }
            return;
        }
        face(lastKnown);
        Vec3 offset = lastKnown.subtract(position()).multiply(1, 0, 1);
        if (tickCount >= nextCharge && onGround() && offset.lengthSqr() >= 25 && offset.lengthSqr() <= 144
                && Math.abs(lastKnown.y - getY()) < 2 && tickCount - lastContact < 30) {
            direction = offset.normalize();
            enter(Action.BRACE, 16);
            playSound(SoundEvents.RAVAGER_ROAR, 0.8F, 0.7F);
        } else if (tickCount % 5 == 0) {
            getNavigation().moveTo(lastKnown.x, lastKnown.y, lastKnown.z, 1.2);
        }
    }
}
