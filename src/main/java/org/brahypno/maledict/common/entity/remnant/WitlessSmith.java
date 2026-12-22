package org.brahypno.maledict.common.entity.remnant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.registry.MaledictSounds;

public final class WitlessSmith extends Monster {
    public static final int LIFT = 20, RECOVERY = 16, WORK_PERIOD = 64;
    private static final EntityDataAccessor<Integer> STROKE =
            SynchedEntityData.defineId(WitlessSmith.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> WORKING =
            SynchedEntityData.defineId(WitlessSmith.class, EntityDataSerializers.BOOLEAN);
    private BlockPos workshop;
    private float heading;

    public WitlessSmith(EntityType<? extends WitlessSmith> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 100)
                .add(Attributes.ARMOR, 20).add(Attributes.MOVEMENT_SPEED, 0.21)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55)
                .add(Attributes.ATTACK_DAMAGE, 32).add(Attributes.FOLLOW_RANGE, 12);
    }

    public static boolean canSpawn(EntityType<WitlessSmith> type, ServerLevelAccessor level,
                                   MobSpawnType reason, BlockPos pos, RandomSource random) {
        return checkMonsterSpawnRules(type, level, reason, pos, random)
                && (reason != MobSpawnType.NATURAL || MindlessRemnant.nearMasonry(level, pos));
    }

    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STROKE, 0);
        entityData.define(WORKING, true);
    }

    // Positive counts down to impact. Negative counts back up to free movement.
    boolean canRallyTo(LivingEntity target) {
        Vec3 center = Vec3.atBottomCenterOf(workshop == null ? blockPosition() : workshop);
        return stroke() == 0 && distanceToSqr(center) <= 144 && target.distanceToSqr(center) <= 144;
    }

    public int stroke() { return entityData.get(STROKE); }
    public boolean working() { return entityData.get(WORKING); }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("Workshop", (workshop == null ? blockPosition() : workshop).asLong());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Workshop")) workshop = BlockPos.of(tag.getLong("Workshop"));
    }

    private void faceHeading() {
        setYRot(heading);
        setYHeadRot(heading);
        setYBodyRot(heading);
    }

    private boolean eligible(LivingEntity target, int radius) {
        return target != null && target.isAlive() && canAttack(target)
                && target.distanceToSqr(Vec3.atBottomCenterOf(workshop)) <= radius * radius;
    }

    @Override public void customServerAiStep() {
        super.customServerAiStep();
        if (workshop == null) workshop = blockPosition();
        int phase = stroke();
        if (phase != 0) {
            faceHeading();
            getNavigation().stop();
            if (phase == 1) {
                slam();
                entityData.set(STROKE, -RECOVERY);
            } else {
                entityData.set(STROKE, phase > 0 ? phase - 1 : phase + 1);
            }
            return;
        }

        Vec3 home = Vec3.atBottomCenterOf(workshop);
        if (!eligible(getTarget(), 12)) {
            setTarget(null);
            if (distanceToSqr(home) <= 144) {
                Player player = level().getNearestPlayer(home.x, home.y, home.z, 8,
                        p -> p instanceof Player playerInRange && eligible(playerInRange, 8) && hasLineOfSight(p));
                setTarget(player);
            }
        }
        LivingEntity victim = getTarget();
        boolean atBench = victim == null && distanceToSqr(home) < 1.44;
        entityData.set(WORKING, atBench);
        if (atBench) {
            getNavigation().stop();
            int beat = (int) (level().getGameTime() % WORK_PERIOD);
            if (beat == 22 || beat == 38) playSound(SoundEvents.ANVIL_LAND, 0.23F, 1.45F);
        } else if (victim == null) {
            // Wide mobs can finish a path nearly two blocks from its destination.
            if (distanceToSqr(home) < 9 && Math.abs(getY() - home.y) < 0.5
                    && level().noCollision(this, getBoundingBox().expandTowards(home.subtract(position())))) {
                getNavigation().stop();
                getMoveControl().setWantedPosition(home.x, home.y, home.z, 1);
            } else if (tickCount % 10 == 0) {
                getNavigation().moveTo(getNavigation().createPath(workshop, 0), 1);
            }
        } else if (distanceToSqr(victim) <= 4.84 && hasLineOfSight(victim)) {
            getNavigation().stop();
            heading = (float) (Mth.atan2(victim.getZ() - getZ(), victim.getX() - getX()) * 180 / Math.PI) - 90;
            faceHeading();
            entityData.set(STROKE, LIFT);
            playSound(SoundEvents.IRON_GOLEM_REPAIR, 0.65F, 0.6F);
        } else {
            getLookControl().setLookAt(victim, 20, 20);
            if (tickCount % 6 == 0 || getNavigation().isDone()) getNavigation().moveTo(victim, 1.1);
        }
    }

    private void slam() {
        Vec3 forward = Vec3.directionFromRotation(0, heading);
        Vec3 impact = position().add(forward.scale(1.7));
        playSound(SoundEvents.ANVIL_LAND, 0.85F, 0.65F);
        ((ServerLevel) level()).sendParticles(ParticleTypes.POOF, impact.x, impact.y + 0.1, impact.z,
                10, 0.38, 0.05, 0.38, 0.04);
        LivingEntity victim = getTarget();
        if (!eligible(victim, 12) || distanceToSqr(victim) > 6.25 || !hasLineOfSight(victim)) return;
        Vec3 delta = victim.position().subtract(position());
        if (delta.dot(forward) < 0.707 * delta.horizontalDistance()) return;
        if (doHurtTarget(victim) && victim instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20));
        }
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getAmbientSound() { return MaledictSounds.SMITH_AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource damage) { return MaledictSounds.SMITH_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return MaledictSounds.SMITH_DEATH.get(); }
}
