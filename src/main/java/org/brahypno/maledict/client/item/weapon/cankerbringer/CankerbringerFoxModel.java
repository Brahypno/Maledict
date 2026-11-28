package org.brahypno.maledict.client.item.weapon.cankerbringer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.FoxModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Fox;
import org.brahypno.maledict.Maledict;

final class CankerbringerFoxModel extends FoxModel<Fox> {
    static final RenderType FUR = RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/fox/fox.png"));
    static final RenderType JAW = RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/cankerbringer_fox_jaw.png"));

    private final ModelPart jaw;

    CankerbringerFoxModel(ModelPart vanillaFox) {
        super(vanillaFox);
        MeshDefinition mesh = new MeshDefinition();
        // The vanilla snout ends at y=4.01. Pivot the jaw just under it at the front of the head.
        mesh.getRoot().addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.0F, 0.0F, -3.0F, 4.0F, 1.0F, 3.0F), PartPose.offset(1.0F, 4.02F, -4.9F));
        jaw = LayerDefinition.create(mesh, 16, 8).bakeRoot().getChild("jaw");
        jaw.xRot = 36.0F * Mth.DEG_TO_RAD;
    }

    void renderJaw(PoseStack poseStack, VertexConsumer vertices, int light, int overlay, float alpha) {
        poseStack.pushPose();
        moveToHead(poseStack);
        jaw.render(poseStack, vertices, light, overlay, 1.0F, 1.0F, 1.0F, alpha);
        poseStack.popPose();
    }

    void moveToHead(PoseStack poseStack) {
        if (young) {
            // Match the head pass in vanilla FoxModel's AgeableListModel.
            poseStack.scale(0.75F, 0.75F, 0.75F);
            poseStack.translate(0.0F, 8.0F / 16.0F, 3.35F / 16.0F);
        }
        head.translateAndRotate(poseStack);
    }
}
