package org.brahypno.maledict.client.item.weapon.incursus.altar;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;

import java.util.List;

import static org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarEffects.smooth;

final class IncursusAltarGeometry {
    static final RenderType TYPE = State.TYPE;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 EAST = new Vec3(1, 0, 0);
    private static final Vec3 SOUTH = new Vec3(0, 0, 1);
    private static final int BLACK = 0x08050E;
    private static final int DARK_VIOLET = 0x501C7C;
    private static final int VIOLET = 0x9671ED;
    private static final int SILVER = 0xDBD4EB;
    private static final int WHITE = 0xF7F3FA;
    private static final float CORE_GLOW_EXTENT = 1.37F;
    private static final int[] FRAGMENT_COLORS = {
            0xFFFFB4, 0xF36D69, 0xC3A0FA, 0xF486DA, 0xD1F6DD, 0x79BDF5, 0xA0E16E, 0xFFAC62
    };

    @FunctionalInterface
    interface Path {
        Vec3 at(float t);
    }

    private final VertexConsumer vertices;
    private final Matrix4f transform;
    private final Vec3 camera;

    IncursusAltarGeometry(VertexConsumer vertices, Matrix4f transform, Vec3 camera) {
        this.vertices = vertices;
        this.transform = transform;
        this.camera = camera;
    }

    void spirit(int hue, float corruption, float collapse, Path orbit) {
        float remaining = 1 - collapse;
        int color = mix(mix(hue, VIOLET, corruption * 0.42F), SILVER, collapse);
        Path tail = t -> orbit.at(1 - t);
        ribbon(tail, 0, 1, 12, 0.070F * remaining, 0.43F * remaining, color);
        ribbon(tail, 0, 1, 12, 0.023F * remaining, 0.93F * remaining, color);
        flare(orbit.at(0), 0.072F * remaining, color, 0.85F * remaining);
    }

    private static float coreRadius(float corruption, float collapse) {
        return 0.14F + 0.19F * corruption + 0.21F * collapse;
    }

    static float coreExtent(float corruption, float collapse) {
        return coreRadius(corruption, collapse) * CORE_GLOW_EXTENT;
    }

    void core(Vec3 center, double time, float corruption, float collapse) {
        float radius = coreRadius(corruption, collapse);
        Vec3 face = camera.subtract(center).normalize();
        Vec3 right = rightOf(face);
        Vec3 up = face.cross(right);
        float opacity = Math.min(1, corruption * 2.6F);
        int rim = mix(VIOLET, SILVER, collapse);
        int core = mix(0x261135, BLACK, collapse);
        band(center, right, up, radius * 0.98F, radius * CORE_GLOW_EXTENT, 0, Mth.TWO_PI, 48,
                argb(rim, opacity * 0.54F), argb(DARK_VIOLET, 0));
        band(center, right, up, 0, radius, 0, Mth.TWO_PI, 48,
                argb(core, opacity), argb(core, opacity));
        band(center.add(face.scale(0.001)), right, up, radius * 0.995F, radius * 1.055F,
                0, Mth.TWO_PI, 48, argb(rim, opacity * 0.94F), argb(rim, opacity * 0.46F));
        for (int i = 0; i < 3; i++) {
            float angle = (float) (time * 0.08 % Mth.TWO_PI) + i * Mth.TWO_PI / 3;
            band(center, right, up, radius * 1.20F, radius * 1.26F, angle, 0.60F, 9,
                    argb(VIOLET, opacity * (1 - collapse) * 0.68F), argb(VIOLET, 0));
        }
    }

    void material(Vec3 source, Vec3 center, float age) {
        Path path = flow(source, center, 0.52, 0.61);
        float head = Mth.clamp(age / 8F, 0, 1);
        float tail = Mth.clamp((age - 5) / 8F, 0, 1);
        ribbon(path, tail, head, 15, 0.13F, 0.42F, VIOLET);
        ribbon(path, tail, head, 15, 0.036F, 0.95F, WHITE);
        if (age < 8) {
            flare(path.at(head), 0.15F, SILVER, 0.92F);
        }
        float pulse = smooth(age, 6, 13);
        float strength = smooth(age, 4, 7) * (1 - pulse);
        flare(center, 0.35F * strength, VIOLET, strength);
        ring(center, 0.56F * (1 - pulse) + 0.10F, 0.039F, VIOLET, strength);
    }

    void birth(Vec3 center, Vec3 itemPos, List<Vec3> sources, float age) {
        float burst = 1 - smooth(age, 0, 7);
        if (burst > 0) {
            flare(center, 0.95F * burst, WHITE, burst);
        }
        float spread = 1 - (1 - age / 30) * (1 - age / 30);
        Vec3 ringCenter = itemPos.add(0, -0.12, 0);
        float fade = 1 - smooth(age, 7, 27);
        ring(ringCenter, 0.26F + 4.25F * spread, 0.22F * fade, VIOLET, 0.52F * fade);
        ring(ringCenter, 0.32F + 4.25F * spread, 0.058F * fade, WHITE, 0.96F * fade);
        ring(ringCenter.add(0, 0.17, 0), 0.21F + 2.90F * spread, 0.071F * fade, SILVER, 0.52F * fade);

        float leading = Mth.clamp(age / 15, 0, 1);
        float trailing = Mth.clamp((age - 6) / 15, 0, 1);
        for (int i = 0; i < sources.size(); i++) {
            Path incoming = flow(sources.get(i), center, i % 2 == 0 ? 0.65 : -0.65, 0.46);
            Path rebound = t -> incoming.at(1 - t);
            ribbon(rebound, trailing, leading, 16, 0.11F, 0.69F * fade, VIOLET);
            ribbon(rebound, trailing, leading, 16, 0.036F, 0.97F * fade, WHITE);
            flare(sources.get(i), 0.29F, SILVER, smooth(age, 12, 15) * (1 - smooth(age, 15, 21)));
        }

        float shardAlpha = 1 - smooth(age, 6, 22);
        for (int i = 0; i < FRAGMENT_COLORS.length; i++) {
            double angle = i * Mth.TWO_PI / FRAGMENT_COLORS.length + 0.21;
            Vec3 offset = new Vec3(Math.cos(angle), Math.sin(angle * 2) * 0.34 + 0.16, Math.sin(angle));
            Vec3 start = center.add(offset.scale(0.39 + spread * (0.76 + 0.15 * (i % 3))));
            Vec3 end = start.add(offset.scale(0.23 + 0.10 * (i % 3)));
            ribbon(t -> start.lerp(end, t), 0, 1, 1, 0.049F, shardAlpha,
                    mix(FRAGMENT_COLORS[i], WHITE, burst * 0.65F));
        }
        flare(itemPos.add(0, 0.13, 0), 0.31F, VIOLET, 0.53F * (1 - smooth(age, 8, 25)));
    }

    private static Path flow(Vec3 source, Vec3 target, double bend, double rise) {
        Vec3 side = target.subtract(source).cross(UP).normalize().scale(bend);
        return t -> {
            double arch = Math.sin(t * Math.PI);
            return source.lerp(target, t).add(side.scale(arch)).add(0, rise * arch, 0);
        };
    }

    private void ribbon(Path path, float from, float to, int steps, float width, float alpha, int color) {
        if (to <= from || alpha <= 0 || width <= 0) {
            return;
        }
        Vec3 previous = path.at(from);
        Vec3 left = previous;
        Vec3 right = previous;
        int previousColor = argb(color, 0);
        for (int i = 1; i <= steps; i++) {
            float t = (float) i / steps;
            Vec3 point = path.at(Mth.lerp(t, from, to));
            Vec3 perpendicular = point.subtract(previous).cross(camera.subtract(point)).normalize();
            Vec3 thickness = perpendicular.scale(width * (0.12 + t * 0.88));
            Vec3 nextLeft = point.subtract(thickness);
            Vec3 nextRight = point.add(thickness);
            int nextColor = argb(color, alpha * t);
            quad(left, previousColor, right, previousColor, nextRight, nextColor, nextLeft, nextColor);
            left = nextLeft;
            right = nextRight;
            previous = point;
            previousColor = nextColor;
        }
    }

    private void flare(Vec3 center, float radius, int color, float alpha) {
        if (radius <= 0 || alpha <= 0) {
            return;
        }
        Vec3 face = camera.subtract(center).normalize();
        Vec3 right = rightOf(face);
        Vec3 up = face.cross(right);
        band(center, right, up, 0, radius, 0, Mth.TWO_PI, 12, argb(color, alpha), argb(color, 0));
        band(center, right, up, 0, radius * 0.37F, 0, Mth.TWO_PI, 8,
                argb(mix(color, WHITE, 0.74F), alpha * 0.9F), argb(color, 0));
    }

    private static Vec3 rightOf(Vec3 face) {
        Vec3 right = UP.cross(face).normalize();
        return right.lengthSqr() < 0.001 ? EAST : right;
    }

    private void ring(Vec3 center, float radius, float width, int color, float alpha) {
        band(center, EAST, SOUTH, Math.max(0, radius - width), radius, 0, Mth.TWO_PI, 56,
                argb(color, 0), argb(color, alpha));
        band(center, EAST, SOUTH, radius, radius + width, 0, Mth.TWO_PI, 56,
                argb(color, alpha), argb(color, 0));
    }

    private void band(Vec3 center, Vec3 x, Vec3 y, float inner, float outer, float start, float sweep,
                      int steps, int inside, int outside) {
        Vec3 previous = x.scale(Math.cos(start)).add(y.scale(Math.sin(start)));
        for (int i = 1; i <= steps; i++) {
            double angle = start + (double) sweep * i / steps;
            Vec3 next = x.scale(Math.cos(angle)).add(y.scale(Math.sin(angle)));
            quad(center.add(previous.scale(inner)), inside, center.add(previous.scale(outer)), outside,
                    center.add(next.scale(outer)), outside, center.add(next.scale(inner)), inside);
            previous = next;
        }
    }

    private void quad(Vec3 a, int ca, Vec3 b, int cb, Vec3 c, int cc, Vec3 d, int cd) {
        vertex(a, ca);
        vertex(b, cb);
        vertex(c, cc);
        vertex(a, ca);
        vertex(c, cc);
        vertex(d, cd);
    }

    private void vertex(Vec3 point, int color) {
        vertices.vertex(transform, (float) point.x, (float) point.y, (float) point.z).color(color).endVertex();
    }

    private static int mix(int a, int b, float t) {
        int red = (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255);
        int green = (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255);
        int blue = (int) Mth.lerp(t, a & 255, b & 255);
        return red << 16 | green << 8 | blue;
    }

    private static int argb(int color, float alpha) {
        return (int) (Mth.clamp(alpha, 0, 1) * 255) << 24 | color & 0xFFFFFF;
    }

    private static final class State extends RenderStateShard {
        static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_incursus_altar", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE));

        private State() {
            super("maledict_incursus_altar", () -> {}, () -> {});
        }
    }
}
