package org.brahypno.maledict.client.item.curio.midheaven;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public final class LunarMidheavenRenderer implements ICurioRenderer {
    // Match the side panels' 0.25 px clearance around a 10 px helmet.
    private static final float VEIL_FRONT = 3.12F;
    private static final float VEIL_BACK = 12.7F;
    private static final float HELMET_DEPTH_SCALE = 10.5F / (VEIL_BACK - VEIL_FRONT);
    private static final float CENTER_OFFSET = (8F - (VEIL_FRONT + VEIL_BACK) / 2F) / 16F;

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext slotContext, PoseStack poseStack, RenderLayerParent<T, M> parent,
            MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount,
            float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (parent.getModel() instanceof HeadedModel model) {
            LivingEntity wearer = slotContext.entity();
            poseStack.pushPose();
            model.getHead().translateAndRotate(poseStack);
            if (wearer.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ArmorItem armor
                    && armor.getType() == ArmorItem.Type.HELMET) {
                poseStack.scale(1F, 1F, HELMET_DEPTH_SCALE);
                poseStack.translate(0, 0, CENTER_OFFSET);
            }
            CustomHeadLayer.translateToHead(poseStack, false);
            Minecraft.getInstance().getItemRenderer().renderStatic(wearer, stack, ItemDisplayContext.HEAD,
                    false, poseStack, buffers, wearer.level(), light, OverlayTexture.NO_OVERLAY, wearer.getId());
            poseStack.popPose();
        }
    }
}
