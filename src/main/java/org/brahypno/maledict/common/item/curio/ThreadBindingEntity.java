package org.brahypno.maledict.common.item.curio;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Spawned locally from the existing cast packet. No server tracking or interaction. */
public final class ThreadBindingEntity extends Entity {
    private LivingEntity target;
    private Vec3 attachment;

    public ThreadBindingEntity(EntityType<? extends ThreadBindingEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public void attach(LivingEntity body) {
        target = body;
        setPos(body.position());
        setOldPosAndRot();
    }

    public LivingEntity target() {
        return target;
    }

    /** Once the line lands, the knot turns with the target's torso. */
    public Vec3 direction(Vec3 towardCaster, float partial, boolean landed) {
        float yaw = Mth.rotLerp(partial, target.yBodyRotO, target.yBodyRot) * Mth.DEG_TO_RAD;
        if (attachment == null) {
            Vec3 direction = towardCaster.multiply(1, 0, 1).normalize();
            if (direction.lengthSqr() < 0.5) direction = new Vec3(0, 0, 1).yRot(-yaw);
            if (!landed) return direction;
            attachment = direction.yRot(yaw);
        }
        return attachment.yRot(-yaw);
    }

    @Override public void tick() {
        if (target == null || !target.isAlive() || tickCount > PuppetThreads.END) discard();
        else setPos(target.position());
    }

    @Override public boolean isAttackable() { return false; }
    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
}
