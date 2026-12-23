package org.brahypno.maledict.compat.irons;

final class CrownRules {
    private CrownRules() {}

    static int wardCost(double ward, boolean exalted) {
        return Math.min(exalted ? 2 : 1, Math.max(0, (int)ward - 2));
    }

    static float restoreInput(float value, float speed) {
        float factor = .2f + speed - 1;
        return factor > 0 && factor < 1 ? value / factor : value;
    }

    // Snapshot on the server once per cast. The wheel uses the same formulas for preview.
    record Power(float multiplier) {
        Power {
            multiplier = Math.max(0, multiplier);
        }

        int duration() { return Math.max(200, Math.min(480, Math.round(320 * multiplier))); }
        // Full penalties below baseline. Above baseline, each +10% spell power adds 5% potency.
        float potency() { return Math.min(multiplier, (1 + multiplier) / 2); }
        float arcane() { return .25f * potency(); }
        float sacred() { return 4 * potency(); }
        float shard() { return 2.5f * potency(); }
        int decoyTicks() { return Math.max(1, Math.min(duration(), Math.round(60 * potency()))); }
        float decoyBlock() { return 6 * potency(); }
        float fall() { return 8 * potency(); }
        float counter() { return 2 * potency(); }
        float adaptation() { return 3 * potency(); }
        float flare(boolean fueled) { return (fueled ? 6 : 3) * potency(); }
    }

    static final class Surge {
        private final Power power;
        private float earned;

        Surge(Power power) { this.power = power; }

        float amplify(float damage, float remainingHealth) {
            float extra = damage * power.arcane();
            earned += Math.min(extra, Math.max(0, remainingHealth - damage));
            return damage + extra;
        }

        int refund(int paid) { return Math.min(paid / 2, (int)(earned * 2)); }
    }
}
