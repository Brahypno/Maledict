package org.brahypno.maledict.data.worldgen;

import com.sammy.malum.registry.common.block.MalumBlocks;
import com.sammy.malum.registry.common.worldgen.MalumFeatures;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.CavePlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.util.random.WeightedRandomList;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.common.realm.reliquary.InvertedReliquaryStructure;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictRealmFeatures;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public final class MaledictWorldgen extends DatapackBuiltinEntriesProvider {
    private static final float RIDGE_INLAND_START = 0.03F;
    private static final float RIDGE_EROSION_LIMIT = -0.375F;
    private static final float RIDGE_START = 0.4F;
    private static final float RIDGE_END = 0.85F;
    private static final float DRIPSTONE_INLAND_START = 0.8F;
    private static final float DRIPSTONE_MIN_DEPTH = 0.2F;
    private static final float DRIPSTONE_MAX_DEPTH = 0.9F;

    public static final ResourceKey<Structure> RELIQUARY = ResourceKey.create(Registries.STRUCTURE, id("inverted_reliquary"));
    public static final ResourceKey<StructureSet> RELIQUARIES = ResourceKey.create(Registries.STRUCTURE_SET, id("inverted_reliquaries"));
    private static final ResourceLocation TREES_ID = id("blighted_soulwood");
    private static final ResourceLocation GROWTH_ID = id("blighted_growth");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES = ResourceKey.create(Registries.CONFIGURED_FEATURE, TREES_ID);
    public static final ResourceKey<ConfiguredFeature<?, ?>> GROWTH = ResourceKey.create(Registries.CONFIGURED_FEATURE, GROWTH_ID);
    public static final ResourceKey<PlacedFeature> PLACED_TREES = ResourceKey.create(Registries.PLACED_FEATURE, TREES_ID);
    public static final ResourceKey<PlacedFeature> PLACED_GROWTH = ResourceKey.create(Registries.PLACED_FEATURE, GROWTH_ID);
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEAD_ORE = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_malignant_lead"));
    public static final ResourceKey<PlacedFeature> PLACED_LEAD_ORE = ResourceKey.create(Registries.PLACED_FEATURE, id("ore_malignant_lead"));
    public static final ResourceKey<PlacedFeature> PLACED_LEAD_ORE_LOWER = ResourceKey.create(Registries.PLACED_FEATURE, id("ore_malignant_lead_lower"));
    // 照远古残骸的两档矿脉：SCATTERED_ORE 会丢弃所有与空气相邻的方块。
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMENFALL_BISMUTH_ORE_LARGE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_lumenfall_bismuth_large"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> LUMENFALL_BISMUTH_ORE_SMALL =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_lumenfall_bismuth_small"));
    public static final ResourceKey<PlacedFeature> PLACED_LUMENFALL_BISMUTH_ORE_LARGE =
            ResourceKey.create(Registries.PLACED_FEATURE, id("ore_lumenfall_bismuth_large"));
    public static final ResourceKey<PlacedFeature> PLACED_LUMENFALL_BISMUTH_ORE_SMALL =
            ResourceKey.create(Registries.PLACED_FEATURE, id("ore_lumenfall_bismuth_small"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> DETAILS = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("blighted_details"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_TREE = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("fallen_soulwood"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FAILED_RITE = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("failed_rite"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABANDONED_DIG = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("abandoned_dig"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> WELL_STATION = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("abandoned_well_station"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_OUTCROP = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_outcrop"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_CAVE_FORMATION = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_cave_formation"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_COLUMNS = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_columns"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_CAVE_FLOOR = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_cave_floor"));
    public static final ResourceKey<PlacedFeature> PLACED_DETAILS = ResourceKey.create(Registries.PLACED_FEATURE, id("blighted_details"));
    public static final ResourceKey<PlacedFeature> PLACED_FALLEN_TREE = ResourceKey.create(Registries.PLACED_FEATURE, id("fallen_soulwood"));
    public static final ResourceKey<PlacedFeature> PLACED_FAILED_RITE = ResourceKey.create(Registries.PLACED_FEATURE, id("failed_rite"));
    public static final ResourceKey<PlacedFeature> PLACED_ABANDONED_DIG = ResourceKey.create(Registries.PLACED_FEATURE, id("abandoned_dig"));
    public static final ResourceKey<PlacedFeature> PLACED_WELL_STATION = ResourceKey.create(Registries.PLACED_FEATURE, id("abandoned_well_station"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_OUTCROP = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_outcrop"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_CAVE_FORMATION = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_cave_formation"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_COLUMNS = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_columns"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_CAVE_FLOOR = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_cave_floor"));

    public MaledictWorldgen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, new RegistrySetBuilder()
                .add(Registries.CONFIGURED_FEATURE, MaledictWorldgen::features)
                .add(Registries.PLACED_FEATURE, MaledictWorldgen::placements)
                .add(Registries.BIOME, MaledictWorldgen::biomes)
                .add(Registries.STRUCTURE, MaledictWorldgen::structures)
                .add(Registries.STRUCTURE_SET, MaledictWorldgen::structureSets)
                .add(Registries.NOISE_SETTINGS, MaledictWorldgen::noise)
                .add(Registries.DIMENSION_TYPE, MaledictWorldgen::dimensionType)
                .add(Registries.LEVEL_STEM, MaledictWorldgen::dimension), Set.of(Maledict.MODID));
    }

    private static void structures(BootstrapContext<Structure> context) {
        // 地宫里一只自然刷新的怪都不要：整座地宫的敌人只来自祭坛与模板里的刷怪点。
        Map<MobCategory, StructureSpawnOverride> noNaturalSpawns = new EnumMap<>(MobCategory.class);
        for (MobCategory category : MobCategory.values()) {
            if (category != MobCategory.MISC) {
                noNaturalSpawns.put(category, new StructureSpawnOverride(
                        StructureSpawnOverride.BoundingBoxType.STRUCTURE, WeightedRandomList.create()));
            }
        }
        var biomes = context.lookup(Registries.BIOME);
        context.register(RELIQUARY, new InvertedReliquaryStructure(new Structure.StructureSettings(
                HolderSet.direct(biomes.getOrThrow(BlightedRealm.WASTES), biomes.getOrThrow(BlightedRealm.SCARSTONE_PEAKS),
                        biomes.getOrThrow(BlightedRealm.SCARSTONE_CAVERNS)),
                noNaturalSpawns, GenerationStep.Decoration.UNDERGROUND_STRUCTURES, TerrainAdjustment.NONE)));
    }

    private static void structureSets(BootstrapContext<StructureSet> context) {
        // 间距 64 / 间隔 24 / 线性散布，与 1.20.1 同参数同盐值：换数值会让已有世界的落点整体偏移。
        context.register(RELIQUARIES, new StructureSet(context.lookup(Registries.STRUCTURE).getOrThrow(RELIQUARY),
                new RandomSpreadStructurePlacement(64, 24, RandomSpreadType.LINEAR, 94781362)));
    }

    private static void features(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(TREES, new ConfiguredFeature<>(MalumFeatures.SOULWOOD_TREE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(GROWTH, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(MalumBlocks.BLIGHTED_GROWTH.get().defaultBlockState(), 16)
                        .add(MalumBlocks.BLIGHTROOT.get().defaultBlockState(), 5)
                        .add(MalumBlocks.BLIGHTPEARL.get().defaultBlockState(), 3)))));
        context.register(DETAILS, new ConfiguredFeature<>(MaledictRealmFeatures.DETAILS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FALLEN_TREE, new ConfiguredFeature<>(MaledictRealmFeatures.FALLEN_TREE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FAILED_RITE, new ConfiguredFeature<>(MaledictRealmFeatures.FAILED_RITE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ABANDONED_DIG, new ConfiguredFeature<>(MaledictRealmFeatures.ABANDONED_DIG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(WELL_STATION, new ConfiguredFeature<>(MaledictRealmFeatures.WELL_STATION.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_OUTCROP, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_OUTCROP.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_CAVE_FORMATION, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_CAVE_FORMATION.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_COLUMNS, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_COLUMNS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_CAVE_FLOOR, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_CAVE_FLOOR.get(), NoneFeatureConfiguration.INSTANCE));
        // Match vanilla ORE_GOLD_BURIED; registry holders cannot be dereferenced during this bootstrap.
        context.register(LEAD_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(MalumBlocks.TAINTED_ROCK.get()),
                        MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(MalumBlocks.TWISTED_ROCK.get()),
                        MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get().defaultBlockState())),
                9, 0.5F)));
        // 远古残骸式的散矿：每块都丢弃与空气相邻的方块。
        context.register(LUMENFALL_BISMUTH_ORE_LARGE, new ConfiguredFeature<>(Feature.SCATTERED_ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(MalumBlocks.TWISTED_ROCK.get()),
                        MaledictBlocks.LUMENFALL_BISMUTH_ORE.get().defaultBlockState())),
                3, 1.0F)));
        context.register(LUMENFALL_BISMUTH_ORE_SMALL, new ConfiguredFeature<>(Feature.SCATTERED_ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(MalumBlocks.TWISTED_ROCK.get()),
                        MaledictBlocks.LUMENFALL_BISMUTH_ORE.get().defaultBlockState())),
                2, 1.0F)));
    }

    private static void placements(BootstrapContext<PlacedFeature> context) {
        var features = context.lookup(Registries.CONFIGURED_FEATURE);
        context.register(PLACED_DETAILS, new PlacedFeature(features.getOrThrow(DETAILS), List.of(
                CountPlacement.of(3), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_FALLEN_TREE, new PlacedFeature(features.getOrThrow(FALLEN_TREE), List.of(
                RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_FAILED_RITE, new PlacedFeature(features.getOrThrow(FAILED_RITE), List.of(
                RarityFilter.onAverageOnceEvery(32), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_ABANDONED_DIG, new PlacedFeature(features.getOrThrow(ABANDONED_DIG), List.of(
                RarityFilter.onAverageOnceEvery(24), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_WELL_STATION, new PlacedFeature(features.getOrThrow(WELL_STATION), List.of(
                RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_SCARSTONE_OUTCROP, new PlacedFeature(features.getOrThrow(SCARSTONE_OUTCROP), List.of(
                CountPlacement.of(3), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_SCARSTONE_CAVE_FORMATION, new PlacedFeature(features.getOrThrow(SCARSTONE_CAVE_FORMATION), List.of(
                CountPlacement.of(64), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(12), VerticalAnchor.absolute(196)),
                BiomeFilter.biome())));
        context.register(PLACED_SCARSTONE_COLUMNS, new PlacedFeature(features.getOrThrow(SCARSTONE_COLUMNS), List.of(
                CountPlacement.of(34), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(12), VerticalAnchor.absolute(196)),
                BiomeFilter.biome())));
        context.register(PLACED_SCARSTONE_CAVE_FLOOR, new PlacedFeature(features.getOrThrow(SCARSTONE_CAVE_FLOOR), List.of(
                CountPlacement.of(40), InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(12), VerticalAnchor.absolute(196)),
                BiomeFilter.biome())));
        // Broad noise patches provide woods and open ground inside the initial single biome.
        context.register(PLACED_TREES, new PlacedFeature(features.getOrThrow(TREES), List.of(
                NoiseThresholdCountPlacement.of(-0.2D, 0, 2), RarityFilter.onAverageOnceEvery(2),
                InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                BiomeFilter.biome())));
        context.register(PLACED_GROWTH, new PlacedFeature(features.getOrThrow(GROWTH), List.of(
                CountPlacement.of(24), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome())));
        // Match vanilla ORE_GOLD / ORE_GOLD_LOWER, changing only the configured feature.
        context.register(PLACED_LEAD_ORE, new PlacedFeature(features.getOrThrow(LEAD_ORE),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(32)),
                        BiomeFilter.biome())));
        context.register(PLACED_LEAD_ORE_LOWER, new PlacedFeature(features.getOrThrow(LEAD_ORE),
                List.of(CountPlacement.of(UniformInt.of(0, 1)), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-48)),
                        BiomeFilter.biome())));
        // 每区块各一次尝试，限定在扭曲石层，与 1.20.1 的两条 placed feature 同参数。
        context.register(PLACED_LUMENFALL_BISMUTH_ORE_LARGE, new PlacedFeature(
                features.getOrThrow(LUMENFALL_BISMUTH_ORE_LARGE),
                List.of(InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(8), VerticalAnchor.aboveBottom(24)),
                        BiomeFilter.biome())));
        context.register(PLACED_LUMENFALL_BISMUTH_ORE_SMALL, new PlacedFeature(
                features.getOrThrow(LUMENFALL_BISMUTH_ORE_SMALL),
                List.of(InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.aboveBottom(8), VerticalAnchor.absolute(0)),
                        BiomeFilter.biome())));
    }

    private static BiomeGenerationSettings.Builder realmTerrain(BootstrapContext<Biome> context) {
        var generation = new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER));
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        // Keep useful underground soil/gravel and lichen without inserting ordinary decorative stone deposits.
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIRT);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GRAVEL);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.GLOW_LICHEN);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        // Retain the complete default ore list, substituting only its two gold placements in this biome.
        var defaultOres = new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER));
        BiomeDefaultFeatures.addDefaultOres(defaultOres);
        var oreSteps = defaultOres.build().features();
        var placements = context.lookup(Registries.PLACED_FEATURE);
        for (int step = 0; step < oreSteps.size(); step++) {
            for (var feature : oreSteps.get(step)) {
                generation.addFeature(step, feature.is(OrePlacements.ORE_GOLD) ? placements.getOrThrow(PLACED_LEAD_ORE)
                        : feature.is(OrePlacements.ORE_GOLD_LOWER) ? placements.getOrThrow(PLACED_LEAD_ORE_LOWER) : feature);
            }
        }
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_LUMENFALL_BISMUTH_ORE_LARGE);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_LUMENFALL_BISMUTH_ORE_SMALL);
        return generation;
    }

    private static void biomes(BootstrapContext<Biome> context) {
        var generation = realmTerrain(context);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_FAILED_RITE);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_ABANDONED_DIG);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_WELL_STATION);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_TREES);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_FALLEN_TREE);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_DETAILS);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_GROWTH);
        var mobs = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.plainsSpawns(mobs);
        mobs.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(MaledictEntities.RAVEN.get(), 12, 2, 4));
        mobs.addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 3, 1, 4));
        mobs.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.COD, 10, 3, 6));
        mobs.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 5, 1, 1));
        context.register(BlightedRealm.WASTES, realmBiome(generation, mobs));

        var peaks = realmTerrain(context);
        peaks.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_SCARSTONE_OUTCROP);
        var peakMobs = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(peakMobs);
        context.register(BlightedRealm.SCARSTONE_PEAKS, realmBiome(peaks, peakMobs));

        var caverns = realmTerrain(context);
        caverns.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_SCARSTONE_COLUMNS);
        caverns.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_SCARSTONE_CAVE_FORMATION);
        caverns.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_SCARSTONE_CAVE_FLOOR);
        var caveMobs = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.dripstoneCavesSpawns(caveMobs);
        context.register(BlightedRealm.SCARSTONE_CAVERNS, realmBiome(caverns, caveMobs));
    }

    private static Biome realmBiome(BiomeGenerationSettings.Builder generation, MobSpawnSettings.Builder mobs) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(false).temperature(0.7F).downfall(0.0F)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .skyColor(0x16121E).fogColor(0x54415E)
                        .waterColor(0x30243E).waterFogColor(0x241B30)
                        .grassColorOverride(0x584467).foliageColorOverride(0x42334F).build())
                .mobSpawnSettings(mobs.build()).generationSettings(generation.build()).build();
    }

    private static void noise(BootstrapContext<NoiseGeneratorSettings> context) {
        var vanilla = NoiseGeneratorSettings.overworld(context, false, false);
        var earth = SurfaceRules.state(MalumBlocks.BLIGHTED_EARTH.get().defaultBlockState());
        var soil = SurfaceRules.state(MalumBlocks.BLIGHTED_EARTH.get().defaultBlockState());
        var rock = SurfaceRules.state(MalumBlocks.TAINTED_ROCK.get().defaultBlockState());
        var deepRock = SurfaceRules.state(MalumBlocks.TWISTED_ROCK.get().defaultBlockState());
        var scarstone = SurfaceRules.state(MalumBlocks.SCARSTONE.get().defaultBlockState());
        var surface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(),
                        VerticalAnchor.aboveBottom(5)), SurfaceRules.state(Blocks.BEDROCK.defaultBlockState())),
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.isBiome(BlightedRealm.SCARSTONE_PEAKS),
                                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, scarstone)),
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.steep(), rock),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.7D, -0.3D), rock), earth)),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, soil))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(BlightedRealm.SCARSTONE_CAVERNS),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.32D), SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, scarstone),
                                SurfaceRules.ifTrue(SurfaceRules.UNDER_CEILING, scarstone)))),
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("deepslate", VerticalAnchor.absolute(0),
                        VerticalAnchor.absolute(8)), deepRock));
        context.register(BlightedRealm.NOISE, new NoiseGeneratorSettings(vanilla.noiseSettings(),
                MalumBlocks.TAINTED_ROCK.get().defaultBlockState(), vanilla.defaultFluid(), scarstoneCaves(context, vanilla.noiseRouter()), surface,
                vanilla.spawnTarget(), vanilla.seaLevel(), false, true, true, false));
    }

    private static NoiseRouter scarstoneCaves(BootstrapContext<NoiseGeneratorSettings> context, NoiseRouter vanilla) {
        var cheese = DensityFunctions.noise(context.lookup(Registries.NOISE).getOrThrow(Noises.CAVE_CHEESE), 0.9, 1.35);
        var chambers = DensityFunctions.add(cheese, DensityFunctions.constant(0.11));
        // Taper out vertically within the cave biome, leaving rock above the chambers to support the roof.
        var upperEdge = DensityFunctions.add(DensityFunctions.mul(vanilla.depth(), DensityFunctions.constant(-1)),
                DensityFunctions.constant(0.32));
        var lowerEdge = DensityFunctions.add(vanilla.depth(), DensityFunctions.constant(-0.82));
        var bedrockEdge = DensityFunctions.yClampedGradient(-57, -47, 1, 0);
        var taper = DensityFunctions.max(DensityFunctions.max(upperEdge, lowerEdge), bedrockEdge).clamp(0, 1);
        var chamberDensity = DensityFunctions.add(chambers, DensityFunctions.mul(taper, DensityFunctions.constant(5)));
        var carved = DensityFunctions.min(vanilla.finalDensity(), chamberDensity);
        var underground = DensityFunctions.rangeChoice(vanilla.depth(), DRIPSTONE_MIN_DEPTH, DRIPSTONE_MAX_DEPTH,
                carved, vanilla.finalDensity());
        var inlandCaves = DensityFunctions.rangeChoice(vanilla.continents(), DRIPSTONE_INLAND_START, 2,
                underground, vanilla.finalDensity());
        return new NoiseRouter(vanilla.barrierNoise(), vanilla.fluidLevelFloodednessNoise(), vanilla.fluidLevelSpreadNoise(),
                vanilla.lavaNoise(), vanilla.temperature(), vanilla.vegetation(), vanilla.continents(), vanilla.erosion(),
                vanilla.depth(), vanilla.ridges(), vanilla.initialDensityWithoutJaggedness(),
                inlandCaves,
                vanilla.veinToggle(), vanilla.veinRidged(), vanilla.veinGap());
    }

    private static void dimensionType(BootstrapContext<DimensionType> context) {
        context.register(BlightedRealm.TYPE, new DimensionType(OptionalLong.of(18000L), true, false,
                false, false, BlightedRealm.COORDINATE_SCALE, false, false, -64, 384, 384,
                BlockTags.INFINIBURN_OVERWORLD, BlightedRealm.ID, 0.12F,
                new DimensionType.MonsterSettings(false, true, UniformInt.of(0, 7), 0)));
    }

    private static void dimension(BootstrapContext<LevelStem> context) {
        var biomes = context.lookup(Registries.BIOME);
        var wastes = biomes.getOrThrow(BlightedRealm.WASTES);
        var peaks = biomes.getOrThrow(BlightedRealm.SCARSTONE_PEAKS);
        var caverns = biomes.getOrThrow(BlightedRealm.SCARSTONE_CAVERNS);
        var all = Climate.Parameter.span(-1.0F, 1.0F);
        var surface = Climate.Parameter.span(-2.0F, 0.0F);
        var caveDepth = Climate.Parameter.span(DRIPSTONE_MIN_DEPTH, DRIPSTONE_MAX_DEPTH);
        var inland = Climate.Parameter.span(RIDGE_INLAND_START, 1.0F);
        var lowErosion = Climate.Parameter.span(-1.0F, RIDGE_EROSION_LIMIT);
        var negativeRidge = Climate.Parameter.span(-RIDGE_END, -RIDGE_START);
        var positiveRidge = Climate.Parameter.span(RIDGE_START, RIDGE_END);
        // Vanilla dripstone caves depend on continentalness and depth. Peak climate is independent.
        var climate = new Climate.ParameterList<>(List.of(
                climate(peaks, inland, lowErosion, surface, negativeRidge),
                climate(peaks, inland, lowErosion, surface, positiveRidge),
                climate(wastes, Climate.Parameter.span(-1.0F, RIDGE_INLAND_START), all, surface, all),
                climate(wastes, inland, Climate.Parameter.span(RIDGE_EROSION_LIMIT, 1.0F), surface, all),
                climate(wastes, inland, lowErosion, surface, Climate.Parameter.span(-1.0F, -RIDGE_END)),
                climate(wastes, inland, lowErosion, surface, Climate.Parameter.span(-RIDGE_START, RIDGE_START)),
                climate(wastes, inland, lowErosion, surface, Climate.Parameter.span(RIDGE_END, 1.0F)),
                climate(caverns, Climate.Parameter.span(DRIPSTONE_INLAND_START, 1.0F), all, caveDepth, all),
                climate(wastes, Climate.Parameter.span(-1.0F, DRIPSTONE_INLAND_START), all, caveDepth, all),
                climate(wastes, all, all, Climate.Parameter.point(1.0F), all)));
        context.register(BlightedRealm.STEM, new LevelStem(context.lookup(Registries.DIMENSION_TYPE).getOrThrow(BlightedRealm.TYPE),
                new NoiseBasedChunkGenerator(MultiNoiseBiomeSource.createFromList(climate),
                        context.lookup(Registries.NOISE_SETTINGS).getOrThrow(BlightedRealm.NOISE))));
    }

    private static Pair<Climate.ParameterPoint, Holder<Biome>> climate(Holder<Biome> biome, Climate.Parameter continentalness,
            Climate.Parameter erosion, Climate.Parameter depth, Climate.Parameter weirdness) {
        var all = Climate.Parameter.span(-1.0F, 1.0F);
        return Pair.of(Climate.parameters(all, all, continentalness, erosion, depth, weirdness, 0.0F), biome);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Maledict.MODID, path);
    }
}
