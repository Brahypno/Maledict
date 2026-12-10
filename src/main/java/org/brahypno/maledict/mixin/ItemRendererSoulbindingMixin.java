package org.brahypno.maledict.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.client.ritual.soulbinding.SoulbindingEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererSoulbindingMixin {
    // Hand and living-render events run outside the model transform. Any bound tool can use a foreign model.
    // Sample the final held pose here without replacing models or their renderers.
    @Inject(method = "render", at = @At(value = "INVOKE", shift = At.Shift.AFTER, remap = false,
            target = "Lnet/neoforged/neoforge/client/ClientHooks;handleCameraTransforms(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemDisplayContext;Z)Lnet/minecraft/client/resources/model/BakedModel;"))
    private void maledict$sampleSoulbindingTool(ItemStack stack, ItemDisplayContext display, boolean leftHand,
                                               PoseStack pose, MultiBufferSource buffers, int light, int overlay,
                                               BakedModel model, CallbackInfo ci) {
        SoulbindingEffects.sampleHeldTool(stack, display, leftHand, pose.last().pose());
    }
}
