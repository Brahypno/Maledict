package org.brahypno.maledict.config;

import net.minecraft.world.Difficulty;
import net.minecraftforge.common.ForgeConfigSpec;

public final class BossDamageLimitConfig {
    public final ForgeConfigSpec.BooleanValue scaleWithWorldDifficulty;
    public final ForgeConfigSpec.DoubleValue peacefulMultiplier;
    public final ForgeConfigSpec.DoubleValue easyMultiplier;
    public final ForgeConfigSpec.DoubleValue normalMultiplier;
    public final ForgeConfigSpec.DoubleValue hardMultiplier;

    BossDamageLimitConfig(ForgeConfigSpec.Builder builder) {
        builder.comment("Per-hit cap multipliers by world difficulty. 1.0 keeps the cap, 0.5 halves it.")
               .push("incomingDamage");
        scaleWithWorldDifficulty = builder
                .comment("Use the multiplier for the world difficulty at the time of the hit. Affects the cap only.")
                .define("scaleWithWorldDifficulty", false);
        peacefulMultiplier = builder.defineInRange("peacefulMultiplier", 1.0D, 0.0D, 100.0D);
        easyMultiplier = builder.defineInRange("easyMultiplier", 1.0D, 0.0D, 100.0D);
        normalMultiplier = builder.defineInRange("normalMultiplier", 1.0D, 0.0D, 100.0D);
        hardMultiplier = builder.defineInRange("hardMultiplier", 1.0D, 0.0D, 100.0D);
        builder.pop();
    }

    public float limit(float maximum, double fraction, Difficulty difficulty) {
        float baseLimit = maximum * (float) fraction;
        if (!scaleWithWorldDifficulty.get())
            return baseLimit;
        double multiplier = switch (difficulty) {
            case PEACEFUL -> peacefulMultiplier.get();
            case EASY -> easyMultiplier.get();
            case NORMAL -> normalMultiplier.get();
            case HARD -> hardMultiplier.get();
        };
        return (float) (baseLimit * multiplier);
    }
}
