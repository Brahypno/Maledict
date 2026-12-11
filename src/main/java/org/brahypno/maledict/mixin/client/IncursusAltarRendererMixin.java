package org.brahypno.maledict.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.client.renderer.block.SpiritAltarRenderer;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SpiritAltarRenderer.class, remap = false)
public abstract class IncursusAltarRendererMixin {
    // The altar inventories have no hook for positioning or fading individual display stacks.
    @Inject(method = "render(Lcom/sammy/malum/common/block/curiosities/spirit_altar/SpiritAltarBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
            at = @At("HEAD"), cancellable = true)
    private void maledict$renderIncursusInfusion(SpiritAltarBlockEntity altar, float partialTick, PoseStack pose,
                                                MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        if (IncursusAltarEffects.renderItems(altar, partialTick, pose, buffers, light, overlay)) {
            ci.cancel();
        }
    }
}
