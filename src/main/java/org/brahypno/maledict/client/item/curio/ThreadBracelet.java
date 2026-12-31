package org.brahypno.maledict.client.item.curio;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderHandEvent;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class ThreadBracelet extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final Map<Integer, Vec3> WRISTS = new HashMap<>();
    private static final float WRIST_Y = 6f / 16;

    public ThreadBracelet(PlayerRenderer renderer) {
        super(renderer);
    }

    static void clear() {
        WRISTS.clear();
    }

    static Vec3 wrist(int id, Matrix4f view) {
        Vec3 point = WRISTS.get(id);
        return point == null ? null : new Vec3(new Matrix4f(view).invert().transformPosition(point.toVector3f()));
    }

    @Override
    public void render(PoseStack poses, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float walk, float speed, float partial, float age, float yaw, float pitch) {
        float castAge = PuppetThreadEffects.castAge(player, partial);
        if (castAge < 0 || player.isInvisible()) return;
        poses.pushPose();
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        (right ? getParentModel().rightArm : getParentModel().leftArm).translateAndRotate(poses);
        boolean slim = player.getModelName().equals("slim");
        poses.translate((right ? -1 : 1) * (slim ? 0.03125 : 0.0625), WRIST_Y, 0);
        WRISTS.put(player.getId(), ThreadBraceletModel.draw(poses, buffers, slim, castAge, light));
        poses.popPose();
    }

    static void hand(RenderHandEvent event, LocalPlayer player, float age, Consumer<Vec3> drawLeads) {
        var poses = event.getPoseStack();
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        int sign = right ? 1 : -1;
        boolean slim = player.getModelName().equals("slim");
        var buffers = event.getMultiBufferSource();
        var renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                .<AbstractClientPlayer>getRenderer(player);
        event.setCanceled(true);
        poses.pushPose();
        try {
            double raise = Math.min(1, Math.min(age / 3.2, (17 - age) / 4.0));
            double pull = Math.sin(Math.PI * Math.min(age / 14, 1));
            poses.translate(sign * (0.66 - pull * 0.065), -0.67 + 0.18 * raise, -1.13 - pull * 0.07);
            poses.mulPose(Axis.YP.rotationDegrees(sign * 35));
            poses.mulPose(Axis.XP.rotationDegrees(-60));
            // Turn the inside edge of the cuff towards the crosshair.
            poses.mulPose(Axis.YP.rotationDegrees(180 - sign * 37));
            poses.translate(sign * (slim ? 0.34375 : 0.375), -0.55, 0);
            if (right) renderer.renderRightHand(poses, buffers, event.getPackedLight(), player);
            else renderer.renderLeftHand(poses, buffers, event.getPackedLight(), player);
            var model = renderer.getModel();
            (right ? model.rightArm : model.leftArm).translateAndRotate(poses);
            poses.translate(-sign * (slim ? 0.03125 : 0.0625), WRIST_Y, 0);
            Vec3 tip = ThreadBraceletModel.draw(poses, buffers, slim, age, event.getPackedLight());
            // The projected silk writes only colour. Draw the item last so its opaque
            // pixels cover the distant leads while the arm still occludes the grip.
            drawLeads.accept(tip.scale(0.42 / -tip.z));
            if (!event.getItemStack().isEmpty()) {
                poses.translate(-sign * 0.075, 0.25, -0.035);
                poses.mulPose(Axis.YP.rotationDegrees(sign * 83));
                poses.mulPose(Axis.XP.rotationDegrees(-90));
                poses.scale(0.86f, 0.86f, 0.86f);
                var display = right ? net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                        : net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
                Minecraft.getInstance().getEntityRenderDispatcher().getItemInHandRenderer().renderItem(player,
                        event.getItemStack(), display, !right, poses, buffers, event.getPackedLight());
            }
        } finally {
            poses.popPose();
        }
    }
}
