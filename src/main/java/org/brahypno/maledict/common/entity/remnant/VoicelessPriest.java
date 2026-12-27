package org.brahypno.maledict.common.entity.remnant;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import org.brahypno.maledict.common.realm.court.CourtGuard;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.registry.MaledictSounds;

import javax.annotation.Nullable;

public final class VoicelessPriest extends CourtGuard {
    public static final int RAISE = 30, AIM = 12, RECOVER = 10, COOLDOWN = 160;
    private static final EntityDataAccessor<Boolean> SPEAR =
            SynchedEntityData.defineId(VoicelessPriest.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ENGAGED =
            SynchedEntityData.defineId(VoicelessPriest.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ACTION =
            SynchedEntityData.defineId(VoicelessPriest.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> RANG_AT =
            SynchedEntityData.defineId(VoicelessPriest.class, EntityDataSerializers.LONG);
    private int cooldown;
    private float heading;

    public VoicelessPriest(EntityType<? extends VoicelessPriest> type, Level level) {
        super(type, level);
        xpReward = 7;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 64).add(Attributes.ARMOR, 12)
                .add(Attributes.MOVEMENT_SPEED, 0.22).add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.FOLLOW_RANGE, 16);
    }

    public static boolean canSpawn(EntityType<VoicelessPriest> type, ServerLevelAccessor level,
                                   MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (!checkMonsterSpawnRules(type, level, reason, pos, random)) return false;
        if (reason != MobSpawnType.NATURAL) return true;
        Boolean court = org.brahypno.maledict.common.realm.court.CourtSpawns.natural(type, level, pos);
        return court != null ? court : nearRite(level, pos);
    }

    public static boolean nearRite(LevelReader level, BlockPos pos) {
        for (BlockPos sample : BlockPos.betweenClosed(pos.offset(-5, -2, -5), pos.offset(5, 1, 5))) {
            if (level.hasChunkAt(sample) && level.getBlockState(sample).is(BlockRegistry.RUNIC_TAINTED_ROCK_BRICKS.get()))
                return true;
        }
        return false;
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SPEAR, false);
        entityData.define(ENGAGED, false);
        entityData.define(ACTION, 0);
        entityData.define(RANG_AT, -100L);
    }

    @Override protected void registerGoals() { goalSelector.addGoal(0, new FloatGoal(this)); }
    public boolean hasSpear() { return entityData.get(SPEAR); }
    public boolean engaged() { return entityData.get(ENGAGED); }
    // Positive counts down to the strike, negative is the spear's recovery.
    public int action() { return entityData.get(ACTION); }
    public int bellCooldown() { return cooldown; }

    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                   MobSpawnType reason, @Nullable SpawnGroupData group,
                                                   @Nullable CompoundTag tag) {
        var result = super.finalizeSpawn(level, difficulty, reason, group, tag);
        entityData.set(SPEAR, reason != MobSpawnType.STRUCTURE && random.nextInt(3) == 0);
        return result;
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Spear", hasSpear());
        tag.putInt("BellCooldown", cooldown);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Spear")) entityData.set(SPEAR, tag.getBoolean("Spear"));
        cooldown = Mth.clamp(tag.getInt("BellCooldown"), 0, COOLDOWN);
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        boolean damaged = super.hurt(source, amount);
        if (damaged && !level().isClientSide && !hasSpear() && action() > 0) {
            entityData.set(ACTION, 0);
            cooldown = COOLDOWN;
        }
        return damaged;
    }

    private void holdPosition() {
        getNavigation().stop();
        setYRot(heading);
        setYHeadRot(heading);
        setYBodyRot(heading);
    }

    public long ticksSinceRing() { return level().getGameTime() - entityData.get(RANG_AT); }

    private void ring() {
        entityData.set(RANG_AT, level().getGameTime());
        playSound(MaledictSounds.PRIEST_BELL.get(), 1, 1);
        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(6))) {
            if (canAttack(player) && distanceToSqr(player) <= 36 && hasLineOfSight(player))
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60));
        }
        cooldown = COOLDOWN;
    }

    private void thrust() {
        playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.85F, 0.78F);
        LivingEntity target = getTarget();
        if (target == null || !canAttack(target) || distanceToSqr(target) > 9 || !hasLineOfSight(target)) return;
        Vec3 forward = Vec3.directionFromRotation(0, heading);
        Vec3 gap = target.position().subtract(position());
        if (gap.dot(forward) > 0 && Math.abs(gap.x * forward.z - gap.z * forward.x) <= target.getBbWidth() / 2 + 0.4)
            target.hurt(damageSources().mobAttack(this), 20);
    }

    @Override public void customServerAiStep() {
        super.customServerAiStep();
        if (cooldown > 0) cooldown--;
        int phase = action();
        if (phase != 0) {
            holdPosition();
            if (phase == 1) {
                if (hasSpear()) thrust();
                else ring();
                entityData.set(ACTION, hasSpear() ? -RECOVER : 0);
            } else entityData.set(ACTION, phase > 0 ? phase - 1 : phase + 1);
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !canAttack(target) || distanceToSqr(target) > 256) {
            target = level().getNearestPlayer(getX(), getY(), getZ(), 8,
                    e -> e instanceof Player p && canAttack(p) && hasLineOfSight(p));
            if (getTarget() != target) setTarget(target);
        }
        entityData.set(ENGAGED, target != null);
        if (target == null) {
            getNavigation().stop();
            return;
        }
        double distance = distanceToSqr(target);
        boolean visible = hasLineOfSight(target);
        if (visible && (hasSpear() ? distance <= 9 : distance <= 64 && cooldown == 0)) {
            heading = (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * 180 / Math.PI) - 90;
            holdPosition();
            entityData.set(ACTION, hasSpear() ? AIM : RAISE);
            if (!hasSpear()) playSound(SoundEvents.CHAIN_PLACE, 0.7F, 0.7F);
        } else if (visible && !hasSpear() && distance <= 4) {
            getNavigation().stop();
            getLookControl().setLookAt(target, 30, 30);
            if (!swinging && tickCount % 20 == 0) {
                swing(InteractionHand.MAIN_HAND);
                doHurtTarget(target);
            }
        } else {
            getLookControl().setLookAt(target, 25, 25);
            if (tickCount % 6 == 0 || getNavigation().isDone()) {
                getNavigation().moveTo(target, hasSpear() ? 1.5 : 1.1);
            }
        }
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return MaledictSounds.PRIEST_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return MaledictSounds.PRIEST_DEATH.get(); }
}
