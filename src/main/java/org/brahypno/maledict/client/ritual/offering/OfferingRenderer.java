package org.brahypno.maledict.client.ritual.offering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.brahypno.maledict.common.ritual.offering.OfferingPedestal;

public final class OfferingRenderer implements BlockEntityRenderer<OfferingPedestal> {
    private final ItemRenderer renderer;

    public OfferingRenderer(BlockEntityRendererProvider.Context context) {
        renderer = context.getItemRenderer();
    }

    @Override
    public void render(OfferingPedestal table, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (table.owner() != null){
            LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()),
                    new AABB(.09, .95, .09, .91, .98, .91), 1F, .74F, .22F, 1F);
        }
        ItemStack stack = table.stack();
        if (stack.isEmpty() || table.getLevel() == null)
            return;
        float time = table.getLevel().getGameTime() % 2400 + partialTick;
        pose.pushPose();
        pose.translate(.5, 1.28 + .035 * Math.sin(time * Math.PI / 30), .5);
        pose.mulPose(Axis.YP.rotationDegrees(time * 1.5F));
        pose.scale(.6F, .6F, .6F);
        renderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers, table.getLevel(), 0);
        pose.popPose();
    }
}
