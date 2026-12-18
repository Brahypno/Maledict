package org.brahypno.maledict.common.entity.carnal;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.registry.MaledictSounds;

public final class Carnal extends Monster {
    private int landingTick = -20;

    public Carnal(EntityType<? extends Carnal> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.FOLLOW_RANGE, 20);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.28F) {
            @Override public boolean canUse() {
                return super.canUse() && getTarget() != null && hasLineOfSight(getTarget());
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.08, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getAmbientSound() { return MaledictSounds.CARNAL_AMBIENT.get(); }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return MaledictSounds.CARNAL_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return MaledictSounds.CARNAL_DEATH.get(); }

    @Override public void tick() {
        boolean grounded = onGround();
        super.tick();
        if (level().isClientSide && !grounded && onGround()) landingTick = tickCount;
    }

    public int landingTick() { return landingTick; }
}
