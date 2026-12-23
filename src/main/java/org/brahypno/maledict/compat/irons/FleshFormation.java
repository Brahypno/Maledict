package org.brahypno.maledict.compat.irons;

final class FleshFormation {
    static int count(int level) {return level + 2;}
    static boolean ranged(int slot) {return (slot & 1) != 0;}

    // Same power progression as Raise Dead. Only power above its level-one baseline grants bonuses.
    static final int BASE_POWER = 10;
    static final int POWER_PER_LEVEL = 3;

    record Growth(double health, double attack) {}

    static Growth growth(float power) {
        double extra = Math.max(0, Math.min(40, power - BASE_POWER));
        return new Growth(extra * .015, extra * .01);
    }

    private FleshFormation() {}
}
