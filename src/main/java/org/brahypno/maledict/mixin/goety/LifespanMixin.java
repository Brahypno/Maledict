package org.brahypno.maledict.mixin.goety;

import com.Polarice3.Goety.api.entities.IOwned;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.brahypno.maledict.compat.goety.GoetyEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = IOwned.class, remap = false)
public interface LifespanMixin {
    // Several servants discard on both expiry and dismissal. Only this call identifies expiry.
    @WrapOperation(method = "ownedTick", at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/api/entities/IOwned;lifeSpanDamage()V"))
    private void maledict$expiry(IOwned servant, Operation<Void> original) {
        original.call(servant);
        GoetyEvents.expired(servant);
    }
}
