package org.brahypno.maledict.common.entity.vicissitude.rig;

import org.brahypno.maledict.common.entity.vicissitude.rig.VicissitudeRigData.Joint;

import java.util.List;

/** Blender-exported wing bounds; regenerate with art/first-vicissitude/tools/build_blender.py. */
public final class VicissitudeMeshGeometry {
    public record Bounds(Joint joint, float minX, float minY, float minZ,
                         float maxX, float maxY, float maxZ) {}
    public static final List<Bounds> WINGS = List.of(
            new Bounds(Joint.WING_LEFT_FEATHER_1, -6.70618F, -1.59254F, -1.59891F, 14.39065F, 34.32185F, 4.18000F),
            new Bounds(Joint.WING_LEFT_FEATHER_2, -5.58927F, -2.02690F, -1.59891F, 22.98150F, 34.61826F, 4.94000F),
            new Bounds(Joint.WING_LEFT_FEATHER_3, -3.78715F, -2.82327F, -1.59891F, 28.80905F, 29.20638F, 5.70000F),
            new Bounds(Joint.WING_LEFT_FEATHER_4, -1.32657F, -4.91560F, -1.18362F, 29.86629F, 11.77964F, 6.46000F),
            new Bounds(Joint.WING_RIGHT_FEATHER_1, -14.39065F, -1.59254F, -1.59891F, 6.70618F, 34.32185F, 4.18000F),
            new Bounds(Joint.WING_RIGHT_FEATHER_2, -22.98150F, -2.02690F, -1.59891F, 5.24429F, 30.91209F, 4.94000F),
            new Bounds(Joint.WING_RIGHT_FEATHER_3, -20.53374F, -2.82327F, -1.59891F, 3.78715F, 29.20638F, 5.32000F),
            new Bounds(Joint.WING_RIGHT_FEATHER_4, -29.86629F, -4.91560F, -1.18362F, 1.32657F, 11.77964F, 6.46000F),
            new Bounds(Joint.WING_LEFT_UPPER, -1.04084F, -6.10976F, -3.43984F, 22.07300F, 23.01651F, 6.96000F),
            new Bounds(Joint.WING_LEFT_OUTER, -4.30378F, -6.22739F, -1.79569F, 14.40018F, 28.00677F, 5.22000F),
            new Bounds(Joint.WING_RIGHT_UPPER, -22.07300F, -6.10976F, -3.43984F, 1.04084F, 23.01651F, 6.96000F),
            new Bounds(Joint.WING_RIGHT_OUTER, -14.40018F, -6.22739F, -1.79569F, 4.30378F, 28.00677F, 5.22000F),
            new Bounds(Joint.WING_LEFT_FEATHERS, -19.00000F, -1.85000F, -1.85000F, 7.25000F, 2.54786F, 1.85000F),
            new Bounds(Joint.WING_RIGHT_FEATHERS, -7.25000F, -1.85000F, -1.85000F, 19.00000F, 2.54786F, 1.85000F),
            new Bounds(Joint.WING_LEFT_LOWER, 0.00000F, -1.85000F, -1.85000F, 4.00000F, 1.85000F, 1.85000F),
            new Bounds(Joint.WING_RIGHT_LOWER, -4.00000F, -1.85000F, -1.85000F, 0.00000F, 1.85000F, 1.85000F));
    public static final List<Bounds> BONE_WINGS = List.of(
            new Bounds(Joint.WING_LEFT_UPPER, -1.04084F, -39.61515F, -3.43984F, 90.00736F, 54.02119F, 8.71996F),
            new Bounds(Joint.WING_RIGHT_UPPER, -90.00736F, -39.61515F, -3.43984F, 1.04084F, 54.02119F, 8.71996F),
            new Bounds(Joint.WING_LEFT_FEATHER_1, -2.39379F, -1.59254F, -1.59891F, 3.11307F, 1.68451F, 1.94218F),
            new Bounds(Joint.WING_LEFT_FEATHER_2, -2.80320F, -2.02690F, -1.59891F, 2.94912F, 1.59254F, 2.25892F),
            new Bounds(Joint.WING_LEFT_FEATHER_3, -3.13114F, -2.82327F, -1.59891F, 3.13408F, 1.59254F, 2.58891F),
            new Bounds(Joint.WING_LEFT_FEATHER_4, -1.32657F, -3.98534F, -1.18362F, 5.79646F, 0.70848F, 3.21711F),
            new Bounds(Joint.WING_RIGHT_FEATHER_1, -3.11307F, -1.59254F, -1.59891F, 2.39379F, 1.68451F, 1.94218F),
            new Bounds(Joint.WING_RIGHT_FEATHER_2, -2.94912F, -2.02690F, -1.59891F, 2.80320F, 1.59254F, 2.25892F),
            new Bounds(Joint.WING_RIGHT_FEATHER_3, -3.13408F, -2.82327F, -1.59891F, 3.13114F, 1.59254F, 2.58891F),
            new Bounds(Joint.WING_RIGHT_FEATHER_4, -5.79646F, -3.98534F, -1.18362F, 1.32657F, 0.70848F, 3.21711F),
            new Bounds(Joint.WING_LEFT_OUTER, -0.99846F, -6.22739F, -1.79569F, 14.40018F, 1.49769F, 2.74440F),
            new Bounds(Joint.WING_RIGHT_OUTER, -14.40018F, -6.22739F, -1.79569F, 0.99846F, 1.49769F, 2.74440F),
            new Bounds(Joint.WING_LEFT_FEATHERS, -19.00000F, -1.85000F, -1.85000F, 7.25000F, 2.54786F, 1.85000F),
            new Bounds(Joint.WING_RIGHT_FEATHERS, -7.25000F, -1.85000F, -1.85000F, 19.00000F, 2.54786F, 1.85000F),
            new Bounds(Joint.WING_LEFT_LOWER, 0.00000F, -1.85000F, -1.85000F, 4.00000F, 1.85000F, 1.85000F),
            new Bounds(Joint.WING_RIGHT_LOWER, -4.00000F, -1.85000F, -1.85000F, 0.00000F, 1.85000F, 1.85000F));
    private VicissitudeMeshGeometry() {}
}
