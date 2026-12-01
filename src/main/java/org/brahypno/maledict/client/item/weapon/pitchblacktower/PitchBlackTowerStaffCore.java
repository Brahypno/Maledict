package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

final class PitchBlackTowerStaffCore {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 EAST = new Vec3(1, 0, 0);
    private static final int SPIRIT_CORE = 0xFAF0FF;
    private static final int PIERCING_CORE = 0xEDFEFF;

    static Shape shape(Vec3 from, Vec3 to, double length, float widthScale, double focusFraction) {
        Vec3 axis = to.subtract(from).scale(1.0 / length);
        Vec3 side = axis.cross(Math.abs(axis.y) > 0.9 ? EAST : UP).normalize();
        Vec3 top = axis.cross(side);
        double noseFraction = Math.min(0.095 / length, 0.18);
        double shoulderFraction = 1.0 - Math.min(0.18 / length, 0.23);
        Vec3 nose = from.lerp(to, noseFraction);
        Vec3 shoulder = from.lerp(to, shoulderFraction);
        double bodyFraction = (focusFraction - noseFraction) / (shoulderFraction - noseFraction);
        double radius = 0.015 * widthScale;
        Vec3[] directions = {side, top, side.reverse(), top.reverse()};
        Vec3[] front = new Vec3[directions.length];
        Vec3[] rear = new Vec3[directions.length];
        Vec3[] middle = new Vec3[directions.length];
        for (int face = 0; face < directions.length; face++) {
            front[face] = nose.add(directions[face].scale(radius));
            rear[face] = shoulder.add(directions[face].scale(radius * 0.64));
            middle[face] = front[face].lerp(rear[face], bodyFraction);
        }
        return new Shape(new Section(from, front, middle), new Section(to, rear, middle));
    }

    static void draw(Matrix4f pose, Section section, boolean piercing, MultiBufferSource buffers) {
        VertexConsumer vertices = buffers.getBuffer(CoreRenderState.TYPE);
        int color = piercing ? PIERCING_CORE : SPIRIT_CORE;
        int faceCount = section.shoulder().length;
        for (int face = 0; face < faceCount; face++) {
            int next = (face + 1) % faceCount;
            Vec3 a = section.shoulder()[face];
            Vec3 b = section.shoulder()[next];
            quad(vertices, pose, a, section.focus()[face], section.focus()[next], b, color);
            quad(vertices, pose, section.tip(), a, b, section.tip(), color);
        }
    }

    private static void quad(VertexConsumer vertices, Matrix4f pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        vertex(vertices, pose, a, color);
        vertex(vertices, pose, b, color);
        vertex(vertices, pose, c, color);
        vertex(vertices, pose, d, color);
    }

    private static void vertex(VertexConsumer vertices, Matrix4f pose, Vec3 point, int color) {
        vertices.vertex(pose, (float) point.x, (float) point.y, (float) point.z)
                .color(color >> 16 & 255, color >> 8 & 255, color & 255, 255).endVertex();
    }

    record Shape(Section incoming, Section outgoing) {}

    record Section(Vec3 tip, Vec3[] shoulder, Vec3[] focus) {}

    private static final class CoreRenderState extends RenderStateShard {
        // Lodestone's particle batch overrides the depth write mask. The opaque core uses vanilla batching.
        private static final RenderType TYPE = RenderType.create(
                "maledict_pitch_black_tower_staff_core", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                512, false, false, RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_DEPTH_WRITE)
                        .createCompositeState(false));

        private CoreRenderState() {
            super("maledict_pitch_black_tower_staff_core", () -> {}, () -> {});
        }
    }

    private PitchBlackTowerStaffCore() {}
}
