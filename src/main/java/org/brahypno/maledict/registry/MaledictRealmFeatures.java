package org.brahypno.maledict.registry;

import org.brahypno.maledict.common.realm.*;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.realm.BlightedDetailsFeature;
import org.brahypno.maledict.common.realm.BlightedRemnantFeature;
import org.brahypno.maledict.common.realm.FallenSoulwoodFeature;
import org.brahypno.maledict.common.realm.AbandonedWellStationFeature;
import org.brahypno.maledict.common.realm.GloamAntimonyDesertFeature;
import org.brahypno.maledict.common.realm.AridPillarFeature;
import org.brahypno.maledict.common.realm.MushroomRockFeature;
import org.brahypno.maledict.common.realm.ScarstoneFormationFeature;
import org.brahypno.maledict.common.realm.ScarstoneColumnsFeature;
import org.brahypno.maledict.common.realm.ScarstoneCaveFloorFeature;

import org.brahypno.maledict.common.realm.SwampMushroomPatchFeature;

public final class MaledictRealmFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(BuiltInRegistries.FEATURE, Maledict.MODID);
    public static final DeferredHolder<Feature<?>, AridPillarFeature> WEATHERED_PILLAR =
            FEATURES.register("weathered_pillar", () -> new AridPillarFeature(false));
    public static final DeferredHolder<Feature<?>, AridPillarFeature> SALT_PILLAR =
            FEATURES.register("salt_pillar", () -> new AridPillarFeature(true));
    public static final DeferredHolder<Feature<?>, MushroomRockFeature> MUSHROOM_ROCK =
            FEATURES.register("mushroom_rock", MushroomRockFeature::new);
    public static final DeferredHolder<Feature<?>, GloamAntimonyDesertFeature> ANTIMONY_SHALLOW =
            FEATURES.register("gloam_antimony_shallow", () -> new GloamAntimonyDesertFeature(false));
    public static final DeferredHolder<Feature<?>, GloamAntimonyDesertFeature> ANTIMONY_OUTCROP =
            FEATURES.register("gloam_antimony_outcrop", () -> new GloamAntimonyDesertFeature(true));
    public static final DeferredHolder<Feature<?>, BlightedDetailsFeature> DETAILS = FEATURES.register("blighted_details", BlightedDetailsFeature::new);
    public static final DeferredHolder<Feature<?>, SwampMushroomPatchFeature> SWAMP_MUSHROOMS =
            FEATURES.register("swamp_mushrooms", SwampMushroomPatchFeature::new);
    public static final DeferredHolder<Feature<?>, FallenSoulwoodFeature> FALLEN_TREE = FEATURES.register("fallen_soulwood", FallenSoulwoodFeature::new);
    public static final DeferredHolder<Feature<?>, BlightedRemnantFeature> FAILED_RITE = FEATURES.register("failed_rite", () -> new BlightedRemnantFeature(false));
    public static final DeferredHolder<Feature<?>, BlightedRemnantFeature> ABANDONED_DIG = FEATURES.register("abandoned_dig", () -> new BlightedRemnantFeature(true));
    public static final DeferredHolder<Feature<?>, AbandonedWellStationFeature> WELL_STATION = FEATURES.register("abandoned_well_station", AbandonedWellStationFeature::new);
    public static final DeferredHolder<Feature<?>, ScarstoneFormationFeature> SCARSTONE_OUTCROP =
            FEATURES.register("scarstone_outcrop", () -> new ScarstoneFormationFeature(false));
    public static final DeferredHolder<Feature<?>, ScarstoneFormationFeature> SCARSTONE_CAVE_FORMATION =
            FEATURES.register("scarstone_cave_formation", () -> new ScarstoneFormationFeature(true));
    public static final DeferredHolder<Feature<?>, ScarstoneColumnsFeature> SCARSTONE_COLUMNS =
            FEATURES.register("scarstone_columns", ScarstoneColumnsFeature::new);
    public static final DeferredHolder<Feature<?>, ScarstoneCaveFloorFeature> SCARSTONE_CAVE_FLOOR =
            FEATURES.register("scarstone_cave_floor", ScarstoneCaveFloorFeature::new);

    public static final DeferredHolder<Feature<?>, BlightedSnowCoverFeature> SNOW_COVER =
            FEATURES.register("blighted_snow_cover", BlightedSnowCoverFeature::new);
    public static final DeferredHolder<Feature<?>, SilentVentFeature> SILENT_VENT =
            FEATURES.register("silent_vent", SilentVentFeature::new);
    public static final DeferredHolder<Feature<?>, MercurialPoolFeature> MERCURIAL_POOL =
            FEATURES.register("mercurial_pool", MercurialPoolFeature::new);
    private MaledictRealmFeatures() {}
}
