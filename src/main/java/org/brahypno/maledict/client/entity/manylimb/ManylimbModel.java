package org.brahypno.maledict.client.entity.manylimb;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.manylimb.Manylimb;

final class ManylimbModel extends HierarchicalModel<Manylimb> {
    private final ModelPart root, sac, core, mask;
    final ModelPart membrane;
    private final ModelPart[] legs = new ModelPart[12];
    private final ModelPart[] tips = new ModelPart[12];

    static CubeListBuilder limb() {
        return CubeListBuilder.create().texOffs(62, 0).addBox(-1, -6, -1, 2, 7, 2)
                .texOffs(72, 0).addBox(-1.5F, -7, -1.5F, 3, 3, 3);
    }

    static CubeListBuilder claw() {
        return CubeListBuilder.create().texOffs(86, 0).addBox(-1, 0, -1, 2, 6, 2)
                .texOffs(96, 0).addBox(-0.5F, 6, -0.5F, 1, 4, 1);
    }

    static CubeListBuilder eyes() {
        return CubeListBuilder.create().texOffs(62, 12).addBox(-4, -2, -2, 8, 5, 4)
                .texOffs(88, 12).addBox(-2, -3, -2.5F, 4, 3, 2);
    }

    ManylimbModel() {
        var mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var body = base.addOrReplaceChild("sac", CubeListBuilder.create(), PartPose.offset(0, 21, 0));
        body.addOrReplaceChild("core", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -8, -4, 10, 8, 11)
                .texOffs(0, 20).addBox(-4, -10, -2, 8, 4, 7), PartPose.ZERO);
        var face = body.addOrReplaceChild("mask", eyes(), PartPose.offset(0, -4, -6));
        for (int s : new int[]{-1, 1}) {
            face.addOrReplaceChild("fang" + s, CubeListBuilder.create()
                    .texOffs(102, 0).addBox(-1, 0, -1, 2, 3, 2)
                    .texOffs(96, 0).addBox(-0.5F, 3, -0.5F, 1, 2, 1),
                    PartPose.offsetAndRotation(2.5F * s, 1, -1.5F, -0.64F, 0, s * 0.3F));
            body.addOrReplaceChild("plate" + s, CubeListBuilder.create().texOffs(32, 20)
                    .addBox(-1.5F, -2, -4, 3, 4, 8),
                    PartPose.offsetAndRotation(s * 5.6F, -6, 2, 0.12F, 0, s * 0.48F));
        }
        for (int i = 0; i < legs.length; i++) {
            int s = i % 2 == 0 ? -1 : 1;
            int pair = i / 2;
            var leg = base.addOrReplaceChild("leg" + i, limb(),
                    PartPose.offset(s * (pair == 0 || pair == 5 ? 3 : 5), 19, (pair - 2.5F) * 2.3F));
            leg.addOrReplaceChild("tip", claw(), PartPose.offset(0, -6, 0));
        }
        root = LayerDefinition.create(mesh, 128, 64).bakeRoot();
        sac = root.getChild("sac");
        core = sac.getChild("core");
        mask = sac.getChild("mask");
        for (int i = 0; i < legs.length; i++) {
            legs[i] = root.getChild("leg" + i);
            tips[i] = legs[i].getChild("tip");
        }
        var shell = new MeshDefinition();
        shell.getRoot().addOrReplaceChild("film", CubeListBuilder.create()
                .texOffs(0, 33).addBox(-7, -9, -7, 14, 10, 15)
                .texOffs(60, 33).addBox(-5, -11, -4, 10, 2, 10), PartPose.ZERO);
        membrane = LayerDefinition.create(shell, 128, 64).bakeRoot().getChild("film");
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Manylimb mob, float walk, float speed, float time, float yaw, float pitch) {
        boolean climbing = mob.onClimbable();
        float stride = climbing ? time * 0.42F : walk * 0.9F;
        float pace = climbing ? 0.85F : Mth.clamp(speed * 1.6F, 0, 1);
        float age = Math.max(0, time - mob.landingTick());
        float bounce = Mth.cos(age * 0.83F) * Math.max(0, 1 - age / 9) * 0.32F;
        float hit = Mth.sin(mob.hurtTime * Mth.PI / 10);
        float bite = Mth.sin(attackTime * Mth.PI);
        // Pivot at mid-body height, keeping the feet against the wall.
        root.xRot = climbing ? -1.43F : 0;
        root.y = 17 * (1 - Mth.cos(root.xRot));
        root.z = -17 * Mth.sin(root.xRot);
        float air = mob.onGround() || climbing ? 0 : 1;
        float pulse = 0.035F * Mth.sin(time * 0.16F) + pace * 0.118F * Mth.sin(stride * 2)
                + 0.2F * air - bounce - 0.19F * hit;
        sac.yScale = 1 + pulse;
        sac.xScale = 1 - pulse * 0.47F;
        sac.zScale = 1 - pulse * 0.4F + bite * 0.16F;
        sac.z = -pace * Mth.cos(stride * 2) * 0.85F - bite;
        sac.zRot = Mth.sin(stride) * pace * 0.07F + hit * 0.13F;
        sac.xRot = -air * 0.16F;
        core.y = Mth.sin(time * 0.16F - 1) * 0.34F + pulse * 2;
        core.z = pace * Mth.sin(stride * 2 - 1) * 0.65F;
        mask.yRot = Mth.clamp(yaw * Mth.DEG_TO_RAD, -0.5F, 0.5F);
        mask.xRot = Mth.clamp(pitch * Mth.DEG_TO_RAD, -0.4F, 0.4F) - bite * 0.32F;
        mask.z = -6 - bite * 1.5F;
        membrane.copyFrom(sac);
        for (int i = 0; i < legs.length; i++) {
            int s = i % 2 == 0 ? -1 : 1;
            int pair = i / 2;
            float phase = stride + pair * 2.55F + (s < 0 ? Mth.PI : 0);
            float lift = Math.max(0, Mth.sin(phase)) * pace;
            float reach = pair == 0 ? bite : 0;
            float angle = 1.14F + pulse * 0.65F - lift * 0.27F - reach * 0.43F;
            var leg = legs[i];
            leg.y = 19 - pulse * 3;
            leg.yRot = s * ((2.5F - pair) * 0.46F + Mth.cos(phase) * pace * 0.32F);
            leg.zRot = s * angle;
            // Solve the lower joint from the foot height so the body can squash independently.
            float height = 24 - leg.y + 6 * Mth.cos(angle) - 2.8F * lift - 2 * air - 4 * reach;
            tips[i].zRot = -s * (angle + (float) Math.acos(Mth.clamp(height / 10, 0, 1)));
        }
    }
}
