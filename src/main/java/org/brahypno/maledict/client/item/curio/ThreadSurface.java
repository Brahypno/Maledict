package org.brahypno.maledict.client.item.curio;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Short-lived cylindrical coordinates on the animated body. One turn runs front, side, back, side. */
public final class ThreadSurface {
    private static final Map<LivingEntity, Mesh> FRAME = new IdentityHashMap<>();
    private static final int STEPS = 48;
    private static final int HALF_ROWS = 12;
    private static final double[] SIN = new double[STEPS], COS = new double[STEPS];

    static {
        for (int i = 0; i < STEPS; i++) {
            SIN[i] = Math.sin(i * Math.PI * 2 / STEPS);
            COS[i] = Math.cos(i * Math.PI * 2 / STEPS);
        }
    }

    private final Vec3 center, side, front, axis;
    private final double w, h, reachLimit;
    private final double[][] support = new double[2 * HALF_ROWS + 1][STEPS];
    private final Vec3[][] rings = new Vec3[2 * HALF_ROWS + 1][STEPS + 1];
    private boolean contact;

    static void clear() {
        FRAME.clear();
    }

    public static MultiBufferSource capture(LivingEntity body, MultiBufferSource buffers) {
        if (!PuppetThreadEffects.targeting(body.getId()) || FRAME.containsKey(body)) return buffers;
        var mesh = new Mesh();
        FRAME.put(body, mesh);
        return type -> {
            var buffer = buffers.getBuffer(type);
            return type.format() == DefaultVertexFormat.NEW_ENTITY && type.mode() == VertexFormat.Mode.QUADS
                    ? VertexMultiConsumer.create(mesh, buffer) : buffer;
        };
    }

    ThreadSurface(LivingEntity target, Matrix4f view, Vec3 center, Vec3 towardCaster, float partial) {
        double width = Math.max(0.1, target.getBbWidth());
        double height = Math.max(0.1, target.getBbHeight());
        // Turn the spool along the torso of a low, long creature. The silk passes
        // over its back and under its belly instead of spanning the tips of its feet.
        if (width > height * 1.15) {
            float yaw = Mth.rotLerp(partial, target.yBodyRotO, target.yBodyRot) * Mth.DEG_TO_RAD;
            axis = new Vec3(0, 0, 1).yRot(-yaw);
            Vec3 lateral = towardCaster.subtract(axis.scale(towardCaster.dot(axis)));
            front = lateral.add(0, 1.1, 0).normalize();
            w = height * 0.48;
            this.center = center.subtract(axis.scale(width * 0.095));
            h = width * 0.48 + Math.min(1.0 / 16, height * 0.20);
            // On small bodies, individual model cubes can reach past the hitbox.
            // Allow at least a six-pixel radius before rejecting a distant limb.
            reachLimit = Math.min(2.6, Math.max(1.24, 6.0 / 16 / w));
        } else {
            this.center = center;
            axis = new Vec3(0, 1, 0);
            front = towardCaster;
            w = width * 0.5;
            // Leave the face clear on tall bodies while allowing a broad body to use its full height.
            double squat = Mth.clamp((2.6 - height / width) / 1.6, 0, 1);
            h = height * (0.247 + 0.205 * squat);
            reachLimit = Mth.clamp(2.6 - height / width * 0.50, 1.44, 2.1);
        }
        side = axis.cross(front);
        Mesh mesh = FRAME.get(target);
        if (mesh == null) return;
        Matrix4f inverse = new Matrix4f(view).invert();
        var corners = new Vec3[4];
        for (int i = 0; i + 3 < mesh.vertices.size(); i += 4) {
            for (int j = 0; j < 4; j++) {
                Vec3 v = new Vec3(inverse.transformPosition(mesh.vertices.get(i + j), new Vector3f()))
                        .subtract(this.center);
                corners[j] = new Vec3(v.dot(side) / w, v.dot(axis) / h, v.dot(front) / w);
            }
            slice(corners);
        }
        if (!contact) return;
        // A wide head can overlap the last few torso slices. Follow the shoulder
        // profile there, so the silk doesn't flare out to the edge of the jaw.
        if (axis.y == 1 && height > width * 1.6) {
            int shoulder = HALF_ROWS + HALF_ROWS * 2 / 3;
            for (int j = shoulder + 1; j < support.length; j++) {
                double margin = (j - shoulder) * h / w / HALF_ROWS * 0.04;
                for (int k = 0; k < STEPS; k++) {
                    support[j][k] = Math.min(support[j][k], support[shoulder][k] + margin);
                }
            }
        }
        // Keep the cloth under tension between adjacent slices, e.g. just below a shoulder.
        double slope = h / w / HALF_ROWS * 0.83;
        for (int j = 1; j < support.length; j++) bridge(j, j - 1, slope);
        for (int j = support.length - 2; j >= 0; j--) bridge(j, j + 1, slope);
        // Span the small notches between cuboids. Never pull a contact inside the model.
        for (int k = 0; k < STEPS; k++) {
            double previous = support[0][k];
            for (int j = 1; j < support.length - 1; j++) {
                double current = support[j][k];
                double next = support[j + 1][k];
                support[j][k] = Math.max(current, (previous + 2 * current + next) * 0.25);
                previous = current;
            }
        }
        for (int j = 0; j < rings.length; j++) buildRing(j);
    }

    boolean hasContact() {
        return contact;
    }

    private void bridge(int j, int other, double slope) {
        for (int k = 0; k < STEPS; k++) {
            support[j][k] = Math.max(support[j][k], support[other][k] - slope);
        }
    }

    // A taut wrap takes the outer tangent between contact points. Intersect the model
    // faces with each transverse plane, keeping their support in each compass direction.
    private void slice(Vec3[] face) {
        for (int k = 0; k < 4; k++) {
            Vec3 a = face[k], b = face[(k + 1) % 4];
            if (a.y > b.y) {
                Vec3 swap = a;
                a = b;
                b = swap;
            }
            if (b.y - a.y < 1e-6) continue;
            int first = Math.max(-HALF_ROWS, (int) Math.ceil(a.y * HALF_ROWS));
            int last = Math.min(HALF_ROWS, (int) Math.floor(b.y * HALF_ROWS));
            for (int j = first; j <= last; j++) {
                double t = (j / (double) HALF_ROWS - a.y) / (b.y - a.y);
                double x = Mth.lerp(t, a.x, b.x), z = Mth.lerp(t, a.z, b.z);
                double distance = Math.hypot(x, z);
                if (distance > reachLimit) continue;
                if (j == 0) contact = true;
                double[] row = support[j + HALF_ROWS];
                for (int i = 0; i < STEPS; i++) {
                    row[i] = Math.max(row[i], SIN[i] * x + COS[i] * z);
                }
            }
        }
    }

    // Measure each closed contour by arc length. Uniform angles would compress half
    // of a wide mob's web onto its narrower face and stretch the corner cells.
    private void buildRing(int row) {
        double[] limits = support[row];
        Vec3[] outline = new Vec3[STEPS + 1];
        double[] distances = new double[STEPS + 1];
        for (int i = 0; i < STEPS; i++) {
            double r = reachLimit;
            for (int offset = 1 - STEPS / 4; offset < STEPS / 4; offset++) {
                int k = (i + offset + STEPS) % STEPS;
                r = Math.min(r, Math.max(0.18, limits[k]) / COS[(offset + STEPS) % STEPS]);
            }
            outline[i] = side.scale(SIN[i] * r * w).add(front.scale(COS[i] * r * w));
        }
        outline[STEPS] = outline[0];
        for (int i = 1; i <= STEPS; i++) {
            distances[i] = distances[i - 1] + outline[i].distanceTo(outline[i - 1]);
        }
        int segment = 1;
        for (int i = 0; i < STEPS; i++) {
            double distance = distances[STEPS] * i / STEPS;
            while (distances[segment] < distance) segment++;
            double t = (distance - distances[segment - 1]) / (distances[segment] - distances[segment - 1]);
            rings[row][i] = outline[segment - 1].lerp(outline[segment], t);
        }
        rings[row][STEPS] = rings[row][0];
    }

    // On a horizontal torso the knot sits on the back. Clear the highest
    // sampled contour on approach, including a head in front of the knot.
    Vec3 approach(Vec3 knot) {
        if (!contact || axis.y != 0) return knot;
        double crest = knot.y;
        for (Vec3[] ring : rings) {
            for (Vec3 offset : ring) crest = Math.max(crest, center.y + offset.y);
        }
        return new Vec3(knot.x, crest + w * 0.58, knot.z);
    }

    Vec3 at(double turn, double height, double lift) {
        if (!contact) return center.add(front.scale(w));
        double column = (turn - Math.floor(turn)) * STEPS;
        double row = Mth.clamp(height, -1, 1) * HALF_ROWS + HALF_ROWS;
        int i = Math.min(Mth.floor(column), STEPS - 1);
        int j = Math.min(Mth.floor(row), HALF_ROWS * 2 - 1);
        Vec3 lower = rings[j][i].lerp(rings[j][i + 1], column - i);
        Vec3 upper = rings[j + 1][i].lerp(rings[j + 1][i + 1], column - i);
        Vec3 radial = lower.lerp(upper, row - j);
        // A chord between two samples can cut inside a square corner. Push the
        // stitch back to the closest supporting plane along its radial direction.
        double x = radial.dot(side) / w, z = radial.dot(front) / w;
        double ratio = 0;
        for (int k = 0; k < STEPS; k++) {
            double extent = Math.max(0.18, Mth.lerp(row - j, support[j][k], support[j + 1][k]));
            ratio = Math.max(ratio, (SIN[k] * x + COS[k] * z) / extent);
        }
        if (ratio > 0 && ratio < 1) radial = radial.scale(1 / ratio);
        return center.add(axis.scale(height * h)).add(radial).add(radial.normalize().scale(lift));
    }

    private static final class Mesh implements VertexConsumer {
        private final List<Vector3f> vertices = new ArrayList<>();

        @Override public VertexConsumer vertex(double x, double y, double z) {
            vertices.add(new Vector3f((float) x, (float) y, (float) z));
            return this;
        }

        @Override public VertexConsumer color(int r, int g, int b, int a) { return this; }
        @Override public VertexConsumer uv(float u, float v) { return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
        @Override public VertexConsumer uv2(int u, int v) { return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { return this; }
        @Override public void endVertex() {}
        @Override public void defaultColor(int r, int g, int b, int a) {}
        @Override public void unsetDefaultColor() {}
    }
}
