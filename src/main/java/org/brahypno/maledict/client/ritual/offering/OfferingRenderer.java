package org.brahypno.maledict.client.ritual.offering;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import org.brahypno.maledict.common.ritual.offering.OfferingPedestal;

public final class OfferingRenderer implements BlockEntityRenderer<OfferingPedestal> {
    private final ItemRenderer renderer;

    public OfferingRenderer(BlockEntityRendererProvider.Context context) {
        renderer = context.getItemRenderer();
    }

    @Override
    public void render(OfferingPedestal table, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        ItemStack stack = table.stack();
        if (stack.isEmpty() || table.getLevel() == null)
            return;
        float time = table.getLevel().getGameTime() % 2400 + partialTick;
        if (table.owner() != null) {
            LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()),
                    new AABB(.09, .95, .09, .91, .98, .91), 1F, .74F, .22F, 1F);
            if (table.getLevel().getBlockEntity(table.owner()) instanceof TotemBaseBlockEntity base) {
                Vec3 offset = Vec3.atLowerCornerOf(table.owner().subtract(table.getBlockPos()));
                drawOffering(pose, buffers.getBuffer(SparkRenderState.TYPE), offset, base.isSoulwood, time);
            }
        }
        pose.pushPose();
        pose.translate(.5, 1.28 + .035 * Math.sin(time * Math.PI / 30), .5);
        pose.mulPose(Axis.YP.rotationDegrees(time * 1.5F));
        pose.scale(.6F, .6F, .6F);
        renderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers, table.getLevel(), 0);
        pose.popPose();
    }

    private static void drawOffering(PoseStack pose, VertexConsumer light, Vec3 offset, boolean dark, float time) {
        int tint = dark ? 0xAD68FF : 0x48FFD5;
        int core = dark ? 0xF9C4FF : 0xFFE799;
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
        double turn = time * Math.PI / (dark ? -30 : 30);
        // Two orbiting sparks trace the rim.
        for (int i = 0; i < 32; i++) {
            double angle = turn + i * Math.PI / 16;
            float strength = 1 - (i % 16) / 16F;
            pose.pushPose();
            pose.translate(.5 + .46 * Math.cos(angle), 1.05 + .07 * Math.sin(angle * 2), .5 + .46 * Math.sin(angle));
            pose.mulPose(camera);
            spark(light, pose.last().pose(), tint, core, .058F * strength);
            pose.popPose();
        }
        // The offset points from the offering to the pole. Lead with the bright tip and delay its tail.
        for (int i = 0; i < 12; i++) {
            double progress = ((time + 24 - i * .65) % 24) / 16;
            if (progress >= 1)
                continue;
            double t = 1 - progress;
            double arc = Math.sin(t * Math.PI);
            double twist = .06 * arc * Math.sin(turn + 4 * Math.PI * t);
            pose.pushPose();
            pose.translate(.5 + offset.x * t - offset.z * twist, 1.3 + .3 * t + .76 * arc,
                    .5 + offset.z * t + offset.x * twist);
            pose.mulPose(camera);
            spark(light, pose.last().pose(), tint, core, .095F * (1 - i / 12F));
            pose.popPose();
        }
    }

    private static void spark(VertexConsumer light, Matrix4f matrix, int tint, int core, float size) {
        diamond(light, matrix, size * 2.5F, tint | 0x45000000);
        diamond(light, matrix, size, core | 0xEE000000);
    }

    private static void diamond(VertexConsumer light, Matrix4f matrix, float size, int color) {
        light.vertex(matrix, -size, 0, 0).color(color).endVertex();
        light.vertex(matrix, 0, -size * 1.5F, 0).color(color).endVertex();
        light.vertex(matrix, size, 0, 0).color(color).endVertex();
        light.vertex(matrix, 0, size * 1.5F, 0).color(color).endVertex();
    }

    private static final class SparkRenderState extends RenderStateShard {
        private static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_offering", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE));

        private SparkRenderState() {
            super("maledict_offering", () -> {}, () -> {});
        }
    }
}
