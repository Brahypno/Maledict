package org.brahypno.maledict.common.entity.remnant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import org.brahypno.maledict.common.realm.court.CourtGuard;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.registry.MaledictSounds;

public final class RuinKeeper extends CourtGuard {
    public static final int WINDUP = 12, RECOVER = 20;
    private static final EntityDataAccessor<Boolean> SHIELD =
            SynchedEntityData.defineId(RuinKeeper.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ACTION =
            SynchedEntityData.defineId(RuinKeeper.class, EntityDataSerializers.INT);
    private BlockPos gate;
    private Direction outward;
    private boolean returning;
    private int side = 1;
    private int watchTicks;
    private float heading;

    public RuinKeeper(EntityType<? extends RuinKeeper> type, Level level) {
        super(type, level);
        xpReward = 10;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 120)
                .add(Attributes.ARMOR, 24).add(Attributes.MOVEMENT_SPEED, 0.245)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.65)
                .add(Attributes.ATTACK_DAMAGE, 24).add(Attributes.FOLLOW_RANGE, 12);
    }

    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SHIELD, false);
        entityData.define(ACTION, 0);
    }

    boolean canRallyTo(LivingEntity target) {
        Vec3 center = Vec3.atBottomCenterOf(gate == null ? blockPosition() : gate);
        return !returning && action() == 0 && distanceToSqr(center) <= 144 && target.distanceToSqr(center) <= 144;
    }

    public boolean guarding() { return entityData.get(SHIELD); }
    public boolean returning() { return returning; }
    // Positive ticks count down to impact. Negative ticks count back up to guard.
    public int action() { return entityData.get(ACTION); }

    public void bindGate(BlockPos pos, Direction facing) {
        gate = pos.immutable();
        outward = facing;
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("Gate", (gate == null ? blockPosition() : gate).asLong());
        tag.putInt("Outward", (outward == null ? getDirection() : outward).get2DDataValue());
        tag.putBoolean("Returning", returning);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Gate")) bindGate(BlockPos.of(tag.getLong("Gate")), Direction.from2DDataValue(tag.getInt("Outward")));
        returning = tag.getBoolean("Returning");
    }

    private boolean blocks(DamageSource source) {
        if (!guarding() || source.is(DamageTypeTags.BYPASSES_SHIELD)) return false;
        if (!source.is(DamageTypes.PLAYER_ATTACK) && !source.is(DamageTypes.MOB_ATTACK)
                && !source.is(DamageTypes.MOB_ATTACK_NO_AGGRO) && !source.is(DamageTypeTags.IS_PROJECTILE)) return false;
        Vec3 origin = source.getSourcePosition();
        if (origin == null) return false;
        Vec3 delta = origin.subtract(position());
        return delta.horizontalDistanceSqr() > 1.0E-6
                && delta.dot(Vec3.directionFromRotation(0, heading)) >= delta.horizontalDistance() * 0.5;
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        boolean block = blocks(source);
        boolean hit = super.hurt(source, block ? amount * 0.4F : amount);
        if (block && hit && isAlive()) playSound(MaledictSounds.KEEPER_GUARD.get(), 1, 1);
        return hit;
    }

    private void face(float angle) {
        heading = angle;
        setYRot(angle);
        setYHeadRot(angle);
        setYBodyRot(angle);
    }

    private void bash(LivingEntity target) {
        playSound(MaledictSounds.KEEPER_BASH.get(), 1, 1);
        Vec3 forward = Vec3.directionFromRotation(0, heading);
        Vec3 gap = target.position().subtract(position());
        if (gap.lengthSqr() <= 6.25 && gap.dot(forward) >= 0.5 * gap.horizontalDistance()
                && hasLineOfSight(target) && doHurtTarget(target)) {
            target.knockback(1.15, -forward.x, -forward.z);
        }
    }

    private void walkTo(Vec3 destination, double speed) {
        // Wide mobs can finish their path a block short of the last waypoint.
        Vec3 gap = destination.subtract(position());
        if (gap.lengthSqr() < 9 && Math.abs(gap.y) < 0.5
                && level().noCollision(this, getBoundingBox().expandTowards(gap))) {
            getNavigation().stop();
            getMoveControl().setWantedPosition(destination.x, destination.y, destination.z, speed);
        } else if (tickCount % 10 == 0 || getNavigation().isDone()) {
            getNavigation().moveTo(destination.x, destination.y, destination.z, speed);
        }
    }

    private void patrol(Vec3 center) {
        if (returning) {
            if (distanceToSqr(center) > 0.64) {
                walkTo(center, 1.15);
                return;
            }
            returning = false;
            watchTicks = 24;
        }
        Vec3 end = center.relative(outward.getClockWise(), 2 * side);
        if (watchTicks > 0) {
            watchTicks--;
            getNavigation().stop();
            face(Mth.approachDegrees(getYRot(), outward.toYRot(), 12));
        } else if (distanceToSqr(end) < 0.49) {
            side = -side;
            watchTicks = 24;
            getNavigation().stop();
        } else {
            walkTo(end, 0.88);
        }
    }

    @Override public void customServerAiStep() {
        super.customServerAiStep();
        if (gate == null) bindGate(blockPosition(), getDirection());
        Vec3 center = Vec3.atBottomCenterOf(gate);
        LivingEntity target = getTarget();
        if (distanceToSqr(center) > 144 || target != null
                && (!canAttack(target) || target.distanceToSqr(center) > 144)) {
            if (target != null) setTarget(null);
            target = null;
            returning = true;
            entityData.set(ACTION, 0);
            entityData.set(SHIELD, false);
        }
        if (!returning && target == null) {
            target = level().getNearestPlayer(center.x, center.y, center.z, 8,
                    e -> e instanceof Player p && canAttack(p) && hasLineOfSight(p));
            if (target != null) setTarget(target);
        }
        if (target == null) {
            entityData.set(SHIELD, false);
            entityData.set(ACTION, 0);
            patrol(center);
            return;
        }
        int phase = action();
        if (phase != 0) {
            getNavigation().stop();
            face(heading);
            if (phase == 1) {
                bash(target);
                entityData.set(ACTION, -RECOVER);
            } else entityData.set(ACTION, phase > 0 ? phase - 1 : phase + 1);
            return;
        }
        face((float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * 180 / Math.PI) - 90);
        if (distanceToSqr(target) <= 6.25 && hasLineOfSight(target)) {
            getNavigation().stop();
            entityData.set(SHIELD, false);
            entityData.set(ACTION, WINDUP);
        } else {
            entityData.set(SHIELD, true);
            walkTo(target.position(), 1.18);
        }
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return MaledictSounds.KEEPER_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return MaledictSounds.KEEPER_DEATH.get(); }
}
