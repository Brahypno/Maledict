package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.remnant.WitlessSmith;

final class WitlessSmithModel extends HierarchicalModel<WitlessSmith> {
    private final ModelPart root, body, mask, hammer, vise, skirt, right, left;

    WitlessSmithModel() {
        MeshDefinition mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var torso = base.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6, -14, -4, 12, 15, 8)
                .texOffs(42, 0).addBox(-7, -15, -5, 14, 6, 10)
                .texOffs(92, 0).addBox(-5, -12, 4, 10, 10, 5)
                .texOffs(0, 24).addBox(-6.5F, -3, -4.5F, 13, 3, 9)
                .texOffs(46, 24).addBox(-5, -10, -5.15F, 10, 7, 2)
                .texOffs(72, 24).addBox(-5, -19, 3, 4, 8, 4)
                .texOffs(90, 24).addBox(1, -17, 4, 4, 6, 4), PartPose.offset(0, 13, 0));
        torso.addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-4, -7, -5, 8, 9, 8)
                .texOffs(34, 38).addBox(-5, -6, -6, 10, 3, 9)
                .texOffs(74, 38).addBox(-3, -3, -6, 6, 6, 2)
                .texOffs(92, 38).addBox(-3, -8, -4, 6, 2, 6), PartPose.offset(0, -14, -3));
        torso.addOrReplaceChild("hammer", CubeListBuilder.create()
                .texOffs(0, 56).addBox(-4, -4, -4, 8, 9, 8)
                .texOffs(34, 56).addBox(-2.5F, 4, -2.5F, 5, 9, 5)
                .texOffs(56, 56).addBox(-4, 10, -5, 8, 8, 10)
                .texOffs(94, 56).addBox(-3, 11, -7, 6, 6, 3)
                .texOffs(94, 66).addBox(-3, 12, 5, 6, 4, 3)
                .texOffs(0, 76).addBox(-3, 7, -3, 6, 2, 6), PartPose.offset(-9, -12, 0));
        torso.addOrReplaceChild("vise", CubeListBuilder.create()
                .texOffs(26, 76).addBox(-3, -3, -3, 6, 12, 6)
                .texOffs(52, 76).addBox(-3.5F, 7, -3.1F, 7, 6, 6)
                .texOffs(80, 76).addBox(-3, 11, -3.85F, 2, 5, 7)
                .texOffs(80, 76).addBox(1, 11, -3.85F, 2, 5, 7)
                .texOffs(100, 76).addBox(-4, 13, -5, 8, 3, 5)
                .texOffs(102, 86).addBox(-3.9F, 15, -4.9F, 3, 3, 3), PartPose.offset(9, -12, 0));
        torso.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(0, 96).addBox(-5, 0, -1, 10, 7, 1)
                .texOffs(0, 106).addBox(-5, 7, -1, 6, 2, 1), PartPose.offset(0, 0, -4));
        for (int sign : new int[]{-1, 1}) {
            base.addOrReplaceChild(sign < 0 ? "right" : "left", CubeListBuilder.create()
                    .texOffs(26, 96).addBox(-3, -1, -3, 6, 10, 6)
                    .texOffs(52, 96).addBox(-3.5F, 7, -5, 7, 4, 9)
                    .texOffs(86, 96).addBox(-3.5F, 4, -3.5F, 7, 2, 7), PartPose.offset(sign * 4, 13, 0));
        }
        root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        body = root.getChild("body");
        mask = body.getChild("mask");
        hammer = body.getChild("hammer");
        vise = body.getChild("vise");
        skirt = body.getChild("skirt");
        right = root.getChild("right");
        left = root.getChild("left");
    }

    @Override public ModelPart root() { return root; }

    private static float ramp(float t) {
        float f = Mth.clamp(t, 0, 1);
        return f * f * (3 - 2 * f);
    }

    @Override public void setupAnim(WitlessSmith mob, float stride, float speed, float age, float yaw, float pitch) {
        float step = Mth.sin(stride * 0.6F) * speed;
        float partial = age - mob.tickCount;
        float breath = Mth.sin(age * 0.09F);
        int phase = mob.stroke();
        float wind = phase > 0 ? WitlessSmith.LIFT - phase + partial : 0;
        float recovery = phase < 0 ? WitlessSmith.RECOVERY + phase + partial : 0;
        float lift = ramp(wind / 13) - ramp((wind - 16) / 4);
        float down = phase < 0 ? 1 - ramp((recovery - 7) / 9) : ramp((wind - 16) / 4);
        float t = mob.level().getGameTime() % WitlessSmith.WORK_PERIOD + partial;
        float tap = ramp((t - 6) / 12) - ramp((t - 18) / 4)
                + 0.65F * (ramp((t - 25) / 9) - ramp((t - 34) / 4));
        float work = mob.working() && phase == 0 ? 1 : 0;
        float recoil = mob.hurtTime * 0.025F;
        float load = Math.abs(step);
        right.xRot = step * 0.65F + down * 0.18F;
        left.xRot = -right.xRot;
        body.y = 13 + load + down * 2 - lift;
        body.xRot = 0.16F + breath * 0.024F + work * 0.13F - lift * 0.4F + down * 0.68F - recoil;
        body.zRot = 0.06F + step * 0.12F + recoil - down * 0.17F;
        body.yRot = step * 0.16F + lift * 0.38F - down * 0.24F;
        mask.xRot = -body.xRot * 0.6F + work * (0.41F - tap * 0.16F) + pitch * Mth.DEG_TO_RAD * 0.4F;
        mask.yRot = phase == 0 ? Mth.clamp(yaw, -45, 45) * Mth.DEG_TO_RAD - work * 0.12F : -body.yRot;
        hammer.xRot = -0.53F - step * 0.35F - work * (1.13F + tap * 1.04F) - lift * 2.45F - down * 1.02F;
        hammer.yRot = -0.57F * work - 0.36F * down;
        hammer.zRot = 0.12F + lift * 0.18F;
        vise.xRot = -0.62F + step * 0.38F - 0.56F * work - 0.55F * lift + down * 0.7F;
        vise.yRot = work * 0.62F;
        vise.zRot = -0.08F;
        skirt.xRot = -body.xRot - load * 0.56F - 0.08F;
    }
}
