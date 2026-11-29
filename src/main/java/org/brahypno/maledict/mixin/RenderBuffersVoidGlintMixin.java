package org.brahypno.maledict.mixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import org.brahypno.maledict.client.item.glint.VoidGlint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Map;

@Mixin(RenderBuffers.class)
public abstract class RenderBuffersVoidGlintMixin {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/MultiBufferSource;immediateWithBuffers(Ljava/util/Map;Lcom/mojang/blaze3d/vertex/BufferBuilder;)Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;"), index = 0)
    private Map<RenderType, BufferBuilder> maledict$addVoidGlintBuffers(Map<RenderType, BufferBuilder> buffers) {
        VoidGlint.addFixedBuffers(buffers);
        return buffers;
    }
}
