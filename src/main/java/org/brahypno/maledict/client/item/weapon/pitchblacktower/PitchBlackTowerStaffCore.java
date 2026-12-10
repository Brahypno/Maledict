package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.brahypno.maledict.Maledict;
import org.joml.Matrix4f;

import java.io.IOException;

public final class PitchBlackTowerStaffCore {
    private static ShaderInstance shader;

    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pitch_black_tower_staff_core"),
                DefaultVertexFormat.POSITION_TEX_COLOR),
                instance -> shader = instance);
    }

    static void draw(Matrix4f pose, PitchBlackTowerStaffEffects.BeamSegment beam, double time,
                     int rim, float opacity, MultiBufferSource buffers) {
        if (shader == null) {
            return;
        }
        VertexConsumer vertices = buffers.getBuffer(CoreRenderState.TYPE);
        double length = beam.length();
        int steps = Mth.clamp((int) Math.ceil(length * 2.8), 5, 92);
        Vec3[] previous = new Vec3[4];
        Vec3[] next = new Vec3[4];
        crossSection(previous, beam, time, 0);
        for (int step = 1; step <= steps; step++) {
            double distance = step * length / steps;
            float start = (float) ((step - 1) * length / steps);
            // Texture U moves with the traveling folds, while cell placement in the shader uses the view ray.
            float scroll = (float) (time % 512 * 0.37);
            crossSection(next, beam, time, distance);
            for (int side = 0; side < 4; side++) {
                int adjacent = (side + 1) % 4;
                vertex(vertices, pose, previous[side], rim, opacity, start - scroll, 0);
                vertex(vertices, pose, previous[adjacent], rim, opacity, start - scroll, 1);
                vertex(vertices, pose, next[adjacent], rim, opacity, (float) distance - scroll, 1);
                vertex(vertices, pose, next[side], rim, opacity, (float) distance - scroll, 0);
            }
            Vec3[] swap = previous;
            previous = next;
            next = swap;
        }
    }

    private static void crossSection(Vec3[] corners, PitchBlackTowerStaffEffects.BeamSegment beam,
                                     double time, double distance) {
        double length = beam.length();
        double nose = Math.min(0.09, length * 0.24);
        double taper = Math.min(0.48, length * 0.38);
        double envelope = Math.min(1, Math.min(distance / nose, (length - distance) / taper));
        double radius = 0.056 * beam.widthScale() * Math.max(0, envelope) * (1 - 0.28 * distance / length);
        Vec3 center = beam.from().add(beam.axis().scale(distance));
        for (int corner = 0; corner < corners.length; corner++) {
            double angle = Math.PI * 0.5 * corner;
            double wave = Math.sin(distance * 2.6 - time * 0.25 + corner * 2.1);
            double fold = Math.max(0, 1 - Math.abs(Math.sin(distance * 1.34 - time * 0.33 + corner * 0.8)) * 3);
            double width = radius * (0.94 + 0.13 * wave + 0.25 * fold);
            corners[corner] = center.add(beam.right().scale(width * Math.cos(angle)))
                    .add(beam.up().scale(width * Math.sin(angle)));
        }
    }

    static void vertex(VertexConsumer vertices, Matrix4f pose, Vec3 point, int color, float alpha, float u, float v) {
        vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z)
                .setColor(color >> 16 & 255, color >> 8 & 255, color & 255, (int) (Mth.clamp(alpha, 0, 1) * 255))
                .setUv(u, v);
    }

    private static final class CoreRenderState extends RenderStateShard {
        private static final RenderType TYPE = RenderType.create("maledict_pitch_black_tower_staff_core",
                DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> PitchBlackTowerStaffCircle.starfieldShaderForDraw(shader)))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_DEPTH_WRITE)
                        .createCompositeState(false));

        private CoreRenderState() {
            super("maledict_pitch_black_tower_staff_core", () -> {}, () -> {});
        }
    }

    private PitchBlackTowerStaffCore() {}
}
