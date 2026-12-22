package org.brahypno.maledict.common.realm;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import org.brahypno.maledict.Maledict;

public final class BlightedRealm {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_realm");
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, ID);
    public static final ResourceKey<LevelStem> STEM = ResourceKey.create(Registries.LEVEL_STEM, ID);
    public static final ResourceKey<DimensionType> TYPE = ResourceKey.create(Registries.DIMENSION_TYPE, ID);
    public static final ResourceKey<NoiseGeneratorSettings> NOISE = ResourceKey.create(Registries.NOISE_SETTINGS, ID);
    public static final ResourceKey<Biome> SNOWFIELDS = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_snowfields"));
    public static final ResourceKey<Biome> WASTES = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_wastes"));
    public static final ResourceKey<Biome> SCARSTONE_PEAKS = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "scarstone_peaks"));
    public static final ResourceKey<Biome> SCARSTONE_CAVERNS = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "scarstone_caverns"));
    public static final ResourceKey<Biome> SWAMP = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_swamp"));
    public static final ResourceKey<Biome> MANGROVE_SWAMP = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_mangrove_swamp"));
    public static final ResourceKey<Biome> DESERT = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_desert"));
    public static final ResourceKey<Biome> SALT_FLATS = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_salt_flats"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_SOULWOOD = ResourceKey.create(Registries.CONFIGURED_FEATURE,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "swamp_soulwood"));
    public static final int SHALLOW_WATER_DEPTH = 2;
    public static final double COORDINATE_SCALE = 16.0D;

    public static boolean is(Level level) {
        return level.dimension().equals(LEVEL);
    }

    public static boolean isSwamp(Holder<Biome> biome) {
        return biome.is(SWAMP) || biome.is(MANGROVE_SWAMP);
    }

    public static boolean isArid(Holder<Biome> biome) {
        return biome.is(DESERT) || biome.is(SALT_FLATS);
    }

    private BlightedRealm() {
    }
}
