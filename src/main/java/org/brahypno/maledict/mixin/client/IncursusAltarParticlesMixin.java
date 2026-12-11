package org.brahypno.maledict.mixin.client;

import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import com.sammy.malum.visual_effects.SpiritAltarParticleEffects;
import org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SpiritAltarParticleEffects.class, remap = false)
public abstract class IncursusAltarParticlesMixin {
    // Malum calls its passive effect directly, with no registration hook for a recipe-specific override.
    @Inject(method = "passiveSpiritAltarParticles", at = @At("HEAD"), cancellable = true)
    private static void maledict$replacePassiveEffect(SpiritAltarBlockEntity altar, CallbackInfo ci) {
        if (IncursusAltarEffects.renderPassive(altar)) {
            ci.cancel();
        }
    }
}
