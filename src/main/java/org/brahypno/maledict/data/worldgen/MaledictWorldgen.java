package org.brahypno.maledict.data.worldgen;

import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import com.sammy.malum.registry.common.block.MalumBlocks;
import com.sammy.malum.registry.common.worldgen.MalumFeatures;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.RandomSpreadFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.UpwardsBranchingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_SMALL = antimonyFeature("small");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_MEDIUM = antimonyFeature("medium");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_LARGE = antimonyFeature("large");
    private static final ResourceKey<ConfiguredFeature<?, ?>> SILENT_VENT =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("silent_vent"));
    private static final ResourceKey<PlacedFeature> PLACED_SILENT_VENT =
            ResourceKey.create(Registries.PLACED_FEATURE, id("silent_vent"));
    private static final ResourceKey<ConfiguredFeature<?, ?>> MERCURIAL_POOL =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("mercurial_pool"));
    private static final ResourceKey<PlacedFeature> SALT_POOL = ResourceKey.create(Registries.PLACED_FEATURE, id("mercurial_pool_salt"));
    private static final ResourceKey<PlacedFeature> BURIED_POOL = ResourceKey.create(Registries.PLACED_FEATURE, id("mercurial_pool_buried"));
    private static final ResourceKey<PlacedFeature> FROZEN_POOL = ResourceKey.create(Registries.PLACED_FEATURE, id("mercurial_pool_frozen"));
    private static final ResourceKey<ConfiguredFeature<?, ?>> SNOW_COVER =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("blighted_snow_cover"));
    private static final ResourceKey<PlacedFeature> PLACED_SNOW_COVER =
            ResourceKey.create(Registries.PLACED_FEATURE, SNOW_COVER.location());
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_BURIED = antimonyFeature("buried");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_SHALLOW = antimonyFeature("shallow");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_OUTCROP = antimonyFeature("outcrop");
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_SMALL = antimonyPlacement(ANTIMONY_SMALL);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_MEDIUM = antimonyPlacement(ANTIMONY_MEDIUM);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_LARGE = antimonyPlacement(ANTIMONY_LARGE);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_BURIED = antimonyPlacement(ANTIMONY_BURIED);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_SHALLOW = antimonyPlacement(ANTIMONY_SHALLOW);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_OUTCROP = antimonyPlacement(ANTIMONY_OUTCROP);
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES = ResourceKey.create(Registries.CONFIGURED_FEATURE, TREES_ID);
    public static final ResourceKey<ConfiguredFeature<?, ?>> GROWTH = ResourceKey.create(Registries.CONFIGURED_FEATURE, GROWTH_ID);
    public static final ResourceKey<PlacedFeature> PLACED_TREES = ResourceKey.create(Registries.PLACED_FEATURE, TREES_ID);
    public static final ResourceKey<PlacedFeature> PLACED_SWAMP_SOULWOOD =
            ResourceKey.create(Registries.PLACED_FEATURE, BlightedRealm.SWAMP_SOULWOOD.location());
    private static final ResourceKey<ConfiguredFeature<?, ?>> MARSH_SOULWOOD =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("marsh_soulwood"));
    public static final ResourceKey<PlacedFeature> PLACED_MARSH_SOULWOOD =
            ResourceKey.create(Registries.PLACED_FEATURE, MARSH_SOULWOOD.location());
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
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_MUSHROOMS =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("swamp_mushrooms"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_TREE = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("fallen_soulwood"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FAILED_RITE = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("failed_rite"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> ABANDONED_DIG = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("abandoned_dig"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> WELL_STATION = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("abandoned_well_station"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_OUTCROP = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_outcrop"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_CAVE_FORMATION = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_cave_formation"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_COLUMNS = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_columns"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SCARSTONE_CAVE_FLOOR = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("scarstone_cave_floor"));
    public static final ResourceKey<PlacedFeature> PLACED_DETAILS = ResourceKey.create(Registries.PLACED_FEATURE, id("blighted_details"));
    public static final ResourceKey<PlacedFeature> PLACED_SWAMP_MUSHROOMS =
            ResourceKey.create(Registries.PLACED_FEATURE, SWAMP_MUSHROOMS.location());
    public static final ResourceKey<PlacedFeature> PLACED_FALLEN_TREE = ResourceKey.create(Registries.PLACED_FEATURE, id("fallen_soulwood"));
    public static final ResourceKey<PlacedFeature> PLACED_FAILED_RITE = ResourceKey.create(Registries.PLACED_FEATURE, id("failed_rite"));
    public static final ResourceKey<PlacedFeature> PLACED_ABANDONED_DIG = ResourceKey.create(Registries.PLACED_FEATURE, id("abandoned_dig"));
    public static final ResourceKey<PlacedFeature> PLACED_WELL_STATION = ResourceKey.create(Registries.PLACED_FEATURE, id("abandoned_well_station"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_OUTCROP = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_outcrop"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_CAVE_FORMATION = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_cave_formation"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_COLUMNS = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_columns"));
    public static final ResourceKey<PlacedFeature> PLACED_SCARSTONE_CAVE_FLOOR = ResourceKey.create(Registries.PLACED_FEATURE, id("scarstone_cave_floor"));
    static final ResourceKey<ConfiguredFeature<?, ?>> WEATHERED_PILLAR = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("weathered_pillar"));
    static final ResourceKey<ConfiguredFeature<?, ?>> SALT_PILLAR = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("salt_pillar"));
    static final ResourceKey<ConfiguredFeature<?, ?>> MUSHROOM_ROCK = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("mushroom_rock"));
    public static final ResourceKey<PlacedFeature> PLACED_WEATHERED_PILLAR = ResourceKey.create(Registries.PLACED_FEATURE, WEATHERED_PILLAR.location());
    public static final ResourceKey<PlacedFeature> PLACED_SALT_PILLAR = ResourceKey.create(Registries.PLACED_FEATURE, SALT_PILLAR.location());
    public static final ResourceKey<PlacedFeature> PLACED_MUSHROOM_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, MUSHROOM_ROCK.location());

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
                        biomes.getOrThrow(BlightedRealm.SCARSTONE_CAVERNS), biomes.getOrThrow(BlightedRealm.SWAMP),
                        biomes.getOrThrow(BlightedRealm.MANGROVE_SWAMP), biomes.getOrThrow(BlightedRealm.DESERT),
                        biomes.getOrThrow(BlightedRealm.SALT_FLATS)),
                noNaturalSpawns, GenerationStep.Decoration.UNDERGROUND_STRUCTURES, TerrainAdjustment.NONE)));
    }

    private static void structureSets(BootstrapContext<StructureSet> context) {
        // 间距 64 / 间隔 24 / 线性散布，与 1.20.1 同参数同盐值：换数值会让已有世界的落点整体偏移。
        context.register(RELIQUARIES, new StructureSet(context.lookup(Registries.STRUCTURE).getOrThrow(RELIQUARY),
                new RandomSpreadStructurePlacement(64, 24, RandomSpreadType.LINEAR, 94781362)));
    }

    private static void features(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(TREES, new ConfiguredFeature<>(MalumFeatures.SOULWOOD_TREE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(BlightedRealm.SWAMP_SOULWOOD, new ConfiguredFeature<>(Feature.TREE, swampSoulwood(context)));
        context.register(MARSH_SOULWOOD, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(MalumBlocks.SOULWOOD_LOG.get()), new StraightTrunkPlacer(4, 2, 0),
                BlockStateProvider.simple(MalumBlocks.SOULWOOD_LEAVES.get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3), new TwoLayersFeatureSize(1, 0, 1)).build()));
        context.register(GROWTH, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                        .add(MalumBlocks.BLIGHTED_GROWTH.get().defaultBlockState(), 16)
                        .add(MalumBlocks.BLIGHTROOT.get().defaultBlockState(), 5)
                        .add(MalumBlocks.BLIGHTPEARL.get().defaultBlockState(), 3)))));
        context.register(DETAILS, new ConfiguredFeature<>(MaledictRealmFeatures.DETAILS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SWAMP_MUSHROOMS, new ConfiguredFeature<>(MaledictRealmFeatures.SWAMP_MUSHROOMS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FALLEN_TREE, new ConfiguredFeature<>(MaledictRealmFeatures.FALLEN_TREE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FAILED_RITE, new ConfiguredFeature<>(MaledictRealmFeatures.FAILED_RITE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ABANDONED_DIG, new ConfiguredFeature<>(MaledictRealmFeatures.ABANDONED_DIG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(WELL_STATION, new ConfiguredFeature<>(MaledictRealmFeatures.WELL_STATION.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_OUTCROP, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_OUTCROP.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_CAVE_FORMATION, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_CAVE_FORMATION.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_COLUMNS, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_COLUMNS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SCARSTONE_CAVE_FLOOR, new ConfiguredFeature<>(MaledictRealmFeatures.SCARSTONE_CAVE_FLOOR.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(WEATHERED_PILLAR, new ConfiguredFeature<>(MaledictRealmFeatures.WEATHERED_PILLAR.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SALT_PILLAR, new ConfiguredFeature<>(MaledictRealmFeatures.SALT_PILLAR.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(MUSHROOM_ROCK, new ConfiguredFeature<>(MaledictRealmFeatures.MUSHROOM_ROCK.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ANTIMONY_SMALL, antimonyVein(4, 0.5F));
        context.register(ANTIMONY_MEDIUM, antimonyVein(8, 0.5F));
        context.register(ANTIMONY_LARGE, antimonyVein(12, 0.7F));
        context.register(SILENT_VENT, new ConfiguredFeature<>(MaledictRealmFeatures.SILENT_VENT.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(MERCURIAL_POOL, new ConfiguredFeature<>(MaledictRealmFeatures.MERCURIAL_POOL.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SNOW_COVER, new ConfiguredFeature<>(MaledictRealmFeatures.SNOW_COVER.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ANTIMONY_BURIED, antimonyVein(8, 1.0F));
        context.register(ANTIMONY_SHALLOW, new ConfiguredFeature<>(MaledictRealmFeatures.ANTIMONY_SHALLOW.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ANTIMONY_OUTCROP, new ConfiguredFeature<>(MaledictRealmFeatures.ANTIMONY_OUTCROP.get(), NoneFeatureConfiguration.INSTANCE));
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

    private static TreeConfiguration swampSoulwood(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        var roots = BlockStateProvider.simple(MaledictBlocks.SOULWOOD_STILT_ROOTS.get());
        var rootPlacer = new MangroveRootPlacer(UniformInt.of(3, 4), roots, Optional.empty(),
                new MangroveRootPlacement(HolderSet.direct(BuiltInRegistries.BLOCK.wrapAsHolder(Blocks.WATER)), HolderSet.direct(),
                        roots, 5, 13, 0.2F));
        var trunk = new UpwardsBranchingTrunkPlacer(4, 1, 2, UniformInt.of(1, 3), 0.35F, UniformInt.of(0, 1),
                context.lookup(Registries.BLOCK).getOrThrow(BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH));
        return new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(MalumBlocks.SOULWOOD_LOG.get()),
                trunk, BlockStateProvider.simple(MalumBlocks.SOULWOOD_LEAVES.get()),
                new RandomSpreadFoliagePlacer(ConstantInt.of(3), ConstantInt.of(1), ConstantInt.of(2), 65),
                Optional.of(rootPlacer), new TwoLayersFeatureSize(2, 0, 2)).build();
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> antimonyFeature(String suffix) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_gloam_antimony_" + suffix));
    }

    private static ResourceKey<PlacedFeature> antimonyPlacement(ResourceKey<ConfiguredFeature<?, ?>> configured) {
        return ResourceKey.create(Registries.PLACED_FEATURE, configured.location());
    }

    private static ConfiguredFeature<?, ?> antimonyVein(int size, float exposedDiscard) {
        return new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(MalumBlocks.TAINTED_ROCK.get()),
                        MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(MalumBlocks.TWISTED_ROCK.get()),
                        MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get().defaultBlockState())), size, exposedDiscard));
    }

    private static void placements(BootstrapContext<PlacedFeature> context) {
        var features = context.lookup(Registries.CONFIGURED_FEATURE);
        context.register(PLACED_DETAILS, new PlacedFeature(features.getOrThrow(DETAILS), List.of(
                CountPlacement.of(3), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_SWAMP_MUSHROOMS, new PlacedFeature(features.getOrThrow(SWAMP_MUSHROOMS),
                List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG),
                        BiomeFilter.biome())));
        context.register(PLACED_FALLEN_TREE, new PlacedFeature(features.getOrThrow(FALLEN_TREE), List.of(
                RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_SNOW_COVER, new PlacedFeature(features.getOrThrow(SNOW_COVER), List.of(HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome())));
        context.register(PLACED_SILENT_VENT, new PlacedFeature(features.getOrThrow(SILENT_VENT),
                List.of(RarityFilter.onAverageOnceEvery(5), BiomeFilter.biome())));
        var pool = features.getOrThrow(MERCURIAL_POOL);
        context.register(SALT_POOL, new PlacedFeature(pool, poolPlacement(48)));
        context.register(BURIED_POOL, new PlacedFeature(pool, poolPlacement(128)));
        context.register(FROZEN_POOL, new PlacedFeature(pool, poolPlacement(96)));
        context.register(PLACED_FAILED_RITE, new PlacedFeature(features.getOrThrow(FAILED_RITE), List.of(
                RarityFilter.onAverageOnceEvery(32), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_ABANDONED_DIG, new PlacedFeature(features.getOrThrow(ABANDONED_DIG), List.of(
                RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(),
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
        context.register(PLACED_MARSH_SOULWOOD, new PlacedFeature(features.getOrThrow(MARSH_SOULWOOD), shoreTreePlacement(false)));
        context.register(PLACED_SWAMP_SOULWOOD, new PlacedFeature(features.getOrThrow(BlightedRealm.SWAMP_SOULWOOD), shoreTreePlacement(true)));
        context.register(PLACED_WEATHERED_PILLAR, new PlacedFeature(features.getOrThrow(WEATHERED_PILLAR), aridRockPlacement(20)));
        context.register(PLACED_SALT_PILLAR, new PlacedFeature(features.getOrThrow(SALT_PILLAR), aridRockPlacement(12)));
        context.register(PLACED_MUSHROOM_ROCK, new PlacedFeature(features.getOrThrow(MUSHROOM_ROCK), aridRockPlacement(36)));
        var diamondHeight = HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80));
        var mediumHeight = HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-4));
        context.register(PLACED_ANTIMONY_SMALL, new PlacedFeature(features.getOrThrow(ANTIMONY_SMALL),
                List.of(CountPlacement.of(7), InSquarePlacement.spread(), diamondHeight, BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_MEDIUM, new PlacedFeature(features.getOrThrow(ANTIMONY_MEDIUM),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), mediumHeight, BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_LARGE, new PlacedFeature(features.getOrThrow(ANTIMONY_LARGE),
                List.of(RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(), diamondHeight, BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_BURIED, new PlacedFeature(features.getOrThrow(ANTIMONY_BURIED),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(), diamondHeight, BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_SHALLOW, new PlacedFeature(features.getOrThrow(ANTIMONY_SHALLOW),
                List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_OUTCROP, new PlacedFeature(features.getOrThrow(ANTIMONY_OUTCROP), aridRockPlacement(24)));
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
        // Preserve vanilla 1.21 placement frequencies and replace gold and diamond ore in the realm only.
        var defaultOres = new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER));
        BiomeDefaultFeatures.addDefaultOres(defaultOres);
        var oreSteps = defaultOres.build().features();
        var placements = context.lookup(Registries.PLACED_FEATURE);
        var replacements = Map.of(OrePlacements.ORE_GOLD, PLACED_LEAD_ORE,
                OrePlacements.ORE_GOLD_LOWER, PLACED_LEAD_ORE_LOWER,
                OrePlacements.ORE_DIAMOND, PLACED_ANTIMONY_SMALL,
                OrePlacements.ORE_DIAMOND_MEDIUM, PLACED_ANTIMONY_MEDIUM,
                OrePlacements.ORE_DIAMOND_LARGE, PLACED_ANTIMONY_LARGE,
                OrePlacements.ORE_DIAMOND_BURIED, PLACED_ANTIMONY_BURIED);
        for (int step = 0; step < oreSteps.size(); step++) {
            for (var feature : oreSteps.get(step)) {
                var replacement = feature.unwrapKey().map(replacements::get).orElse(null);
                generation.addFeature(step, replacement == null ? feature : placements.getOrThrow(replacement));
            }
        }
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_LUMENFALL_BISMUTH_ORE_LARGE);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_LUMENFALL_BISMUTH_ORE_SMALL);
        return generation;
    }

    private static List<PlacementModifier> shoreTreePlacement(boolean mangrove) {
        var nearbyWater = new ArrayList<BlockPredicate>();
        var nearbyBank = new ArrayList<BlockPredicate>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int distance : new int[]{1, 2, 4}) {
                BlockPos offset = BlockPos.ZERO.relative(direction, distance);
                nearbyWater.add(BlockPredicate.matchesBlocks(offset.below(), Blocks.WATER));
                nearbyWater.add(BlockPredicate.matchesBlocks(offset.below(2), Blocks.WATER));
                if (distance == 4) continue;
                for (int rise = 0; rise <= 2; rise++) {
                    var bank = offset.above(rise);
                    nearbyBank.add(BlockPredicate.allOf(BlockPredicate.matchesBlocks(bank, Blocks.AIR),
                            BlockPredicate.matchesBlocks(bank.below(), Blocks.MUD)));
                }
            }
        }
        var dryShore = BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.anyOf(nearbyWater));
        var shore = mangrove ? BlockPredicate.anyOf(dryShore, BlockPredicate.allOf(
                BlockPredicate.matchesBlocks(Blocks.WATER), BlockPredicate.anyOf(nearbyBank))) : dryShore;
        return List.of(CountPlacement.of(2), InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(mangrove ? BlightedRealm.SHALLOW_WATER_DEPTH : 0),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome(),
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.matchesBlocks(BlockPos.ZERO.below(), Blocks.MUD), shore)));
    }

    private static void biomes(BootstrapContext<Biome> context) {
        context.register(BlightedRealm.WASTES, blightedSurfaceBiome(context, PLACED_TREES, false));
        context.register(BlightedRealm.SWAMP, blightedSurfaceBiome(context, PLACED_MARSH_SOULWOOD, true));
        context.register(BlightedRealm.MANGROVE_SWAMP, blightedSurfaceBiome(context, PLACED_SWAMP_SOULWOOD, true));
        context.register(BlightedRealm.DESERT, aridBiome(context, false));
        context.register(BlightedRealm.SNOWFIELDS, snowfields(context));
        context.register(BlightedRealm.SALT_FLATS, aridBiome(context, true));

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

    private static List<PlacementModifier> aridRockPlacement(int rarity) {
        return List.of(RarityFilter.onAverageOnceEvery(rarity), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome());
    }

    private static List<PlacementModifier> poolPlacement(int rarity) {
        return List.of(RarityFilter.onAverageOnceEvery(rarity), RandomOffsetPlacement.horizontal(ConstantInt.of(8)),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
    }

    private static Biome snowfields(BootstrapContext<Biome> context) {
        var generation = realmTerrain(context);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_FAILED_RITE);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_ABANDONED_DIG);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_SILENT_VENT);
        generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, FROZEN_POOL);
        generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PLACED_SNOW_COVER);
        var mobs = new MobSpawnSettings.Builder();
        addRealmSpawns(mobs, false, false, false, true);
        return realmBiome(generation, mobs, false, 0.0F, 0.5F);
    }

    private static Biome aridBiome(BootstrapContext<Biome> context, boolean saltFlats) {
        var generation = realmTerrain(context);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_FAILED_RITE);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_ABANDONED_DIG);
        if (saltFlats) {
            generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, PLACED_SALT_PILLAR);
        } else {
            generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, PLACED_WEATHERED_PILLAR);
            generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, PLACED_MUSHROOM_ROCK);
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_FALLEN_TREE);
            generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_ANTIMONY_SHALLOW);
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_ANTIMONY_OUTCROP);
        }
        var mobs = new MobSpawnSettings.Builder();
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_SILENT_VENT);
        if (saltFlats) generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, SALT_POOL);
        addRealmSpawns(mobs, !saltFlats, saltFlats, false, false);
        return realmBiome(generation, mobs, false, 2.0F, 0.0F);
    }

    private static Biome blightedSurfaceBiome(BootstrapContext<Biome> context, ResourceKey<PlacedFeature> trees,
                                              boolean swamp) {
        var generation = realmTerrain(context);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_FAILED_RITE);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_ABANDONED_DIG);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_WELL_STATION);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, trees);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_FALLEN_TREE);
        if (swamp) generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_SWAMP_MUSHROOMS);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_DETAILS);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_GROWTH);
        var mobs = new MobSpawnSettings.Builder();
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_SILENT_VENT);
        if (!swamp) generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BURIED_POOL);
        addRealmSpawns(mobs, false, false, swamp, false);
        return realmBiome(generation, mobs, swamp, swamp ? (trees.equals(PLACED_SWAMP_SOULWOOD) ? 0.95F : 0.8F) : 0.7F,
                swamp ? 0.9F : 0.0F);
    }

    private static void addRealmSpawns(MobSpawnSettings.Builder mobs, boolean desert, boolean saltFlats, boolean swamp, boolean snowy) {
        // commonSpawns and plainsSpawns would reintroduce zombies, skeletons and spiders.
        BiomeDefaultFeatures.caveSpawns(mobs);
        if (!desert && !saltFlats && !snowy) {
            BiomeDefaultFeatures.farmAnimals(mobs);
            mobs.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.HORSE, 5, 2, 6));
            mobs.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.DONKEY, 1, 1, 3));
            mobs.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(MaledictEntities.RAVEN.get(), 12, 2, 4));
        }
        mobs.addSpawn(MobCategory.WATER_CREATURE, new MobSpawnSettings.SpawnerData(EntityType.SQUID, 3, 1, 4));
        mobs.addSpawn(MobCategory.WATER_AMBIENT, new MobSpawnSettings.SpawnerData(EntityType.COD, 10, 3, 6));
        mobs.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.CREEPER, desert ? 30 : 20, 1, 2));
        mobs.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.ENDERMAN, saltFlats ? 18 : 8, 1, 2));
        mobs.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.ZOMBIE_VILLAGER, 5, 1, 1));
        if (swamp) {
            mobs.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.SLIME, 18, 1, 2));
            mobs.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.WITCH, 8, 1, 1));
            mobs.addSpawn(MobCategory.MONSTER, new MobSpawnSettings.SpawnerData(EntityType.DROWNED, 12, 1, 2));
        }
    }

    private static Biome realmBiome(BiomeGenerationSettings.Builder generation, MobSpawnSettings.Builder mobs) {
        return realmBiome(generation, mobs, false, 0.7F, 0.0F);
    }

    private static Biome realmBiome(BiomeGenerationSettings.Builder generation, MobSpawnSettings.Builder mobs,
                                    boolean swamp, float temperature, float downfall) {
        return new Biome.BiomeBuilder()
                .hasPrecipitation(temperature == 0.0F).temperature(temperature).downfall(downfall)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .skyColor(0x16121E).fogColor(swamp ? 0x514658 : 0x54415E)
                        .waterColor(swamp ? 0x4B4054 : 0x30243E).waterFogColor(swamp ? 0x312739 : 0x241B30)
                        .grassColorOverride(swamp ? 0x514451 : 0x584467)
                        .foliageColorOverride(swamp ? 0x443747 : 0x42334F).build())
                .mobSpawnSettings(mobs.build()).generationSettings(generation.build()).build();
    }

    private static void noise(BootstrapContext<NoiseGeneratorSettings> context) {
        var vanilla = NoiseGeneratorSettings.overworld(context, false, false);
        var earth = SurfaceRules.state(MalumBlocks.BLIGHTED_EARTH.get().defaultBlockState());
        var soil = SurfaceRules.state(MalumBlocks.BLIGHTED_EARTH.get().defaultBlockState());
        var rock = SurfaceRules.state(MalumBlocks.TAINTED_ROCK.get().defaultBlockState());
        var deepRock = SurfaceRules.state(MalumBlocks.TWISTED_ROCK.get().defaultBlockState());
        var scarstone = SurfaceRules.state(MalumBlocks.SCARSTONE.get().defaultBlockState());
        var swamp = SurfaceRules.isBiome(BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP);
        var mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());
        var swampChannels = SurfaceRules.ifTrue(swamp, swampChannels(vanilla));
        var swampMud = SurfaceRules.ifTrue(swamp, SurfaceRules.ifTrue(
                SurfaceRules.yBlockCheck(VerticalAnchor.absolute(vanilla.seaLevel() - 4), 0), mud));
        var surface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(),
                        VerticalAnchor.aboveBottom(5)), SurfaceRules.state(Blocks.BEDROCK.defaultBlockState())),
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.isBiome(BlightedRealm.SCARSTONE_PEAKS),
                                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, scarstone)),
                        swampChannels,
                        aridSurface(rock),
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.steep(), rock),
                                swampMud,
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.7D, -0.3D), rock), earth)),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(swampMud, soil)))),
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

    private static SurfaceRules.RuleSource aridSurface(SurfaceRules.RuleSource rock) {
        var sand = SurfaceRules.state(MaledictBlocks.BLIGHTED_SAND.get().defaultBlockState());
        var sandstone = SurfaceRules.state(MaledictBlocks.BLIGHTED_SANDSTONE.get().defaultBlockState());
        var crackedSoil = SurfaceRules.state(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get().defaultBlockState());
        var salt = SurfaceRules.state(MaledictBlocks.PALE_SALT_CRUST.get().defaultBlockState());
        // Vanilla's sand/ceiling rule keeps the loose layer supported over overhangs.
        var supportedSand = SurfaceRules.sequence(SurfaceRules.ifTrue(SurfaceRules.ON_CEILING, sandstone), sand);
        var desert = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.steep(), rock),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.42D, 0.56D), salt),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.75D, -0.48D), crackedSoil),
                        supportedSand)),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.steep(), sandstone), supportedSand)),
                SurfaceRules.ifTrue(SurfaceRules.DEEP_UNDER_FLOOR, sandstone));
        var saltFlats = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.steep(), rock),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.68D, -0.39D), crackedSoil),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, 0.63D), supportedSand), salt)),
                SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, crackedSoil));
        return SurfaceRules.ifTrue(SurfaceRules.waterStartCheck(0, 0), SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.isBiome(BlightedRealm.DESERT), desert),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(BlightedRealm.SALT_FLATS), saltFlats)));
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

    private static SurfaceRules.RuleSource swampChannels(NoiseGeneratorSettings vanilla) {
        int seaLevel = vanilla.seaLevel();
        // yStartCheck sees the original top plus one, even after higher blocks in the column are replaced.
        var lowBank = SurfaceRules.not(SurfaceRules.yStartCheck(VerticalAnchor.absolute(seaLevel + 3), 0));
        var channelProfile = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(seaLevel), 0),
                        SurfaceRules.state(Blocks.AIR.defaultBlockState())),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(seaLevel - BlightedRealm.SHALLOW_WATER_DEPTH), 0),
                        SurfaceRules.state(vanilla.defaultFluid())));
        return SurfaceRules.ifTrue(lowBank, SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.steep()),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SWAMP, -0.25D), channelProfile)));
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
        var swamp = biomes.getOrThrow(BlightedRealm.SWAMP);
        var mangrove = biomes.getOrThrow(BlightedRealm.MANGROVE_SWAMP);
        var desert = biomes.getOrThrow(BlightedRealm.DESERT);
        var snowfields = biomes.getOrThrow(BlightedRealm.SNOWFIELDS);
        var saltFlats = biomes.getOrThrow(BlightedRealm.SALT_FLATS);
        var all = Climate.Parameter.span(-2.0F, 2.0F);
        var surface = Climate.Parameter.span(-2.0F, 0.0F);
        var caveDepth = Climate.Parameter.span(DRIPSTONE_MIN_DEPTH, DRIPSTONE_MAX_DEPTH);
        var ridgeInland = Climate.Parameter.span(RIDGE_INLAND_START, 2.0F);
        var lowErosion = Climate.Parameter.span(-2.0F, RIDGE_EROSION_LIMIT);
        var negativeRidge = Climate.Parameter.span(-RIDGE_END, -RIDGE_START);
        var positiveRidge = Climate.Parameter.span(RIDGE_START, RIDGE_END);
        var inland = Climate.Parameter.span(-0.11F, 2.0F);
        var coast = Climate.Parameter.span(-2.0F, -0.11F);
        var nonMountain = Climate.Parameter.span(RIDGE_EROSION_LIMIT, 2.0F);
        var rolling = Climate.Parameter.span(RIDGE_EROSION_LIMIT, 0.55F);
        var flat = Climate.Parameter.span(0.55F, 2.0F);
        var aridRolling = Climate.Parameter.span(RIDGE_EROSION_LIMIT, 0.05F);
        var aridFlat = Climate.Parameter.span(0.05F, 2.0F);
        var lowerRidges = Climate.Parameter.span(-2.0F, -0.4F);
        var upperRidges = Climate.Parameter.span(0.4F, 2.0F);
        var low = Climate.Parameter.span(-0.4F, 0.4F);
        var cold = Climate.Parameter.span(-2.0F, -0.45F);
        var aboveCold = Climate.Parameter.span(-0.45F, 2.0F);
        var mild = Climate.Parameter.span(-0.45F, 0.2F);
        var warm = Climate.Parameter.span(0.2F, 2.0F);
        var dry = Climate.Parameter.span(-2.0F, -0.35F);
        var veryDry = Climate.Parameter.span(-2.0F, -0.4F);
        var desertHumidity = Climate.Parameter.span(-0.4F, -0.35F);
        var ordinaryHumidity = Climate.Parameter.span(-0.35F, -0.1F);
        var wet = Climate.Parameter.span(-0.1F, 2.0F);
        // Keep the 1.21 Scarstone peaks at low erosion and caverns in their underground depth range.
        // The arid and swamp bands partition the remaining inland surface without overlapping interiors.
        var climate = new Climate.ParameterList<>(List.of(
                Pair.of(Climate.parameters(cold, all, inland, all, surface, all, 0), snowfields),
                Pair.of(Climate.parameters(aboveCold, all, ridgeInland, lowErosion, surface, negativeRidge, 0), peaks),
                Pair.of(Climate.parameters(aboveCold, all, ridgeInland, lowErosion, surface, positiveRidge, 0), peaks),
                climate(wastes, coast, all, surface, all),
                Pair.of(Climate.parameters(aboveCold, all, Climate.Parameter.span(-0.11F, RIDGE_INLAND_START), lowErosion, surface, all, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, all, ridgeInland, lowErosion, surface, Climate.Parameter.span(-2.0F, -RIDGE_END), 0), wastes),
                Pair.of(Climate.parameters(aboveCold, all, ridgeInland, lowErosion, surface, low, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, all, ridgeInland, lowErosion, surface, Climate.Parameter.span(RIDGE_END, 2.0F), 0), wastes),
                Pair.of(Climate.parameters(mild, dry, inland, nonMountain, surface, all, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, ordinaryHumidity, inland, nonMountain, surface, all, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, wet, inland, rolling, surface, all, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, wet, inland, flat, surface, lowerRidges, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, wet, inland, flat, surface, upperRidges, 0), wastes),
                Pair.of(Climate.parameters(mild, wet, inland, flat, surface, low, 0), swamp),
                Pair.of(Climate.parameters(warm, wet, inland, flat, surface, low, 0), mangrove),
                Pair.of(Climate.parameters(warm, dry, inland, aridRolling, surface, all, 0), desert),
                Pair.of(Climate.parameters(warm, dry, inland, aridFlat, surface, lowerRidges, 0), desert),
                Pair.of(Climate.parameters(warm, dry, inland, aridFlat, surface, upperRidges, 0), desert),
                Pair.of(Climate.parameters(warm, desertHumidity, inland, aridFlat, surface, low, 0), desert),
                Pair.of(Climate.parameters(warm, veryDry, inland, aridFlat, surface, low, 0), saltFlats),
                climate(caverns, Climate.Parameter.span(DRIPSTONE_INLAND_START, 2.0F), all, caveDepth, all),
                climate(wastes, Climate.Parameter.span(-2.0F, DRIPSTONE_INLAND_START), all, caveDepth, all),
                climate(wastes, all, all, Climate.Parameter.point(1.0F), all)));
        context.register(BlightedRealm.STEM, new LevelStem(context.lookup(Registries.DIMENSION_TYPE).getOrThrow(BlightedRealm.TYPE),
                new NoiseBasedChunkGenerator(MultiNoiseBiomeSource.createFromList(climate),
                        context.lookup(Registries.NOISE_SETTINGS).getOrThrow(BlightedRealm.NOISE))));
    }

    private static Pair<Climate.ParameterPoint, Holder<Biome>> climate(Holder<Biome> biome, Climate.Parameter continentalness,
            Climate.Parameter erosion, Climate.Parameter depth, Climate.Parameter weirdness) {
        var all = Climate.Parameter.span(-2.0F, 2.0F);
        return Pair.of(Climate.parameters(all, all, continentalness, erosion, depth, weirdness, 0.0F), biome);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Maledict.MODID, path);
    }
}
