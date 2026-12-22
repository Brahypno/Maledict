package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.remnant.RuinKeeper;

final class RuinKeeperModel extends HierarchicalModel<RuinKeeper> {
    private final ModelPart root, body, head, fist, brace, shield, skirt;
    private final ModelPart[] legs = new ModelPart[2], shins = new ModelPart[2];

    RuinKeeperModel() {
        var mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var torso = base.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, -17, -5, 14, 18, 10)
                .texOffs(50, 0).addBox(-8, -17, -6, 16, 7, 12)
                .texOffs(108, 0).addBox(-7.5F, -4, -5.5F, 15, 4, 11)
                .texOffs(162, 0).addBox(-4, -14, -7, 8, 10, 3)
                .texOffs(186, 0).addBox(-5, -18, 4, 10, 14, 4)
                .texOffs(216, 0).addBox(-3, -19, 6, 6, 17, 3), PartPose.offset(0, 10, 0));
        torso.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-4.5F, -8, -5, 9, 10, 9)
                .texOffs(38, 30).addBox(-5, -9, -6, 10, 4, 11)
                .texOffs(82, 30).addBox(-3, -4, -6, 6, 6, 2)
                .texOffs(100, 30).addBox(-2, -10, -6.5F, 4, 4, 3)
                .texOffs(116, 30).addBox(-5, -11, -3, 2, 3, 6)
                .texOffs(132, 30).addBox(3, -10, -3, 2, 2, 5), PartPose.offset(0, -16, -2));
        torso.addOrReplaceChild("fist", CubeListBuilder.create()
                .texOffs(0, 52).addBox(-4, -4, -5, 9, 8, 10)
                .texOffs(40, 52).addBox(-4.5F, -5, -5.5F, 10, 3, 11)
                .texOffs(84, 52).addBox(-4, -8, -4, 3, 4, 4)
                .texOffs(100, 52).addBox(-3, -7, 2, 3, 3, 3)
                .texOffs(114, 52).addBox(-2, 3, -3, 6, 10, 6)
                .texOffs(140, 52).addBox(-4, 10, -4, 8, 9, 8)
                .texOffs(174, 52).addBox(-3, 17, -5, 7, 5, 8)
                .texOffs(206, 52).addBox(-4.5F, 11, -4.5F, 9, 2, 9), PartPose.offset(-12, -14, 0));
        torso.addOrReplaceChild("brace", CubeListBuilder.create()
                .texOffs(148, 30).addBox(-4, -4, -4, 8, 12, 8)
                .texOffs(182, 30).addBox(-4.5F, -5, -5, 9, 5, 10)
                .texOffs(222, 30).addBox(-3, 6, -4, 6, 8, 7), PartPose.offset(11, -14, 0));
        var slab = torso.addOrReplaceChild("shield", CubeListBuilder.create()
                .texOffs(0, 74).addBox(-8, -12, -2, 16, 25, 4)
                .texOffs(42, 74).addBox(-9, -13, -3, 18, 4, 6)
                .texOffs(92, 74).addBox(-9, 10, -3, 18, 4, 6)
                .texOffs(142, 74).addBox(-8.5F, -10, -3, 3, 21, 6)
                .texOffs(142, 74).addBox(5.5F, -10, -3, 3, 21, 6)
                .texOffs(162, 74).addBox(-4, -6, -3.2F, 8, 12, 2)
                .texOffs(184, 74).addBox(-3, -4, -4, 6, 5, 2)
                .texOffs(202, 74).addBox(-9, -16, -2, 5, 4, 4)
                .texOffs(222, 74).addBox(4, -15, -2, 5, 3, 4), PartPose.ZERO);
        slab.addOrReplaceChild("keystone", CubeListBuilder.create()
                .texOffs(46, 88).addBox(-2, -2, -1, 4, 4, 2), PartPose.offsetAndRotation(0, -1.5F, -4, 0, 0, Mth.PI / 4));
        torso.addOrReplaceChild("skirt", CubeListBuilder.create()
                .texOffs(62, 88).addBox(-4, 0, -1, 8, 9, 2), PartPose.offset(0, 0, -5));
        for (int i = 0; i < 2; i++) {
            var thigh = base.addOrReplaceChild("leg" + i, CubeListBuilder.create()
                    .texOffs(0, 104).addBox(-3.5F, -1, -3.5F, 7, 9, 7),
                    PartPose.offset(i == 0 ? -4.5F : 4.5F, 10, 0));
            thigh.addOrReplaceChild("shin", CubeListBuilder.create()
                    .texOffs(30, 104).addBox(-4, -1, -4, 8, 7, 8)
                    .texOffs(64, 104).addBox(-4, 4, -6, 8, 4, 10)
                    .texOffs(102, 104).addBox(-3, -2, -5, 6, 5, 2), PartPose.offset(0, 6, 0));
        }
        root = LayerDefinition.create(mesh, 256, 128).bakeRoot();
        body = root.getChild("body");
        head = body.getChild("head");
        fist = body.getChild("fist");
        brace = body.getChild("brace");
        shield = body.getChild("shield");
        skirt = body.getChild("skirt");
        for (int i = 0; i < 2; i++) {
            legs[i] = root.getChild("leg" + i);
            shins[i] = legs[i].getChild("shin");
        }
    }

    @Override public ModelPart root() { return root; }

    private static float ease(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    @Override public void setupAnim(RuinKeeper mob, float stride, float speed, float age, float yaw, float pitch) {
        float partial = age - mob.tickCount;
        int phase = mob.action();
        float wind = phase > 0 ? RuinKeeper.WINDUP - phase + partial : 0;
        float recover = phase < 0 ? RuinKeeper.RECOVER + phase + partial : 0;
        float hit = phase < 0 ? 1 - ease((recover - 2) / 9) : ease((wind - 9) / 3);
        float load = ease(wind / 8) * (1 - hit);
        float cover = mob.guarding() ? 1 : phase > 0 ? 1 - ease(wind / 6) : 0;
        float cycle = stride * 0.56F;
        float step = Mth.sin(cycle) * speed;
        float recoil = mob.hurtTime * 0.016F;
        body.y = 10 + Math.abs(step) * 1.25F + load + hit;
        body.xRot = 0.055F + cover * 0.07F + hit * 0.29F - load * 0.16F - recoil;
        body.yRot = step * 0.12F - load * 0.36F + hit * 0.22F;
        body.zRot = 0.025F + step * 0.095F;
        head.yRot = Mth.clamp(yaw, -48, 48) * Mth.DEG_TO_RAD - body.yRot;
        head.xRot = pitch * Mth.DEG_TO_RAD * 0.6F - body.xRot * 0.75F;
        fist.xRot = -0.18F - step * 0.55F - load * 0.65F + hit * 0.58F;
        fist.zRot = 0.085F + load * 0.25F;
        shield.setPos(12 - 10 * cover - 7 * hit + load, -3 - cover * 5 - hit * 4 - load, -9 - 5 * cover - hit * 16 + load);
        shield.xRot = -body.xRot + 0.06F * step;
        shield.yRot = -0.36F * (1 - cover - hit) - body.yRot;
        float dx = shield.x - brace.x, dy = shield.y - brace.y, dz = shield.z + 2;
        float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
        brace.yRot = (float) Mth.atan2(-dx, -dz);
        brace.xRot = -(float) Math.acos(dy / length);
        brace.yScale = length / 13;
        skirt.xRot = -body.xRot - Math.abs(step) * 0.54F - 0.08F;
        for (int i = 0; i < 2; i++) {
            float swing = i == 0 ? step : -step;
            float bend = Math.max(0, Mth.cos(cycle) * (i == 0 ? 1 : -1)) * speed;
            legs[i].xRot = swing * 0.64F - bend * 0.35F + (i == 0 ? hit : -hit) * 0.38F;
            shins[i].xRot = bend * 0.68F;
        }
    }
}
