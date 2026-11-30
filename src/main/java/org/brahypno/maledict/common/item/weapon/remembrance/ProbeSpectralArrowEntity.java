package org.brahypno.maledict.common.item.weapon.remembrance;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public final class ProbeSpectralArrowEntity extends SpectralArrow {
    private final ProbeArrowHit hit = new ProbeArrowHit();

    public ProbeSpectralArrowEntity(EntityType<? extends ProbeSpectralArrowEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!(level() instanceof ServerLevel level)) {
            super.onHitEntity(result);
            return;
        }
        hit.onEntity(level, this, result.getEntity(), random, this::doKnockback, this::doPostHurtEffects,
                     this::getHitGroundSoundEvent, this::getPickupItem);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && hit.canHit(target);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        hit.resetPiercing();
    }
}
