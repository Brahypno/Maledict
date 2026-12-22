package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.remnant.VoicelessPriest;

final class VoicelessPriestModel extends HierarchicalModel<VoicelessPriest> {
    private final ModelPart root, body, head, bell, spear, tongue;
    private final ModelPart[] arms = new ModelPart[2], hems = new ModelPart[2], feet = new ModelPart[2];

    VoicelessPriestModel() {
        var mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var torso = base.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -13, -3, 8, 15, 6)
                .texOffs(30, 0).addBox(-6, -14, -4, 12, 4, 8)
                .texOffs(72, 0).addBox(-5, -3, -4, 10, 5, 8)
                .texOffs(30, 14).addBox(-2, -11, -4.2F, 4, 11, 2)
                .texOffs(46, 14).addBox(-4, -14, 2, 8, 16, 3)
                .texOffs(72, 15).addBox(-5, -16, -3, 10, 3, 7), PartPose.offset(0, 11, 0));
        torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 34).addBox(-3.5F, -8, -4, 7, 9, 7)
                .texOffs(30, 34).addBox(-4, -9, -3, 8, 5, 7)
                .texOffs(62, 34).addBox(-2.5F, -7, -5, 5, 8, 2)
                .texOffs(78, 34).addBox(-4.5F, -10, -1, 2, 8, 4)
                .texOffs(92, 34).addBox(2.5F, -9, -1, 2, 7, 4)
                .texOffs(106, 34).addBox(-3, -10, 0, 6, 2, 3), PartPose.offset(0, -13, -1));
        var vessel = torso.addOrReplaceChild("bell", CubeListBuilder.create()
                .texOffs(0, 52).addBox(-2.5F, -3, -2.5F, 5, 5, 5)
                .texOffs(22, 52).addBox(-3, 1, -3, 6, 2, 6)
                .texOffs(48, 52).addBox(-4, 3, -4, 8, 1, 8)
                .texOffs(82, 52).addBox(-1, -5, -1, 2, 3, 2)
                .texOffs(92, 52).addBox(-2, -6, -1, 4, 1, 2), PartPose.ZERO);
        vessel.addOrReplaceChild("tongue", CubeListBuilder.create()
                .texOffs(106, 52).addBox(-1, 0, -1, 2, 3, 2), PartPose.offset(0, 3, 0));
        torso.addOrReplaceChild("spear", CubeListBuilder.create()
                .texOffs(116, 60).addBox(-0.5F, -19, -0.5F, 1, 36, 1)
                .texOffs(0, 64).addBox(-1, -20, -1, 2, 4, 2)
                .texOffs(10, 64).addBox(-2, -25, -0.5F, 4, 6, 1)
                .texOffs(22, 64).addBox(-1, -28, -0.5F, 2, 3, 1)
                .texOffs(30, 64).addBox(-1, 15, -1, 2, 3, 2)
                .texOffs(40, 64).addBox(-3, -18, -0.5F, 6, 1, 1)
                .texOffs(56, 64).addBox(1, -17, 0, 2, 7, 1), PartPose.ZERO);
        for (int i = 0; i < 2; i++) {
            int sign = 2 * i - 1;
            torso.addOrReplaceChild("arm" + i, CubeListBuilder.create()
                    .texOffs(0, 76).addBox(-2, -1, -2, 4, 8, 4)
                    .texOffs(18, 76).addBox(-2.5F, 5, -2.5F, 5, 4, 5)
                    .texOffs(40, 76).addBox(-1.5F, 8, -1.5F, 3, 3, 3),
                    PartPose.offset(sign * 5.5F, -11, 0));
            base.addOrReplaceChild("hem" + i, CubeListBuilder.create()
                    .texOffs(0, 92).addBox(-2.8F, 0, -4.5F, 5, 10, 9)
                    .texOffs(30, 92).addBox(-2.7F, 8, -5, 6, 3, 10)
                    .texOffs(64, 92).addBox(-1.5F, -1, -5.2F, 3, 11, 2)
                    .texOffs(76, 92).addBox(-2, 0, 3.8F, 4, 11, 2),
                    PartPose.offset(sign * 2.95F, 11, 0));
            base.addOrReplaceChild("foot" + i, CubeListBuilder.create()
                    .texOffs(90, 92).addBox(-2, 2, -2, 4, 10, 4)
                    .texOffs(0, 112).addBox(-2, 10, -4, 4, 3, 6),
                    PartPose.offset(sign * 2.6F, 11, 0));
        }
        root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        body = root.getChild("body");
        head = body.getChild("head");
        bell = body.getChild("bell");
        tongue = bell.getChild("tongue");
        spear = body.getChild("spear");
        for (int i = 0; i < 2; i++) {
            arms[i] = body.getChild("arm" + i);
            hems[i] = root.getChild("hem" + i);
            feet[i] = root.getChild("foot" + i);
        }
    }

    @Override public ModelPart root() { return root; }

    private static float ramp(float t) {
        float f = Mth.clamp(t, 0, 1);
        return f * f * (3 - 2 * f);
    }

    private void reach(int i, float x, float y, float z) {
        ModelPart arm = arms[i];
        float dx = x - arm.x, dy = y - arm.y, dz = z - arm.z;
        float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        arm.yRot = (float) Mth.atan2(-dx, -dz);
        arm.xRot = -(float) Math.acos(Mth.clamp(dy / length, -1, 1));
        arm.yScale = length / 10;
    }

    @Override public void setupAnim(VoicelessPriest mob, float stride, float speed, float age, float yaw, float pitch) {
        int phase = mob.action();
        float partial = age - mob.tickCount;
        boolean armed = mob.hasSpear();
        float cycle = stride * (armed ? 0.71F : 0.63F);
        float step = Mth.sin(cycle) * speed;
        float run = armed && phase == 0 ? speed : 0;
        float active = mob.engaged() ? 1 : 0;
        float raise = !armed && phase > 0 ? ramp((VoicelessPriest.RAISE - phase + partial) / 23) : 0;
        float release = ramp(1 - (mob.ticksSinceRing() + partial) / 12);
        float lift = Math.max(raise, release);
        float aim = armed && phase > 0 ? ramp((VoicelessPriest.AIM - phase + partial) / 8) : 0;
        float thrust = phase < 0 ? 1 - ramp((VoicelessPriest.RECOVER + phase + partial - 1) / (VoicelessPriest.RECOVER - 3))
                : armed && phase > 0 ? ramp((3 - phase + partial) / 3) : 0;
        aim *= 1 - thrust;
        float push = Mth.sin(mob.getAttackAnim(partial) * Mth.PI);
        body.y = 11 + Math.abs(step) * 0.8F - lift;
        body.xRot = 0.06F + run * 0.16F - lift * 0.18F + thrust * 0.32F + push * 0.15F - mob.hurtTime * 0.025F;
        body.zRot = step * (armed ? 0.045F : 0.1F);
        body.yRot = step * run * 0.095F;
        head.xRot = (1 - active) * 0.51F - lift * 0.4F + pitch * Mth.DEG_TO_RAD * 0.45F;
        head.yRot = active * Mth.clamp(yaw, -45, 45) * Mth.DEG_TO_RAD;
        for (int i = 0; i < 2; i++) {
            float swing = i == 0 ? step : -step;
            float knee = Math.max(0, Mth.cos(cycle) * (i == 0 ? 1 : -1)) * run;
            feet[i].y = 11 - knee * 1.7F;
            feet[i].xRot = swing * (armed ? 0.86F : 0.72F) - thrust * (i == 0 ? 0.34F : -0.34F);
            hems[i].xRot = feet[i].xRot * 0.52F - knee * 0.12F;
            hems[i].zRot = (i == 0 ? 1 : -1) * (0.04F + Math.abs(swing) * 0.09F);
        }
        bell.setPos(0, -6 - 11 * lift + (armed ? 4 * active : 0), -9 - 2 * lift - 5 * push + (armed ? 2 * active : 0));
        bell.xRot = -0.12F + release * Mth.sin(age * 1.35F) * 0.55F + push * 0.48F;
        tongue.xRot = -bell.xRot * 1.8F;
        spear.visible = armed;
        spear.setPos(-8 + 4 * active, -5 - 3 * active + aim * 2 - run * 0.65F,
                -1 - 7 * active + aim * 4 - thrust * 10 - step * run * 1.3F);
        spear.xRot = active * Mth.HALF_PI - body.xRot;
        spear.zRot = -0.08F * (1 - active);
        if (armed && mob.engaged()) {
            reach(0, -4, spear.y, spear.z + 6);
            reach(1, -4, spear.y, spear.z + 1);
        } else {
            reach(0, -3.5F, bell.y + 1, bell.z);
            reach(1, 3.5F, bell.y + 1, bell.z);
        }
    }
}
