package org.brahypno.maledict.registry;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.realm.AridPillarFeature;
import org.brahypno.maledict.common.realm.BlightedDetailsFeature;
import org.brahypno.maledict.common.realm.BlightedRemnantFeature;
import org.brahypno.maledict.common.realm.BlightedSnowCoverFeature;
import org.brahypno.maledict.common.realm.FallenSoulwoodFeature;
import org.brahypno.maledict.common.realm.AbandonedWellStationFeature;
import org.brahypno.maledict.common.realm.GloamAntimonyDesertFeature;
import org.brahypno.maledict.common.realm.CrystalGroveFeature;
import org.brahypno.maledict.common.realm.SilentVentFeature;
import org.brahypno.maledict.common.realm.MercurialPoolFeature;
import org.brahypno.maledict.common.realm.MushroomRockFeature;
import org.brahypno.maledict.common.realm.SwampMushroomPatchFeature;

public final class MaledictRealmFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, Maledict.MODID);
    public static final RegistryObject<BlightedDetailsFeature> DETAILS = FEATURES.register("blighted_details", BlightedDetailsFeature::new);
    public static final RegistryObject<SwampMushroomPatchFeature> SWAMP_MUSHROOMS =
            FEATURES.register("swamp_mushrooms", SwampMushroomPatchFeature::new);
    public static final RegistryObject<BlightedSnowCoverFeature> SNOW_COVER =
            FEATURES.register("blighted_snow_cover", BlightedSnowCoverFeature::new);
    public static final RegistryObject<FallenSoulwoodFeature> FALLEN_TREE = FEATURES.register("fallen_soulwood", FallenSoulwoodFeature::new);
    public static final RegistryObject<BlightedRemnantFeature> FAILED_RITE = FEATURES.register("failed_rite", () -> new BlightedRemnantFeature(false));
    public static final RegistryObject<BlightedRemnantFeature> ABANDONED_DIG = FEATURES.register("abandoned_dig", () -> new BlightedRemnantFeature(true));
    public static final RegistryObject<AbandonedWellStationFeature> WELL_STATION = FEATURES.register("abandoned_well_station", AbandonedWellStationFeature::new);

    public static final RegistryObject<AridPillarFeature> WEATHERED_PILLAR =
            FEATURES.register("weathered_pillar", () -> new AridPillarFeature(false));
    public static final RegistryObject<AridPillarFeature> SALT_PILLAR =
            FEATURES.register("salt_pillar", () -> new AridPillarFeature(true));

    public static final RegistryObject<MushroomRockFeature> MUSHROOM_ROCK =
            FEATURES.register("mushroom_rock", MushroomRockFeature::new);

    public static final RegistryObject<GloamAntimonyDesertFeature> ANTIMONY_SHALLOW =
            FEATURES.register("gloam_antimony_shallow", () -> new GloamAntimonyDesertFeature(false));
    public static final RegistryObject<GloamAntimonyDesertFeature> ANTIMONY_OUTCROP =
            FEATURES.register("gloam_antimony_outcrop", () -> new GloamAntimonyDesertFeature(true));

    public static final RegistryObject<CrystalGroveFeature> CRYSTAL_GROVE =
            FEATURES.register("crystal_grove", CrystalGroveFeature::new);
    public static final RegistryObject<SilentVentFeature> SILENT_VENT =
            FEATURES.register("silent_vent", SilentVentFeature::new);
    public static final RegistryObject<MercurialPoolFeature> MERCURIAL_POOL =
            FEATURES.register("mercurial_pool", MercurialPoolFeature::new);

    private MaledictRealmFeatures() {}
}
