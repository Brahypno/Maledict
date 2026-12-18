package org.brahypno.maledict.common.entity.congregate;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictSounds;

public final class Congregate extends Monster {
    private static final EntityDataAccessor<Integer> SHED =
            SynchedEntityData.defineId(Congregate.class, EntityDataSerializers.INT);
    private final boolean fragment;

    public Congregate(EntityType<? extends Congregate> type, Level level, boolean fragment) {
        super(type, level);
        this.fragment = fragment;
        xpReward = fragment ? 0 : 5;
    }

    public static AttributeSupplier.Builder attributes(boolean fragment) {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, fragment ? 4 : 24)
                .add(Attributes.MOVEMENT_SPEED, fragment ? 0.31 : 0.23)
                .add(Attributes.ATTACK_DAMAGE, fragment ? 1 : 4)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    public static boolean canSpawn(EntityType<Congregate> type, ServerLevelAccessor world, MobSpawnType reason,
                                   BlockPos pos, RandomSource random) {
        return checkMonsterSpawnRules(type, world, reason, pos, random)
                && (reason != MobSpawnType.NATURAL || world.getBiome(pos).is(BlightedRealm.DESERT)
                    || !world.canSeeSky(pos) || random.nextInt(3) == 0);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.05, false));
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SHED, 0);
    }

    public boolean isFragment() { return fragment; }
    public int shedCount() { return entityData.get(SHED); }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ShedCount", shedCount());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(SHED, Mth.clamp(tag.getInt("ShedCount"), 0, 2));
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        float before = getHealth();
        boolean hit = super.hurt(source, amount);
        if (hit && !level().isClientSide && !fragment && isAlive() && getHealth() < before) {
            // A single surviving hit can cross both thresholds. Healing never restores a unit.
            int lost = getHealth() <= 8 ? 2 : getHealth() <= 16 ? 1 : 0;
            while (shedCount() < lost) {
                int side = shedCount() == 0 ? -1 : 1;
                entityData.set(SHED, shedCount() + 1);
                detach(side);
            }
        }
        return hit;
    }

    private void detach(int side) {
        Congregate child = MaledictEntities.CONGREGATE_FRAGMENT.get().create(level());
        if (child == null) return;
        float yaw = yBodyRot * Mth.DEG_TO_RAD;
        double x = side * Mth.cos(yaw);
        double z = side * Mth.sin(yaw);
        child.moveTo(getX() + x * 0.62, getY() + 0.42, getZ() + z * 0.62, yBodyRot, 0);
        if (!level().noCollision(child)) child.setPos(getX(), getY(), getZ());
        child.setDeltaMovement(x * 0.23, 0.2, z * 0.23);
        child.setTarget(getTarget());
        level().addFreshEntity(child);
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getAmbientSound() { return fragment ? null : MaledictSounds.CONGREGATE_AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return MaledictSounds.CONGREGATE_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return MaledictSounds.CONGREGATE_DEATH.get(); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * (fragment ? 1.45F : 1); }
}
