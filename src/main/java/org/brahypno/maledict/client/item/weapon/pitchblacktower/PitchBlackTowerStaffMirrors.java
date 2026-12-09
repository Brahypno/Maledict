package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.registry.MaledictItems;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class PitchBlackTowerStaffMirrors extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final float[] HEIGHT = {0.920F, 1.176F, 1.402F};
    private static final float[] RADIUS = {0.086F, 0.078F, 0.066F};
    private static final float[] HALF_WIDTH = {0.021F, 0.023F, 0.019F};
    private static final float[] HALF_HEIGHT = {0.043F, 0.062F, 0.039F};
    private static final Matrix4f VIEW_TO_WORLD = new Matrix4f();
    private static Vec3 camera = Vec3.ZERO;

    public PitchBlackTowerStaffMirrors(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    static void beginWorldFrame(Matrix4f worldPose, Vec3 cameraPosition) {
        VIEW_TO_WORLD.set(worldPose).invert();
        camera = cameraPosition;
    }

    @Override
    public void render(PoseStack poses, MultiBufferSource buffers, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbAmount, float partial, float age, float yaw, float pitch) {
        var cast = PitchBlackTowerStaffEffects.cast(player);
        if (cast == null) {
            return;
        }
        var hand = cast.sample.hand();
        var stack = player.getItemInHand(hand);
        if (!stack.is(MaledictItems.PITCH_BLACK_TOWER.get()) || player.isInvisible()) {
            return;
        }
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        boolean left = arm == HumanoidArm.LEFT;
        var display = left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        var model = Minecraft.getInstance().getItemRenderer().getModel(stack, player.level(), player,
                player.getId() + display.ordinal());

        poses.pushPose();
        // Match the vanilla held item layer, including the parent model's current hand pose.
        getParentModel().translateToHand(arm, poses);
        poses.mulPose(Axis.XP.rotationDegrees(-90));
        poses.mulPose(Axis.YP.rotationDegrees(180));
        poses.translate((left ? -1 : 1) / 16F, 0.125F, -0.625F);
        model.applyTransform(display, poses, left);
        poses.translate(-0.5, -0.5, -0.5);
        Matrix4f itemPose = poses.last().pose();
        cast.mirrorPose = new Matrix4f(itemPose);
        if (!cast.released()) {
            Matrix4f worldPose = new Matrix4f(VIEW_TO_WORLD).mul(itemPose);
            Vec3 target = cast.sample.trace().endpoint().subtract(camera);
            double closest = Double.POSITIVE_INFINITY;
            for (int face = 0; face < 8; face++) {
                Vec3 anchor = anchor(worldPose, face);
                double distance = target.distanceToSqr(anchor);
                if (distance < closest) {
                    closest = distance;
                    cast.modelMuzzle = anchor.add(camera);
                }
            }
        }
        poses.popPose();
    }

    static Vec3 anchor(Matrix4f pose, int face) {
        double angle = face * Math.PI / 4;
        return new Vec3(pose.transformPosition(new Vector3f(
                0.5F + (float) Math.sin(angle) * 0.080F, HEIGHT[1],
                0.5F + (float) Math.cos(angle) * 0.080F)));
    }

    static void draw(Matrix4f pose, MultiBufferSource buffers, PitchBlackTowerStaffEffects.Style style) {
        var vertices = buffers.getBuffer(PitchBlackTowerStaffImpacts.ImpactRenderState.TYPE);
        for (int layer = 0; layer < HEIGHT.length; layer++) {
            float lit = Mth.clamp((style.age() + 0.7F - layer * 1.15F) / 1.5F, 0, 1);
            lit *= Mth.clamp((1 - style.fade()) * 2.1F - layer * 0.39F, 0, 1);
            float pulse = Math.max(0, 1 - Math.abs(style.segmentAge() - layer * 1.25F - 1) / 2.5F)
                    * style.chargeStrength();
            for (int face = 0; face < 8; face++) {
                double angle = face * Math.PI / 4;
                Vec3 normal = new Vec3(Math.sin(angle), 0, Math.cos(angle));
                Vec3 across = new Vec3(normal.z, 0, -normal.x).scale(HALF_WIDTH[layer]);
                Vec3 center = new Vec3(0.5, HEIGHT[layer], 0.5).add(normal.scale(RADIUS[layer] + 0.002));
                Vec3 foot = center.add(0, -HALF_HEIGHT[layer], 0);
                Vec3 cap = center.add(0, HALF_HEIGHT[layer], 0);
                mirrorVertex(vertices, pose, foot.subtract(across), style.accent(), lit * (0.29F + pulse));
                mirrorVertex(vertices, pose, foot.add(across), style.accent(), lit * (0.29F + pulse));
                mirrorVertex(vertices, pose, center.add(across.scale(0.82)), style.rim(), lit * (0.53F + pulse));
                mirrorVertex(vertices, pose, center.subtract(across.scale(0.82)), style.rim(), lit * (0.53F + pulse));
                mirrorVertex(vertices, pose, center.subtract(across.scale(0.82)), style.rim(), lit * (0.53F + pulse));
                mirrorVertex(vertices, pose, center.add(across.scale(0.82)), style.rim(), lit * (0.53F + pulse));
                mirrorVertex(vertices, pose, cap, style.accent(), lit * (0.22F + pulse));
                mirrorVertex(vertices, pose, cap, style.accent(), lit * (0.22F + pulse));
            }
        }
    }

    private static void mirrorVertex(com.mojang.blaze3d.vertex.VertexConsumer vertices, Matrix4f pose,
                                     Vec3 point, int color, float alpha) {
        PitchBlackTowerStaffImpacts.vertex(vertices, pose, point, color, alpha);
    }
}
