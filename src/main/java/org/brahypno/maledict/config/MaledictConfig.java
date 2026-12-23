package org.brahypno.maledict.config;

import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusUpgradeCurve;

import java.util.List;

public final class MaledictConfig {
    public static final ModConfigSpec COMMON_SPEC;
    public static final ModConfigSpec.BooleanValue SOUL_ECHO_DISABLE_BODY_AI;
    public static final IConfigSpec COMMON_FILE_SPEC;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.BooleanValue INCURSUS_BOSS_COLLAPSE;
    public static final StarwaterTrackingConfig STARWATER_REFLECTION;
    public static final ModConfigSpec.DoubleValue PITCH_BLACK_TOWER_STAFF_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue BESTIAL_OBSESSION_DAMAGE_PER_HIT;
    public static final ModConfigSpec.DoubleValue STUBBORN_FLESH_ATTACK_SPEED;
    public static final ModConfigSpec.DoubleValue STUBBORN_FLESH_TOUGHNESS;
    public static final ModConfigSpec.DoubleValue SCREENSHAKE_INTENSITY;
    public static final ModConfigSpec.BooleanValue VICISSITUDE_BOSS_MUSIC;
    public static final ModConfigSpec.DoubleValue VICISSITUDE_BOSS_MUSIC_VOLUME;
    public static final ModConfigSpec.DoubleValue VICISSITUDE_ENGAGEMENT_RANGE;
    public static final ModConfigSpec.DoubleValue VICISSITUDE_DAMAGE_RANGE;
    public static final ModConfigSpec.IntValue VICISSITUDE_ADAPTATION_LEVEL;
    public static final ModConfigSpec.DoubleValue VICISSITUDE_BASE_MAX_HEALTH;
    public static final ModConfigSpec.DoubleValue VICISSITUDE_BASE_DAMAGE_CAP;
    public static final BossDamageLimitConfig VICISSITUDE_INCOMING_DAMAGE;
    public static final ModConfigSpec.DoubleValue DEMIURGE_BASE_MAX_HEALTH;
    public static final ModConfigSpec.DoubleValue DEMIURGE_BASE_DAMAGE_CAP;
    public static final BossDamageLimitConfig DEMIURGE_INCOMING_DAMAGE;
    public static final ModConfigSpec.BooleanValue AERIAL_POTION_EFFECTS_ONLY;
    public static final ModConfigSpec.DoubleValue EARTHEN_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.DoubleValue AQUEOUS_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.DoubleValue ARCANE_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.DoubleValue AERIAL_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.DoubleValue SACRED_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.DoubleValue INFERNAL_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.DoubleValue ELDRITCH_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.DoubleValue WICKED_UPGRADE_COST_COEFFICIENT;
    public static final ModConfigSpec.ConfigValue<Object> EARTHEN_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.ConfigValue<Object> AQUEOUS_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.ConfigValue<Object> ARCANE_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.ConfigValue<Object> AERIAL_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.ConfigValue<Object> SACRED_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.ConfigValue<Object> INFERNAL_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.ConfigValue<Object> ELDRITCH_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.ConfigValue<Object> WICKED_UPGRADE_COST_EXPONENT;
    public static final ModConfigSpec.DoubleValue ENLIGHTENMENT_COOLDOWN_SPEED;
    public static final ModConfigSpec.DoubleValue ENLIGHTENMENT_MELEE_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue INFRARED_ENABLED;
    public static final ModConfigSpec.DoubleValue INFRARED_INTENSITY;
    public static final ModConfigSpec.DoubleValue INFRARED_GRAYSCALE_THRESHOLD;
    public static final ModConfigSpec.DoubleValue INFRARED_GRAYSCALE_SOFTNESS;
    public static final ModConfigSpec.DoubleValue HANGMAN_REFLECTION_BASE;
    public static final ModConfigSpec.IntValue HANGMAN_TRAP_LIFETIME;
    public static final ModConfigSpec.DoubleValue HANGMAN_TRAP_RADIUS;
    public static final ModConfigSpec.BooleanValue LUMENFALL_SPREAD_RADIANCE;
    public static final ModConfigSpec.IntValue LUMENFALL_SPREAD_RADIANCE_COOLDOWN_TICKS;
    public static final ModConfigSpec.DoubleValue LUMENFALL_SPREAD_RADIANCE_STRENGTH;
    public static final ModConfigSpec.DoubleValue LUMENFALL_RELEASE_RADIANCE_STRENGTH;
    public static final ModConfigSpec.DoubleValue LUMENFALL_RELEASE_RADIANCE_RADIUS;
    public static final ModConfigSpec.DoubleValue DEMIURGE_EASY_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue DEMIURGE_NORMAL_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue DEMIURGE_HARD_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue DEMIURGE_CHARGE_DAMAGE;
    public static final ModConfigSpec.DoubleValue DEMIURGE_LASER_DAMAGE;
    public static final ModConfigSpec.DoubleValue DEMIURGE_RAIN_DAMAGE;
    public static final ModConfigSpec.DoubleValue DEMIURGE_SWEEP_DAMAGE;
    public static final ModConfigSpec.DoubleValue DEMIURGE_PILLAR_RISE_DAMAGE;
    public static final ModConfigSpec.DoubleValue DEMIURGE_PILLAR_EXPLOSION_DAMAGE;
    public static final ModConfigSpec.DoubleValue DEMIURGE_PILLAR_EMPOWERED_DAMAGE;
    public static final ModConfigSpec.IntValue DEMIURGE_PILLAR_HEALTH;
    public static final ModConfigSpec.IntValue SOULBINDING_SPIRIT_SOUND_COOLDOWN;
    public static final ModConfigSpec.DoubleValue LIGHTWARD_ABNEGATION_REDUCTION;
    public static final ModConfigSpec.DoubleValue BARON_STAFF_VISIBILITY;
    public static final ModConfigSpec.DoubleValue BARON_STAFF_SPEED;
    public static final ModConfigSpec.IntValue EMPEROR_EGGSHELL_WINDOW_TICKS;
    public static final ModConfigSpec.DoubleValue EMPEROR_EGGSHELL_GUARD_PERCENTAGE;
    public static final ModConfigSpec.BooleanValue INCURSUS_RIFT_ENABLED;
    public static final ModConfigSpec.BooleanValue INCURSUS_RIFT_SHADER;
    public static final ModConfigSpec.IntValue INCURSUS_RIFT_LIFETIME;
    public static final ModConfigSpec.DoubleValue INCURSUS_RIFT_FADE_START;
    public static final ModConfigSpec.DoubleValue INCURSUS_RIFT_INTENSITY;
    public static final ModConfigSpec.DoubleValue INCURSUS_RIFT_PETAL_SIZE;
    public static final ModConfigSpec.DoubleValue INCURSUS_RIFT_RADIAL_SPEED;
    public static final ModConfigSpec.IntValue INCURSUS_RIFT_PETALS;
    public static final ModConfigSpec.IntValue INCURSUS_RIFT_MAX_INSTANCES;
    public static final ModConfigSpec.DoubleValue INCURSUS_RIFT_WIDEN;
    public static final ModConfigSpec.DoubleValue INCURSUS_RIFT_STARS;
    public static final ModConfigSpec.BooleanValue INCURSUS_RIFT_DEPTH_TEST;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        STARWATER_REFLECTION = new StarwaterTrackingConfig(builder);
        builder.push("pitchBlackTower");
        PITCH_BLACK_TOWER_STAFF_DAMAGE_MULTIPLIER = builder.comment("Fraction of the caster's Magic Damage applied per beam tick.")
                .defineInRange("damageMultiplier", 0.20D, 0.0D, 100.0D);
        builder.pop();
        builder.push("gloamAntimony");
        BESTIAL_OBSESSION_DAMAGE_PER_HIT = builder.comment("Extra damage in percent per repeat hit, up to five increments.")
                .defineInRange("bestialObsessionDamagePerHit", 5.0, 0.0, 1000.0);
        STUBBORN_FLESH_ATTACK_SPEED = builder.comment("Attack speed bonus in percent per piece at 5% missing health; scales linearly.")
                .defineInRange("stubbornFleshAttackSpeed", 1.0, 0.0, 100.0);
        STUBBORN_FLESH_TOUGHNESS = builder.comment("Armor toughness bonus per piece at 25% missing health; scales linearly.")
                .defineInRange("stubbornFleshToughness", 1.5, 0.0, 100.0);
        builder.pop();
        builder.push("highPriestess");
        SOUL_ECHO_DISABLE_BODY_AI = builder.comment("Pause mob AI while a newly summoned soul echo exists.")
                .define("disableBodyAi", true);
        builder.pop();
        builder.push("hangmanFool");
        HANGMAN_REFLECTION_BASE = builder.comment("Base reflection chance, plus lost health fraction, capped at 100%.")
                .defineInRange("reflectionBaseChance", 0.25D, 0.0D, 1.0D);
        HANGMAN_TRAP_LIFETIME = builder.comment("Trap lifetime in ticks; 600 ticks is 30 seconds.")
                .defineInRange("trapLifetime", 600, 1, 72000);
        HANGMAN_TRAP_RADIUS = builder.comment("Contact distance in blocks around the impact point.")
                .defineInRange("trapRadius", 1.0D, 0.1D, 16.0D);
        builder.pop();
        builder.push("incursusBlade");
        AERIAL_POTION_EFFECTS_ONLY = builder
                .comment("When true, Aerial Spirit can only grant beneficial effects used by registered potions.")
                .define("aerialPotionEffectsOnly", true);
        builder.push("upgradeCostCoefficients");
        EARTHEN_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "earthen", 3);
        AQUEOUS_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "aqueous", 3);
        ARCANE_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "arcane", 3);
        AERIAL_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "aerial", 1);
        SACRED_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "sacred", 1);
        INFERNAL_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "infernal", 6);
        ELDRITCH_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "eldritch", 1);
        WICKED_UPGRADE_COST_COEFFICIENT = defineUpgradeCostCoefficient(builder, "wicked", 0.5);
        builder.pop();
        var damageCurve = List.of(1.75, 30, 3.5);
        EARTHEN_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "earthen", damageCurve);
        AQUEOUS_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "aqueous", damageCurve);
        ARCANE_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "arcane", damageCurve);
        AERIAL_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "aerial", List.of(1.35, 100, 5.0));
        SACRED_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "sacred", List.of(1.6, 90, 4.5));
        INFERNAL_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "infernal", List.of(2.2, 20, 3.0));
        ELDRITCH_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "eldritch", List.of(1.85, 30, 4.0));
        WICKED_UPGRADE_COST_EXPONENT = defineUpgradeCostExponent(builder, "wicked", List.of(1.35, 65, 3.75));
        builder.pop();
        builder.push("ageOfEnlightenment");
        ENLIGHTENMENT_COOLDOWN_SPEED = builder
                .comment("How much faster item cooldowns recover while the Age of Enlightenment is worn.",
                         "2.0 means cooldowns run at double speed: the wearer's active cooldowns lose an",
                         "extra tick every server tick. This is a passive of the curio itself, not tied",
                         "to the half health trigger or to kills. Values of 1.0 or below mean no boost.",
                         "Note that the vanilla client only receives a cooldown once and then counts it",
                         "down on its own, so the cooldown sweep can look slower than it really is; the",
                         "cooldown does end when the server says it does.")
                .defineInRange("cooldownSpeed", 2.0D, 1.0D, 20.0D);
        ENLIGHTENMENT_MELEE_DAMAGE_MULTIPLIER = builder
                .comment("Damage multiplier for the wearer's melee hits while the Age of Enlightenment",
                         "is active. 2.0 doubles the pre-armour damage of anything the wearer's own",
                         "body deals - vanilla attacks, the Incursus Blade's own swing and its sweep",
                         "splash - while magic, arrows and explosions keep their own numbers. A real",
                         "vanilla critical hit (the falling attack) still multiplies by 1.5 first",
                         "and is then doubled by this. 1.0 turns the bonus off.")
                .defineInRange("meleeDamageMultiplier", 2.0D, 1.0D, 100.0D);
        builder.pop();
        builder.push("soulbinding");
        SOULBINDING_SPIRIT_SOUND_COOLDOWN = builder
                .comment("Ticks during which a bound tool's spirit sound is not played again.",
                         "The sound is only extra feedback on a hit that was really dealt: one",
                         "swing can arrive as several hurts (the strike, sweep damage and the",
                         "arcane bonus), and the cooldown folds them into one sound. It never",
                         "suppresses damage, and 0 plays it for every hurt event.")
                .defineInRange("spiritSoundCooldown", 10, 0, 200);
        builder.pop();
        builder.push("aufhebenLightward");
        LIGHTWARD_ABNEGATION_REDUCTION = builder
                .comment("The 3 piece effect, Soul over Flesh: while the wearer still has soul ward,",
                         "this share of the final damage is absorbed once more. It runs on",
                         "LivingDamageEvent, so the amount is what is left after armour, protection",
                         "enchantments and absorption - the damage that would leave the health bar.",
                         "Malum's own soul ward already ran earlier, on the hurt event; its 30%",
                         "physical / 90% magic split is deliberately not repeated here, this is one",
                         "uniform share on top. The absorbed part is paid from the soul ward at the",
                         "ward's integrity rate, so the pool drains faster than the damage it stops.")
                .defineInRange("abnegationReduction", 0.25D, 0.0D, 1.0D);
        builder.pop();
        builder.push("baronCeremonialStaff");
        BARON_STAFF_VISIBILITY = builder
                .comment("How visible the holder is while the staff is in either hand: a multiplier",
                         "on the visibility vanilla already worked out (invisibility and mob-head",
                         "disguises). Mobs compute their detection radius as",
                         "max(followRange * visibility, 2 blocks), so 0.6 means they notice the",
                         "holder only within 60% of their usual range, while the 2 block floor",
                         "still lets them see anyone standing right next to them. The multiplier",
                         "stacks with invisibility instead of replacing it. 1.0 turns the staff's",
                         "concealment off.")
                .defineInRange("visibilityMultiplier", 0.6D, 0.0D, 1.0D);
        BARON_STAFF_SPEED = builder
                .comment("Movement speed bonus while the staff is in either hand, 0.2 being +20%.",
                         "The attribute modifier is ADD_MULTIPLIED_TOTAL, so the bonus multiplies",
                         "with itself when one staff is held in each hand: the default 0.2 reads as",
                         "+44% rather than +40%. 0.0 turns the bonus off. Attribute modifiers are",
                         "only re-read when a creature's equipment changes, so a value edited while",
                         "playing takes effect after the staff is taken out of the hand and held",
                         "again (or after a rejoin).")
                .defineInRange("speedBonus", 0.2D, 0.0D, 10.0D);
        builder.pop();
        builder.push("emperorInTheEggshell");
        EMPEROR_EGGSHELL_WINDOW_TICKS = builder
                .comment("How long the Eggshell Emperor's damage window lasts after a hit, in ticks.",
                         "It is a ChangeLib time gate on the same guard layer as the cap below: after",
                         "a hit really removes health, a hit inside the window may take only",
                         "elapsed / windowTicks of the health it would otherwise remove. At 40, a hit",
                         "20 ticks later takes 50% and a hit at 40 ticks is full again. A hit the",
                         "window holds cannot restart it. Vanilla's own 20-tick i-frame stays in",
                         "front of this one, so values at or below 20 have no visible effect; the",
                         "minimum is 21.")
                .defineInRange("windowTicks", 40, 21, 200);
        EMPEROR_EGGSHELL_GUARD_PERCENTAGE = builder
                .comment("The most health one hit may remove from the wearer, as a share of their max",
                         "health: at 0.5 a 20 health wearer can never lose more than 10 health per",
                         "hit. This is the same ChangeLib D4 guard layer as the window above, settled",
                         "where the health write happens, so a source that skips the damage pipeline",
                         "still sees it. It does not replace the window, which keeps scaling by",
                         "elapsed ticks. 0 leaves the layer uncapped and keeps the window.")
                .defineInRange("guardPercentage", 0.50D, 0.0D, 1.0D);
        builder.pop();
        builder.push("lumenfall");
        LUMENFALL_SPREAD_RADIANCE = builder
                .comment("Whether a Lumenfall death paints the radiance burst at the death spot.",
                         "Maledict's own copy of Malum's weeping-well radiance scales with the strength",
                         "below, so this is a plain on/off switch; the burst is additionally held to",
                         "one per dimension per cooldown below, so a row of kills cannot stack it.")
                .define("spreadRadiance", true);
        LUMENFALL_SPREAD_RADIANCE_COOLDOWN_TICKS = builder
                .comment("Minimum ticks between two spread bursts in the same dimension. 20 means at",
                         "most one per second, so a row of kills cannot stack the big effect. 0",
                         "removes the throttle (not recommended while the burst is enabled).")
                .defineInRange("spreadRadianceCooldownTicks", 20, 0, 400);
        LUMENFALL_SPREAD_RADIANCE_STRENGTH = builder
                .comment("Strength of the radiance burst, 0.05 to 1.0. This is Maledict's own copy of",
                         "Malum's weeping-well radiance (see LumenfallRadianceActor), so unlike the",
                         "stock effect it scales: 1.0 is the full original burst, 0.5 halves the",
                         "emitted bursts and shrinks the central sparkles, lower values fade to",
                         "nothing.")
                .defineInRange("spreadRadianceStrength", 0.5D, 0.05D, 1.0D);
        LUMENFALL_RELEASE_RADIANCE_STRENGTH = builder
                .comment("Strength of the smaller radiance burst painted on the target when the 80",
                         "tick release fires without a kill - the single-target version of the death",
                         "burst, same effect type at a much lower intensity. 0 turns the release",
                         "visual off.")
                .defineInRange("releaseRadianceStrength", 0.2D, 0.0D, 1.0D);
        LUMENFALL_RELEASE_RADIANCE_RADIUS = builder
                .comment("How far the release burst spreads, as a multiplier of the full death-burst",
                         "extent. Strength above controls how many particles there are; this controls",
                         "how wide they fly. The release is single target, so it must not fan out like",
                         "the death spread: 0.35 keeps it a tight puff on the victim. Values below 0.9",
                         "also drop the big central square flashes (fixed-size pieces that only",
                         "belong to the full-size burst).")
                .defineInRange("releaseRadianceRadius", 0.35D, 0.1D, 1.0D);
        builder.pop();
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
                .comment("How far, in blocks, the First Vicissitude picks up and keeps a target.",
                         "This is the boss' real follow range: beyond it the encounter lets you go,",
                         "which is the vanilla style death forgiveness behaviour. It has to stay",
                         "above the 64 block no-fire range, otherwise the boss would drop the target",
                         "before the approach-without-firing behaviour it is built around can happen.",
                         "Lower it to make the boss less willing to cross the arena towards you.")
                .defineInRange("engagementRange", 96.0D, 4.0D, 256.0D);
        VICISSITUDE_DAMAGE_RANGE = builder
                .comment("How far, in blocks, the First Vicissitude takes damage at full strength.",
                         "Beyond it damage falls off linearly and reaches zero at 1.5 times this",
                         "value, so 48 means full damage to 48 blocks and nothing to hit it with",
                         "past 72. Damage with no living attacker - environment, commands, falls -",
                         "ignores this. Keep it above the 7 block distance the boss likes to hold,",
                         "otherwise its own spacing would blunt every melee hit it takes.")
                .defineInRange("damageRange", 48.0D, 4.0D, 128.0D);
        VICISSITUDE_ADAPTATION_LEVEL = builder
                .comment("Which adaptation this boss is - the number of damage messages it can",
                         "record at once. 2 is the authored 'adaptation two'. The boss records the",
                         "damage message (the id behind the death message, such as 'player',",
                         "'arrow' or 'scythe_sweep') of every hit it takes, and a message it has",
                         "already recorded deals exponentially less damage - the second hit is",
                         "e^-1, the third e^-2 and so on. The record has no timer: it is per",
                         "encounter and only wiped when the boss goes back to being dormant. Once",
                         "every slot is full, a new message replaces the oldest record, so rotating",
                         "through three or more damage types stays at full damage. 0 turns the whole",
                         "adaptation off.")
                .defineInRange("adaptationLevel", 2, 0, 16);
        builder.pop();
        builder.push("demiurge");
        DEMIURGE_BASE_MAX_HEALTH = builder
                .comment("Minimum max HP for new spawns. Peaceful/Easy x1, Normal x1.5, Hard x2.")
                .defineInRange("baseMaxHealth", 400.0D, 1.0D, 1_000_000.0D);
        DEMIURGE_BASE_DAMAGE_CAP = builder
                .comment("Per-hit cap before armor, as a fraction of max HP. 0.03 means 3%.")
                .defineInRange("baseDamageCapFraction", 0.03D, 0.0D, 1.0D);
        DEMIURGE_INCOMING_DAMAGE = new BossDamageLimitConfig(builder);
        DEMIURGE_EASY_DAMAGE_MULTIPLIER = builder.comment("Outgoing damage multiplier on Easy.")
                .defineInRange("easyDamageMultiplier", 0.5D, 0.0D, 100.0D);
        DEMIURGE_NORMAL_DAMAGE_MULTIPLIER = builder.comment("Outgoing damage multiplier on Normal.")
                .defineInRange("normalDamageMultiplier", 1.0D, 0.0D, 100.0D);
        DEMIURGE_HARD_DAMAGE_MULTIPLIER = builder.comment("Outgoing damage multiplier on Hard.")
                .defineInRange("hardDamageMultiplier", 1.5D, 0.0D, 100.0D);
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
        builder.pop();
        COMMON_SPEC = builder.build();
        COMMON_FILE_SPEC = new IncursusConfigMigration(COMMON_SPEC);

        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        clientBuilder.push("firstVicissitude");
        SCREENSHAKE_INTENSITY = clientBuilder
                .comment("Client side multiplier for the First Vicissitude screenshake. 0 disables it.")
                .defineInRange("screenshakeIntensity", 1.0D, 0.0D, 1.0D);
        VICISSITUDE_BOSS_MUSIC = clientBuilder
                .comment("When true, the First Vicissitude gets its own battle theme: one for phase",
                         "one, one for phase two. Turning this off means no music from this mod",
                         "during the encounter at all.",
                         "The boss bar is unaffected either way.")
                .define("bossMusic", true);
        VICISSITUDE_BOSS_MUSIC_VOLUME = clientBuilder
                .comment("Volume multiplier for the encounter's music, 1.0 being as authored.",
                         "Vanilla's Music slider still applies on top of this, and setting that",
                         "slider to 0 mutes the theme on its own.")
                .defineInRange("bossMusicVolume", 1.0D, 0.0D, 1.0D);
        clientBuilder.pop();
        clientBuilder.push("infrared");
        INFRARED_ENABLED = clientBuilder
                .comment("When true, the Vision slot ( earned from Wisdom's Sacrifice)",
                         " works as a low-light optical device. With the slot's eye toggle lit,",
                         "the client fades in a grayscale low-light view only when normal vision",
                         "is too dark and night vision or a gamma override does not already help.",
                         "Obscuring effect and fluid fog is removed independently, including",
                         "when normal vision is already bright enough. Purely visual and client",
                         "side: no world lighting, no mob effects, nothing sent to the server.",
                         "Turn this off to disable the whole feature.")
                .define("enabled", true);
        INFRARED_INTENSITY = clientBuilder
                .comment("How far the low-light view fades in once every condition is met.",
                         "1.0 is as authored - the far end of the fade. Lower values keep the",
                         "effect as a lighter wash over the normal picture, and 0.0 means the",
                         "fade never gets anywhere. The fade itself takes about four tenths of",
                         "a second either way.")
                .defineInRange("intensity", 1.0D, 0.0D, 1.0D);
        INFRARED_GRAYSCALE_THRESHOLD = clientBuilder
                .comment("Dynamic grayscale: pixels dimmer than this lose all of their colour,",
                         "pixels above it keep theirs. 0.30 keeps the near, dark parts of the",
                         "scene in infrared grey while lit surfaces, lava and the sky stay",
                         "coloured. Raise it towards 1.0 to grey the whole picture out, lower it",
                         "to leave more colour alone.")
                .defineInRange("grayscaleThreshold", 0.30D, 0.0D, 1.0D);
        INFRARED_GRAYSCALE_SOFTNESS = clientBuilder
                .comment("How wide the band above grayscaleThreshold is, in the same 0..1",
                         "luminance units. Colour fades back in across it, so 0.0 gives a hard",
                         "edge between grey and colour while 0.30 gives a soft one. Setting this",
                         "and the threshold to 0 together leaves the picture untouched, since",
                         "nothing is dim enough to be caught.")
                .defineInRange("grayscaleSoftness", 0.30D, 0.0D, 1.0D);
        clientBuilder.pop();
        clientBuilder.push("incursusRift");
        INCURSUS_RIFT_ENABLED = clientBuilder
                .comment("When true, the Incursus Blade's swing paints the Rift Bloom instead of the old",
                         "Malum slash particles: the same eight crossed blade strokes, but each one is a",
                         "cut into a starless void with a broken silver violet edge.",
                         "Purely visual and client side. Turning this off restores the old particles.")
                .define("enabled", true);
        INCURSUS_RIFT_SHADER = clientBuilder
                .comment("Whether the rift uses its own core shader (void body and star field).",
                         "With this off the same mask and geometry are drawn with the vanilla",
                         "position_tex_color shader in a flat near black, which is the fallback",
                         "when the shader fails to load or another rendering mod breaks it.")
                .define("shader", true);
        INCURSUS_RIFT_LIFETIME = clientBuilder
                .comment("How long one swing's rift lasts, in ticks. The old effect was 5 ticks of",
                         "Malum's heavy slash at the project's 2.5x lifetime multiplier, so 12 ticks",
                         "is the rhythm the current flower has; raise it for a slower unfold.")
                .defineInRange("lifetimeTicks", 12, 4, 60);
        INCURSUS_RIFT_FADE_START = clientBuilder
                .comment("Where the fade out begins, as a share of the lifetime. The old particles were",
                         "fully opaque the whole time and simply vanished at the end, so 0.95 is the",
                         "faithful default. Lower it for an earlier, softer fade.")
                .defineInRange("fadeStart", 0.95D, 0.10D, 0.95D);
        INCURSUS_RIFT_INTENSITY = clientBuilder
                .comment("Overall opacity multiplier, 1.0 as authored. Lower it to make the rift a",
                         "lighter wash over the scene, raise it towards 2.0 for a denser black.")
                .defineInRange("intensity", 1.0D, 0.0D, 2.0D);
        INCURSUS_RIFT_PETAL_SIZE = clientBuilder
                .comment("Half extent of one blade stroke's quad, in blocks, before the swing's",
                         "radius multiplier. This is the thickness knob for the waist ring: the drawn",
                         "stroke covers about five percent of its 64x64 texture and its fat middle is",
                         "roughly a quarter of the quad, so a 3.5 block ring drawn with 3.75 leaves a",
                         "band nearly two fifths as thick as the ring itself - eight of those on one",
                         "circle read as a solid donut. 2.5 thins the band to about one block; push it",
                         "much lower and the strokes stop overlapping each other around the circle.",
                         "The old particles used 3.0 to 4.5 here, tuned while the petals were still",
                         "scattered across thirteen percent of the radius.")
                .defineInRange("petalSize", 2.5D, 0.5D, 12.0D);
        INCURSUS_RIFT_RADIAL_SPEED = clientBuilder
                .comment("Outward travel of each petal in blocks per tick, before the swing's scale",
                         "multiplier. The old particles drifted 0.3 to 0.4 blocks per tick for their",
                         "whole 12 tick life, so 0.35 reproduces the same opening.")
                .defineInRange("radialSpeed", 0.35D, 0.0D, 2.0D);
        INCURSUS_RIFT_PETALS = clientBuilder
                .comment("How many blade strokes form the flower. 8 matches the old ring exactly;",
                         "lower values are cheaper and read less like a flower, higher values fill the",
                         "ring more densely.")
                .defineInRange("petals", 8, 4, 16);
        INCURSUS_RIFT_MAX_INSTANCES = clientBuilder
                .comment("How many rifts may be alive at once. Fast successive swings overlap up to",
                         "this many; the oldest is dropped first.")
                .defineInRange("maxInstances", 6, 1, 32);
        INCURSUS_RIFT_WIDEN = clientBuilder
                .comment("How far the shader widens the hairline stroke, in texture UV. The quad is",
                         "roughly 7.5 blocks wide, so one UV unit spans all of it: 0.10 turns every",
                         "stroke into a three quarter block halo and eight of them merge into one",
                         "slab, while 0.006 is about half a texture texel. 0 keeps exactly the",
                         "original knife mark. This no longer adds a coloured outline; it only",
                         "decides how wide the dark slit around the night sky is.")
                .defineInRange("widen", 0.006D, 0.0D, 0.30D);
        INCURSUS_RIFT_STARS = clientBuilder
                .comment("Star field strength inside the void, 1.0 as authored. 0 leaves a pure black",
                         "cut with no stars at all.")
                .defineInRange("stars", 1.0D, 0.0D, 3.0D);
        INCURSUS_RIFT_DEPTH_TEST = clientBuilder
                .comment("Whether the rift is hidden by terrain and entities in front of it.",
                         "The old slash particles used Malum's noClip particles, so the flower drew",
                         "straight through walls; false keeps that behaviour and is the faithful",
                         "default. Turn this on to make the rift respect world depth instead.")
                .define("respectWorldDepth", false);
        clientBuilder.pop();
        clientBuilder.push("incursusBlade");
        INCURSUS_BOSS_COLLAPSE = clientBuilder.comment("Show the black hole on Incursus Blade melee critical boss kills.")
                .define("bossCollapse", true);
        clientBuilder.pop();
        CLIENT_SPEC = clientBuilder.build();
    }

    private static ModConfigSpec.DoubleValue defineUpgradeCostCoefficient(ModConfigSpec.Builder builder, String spirit, double defaultValue) {
        return builder
                .comment("Upgrade cost coefficient for the " + spirit + " spirit. Must be at least 1.")
                .defineInRange(spirit, defaultValue, 0.5, Integer.MAX_VALUE);
    }

    private static ModConfigSpec.ConfigValue<Object> defineUpgradeCostExponent(
            ModConfigSpec.Builder builder, String spirit, Object defaultValue) {
        return builder.define(List.of("upgradeCostExponents", spirit), defaultValue, IncursusUpgradeCurve::isValidConfig);
    }

    private MaledictConfig() {
    }
}
