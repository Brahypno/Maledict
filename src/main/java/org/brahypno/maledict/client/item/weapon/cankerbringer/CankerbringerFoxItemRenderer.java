package org.brahypno.maledict.client.item.weapon.cankerbringer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.brahypno.maledict.common.item.weapon.cankerbringer.CankerbringerItem;

public final class CankerbringerFoxItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        private CankerbringerFoxItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new CankerbringerFoxItemRenderer(Minecraft.getInstance());
            }
            return renderer;
        }
    };

    private final CankerbringerFoxModel fox;
    private final ItemStack berries = new ItemStack(Items.SWEET_BERRIES);

    private CankerbringerFoxItemRenderer(Minecraft minecraft) {
        super(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
        fox = new CankerbringerFoxModel(minecraft.getEntityModels().bakeLayer(ModelLayers.FOX));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffers, int light, int overlay) {
        boolean icon = context == ItemDisplayContext.GUI;
        fox.young = !icon;
        poseStack.pushPose();
        if (icon) {
            // Center the vanilla head in the inventory slot, with enough space for the open jaw.
            poseStack.translate(0.5F, 0.5F + 18.2F / 16.0F, 0.5F + 6.5F / 16.0F);
        } else {
            // Put the center of the fox's torso into the hand after ItemRenderer's half-block offset.
            poseStack.translate(0.5F, context.firstPerson() ? 1.81F : 1.66F, 0.68F);
        }
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        var fur = ItemRenderer.getFoilBufferDirect(buffers, CankerbringerFoxModel.FUR, false, stack.hasFoil());
        if (icon) {
            fox.head.render(poseStack, fur, light, overlay);
        } else {
            fox.renderToBuffer(poseStack, fur, light, overlay, 0xFFFFFFFF);
        }
        if (CankerbringerItem.modelState(stack) == 2) {
            fox.renderJaw(poseStack, ItemRenderer.getFoilBufferDirect(buffers, CankerbringerFoxModel.JAW, false,
                    stack.hasFoil()), light, overlay, 0xFFFFFFFF);
            renderBerries(context, poseStack, buffers, light, overlay);
        }
        poseStack.popPose();
    }

    private void renderBerries(ItemDisplayContext context, PoseStack poseStack,
                               MultiBufferSource buffers, int light, int overlay) {
        poseStack.pushPose();
        fox.moveToHead(poseStack);
        boolean icon = context == ItemDisplayContext.GUI;
        float scale = icon ? 0.33F : 0.28F;
        if (context.firstPerson()) {
            // Show the cluster at the near corner of the muzzle when viewed from behind the fox.
            float side = context == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND ? 1.0F : -1.0F;
            poseStack.translate((1.0F + 1.75F * side) / 16.0F, 5.9F / 16.0F, -7.6F / 16.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(35.0F * side));
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F - 22.0F * side));
            scale = 0.34F;
        } else {
            poseStack.translate(1.0F / 16.0F, 5.2F / 16.0F, (icon ? -8.25F : -7.65F) / 16.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-40.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(165.0F));
        }
        poseStack.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(berries, ItemDisplayContext.NONE,
                light, overlay, poseStack, buffers, null, 0);
        poseStack.popPose();
    }
}
