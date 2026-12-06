package org.brahypno.maledict.common.item.curio.rune;

final class RottenBoneRisk {
    static final double CONTACT = 12;

    static boolean improves(double candidate, double origin) {
        return candidate < origin;
    }

    static double threat(double distance, boolean boss) {
        return Math.max(0, 1 - distance / 8) * (boss ? 80 : 8);
    }

    private RottenBoneRisk() {}
}
