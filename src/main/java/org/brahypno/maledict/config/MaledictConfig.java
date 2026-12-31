package org.brahypno.maledict.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusUpgradeCurve;

import java.util.List;

public final class MaledictConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> CRYSTAL_SOURCE_DIMENSIONS;
    public static final ForgeConfigSpec CLIENT_SPEC;

    public static final ForgeConfigSpec.BooleanValue BLINDSKY_COMPATIBLE_ONLY;
    public static final ForgeConfigSpec.BooleanValue DYNAMIC_IMPETUS_ENABLED;

    // Items
    // Hangman Fool
    public static final ForgeConfigSpec.DoubleValue HANGMAN_REFLECTION_BASE;
    public static final ForgeConfigSpec.IntValue HANGMAN_TRAP_LIFETIME;
    public static final ForgeConfigSpec.DoubleValue HANGMAN_TRAP_RADIUS;

    public static final ForgeConfigSpec.BooleanValue SOUL_ECHO_DISABLE_BODY_AI;

    // Starwater Reflection
    public static final StarwaterTrackingConfig STARWATER_REFLECTION;

    // Pitch Black Tower
    public static final ForgeConfigSpec.DoubleValue PITCH_BLACK_TOWER_STAFF_DAMAGE_MULTIPLIER;

    // Incursus Blade
    public static final ForgeConfigSpec.DoubleValue EARTHEN_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> EARTHEN_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.DoubleValue AQUEOUS_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> AQUEOUS_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.DoubleValue ARCANE_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> ARCANE_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.BooleanValue AERIAL_POTION_EFFECTS_ONLY;
    public static final ForgeConfigSpec.DoubleValue AERIAL_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> AERIAL_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.DoubleValue SACRED_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> SACRED_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.DoubleValue INFERNAL_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> INFERNAL_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.DoubleValue ELDRITCH_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> ELDRITCH_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.DoubleValue WICKED_UPGRADE_COST_COEFFICIENT;
    public static final ForgeConfigSpec.ConfigValue<Object> WICKED_UPGRADE_COST_EXPONENT;
    public static final ForgeConfigSpec.BooleanValue INCURSUS_BOSS_COLLAPSE;
    public static final ForgeConfigSpec.BooleanValue INCURSUS_RIFT_ENABLED;
    public static final ForgeConfigSpec.BooleanValue INCURSUS_RIFT_SHADER;
    public static final ForgeConfigSpec.IntValue INCURSUS_RIFT_LIFETIME;
    public static final ForgeConfigSpec.DoubleValue INCURSUS_RIFT_FADE_START;
    public static final ForgeConfigSpec.DoubleValue INCURSUS_RIFT_INTENSITY;
    public static final ForgeConfigSpec.DoubleValue INCURSUS_RIFT_PETAL_SIZE;
    public static final ForgeConfigSpec.DoubleValue INCURSUS_RIFT_RADIAL_SPEED;
    public static final ForgeConfigSpec.IntValue INCURSUS_RIFT_PETALS;
    public static final ForgeConfigSpec.IntValue INCURSUS_RIFT_MAX_INSTANCES;
    public static final ForgeConfigSpec.DoubleValue INCURSUS_RIFT_WIDEN;
    public static final ForgeConfigSpec.DoubleValue INCURSUS_RIFT_STARS;
    public static final ForgeConfigSpec.BooleanValue INCURSUS_RIFT_DEPTH_TEST;

    // Age of Enlightenment
    public static final ForgeConfigSpec.DoubleValue ENLIGHTENMENT_COOLDOWN_SPEED;
    public static final ForgeConfigSpec.DoubleValue ENLIGHTENMENT_MELEE_DAMAGE_MULTIPLIER;

    // Aufheben Lightward
    public static final ForgeConfigSpec.DoubleValue LIGHTWARD_ABNEGATION_REDUCTION;

    // Baron Ceremonial Staff
    public static final ForgeConfigSpec.DoubleValue BARON_STAFF_VISIBILITY;
    public static final ForgeConfigSpec.DoubleValue BARON_STAFF_SPEED;

    // Emperor in the Eggshell
    public static final ForgeConfigSpec.IntValue EMPEROR_EGGSHELL_WINDOW_TICKS;
    public static final ForgeConfigSpec.DoubleValue EMPEROR_EGGSHELL_GUARD_PERCENTAGE;

    // Lumenfall weapons
    public static final ForgeConfigSpec.BooleanValue LUMENFALL_SPREAD_RADIANCE;
    public static final ForgeConfigSpec.IntValue LUMENFALL_SPREAD_RADIANCE_COOLDOWN_TICKS;
    public static final ForgeConfigSpec.DoubleValue LUMENFALL_SPREAD_RADIANCE_STRENGTH;
    public static final ForgeConfigSpec.DoubleValue LUMENFALL_RELEASE_RADIANCE_STRENGTH;
    public static final ForgeConfigSpec.DoubleValue LUMENFALL_RELEASE_RADIANCE_RADIUS;

    // Soulbinding
    public static final ForgeConfigSpec.IntValue SOULBINDING_SPIRIT_SOUND_COOLDOWN;

    // Gloam Antimony
    public static final ForgeConfigSpec.DoubleValue BESTIAL_OBSESSION_DAMAGE_PER_HIT;
    public static final ForgeConfigSpec.DoubleValue STUBBORN_FLESH_ATTACK_SPEED;
    public static final ForgeConfigSpec.DoubleValue STUBBORN_FLESH_TOUGHNESS;

    // Creatures
    // Yaldabaoth Statue
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_CHARGE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_LASER_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_RAIN_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_SWEEP_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_PILLAR_RISE_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_PILLAR_EXPLOSION_DAMAGE;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_PILLAR_EMPOWERED_DAMAGE;
    public static final ForgeConfigSpec.IntValue DEMIURGE_PILLAR_HEALTH;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_EASY_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_NORMAL_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_HARD_DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_BASE_MAX_HEALTH;
    public static final ForgeConfigSpec.DoubleValue DEMIURGE_BASE_DAMAGE_CAP;
    public static final BossDamageLimitConfig DEMIURGE_INCOMING_DAMAGE;

    // First Vicissitude
    public static final ForgeConfigSpec.DoubleValue VICISSITUDE_ENGAGEMENT_RANGE;
    public static final ForgeConfigSpec.DoubleValue VICISSITUDE_DAMAGE_RANGE;
    public static final ForgeConfigSpec.IntValue VICISSITUDE_ADAPTATION_LEVEL;
    public static final ForgeConfigSpec.DoubleValue VICISSITUDE_BASE_MAX_HEALTH;
    public static final ForgeConfigSpec.DoubleValue VICISSITUDE_BASE_DAMAGE_CAP;
    public static final BossDamageLimitConfig VICISSITUDE_INCOMING_DAMAGE;

    // Other client settings
    // Infrared vision
    public static final ForgeConfigSpec.BooleanValue INFRARED_ENABLED;
    public static final ForgeConfigSpec.DoubleValue INFRARED_INTENSITY;
    public static final ForgeConfigSpec.DoubleValue INFRARED_GRAYSCALE_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue INFRARED_GRAYSCALE_SOFTNESS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        BLINDSKY_COMPATIBLE_ONLY = builder.define("blindskyCompatibleOnly", false);
        DYNAMIC_IMPETUS_ENABLED = builder.comment(
                "自动生成矿物促符及配方，修改后执行 /reload。关闭后保留原生和数据包配方。",
                "在数据包 data/maledict/impetus_profiles/<模板>.json 中调整各档倍率。",
                "自写配方可用同名文件覆盖，如 data/maledict/recipes/dynamic_impetus/maledict/diamond/focusing.json。")
                .define("dynamicImpetusEnabled", true);
        // Common item settings
        builder.push("gloamAntimony");
        BESTIAL_OBSESSION_DAMAGE_PER_HIT = builder.comment("Extra damage in percent per repeat hit, up to five increments.")
                .defineInRange("bestialObsessionDamagePerHit", 5.0, 0.0, 1000.0);
        STUBBORN_FLESH_ATTACK_SPEED = builder.comment("Attack speed bonus in percent per piece at 5% missing health; scales linearly.")
                .defineInRange("stubbornFleshAttackSpeed", 1.0, 0.0, 100.0);
        STUBBORN_FLESH_TOUGHNESS = builder.comment("Armor toughness bonus per piece at 25% missing health; scales linearly.")
                .defineInRange("stubbornFleshToughness", 1.5, 0.0, 100.0);
        builder.pop();

        builder.push("hangmanFool");
        HANGMAN_REFLECTION_BASE = builder.comment("Base reflection chance, plus lost health fraction, capped at 100%.")
                                         .defineInRange("reflectionBaseChance", 0.25D, 0.0D, 1.0D);
        HANGMAN_TRAP_LIFETIME = builder.comment("Trap lifetime in ticks; 600 ticks is 30 seconds.")
                                       .defineInRange("trapLifetime", 600, 1, 72000);
        HANGMAN_TRAP_RADIUS = builder.comment("Contact distance in blocks around the impact point.")
                                     .defineInRange("trapRadius", 1.0D, 0.1D, 16.0D);
        builder.pop();

        builder.push("highPriestess");
        SOUL_ECHO_DISABLE_BODY_AI = builder.comment("Pause mob AI while a newly summoned soul echo exists.")
                                          .define("disableBodyAi", true);
        builder.pop();

        STARWATER_REFLECTION = new StarwaterTrackingConfig(builder);

        builder.push("pitchBlackTower");
        PITCH_BLACK_TOWER_STAFF_DAMAGE_MULTIPLIER = builder.comment("Fraction of the caster's Magic Damage applied per beam tick.")
                                                           .defineInRange("damageMultiplier", 0.20D, 0.0D, 100.0D);
        builder.pop();

        builder.push("incursusBlade");
        AERIAL_POTION_EFFECTS_ONLY = builder
                .comment("When true, Aerial Spirit can only grant beneficial effects used by registered potions.")
                .define("aerialPotionEffectsOnly", true);
        builder.comment("Use a single exponent from level 8 onward, or [exponent, breakpoint, lateExponent].",
                        "The late exponent starts after the breakpoint. Exponents range from 1 to 100.")
               .push("upgradeCostExponents").pop();
        var damageCurve = List.of(1.75, 30, 3.5);
        EARTHEN_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "earthen", 3);
        EARTHEN_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "earthen", damageCurve);
        AQUEOUS_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "aqueous", 3);
        AQUEOUS_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "aqueous", damageCurve);
        ARCANE_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "arcane", 3);
        ARCANE_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "arcane", damageCurve);
        AERIAL_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "aerial", 1);
        AERIAL_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "aerial", List.of(1.35, 100, 5.0));
        SACRED_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "sacred", 1);
        SACRED_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "sacred", List.of(1.6, 90, 4.5));
        INFERNAL_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "infernal", 6);
        INFERNAL_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "infernal", List.of(2.2, 20, 3.0));
        ELDRITCH_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "eldritch", 1);
        ELDRITCH_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "eldritch", List.of(1.85, 30, 4.0));
        WICKED_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "wicked", 0.5);
        WICKED_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "wicked", List.of(1.35, 65, 3.75));

        // Keep the existing config path for Age of Enlightenment.
        builder.push("ageOfEnlightenment");
        ENLIGHTENMENT_COOLDOWN_SPEED = builder
                .comment("Item cooldown recovery multiplier while worn. 2.0 recovers twice as fast.")
                .defineInRange("cooldownSpeed", 2.0D, 1.0D, 20.0D);
        ENLIGHTENMENT_MELEE_DAMAGE_MULTIPLIER = builder
                .comment("Melee damage multiplier while Age of Enlightenment is active.")
                .defineInRange("meleeDamageMultiplier", 2.0D, 1.0D, 100.0D);
        builder.pop();
        builder.pop();

        builder.push("aufhebenLightward");
        LIGHTWARD_ABNEGATION_REDUCTION = builder
                .comment("Extra fraction of damage absorbed by the 3-piece bonus while soul ward remains.")
                .defineInRange("abnegationReduction", 0.25D, 0.0D, 1.0D);
        builder.pop();

        builder.push("baronCeremonialStaff");
        BARON_STAFF_VISIBILITY = builder
                .comment("Mob detection range multiplier while holding the staff. 0.6 means 60% of the usual range.")
                .defineInRange("visibilityMultiplier", 0.6D, 0.0D, 1.0D);
        BARON_STAFF_SPEED = builder
                .comment("Movement speed bonus per held staff. 0.2 gives +20% with one staff or +44% with two.")
                .defineInRange("speedBonus", 0.2D, 0.0D, 10.0D);
        builder.pop();

        builder.push("emperorInTheEggshell");
        EMPEROR_EGGSHELL_WINDOW_TICKS = builder
                .comment("Ticks after a hit for incoming damage to recover from zero to full.")
                .defineInRange("windowTicks", 40, 21, 200);
        EMPEROR_EGGSHELL_GUARD_PERCENTAGE = builder
                .comment("Health lost per hit as a fraction of max HP. 0 removes this cap.")
                .defineInRange("guardPercentage", 0.50D, 0.0D, 1.0D);
        builder.pop();

        builder.push("lumenfall");
        LUMENFALL_SPREAD_RADIANCE = builder
                .comment("Show a large radiance burst when a Lumenfall death spreads the effect.")
                .define("spreadRadiance", true);
        LUMENFALL_SPREAD_RADIANCE_COOLDOWN_TICKS = builder
                .comment("Minimum ticks between large radiance bursts per dimension. 0 removes the delay.")
                .defineInRange("spreadRadianceCooldownTicks", 20, 0, 400);
        LUMENFALL_SPREAD_RADIANCE_STRENGTH = builder
                .comment("Strength of the large radiance burst. 1.0 uses the full effect.")
                .defineInRange("spreadRadianceStrength", 0.5D, 0.05D, 1.0D);
        LUMENFALL_RELEASE_RADIANCE_STRENGTH = builder
                .comment("Strength of the single-target release burst. 0 hides the burst.")
                .defineInRange("releaseRadianceStrength", 0.2D, 0.0D, 1.0D);
        LUMENFALL_RELEASE_RADIANCE_RADIUS = builder
                .comment("Release burst radius as a fraction of the large death burst radius.")
                .defineInRange("releaseRadianceRadius", 0.35D, 0.1D, 1.0D);
        builder.pop();

        builder.push("soulbinding");
        SOULBINDING_SPIRIT_SOUND_COOLDOWN = builder
                .comment("Minimum ticks between Soulbinding hit sounds. 0 plays a sound for each hit.")
                .defineInRange("spiritSoundCooldown", 10, 0, 200);
        builder.pop();

        // Common creature settings
        builder.push("demiurge");
        DEMIURGE_CHARGE_DAMAGE = builder.comment("Base charge damage before the world difficulty multiplier.")
                                        .defineInRange("chargeDamage", 7.0D, 0.0D, 10000.0D);
        DEMIURGE_LASER_DAMAGE = builder.comment("Base damage per laser pulse before the world difficulty multiplier.")
                                       .defineInRange("laserDamage", 6.0D, 0.0D, 10000.0D);
        DEMIURGE_RAIN_DAMAGE = builder.comment("Base damage per tear before the world difficulty multiplier.")
                                      .defineInRange("rainDamage", 8.0D, 0.0D, 10000.0D);
        DEMIURGE_SWEEP_DAMAGE = builder.comment("Base damage of one serpent sweep before the world difficulty multiplier.")
                                       .defineInRange("sweepDamage", 10.0D, 0.0D, 10000.0D);
        DEMIURGE_PILLAR_RISE_DAMAGE = builder.comment("Base damage when a False Creation pillar rises through a target.")
                                             .defineInRange("pillarRiseDamage", 8.0D, 0.0D, 10000.0D);
        DEMIURGE_PILLAR_EXPLOSION_DAMAGE = builder.comment("Base damage of a pillar's normal timed explosion.")
                                                  .defineInRange("pillarExplosionDamage", 8.0D, 0.0D, 10000.0D);
        DEMIURGE_PILLAR_EMPOWERED_DAMAGE = builder.comment("Base damage of a sweep-triggered empowered pillar explosion.")
                                                  .defineInRange("pillarEmpoweredDamage", 12.0D, 0.0D, 10000.0D);
        // Durability was left open in the design. 24 lets an iron sword break a
        // pillar in four full hits and a netherite sword in three, so clearing a
        // pillar is a real but affordable alternative to using it as cover.
        DEMIURGE_PILLAR_HEALTH = builder.comment("Health of one False Creation pillar; destroyed by player damage only.")
                                        .defineInRange("pillarHealth", 24, 1, 10000);
        DEMIURGE_EASY_DAMAGE_MULTIPLIER = builder.comment("Outgoing damage multiplier on Easy.")
                                                .defineInRange("easyDamageMultiplier", 0.5D, 0.0D, 100.0D);
        DEMIURGE_NORMAL_DAMAGE_MULTIPLIER = builder.comment("Outgoing damage multiplier on Normal.")
                                                  .defineInRange("normalDamageMultiplier", 1.0D, 0.0D, 100.0D);
        DEMIURGE_HARD_DAMAGE_MULTIPLIER = builder.comment("Outgoing damage multiplier on Hard.")
                                                .defineInRange("hardDamageMultiplier", 1.5D, 0.0D, 100.0D);
        DEMIURGE_BASE_MAX_HEALTH = builder
                .comment("Minimum max HP for new spawns. Peaceful/Easy x1, Normal x1.5, Hard x2.")
                .defineInRange("baseMaxHealth", 400.0D, 1.0D, 1_000_000.0D);
        DEMIURGE_BASE_DAMAGE_CAP = builder
                .comment("Per-hit cap before armor, as a fraction of max HP. 0.03 means 3%.")
                .defineInRange("baseDamageCapFraction", 0.03D, 0.0D, 1.0D);
        DEMIURGE_INCOMING_DAMAGE = new BossDamageLimitConfig(builder);
        builder.pop();

        // Keep the existing config path for the First Vicissitude settings.
        builder.push("incursusBlade");
        builder.push("firstVicissitude");
        VICISSITUDE_BASE_MAX_HEALTH = builder
                .comment("Minimum max HP for new spawns. Simple x1, Difficult x1.5, Complete x2, Extreme x3.")
                .defineInRange("baseMaxHealth", 500.0D, 1.0D, 1_000_000.0D);
        VICISSITUDE_BASE_DAMAGE_CAP = builder
                .comment("Per-hit cap as a fraction of max HP (0.01 = 1%), before hit location and armor.",
                         "Simple x5, Difficult x3, Complete/Extreme x1.")
                .defineInRange("baseDamageCapFraction", 0.01D, 0.0D, 1.0D);
        VICISSITUDE_INCOMING_DAMAGE = new BossDamageLimitConfig(builder);
        VICISSITUDE_ENGAGEMENT_RANGE = builder
                .comment("Distance in blocks at which Vicissitude acquires and keeps targets.")
                .defineInRange("engagementRange", 96.0D, 4.0D, 256.0D);
        VICISSITUDE_DAMAGE_RANGE = builder
                .comment("Hits from living attackers deal full damage within this many blocks, falling to zero at 1.5 times the range.")
                .defineInRange("damageRange", 48.0D, 4.0D, 128.0D);
        VICISSITUDE_ADAPTATION_LEVEL = builder
                .comment("Number of recent damage types Vicissitude can adapt to. 0 disables adaptation.")
                .defineInRange("adaptationLevel", 2, 0, 16);
        builder.pop();
        builder.pop();
        builder.push("crystallization");
        CRYSTAL_SOURCE_DIMENSIONS = builder
                .comment("Dimensions sampled for crystal grove biome data at server startup. Empty uses local templates.")
                .defineListAllowEmpty("sourceDimensions", List.of("minecraft:overworld"),
                        value -> value instanceof String id && ResourceLocation.tryParse(id) != null);
        builder.pop();
        COMMON_SPEC = builder.build();

        ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        // Client item settings
        clientBuilder.push("incursusBlade");
        INCURSUS_BOSS_COLLAPSE = clientBuilder
                .comment("Show the shattering black hole when an Incursus Blade melee critical hit kills a boss.",
                         "Set to false to hide this effect on this client only. Damage is unchanged.")
                .define("bossCollapse", true);
        clientBuilder.pop();
        clientBuilder.push("incursusRift");
        INCURSUS_RIFT_ENABLED = clientBuilder
                .comment("Use the Incursus Blade rift effect. False uses Malum slash particles.")
                .define("enabled", true);
        INCURSUS_RIFT_SHADER = clientBuilder
                .comment("Use the rift shader. False uses flat particles.")
                .define("shader", true);
        INCURSUS_RIFT_LIFETIME = clientBuilder
                .comment("Rift lifetime in ticks.")
                .defineInRange("lifetimeTicks", 12, 4, 60);
        INCURSUS_RIFT_FADE_START = clientBuilder
                .comment("Fraction of the rift lifetime that passes before it starts fading.")
                .defineInRange("fadeStart", 0.95D, 0.10D, 0.95D);
        INCURSUS_RIFT_INTENSITY = clientBuilder
                .comment("Rift opacity multiplier.")
                .defineInRange("intensity", 1.0D, 0.0D, 2.0D);
        INCURSUS_RIFT_PETAL_SIZE = clientBuilder
                .comment("Half-width of each rift stroke in blocks before swing scaling.")
                .defineInRange("petalSize", 2.5D, 0.5D, 12.0D);
        INCURSUS_RIFT_RADIAL_SPEED = clientBuilder
                .comment("Outward speed of each rift stroke in blocks per tick before swing scaling.")
                .defineInRange("radialSpeed", 0.35D, 0.0D, 2.0D);
        INCURSUS_RIFT_PETALS = clientBuilder
                .comment("Number of strokes in each rift.")
                .defineInRange("petals", 8, 4, 16);
        INCURSUS_RIFT_MAX_INSTANCES = clientBuilder
                .comment("Maximum active rifts. Extra rifts replace the oldest.")
                .defineInRange("maxInstances", 6, 1, 32);
        INCURSUS_RIFT_WIDEN = clientBuilder
                .comment("Extra width added to the central slit in texture coordinates. 0 uses its original width.")
                .defineInRange("widen", 0.006D, 0.0D, 0.30D);
        INCURSUS_RIFT_STARS = clientBuilder
                .comment("Star brightness inside the rift. 0 hides the stars.")
                .defineInRange("stars", 1.0D, 0.0D, 3.0D);
        INCURSUS_RIFT_DEPTH_TEST = clientBuilder
                .comment("Hide the rift behind blocks and entities.")
                .define("respectWorldDepth", false);
        clientBuilder.pop();

        // Other client settings
        clientBuilder.push("infrared");
        INFRARED_ENABLED = clientBuilder
                .comment("Enable low-light vision and fog clearing for the Vision slot.")
                .define("enabled", true);
        INFRARED_INTENSITY = clientBuilder
                .comment("Maximum opacity of the low-light effect. 0 hides it.")
                .defineInRange("intensity", 1.0D, 0.0D, 1.0D);
        INFRARED_GRAYSCALE_THRESHOLD = clientBuilder
                .comment("Pixels below this brightness turn grayscale during low-light vision.")
                .defineInRange("grayscaleThreshold", 0.30D, 0.0D, 1.0D);
        INFRARED_GRAYSCALE_SOFTNESS = clientBuilder
                .comment("Width of the transition between grayscale and color.")
                .defineInRange("grayscaleSoftness", 0.30D, 0.0D, 1.0D);
        clientBuilder.pop();
        CLIENT_SPEC = clientBuilder.build();
    }

    private static ForgeConfigSpec.DoubleValue defineUpgradeCostCoefficient(ForgeConfigSpec.Builder builder, String spirit, double defaultValue) {
        return builder
                .comment("Cost multiplier for the " + spirit + " spirit. Through level 7 the cost is",
                         "the coefficient times the target level, rounded down, with a minimum of one spirit.")
                .defineInRange(List.of("upgradeCostCoefficients", spirit), defaultValue, 0.5, Integer.MAX_VALUE);
    }

    private static ForgeConfigSpec.ConfigValue<Object> defineUpgradeCostExponent(
            ForgeConfigSpec.Builder builder, String spirit, Object defaultValue) {
        return builder.define(List.of("upgradeCostExponents", spirit), defaultValue, IncursusUpgradeCurve::isValidConfig);
    }

    private MaledictConfig() {
    }
}
