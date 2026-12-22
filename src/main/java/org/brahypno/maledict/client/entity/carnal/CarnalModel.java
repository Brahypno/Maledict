package org.brahypno.maledict.client.entity.carnal;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.carnal.Carnal;

final class CarnalModel extends HierarchicalModel<Carnal> {
    private final ModelPart root, trunk, mantle, lid, arm, wrist, pad, fold;
    private final ModelPart[] thighs = new ModelPart[2], shins = new ModelPart[2], feet = new ModelPart[2];

    CarnalModel() {
        var mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var body = base.addOrReplaceChild("trunk", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -5, -3, 8, 7, 6)
                .texOffs(30, 0).addBox(-6, -14, -4, 11, 10, 8)
                .texOffs(70, 0).addBox(-5, -16, -2, 8, 3, 6)
                .texOffs(0, 52).addBox(-4, -11, 2, 10, 8, 4)
                .texOffs(100, 0).addBox(-2, -13, 3, 3, 9, 2), PartPose.offset(0, 11, 0));
        body.addOrReplaceChild("mantle", CubeListBuilder.create().texOffs(0, 20)
                .addBox(-3, -2, -3, 6, 5, 6)
                .texOffs(70, 0).addBox(-7, -1, -2, 8, 3, 6), PartPose.offset(2, -14, 1));
        // The cleft opens along a fold in the chest.
        body.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(26, 20)
                .addBox(-3.5F, -1, -2, 7, 2, 3), PartPose.offsetAndRotation(0, -12, -4, 0, 0, -0.28F));
        var large = body.addOrReplaceChild("arm", CubeListBuilder.create()
                .texOffs(48, 20).addBox(-3, -3, -3, 6, 9, 6)
                .texOffs(74, 20).addBox(-2, 5, -2, 4, 4, 4),
                PartPose.offset(-7, -12, 0));
        var fore = large.addOrReplaceChild("wrist", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-2.5F, -1, -2.5F, 5, 9, 5)
                .texOffs(22, 37).addBox(-3, 7, -2, 6, 4, 4), PartPose.offset(0, 8, 0));
        fore.addOrReplaceChild("pad", CubeListBuilder.create()
                .texOffs(30, 52).addBox(-3.5F, -1, -3, 7, 5, 6)
                .texOffs(58, 52).addBox(-2.5F, 3, -2, 5, 3, 4), PartPose.offset(0, 10, 0));
        body.addOrReplaceChild("fold", CubeListBuilder.create()
                .texOffs(78, 52).addBox(-2, -2, -3, 5, 6, 6)
                .texOffs(92, 20).addBox(-1, 3, -2, 3, 8, 4)
                .texOffs(108, 20).addBox(0, 1, -4, 3, 6, 3), PartPose.offset(5, -10, 0));
        for (int i = 0; i < 2; i++) {
            var thigh = base.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                    .texOffs(60, 37).addBox(-2, -1, -2.5F, 4, 7, 5),
                    PartPose.offset(i == 0 ? -2.6F : 2.6F, 11, 0));
            var shin = thigh.addOrReplaceChild("shin", CubeListBuilder.create()
                    .texOffs(80, 37).addBox(-1.5F, -1, -1.5F, 3, 7, 3), PartPose.offset(0, 5, 0));
            shin.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(96, 37)
                    .addBox(-2, 0, -2.8F, 4, 3, 6), PartPose.offset(0, 6, 0));
        }
        root = LayerDefinition.create(mesh, 128, 64).bakeRoot();
        trunk = root.getChild("trunk");
        mantle = trunk.getChild("mantle");
        lid = trunk.getChild("lid");
        arm = trunk.getChild("arm");
        wrist = arm.getChild("wrist");
        pad = wrist.getChild("pad");
        fold = trunk.getChild("fold");
        for (int i = 0; i < 2; i++) {
            thighs[i] = root.getChild("leg" + i);
            shins[i] = thighs[i].getChild("shin");
            feet[i] = shins[i].getChild("foot");
        }
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Carnal mob, float walk, float speed, float time, float yaw, float pitch) {
        float stride = walk * 0.76F;
        float pace = Mth.clamp(speed * 1.25F, 0, 1);
        float sway = Mth.cos(stride) * pace;
        float breath = Mth.sin(time * 0.12F);
        float reach = Mth.sin(Mth.sqrt(attackTime) * Mth.PI);
        float hurt = Mth.sin(mob.hurtTime * Mth.PI / 10);
        float air = mob.onGround() || mob.isInWater() ? 0 : 1;
        float land = Math.max(0, 1 - (time - mob.landingTick()) / 6);
        float drop = land * 2.3F + Math.abs(sway) * 0.78F;
        trunk.y = 10.8F + drop + 0.28F * breath;
        trunk.z = -reach * 1.3F;
        trunk.xRot = 0.2F + 0.11F * pace + air * 0.36F + 0.12F * land - hurt * 0.26F;
        trunk.yRot = Mth.clamp(yaw * Mth.DEG_TO_RAD, -0.65F, 0.65F) * 0.58F - 0.34F * reach + 0.16F * sway;
        trunk.zRot = -0.115F + sway * 0.105F + hurt * 0.2F;
        mantle.yRot = 0.23F + 0.09F * Mth.sin(time * 0.19F);
        mantle.zRot = 0.42F + 0.04F * breath;
        mantle.xRot = -0.12F + breath * 0.06F + pitch * 0.008F;
        lid.xRot = -0.16F + 0.09F * breath - 0.52F * reach - 0.32F * air + hurt * 0.42F;
        arm.zRot = 0.22F + 0.07F * breath + 0.34F * reach;
        arm.xRot = -0.17F + sway * 0.41F - air * 1.38F - 1.32F * reach + 0.42F * hurt;
        arm.yRot = -0.31F * reach;
        wrist.xRot = -0.45F - 0.14F * breath - 0.15F * sway - 0.35F * land;
        pad.xRot = 0.36F - 0.64F * reach + 0.12F * breath;
        pad.zRot = -0.21F + 0.16F * sway;
        fold.xRot = -0.31F - 0.24F * sway + air * 0.48F + reach * 0.32F;
        fold.zRot = 0.14F + 0.08F * breath - 0.25F * hurt;
        for (int i = 0; i < 2; i++) {
            float phase = stride + i * Mth.PI;
            float lift = Math.max(0, Mth.sin(phase)) * pace;
            float angle = -0.28F - Mth.cos(phase) * pace * 0.68F - land * 0.35F - (i == 0 ? air : 0);
            float bend = 0.54F + lift * 0.67F + 0.73F * land + 0.48F * air;
            thighs[i].xRot = angle;
            shins[i].xRot = bend;
            feet[i].xRot = -angle - bend + 0.36F * air;
            thighs[i].y = 21 - 5 * Mth.cos(angle) - 6 * Mth.cos(angle + bend) - 1.85F * lift;
        }
    }
}
