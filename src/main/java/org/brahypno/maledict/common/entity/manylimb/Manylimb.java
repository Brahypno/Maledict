package org.brahypno.maledict.common.entity.manylimb;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.common.realm.BlightedRealm;

public final class Manylimb extends Monster {
    private static final EntityDataAccessor<Boolean> CLIMBING =
            SynchedEntityData.defineId(Manylimb.class, EntityDataSerializers.BOOLEAN);
    private int landingTick = -20;

    public Manylimb(EntityType<? extends Manylimb> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.ARMOR, 2)
                .add(Attributes.MOVEMENT_SPEED, 0.29).add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    public static boolean canSpawn(EntityType<Manylimb> type, ServerLevelAccessor world, MobSpawnType reason,
                                   BlockPos pos, RandomSource random) {
        if (!checkMonsterSpawnRules(type, world, reason, pos, random)) return false;
        var biome = world.getBiome(pos);
        return reason != MobSpawnType.NATURAL || BlightedRealm.isSwamp(biome)
                || biome.is(BlightedRealm.DESERT) || random.nextBoolean();
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.38F));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected PathNavigation createNavigation(Level level) { return new WallClimberNavigation(this, level); }
    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SPIDER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SPIDER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SPIDER_DEATH; }
    @Override public boolean onClimbable() { return entityData.get(CLIMBING); }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CLIMBING, false);
    }

    @Override public void tick() {
        boolean grounded = onGround();
        super.tick();
        if (!level().isClientSide) {
            entityData.set(CLIMBING, horizontalCollision);
        } else {
            if (!grounded && onGround()) landingTick = tickCount;
            if (hurtTime == 9) {
                var fleck = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState());
                for (int i = 0; i < 7; i++) {
                    level().addParticle(fleck, getRandomX(0.6), getY(0.55), getRandomZ(0.6),
                            random.nextGaussian() * 0.1, 0.15, random.nextGaussian() * 0.1);
                }
            }
        }
    }

    public int landingTick() { return landingTick; }
}
