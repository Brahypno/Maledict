package org.brahypno.maledict.data;

import com.sammy.malum.registry.common.block.BlockRegistry;
import com.sammy.malum.registry.common.worldgen.FeatureRegistry;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.CavePlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.RandomSpreadFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.UpwardsBranchingTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictRealmFeatures;
import org.brahypno.maledict.common.realm.reliquary.InvertedReliquaryStructure;
import org.brahypno.maledict.common.realm.court.SunkenCourtStructure;
import org.brahypno.maledict.common.realm.well.FrozenWellStructure;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureSpawnOverride;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.EnumMap;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public final class MaledictWorldgen extends DatapackBuiltinEntriesProvider {
    public static final ResourceKey<Structure> FROZEN_WELL = ResourceKey.create(Registries.STRUCTURE, id("frozen_well"));
    public static final ResourceKey<StructureSet> FROZEN_WELLS = ResourceKey.create(Registries.STRUCTURE_SET, id("frozen_wells"));
    public static final ResourceKey<Structure> COURT = SunkenCourtStructure.KEY;
    public static final ResourceKey<StructureSet> COURTS = ResourceKey.create(Registries.STRUCTURE_SET, id("sunken_courts"));
    public static final ResourceKey<Structure> RELIQUARY = ResourceKey.create(Registries.STRUCTURE, id("inverted_reliquary"));
    public static final ResourceKey<StructureSet> RELIQUARIES = ResourceKey.create(Registries.STRUCTURE_SET, id("inverted_reliquaries"));
    private static final ResourceLocation TREES_ID = id("blighted_soulwood");
    private static final ResourceLocation GROWTH_ID = id("blighted_growth");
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
    private static final ResourceKey<ConfiguredFeature<?, ?>> TERMINAL_CINNABAR = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_terminal_cinnabar"));
    private static final ResourceKey<PlacedFeature> PLACED_TERMINAL_CINNABAR = orePlacement(TERMINAL_CINNABAR);
    private static final ResourceKey<PlacedFeature> PLACED_TERMINAL_CINNABAR_LOWER =
            ResourceKey.create(Registries.PLACED_FEATURE, id("ore_terminal_cinnabar_lower"));
    private static final ResourceKey<ConfiguredFeature<?, ?>> BLINDSKY = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_blindsky"));
    private static final ResourceKey<ConfiguredFeature<?, ?>> BLINDSKY_BURIED = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_blindsky_buried"));
    private static final ResourceKey<PlacedFeature> PLACED_BLINDSKY = orePlacement(BLINDSKY);
    private static final ResourceKey<PlacedFeature> PLACED_BLINDSKY_BURIED = orePlacement(BLINDSKY_BURIED);
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_SMALL = antimonyFeature("small");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_LARGE = antimonyFeature("large");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_BURIED = antimonyFeature("buried");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_SHALLOW = antimonyFeature("shallow");
    private static final ResourceKey<ConfiguredFeature<?, ?>> ANTIMONY_OUTCROP = antimonyFeature("outcrop");
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_SMALL = orePlacement(ANTIMONY_SMALL);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_LARGE = orePlacement(ANTIMONY_LARGE);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_BURIED = orePlacement(ANTIMONY_BURIED);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_SHALLOW = orePlacement(ANTIMONY_SHALLOW);
    private static final ResourceKey<PlacedFeature> PLACED_ANTIMONY_OUTCROP = orePlacement(ANTIMONY_OUTCROP);

    public static final ResourceKey<ConfiguredFeature<?, ?>> FLESH_COPPER_ORE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_flesh_copper"));
    public static final ResourceKey<PlacedFeature> PLACED_FLESH_COPPER_ORE =
            ResourceKey.create(Registries.PLACED_FEATURE, id("ore_flesh_copper"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> LEAD_ORE = ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_malignant_lead"));
    public static final ResourceKey<PlacedFeature> PLACED_LEAD_ORE = ResourceKey.create(Registries.PLACED_FEATURE, id("ore_malignant_lead"));
    public static final ResourceKey<PlacedFeature> PLACED_LEAD_ORE_LOWER = ResourceKey.create(Registries.PLACED_FEATURE, id("ore_malignant_lead_lower"));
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
    public static final ResourceKey<PlacedFeature> PLACED_DETAILS = ResourceKey.create(Registries.PLACED_FEATURE, id("blighted_details"));
    public static final ResourceKey<PlacedFeature> PLACED_SWAMP_MUSHROOMS =
            ResourceKey.create(Registries.PLACED_FEATURE, SWAMP_MUSHROOMS.location());
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTAL_GROVE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("crystal_grove"));
    public static final ResourceKey<PlacedFeature> PLACED_CRYSTAL_GROVE =
            ResourceKey.create(Registries.PLACED_FEATURE, CRYSTAL_GROVE.location());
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
    public static final ResourceKey<PlacedFeature> PLACED_FALLEN_TREE = ResourceKey.create(Registries.PLACED_FEATURE, id("fallen_soulwood"));
    public static final ResourceKey<PlacedFeature> PLACED_FAILED_RITE = ResourceKey.create(Registries.PLACED_FEATURE, id("failed_rite"));
    public static final ResourceKey<PlacedFeature> PLACED_ABANDONED_DIG = ResourceKey.create(Registries.PLACED_FEATURE, id("abandoned_dig"));
    public static final ResourceKey<PlacedFeature> PLACED_WELL_STATION = ResourceKey.create(Registries.PLACED_FEATURE, id("abandoned_well_station"));

    private static final ResourceKey<ConfiguredFeature<?, ?>> WEATHERED_PILLAR =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("weathered_pillar"));
    private static final ResourceKey<ConfiguredFeature<?, ?>> SALT_PILLAR =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("salt_pillar"));
    private static final ResourceKey<PlacedFeature> PLACED_WEATHERED_PILLAR =
            ResourceKey.create(Registries.PLACED_FEATURE, WEATHERED_PILLAR.location());
    private static final ResourceKey<PlacedFeature> PLACED_SALT_PILLAR =
            ResourceKey.create(Registries.PLACED_FEATURE, SALT_PILLAR.location());

    private static final ResourceKey<ConfiguredFeature<?, ?>> MUSHROOM_ROCK =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, id("mushroom_rock"));
    private static final ResourceKey<PlacedFeature> PLACED_MUSHROOM_ROCK =
            ResourceKey.create(Registries.PLACED_FEATURE, MUSHROOM_ROCK.location());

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

    private static void structures(BootstapContext<Structure> context) {
        var biomes = context.lookup(Registries.BIOME);
        Map<MobCategory, StructureSpawnOverride> noNaturalSpawns = new EnumMap<>(MobCategory.class);
        for (MobCategory category : MobCategory.values()) {
            if (category != MobCategory.MISC) {
                noNaturalSpawns.put(category, new StructureSpawnOverride(
                        StructureSpawnOverride.BoundingBoxType.STRUCTURE, WeightedRandomList.create()));
            }
        }
        context.register(RELIQUARY, new InvertedReliquaryStructure(new Structure.StructureSettings(
                HolderSet.direct(biomes.getOrThrow(BlightedRealm.WASTES), biomes.getOrThrow(BlightedRealm.SWAMP),
                        biomes.getOrThrow(BlightedRealm.MANGROVE_SWAMP), biomes.getOrThrow(BlightedRealm.DESERT),
                        biomes.getOrThrow(BlightedRealm.SALT_FLATS)),
                noNaturalSpawns, GenerationStep.Decoration.UNDERGROUND_STRUCTURES, TerrainAdjustment.NONE)));
        var guards = WeightedRandomList.create(
                new SpawnerData(MaledictEntities.HOLLOW_CROWNED.get(), 1, 1, 1),
                new SpawnerData(MaledictEntities.KEEPER.get(), 2, 1, 1),
                new SpawnerData(MaledictEntities.PRIEST.get(), 2, 1, 1),
                new SpawnerData(MaledictEntities.REMNANT.get(), 4, 1, 1));
        // Place before the surface features so their footprint checks can avoid the hut.
        context.register(FROZEN_WELL, new FrozenWellStructure(new Structure.StructureSettings(
                HolderSet.direct(biomes.getOrThrow(BlightedRealm.SNOWFIELDS)), Map.of(),
                GenerationStep.Decoration.SURFACE_STRUCTURES, TerrainAdjustment.NONE)));
        context.register(COURT, new SunkenCourtStructure(new Structure.StructureSettings(
                HolderSet.direct(biomes.getOrThrow(BlightedRealm.SALT_FLATS)),
                Map.of(MobCategory.MONSTER, new StructureSpawnOverride(
                        StructureSpawnOverride.BoundingBoxType.STRUCTURE, guards)),
                GenerationStep.Decoration.TOP_LAYER_MODIFICATION, TerrainAdjustment.NONE)));
    }

    private static void structureSets(BootstapContext<StructureSet> context) {
        context.register(FROZEN_WELLS, new StructureSet(context.lookup(Registries.STRUCTURE).getOrThrow(FROZEN_WELL),
                new RandomSpreadStructurePlacement(24, 12, RandomSpreadType.LINEAR, 68421539)));
        context.register(COURTS, new StructureSet(context.lookup(Registries.STRUCTURE).getOrThrow(COURT),
                new RandomSpreadStructurePlacement(12, 8, RandomSpreadType.LINEAR, 37109843)));
        context.register(RELIQUARIES, new StructureSet(context.lookup(Registries.STRUCTURE).getOrThrow(RELIQUARY),
                new RandomSpreadStructurePlacement(64, 24, RandomSpreadType.LINEAR, 94781362)));
    }

    private static void features(BootstapContext<ConfiguredFeature<?, ?>> context) {
        context.register(CRYSTAL_GROVE, new ConfiguredFeature<>(MaledictRealmFeatures.CRYSTAL_GROVE.get(),
                NoneFeatureConfiguration.INSTANCE));
        context.register(SILENT_VENT, new ConfiguredFeature<>(MaledictRealmFeatures.SILENT_VENT.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(MERCURIAL_POOL, new ConfiguredFeature<>(MaledictRealmFeatures.MERCURIAL_POOL.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SNOW_COVER, new ConfiguredFeature<>(MaledictRealmFeatures.SNOW_COVER.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(TREES, new ConfiguredFeature<>(FeatureRegistry.SOULWOOD_TREE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(BlightedRealm.SWAMP_SOULWOOD, new ConfiguredFeature<>(Feature.TREE, swampSoulwood(context)));
        context.register(MARSH_SOULWOOD, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(BlockRegistry.SOULWOOD_LOG.get()), new StraightTrunkPlacer(4, 2, 0),
                BlockStateProvider.simple(BlockRegistry.SOULWOOD_LEAVES.get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3), new TwoLayersFeatureSize(1, 0, 1)).build()));
        context.register(GROWTH, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(BlockRegistry.BLIGHTED_GROWTH.get()))));
        context.register(DETAILS, new ConfiguredFeature<>(MaledictRealmFeatures.DETAILS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(SWAMP_MUSHROOMS, new ConfiguredFeature<>(MaledictRealmFeatures.SWAMP_MUSHROOMS.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FALLEN_TREE, new ConfiguredFeature<>(MaledictRealmFeatures.FALLEN_TREE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FAILED_RITE, new ConfiguredFeature<>(MaledictRealmFeatures.FAILED_RITE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ABANDONED_DIG, new ConfiguredFeature<>(MaledictRealmFeatures.ABANDONED_DIG.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(WELL_STATION, new ConfiguredFeature<>(MaledictRealmFeatures.WELL_STATION.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(WEATHERED_PILLAR, new ConfiguredFeature<>(MaledictRealmFeatures.WEATHERED_PILLAR.get(),
                NoneFeatureConfiguration.INSTANCE));
        context.register(SALT_PILLAR, new ConfiguredFeature<>(MaledictRealmFeatures.SALT_PILLAR.get(),
                NoneFeatureConfiguration.INSTANCE));
        context.register(MUSHROOM_ROCK, new ConfiguredFeature<>(MaledictRealmFeatures.MUSHROOM_ROCK.get(),
                NoneFeatureConfiguration.INSTANCE));
        // Forge 1.20.1 diamond configured features, with the two Blighted Realm hosts.
        var cinnabar = List.of(
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TAINTED_ROCK.get()),
                        MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TWISTED_ROCK.get()),
                        MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get().defaultBlockState()));
        context.register(TERMINAL_CINNABAR, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(cinnabar, 8)));
        var blindsky = List.of(
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TAINTED_ROCK.get()),
                        MaledictBlocks.TAINTED_BLINDSKY_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TWISTED_ROCK.get()),
                        MaledictBlocks.TWISTED_BLINDSKY_ORE.get().defaultBlockState()));
        context.register(BLINDSKY, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(blindsky, 7)));
        context.register(BLINDSKY_BURIED, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(blindsky, 7, 1.0F)));
        context.register(ANTIMONY_SMALL, antimonyVein(4, 0.5F));
        context.register(ANTIMONY_LARGE, antimonyVein(12, 0.7F));
        context.register(ANTIMONY_BURIED, antimonyVein(8, 1.0F));
        context.register(ANTIMONY_SHALLOW, new ConfiguredFeature<>(MaledictRealmFeatures.ANTIMONY_SHALLOW.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ANTIMONY_OUTCROP, new ConfiguredFeature<>(MaledictRealmFeatures.ANTIMONY_OUTCROP.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(FLESH_COPPER_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TAINTED_ROCK.get()),
                        MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TWISTED_ROCK.get()),
                        MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get().defaultBlockState())), 10)));
        // Match vanilla ORE_GOLD_BURIED; registry holders cannot be dereferenced during this bootstrap.
        context.register(LEAD_ORE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TAINTED_ROCK.get()),
                        MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TWISTED_ROCK.get()),
                        MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get().defaultBlockState())),
                9, 0.5F)));
        // Ancient debris is a scattered vein that discards every air-exposed block; copy both vein sizes.
        context.register(LUMENFALL_BISMUTH_ORE_LARGE, new ConfiguredFeature<>(Feature.SCATTERED_ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TWISTED_ROCK.get()),
                        MaledictBlocks.LUMENFALL_BISMUTH_ORE.get().defaultBlockState())),
                3, 1.0F)));
        context.register(LUMENFALL_BISMUTH_ORE_SMALL, new ConfiguredFeature<>(Feature.SCATTERED_ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TWISTED_ROCK.get()),
                        MaledictBlocks.LUMENFALL_BISMUTH_ORE.get().defaultBlockState())),
                2, 1.0F)));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> antimonyFeature(String suffix) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, id("ore_gloam_antimony_" + suffix));
    }

    private static ResourceKey<PlacedFeature> orePlacement(ResourceKey<ConfiguredFeature<?, ?>> source) {
        return ResourceKey.create(Registries.PLACED_FEATURE, source.location());
    }

    private static ConfiguredFeature<?, ?> antimonyVein(int size, float exposedDiscard) {
        return new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TAINTED_ROCK.get()),
                        MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get().defaultBlockState()),
                OreConfiguration.target(new BlockMatchTest(BlockRegistry.TWISTED_ROCK.get()),
                        MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get().defaultBlockState())), size, exposedDiscard));
    }

    private static TreeConfiguration swampSoulwood(BootstapContext<ConfiguredFeature<?, ?>> context) {
        var roots = BlockStateProvider.simple(MaledictBlocks.SOULWOOD_STILT_ROOTS.get());
        var rootPlacer = new MangroveRootPlacer(UniformInt.of(3, 4), roots, Optional.empty(),
                new MangroveRootPlacement(HolderSet.direct(Blocks.WATER.builtInRegistryHolder()), HolderSet.direct(),
                        roots, 5, 13, 0.2F));
        var trunk = new UpwardsBranchingTrunkPlacer(4, 1, 2, UniformInt.of(1, 3), 0.35F, UniformInt.of(0, 1),
                context.lookup(Registries.BLOCK).getOrThrow(BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH));
        return new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(BlockRegistry.SOULWOOD_LOG.get()),
                trunk, BlockStateProvider.simple(BlockRegistry.SOULWOOD_LEAVES.get()),
                new RandomSpreadFoliagePlacer(ConstantInt.of(3), ConstantInt.of(1), ConstantInt.of(2), 65),
                Optional.of(rootPlacer), new TwoLayersFeatureSize(2, 0, 2)).build();
    }

    private static void placements(BootstapContext<PlacedFeature> context) {
        var features = context.lookup(Registries.CONFIGURED_FEATURE);
        // The feature visits the entire chunk and checks the biome at each surface column.
        context.register(PLACED_SNOW_COVER, new PlacedFeature(features.getOrThrow(SNOW_COVER), List.of()));
        context.register(PLACED_DETAILS, new PlacedFeature(features.getOrThrow(DETAILS), List.of(
                CountPlacement.of(3), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_SWAMP_MUSHROOMS, new PlacedFeature(features.getOrThrow(SWAMP_MUSHROOMS),
                List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG),
                        BiomeFilter.biome())));
        context.register(PLACED_FALLEN_TREE, new PlacedFeature(features.getOrThrow(FALLEN_TREE), List.of(
                RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_FAILED_RITE, new PlacedFeature(features.getOrThrow(FAILED_RITE), List.of(
                RarityFilter.onAverageOnceEvery(32), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_ABANDONED_DIG, new PlacedFeature(features.getOrThrow(ABANDONED_DIG), List.of(
                RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_WELL_STATION, new PlacedFeature(features.getOrThrow(WELL_STATION), List.of(
                RarityFilter.onAverageOnceEvery(64), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome())));
        context.register(PLACED_WEATHERED_PILLAR, new PlacedFeature(features.getOrThrow(WEATHERED_PILLAR), aridRockPlacement(20)));
        context.register(PLACED_CRYSTAL_GROVE, new PlacedFeature(features.getOrThrow(CRYSTAL_GROVE),
                List.of(RarityFilter.onAverageOnceEvery(8), BiomeFilter.biome())));
        context.register(PLACED_SILENT_VENT, new PlacedFeature(features.getOrThrow(SILENT_VENT),
                List.of(RarityFilter.onAverageOnceEvery(5), BiomeFilter.biome())));
        var pool = features.getOrThrow(MERCURIAL_POOL);
        context.register(SALT_POOL, new PlacedFeature(pool, poolPlacement(48)));
        context.register(BURIED_POOL, new PlacedFeature(pool, poolPlacement(128)));
        context.register(FROZEN_POOL, new PlacedFeature(pool, poolPlacement(96)));
        context.register(PLACED_SALT_PILLAR, new PlacedFeature(features.getOrThrow(SALT_PILLAR), aridRockPlacement(12)));
        context.register(PLACED_MUSHROOM_ROCK, new PlacedFeature(features.getOrThrow(MUSHROOM_ROCK), aridRockPlacement(36)));
        // Broad noise patches provide woods and open ground in the wastes.
        context.register(PLACED_TREES, new PlacedFeature(features.getOrThrow(TREES), List.of(
                NoiseThresholdCountPlacement.of(-0.2D, 0, 2), RarityFilter.onAverageOnceEvery(2),
                InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                BiomeFilter.biome())));
        context.register(PLACED_MARSH_SOULWOOD, new PlacedFeature(features.getOrThrow(MARSH_SOULWOOD), shoreTreePlacement(false)));
        context.register(PLACED_SWAMP_SOULWOOD, new PlacedFeature(features.getOrThrow(BlightedRealm.SWAMP_SOULWOOD), shoreTreePlacement(true)));
        context.register(PLACED_GROWTH, new PlacedFeature(features.getOrThrow(GROWTH), List.of(
                CountPlacement.of(24), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome())));
        context.register(PLACED_TERMINAL_CINNABAR, new PlacedFeature(features.getOrThrow(TERMINAL_CINNABAR),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(15)), BiomeFilter.biome())));
        context.register(PLACED_TERMINAL_CINNABAR_LOWER, new PlacedFeature(features.getOrThrow(TERMINAL_CINNABAR),
                List.of(CountPlacement.of(8), InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-32), VerticalAnchor.aboveBottom(32)),
                        BiomeFilter.biome())));
        context.register(PLACED_BLINDSKY, new PlacedFeature(features.getOrThrow(BLINDSKY),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(32)), BiomeFilter.biome())));
        context.register(PLACED_BLINDSKY_BURIED, new PlacedFeature(features.getOrThrow(BLINDSKY_BURIED),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.bottom(), VerticalAnchor.absolute(64)), BiomeFilter.biome())));
        var diamondHeight = HeightRangePlacement.triangle(VerticalAnchor.aboveBottom(-80), VerticalAnchor.aboveBottom(80));
        context.register(PLACED_ANTIMONY_SMALL, new PlacedFeature(features.getOrThrow(ANTIMONY_SMALL),
                List.of(CountPlacement.of(7), InSquarePlacement.spread(), diamondHeight, BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_LARGE, new PlacedFeature(features.getOrThrow(ANTIMONY_LARGE),
                List.of(RarityFilter.onAverageOnceEvery(9), InSquarePlacement.spread(), diamondHeight, BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_BURIED, new PlacedFeature(features.getOrThrow(ANTIMONY_BURIED),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(), diamondHeight, BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_SHALLOW, new PlacedFeature(features.getOrThrow(ANTIMONY_SHALLOW),
                List.of(InSquarePlacement.spread(), HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome())));
        context.register(PLACED_ANTIMONY_OUTCROP, new PlacedFeature(features.getOrThrow(ANTIMONY_OUTCROP), aridRockPlacement(24)));
        context.register(PLACED_FLESH_COPPER_ORE, new PlacedFeature(features.getOrThrow(FLESH_COPPER_ORE),
                List.of(CountPlacement.of(16), InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-16), VerticalAnchor.absolute(112)),
                        BiomeFilter.biome())));
        // Match vanilla ORE_GOLD / ORE_GOLD_LOWER, changing only the configured feature.
        context.register(PLACED_LEAD_ORE, new PlacedFeature(features.getOrThrow(LEAD_ORE),
                List.of(CountPlacement.of(4), InSquarePlacement.spread(),
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(32)),
                        BiomeFilter.biome())));
        context.register(PLACED_LEAD_ORE_LOWER, new PlacedFeature(features.getOrThrow(LEAD_ORE),
                List.of(CountPlacement.of(UniformInt.of(0, 1)), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(-64), VerticalAnchor.absolute(-48)),
                        BiomeFilter.biome())));
        // One large and one small attempt per chunk, as in vanilla ancient debris, confined to the twisted-rock layer.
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

    private static List<PlacementModifier> poolPlacement(int rarity) {
        return List.of(RarityFilter.onAverageOnceEvery(rarity), RandomOffsetPlacement.horizontal(ConstantInt.of(8)),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG), BiomeFilter.biome());
    }

    private static List<PlacementModifier> aridRockPlacement(int rarity) {
        return List.of(RarityFilter.onAverageOnceEvery(rarity), InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG), BiomeFilter.biome());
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

    private static void biomes(BootstapContext<Biome> context) {
        context.register(BlightedRealm.WASTES, blightedBiome(context, BlightedRealm.WASTES, PLACED_TREES, 0.7F, 0.0F));
        context.register(BlightedRealm.SNOWFIELDS, blightedBiome(context, BlightedRealm.SNOWFIELDS, null, 0.0F, 0.5F));
        context.register(BlightedRealm.SWAMP, blightedBiome(context, BlightedRealm.SWAMP, PLACED_MARSH_SOULWOOD, 0.8F, 0.9F));
        context.register(BlightedRealm.MANGROVE_SWAMP,
                blightedBiome(context, BlightedRealm.MANGROVE_SWAMP, PLACED_SWAMP_SOULWOOD, 0.95F, 0.9F));
        context.register(BlightedRealm.DESERT, blightedBiome(context, BlightedRealm.DESERT, null, 2.0F, 0.0F));
        context.register(BlightedRealm.SALT_FLATS, blightedBiome(context, BlightedRealm.SALT_FLATS, null, 2.0F, 0.0F));
    }

    private static Biome blightedBiome(BootstapContext<Biome> context, ResourceKey<Biome> biome,
                                        ResourceKey<PlacedFeature> trees, float temperature, float downfall) {
        boolean desert = biome.equals(BlightedRealm.DESERT);
        boolean saltFlats = biome.equals(BlightedRealm.SALT_FLATS);
        boolean swamp = biome.equals(BlightedRealm.SWAMP) || biome.equals(BlightedRealm.MANGROVE_SWAMP);
        boolean snowy = biome.equals(BlightedRealm.SNOWFIELDS);
        var generation = new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER));
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        // Keep useful underground soil/gravel and lichen without inserting ordinary decorative stone deposits.
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_DIRT);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, OrePlacements.ORE_GRAVEL);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, CavePlacements.GLOW_LICHEN);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        // Substitute the vanilla copper, gold and diamond placements throughout the Blighted Realm.
        var defaultOres = new BiomeGenerationSettings.Builder(context.lookup(Registries.PLACED_FEATURE),
                context.lookup(Registries.CONFIGURED_CARVER));
        BiomeDefaultFeatures.addDefaultOres(defaultOres);
        var oreSteps = defaultOres.build().features();
        var placements = context.lookup(Registries.PLACED_FEATURE);
        var replacements = Map.of(OrePlacements.ORE_GOLD, PLACED_LEAD_ORE,
                OrePlacements.ORE_COPPER, PLACED_FLESH_COPPER_ORE,
                OrePlacements.ORE_GOLD_LOWER, PLACED_LEAD_ORE_LOWER,
                OrePlacements.ORE_REDSTONE, PLACED_TERMINAL_CINNABAR,
                OrePlacements.ORE_REDSTONE_LOWER, PLACED_TERMINAL_CINNABAR_LOWER,
                OrePlacements.ORE_LAPIS, PLACED_BLINDSKY,
                OrePlacements.ORE_LAPIS_BURIED, PLACED_BLINDSKY_BURIED,
                OrePlacements.ORE_DIAMOND, PLACED_ANTIMONY_SMALL,
                OrePlacements.ORE_DIAMOND_LARGE, PLACED_ANTIMONY_LARGE,
                OrePlacements.ORE_DIAMOND_BURIED, PLACED_ANTIMONY_BURIED);
        for (int step = 0; step < oreSteps.size(); step++) {
            for (var feature : oreSteps.get(step)) {
                var replacement = feature.unwrapKey().map(replacements::get).orElse(null);
                generation.addFeature(step, replacement == null ? feature : placements.getOrThrow(replacement));
            }
        }
        if (desert) {
            generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_ANTIMONY_SHALLOW);
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_ANTIMONY_OUTCROP);
        }
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_LUMENFALL_BISMUTH_ORE_LARGE);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, PLACED_LUMENFALL_BISMUTH_ORE_SMALL);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_FAILED_RITE);
        generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_ABANDONED_DIG);
        if (!desert && !saltFlats) generation.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, PLACED_WELL_STATION);
        if (desert) {
            generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, PLACED_WEATHERED_PILLAR);
            generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, PLACED_MUSHROOM_ROCK);
        }
        if (saltFlats) generation.addFeature(GenerationStep.Decoration.LOCAL_MODIFICATIONS, PLACED_SALT_PILLAR);
        if (trees != null) {
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, trees);
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_FALLEN_TREE);
            if (swamp) generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_SWAMP_MUSHROOMS);
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_DETAILS);
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_GROWTH);
        } else if (desert) {
            generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_FALLEN_TREE);
        }
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_CRYSTAL_GROVE);
        generation.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, PLACED_SILENT_VENT);
        if (saltFlats) generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, SALT_POOL);
        if (biome.equals(BlightedRealm.WASTES)) generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, BURIED_POOL);
        if (snowy) {
            generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, FROZEN_POOL);
            generation.addFeature(GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PLACED_SNOW_COVER);
        }
        var mobs = new MobSpawnSettings.Builder();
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
        return new Biome.BiomeBuilder()
                .hasPrecipitation(snowy).temperature(temperature).downfall(downfall)
                .specialEffects(new BiomeSpecialEffects.Builder()
                        .skyColor(0x16121E).fogColor(swamp ? 0x514658 : 0x54415E)
                        .waterColor(swamp ? 0x4B4054 : 0x30243E).waterFogColor(swamp ? 0x312739 : 0x241B30)
                        .grassColorOverride(swamp ? 0x514451 : 0x584467)
                        .foliageColorOverride(swamp ? 0x443747 : 0x42334F).build())
                .mobSpawnSettings(mobs.build()).generationSettings(generation.build()).build();
    }

    private static void noise(BootstapContext<NoiseGeneratorSettings> context) {
        var vanilla = NoiseGeneratorSettings.overworld(context, false, false);
        var earth = SurfaceRules.state(BlockRegistry.BLIGHTED_EARTH.get().defaultBlockState());
        var soil = SurfaceRules.state(BlockRegistry.BLIGHTED_SOIL.get().defaultBlockState());
        var rock = SurfaceRules.state(BlockRegistry.TAINTED_ROCK.get().defaultBlockState());
        var deepRock = SurfaceRules.state(BlockRegistry.TWISTED_ROCK.get().defaultBlockState());
        var swamp = SurfaceRules.isBiome(BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP);
        var mud = SurfaceRules.state(Blocks.MUD.defaultBlockState());
        var swampChannels = SurfaceRules.ifTrue(swamp, swampChannels(vanilla));
        var swampMud = SurfaceRules.ifTrue(swamp, SurfaceRules.ifTrue(
                SurfaceRules.yBlockCheck(VerticalAnchor.absolute(vanilla.seaLevel() - 4), 0), mud));
        var surface = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(),
                        VerticalAnchor.aboveBottom(5)), SurfaceRules.state(Blocks.BEDROCK.defaultBlockState())),
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
                        aridSurface(rock),
                        swampChannels,
                        SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.steep(), rock),
                                swampMud,
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition(Noises.SURFACE, -0.7D, -0.3D), rock), earth)),
                        SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.sequence(swampMud, soil)))),
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("deepslate", VerticalAnchor.absolute(0),
                        VerticalAnchor.absolute(8)), deepRock));
        context.register(BlightedRealm.NOISE, new NoiseGeneratorSettings(vanilla.noiseSettings(),
                BlockRegistry.TAINTED_ROCK.get().defaultBlockState(), vanilla.defaultFluid(), ironVeinsOnly(vanilla.noiseRouter()), surface,
                vanilla.spawnTarget(), vanilla.seaLevel(), false, true, true, false));
    }

    private static NoiseRouter ironVeinsOnly(NoiseRouter router) {
        // OreVeinifier bypasses biome features. Positive values select copper, negative values select iron.
        return new NoiseRouter(router.barrierNoise(), router.fluidLevelFloodednessNoise(), router.fluidLevelSpreadNoise(),
                router.lavaNoise(), router.temperature(), router.vegetation(), router.continents(), router.erosion(),
                router.depth(), router.ridges(), router.initialDensityWithoutJaggedness(), router.finalDensity(),
                DensityFunctions.min(router.veinToggle(), DensityFunctions.zero()), router.veinRidged(), router.veinGap());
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

    private static void dimensionType(BootstapContext<DimensionType> context) {
        context.register(BlightedRealm.TYPE, new DimensionType(OptionalLong.of(18000L), true, false,
                false, false, BlightedRealm.COORDINATE_SCALE, false, false, -64, 384, 384,
                BlockTags.INFINIBURN_OVERWORLD, BlightedRealm.ID, 0.12F,
                new DimensionType.MonsterSettings(false, true, UniformInt.of(0, 7), 0)));
    }

    private static void dimension(BootstapContext<LevelStem> context) {
        var biomes = context.lookup(Registries.BIOME);
        var wastes = biomes.getOrThrow(BlightedRealm.WASTES);
        var snowfields = biomes.getOrThrow(BlightedRealm.SNOWFIELDS);
        var swamp = biomes.getOrThrow(BlightedRealm.SWAMP);
        var mangrove = biomes.getOrThrow(BlightedRealm.MANGROVE_SWAMP);
        var desert = biomes.getOrThrow(BlightedRealm.DESERT);
        var saltFlats = biomes.getOrThrow(BlightedRealm.SALT_FLATS);
        var any = Climate.Parameter.span(-2.0F, 2.0F);
        var coast = Climate.Parameter.span(-2.0F, -0.11F);
        var inland = Climate.Parameter.span(-0.11F, 2.0F);
        var mountains = Climate.Parameter.span(-2.0F, -0.375F);
        var nonMountain = Climate.Parameter.span(-0.375F, 2.0F);
        var rolling = Climate.Parameter.span(-0.375F, 0.55F);
        var flat = Climate.Parameter.span(0.55F, 2.0F);
        var aridRolling = Climate.Parameter.span(-0.375F, 0.05F);
        var aridLowRelief = Climate.Parameter.span(0.05F, 2.0F);
        var low = Climate.Parameter.span(-0.4F, 0.4F);
        var lowerRidges = Climate.Parameter.span(-2.0F, -0.4F);
        var upperRidges = Climate.Parameter.span(0.4F, 2.0F);
        var cold = Climate.Parameter.span(-2.0F, -0.45F);
        var aboveCold = Climate.Parameter.span(-0.45F, 2.0F);
        var mild = Climate.Parameter.span(-0.45F, 0.2F);
        var warm = Climate.Parameter.span(0.2F, 2.0F);
        var dry = Climate.Parameter.span(-2.0F, -0.35F);
        var veryDry = Climate.Parameter.span(-2.0F, -0.4F);
        var dryWithoutSaltFlats = Climate.Parameter.span(-0.4F, -0.35F);
        var averageHumidity = Climate.Parameter.span(-0.35F, -0.1F);
        var wet = Climate.Parameter.span(-0.1F, 2.0F);
        // Entries tile the climate axes; the R-tree only has ties on shared range boundaries.
        var climate = new Climate.ParameterList<Holder<Biome>>(List.of(
                Pair.of(Climate.parameters(any, any, coast, any, any, any, 0), wastes),
                Pair.of(Climate.parameters(cold, any, inland, any, any, any, 0), snowfields),
                Pair.of(Climate.parameters(aboveCold, any, inland, mountains, any, any, 0), wastes),
                Pair.of(Climate.parameters(mild, dry, inland, nonMountain, any, any, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, averageHumidity, inland, nonMountain, any, any, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, wet, inland, rolling, any, any, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, wet, inland, flat, any, lowerRidges, 0), wastes),
                Pair.of(Climate.parameters(aboveCold, wet, inland, flat, any, upperRidges, 0), wastes),
                Pair.of(Climate.parameters(mild, wet, inland, flat, any, low, 0), swamp),
                Pair.of(Climate.parameters(warm, wet, inland, flat, any, low, 0), mangrove),
                Pair.of(Climate.parameters(warm, dry, inland, aridRolling, any, any, 0), desert),
                Pair.of(Climate.parameters(warm, dry, inland, aridLowRelief, any, lowerRidges, 0), desert),
                Pair.of(Climate.parameters(warm, dry, inland, aridLowRelief, any, upperRidges, 0), desert),
                Pair.of(Climate.parameters(warm, dryWithoutSaltFlats, inland, aridLowRelief, any, low, 0), desert),
                Pair.of(Climate.parameters(warm, veryDry, inland, aridLowRelief, any, low, 0), saltFlats)));
        context.register(BlightedRealm.STEM, new LevelStem(context.lookup(Registries.DIMENSION_TYPE).getOrThrow(BlightedRealm.TYPE),
                new NoiseBasedChunkGenerator(MultiNoiseBiomeSource.createFromList(climate),
                        context.lookup(Registries.NOISE_SETTINGS).getOrThrow(BlightedRealm.NOISE))));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Maledict.MODID, path);
    }
}
