package org.brahypno.maledict.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusEldritchAbsorption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge has no absorption write event. Damage events miss attribute clamps and direct setter calls. */
@Mixin(LivingEntity.class)
public abstract class IncursusAbsorptionMixin {
    @Inject(method = "setAbsorptionAmount", at = @At("RETURN"))
    private void maledict$trimEldritchReserve(float amount, CallbackInfo callback) {
        IncursusEldritchAbsorption.trimReserve((LivingEntity) (Object) this);
    }
}
