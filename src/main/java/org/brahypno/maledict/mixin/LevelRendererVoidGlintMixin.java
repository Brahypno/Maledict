package org.brahypno.maledict.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import org.brahypno.maledict.client.item.glint.VoidGlint;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererVoidGlintMixin {
    @Shadow @Final private RenderBuffers renderBuffers;

    // Draw against the item depth at the vanilla foil stage, before translucent chunks and particles.
    @Inject(method = "renderLevel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderType;entityGlint()Lnet/minecraft/client/renderer/RenderType;"))
    private void maledict$endVoidGlintBatch(CallbackInfo callback) {
        VoidGlint.endBatch(renderBuffers.bufferSource());
    }
}
