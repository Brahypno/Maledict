package org.brahypno.maledict.client.entity.ossiferous;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.ossiferous.Ossiferous;
import org.brahypno.maledict.common.entity.ossiferous.OssiferousVariant;

final class OssiferousModel extends HierarchicalModel<Ossiferous> {
    private final ModelPart root, spine, skull, jaw, barb;
    private final ModelPart[] ribs = new ModelPart[2];
    private final ModelPart[] legs = new ModelPart[4];
    private final ModelPart[] shins = new ModelPart[4];
    private final ModelPart[] feet = new ModelPart[4];

    static CubeListBuilder spike() {
        return CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, -4, -1.5F, 3, 5, 3)
                .texOffs(54, 0).addBox(-1, -8, -1, 2, 4, 2)
                .texOffs(63, 0).addBox(-0.5F, -11, -0.5F, 1, 3, 1);
    }

    OssiferousModel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition base = mesh.getRoot();
        var body = base.addOrReplaceChild("spine", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-2, -3, -7, 4, 4, 15)
                .texOffs(42, 12).addBox(-4, -2, 5, 8, 5, 5)
                .texOffs(72, 0).addBox(-3, -1, -6, 6, 7, 9),
                PartPose.offset(0, 9, 0));
        var head = body.addOrReplaceChild("skull", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5F, -4, -7, 9, 7, 8)
                .texOffs(72, 18).addBox(-3, 2, -8, 6, 2, 4),
                PartPose.offset(0, 1, -6));
        head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(42, 24)
                .addBox(-3.5F, 0, -7, 7, 2, 7), PartPose.offset(0, 3, 0));
        body.addOrReplaceChild("barb", spike(), PartPose.offset(0, -3, -3));
        for (int i = 0; i < 3; i++) {
            body.addOrReplaceChild("vertebra" + i, CubeListBuilder.create().texOffs(70, 26)
                    .addBox(-2.5F, -2, -1, 5, 3, 2), PartPose.offset(0, -2, 1 + 3 * i));
        }
        for (int side = 0; side < 2; side++) {
            int sign = 2 * side - 1;
            var cage = CubeListBuilder.create().mirror(side == 0);
            for (int i = 0; i < 4; i++) {
                int z = -6 + i * 3;
                cage.texOffs(0, 40).addBox(sign < 0 ? -5 : 0, -1, z, 5, 3, 2)
                        .texOffs(16, 40).addBox(sign < 0 ? -6 : 4, 1, z, 2, 6, 2)
                        .texOffs(26, 40).addBox(sign < 0 ? -5 : 1, 6, z, 4, 2, 2);
            }
            var plate = body.addOrReplaceChild("ribs" + side, cage, PartPose.offset(2 * sign, -2, 0));
            head.addOrReplaceChild("ice" + side, CubeListBuilder.create()
                    .texOffs(104, 0).addBox(-1, -5, -1, 2, 6, 2)
                    .texOffs(63, 0).addBox(-0.5F, -8, -0.5F, 1, 3, 1),
                    PartPose.offsetAndRotation(sign * 3, -3, -4, -0.35F, 0, sign * 0.52F));
            if (side == 0) {
                head.addOrReplaceChild("rime", CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-1, -5, -1, 2, 6, 2)
                        .texOffs(63, 0).addBox(-0.5F, -8, -0.5F, 1, 3, 1),
                        PartPose.offsetAndRotation(-4, -3, -4, -0.12F, 0, -1.04F));
            }
            plate.addOrReplaceChild("crystal", CubeListBuilder.create()
                    .texOffs(104, 0).addBox(-1, -5, -1, 2, 6, 2)
                    .texOffs(63, 0).addBox(-0.5F, -8, -0.5F, 1, 3, 1),
                    PartPose.offsetAndRotation(sign * 5, 0, -1, -0.29F, 0, sign * 0.85F));
            head.addOrReplaceChild("blade" + side, CubeListBuilder.create()
                    .texOffs(104, 0).addBox(-1, -5, -1, 2, 6, 2)
                    .texOffs(114, 0).addBox(-0.5F, -12, -0.5F, 1, 7, 1),
                    PartPose.offsetAndRotation(sign * 4, 0, -4, -1.43F, 0, sign * 1.32F));
            plate.addOrReplaceChild("salt", CubeListBuilder.create()
                    .texOffs(0, 49).addBox(-2, -4, -6, 4, 6, 9)
                    .texOffs(28, 49).addBox(-1.5F, -6, -4, 3, 3, 4)
                    .texOffs(0, 49).addBox(sign < 0 ? 1 : -5, -4.5F, -4, 4, 6, 9)
                    .texOffs(44, 49).addBox(-1.5F, -2, 3, 3, 5, 3),
                    PartPose.offsetAndRotation(sign * 5, 0, 0, 0.16F, 0, sign * 0.18F));
            head.addOrReplaceChild("brow" + side, CubeListBuilder.create()
                    .texOffs(58, 49).addBox(-2.5F, -2, -2, 5, 3, 6),
                    PartPose.offsetAndRotation(sign * 2.5F, -3, -5.5F, 0.12F, 0, -sign * 0.22F));
            plate.addOrReplaceChild("vents", CubeListBuilder.create()
                    .texOffs(82, 49).addBox(-2, -5, -2, 4, 6, 4)
                    .texOffs(100, 49).addBox(-1.5F, -3, 2, 3, 5, 3),
                    PartPose.offsetAndRotation(sign * 6, 1, -2, -0.2F, 0, sign * 0.92F));
            plate.addOrReplaceChild("moss", CubeListBuilder.create()
                    .texOffs(104, 12).addBox(-1.5F, 0, -1, 3, 8, 1)
                    .texOffs(114, 12).addBox(-1, 1, 2, 2, 6, 1),
                    PartPose.offset(sign * 7, -1, -2));
            head.addOrReplaceChild("fang" + side, CubeListBuilder.create()
                    .texOffs(104, 0).addBox(-1, 0, -1, 2, 6, 2),
                    PartPose.offsetAndRotation(sign * 3.6F, 1, -6, -0.18F, 0, -sign * 0.15F));
            plate.addOrReplaceChild("tine", spike(), PartPose.offsetAndRotation(sign * 4, 0, -4,
                    -0.66F, 0, sign * 0.57F));
            plate.addOrReplaceChild("spur", spike(), PartPose.offsetAndRotation(sign * 4, 0, 2,
                    -0.98F, 0, sign * 0.38F));
            for (int pair = 0; pair < 2; pair++) {
                int index = side + 2 * pair;
                boolean fore = pair == 0;
                var leg = base.addOrReplaceChild("leg" + index, CubeListBuilder.create()
                        .texOffs(42, 36).addBox(-2, -2, -2, 4, 4, 4)
                        .texOffs(60, 36).addBox(-1.5F, 1, -1.5F, 3, 7, 3),
                        PartPose.offset(sign * (fore ? 8 : 4), fore ? 10 : 12, fore ? -4 : 7));
                var shin = leg.addOrReplaceChild("shin", CubeListBuilder.create()
                        .texOffs(74, 36).addBox(-1, 0, -1, 2, fore ? 8 : 6, 2), PartPose.offset(0, 7, 0));
                shin.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(84, 36)
                        .addBox(-2, 0, -4, 4, 2, 5), PartPose.offset(0, fore ? 7 : 5, 0));
            }
        }
        root = LayerDefinition.create(mesh, 128, 64).bakeRoot();
        spine = root.getChild("spine");
        skull = spine.getChild("skull");
        jaw = skull.getChild("jaw");
        barb = spine.getChild("barb");
        for (int i = 0; i < 2; i++) ribs[i] = spine.getChild("ribs" + i);
        for (int i = 0; i < 4; i++) {
            legs[i] = root.getChild("leg" + i);
            shins[i] = legs[i].getChild("shin");
            feet[i] = shins[i].getChild("foot");
        }
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(Ossiferous mob, float walk, float speed, float time, float yaw, float pitch) {
        float partial = time - mob.tickCount;
        int phase = mob.phase();
        float braced = phase > 0 ? Mth.clamp((Ossiferous.WINDUP - phase + partial) / 9F, 0, 1) : 0;
        float growth = phase >= 0 ? 1 : Mth.clamp(1 + (phase + partial) / Ossiferous.REGROW, 0, 1);
        float recoil = phase < 0 ? Math.max(0, 1 - growth * 6) : 0;
        float breath = Mth.sin(time * 0.12F);
        float swipe = Mth.sin(attackTime * Mth.PI);
        spine.y = 9 + breath * 0.24F + braced * 1.6F - recoil - swipe;
        spine.xRot = 0.12F + 0.05F * breath - recoil * 0.25F;
        spine.zRot = Mth.cos(walk * 0.7F) * speed * 0.09F;
        skull.xRot = pitch * Mth.DEG_TO_RAD - 0.06F - swipe * 0.22F;
        skull.yRot = yaw * Mth.DEG_TO_RAD * 0.7F;
        skull.zRot = 0.18F + breath * 0.045F;
        jaw.xRot = 0.18F + breath * 0.09F + 0.42F * braced + 0.5F * swipe;
        barb.xRot = -0.95F + braced * 1.05F;
        var variant = mob.variant();
        boolean grit = variant == OssiferousVariant.GRIT;
        boolean marsh = variant == OssiferousVariant.MARSH;
        boolean salt = variant == OssiferousVariant.SALT;
        skull.getChild("rime").visible = variant == OssiferousVariant.FROST;
        skull.getChild("ice1").yScale = 0.42F;
        barb.yScale = Math.max(growth, 0.001F) * (grit ? 1.35F : 1);
        for (int i = 0; i < 2; i++) {
            int sign = i * 2 - 1;
            skull.getChild("ice" + i).visible = variant == OssiferousVariant.FROST;
            ribs[i].getChild("crystal").visible = variant == OssiferousVariant.FROST;
            skull.getChild("blade" + i).visible = grit;
            ribs[i].getChild("salt").visible = salt;
            skull.getChild("brow" + i).visible = salt;
            ribs[i].getChild("vents").visible = marsh;
            skull.getChild("fang" + i).visible = marsh;
            var moss = ribs[i].getChild("moss");
            moss.visible = marsh;
            moss.zRot = sign * (0.12F + braced * 0.28F) + 0.08F * Mth.sin(time * 0.15F + i);
            moss.yScale = i == 0 ? 0.8F : 1.1F;
            var tine = ribs[i].getChild("tine");
            var spur = ribs[i].getChild("spur");
            tine.xRot = grit ? -1.22F : -0.66F;
            spur.xRot = grit ? -1.4F : -0.98F;
            tine.yScale = spur.yScale = grit ? 1.5F : marsh ? 0.48F : salt ? 0.69F : 1;
            tine.xScale = tine.zScale = spur.xScale = spur.zScale = grit ? 0.65F : 1;
            ribs[i].zRot = sign * (-0.12F - braced * 0.35F + breath * 0.04F);
            ribs[i].yRot = sign * braced * 0.42F;
        }
        for (int i = 0; i < 4; i++) {
            float stride = walk * 0.72F + (i == 1 || i == 2 ? Mth.PI : 0);
            float move = speed * (1 - braced);
            boolean front = i < 2;
            legs[i].xRot = (front ? 0.56F : -0.62F) + Mth.cos(stride) * move * 0.7F
                    - (i == 0 ? swipe * 1.6F : 0);
            legs[i].zRot = (i % 2 == 0 ? 1 : -1) * (0.12F + braced * 0.16F);
            shins[i].xRot = (front ? -1.02F : 1.13F) - Mth.sin(stride) * move * 0.3F;
            float shinAngle = legs[i].xRot + shins[i].xRot;
            feet[i].xRot = -shinAngle;
            feet[i].zRot = -legs[i].zRot;
            float reach = 7 * Mth.cos(legs[i].xRot) + feet[i].y * Mth.cos(shinAngle);
            float planted = 22 - reach * Mth.cos(legs[i].zRot);
            legs[i].y = Mth.lerp(i == 0 ? swipe : 0, planted, 10) - Math.max(0, Mth.sin(stride)) * move * 2;
        }
    }
}
