package org.brahypno.maledict.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.world.entity.item.ItemEntity;
import org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class LoverAltarResultMixin {
    // NeoForge has no cancellable per-drop render event. Item transforms lack the entity ID and
    // cannot replace vanilla bobbing for just the newly crafted axe.
    @Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void maledict$showAxe(ItemEntity item, float yaw, float partial, PoseStack poses,
                                  MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (IncursusAltarEffects.renderResult(item, partial, poses, buffers)) {
            ci.cancel();
        }
    }
}
