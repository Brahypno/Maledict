package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects.BeamSegment;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects.Cast;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects.Style;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects.WorldPath;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

final class PitchBlackTowerStaffFirstPerson {
    private static final double NEAR_PLANE = 0.055;
    private static AimSample aimSample;
    private static PathSample pathSample;

    static void render(RenderHandEvent event, LocalPlayer caster, View view) {
        boolean offhand = event.getHand() == InteractionHand.OFF_HAND;
        HumanoidArm arm = offhand ? caster.getMainArm().getOpposite() : caster.getMainArm();
        boolean leftHand = arm == HumanoidArm.LEFT;
        ItemDisplayContext display = leftHand ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        PoseStack poses = event.getPoseStack();
        event.setCanceled(true);
        poses.pushPose();
        try {
            // Turn the mirror in toward the beam so the thick housing does not hide its origin.
            poses.translate(leftHand ? -0.42 : 0.42, -0.52 - event.getEquipProgress() * 0.6, -0.88);
            poses.mulPose(Axis.YP.rotationDegrees(leftHand ? 68 : -68));
            var client = Minecraft.getInstance();
            var stack = event.getItemStack();
            var model = client.getItemRenderer().getModel(stack, caster.level(), caster, caster.getId() + display.ordinal());

            poses.pushPose();
            model.applyTransform(display, poses, leftHand);
            poses.translate(-0.5, -0.5, -0.5);
            // Start just outside the visible lens surface, using the same transform as the mesh.
            Matrix4f itemPose = poses.last().pose();
            Vec3 front = PitchBlackTowerStaffMirrors.anchor(itemPose, 0);
            Vec3 back = PitchBlackTowerStaffMirrors.anchor(itemPose, 4);
            Vec3 mirror = front.lengthSqr() < back.lengthSqr() ? front : back;
            poses.popPose();

            drawBeam(event, caster, view, mirror);
            client.getEntityRenderDispatcher().getItemInHandRenderer().renderItem(caster, stack,
                    display, leftHand, poses, event.getMultiBufferSource(), event.getPackedLight());
            if (event.getMultiBufferSource() instanceof MultiBufferSource.BufferSource source) {
                source.endBatch();
            }
            poses.pushPose();
            model.applyTransform(display, poses, leftHand);
            poses.translate(-0.5, -0.5, -0.5);
            PitchBlackTowerStaffMirrors.draw(poses.last().pose(), event.getMultiBufferSource(), view.style());
            poses.popPose();
        } finally {
            poses.popPose();
        }
    }

    private static void drawBeam(RenderHandEvent event, LocalPlayer caster, View view, Vec3 tip) {
        long tick = caster.level().getGameTime();
        Matrix4f handProjection = RenderSystem.getProjectionMatrix();
        // 1.21 rotates the held pose out of camera space and reapplies that rotation in the shader.
        Matrix4f handModelView = RenderSystem.getModelViewMatrix();
        Matrix4f cameraToRender = new Matrix4f(handModelView).invert();
        Vec3 cameraTip = new Vec3(handModelView.transformPosition(tip.toVector3f()));
        if (view.cast().released()) {
            WorldPath path = view.cast().lastPath;
            if (path != null) {
                Matrix4f transform = new Matrix4f(handProjection).invert().mul(view.worldProjection());
                Vec3 from = project(transform, path.from().subtract(view.eye()));
                Vec3 to = project(transform, path.to().subtract(view.eye()));
                if (from.z < -NEAR_PLANE && to.z < -NEAR_PLANE && from.distanceToSqr(to) > 0.001) {
                    PitchBlackTowerStaffEffects.draw(cameraToRender, BeamSegment.between(from, to),
                            tick + (double) event.getPartialTick(), view.style(), event.getMultiBufferSource());
                }
            }
            return;
        }
        // Moving targets and block changes refresh each tick. Local aim changes refresh within the frame.
        if (aimSample == null || !aimSample.matches(caster, view, tick)) {
            Vec3 target = PitchBlackTowerStaffBeam.previewEndpoint(caster, view.eye(), view.direction(), view.piercing());
            aimSample = new AimSample(caster, tick, view.eye(), view.direction(), view.piercing(), target);
        }
        if (pathSample == null || !pathSample.matches(aimSample, view.worldProjection(), handProjection, cameraTip)) {
            HandPath path = visibleSegment(caster, view, cameraTip, handProjection, aimSample.target());
            pathSample = new PathSample(aimSample, view.worldProjection(), new Matrix4f(handProjection), cameraTip, path);
        }
        HandPath path = pathSample.path();
        view.cast().lastPath = path == null ? null : path.world();
        if (path != null) {
            PitchBlackTowerStaffEffects.draw(cameraToRender, path.segment(),
                    tick + (double) event.getPartialTick(), view.style(), event.getMultiBufferSource());
        }
    }

    static void clearPreview() {
        aimSample = null;
        pathSample = null;
    }

    @Nullable
    private static HandPath visibleSegment(LocalPlayer caster, View view, Vec3 tip,
                                              Matrix4f handProjection, Vec3 target) {
        // The world and held item have different projections. Convert through clip space to keep
        // the beam attached to the rendered head and still trace its visible segment in the world.
        Matrix4f worldToHand = new Matrix4f(handProjection).invert().mul(view.worldProjection());
        Vec3 to = project(worldToHand, target.subtract(view.eye()));
        if (tip.z >= -NEAR_PLANE || to.z >= -NEAR_PLANE) {
            return null;
        }
        Vec3 from = tip.scale(Math.min(1.0, to.z * 0.8 / tip.z));
        Vec3 muzzle = view.eye().add(project(new Matrix4f(worldToHand).invert(), from));
        Vec3 reachableMuzzle = PitchBlackTowerStaffEffects.clip(caster, view.eye(), muzzle);
        if (reachableMuzzle.distanceToSqr(muzzle) > 1.0E-6) {
            // Retract along the same screen ray so a nearby wall cannot put the muzzle behind it.
            double scale = Math.max(0.0, view.eye().distanceTo(reachableMuzzle) - 0.01)
                    / view.eye().distanceTo(muzzle);
            from = from.scale(scale);
            if (from.z >= -NEAR_PLANE) {
                return null;
            }
            muzzle = view.eye().lerp(muzzle, scale);
        }
        Vec3 end = PitchBlackTowerStaffEffects.clip(caster, muzzle, target);
        return muzzle.distanceToSqr(end) > 0.001
                ? new HandPath(BeamSegment.between(from, project(worldToHand, end.subtract(view.eye()))),
                        new WorldPath(muzzle, end)) : null;
    }

    private static Vec3 project(Matrix4f transform, Vec3 point) {
        return new Vec3(transform.transformProject(point.toVector3f()));
    }

    record View(Vec3 eye, Vec3 direction, Matrix4f worldProjection, Cast cast, Style style) {
        boolean piercing() {
            return cast.sample.piercing();
        }
    }

    private record HandPath(BeamSegment segment, WorldPath world) {}

    private record AimSample(LocalPlayer caster, long tick, Vec3 eye, Vec3 direction, boolean piercing, Vec3 target) {
        boolean matches(LocalPlayer caster, View view, long tick) {
            return this.caster == caster && this.tick == tick && piercing == view.piercing()
                    && eye.equals(view.eye()) && direction.equals(view.direction());
        }
    }

    private record PathSample(AimSample aim, Matrix4f worldProjection, Matrix4f handProjection,
                              Vec3 tip, @Nullable HandPath path) {
        boolean matches(AimSample aim, Matrix4f worldProjection, Matrix4f handProjection, Vec3 tip) {
            return this.aim == aim && this.tip.equals(tip)
                    && this.worldProjection.equals(worldProjection) && this.handProjection.equals(handProjection);
        }
    }

    private PitchBlackTowerStaffFirstPerson() {}
}
