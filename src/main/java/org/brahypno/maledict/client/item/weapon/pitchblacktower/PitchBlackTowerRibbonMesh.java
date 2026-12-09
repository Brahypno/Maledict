package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.model.IQuadTransformer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class PitchBlackTowerRibbonMesh {
    private static final double AXIS = 0.5;
    private static final double CLEARANCE = 0.0035;

    static List<BakedQuad> fit(List<BakedQuad> body, List<BakedQuad> ribbon) {
        List<Face> tower = body.stream().map(Face::of).toList();
        List<Face> strip = ribbon.stream().map(Face::of).toList();
        Map<Point, Point> sections = ribbonSections(strip);
        Map<Point, Double> sectionScales = new HashMap<>();

        for (Face face : strip) {
            double outerRadiusSquared = 0;
            for (Face wall : tower) {
                if (wall.bottom <= face.top && wall.top >= face.bottom) {
                    outerRadiusSquared = Math.max(outerRadiusSquared, wall.radiusSquaredBetween(face.bottom, face.top));
                }
            }
            // Keep the whole face beyond the largest tower cross-section it passes, at any phase.
            double scale = Math.max(1, (Math.sqrt(outerRadiusSquared) + CLEARANCE) / face.innerSupport());
            for (Point point : face.points) {
                sectionScales.merge(sectionOf(sections, point), scale, Math::max);
            }
        }

        IQuadTransformer lift = quad -> {
            int[] data = quad.getVertices();
            for (int corner = 0; corner < 4; corner++) {
                int offset = corner * IQuadTransformer.STRIDE + IQuadTransformer.POSITION;
                Point point = Point.at(data, offset);
                double scale = sectionScales.get(sectionOf(sections, point));
                data[offset] = Float.floatToRawIntBits((float) (AXIS + point.x * scale));
                data[offset + 2] = Float.floatToRawIntBits((float) (AXIS + point.z * scale));
            }
            ForgeHooksClient.fillNormal(data, quad.getDirection(), true);
        };
        return lift.process(ribbon);
    }

    private static Map<Point, Point> ribbonSections(List<Face> ribbon) {
        Map<Point, Point> sections = new HashMap<>();
        for (Face face : ribbon) {
            for (Point point : face.points) {
                sections.putIfAbsent(point, point);
            }
            for (int i = 0; i < face.points.length; i++) {
                Point a = face.points[i];
                Point b = face.points[(i + 1) % face.points.length];
                // The short edges within a section have nearly the same azimuth.
                // Moving each section as a unit keeps its inside and outside faces in order.
                if (Math.abs(a.x * b.z - a.z * b.x) <= 0.08 * (a.x * b.x + a.z * b.z)) {
                    sections.put(sectionOf(sections, a), sectionOf(sections, b));
                }
            }
        }
        return sections;
    }

    private static Point sectionOf(Map<Point, Point> sections, Point point) {
        while (!point.equals(sections.get(point))) {
            point = sections.get(point);
        }
        return point;
    }

    private record Point(double x, double y, double z) {
        static Point at(int[] data, int offset) {
            return new Point(Float.intBitsToFloat(data[offset]) - AXIS, Float.intBitsToFloat(data[offset + 1]),
                    Float.intBitsToFloat(data[offset + 2]) - AXIS);
        }

        double radiusSquared() {
            return x * x + z * z;
        }

        double radiusSquaredAt(Point other, double height) {
            double fraction = (height - y) / (other.y - y);
            if (fraction <= 0 || fraction >= 1) {
                return 0;
            }
            double edgeX = x + (other.x - x) * fraction;
            double edgeZ = z + (other.z - z) * fraction;
            return edgeX * edgeX + edgeZ * edgeZ;
        }
    }

    private record Face(Point[] points, double bottom, double top) {
        static Face of(BakedQuad quad) {
            var points = new Point[4];
            double bottom = Double.POSITIVE_INFINITY;
            double top = Double.NEGATIVE_INFINITY;
            for (int corner = 0; corner < points.length; corner++) {
                int offset = corner * IQuadTransformer.STRIDE + IQuadTransformer.POSITION;
                Point point = Point.at(quad.getVertices(), offset);
                points[corner] = point;
                bottom = Math.min(bottom, point.y);
                top = Math.max(top, point.y);
            }
            return new Face(points, bottom, top);
        }

        double radiusSquaredBetween(double lower, double upper) {
            double largest = 0;
            // Clip the vertex pairs as well as the perimeter so this also bounds a bent quad's triangles.
            for (int corner = 0; corner < points.length; corner++) {
                Point start = points[corner];
                if (start.y >= lower && start.y <= upper) {
                    largest = Math.max(largest, start.radiusSquared());
                }
                for (int next = corner + 1; next < points.length; next++) {
                    Point end = points[next];
                    if (start.y != end.y) {
                        largest = Math.max(largest, start.radiusSquaredAt(end, lower));
                        largest = Math.max(largest, start.radiusSquaredAt(end, upper));
                    }
                }
            }
            return largest;
        }

        double innerSupport() {
            double x = 0;
            double z = 0;
            for (Point point : points) {
                x += point.x;
                z += point.z;
            }
            double length = Math.hypot(x, z);
            double support = Double.POSITIVE_INFINITY;
            for (Point point : points) {
                support = Math.min(support, (x * point.x + z * point.z) / length);
            }
            return support;
        }
    }

    private PitchBlackTowerRibbonMesh() {}
}
