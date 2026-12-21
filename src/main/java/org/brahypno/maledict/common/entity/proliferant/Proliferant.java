package org.brahypno.maledict.common.entity.proliferant;

import net.minecraft.nbt.CompoundTag;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.phys.Vec3;

public class Proliferant extends Monster {
    public static final int WINDUP = 12;
    private static final byte RAISE = 61;
    private static final byte FEED = 62;
    private int meals;
    private int rest;
    private int recovered;
    private int windup;
    private LivingEntity victim;
    public int attackTicks;
    public int feedingTicks;

    public Proliferant(EntityType<? extends Proliferant> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    @Override
    public MobType getMobType() {
        return VicissitudeBossEntity.VICISSITUDE;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 24).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.215).add(Attributes.KNOCKBACK_RESISTANCE, 0.15)
                .add(Attributes.FOLLOW_RANGE, 24);
    }

    protected boolean accelerated() { return false; }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1, true) {
            @Override
            protected int getAttackInterval() {
                return accelerated() ? 14 : super.getAttackInterval();
            }

            @Override
            protected void checkAndPerformAttack(LivingEntity target, double distance) {
                if (distance <= getAttackReachSqr(target) && isTimeToAttack() && getSensing().hasLineOfSight(target)) {
                    resetAttackCooldown();
                    victim = target;
                    windup = WINDUP;
                    level().broadcastEntityEvent(Proliferant.this, RAISE);
                }
            }
        });
        goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.85));
        goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Proliferant.class, 400, true, false,
                other -> other != this && distanceToSqr(other) <= 64));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (windup > 0 && --windup == 0) {
            strike(victim);
            victim = null;
        }
        if (getTarget() != null || hurtTime > 0) {
            rest = 0;
            recovered = 0;
        } else if (recovered < 4 && getHealth() < getMaxHealth() && ++rest >= 100) {
            heal(1);
            recovered++;
            rest = 0;
        }
    }

    private void strike(LivingEntity target) {
        if (!target.isAlive() || target != getTarget() || distanceToSqr(target) > 5
                || !hasLineOfSight(target)) return;
        Vec3 from = getEyePosition();
        Vec3 to = target.getBoundingBox().getCenter();
        LivingEntity hit = target;
        double nearest = from.distanceToSqr(to);
        for (Proliferant other : level().getEntitiesOfClass(Proliferant.class, getBoundingBox().inflate(2.5))) {
            if (other == this || other == target || !other.isAlive() || isAlliedTo(other)) continue;
            var intersection = other.getBoundingBox().clip(from, to);
            if (intersection.isPresent() && from.distanceToSqr(intersection.get()) < nearest) {
                nearest = from.distanceToSqr(intersection.get());
                hit = other;
            }
        }
        doHurtTarget(hit);
    }

    @Override
    public boolean doHurtTarget(Entity hit) {
        boolean damaged = super.doHurtTarget(hit);
        if (damaged && hit instanceof Proliferant other && other.isDeadOrDying()) {
            level().broadcastEntityEvent(this, FEED);
            playSound(SoundEvents.GENERIC_EAT, 1, 0.65F);
            if (meals < 2) {
                meals++;
                getAttribute(Attributes.MAX_HEALTH).setBaseValue(24 + 2 * meals);
                getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(4 + 0.5 * meals);
                heal(2);
            }
        }
        return damaged;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == RAISE) attackTicks = WINDUP + 6;
        else if (id == FEED) feedingTicks = 20;
        else super.handleEntityEvent(id);
    }

    @Override
    public void tick() {
        super.tick();
        if (attackTicks > 0) attackTicks--;
        if (feedingTicks > 0) feedingTicks--;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Meals", meals);
        tag.putInt("Recovered", recovered);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        meals = tag.getInt("Meals");
        recovered = tag.getInt("Recovered");
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ZOMBIE_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ZOMBIE_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ZOMBIE_DEATH; }
}
