package org.brahypno.maledict.common.entity.ossiferous;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictItems;

public final class BoneArrow extends AbstractArrow {
    private static final EntityDataAccessor<String> VARIANT =
            SynchedEntityData.defineId(BoneArrow.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> SPIKE =
            SynchedEntityData.defineId(BoneArrow.class, EntityDataSerializers.BOOLEAN);

    public BoneArrow(EntityType<? extends BoneArrow> type, Level level) {
        super(type, level);
    }

    private BoneArrow(Level level, LivingEntity shooter, ItemStack ammo, ItemStack weapon) {
        super(MaledictEntities.BONE_ARROW.get(), shooter, level, ammo, weapon);
    }

    static BoneArrow spike(Ossiferous owner) {
        BoneArrow arrow = new BoneArrow(owner.level(), owner, MaledictItems.BONE_ARROW.get().getDefaultInstance(), null);
        arrow.setSpike();
        arrow.setBaseDamage(owner.spikeDamage());
        arrow.entityData.set(VARIANT, owner.variant().id);
        return arrow;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (isSpike() && getOwner() instanceof Ossiferous shooter && shooter.spikePassesThrough(target)) return false;
        return super.canHitEntity(target);
    }

    private void setSpike() {
        entityData.set(SPIKE, true);
        setNoGravity(true);
        pickup = Pickup.DISALLOWED;
    }

    public boolean isSpike() {
        return entityData.get(SPIKE);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SPIKE, false);
        builder.define(VARIANT, OssiferousVariant.COMMON.id);
    }

    public OssiferousVariant variant() {
        return OssiferousVariant.byId(entityData.get(VARIANT));
    }

    @Override
    protected Component getTypeName() {
        return isSpike() ? Component.translatable("entity.maledict.bone_spike") : super.getTypeName();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return isSpike() ? ItemStack.EMPTY : MaledictItems.BONE_ARROW.get().getDefaultInstance();
    }

    @Override
    public void tick() {
        super.tick();
        if (isSpike() && tickCount > 60) discard();
    }

    @Override
    protected void onHit(HitResult hit) {
        if (!isSpike()) {
            super.onHit(hit);
            return;
        }
        if (!level().isClientSide) {
            if (hit instanceof EntityHitResult entityHit) {
                var target = entityHit.getEntity();
                if (target.hurt(damageSources().arrow(this, getOwner()), (float) getBaseDamage()) && target instanceof LivingEntity living) {
                    switch (variant()) {
                        case FROST -> living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80), getOwner());
                        case MARSH -> living.addEffect(new MobEffectInstance(MobEffects.POISON, 60), getOwner());
                    }
                }
            }
            discard();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Spike", isSpike());
        if (isSpike()) tag.putString("Variant", variant().id);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("Spike")) {
            setSpike();
            entityData.set(VARIANT, OssiferousVariant.byId(tag.getString("Variant")).id);
        }
    }

    public static final class Ammo extends ArrowItem {
        public Ammo() {
            super(new Properties());
        }

        @Override
        public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter, ItemStack weapon) {
            return new BoneArrow(level, shooter, stack.copyWithCount(1), weapon);
        }
    }
}
