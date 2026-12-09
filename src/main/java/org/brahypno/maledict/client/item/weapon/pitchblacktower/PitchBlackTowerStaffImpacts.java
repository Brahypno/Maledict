package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects.WorldPath;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam.End;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam.Trace;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleRegistry;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

final class PitchBlackTowerStaffImpacts {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 EAST = new Vec3(1, 0, 0);
    private static final int REFRACTION_TICKS = 6;
    private final Map<Integer, Long> refractions = new HashMap<>();
    private long blockOpened;
    private Trace lastTrace;

    void tick(ClientLevel level, Trace trace, boolean piercing, float water, Vec3 origin, @Nullable WorldPath path,
              long tick, int casterId) {
        if (trace.end() == End.BLOCK && !sameSurface(lastTrace, trace)) {
            blockOpened = tick;
        }
        lastTrace = trace;
        refractions.keySet().removeIf(id -> !piercing || trace.contacts().stream().noneMatch(hit -> hit.entityId() == id)
                || !alive(level, id));
        for (var hit : trace.contacts()) {
            if (piercing && alive(level, hit.entityId())) {
                refractions.compute(hit.entityId(), (id, last) -> last == null || tick - last >= REFRACTION_TICKS ? tick : last);
            }
        }

        var player = Minecraft.getInstance().player;
        if (player == null || player.distanceToSqr(origin) > 48 * 48) {
            return;
        }
        Vec3 reverse = origin.subtract(trace.endpoint()).normalize();
        if (trace.end() == End.BLOCK && (tick + casterId) % 3 == 0) {
            flake(level, trace.endpoint(), Vec3.atLowerCornerOf(trace.face().getNormal()), water);
        } else if (trace.end() == End.RANGE && (tick + casterId) % 8 == 0) {
            flake(level, trace.endpoint(), reverse, water);
        }
        for (var hit : trace.contacts()) {
            if ((tick + hit.entityId()) % 3 == 0 && alive(level, hit.entityId())) {
                Vec3 point = piercing && path != null ? path.alignContact(hit.point()) : hit.point();
                if (point != null) {
                    flake(level, point, reverse, water);
                }
            }
        }
    }

    void draw(Matrix4f pose, MultiBufferSource buffers, ClientLevel level, Vec3 camera, Vec3 origin,
              @Nullable WorldPath path, Trace previous,
              Trace trace, boolean piercing, PitchBlackTowerStaffEffects.Style style, double time, float partial) {
        if (trace.end() != End.BLOCK && trace.contacts().isEmpty()) {
            return;
        }
        if (trace.end() == End.BLOCK) {
            Vec3 point = sameSurface(previous, trace) ? previous.endpoint().lerp(trace.endpoint(), partial) : trace.endpoint();
            Vec3 normal = Vec3.atLowerCornerOf(trace.face().getNormal());
            Plane plane = Plane.at(point.subtract(camera).add(normal.scale(0.012)), normal);
            float growth = Mth.clamp((float) (time - blockOpened + 1) / 4, 0.32F, 1);
            drawOpening(buffers, pose, plane, 0.40 * growth, true);
        }
        for (var contact : trace.contacts()) {
            int id = contact.entityId();
            if (!alive(level, id)) {
                continue;
            }
            Vec3 point = contact.point();
            for (var old : previous.contacts()) {
                if (old.entityId() == id && old.point().distanceToSqr(point) < 4) {
                    point = old.point().lerp(point, partial);
                    break;
                }
            }
            Vec3 normal = origin.subtract(point).normalize();
            if (piercing && path != null) {
                // The hit ray starts at the eye. Place its contact on the visible ray from the mirror.
                point = path.alignContact(point);
                if (point == null) {
                    continue;
                }
                normal = path.from().subtract(path.to()).normalize();
            }
            if (normal.lengthSqr() < 0.1) {
                continue;
            }
            Plane plane = Plane.at(point.subtract(camera).add(normal.scale(0.028)), normal);
            if (piercing) {
                Long opened = refractions.get(id);
                if (opened != null) {
                    float progress = Mth.clamp((float) (time - opened) / REFRACTION_TICKS, 0, 1);
                    ripple(buffers.getBuffer(ImpactRenderState.TYPE), pose, plane, progress, style);
                }
            } else {
                drawOpening(buffers, pose, plane, 0.29, false);
            }
        }
    }

    private static boolean sameSurface(Trace a, Trace b) {
        if (a == null || a.end() != End.BLOCK || b.end() != End.BLOCK || a.face() != b.face()
                || a.endpoint().distanceToSqr(b.endpoint()) > 0.8) {
            return false;
        }
        return Math.abs(a.endpoint().subtract(b.endpoint()).dot(Vec3.atLowerCornerOf(b.face().getNormal()))) < 0.02;
    }

    private static boolean alive(ClientLevel level, int id) {
        return level.getEntity(id) instanceof LivingEntity living && living.isAlive();
    }

    private static void flake(ClientLevel level, Vec3 point, Vec3 outward, float water) {
        var random = level.random;
        Vec3 position = point.add(outward.scale(0.06));
        Vec3 velocity = outward.scale(0.023 + random.nextDouble() * 0.026)
                .add(random.triangle(0, 0.038), random.triangle(0, 0.038), random.triangle(0, 0.038));
        var light = new Color(PitchBlackTowerStaffEffects.color(0xE7D8FF, 0xA9F6FF, water));
        var shade = new Color(PitchBlackTowerStaffEffects.color(0x695092, 0x518FA4, water));
        WorldParticleBuilder.create(LodestoneParticleRegistry.SPARKLE_PARTICLE)
                .setColorData(ColorParticleData.create(light, shade).build())
                .setScaleData(GenericParticleData.create(0.044F, 0.012F).build())
                .setTransparencyData(GenericParticleData.create(0.77F, 0).build())
                .setLifetime(8 + random.nextInt(5)).setMotion(velocity).setFullBrightLighting()
                .spawn(level, position.x, position.y, position.z);
    }

    private static void drawOpening(MultiBufferSource buffers, Matrix4f pose, Plane plane, double radius, boolean block) {
        int points = block ? 9 : 7;
        double rotation = block ? 0.37 : 0.12;
        var mouth = new Vec3[points];
        var throat = new Vec3[points];
        var vertices = buffers.getBuffer(ImpactRenderState.TYPE);
        for (int i = 0; i < points; i++) {
            double angle = i * Math.PI * 2 / points + rotation;
            double width = radius * (0.51 + 0.14 * Math.sin(2 * angle + 0.6) + (i % 3) * 0.072);
            mouth[i] = plane.openingPoint(angle, width);
            throat[i] = plane.openingPoint(angle, width * 0.62).add(plane.up().scale(radius * 0.05));
        }
        for (int i = 0; i < points; i++) {
            int next = (i + 1) % points;
            Vec3 outer = plane.center().lerp(mouth[i], 1.32);
            Vec3 outerNext = plane.center().lerp(mouth[next], 1.32);
            int facet = i % 3 == 1 ? 0x695086 : 0x352544;
            vertex(vertices, pose, outer, 0x211429, 0);
            vertex(vertices, pose, outerNext, 0x211429, 0);
            vertex(vertices, pose, mouth[next], 0x211429, 0.72F);
            vertex(vertices, pose, mouth[i], 0x211429, 0.72F);
            vertex(vertices, pose, mouth[i], facet, 0.96F);
            vertex(vertices, pose, mouth[next], facet, 0.96F);
            vertex(vertices, pose, throat[next], 0x0B0715, 1);
            vertex(vertices, pose, throat[i], 0x0B0715, 1);
            quad(vertices, pose, plane.center(), throat[i], throat[next], plane.center(), 0x020109, 1);
        }
        PitchBlackTowerStaffCircle.drawOpeningStars(pose, buffers, plane.center(), throat);
    }

    private static void ripple(VertexConsumer vertices, Matrix4f pose, Plane plane, float progress,
                               PitchBlackTowerStaffEffects.Style style) {
        double radius = 0.16 + progress * 0.47;
        float alpha = (1 - progress) * 0.93F;
        for (int side = 0; side < 24; side++) {
            if (side % 8 == 7) {
                continue;
            }
            double start = side * (Math.PI / 12);
            double end = (side + 1) * (Math.PI / 12);
            double thickness = (side % 8 < 2 ? 0.028 : 0.011) * (1 - progress * 0.56);
            quad(vertices, pose, plane.point(start, radius), plane.point(end, radius),
                    plane.point(end, radius - thickness), plane.point(start, radius - thickness),
                    side % 4 == 0 ? style.rim() : style.accent(), alpha);
            if (side % 8 < 4) {
                double inner = radius * 0.77;
                line(vertices, pose, plane, plane.point(start, inner), plane.point(end, inner), 0.0045, style.rim(), alpha * 0.48F);
            }
        }
    }

    private static void line(VertexConsumer vertices, Matrix4f pose, Plane plane, Vec3 from, Vec3 to,
                             double width, int color, float alpha) {
        Vec3 offset = to.subtract(from).cross(plane.normal()).normalize().scale(width);
        quad(vertices, pose, from.add(offset), from.subtract(offset), to.subtract(offset), to.add(offset), color, alpha);
    }

    private static void quad(VertexConsumer vertices, Matrix4f pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color, float alpha) {
        vertex(vertices, pose, a, color, alpha);
        vertex(vertices, pose, b, color, alpha);
        vertex(vertices, pose, c, color, alpha);
        vertex(vertices, pose, d, color, alpha);
    }

    static void vertex(VertexConsumer vertices, Matrix4f pose, Vec3 point, int color, float alpha) {
        vertices.vertex(pose, (float) point.x, (float) point.y, (float) point.z)
                .color(color >> 16 & 255, color >> 8 & 255, color & 255, (int) (Mth.clamp(alpha, 0, 1) * 255)).endVertex();
    }

    private record Plane(Vec3 center, Vec3 normal, Vec3 right, Vec3 up) {
        static Plane at(Vec3 center, Vec3 normal) {
            Vec3 right = normal.cross(Math.abs(normal.y) > 0.9 ? EAST : UP).normalize();
            return new Plane(center, normal, right, normal.cross(right));
        }

        Vec3 point(double angle, double radius) {
            return center.add(right.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius));
        }

        Vec3 openingPoint(double angle, double radius) {
            return center.add(right.scale(Math.cos(angle) * radius * 0.67)).add(up.scale(Math.sin(angle) * radius));
        }
    }

    static final class ImpactRenderState extends RenderStateShard {
        static final RenderType TYPE = RenderType.create("maledict_pitch_black_tower_contacts",
                DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1024, false, true,
                RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));

        private ImpactRenderState() {
            super("maledict_pitch_black_tower_contacts", () -> {}, () -> {});
        }
    }
}
