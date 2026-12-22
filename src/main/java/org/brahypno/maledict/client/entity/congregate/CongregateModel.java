package org.brahypno.maledict.client.entity.congregate;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.congregate.Congregate;

final class CongregateModel extends HierarchicalModel<Congregate> {
    private final ModelPart root, mass, fold, free;
    private final ModelPart[] sacs = new ModelPart[2], stems = new ModelPart[5], lobes = new ModelPart[6];

    CongregateModel() {
        var mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var body = base.addOrReplaceChild("mass", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7, -6, -8, 14, 10, 16)
                .texOffs(62, 0).addBox(-5, -8, -5, 11, 5, 12)
                .texOffs(0, 28).addBox(-6, -4, 6, 12, 7, 6), PartPose.offset(0, 16, 0));
        body.addOrReplaceChild("fold", CubeListBuilder.create()
                .texOffs(38, 28).addBox(-4, -5, -3, 7, 9, 5)
                .texOffs(66, 28).addBox(2, -2, -2, 5, 6, 4)
                .texOffs(86, 28).addBox(-6, -3, -1, 4, 5, 4),
                PartPose.offsetAndRotation(-1, -1, -7, 0, 0, 0.24F));
        for (int i = 0; i < 2; i++) {
            int sign = i == 0 ? -1 : 1;
            bud(body, "sac" + i, PartPose.offset(sign * 8, -2, sign * 2));
            body.addOrReplaceChild("scar" + i, CubeListBuilder.create()
                    .texOffs(106, 28).addBox(-1, -3, -3, 2, 6, 6), PartPose.offset(sign * 6.8F, -2, sign * 2));
        }
        bud(base, "free", PartPose.offset(0, 19, 0));
        for (int i = 0; i < stems.length; i++) {
            int sign = i % 2 == 0 ? -1 : 1;
            var stem = body.addOrReplaceChild("stem" + i, CubeListBuilder.create()
                    .texOffs(0, 46).addBox(-1.5F, -6, -1.5F, 3, 7, 3),
                    PartPose.offset(sign * (i == 3 ? 4 : 2), -6, i * 3 - 5));
            stem.addOrReplaceChild("tip", CubeListBuilder.create()
                    .texOffs(14, 46).addBox(-2, -2.5F, -2, 4, 4, 4), PartPose.offset(0, -5, 0));
        }
        for (int i = 0; i < lobes.length; i++) {
            base.addOrReplaceChild("lobe" + i, CubeListBuilder.create()
                    .texOffs(36, 46).addBox(-3, -2, -3, 6, 7, 6, new CubeDeformation(-0.15F))
                    .texOffs(62, 46).addBox(-3, 4, -4, 6, 2, 7, new CubeDeformation(-0.04F)),
                    PartPose.offset(i % 2 == 0 ? -5 : 5, 18, (i / 2 - 1) * 6));
        }
        root = LayerDefinition.create(mesh, 128, 128).bakeRoot();
        mass = root.getChild("mass");
        fold = mass.getChild("fold");
        free = root.getChild("free");
        for (int i = 0; i < sacs.length; i++) sacs[i] = mass.getChild("sac" + i);
        for (int i = 0; i < stems.length; i++) stems[i] = mass.getChild("stem" + i);
        for (int i = 0; i < lobes.length; i++) lobes[i] = root.getChild("lobe" + i);
    }

    // Attached and free units share the same anatomy, including the underside paddles.
    private static void bud(PartDefinition parent, String name, PartPose pose) {
        var sac = parent.addOrReplaceChild(name, CubeListBuilder.create()
                .texOffs(0, 64).addBox(-4, -3, -4, 8, 7, 8)
                .texOffs(34, 64).addBox(-3, -5, -3, 6, 3, 6), pose);
        for (int i = 0; i < 2; i++) {
            sac.addOrReplaceChild("paddle" + i, CubeListBuilder.create()
                    .texOffs(78, 64).addBox(-1.5F, -1, -3, 3, 3, 6),
                    PartPose.offset(i == 0 ? -3 : 3, 3, 0));
        }
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Congregate mob, float walk, float speed, float time, float yaw, float pitch) {
        float beat = time * 0.16F + mob.getId();
        float stride = walk * 0.86F;
        float effort = Math.min(1, speed * 1.4F);
        float thrust = Mth.sin(Mth.sqrt(attackTime) * Mth.PI);
        float recoil = Mth.sin(mob.hurtTime * Mth.PI / 10);
        free.visible = mob.isFragment();
        mass.visible = !free.visible;
        for (int i = 0; i < lobes.length; i++) {
            var foot = lobes[i];
            foot.visible = mass.visible;
            float phase = stride + i / 2 * 2.1F + i % 2 * Mth.PI;
            foot.z = (i / 2 - 1) * 6 - Mth.sin(phase) * effort * 2.3F;
            foot.y = 18 - Math.max(0, Mth.cos(phase)) * effort * 2;
            foot.zRot = (i % 2 == 0 ? 1 : -1) * (0.22F + 0.12F * Mth.sin(phase) * effort);
        }
        if (free.visible) {
            free.y = 19 - 1.1F * Math.abs(Mth.cos(stride)) * effort - 1.6F * thrust;
            free.zRot = Mth.sin(stride) * effort * 0.26F;
            free.z = -2.4F * thrust;
            free.zScale = 1 + 0.18F * thrust;
            free.xRot = -0.28F * thrust + recoil * 0.4F;
            pulse(free, beat, stride, effort);
            return;
        }
        mass.y = 16 + 0.45F * Mth.sin(beat) + 0.6F * effort * Mth.sin(stride * 2);
        mass.z = -3.4F * thrust + recoil;
        mass.yScale = 1 - 0.12F * thrust;
        mass.zScale = 1 + 0.12F * thrust;
        mass.yRot = Mth.clamp(yaw * Mth.DEG_TO_RAD, -0.25F, 0.25F) * thrust;
        mass.xRot = recoil * -0.28F + 0.12F * thrust;
        mass.zRot = 0.08F * Mth.sin(stride) * effort + (mob.shedCount() == 1 ? 0.11F : 0);
        fold.z = -7 - 0.34F * Mth.sin(beat) - 1.3F * thrust;
        fold.zRot = 0.24F + 0.05F * Mth.cos(beat);
        fold.xRot = -0.12F + pitch * 0.003F - 0.15F * thrust;
        for (int i = 0; i < sacs.length; i++) {
            var sac = sacs[i];
            sac.visible = mob.shedCount() <= i;
            sac.zRot = (i == 0 ? 1 : -1) * (0.52F + 0.1F * Mth.cos(beat + i));
            pulse(sac, beat + i * 2, stride + i, effort);
        }
        for (int i = 0; i < stems.length; i++) {
            var stalk = stems[i];
            float wave = Mth.sin(beat + 1.4F * i);
            stalk.yScale = 0.83F + (i % 3) * 0.26F + 0.15F * wave - 0.27F * recoil;
            stalk.zRot = (i % 2 == 0 ? -1 : 1) * 0.37F + 0.12F * wave;
            stalk.xRot = (2 - i) * 0.21F - effort * 0.26F + thrust * 0.36F + wave * 0.09F;
        }
    }

    private static void pulse(ModelPart sac, float beat, float stride, float effort) {
        float wave = Mth.sin(beat * 1.6F);
        sac.yScale = 1 + wave * 0.1F;
        sac.xScale = 1 - wave * 0.06F;
        sac.getChild("paddle0").xRot = 0.25F + wave * 0.2F + effort * Mth.sin(stride) * 0.55F;
        sac.getChild("paddle1").xRot = 0.25F - wave * 0.2F - effort * Mth.sin(stride) * 0.55F;
    }
}
