package org.brahypno.maledict.compat.irons;

// Compile with FleshFormation.java. Run org.brahypno.maledict.compat.irons.CheckFleshFormation.
public final class CheckFleshFormation {
    public static void main(String[] args) {
        checkGrowth(1, .5F, 24, 4);
        checkGrowth(1, 1, 24, 4);
        checkGrowth(1, 1.5F, 25.8, 4.2);
        checkGrowth(6, 1, 29.4, 4.6);
        checkGrowth(6, 1.5F, 33.9, 5.1);
        checkGrowth(6, 2, 38.4, 5.6);
        checkGrowth(6, 5, 38.4, 5.6);

        int[][] expected = {{2, 1}, {2, 2}, {3, 2}, {3, 3}, {4, 3}, {4, 4}};
        for (int level = 1; level <= expected.length; level++) {
            int count = FleshFormation.count(level);
            int ranged = 0;
            for (int slot = 0; slot < count; slot++) {
                if (FleshFormation.ranged(slot)) ranged++;
            }
            if (count - ranged != expected[level - 1][0] || ranged != expected[level - 1][1])
                throw new AssertionError("Formation at level " + level);
        }
    }

    private static void checkGrowth(int level, float multiplier, double health, double attack) {
        int base = FleshFormation.BASE_POWER + (level - 1) * FleshFormation.POWER_PER_LEVEL;
        var growth = FleshFormation.growth(base * multiplier);
        if (Math.abs(24 * (1 + growth.health()) - health) > 1e-6
                || Math.abs(4 * (1 + growth.attack()) - attack) > 1e-6)
            throw new AssertionError("Growth at level " + level + ", power " + multiplier);
    }
}
