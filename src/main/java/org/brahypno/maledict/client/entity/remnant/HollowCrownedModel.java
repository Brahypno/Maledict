package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import org.brahypno.maledict.common.entity.remnant.HollowCrowned;

final class HollowCrownedModel extends HierarchicalModel<HollowCrowned> {
    private final ModelPart root, chest, head, apron, scepter;
    private final ModelPart[] arms = new ModelPart[2], wrists = new ModelPart[2], legs = new ModelPart[2],
            shins = new ModelPart[2], tails = new ModelPart[2], mantles = new ModelPart[2];

    HollowCrownedModel() {
        var mesh = new MeshDefinition();
        var base = mesh.getRoot();
        var chest = base.addOrReplaceChild("chest", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-6.0F, -3F, -3.5F, 12, 5, 7)
                .texOffs(38, 0).addBox(-6.5F, -3F, -4.0F, 13, 2, 8)
                .texOffs(80, 0).addBox(-2.0F, -3F, -5.0F, 4, 3, 1)
                .texOffs(90, 0).addBox(-1.0F, -2F, -6.0F, 2, 1, 1)
                .texOffs(96, 0).addBox(-8.0F, -15F, -3.5F, 16, 4, 7)
                .texOffs(142, 0).addBox(-6.0F, -13F, -4.5F, 12, 1, 1)
                .texOffs(168, 0).addBox(-3.0F, -12F, -4.5F, 6, 1, 1)
                .texOffs(182, 0).addBox(-1.0F, -11F, -4.5F, 2, 2, 1)
                .texOffs(188, 0).addBox(-2.5F, -17F, -2.5F, 5, 3, 5)
                .texOffs(208, 0).addBox(-6.0F, -12F, -2.5F, 2, 10, 5)
                .texOffs(222, 0).addBox(-5.0F, -5F, -3.0F, 2, 2, 2)
                .texOffs(230, 0).addBox(-7.5F, -11F, -3.5F, 4, 2, 3)
                .texOffs(244, 0).addBox(-7.5F, -11F, -4.5F, 4, 1, 1)
                .texOffs(230, 0).addBox(-7.5F, -8F, -3.5F, 4, 2, 3)
                .texOffs(244, 0).addBox(-7.5F, -8F, -4.5F, 4, 1, 1)
                .texOffs(230, 0).addBox(-7.5F, -5F, -3.5F, 4, 2, 3)
                .texOffs(244, 0).addBox(-7.5F, -5F, -4.5F, 4, 1, 1)
                .texOffs(0, 15).addBox(-7.5F, -14F, 1.5F, 3, 12, 3)
                .texOffs(208, 0).addBox(4.0F, -12F, -2.5F, 2, 10, 5)
                .texOffs(222, 0).addBox(3.0F, -5F, -3.0F, 2, 2, 2)
                .texOffs(230, 0).addBox(3.5F, -11F, -3.5F, 4, 2, 3)
                .texOffs(244, 0).addBox(3.5F, -11F, -4.5F, 4, 1, 1)
                .texOffs(230, 0).addBox(3.5F, -8F, -3.5F, 4, 2, 3)
                .texOffs(244, 0).addBox(3.5F, -8F, -4.5F, 4, 1, 1)
                .texOffs(230, 0).addBox(3.5F, -5F, -3.5F, 4, 2, 3)
                .texOffs(244, 0).addBox(3.5F, -5F, -4.5F, 4, 1, 1)
                .texOffs(0, 15).addBox(4.5F, -14F, 1.5F, 3, 12, 3),
                PartPose.offset(0F, 5F, 0F));
        chest.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(12, 15).addBox(-4.0F, -7F, -4.0F, 8, 7, 8)
                .texOffs(44, 15).addBox(-3.5F, -4F, -4.5F, 7, 3, 1)
                .texOffs(60, 15).addBox(-5.5F, -7F, -5.5F, 11, 2, 11)
                .texOffs(104, 15).addBox(-4.5F, -5F, -5.0F, 9, 1, 1)
                .texOffs(124, 15).addBox(-0.5F, -3F, -5.0F, 1, 3, 1)
                .texOffs(128, 15).addBox(-4.0F, -4F, -5.5F, 1, 5, 2)
                .texOffs(90, 0).addBox(-3.0F, -4F, -5.0F, 2, 1, 1)
                .texOffs(134, 15).addBox(-5.0F, -10F, -5.5F, 2, 4, 2)
                .texOffs(142, 15).addBox(-5.5F, -9F, 3.0F, 2, 3, 2)
                .texOffs(150, 15).addBox(-5.5F, -8F, -1.5F, 1, 8, 3)
                .texOffs(158, 15).addBox(-5.5F, -10F, -0.5F, 1, 6, 1)
                .texOffs(162, 15).addBox(-2.0F, -9F, -5.0F, 1, 3, 1)
                .texOffs(128, 15).addBox(3.0F, -4F, -5.5F, 1, 5, 2)
                .texOffs(90, 0).addBox(1.0F, -4F, -5.0F, 2, 1, 1)
                .texOffs(134, 15).addBox(3.0F, -10F, -5.5F, 2, 4, 2)
                .texOffs(142, 15).addBox(3.5F, -9F, 3.0F, 2, 3, 2)
                .texOffs(150, 15).addBox(4.5F, -8F, -1.5F, 1, 8, 3)
                .texOffs(158, 15).addBox(4.5F, -10F, -0.5F, 1, 6, 1)
                .texOffs(162, 15).addBox(1.0F, -9F, -5.0F, 1, 3, 1)
                .texOffs(166, 15).addBox(-1.0F, -12F, -6.0F, 2, 7, 2)
                .texOffs(174, 15).addBox(-1.0F, -8F, -7.0F, 2, 2, 1)
                .texOffs(142, 15).addBox(-1.0F, -10F, 3.5F, 2, 3, 2),
                PartPose.offset(0F, -15F, -0.8F));
        chest.addOrReplaceChild("apron", CubeListBuilder.create()
                .texOffs(180, 15).addBox(-3.0F, 0F, -0.5F, 6, 12, 1)
                .texOffs(194, 15).addBox(-1.0F, 3F, -1.5F, 2, 3, 1)
                .texOffs(124, 15).addBox(-0.5F, 6F, -1.5F, 1, 3, 1),
                PartPose.offset(0F, 0F, -4F));
        var rightArm = chest.addOrReplaceChild("rightArm", CubeListBuilder.create()
                .texOffs(200, 15).addBox(-2.0F, 0F, -2.5F, 4, 9, 5)
                .texOffs(218, 15).addBox(-4.0F, -2F, -4.0F, 7, 5, 8)
                .texOffs(0, 30).addBox(-4.5F, -2F, -4.5F, 8, 1, 9)
                .texOffs(34, 30).addBox(-4.5F, 2F, -4.5F, 8, 1, 9)
                .texOffs(68, 30).addBox(-3.0F, -4F, -3.0F, 5, 2, 6)
                .texOffs(90, 30).addBox(-1.5F, -4F, -3.5F, 2, 2, 7),
                PartPose.offset(-9F, -13F, 0F));
        rightArm.addOrReplaceChild("rightWrist", CubeListBuilder.create()
                .texOffs(108, 30).addBox(-3.0F, 0F, -3.0F, 6, 8, 6)
                .texOffs(132, 30).addBox(-3.5F, 1F, -3.5F, 7, 1, 7)
                .texOffs(160, 30).addBox(-3.5F, 6F, -3.5F, 7, 2, 7)
                .texOffs(188, 30).addBox(-2.5F, 8F, -3.0F, 5, 4, 5)
                .texOffs(208, 30).addBox(-2.0F, 9F, -2.5F, 4, 4, 1)
                .texOffs(218, 30).addBox(-2.0F, 9F, -0.5F, 4, 3, 1)
                .texOffs(208, 30).addBox(-2.0F, 9F, 1.5F, 4, 4, 1)
                .texOffs(228, 30).addBox(-3.5F, 3F, -1.5F, 1, 2, 3),
                PartPose.offset(0F, 8F, 0F));
        var rightLeg = base.addOrReplaceChild("rightLeg", CubeListBuilder.create()
                .texOffs(236, 30).addBox(-2.5F, 0F, -2.5F, 5, 10, 5),
                PartPose.offset(-3.35F, 5F, 0F));
        rightLeg.addOrReplaceChild("rightShin", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-2.5F, 0F, -3.0F, 5, 9, 6)
                .texOffs(22, 45).addBox(-2.5F, 0F, -4.0F, 5, 3, 2)
                .texOffs(36, 45).addBox(-3.0F, 6F, -3.5F, 6, 1, 7)
                .texOffs(62, 45).addBox(-3.0F, 8F, -5.0F, 6, 2, 8),
                PartPose.offset(0F, 9F, 0F));
        chest.addOrReplaceChild("rightTail", CubeListBuilder.create()
                .texOffs(90, 45).addBox(-4.0F, 0F, -0.5F, 8, 16, 1)
                .texOffs(108, 45).addBox(-2.5F, 16F, -0.5F, 3, 2, 1),
                PartPose.offset(-4F, -2F, 4.2F));
        chest.addOrReplaceChild("rightMantle", CubeListBuilder.create()
                .texOffs(116, 45).addBox(-2.5F, 0F, -0.5F, 5, 19, 1)
                .texOffs(128, 45).addBox(-1.5F, 19F, -0.5F, 2, 2, 1),
                PartPose.offset(-7F, -12F, 4.8F));
        var leftArm = chest.addOrReplaceChild("leftArm", CubeListBuilder.create()
                .texOffs(200, 15).addBox(-2.0F, 0F, -2.5F, 4, 9, 5)
                .texOffs(218, 15).addBox(-3.0F, -2F, -4.0F, 7, 5, 8)
                .texOffs(0, 30).addBox(-3.5F, -2F, -4.5F, 8, 1, 9)
                .texOffs(34, 30).addBox(-3.5F, 2F, -4.5F, 8, 1, 9)
                .texOffs(68, 30).addBox(-2.0F, -4F, -3.0F, 5, 2, 6)
                .texOffs(90, 30).addBox(-0.5F, -4F, -3.5F, 2, 2, 7),
                PartPose.offset(9F, -13F, 0F));
        leftArm.addOrReplaceChild("leftWrist", CubeListBuilder.create()
                .texOffs(108, 30).addBox(-3.0F, 0F, -3.0F, 6, 8, 6)
                .texOffs(132, 30).addBox(-3.5F, 1F, -3.5F, 7, 1, 7)
                .texOffs(160, 30).addBox(-3.5F, 6F, -3.5F, 7, 2, 7)
                .texOffs(188, 30).addBox(-2.5F, 8F, -3.0F, 5, 4, 5)
                .texOffs(208, 30).addBox(-2.0F, 9F, -2.5F, 4, 4, 1)
                .texOffs(218, 30).addBox(-2.0F, 9F, -0.5F, 4, 3, 1)
                .texOffs(208, 30).addBox(-2.0F, 9F, 1.5F, 4, 4, 1)
                .texOffs(228, 30).addBox(2.5F, 3F, -1.5F, 1, 2, 3),
                PartPose.offset(0F, 8F, 0F));
        var leftLeg = base.addOrReplaceChild("leftLeg", CubeListBuilder.create()
                .texOffs(236, 30).addBox(-2.5F, 0F, -2.5F, 5, 10, 5),
                PartPose.offset(3.35F, 5F, 0F));
        leftLeg.addOrReplaceChild("leftShin", CubeListBuilder.create()
                .texOffs(0, 45).addBox(-2.5F, 0F, -3.0F, 5, 9, 6)
                .texOffs(22, 45).addBox(-2.5F, 0F, -4.0F, 5, 3, 2)
                .texOffs(36, 45).addBox(-3.0F, 6F, -3.5F, 6, 1, 7)
                .texOffs(62, 45).addBox(-3.0F, 8F, -5.0F, 6, 2, 8),
                PartPose.offset(0F, 9F, 0F));
        chest.addOrReplaceChild("leftTail", CubeListBuilder.create()
                .texOffs(134, 45).addBox(-4.0F, 0F, -0.5F, 8, 18, 1)
                .texOffs(108, 45).addBox(-0.5F, 18F, -0.5F, 3, 2, 1),
                PartPose.offset(4F, -2F, 4.2F));
        chest.addOrReplaceChild("leftMantle", CubeListBuilder.create()
                .texOffs(116, 45).addBox(-2.5F, 0F, -0.5F, 5, 19, 1)
                .texOffs(152, 45).addBox(-0.5F, 19F, -0.5F, 2, 4, 1),
                PartPose.offset(7F, -12F, 4.8F));
        base.addOrReplaceChild("scepter", CubeListBuilder.create()
                .texOffs(158, 45).addBox(-1.0F, -17F, -1.0F, 2, 35, 2)
                .texOffs(166, 45).addBox(-1.5F, -16F, -1.5F, 3, 1, 3)
                .texOffs(166, 45).addBox(-1.5F, -9F, -1.5F, 3, 1, 3)
                .texOffs(166, 45).addBox(-1.5F, -4F, -1.5F, 3, 1, 3)
                .texOffs(166, 45).addBox(-1.5F, 3F, -1.5F, 3, 1, 3)
                .texOffs(166, 45).addBox(-1.5F, 13F, -1.5F, 3, 1, 3)
                .texOffs(166, 45).addBox(-1.5F, 17F, -1.5F, 3, 1, 3)
                .texOffs(178, 45).addBox(-1.5F, 18F, -1.5F, 3, 2, 3)
                .texOffs(190, 45).addBox(-1.0F, 20F, -1.0F, 2, 1, 2)
                .texOffs(198, 45).addBox(-2.5F, -19F, -2.5F, 5, 3, 5)
                .texOffs(218, 45).addBox(-4.5F, -20F, -2.0F, 9, 2, 4)
                .texOffs(0, 82).addBox(-1.0F, -19F, -3.0F, 2, 2, 6)
                .texOffs(16, 82).addBox(-4.5F, -26F, -1.5F, 2, 6, 3)
                .texOffs(26, 82).addBox(-5.5F, -25F, -2.0F, 3, 2, 4)
                .texOffs(40, 82).addBox(-4.5F, -29F, -1.0F, 1, 4, 2)
                .texOffs(46, 82).addBox(-3.0F, -27F, -1.5F, 2, 2, 3)
                .texOffs(16, 82).addBox(2.5F, -26F, -1.5F, 2, 6, 3)
                .texOffs(26, 82).addBox(2.5F, -25F, -2.0F, 3, 2, 4)
                .texOffs(40, 82).addBox(3.5F, -29F, -1.0F, 1, 4, 2)
                .texOffs(46, 82).addBox(1.0F, -27F, -1.5F, 2, 2, 3)
                .texOffs(178, 45).addBox(-1.5F, -27F, -1.5F, 3, 2, 3)
                .texOffs(56, 82).addBox(-1.0F, -32F, -1.0F, 2, 6, 2)
                .texOffs(64, 82).addBox(-1.0F, -28F, -2.0F, 2, 2, 4),
                PartPose.ZERO);
        root = LayerDefinition.create(mesh, 256, 256).bakeRoot();
        this.chest = root.getChild("chest");
        head = this.chest.getChild("head");
        apron = this.chest.getChild("apron");
        scepter = root.getChild("scepter");
        for (int i = 0; i < 2; i++) {
            String side = i == 0 ? "right" : "left";
            arms[i] = this.chest.getChild(side + "Arm");
            wrists[i] = arms[i].getChild(side + "Wrist");
            legs[i] = root.getChild(side + "Leg");
            shins[i] = legs[i].getChild(side + "Shin");
            tails[i] = this.chest.getChild(side + "Tail");
            mantles[i] = this.chest.getChild(side + "Mantle");
        }
    }

    @Override public ModelPart root() { return root; }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    @Override public void setupAnim(HollowCrowned mob, float walk, float speed, float age, float yaw, float pitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float stride = walk * 0.57F;
        float breath = Mth.sin(age * 0.1F);
        float step = Mth.sin(stride) * speed;
        float hit = Mth.sin(mob.hurtTime * Mth.PI / 10);
        chest.xRot = 0.09F + 0.025F * breath - hit * 0.22F;
        chest.yRot = step * 0.19F;
        chest.zRot = step * 0.055F;
        chest.y += 0.24F * breath + Mth.abs(step) * 0.65F;
        head.xRot = pitch * Mth.DEG_TO_RAD + 0.13F + 0.045F * breath;
        head.yRot = Mth.clamp(yaw, -40, 40) * Mth.DEG_TO_RAD;
        apron.xRot = -0.16F - Math.abs(step) * 0.5F;
        var move = mob.move();
        int phase = mob.phase();
        float elapsed = (phase > 0 ? move.windup - phase : move.windup + move.recovery + phase)
                + Mth.frac(age);
        float lift = move == HollowCrowned.Move.IDLE ? 0 : smooth(elapsed / move.windup);
        float release = phase < 0 ? smooth((elapsed - move.windup) / move.recovery) : 0;
        float hold = lift * (1 - release);
        float burst = phase < 0 ? Mth.sin(Mth.PI * Mth.clamp((elapsed - move.windup) / 8, 0, 1)) : 0;
        float swing = smooth((elapsed - 16) / 7);
        switch (move) {
            case ROAR -> {
                chest.xRot -= 0.35F * hold;
                head.xRot -= 0.46F * hold + 0.09F * burst;
                chest.y -= 0.8F * hold;
            }
            case SWEEP -> {
                chest.yRot += (1.14F * smooth(elapsed / 15) - 2.3F * swing) * (1 - release);
                head.yRot -= chest.yRot * 0.74F;
                chest.xRot += 0.24F * hold;
            }
            case RESONATE -> {
                chest.xRot += 0.47F * hold - 0.89F * burst;
                head.xRot += 0.43F * hold - 0.7F * burst;
                chest.y += 1.7F * hold - 2 * burst;
            }
            default -> {}
        }
        for (int i = 0; i < 2; i++) {
            float side = i == 0 ? -1 : 1;
            float bend = Math.max(0, side * Mth.cos(stride)) * speed;
            legs[i].xRot = side * step * 0.76F - bend * 0.32F;
            shins[i].xRot = 0.06F + bend * 0.94F;
            arms[i].xRot = -0.08F - side * step * 0.47F;
            arms[i].zRot = -side * (0.15F + breath * 0.025F);
            wrists[i].xRot = -0.24F + 0.06F * breath;
            tails[i].xRot = 0.17F + speed * 0.51F + side * step * 0.21F + 0.26F * burst;
            tails[i].yRot = -side * 0.12F + step * 0.15F;
            mantles[i].xRot = 0.19F + speed * 0.39F + 0.06F * Mth.sin(age * 0.12F + i) + 0.32F * burst;
            mantles[i].zRot = -side * (0.1F + hold * 0.19F);
            switch (move) {
                case ROAR -> {
                    arms[i].zRot -= side * (1.97F * hold + burst * 0.2F);
                    arms[i].xRot -= hold * 0.5F;
                    wrists[i].xRot -= hold * 0.47F;
                }
                case SWEEP -> {
                    arms[i].xRot -= hold * (i == 0 ? 1.68F : 0.36F);
                    arms[i].zRot -= side * hold * (i == 0 ? 0.94F - swing * 1.31F : 0.56F);
                    wrists[i].xRot -= hold * (1 - swing) * 0.58F;
                }
                case RESONATE -> {
                    arms[i].xRot -= 1.1F * hold;
                    arms[i].zRot += side * (0.52F * hold - burst * 1.78F);
                    wrists[i].xRot -= 0.61F * hold;
                }
                default -> {}
            }
        }
        // Keep the shaft upright independently of the forearm, then swing the crown through the arc.
        float strideLift = speed * (0.27F + 0.12F * Mth.cos(stride));
        arms[0].xRot = -0.24F - strideLift;
        arms[0].zRot = 0.22F;
        wrists[0].xRot = -1.06F;
        float tilt = 0.25F * speed, roll = -0.04F;
        switch (move) {
            case ROAR -> {
                arms[0].xRot -= 1.88F * hold;
                arms[0].zRot -= 0.61F * hold;
                wrists[0].xRot += 0.63F * hold;
                roll -= 0.42F * hold;
            }
            case SWEEP -> {
                arms[0].xRot -= 1.27F * hold;
                arms[0].zRot += (0.58F - swing * 1.3F) * hold;
                wrists[0].xRot += 0.83F * hold;
                tilt += (0.44F + 1.08F * smooth((elapsed - 13) / 6)) * hold;
            }
            case RESONATE -> {
                arms[0].xRot -= 0.88F * hold;
                arms[0].zRot += burst * 0.73F;
                roll -= burst * 0.61F;
            }
            default -> {}
        }
        var grip = new org.joml.Vector3f(0, 10.5F, -0.5F);
        toParent(grip, wrists[0]);
        toParent(grip, arms[0]);
        toParent(grip, chest);
        scepter.setPos(grip.x, Math.min(grip.y, 24 - 21 * Mth.cos(tilt) * Mth.cos(roll)), grip.z);
        scepter.setRotation(tilt, chest.yRot, roll);
    }

    private static void toParent(org.joml.Vector3f point, ModelPart part) {
        point.rotateX(part.xRot).rotateY(part.yRot).rotateZ(part.zRot).add(part.x, part.y, part.z);
    }
}
