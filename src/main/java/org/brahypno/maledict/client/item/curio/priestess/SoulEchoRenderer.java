package org.brahypno.maledict.client.item.curio.priestess;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import org.brahypno.maledict.common.item.curio.priestess.SoulEchoEntity;

import java.util.IdentityHashMap;
import java.util.Map;

/** Reuses the actual body's model, textures, scale, and layers at the stationary echo anchor. */
public final class SoulEchoRenderer extends EntityRenderer<SoulEchoEntity> {
    private static final Map<RenderType, RenderType> TRANSLUCENT_TYPES = new IdentityHashMap<>();

    public SoulEchoRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0;
    }

    @Override
    public void render(SoulEchoEntity echo, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        LivingEntity body = echo.visualBody();
        if (body == null) return;

        float alpha = Math.min(1, echo.remainingTicks() / 10.0F) * 0.65F;
        pose.pushPose();
        // Living renderers read the body's rotation themselves; compensate so the anchor keeps its facing.
        float bodyYaw = Mth.rotLerp(partialTick, body.yBodyRotO, body.yBodyRot);
        pose.mulPose(Axis.YP.rotationDegrees(bodyYaw - echo.getYRot()));
        if (net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks"))
            buffers = org.brahypno.maledict.compat.irons.DenialSurface.colored(buffers);
        renderBody(body, yaw, partialTick, pose, buffers, alpha);
        pose.popPose();
    }

    public static void renderBody(LivingEntity body, float yaw, float partialTick, PoseStack pose,
                                  MultiBufferSource buffers, float alpha) {
        MultiBufferSource spectralBuffers = type -> new SoulEchoVertexConsumer(
                buffers.getBuffer(translucentType(type)), alpha);
        EntityRenderer<? super LivingEntity> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(body);
        renderer.render(body, yaw, partialTick, pose, spectralBuffers, 0xF000F0);
    }

    private static RenderType translucentType(RenderType original) {
        if (!original.format().equals(DefaultVertexFormat.NEW_ENTITY)) return original;
        return TRANSLUCENT_TYPES.computeIfAbsent(original, type -> new RenderType(
                "maledict_soul_echo", type.format(), type.mode(), type.bufferSize(), false, true,
                () -> {
                    // Preserve each layer's own texture and texture transform, then replace its surface shader.
                    type.setupRenderState();
                    RenderSystem.setShader(GameRenderer::getRendertypeEntityTranslucentEmissiveShader);
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    RenderSystem.disableCull();
                    RenderSystem.depthMask(false);
                },
                () -> {
                    RenderSystem.depthMask(true);
                    RenderSystem.enableCull();
                    RenderSystem.disableBlend();
                    type.clearRenderState();
                }) {});
    }

    @Override
    public ResourceLocation getTextureLocation(SoulEchoEntity echo) {
        LivingEntity body = echo.visualBody();
        return body == null ? InventoryMenu.BLOCK_ATLAS
                : entityRenderDispatcher.getRenderer(body).getTextureLocation(body);
    }
}
