package org.brahypno.maledict.client.entity.remnant;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import org.brahypno.maledict.common.entity.remnant.MindlessRemnant;

final class MindlessRemnantModel extends HierarchicalModel<MindlessRemnant> implements ArmedModel {
    private final ModelPart root, torso, head, right, left, apron, tail;
    private final ModelPart[] legs = new ModelPart[2], shins = new ModelPart[2];

    MindlessRemnantModel() {
        var mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var body = base.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -12, -2.5F, 8, 13, 5)
                .texOffs(28, 0).addBox(-4.5F, -3, -3, 9, 2, 6)
                .texOffs(60, 0).addBox(-4.5F, -13, -3, 9, 4, 7)
                .texOffs(94, 0).addBox(-4, -10, 2, 7, 6, 3), PartPose.offset(0, 12, 0));
        var skull = body.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-3.5F, -7, -4, 7, 8, 7)
                .texOffs(30, 20).addBox(-4, -3, -4.5F, 8, 3, 8)
                .texOffs(64, 20).addBox(-4, -7.5F, -3, 8, 2, 7),
                PartPose.offset(0, -11.8F, -1.9F));
        skull.addOrReplaceChild("crust", CubeListBuilder.create()
                .texOffs(96, 20).addBox(-1, -3, -1.5F, 3, 5, 4)
                .texOffs(112, 20).addBox(-0.5F, -5, 0, 2, 3, 2),
                PartPose.offsetAndRotation(3, -4, -1, -0.22F, 0.1F, 0.28F));
        body.addOrReplaceChild("right", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-3, -2, -2, 4, 13, 4)
                .texOffs(18, 38).addBox(-3.5F, 4, -2.5F, 5, 4, 5), PartPose.offset(-5, -10, 0));
        var arm = body.addOrReplaceChild("left", CubeListBuilder.create()
                .texOffs(40, 38).addBox(-1, -2, -2, 4, 13, 4)
                .texOffs(58, 38).addBox(-1.5F, -3, -3, 6, 5, 6), PartPose.offset(5, -10, 0));
        arm.addOrReplaceChild("salt", CubeListBuilder.create()
                .texOffs(96, 20).addBox(-1, -3, -2, 3, 5, 4)
                .texOffs(112, 20).addBox(1, -2, -1, 2, 3, 2),
                PartPose.offsetAndRotation(2, -2, 0, -0.35F, 0.1F, 0.4F));
        body.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(84, 38).addBox(-4, 0, -1, 6, 7, 1)
                .texOffs(100, 38).addBox(2, 0, -1, 2, 4, 1), PartPose.offset(0, -1.2F, -2.8F));
        body.addOrReplaceChild("tail", CubeListBuilder.create()
                .texOffs(108, 38).addBox(-3, 0, 0, 7, 9, 1), PartPose.offset(0, -2, 2.7F));
        for (int i = 0; i < 2; i++) {
            var leg = base.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                    .texOffs(0, 58).addBox(-2, 0, -2, 4, 6, 4), PartPose.offset(i == 0 ? -2.2F : 2.2F, 12, 0));
            leg.addOrReplaceChild("shin", CubeListBuilder.create()
                    .texOffs(i == 0 ? 18 : 36, 58).addBox(-2, 0, -2, 4, 7, 4)
                    .texOffs(54, 58).addBox(-2, 5, -3, 4, 2, 5, new CubeDeformation(0.06F)),
                    PartPose.offset(0, 5, 0));
        }
        root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        torso = root.getChild("torso");
        head = torso.getChild("head");
        right = torso.getChild("right");
        left = torso.getChild("left");
        apron = torso.getChild("apron");
        tail = torso.getChild("tail");
        for (int i = 0; i < 2; i++) {
            legs[i] = root.getChild("leg" + i);
            shins[i] = legs[i].getChild("shin");
        }
    }

    @Override public ModelPart root() { return root; }

    @Override public void translateToHand(HumanoidArm side, PoseStack pose) {
        torso.translateAndRotate(pose);
        (side == HumanoidArm.RIGHT ? right : left).translateAndRotate(pose);
    }

    @Override public void setupAnim(MindlessRemnant mob, float walk, float speed, float age, float yaw, float pitch) {
        float phase = walk * 0.68F;
        float pace = Math.min(1, speed * 1.5F);
        float sway = Mth.cos(phase) * pace;
        float breath = Mth.sin(age * 0.086F);
        float hit = Mth.sin(mob.hurtTime * Mth.PI / 10);
        float swing = Mth.sin(Mth.sqrt(attackTime) * Mth.PI);
        // Idle hands repeat a worn-out gesture while the head lags behind.
        boolean rightHanded = mob.getMainArm() == HumanoidArm.RIGHT;
        float sign = rightHanded ? 1 : -1;
        float habit = Math.max(0, Mth.sin(age * 0.082F + mob.getId())) * (1 - pace) * (1 - swing);
        if (mob.isAggressive() || mob.getMainHandItem().isEmpty()) habit = 0;
        torso.y = 12 + 0.55F * Math.abs(sway) + 0.55F * swing + 0.14F * breath;
        torso.xRot = 0.19F + 0.15F * pace + 0.26F * swing - 0.28F * hit;
        torso.yRot = 0.14F * sway - sign * (0.46F * swing + 0.13F * habit);
        torso.zRot = -0.075F + 0.08F * sway + 0.1F * hit;
        head.xRot = -0.05F + pitch * Mth.DEG_TO_RAD + habit * 0.32F - 0.18F * swing;
        head.yRot = yaw * Mth.DEG_TO_RAD * 0.76F - sign * 0.28F * habit;
        head.zRot = 0.16F + 0.05F * breath;
        ModelPart grip = rightHanded ? right : left;
        ModelPart other = rightHanded ? left : right;
        grip.xRot = -0.54F + sign * sway * 0.31F - 0.86F * habit - 1.85F * swing + 0.32F * hit;
        grip.yRot = sign * (-0.21F * habit - 0.32F * swing);
        grip.zRot = sign * (0.19F - 0.3F * habit + 0.34F * swing);
        other.xRot = -0.22F - sign * sway * 0.58F - 0.88F * habit + 0.38F * swing;
        other.yRot = sign * 0.25F * habit;
        other.zRot = sign * (-0.18F + 0.48F * habit);
        apron.xRot = -0.36F - 0.45F * Math.abs(sway) - 0.32F * swing;
        tail.xRot = 0.13F + 0.48F * pace + 0.1F * breath + 0.16F * sway;
        for (int i = 0; i < 2; i++) {
            float stride = phase + i * Mth.PI;
            float lift = Math.max(0, Mth.sin(stride)) * pace;
            float angle = -0.14F - Mth.cos(stride) * pace * 0.62F;
            float bend = 0.26F + 0.5F * lift;
            legs[i].xRot = angle;
            shins[i].xRot = bend;
            legs[i].y = 24 - 5 * Mth.cos(angle) - 7 * Mth.cos(angle + bend) - 1.7F * lift;
        }
    }
}
