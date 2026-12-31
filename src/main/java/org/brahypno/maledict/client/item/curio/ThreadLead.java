package org.brahypno.maledict.client.item.curio;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.item.curio.ThreadWeb.Anchor;

/** One continuous fibre from the clasp to the web, in world or projected hand coordinates. */
record ThreadLead(Vec3 start, Vec3 end, Vec3 clearance, Vec3 exit, Vec3 control,
                  Vec3 departure, Vec3 arrival, double join, double lift) {

    static Bundle bundle(Vec3 gem, Anchor[] anchors, boolean hand, double taut) {
        Vec3 direction = Vec3.ZERO;
        double nearest = Double.POSITIVE_INFINITY;
        int count = 0;
        for (Anchor anchor : anchors) {
            if (anchor == null) continue;
            Vec3 delta = anchor.knot().subtract(gem);
            direction = direction.add(delta.normalize());
            nearest = Math.min(nearest, delta.length());
            count++;
        }
        if (count < 2 || nearest < 1e-5) return new Bundle(gem, Vec3.ZERO, 0, hand, taut);
        direction = direction.scale(1.0 / count).add(0, 0.15, 0).normalize();
        if (direction.lengthSqr() < 0.5) direction = new Vec3(0, 1, 0);
        return new Bundle(gem, direction, Math.min(hand ? 0.105 : 1.10, nearest * 0.60), hand, taut);
    }

    record Bundle(Vec3 gem, Vec3 axis, double length, boolean hand, double taut) {
        ThreadLead to(Anchor anchor) {
            Vec3 end = anchor.knot(), delta = end.subtract(gem);
            Vec3 clearance = anchor.approach().subtract(end);
            if (length == 0) {
                double distance = delta.length();
                double lift = Math.min(8 * PuppetThreadEffects.ThreadMesh.width(gem), distance * 0.073);
                Vec3 sag = new Vec3(0, -4 * Math.min(0.30, distance * 0.065) * (1 - taut), 0);
                return new ThreadLead(gem, end, clearance, gem, gem, sag, sag, 0, lift * (1 - 0.40 * taut));
            }

            // The outer fibres peel away first. Use continuous angles, so
            // two targets passing each other never swap release points.
            Vec3 aim = delta.normalize();
            double along = aim.dot(axis);
            Vec3 lateral = aim.subtract(axis.scale(along));
            double turn = Mth.clamp((0.78 - along) / 0.45, 0, 1);
            turn = turn * turn * (3 - 2 * turn);
            double spread = Mth.lerp(turn, 2.8, 1.64);
            double distance = length * (1 - 0.22 * turn) / (1 + spread * (1 - along));
            Vec3 exit = gem.add(axis.scale(distance)).add(lateral.scale(distance * 0.105));
            Vec3 rest = end.subtract(exit);
            double span = rest.length();
            double slack = Math.min(0.30, span * 0.055) * (1 - taut);
            if (hand) {
                double width = Math.min(Math.abs(rest.x), 0.62);
                slack += width * (0.046 + 0.073 * width - 0.016 * taut);
            }

            // Even a shallow turn needs room when the target is far across the view.
            // Carry the tangent through both handles, capping the reach of long leads
            // so adjacent fibres separate instead of converging again.
            Vec3 tangent = axis.add(lateral.scale(0.21)).add(0, -0.16, 0);
            double arc = Math.min(span, length * Mth.lerp(turn, 3.2, 2.0));
            double speed = 1.30 * arc;
            Vec3 control = exit.subtract(tangent.scale(distance * 0.5));
            Vec3 departure = tangent.scale(speed).subtract(rest);
            Vec3 arrival = tangent.scale(Mth.lerp(turn, 0.18, 0.72) * arc)
                    .add(0, -6.75 * slack * (1 - 0.82 * turn), 0);
            return new ThreadLead(gem, end, clearance, exit, control, departure, arrival,
                    distance / (distance + speed), 0);
        }
    }

    boolean bundled() {
        return join > 0;
    }

    Vec3 at(double u) {
        // The quadratic and cubic have equal derivatives at this fibre's
        // own release point, including while the strands are in flight.
        if (u < join) {
            double t = u / join;
            return start.lerp(control, t).lerp(control.lerp(exit, t), t);
        }
        u = (u - join) / (1 - join);
        double rise = lift == 0 ? 0 : 20 * u * Math.pow(1 - u, 7) * lift;
        Vec3 point = exit.lerp(end, u).add(departure.lerp(arrival, u).scale(u * (1 - u)));
        // Crest before descending onto the web on a low, broad body.
        double approach = 12.20703125 * u * u * u * u * (1 - u);
        return point.add(0, rise, 0).add(clearance.scale(approach));
    }
}
