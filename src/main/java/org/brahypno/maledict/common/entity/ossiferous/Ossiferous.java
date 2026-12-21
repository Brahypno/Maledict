package org.brahypno.maledict.common.entity.ossiferous;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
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
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;

import java.util.EnumSet;

public class Ossiferous extends Monster {
    public static final int WINDUP = 16;
    public static final int REGROW = 40;
    private static final EntityDataAccessor<String> VARIANT =
            SynchedEntityData.defineId(Ossiferous.class, EntityDataSerializers.STRING);
    // Positive ticks remaining before release, negative ticks until the next spike is ready.
    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(Ossiferous.class, EntityDataSerializers.INT);

    public Ossiferous(EntityType<? extends Ossiferous> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ARMOR, 4)
                .add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.MOVEMENT_SPEED, 0.23)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SKELETON_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.SKELETON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SKELETON_DEATH; }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PHASE, 0);
        entityData.define(VARIANT, OssiferousVariant.COMMON.id);
    }

    public OssiferousVariant variant() {
        return OssiferousVariant.byId(entityData.get(VARIANT));
    }

    @Override
    protected Component getTypeName() {
        return variant() == OssiferousVariant.COMMON ? super.getTypeName()
                : Component.translatable("entity.maledict.ossiferous." + variant().id);
    }

    public void adoptLocalVariant() {
        var local = OssiferousVariant.local(level().getBiome(blockPosition()));
        entityData.set(VARIANT, local.id);
        if (local == OssiferousVariant.SALT) getAttribute(Attributes.ARMOR).setBaseValue(8);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        SpawnGroupData group, CompoundTag tag) {
        if (reason == MobSpawnType.NATURAL && random.nextInt(5) != 0) adoptLocalVariant();
        return super.finalizeSpawn(level, difficulty, reason, group, tag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Variant", variant().id);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(VARIANT, OssiferousVariant.byId(tag.getString("Variant")).id);
        if (variant() == OssiferousVariant.SALT && !tag.contains("Attributes")) {
            getAttribute(Attributes.ARMOR).setBaseValue(8);
        }
    }

    protected float spikeDamage() {return 4;}

    public boolean spikePassesThrough(Entity target) {return false;}

    protected boolean accelerated() { return false; }

    public int phase() {
        return entityData.get(PHASE);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new VolleyGoal());
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.85));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (phase() < 0) entityData.set(PHASE, phase() + 1);
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        Vec3 origin = source.getSourcePosition();
        if (phase() > 0 && source.is(DamageTypeTags.IS_PROJECTILE) && origin != null
                && Vec3.directionFromRotation(0, yBodyRot).dot(origin.subtract(position())) > 0) {
            damage *= variant() == OssiferousVariant.SALT ? 0.3F : 0.5F;
        }
        return super.hurt(source, damage);
    }

    private final class VolleyGoal extends Goal {
        private LivingEntity aim;
        private int closeTicks;
        private int meleeCooldown;

        private VolleyGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public boolean canUse() {
            return getTarget() != null && getTarget().isAlive();
        }

        @Override
        public void stop() {
            getNavigation().stop();
            cancel();
            closeTicks = 0;
        }

        private void cancel() {
            aim = null;
            if (phase() > 0) entityData.set(PHASE, 0);
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            if (meleeCooldown > 0) meleeCooldown--;
            getLookControl().setLookAt(target, 30, 30);
            double distance = distanceToSqr(target);
            boolean visible = hasLineOfSight(target);
            if (distance >= 36 || !visible) closeTicks = 0;
            if (!visible || distance > 196) {
                cancel();
                getNavigation().moveTo(target, 1.05);
                return;
            }
            getNavigation().stop();
            lookAt(target, 30, 30);
            setYBodyRot(getYRot());
            if (distance < 36) {
                cancel();
                getMoveControl().strafe(-0.8F, 0);
                if (++closeTicks >= 8 && distance <= 5 && meleeCooldown == 0) {
                    swing(InteractionHand.MAIN_HAND);
                    doHurtTarget(target);
                    meleeCooldown = accelerated() ? 16 : 24;
                }
                return;
            }
            if (aim != target) cancel();
            if (phase() < 0 || meleeCooldown > 0) return;
            if (phase() == 0) {
                aim = target;
                entityData.set(PHASE, WINDUP);
                playSound(SoundEvents.SKELETON_STEP, 1, 0.6F);
            } else if (phase() > 1) {
                entityData.set(PHASE, phase() - 1);
            } else {
                BoneArrow spike = BoneArrow.spike(Ossiferous.this);
                spike.setPos(getX(), getEyeY(), getZ());
                Vec3 direction = target.getBoundingBox().getCenter().subtract(spike.position());
                float speed = variant() == OssiferousVariant.GRIT ? 1.55F * 1.35F : 1.55F;
                spike.shoot(direction.x, direction.y, direction.z, speed, 0);
                level().addFreshEntity(spike);
                playSound(SoundEvents.SKELETON_SHOOT, 1, 0.75F);
                entityData.set(PHASE, accelerated() ? -REGROW / 2 : -REGROW);
                aim = null;
            }
        }
    }
}
