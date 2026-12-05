package org.brahypno.maledict.common.item.weapon.incursus;

import java.util.List;

/** Per-spirit prices and exact payment of each successive level. */
public record IncursusUpgradeCurve(double coefficient, double exponent, int lateBreakpoint, double lateExponent) {
    public static final long UNPAYABLE_COST = Long.MAX_VALUE;
    private static final int BREAKPOINT = 7;
    static final long MAX_SPIRITS_PER_INFUSION = 1_000_000L;
    private static final int MAX_LEVELS_PER_INFUSION = 4096;

    public IncursusUpgradeCurve(double coefficient, double exponent) {
        this(coefficient, exponent, BREAKPOINT, exponent);
    }

    public static IncursusUpgradeCurve fromConfig(double coefficient, Object value) {
        if (value instanceof List<?> parts) {
            return new IncursusUpgradeCurve(coefficient, ((Number) parts.get(0)).doubleValue(),
                    ((Number) parts.get(1)).intValue(), ((Number) parts.get(2)).doubleValue());
        }
        return new IncursusUpgradeCurve(coefficient, ((Number) value).doubleValue());
    }

    public static boolean isValidConfig(Object value) {
        if (value instanceof List<?> parts) {
            return parts.size() == 3 && isExponent(parts.get(0)) && isExponent(parts.get(2))
                    && parts.get(1) instanceof Number number
                    && number.doubleValue() >= BREAKPOINT && number.doubleValue() == number.intValue();
        }
        return isExponent(value);
    }

    private static boolean isExponent(Object value) {
        return value instanceof Number number && number.doubleValue() >= 1.0 && number.doubleValue() <= 100.0;
    }

    public long nextCost(double level) {
        double target = Math.max(1.0, Math.floor(level) + 1.0);
        double price;
        if (target <= BREAKPOINT) {
            price = Math.floor(coefficient * target);
        } else if (target > lateBreakpoint && lateExponent != exponent) {
            price = Math.ceil(rawFirstSegmentCost(lateBreakpoint) * Math.pow(target / lateBreakpoint, lateExponent));
        } else {
            price = Math.ceil(rawFirstSegmentCost(target));
        }
        if (!canAdvance(level) || !Double.isFinite(price) || price >= 0x1.0p63) {
            return UNPAYABLE_COST;
        }
        return Math.max(1L, (long) price);
    }

    private double rawFirstSegmentCost(double target) {
        if (exponent == Math.rint(exponent)) {
            // Divide last. For k=7, p=2, n=9, squaring (9/7) first
            // gives 81.00000000000001, charging an extra spirit.
            return coefficient * Math.pow(target, exponent) / Math.pow(BREAKPOINT, exponent - 1);
        }
        return coefficient * BREAKPOINT * Math.pow(target / BREAKPOINT, exponent);
    }

    long acceptedAmount(double level, long progress, long requested) {
        long cost = nextCost(level);
        if (cost == UNPAYABLE_COST || progress < 0 || requested <= 0) {
            return 0;
        }
        // If the next level is already paid from saved progress, that payment frees space.
        long balanceAfterPayment = progress >= cost ? progress - cost : progress;
        return Math.min(Math.min(requested, MAX_SPIRITS_PER_INFUSION), Long.MAX_VALUE - balanceAfterPayment);
    }

    public record Settlement(double level, long progress, int levelsGained) {}

    public Settlement settle(double level, long progress, long amount) {
        if (amount <= 0 || acceptedAmount(level, progress, amount) != amount) {
            throw new IllegalArgumentException("Invalid Incursus Blade infusion");
        }
        int gained = 0;
        // A config change can leave a very large old balance. Carry any unspent
        // spirits forward if settling all of it would monopolize the server tick.
        while (gained < MAX_LEVELS_PER_INFUSION && canAdvance(level)) {
            long cost = nextCost(level);
            if (cost == UNPAYABLE_COST) {
                break;
            }
            if (progress >= cost) {
                progress -= cost;
            } else {
                long outstanding = cost - progress;
                if (amount < outstanding) {
                    break;
                }
                amount -= outstanding;
                progress = 0;
            }
            level += 1.0;
            gained++;
        }
        return new Settlement(level, Math.addExact(progress, amount), gained);
    }

    static boolean canAdvance(double level) {
        // Beyond this point the persisted double cannot represent a one-level increase.
        return level >= 0.0 && level < 0x1.0p53;
    }
}
