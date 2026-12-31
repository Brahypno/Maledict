package org.brahypno.maledict.client.item.curio;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.item.curio.PuppetThreadEffects.ThreadMesh;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** Diagonal wraps and their connecting silk, measured along the body contours. */
final class ThreadWeb {
    private static final int SECTORS = 12;
    private static final int STEPS = 12;

    // Each path goes once around the surface. The returns start where they
    // touch the upper and lower branches of the tether, two and one sectors out.
    private record Wrap(int origin, double start, double finish, double weight, double layer, double... heights) {
        double arrival(double sector) {
            double turns = (sector - origin) / SECTORS;
            return Mth.lerp(2 * Math.abs(turns - Math.rint(turns)), start, finish);
        }

        double height(int i) {
            return heights[Math.floorMod(i, SECTORS)];
        }

        Knot at(double sector) {
            int i = Mth.floor(sector);
            return new Knot(sector, height(i, sector - i), layer, arrival(sector));
        }

        // Round the reversals without overshooting either contact.
        double slope(int i) {
            double before = height(i) - height(i - 1), after = height(i + 1) - height(i);
            return before * after <= 0 ? 0 : 2 * before * after / (before + after);
        }

        double height(int i, double t) {
            double a = height(i), b = height(i + 1);
            return Mth.lerp(t * t * (3 - 2 * t), a, b)
                    + t * (1 - t) * ((1 - t) * slope(i) - t * slope(i + 1));
        }
    }

    private static final Wrap RISE = new Wrap(0, 0, 0.64, 1.55, 0.36,
            0.13, 0.49, 0.80, 0.96, 0.64, 0.26, -0.12, -0.47, -0.80, -0.94, -0.64, -0.27);
    private static final Wrap FALL = new Wrap(0, 0, 0.64, 1.24, 0.21,
            RISE.height(0), -0.30, -0.66, -0.88, -0.59, -0.24, 0.12, 0.48, 0.80, 0.92, 0.61, 0.37);
    private static final Wrap OVER = new Wrap(2, RISE.arrival(2), 0.82, 1.04, 0.14,
            0.72, 0.96, RISE.height(2), 0.29, -0.20, -0.62, -0.92, -0.71, -0.36, -0.06, 0.22, 0.53);
    private static final Wrap UNDER = new Wrap(11, RISE.arrival(11), 0.82, 0.92, 0.05,
            -0.57, -0.82, -0.97, -0.64, -0.17, 0.27, 0.66, 0.95, 0.62, 0.28, 0.02, RISE.height(11));

    private record Knot(double x, double y, double layer, double ready) {
        Knot nextTurn() {
            return new Knot(x + SECTORS, y, layer, ready);
        }

        Knot between(Knot other, double t) {
            return new Knot(Mth.lerp(t, x, other.x), Mth.lerp(t, y, other.y),
                    Mth.lerp(t, layer, other.layer), Math.max(ready, other.ready));
        }
    }

    // Locate the actual crossings once in unrolled surface coordinates. Both
    // arcs of a cell then end on the moving silk, even around a square corner.
    private static Knot crossing(Wrap a, Wrap b, int sector) {
        double lo = sector, hi = sector + 1;
        boolean above = a.height(sector) > b.height(sector);
        for (int i = 0; i < 16; i++) {
            double x = (lo + hi) * 0.5;
            if ((a.at(x).y > b.at(x).y) == above) lo = x;
            else hi = x;
        }
        return a.at(lo).between(b.at(lo), 0.5);
    }

    private record Stitch(Knot a, Knot b, Knot focus) {}
    private static final List<Stitch> STITCHES = new ArrayList<>();
    private static final double INNER = 0.50;

    // Each pair of adjacent hubs shares two corners. The last gap crosses
    // the seam, so its right edge is the front hub one turn farther along.
    private record Hub(Knot center, Wrap upLeft, Wrap upRight, Knot top, Knot bottom) {
        void spokes() {
            STITCHES.add(new Stitch(center, top, null));
            STITCHES.add(new Stitch(center, bottom, null));
        }
    }

    private static final Hub FRONT = new Hub(RISE.at(0), FALL, RISE, OVER.at(0.18), UNDER.at(-0.15));
    private static final Knot NW = crossing(FALL, OVER, -2), SW = RISE.at(-1);
    private static final Knot NE = RISE.at(2), SE = crossing(FALL, UNDER, 2);

    static {
        Hub right = new Hub(crossing(OVER, UNDER, 3), OVER, UNDER, RISE.at(3.48), FALL.at(3.36));
        Hub back = new Hub(crossing(RISE, FALL, 5), RISE, FALL, UNDER.at(5.95), OVER.at(5.53));
        Hub left = new Hub(crossing(OVER, UNDER, 9), UNDER, OVER, FALL.at(9.32), RISE.at(9.05));
        FRONT.spokes();
        right.spokes();
        back.spokes();
        left.spokes();
        gap(FRONT, right, NE, SE);
        gap(right, back, crossing(UNDER, RISE, 4), crossing(OVER, FALL, 4));
        gap(back, left, crossing(FALL, UNDER, 7), crossing(RISE, OVER, 7));
        gap(left, new Hub(FRONT.center.nextTurn(), FALL, RISE, FRONT.top.nextTurn(), FRONT.bottom.nextTurn()),
                NW.nextTurn(), SW.nextTurn());
    }

    private static void gap(Hub left, Hub right, Knot upper, Knot lower) {
        // Stop short of the opposite spoke, leaving a tapered opening instead
        // of a continuous line around the waist. Stagger the ends vertically.
        Knot a = upper.between(lower, 0.39).between(left.center, 0.18);
        Knot b = upper.between(lower, 0.61).between(right.center, 0.18);
        half(left, left.upRight, left.upLeft, upper, lower, a);
        half(right, right.upLeft, right.upRight, upper, lower, b);
        // The two long spans need an extra diagonal across the opening.
        if (right.center.x - left.center.x > SECTORS / 4.0) STITCHES.add(new Stitch(a, b, lower));
    }

    private static void half(Hub hub, Wrap high, Wrap low, Knot upper, Knot lower, Knot side) {
        Knot center = hub.center;
        STITCHES.add(new Stitch(center, side, null));
        for (double r : new double[]{INNER, 1.0}) {
            Knot a = r == 1 ? upper : high.at(Mth.lerp(r, center.x, upper.x));
            Knot b = r == 1 ? lower : low.at(Mth.lerp(r, center.x, lower.x));
            Knot mid = center.between(side, r);
            STITCHES.add(new Stitch(a, center.between(hub.top, r), center));
            STITCHES.add(new Stitch(a, mid, center));
            STITCHES.add(new Stitch(b, mid, center));
            STITCHES.add(new Stitch(b, center.between(hub.bottom, r), center));
        }
    }

    private final ThreadSurface surface;
    private final ThreadMesh mesh;
    private final double gauge, tension, spread;

    ThreadWeb(ThreadSurface surface, ThreadMesh mesh, double width, double height, double spread, double tension) {
        this.surface = surface;
        this.mesh = mesh;
        this.spread = spread;
        this.tension = tension;
        gauge = Mth.clamp(Math.min(height * 0.86, width) * 0.0345, 0.012, 0.037);
    }

    private Vec3 point(double u, double v, double layer) {
        double near = Math.max(0, 1 - Math.abs(u - Math.rint(u)) * 10 - Math.abs(v - RISE.height(0)) * 2);
        double lift = gauge * (0.94 + layer + near * tension * 1.4);
        return surface.at(u, v * (1 - 0.035 * tension), lift);
    }

    // Store the first inner scallop on each diagonal with the knot. The
    // tether can split onto these same points in either camera pass.
    record Anchor(Vec3 knot, Vec3 approach, Vec3 riseLeft, Vec3 riseRight, Vec3 fallLeft, Vec3 fallRight, double split) {
        Anchor project(Matrix4f matrix) {
            Vec3 end = project(matrix, knot);
            if (end == null) return null;
            Vec3 guide = project(matrix, approach);
            if (guide == null) guide = end;
            if (split == 0) return new Anchor(end, guide, null, null, null, null, 0);
            return new Anchor(end, guide, project(matrix, riseLeft), project(matrix, riseRight),
                    project(matrix, fallLeft), project(matrix, fallRight), split);
        }

        private static Vec3 project(Matrix4f matrix, Vec3 point) {
            Vec3 p = new Vec3(matrix.transformProject(point.toVector3f()));
            return p.z >= -0.05 ? null : p.scale(0.48 / -p.z);
        }
    }

    private Vec3 on(Wrap path, double sector) {
        return point(sector / SECTORS, path.at(sector).y, path.layer);
    }

    Anchor draw(float burst, int seed) {
        Vec3 lead = point(0, RISE.height(0), RISE.layer);
        Vec3 guide = surface.approach(lead);
        Anchor tip = new Anchor(lead, guide, null, null, null, null, 0);
        if (spread == 0 || !surface.hasContact()) return tip;
        if (burst > 0) {
            for (int k = 0; k < SECTORS; k++) {
                double u = (double) k / SECTORS;
                Vec3 a = point(u, RISE.height(k), 0);
                Vec3 b = point(u, FALL.height(k), 0);
                mesh.scatter(a, a.subtract(lead), k + seed, burst);
                mesh.scatter(b, b.subtract(lead), k + seed + 13, burst);
            }
            return tip;
        }

        for (Stitch stitch : STITCHES) sew(stitch);
        wind(UNDER);
        wind(OVER);
        wind(FALL);
        wind(RISE);
        double split = Mth.clamp((spread - 0.12) * 3.2, 0, 1);
        if (split == 0) return tip;
        return new Anchor(lead, guide, on(RISE, SW.x * INNER), on(RISE, NE.x * INNER),
                on(FALL, NW.x * INNER), on(FALL, SE.x * INNER), split);
    }

    private void wind(Wrap path) {
        if (spread <= path.start) return;
        for (int i = 0; i < SECTORS; i++) {
            double a = path.arrival(i), b = path.arrival(i + 1);
            if (spread <= Math.min(a, b)) continue;
            double progress = Mth.clamp((spread - Math.min(a, b)) / Math.abs(b - a), 0, 1);
            Vec3 prev = null, fibre = null;
            for (int j = 0; j <= STEPS; j++) {
                double along = Math.min(progress, j / (double) STEPS);
                double t = a < b ? along : 1 - along;
                double u = (i + t) / SECTORS, v = path.height(i, t);
                Vec3 end = point(u, v, path.layer);
                Vec3 companion = path == RISE ? point(u, v - 0.098 * Math.sin(2 * Math.PI * u), path.layer) : null;
                if (prev != null) {
                    double heat = tension * Math.max(0, 1 - Math.abs(path.arrival(i + t) - (1 - tension)) * 4);
                    mesh.band(a < b ? prev : end, a < b ? end : prev, gauge * path.weight, heat);
                    if (companion != null) mesh.filament(fibre, companion, gauge * 0.49, 0xd03a54);
                }
                prev = end;
                fibre = companion;
                if (along >= progress) break;
            }
        }
    }

    private void sew(Stitch stitch) {
        Knot a = stitch.a, b = stitch.b, hub = stitch.focus;
        double ready = Math.max(a.ready, b.ready);
        if (spread <= ready) return;
        double progress = Mth.clamp((spread - ready - (hub == null ? 0 : 0.07)) / 0.11, 0, 1);
        if (progress == 0) return;
        Vec3 prev = point(a.x / SECTORS, a.y, a.layer);
        for (int k = 1; k <= STEPS; k++) {
            double t = Math.min(progress, k / (double) STEPS);
            double x = Mth.lerp(t, a.x, b.x), y = Mth.lerp(t, a.y, b.y);
            if (hub != null) {
                double pull = t * (1 - t) * (0.80 - tension * 0.19);
                x = Mth.lerp(pull, x, hub.x);
                y = Mth.lerp(pull, y, hub.y);
            }
            Vec3 next = point(x / SECTORS, y, Mth.lerp(t, a.layer, b.layer));
            mesh.filament(prev, next, gauge * (hub == null ? 0.54 : 0.51 - 0.40 * t * (1 - t)),
                    hub == null ? 0xcd3852 : 0xb72c49);
            prev = next;
            if (t >= progress) break;
        }
    }
}
