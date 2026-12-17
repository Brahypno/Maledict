package org.brahypno.maledict.client.entity.insatiate;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.insatiate.Insatiate;

import static org.brahypno.maledict.common.entity.insatiate.Insatiate.Action.*;

final class InsatiateModel extends HierarchicalModel<Insatiate> {
    private final ModelPart root, body, head, rump, tail;
    private final ModelPart[] legs = new ModelPart[4], calves = new ModelPart[4], paws = new ModelPart[4];
    private final ModelPart[] jaws = new ModelPart[2];

    InsatiateModel() {
        MeshDefinition mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var chest = base.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8, -7, -10, 16, 15, 16)
                .texOffs(66, 0).addBox(-6, -10, -9, 12, 5, 12)
                .texOffs(0, 33).addBox(-6, -5, 4, 12, 12, 12), PartPose.offset(0, 7, 0));
        var hips = chest.addOrReplaceChild("rump", CubeListBuilder.create()
                .texOffs(50, 33).addBox(-5.5F, -4, -2, 11, 10, 9), PartPose.offset(0, 2, 11));
        hips.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(98, 33)
                .addBox(-1.5F, -1, 0, 3, 3, 6), PartPose.offset(0, -1, 6));
        var skull = chest.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 60).addBox(-6, -5, -9, 12, 10, 11)
                .texOffs(48, 60).addBox(-5, -2, -15, 10, 6, 7)
                .texOffs(84, 60).addBox(-5.5F, 3, -14, 11, 2, 8)
                .texOffs(98, 44).addBox(-3, -1, -16, 6, 4, 2),
                PartPose.offset(0, 3, -9));
        for (int i = 0; i < 2; i++) {
            int s = i * 2 - 1;
            skull.addOrReplaceChild("fold" + i, CubeListBuilder.create().texOffs(116, 0)
                    .addBox(-1, -3, -2, 2, 6, 4), PartPose.offsetAndRotation(s * 5.7F, 0, -6, -0.38F, 0, s * 0.16F));
            var jaw = CubeListBuilder.create().texOffs(0, 84).mirror(i == 0)
                    .addBox(i == 0 ? -6 : 0, 0, -13, 6, 3, 14)
                    .texOffs(42, 84).addBox(i == 0 ? -7 : 4, -1, -14, 3, 4, 6)
                    .texOffs(62, 84).addBox(i == 0 ? -7 : 5, -5, -13, 2, 5, 2);
            for (int k = 0; k < 3; k++) {
                jaw.texOffs(72, 84).addBox(i == 0 ? -6 : 5, -2, -9 + k * 3, 1, 2, 1);
            }
            skull.addOrReplaceChild("jaw" + i, jaw, PartPose.offset(0, 5, -1));
            chest.addOrReplaceChild("ridge" + i, CubeListBuilder.create().texOffs(80, 84)
                    .addBox(-1.5F, -2, -6, 3, 5, 12), PartPose.offsetAndRotation(s * 5, -7, -3,
                    -0.2F, 0, s * 0.48F));
        }
        for (int i = 0; i < 4; i++) {
            boolean front = i < 2;
            int s = i % 2 == 0 ? -1 : 1;
            var leg = base.addOrReplaceChild("leg" + i, front
                    ? CubeListBuilder.create().texOffs(130, 0).addBox(-4, -6, -5, 8, 14, 10)
                    : CubeListBuilder.create().texOffs(168, 0).addBox(-3, -4, -4, 6, 10, 8),
                    PartPose.offset(s * (front ? 8 : 5), front ? 6 : 10, front ? -5 : 13));
            var calf = leg.addOrReplaceChild("calf", front
                    ? CubeListBuilder.create().texOffs(130, 26).addBox(-3, -2, -3, 6, 10, 6)
                    : CubeListBuilder.create().texOffs(156, 26).addBox(-2, -1, -2, 4, 8, 4),
                    PartPose.offset(0, front ? 7 : 5, 0));
            var paw = front ? CubeListBuilder.create().texOffs(130, 44).addBox(-3.5F, 0, -5, 7, 4, 8)
                    : CubeListBuilder.create().texOffs(162, 44).addBox(-2.5F, 0, -4, 5, 3, 6);
            for (int k = -1; k <= 1; k++) {
                paw.texOffs(196, 0).addBox(k * 2 - 0.75F, front ? 2 : 1, front ? -7 : -5,
                        1.5F, 2, k == 0 ? 4 : 3);
            }
            calf.addOrReplaceChild("paw", paw, PartPose.offset(0, front ? 8 : 7, 0));
        }
        root = LayerDefinition.create(mesh, 256, 128).bakeRoot();
        body = root.getChild("body");
        head = body.getChild("head");
        rump = body.getChild("rump");
        tail = rump.getChild("tail");
        for (int i = 0; i < 2; i++) jaws[i] = head.getChild("jaw" + i);
        for (int i = 0; i < 4; i++) {
            legs[i] = root.getChild("leg" + i);
            calves[i] = legs[i].getChild("calf");
            paws[i] = calves[i].getChild("paw");
        }
    }

    @Override public ModelPart root() { return root; }

    @Override public void setupAnim(Insatiate mob, float walk, float speed, float time, float yaw, float pitch) {
        var action = mob.action();
        float t = Math.max(0, time - mob.actionStart());
        float breath = Mth.sin(time * 0.145F);
        float brace = action == BRACE ? Mth.clamp(t / 10, 0, 1) : 0;
        float stun = action == STUN ? Mth.clamp((30 - t) / 10, 0, 1) : 0;
        // Recoil away from the impact plane before pushing back onto the forefeet.
        root.z = stun * (10 + 2 * Mth.sin(t * 0.6F));
        float eating = action == EAT ? 1 : 0;
        float chew = eating * (0.5F + 0.5F * Mth.sin(t * 0.64F));
        float bite = Mth.sin(attackTime * Mth.PI);
        float alert = action == ALERT ? 1 : 0;
        float rush = action == RUSH ? 1 : 0;
        float sniff = action == ROAM || action == SEARCH ? Math.max(0, Mth.cos(time * 0.085F)) : 0;
        float stride = rush > 0 ? t * 0.82F : walk * 0.62F;
        float moving = Math.max(rush, Math.min(1, speed * 1.65F)) * (1 - stun);
        float load = 2 * brace + 3 * stun + 1.4F * eating;
        body.y = 7 + load + breath * 0.42F + moving * Mth.cos(stride * 2) * 0.72F;
        body.z = brace * 1.4F - bite * 2;
        body.zRot = moving * Mth.sin(stride) * 0.055F + stun * 0.14F;
        body.xRot = -0.05F + 0.08F * brace + 0.07F * stun;
        head.y = 3 + 1.2F * sniff - alert - bite * 1.8F;
        head.xRot = 0.1F + sniff * (0.23F + 0.05F * Mth.sin(time * 0.62F)) - alert * 0.29F
                + brace * 0.11F + eating * 0.18F - chew * 0.12F + stun * 0.09F - bite * 0.17F;
        head.yRot = Mth.clamp(yaw * Mth.DEG_TO_RAD * 0.58F, -0.58F, 0.58F)
                + (sniff + alert) * 0.18F * Mth.sin(time * 0.35F) + stun * Mth.sin(t * 0.7F) * 0.25F;
        head.zRot = stun * 0.26F;
        rump.y = 2 - load * 0.58F;
        tail.yRot = Mth.sin(time * 0.19F) * 0.3F + moving * Mth.cos(stride) * 0.52F;
        tail.xRot = -0.64F + breath * 0.13F;
        float open = 0.05F + bite * 0.68F + chew * 0.29F + rush * 0.21F + stun * 0.16F;
        for (int i = 0; i < 2; i++) {
            jaws[i].xRot = open;
            jaws[i].yRot = (1 - 2 * i) * open * 0.46F;
        }
        for (int i = 0; i < 4; i++) {
            boolean front = i < 2;
            float phase = stride + (i == 0 || i == 3 ? 0 : Mth.PI) + (front ? 0 : 0.48F);
            float scrape = i == 0 ? brace * Mth.sin(t * 0.82F) : 0;
            float lift = Math.max(0, Mth.sin(phase)) * moving * 3 + Math.abs(scrape) * 2;
            float flex = front ? 0.42F + load * 0.09F : -0.53F;
            float step = Mth.cos(phase) * moving * 0.56F + scrape * 0.36F;
            legs[i].xRot = flex + step;
            calves[i].xRot = -2 * flex;
            paws[i].xRot = flex - step;
            float length = calves[i].y * Mth.cos(flex + step) + paws[i].y * Mth.cos(step - flex);
            legs[i].y = (front ? 20 : 21) - length - lift;
        }
    }
}
