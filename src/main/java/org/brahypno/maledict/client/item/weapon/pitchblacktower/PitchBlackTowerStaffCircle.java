package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.brahypno.maledict.Maledict;
import org.joml.Matrix4f;

import java.io.IOException;

public final class PitchBlackTowerStaffCircle {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 EAST = new Vec3(1, 0, 0);
    private static final int SPIRIT_COLOR = 0xCF70FF;
    private static final int PIERCING_COLOR = 0x67E3FF;
    private static final int RING_COUNT = 7;
    private static final int RING_SIDES = 6;
    private static final float RING_ALPHA = 0.40F;
    private static final double RING_ANGLE_STEP = Math.toRadians(9);
    private static final double CORNER_ANGLE = Math.PI * 2 / RING_SIDES;
    private static final double RING_APOTHEM = Math.cos(CORNER_ANGLE / 2);
    // The farthest visible marks in Malum's ritual circle sit near 1.2 quad half-extents.
    private static final double RUNE_OUTLINE_RATIO = 1.2;
    private static final long STARTED_NANOS = System.nanoTime();
    private static ShaderInstance runeShader;
    private static ShaderInstance ringsShader;
    private static ShaderInstance starsShader;

    public static void registerShader(RegisterShadersEvent event) throws IOException {
        var runes = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pitch_black_tower_staff_runes");
        event.registerShader(new ShaderInstance(event.getResourceProvider(), runes, DefaultVertexFormat.POSITION_COLOR_TEX),
                shader -> runeShader = shader);
        var rings = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pitch_black_tower_staff_rings");
        event.registerShader(new ShaderInstance(event.getResourceProvider(), rings, DefaultVertexFormat.POSITION_COLOR_TEX),
                shader -> ringsShader = shader);
        var stars = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pitch_black_tower_staff_stars");
        event.registerShader(new ShaderInstance(event.getResourceProvider(), stars, DefaultVertexFormat.POSITION_COLOR_TEX),
                shader -> starsShader = shader);
    }

    private static ShaderInstance starfieldShaderForDraw(ShaderInstance shader) {
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        shader.safeGetUniform("RiftTime").set((System.nanoTime() - STARTED_NANOS) / 1.0E9F);
        shader.safeGetUniform("RiftCam").set((float) camera.x, (float) camera.y, (float) camera.z);
        return shader;
    }

    static void draw(Matrix4f pose, PitchBlackTowerStaffEffects.BeamSegment segment, double time,
                     boolean piercing, MultiBufferSource buffers) {
        double length = segment.length();
        double scale = Math.min(1, length / 1.4);
        double radiusScale = scale * scale;
        Vec3 from = segment.core().incoming().tip();
        Vec3 forward = segment.core().outgoing().tip().subtract(from).scale(1 / length);
        Vec3 right = forward.cross(Math.abs(forward.y) > 0.9 ? EAST : UP).normalize();
        Vec3 up = right.cross(forward);
        int color = piercing ? PIERCING_COLOR : SPIRIT_COLOR;

        Vec3 center = segment.focus();
        double runeHalfSize = 0.150 * radiusScale;
        drawOuterRings(pose, buffers, center, forward, right, up, scale, radiusScale, runeHalfSize, time);

        double angle = time * 0.085;
        double cos = Math.cos(angle) * runeHalfSize;
        double sin = Math.sin(angle) * runeHalfSize;
        drawRunes(buffers.getBuffer(CircleRenderState.RUNES), pose, center,
                right.scale(cos).add(up.scale(sin)), up.scale(cos).subtract(right.scale(sin)), color, 0.85F);
    }

    private static void drawOuterRings(Matrix4f pose, MultiBufferSource buffers, Vec3 center, Vec3 forward,
                                       Vec3 right, Vec3 up, double scale, double radiusScale, double runeHalfSize,
                                       double time) {
        boolean starfield = ringsShader != null;
        VertexConsumer rings = buffers.getBuffer(starfield ? CircleRenderState.STARRY_RINGS : CircleRenderState.DARK_RINGS);
        // Fit the clear opening across the nearest hexagon's flats to the rune's diameter.
        double nearestOpening = runeHalfSize * RUNE_OUTLINE_RATIO / RING_APOTHEM;
        drawRingLayers(rings, pose, center, forward, right, up, scale, radiusScale, nearestOpening, time, starfield);
        // Place starlight above the entire stack so another ring face cannot dim it.
        if (starsShader != null) {
            drawRingLayers(buffers.getBuffer(CircleRenderState.STARS), pose, center, forward, right, up,
                    scale, radiusScale, nearestOpening, time, true);
        }
    }

    private static void drawRingLayers(VertexConsumer rings, Matrix4f pose, Vec3 center, Vec3 forward,
                                       Vec3 right, Vec3 up, double scale, double radiusScale, double nearestOpening,
                                       double time, boolean starfield) {
        for (int layer = RING_COUNT - 1; layer >= 0; layer--) {
            double progress = layer / (double) (RING_COUNT - 1);
            double phase = time * 0.04 + layer * RING_ANGLE_STEP;
            Vec3 layerRight = right.scale(Math.cos(phase)).add(up.scale(Math.sin(phase)));
            Vec3 layerUp = up.scale(Math.cos(phase)).subtract(right.scale(Math.sin(phase)));
            Vec3 layerCenter = center.add(forward.scale(progress * 0.100 * scale));
            double size = 1 - progress * 0.29;
            double outer = 0.362 * radiusScale * size;
            double inner = nearestOpening * size;
            // The starfield reads red as its seed and green as the light on the ring's outer edge.
            int seed = (0x59 + (int) Math.round(progress * 14)) << 16;
            int outerColor = starfield ? seed | 0xD000 : 0x20202B;
            int innerColor = starfield ? seed : 0x090A12;
            drawRing(rings, pose, layerCenter, layerRight, layerUp, outer, inner, outerColor, innerColor);
        }
    }

    private static void drawRing(VertexConsumer vertices, Matrix4f pose, Vec3 center, Vec3 right, Vec3 up,
                                 double outer, double inner, int outerColor, int innerColor) {
        Vec3 corner = right;
        for (int side = 1; side <= RING_SIDES; side++) {
            double nextAngle = side * CORNER_ANGLE;
            Vec3 next = right.scale(Math.cos(nextAngle)).add(up.scale(Math.sin(nextAngle)));
            vertex(vertices, pose, center.add(corner.scale(outer)), outerColor, RING_ALPHA, 0.5F, 0.5F);
            vertex(vertices, pose, center.add(next.scale(outer)), outerColor, RING_ALPHA, 0.5F, 0.5F);
            vertex(vertices, pose, center.add(next.scale(inner)), innerColor, RING_ALPHA, 0.5F, 0.5F);
            vertex(vertices, pose, center.add(corner.scale(inner)), innerColor, RING_ALPHA, 0.5F, 0.5F);
            corner = next;
        }
    }

    private static void drawRunes(VertexConsumer vertices, Matrix4f pose, Vec3 center, Vec3 right, Vec3 up,
                                  int color, float alpha) {
        Vec3 left = center.subtract(right);
        Vec3 edge = center.add(right);
        vertex(vertices, pose, left.subtract(up), color, alpha, 0, 1);
        vertex(vertices, pose, edge.subtract(up), color, alpha, 1, 1);
        vertex(vertices, pose, edge.add(up), color, alpha, 1, 0);
        vertex(vertices, pose, left.add(up), color, alpha, 0, 0);
    }

    private static void vertex(VertexConsumer vertices, Matrix4f pose, Vec3 point, int color, float alpha,
                               float u, float v) {
        vertices.vertex(pose, (float) point.x, (float) point.y, (float) point.z)
                .color(color >> 16 & 255, color >> 8 & 255, color & 255, (int) (alpha * 255))
                .uv(u, v).endVertex();
    }

    private static final class CircleRenderState extends RenderStateShard {
        private static final TransparencyStateShard ADDITIVE_STARS = new TransparencyStateShard(
                "maledict_pitch_black_tower_staff_additive_stars", () -> {
                    RenderSystem.enableBlend();
                    RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                            GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
                }, () -> {
                    RenderSystem.disableBlend();
                    RenderSystem.defaultBlendFunc();
                });
        private static final RenderType STARRY_RINGS = rings("maledict_pitch_black_tower_staff_starry_rings",
                new ShaderStateShard(() -> starfieldShaderForDraw(ringsShader)), TRANSLUCENT_TRANSPARENCY);
        private static final RenderType DARK_RINGS = rings("maledict_pitch_black_tower_staff_dark_rings",
                new ShaderStateShard(GameRenderer::getPositionColorTexShader), TRANSLUCENT_TRANSPARENCY);
        private static final RenderType STARS = rings("maledict_pitch_black_tower_staff_stars",
                new ShaderStateShard(() -> starfieldShaderForDraw(starsShader)), ADDITIVE_STARS);
        private static final RenderType RUNES = RenderType.create("maledict_pitch_black_tower_staff_ritual_circle",
                DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 256, false, false,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> runeShader))
                        .setTextureState(new TextureStateShard(ResourceLocation.fromNamespaceAndPath("malum",
                                "textures/particle/ritual_circle.png"), true, false))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));

        private static RenderType rings(String name, ShaderStateShard shader, TransparencyStateShard transparency) {
            return RenderType.create(name, DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS,
                    512, false, true, RenderType.CompositeState.builder()
                            .setShaderState(shader)
                            .setTextureState(new TextureStateShard(ResourceLocation.fromNamespaceAndPath("minecraft",
                                    "textures/misc/white.png"), false, false))
                            .setTransparencyState(transparency)
                            .setCullState(NO_CULL)
                            .setDepthTestState(LEQUAL_DEPTH_TEST)
                            .setWriteMaskState(COLOR_WRITE)
                            .createCompositeState(false));
        }

        private CircleRenderState() {
            super("maledict_pitch_black_tower_staff_circle", () -> {}, () -> {});
        }
    }

    private PitchBlackTowerStaffCircle() {}
}
