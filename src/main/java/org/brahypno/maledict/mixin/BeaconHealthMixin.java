package org.brahypno.maledict.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.maledict.common.beacon.BeaconPowers;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Forge damage events precede the health write. Read the published value, including ledger mirrors.
@Mixin(LivingEntity.class)
abstract class BeaconHealthMixin {
    @Shadow @Final private static EntityDataAccessor<Float> DATA_HEALTH_ID;
    @Inject(method="onSyncedDataUpdated",at=@At("TAIL"))
    private void maledict$health(EntityDataAccessor<?> key,CallbackInfo ci) {
        if (key==DATA_HEALTH_ID) {
            LivingEntity entity=(LivingEntity)(Object)this;
            float health = entity.getEntityData().get(DATA_HEALTH_ID);
            BeaconPowers.observeHealth(entity, health);
            org.brahypno.maledict.common.erosion.Erosion.health(entity, health);
        }
    }
}
