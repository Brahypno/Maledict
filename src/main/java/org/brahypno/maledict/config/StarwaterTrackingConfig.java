package org.brahypno.maledict.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.brahypno.changelib.projectile.GuidanceProfile;
import org.brahypno.changelib.projectile.GuidanceProfile.SearchCone;
import org.brahypno.changelib.projectile.GuidanceProfile.Steering;

import java.util.List;

public final class StarwaterTrackingConfig {
    private final ModConfigSpec.DoubleValue deflectionMin;
    private final ModConfigSpec.DoubleValue deflectionMax;
    private final ModConfigSpec.DoubleValue initialRadius;
    private final ModConfigSpec.DoubleValue initialHalfAngle;
    private final ModConfigSpec.DoubleValue flightRadius;
    private final ModConfigSpec.DoubleValue flightHalfAngle;
    private final ModConfigSpec.EnumValue<Steering> defaultMode;
    private final ModConfigSpec.DoubleValue constantSpeedStrength;
    private final ModConfigSpec.DoubleValue interpolationStrength;
    private final ModConfigSpec.DoubleValue accelerationStrength;
    private final ModConfigSpec.ConfigValue<List<? extends String>> projectileOverrides;

    StarwaterTrackingConfig(ModConfigSpec.Builder builder) {
        builder.push("starwaterReflection");
        deflectionMin = builder.defineInRange("deflectionMinDegrees", 2.0D, 0.0D, 90.0D);
        deflectionMax = builder.defineInRange("deflectionMaxDegrees", 4.0D, 0.0D, 90.0D);
        initialRadius = builder.defineInRange("initialSearchRadius", 20.0D, 1.0D, 64.0D);
        initialHalfAngle = builder.defineInRange("initialSearchHalfAngle", 30.0D, 1.0D, 90.0D);
        flightRadius = builder.defineInRange("flightSearchRadius", 12.0D, 1.0D, 64.0D);
        flightHalfAngle = builder.defineInRange("flightSearchHalfAngle", 60.0D, 1.0D, 90.0D);
        defaultMode = builder.defineEnum("defaultMode", Steering.VELOCITY_INTERPOLATION);
        constantSpeedStrength = builder.comment("Maximum turn angle in degrees per tick.")
                .defineInRange("constantSpeedStrength", 12.0D, 0.001D, 180.0D);
        interpolationStrength = builder.defineInRange("interpolationStrength", 0.28D, 0.001D, 1.0D);
        accelerationStrength = builder.comment("Velocity added toward the target each tick, in blocks per tick.")
                .defineInRange("accelerationStrength", 0.08D, 0.001D, 1.0D);
        projectileOverrides = builder.comment(
                "Per-type overrides as entity_id=MODE[,strength]. The first entry for each type wins.",
                "Omit strength to use that mode's global strength. Leave MODE empty to override only strength.",
                "Examples: minecraft:arrow=CONSTANT_SPEED,15 and minecraft:snowball=,0.15")
                .defineListAllowEmpty("projectileOverrides", List.of(), () -> "minecraft:arrow=CONSTANT_SPEED,15",
                        value -> value instanceof String entry && ProjectileOverride.parse(entry) != null);
        builder.pop();
    }

    public double deflectionRadians(double sample) {
        double first = deflectionMin.get();
        double second = deflectionMax.get();
        return Math.toRadians(Math.min(first, second) + Math.abs(first - second) * sample);
    }

    public GuidanceProfile profile(ResourceLocation type, boolean resumed) {
        Steering mode = defaultMode.get();
        Double strength = null;
        for (String entry : projectileOverrides.get()) {
            ProjectileOverride override = ProjectileOverride.parse(entry);
            if (override != null && override.type().equals(type)) {
                if (override.mode() != null) {
                    mode = override.mode();
                }
                strength = override.strength();
                break;
            }
        }
        SearchCone flight = new SearchCone(flightRadius.get(), flightHalfAngle.get());
        SearchCone initial = resumed ? flight : new SearchCone(initialRadius.get(), initialHalfAngle.get());
        // A valid forward lock is retained even beyond the acquisition cones.
        return new GuidanceProfile(initial, flight, Double.MAX_VALUE, 1, mode,
                strength != null && strength <= maxStrength(mode) ? strength : defaultStrength(mode));
    }

    private double defaultStrength(Steering mode) {
        return switch (mode) {
            case CONSTANT_SPEED -> constantSpeedStrength.get();
            case VELOCITY_INTERPOLATION -> interpolationStrength.get();
            case ACCELERATED_STEERING -> accelerationStrength.get();
        };
    }

    private static double maxStrength(Steering mode) {
        return mode == Steering.CONSTANT_SPEED ? 180.0D : 1.0D;
    }

    private record ProjectileOverride(ResourceLocation type, Steering mode, Double strength) {
        private static ProjectileOverride parse(String entry) {
            String[] assignment = entry.split("=", 2);
            ResourceLocation type = ResourceLocation.tryParse(assignment[0].trim());
            if (type == null || assignment.length != 2) {
                return null;
            }
            String[] settings = assignment[1].split(",", 2);
            try {
                String modeName = settings[0].trim();
                Steering mode = modeName.isEmpty() ? null : Steering.valueOf(modeName);
                Double strength = settings.length == 2 ? Double.parseDouble(settings[1].trim()) : null;
                double maximum = mode == null ? 180.0D : maxStrength(mode);
                if (strength == null ? mode == null : !Double.isFinite(strength) || strength <= 0.0D || strength > maximum) {
                    return null;
                }
                return new ProjectileOverride(type, mode, strength);
            } catch (IllegalArgumentException invalidSetting) {
                return null;
            }
        }
    }
}
