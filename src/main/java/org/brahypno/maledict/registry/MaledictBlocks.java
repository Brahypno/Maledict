package org.brahypno.maledict.registry;

import org.brahypno.maledict.common.block.FleshCopperBlock;
import com.sammy.malum.common.block.curiosities.obelisk.ObeliskComponentBlock;
import com.sammy.malum.registry.common.block.MalumBlockProperties;
import org.brahypno.maledict.common.block.UmbralSpiritedGlassBlock;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CryingObsidianBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MangroveRootsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.block.AmalgamBlock;
import org.brahypno.maledict.common.block.FleshCopperBulbBlock;
import org.brahypno.maledict.common.block.FleshCopperGrateBlock;
import org.brahypno.maledict.common.block.MercurialRemnantBlock;
import org.brahypno.maledict.common.block.MnemonicObeliskCoreBlock;
import org.brahypno.maledict.common.block.SoulwoodObeliskCoreBlock;
import org.brahypno.maledict.common.entity.wither.BlightedWitherSkullBlock;
import org.brahypno.maledict.common.realm.RealmGroundcoverBlock;
import org.brahypno.maledict.common.realm.WitherlightMushroomBlock;
import org.brahypno.maledict.common.ritual.offering.OfferingPedestalBlock;

public final class MaledictBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Maledict.MODID);

    public static final RegistryObject<Block> BLIGHTED_SAND = BLOCKS.register("blighted_sand",
            () -> new SandBlock(0x655D6A, BlockBehaviour.Properties.copy(Blocks.SAND).mapColor(MapColor.TERRACOTTA_PURPLE)));
    public static final RegistryObject<Block> BLIGHTED_SANDSTONE = BLOCKS.register("blighted_sandstone",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.SANDSTONE).mapColor(MapColor.TERRACOTTA_PURPLE)));
    public static final RegistryObject<Block> AMALGAM = BLOCKS.register("amalgam",
            () -> new AmalgamBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final RegistryObject<LiquidBlock> MERCURIAL_REMNANT = BLOCKS.register("mercurial_remnant",
            () -> new MercurialRemnantBlock(MaledictFluids.MERCURIAL_REMNANT,
                    BlockBehaviour.Properties.copy(Blocks.WATER).mapColor(MapColor.METAL)));
    public static final RegistryObject<Block> CRACKED_BLIGHTED_SOIL = BLOCKS.register("cracked_blighted_soil",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DIRT).mapColor(MapColor.TERRACOTTA_GRAY)));
    public static final RegistryObject<Block> PALE_SALT_CRUST = BLOCKS.register("pale_salt_crust",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DIRT).mapColor(MapColor.TERRACOTTA_WHITE)
                    .strength(0.7F).sound(SoundType.CALCITE)));
    public static final RegistryObject<SnowLayerBlock> BLIGHTED_SNOW = BLOCKS.register("blighted_snow",
            () -> new SnowLayerBlock(BlockBehaviour.Properties.copy(Blocks.SNOW).mapColor(MapColor.TERRACOTTA_RED)
                    .isViewBlocking((state, level, pos) -> state.getValue(SnowLayerBlock.LAYERS) == 8)));
    public static final RegistryObject<IceBlock> BLIGHTED_ICE = BLOCKS.register("blighted_ice",
            () -> new IceBlock(BlockBehaviour.Properties.copy(Blocks.ICE).mapColor(MapColor.TERRACOTTA_MAGENTA)
                    .isValidSpawn((state, level, pos, type) -> type == EntityType.POLAR_BEAR)
                    .isRedstoneConductor((state, level, pos) -> false)));

    public static final RegistryObject<Block> OFFERING_PEDESTAL = BLOCKS.register("offering_pedestal", OfferingPedestalBlock::new);
    public static final RegistryObject<Block> BLIGHTED_BEACON = BLOCKS.register("blighted_beacon", org.brahypno.maledict.common.beacon.BlightedBeaconBlock::new);
    public static final RegistryObject<Block> UMBRAL_SPIRITED_GLASS = BLOCKS.register("umbral_spirited_glass",
            () -> new UmbralSpiritedGlassBlock(BlockBehaviour.Properties.copy(Blocks.GLASS).explosionResistance(6.0F)));
    public static final RegistryObject<Block> CRYING_TAINTED_ROCK = BLOCKS.register("crying_tainted_rock",
                                                                                    () -> new CryingObsidianBlock(MalumBlockProperties.TAINTED_ROCK()));
    public static final RegistryObject<Block> CRYING_TWISTED_ROCK = BLOCKS.register("crying_twisted_rock",
                                                                                    () -> new CryingObsidianBlock(MalumBlockProperties.TWISTED_ROCK()));
    public static final RegistryObject<Block> BLIGHTED_WITHER_SKULL = BLOCKS.register("blighted_wither_skull",
                                                                                      () -> new BlightedWitherSkullBlock(
                                                                                              BlockBehaviour.Properties.copy(Blocks.WITHER_SKELETON_SKULL)
                                                                                                                       .noOcclusion()));

    public static final RegistryObject<Block> RELIQUARY_ALTAR = BLOCKS.register("reliquary_altar", () ->
            new org.brahypno.maledict.common.realm.reliquary.ReliquaryAltarBlock(
                    BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_BRICKS).lightLevel(state -> 8)));

    public static final RegistryObject<Block> WITHERED_LEAF_LITTER = BLOCKS.register("withered_leaf_litter",
                                                                                     () -> new RealmGroundcoverBlock(
                                                                                             BlockBehaviour.Properties.copy(Blocks.MOSS_CARPET)
                                                                                                                      .noCollission()
                                                                                                                      .sound(SoundType.AZALEA_LEAVES), 1));
    public static final RegistryObject<Block> EXPOSED_SOULWOOD_ROOTS = BLOCKS.register("exposed_soulwood_roots",
                                                                                       () -> new RealmGroundcoverBlock(
                                                                                               BlockBehaviour.Properties.copy(Blocks.HANGING_ROOTS)
                                                                                                                        .noCollission().sound(SoundType.ROOTS),
                                                                                               4));
    public static final RegistryObject<Block> SOULWOOD_STILT_ROOTS = BLOCKS.register("soulwood_stilt_roots", () ->
            new MangroveRootsBlock(BlockBehaviour.Properties.copy(Blocks.MANGROVE_ROOTS)));
    public static final RegistryObject<Block> FALLEN_SOULWOOD_BRANCHES = BLOCKS.register("fallen_soulwood_branches",
                                                                                         () -> new RealmGroundcoverBlock(
                                                                                                 BlockBehaviour.Properties.copy(Blocks.HANGING_ROOTS)
                                                                                                                          .noCollission().sound(SoundType.WOOD),
                                                                                                 3));
    public static final RegistryObject<Block> WITHERLIGHT_MUSHROOM = BLOCKS.register("witherlight_mushroom",
                                                                                     () -> new WitherlightMushroomBlock(
                                                                                             BlockBehaviour.Properties.copy(Blocks.BROWN_MUSHROOM)
                                                                                                                      .lightLevel(state -> 7)
                                                                                                                      .sound(SoundType.FUNGUS)));
    public static final RegistryObject<Block> WITHERLIGHT_LAMP = BLOCKS.register("witherlight_lamp",
                                                                                 () -> new RealmGroundcoverBlock(
                                                                                         BlockBehaviour.Properties.copy(Blocks.CAMPFIRE)
                                                                                                                  .noCollission().noOcclusion().strength(0.5F)
                                                                                                                  .lightLevel(state -> 14)
                                                                                                                  .sound(SoundType.WOOD), 13));

    public static final RegistryObject<Block> TAINTED_TERMINAL_CINNABAR_ORE = BLOCKS.register("tainted_terminal_cinnabar_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE)));
    public static final RegistryObject<Block> TAINTED_BLINDSKY_ORE = BLOCKS.register("tainted_blindsky_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.LAPIS_ORE)));
    public static final RegistryObject<Block> TAINTED_GLOAM_ANTIMONY_ORE = BLOCKS.register("tainted_gloam_antimony_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE)));
    public static final RegistryObject<Block> TWISTED_TERMINAL_CINNABAR_ORE = BLOCKS.register("twisted_terminal_cinnabar_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_DIAMOND_ORE)));
    public static final RegistryObject<Block> TWISTED_BLINDSKY_ORE = BLOCKS.register("twisted_blindsky_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_LAPIS_ORE)));
    public static final RegistryObject<Block> TWISTED_GLOAM_ANTIMONY_ORE = BLOCKS.register("twisted_gloam_antimony_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_DIAMOND_ORE)));
    public static final RegistryObject<RotatedPillarBlock> CRYSTALLIZED_LOG = BLOCKS.register("crystallized_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK)));
    public static final RegistryObject<Block> CRYSTALLIZED_LEAVES = BLOCKS.register("crystallized_leaves",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK).noOcclusion().strength(0.5F)));

    public static final RegistryObject<Block> VENTSTONE = BLOCKS.register("ventstone",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)));
    public static final RegistryObject<Block> SULFUROUS_SEDIMENT = BLOCKS.register("sulfurous_sediment",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE)));
    public static final RegistryObject<net.minecraft.world.level.block.AmethystClusterBlock> ASHEN_SULFUR_CLUSTER =
            BLOCKS.register("ashen_sulfur_cluster", () -> new net.minecraft.world.level.block.AmethystClusterBlock(12, 2,
                    BlockBehaviour.Properties.copy(Blocks.STONE).noOcclusion().noCollission()));

    public static final RegistryObject<Block> GLOAM_ANTIMONY_BLOCK = BLOCKS.register("gloam_antimony_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DIAMOND_BLOCK)));
    public static final RegistryObject<net.minecraft.world.level.block.AmethystClusterBlock> GLOAM_ANTIMONY_CLUSTER =
            BLOCKS.register("gloam_antimony_cluster", () -> new net.minecraft.world.level.block.AmethystClusterBlock(8, 3,
                    BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE).noOcclusion().noCollission()));

    public static final RegistryObject<Block> TAINTED_FLESH_COPPER_ORE = BLOCKS.register("tainted_flesh_copper_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.COPPER_ORE)));
    public static final RegistryObject<Block> TWISTED_FLESH_COPPER_ORE = BLOCKS.register("twisted_flesh_copper_ore",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_COPPER_ORE)));
    public static final RegistryObject<Block> RAW_FLESH_COPPER_BLOCK = BLOCKS.register("raw_flesh_copper_block",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.RAW_COPPER_BLOCK)));
    public static final RegistryObject<Block> CUT_FLESH_COPPER = BLOCKS.register("cut_flesh_copper",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK)));
    public static final RegistryObject<SlabBlock> CUT_FLESH_COPPER_SLAB = BLOCKS.register("cut_flesh_copper_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK)));
    public static final RegistryObject<StairBlock> CUT_FLESH_COPPER_STAIRS = BLOCKS.register("cut_flesh_copper_stairs",
            () -> new StairBlock(() -> CUT_FLESH_COPPER.get().defaultBlockState(), BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK)));
    public static final RegistryObject<RotatedPillarBlock> FLESH_COPPER_PILLAR = BLOCKS.register("flesh_copper_pillar",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK)));
    public static final RegistryObject<Block> FLESH_COPPER_GRATE = BLOCKS.register("flesh_copper_grate",
            () -> new FleshCopperGrateBlock(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK).noOcclusion()
                    .isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false)));
    public static final RegistryObject<Block> FLESH_COPPER_BULB = BLOCKS.register("flesh_copper_bulb",
            () -> new FleshCopperBulbBlock(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK)
                    .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0)
                    .isRedstoneConductor((state, level, pos) -> false)));
    public static final RegistryObject<Block> FLESH_COPPER_BLOCK = BLOCKS.register("flesh_copper_block",
            () -> new FleshCopperBlock(BlockBehaviour.Properties.copy(Blocks.COPPER_BLOCK)));

    public static final RegistryObject<Block> TAINTED_MALIGNANT_LEAD_ORE = BLOCKS.register("tainted_malignant_lead_ore",
                                                                                           () -> new Block(BlockBehaviour.Properties.copy(Blocks.GOLD_ORE)));
    public static final RegistryObject<Block> TWISTED_MALIGNANT_LEAD_ORE = BLOCKS.register("twisted_malignant_lead_ore",
                                                                                           () -> new Block(
                                                                                                   BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_GOLD_ORE)));

    /**
     * 深层矿：沿用远古残骸的硬度、抗爆与音效，只有钻石镐能取出矿石本身。
     */
    public static final RegistryObject<Block> LUMENFALL_BISMUTH_ORE = BLOCKS.register("lumenfall_bismuth_ore",
                                                                                      () -> new Block(BlockBehaviour.Properties.copy(Blocks.ANCIENT_DEBRIS)
                                                                                                                               .mapColor(MapColor.STONE)));
    /**
     * 沉辉铋的储藏块，按远古残骸同档金属块处理。
     */
    public static final RegistryObject<Block> LUMENFALL_BISMUTH_BLOCK = BLOCKS.register("lumenfall_bismuth_block",
                                                                                        () -> new Block(BlockBehaviour.Properties.copy(Blocks.NETHERITE_BLOCK)
                                                                                                                                 .mapColor(MapColor.METAL)));

    private static final BlockBehaviour.Properties OBELISK_PROPERTIES = BlockBehaviour.Properties.of()
                                                                                                 .strength(2.5f, 6.0f)
                                                                                                 .sound(SoundType.DEEPSLATE)
                                                                                                 .noOcclusion();

    public static final RegistryObject<Block> MNEMONIC_OBELISK = BLOCKS.register("mnemonic_obelisk", () ->
            new MnemonicObeliskCoreBlock(OBELISK_PROPERTIES));
    public static final RegistryObject<Block> MNEMONIC_OBELISK_COMPONENT = BLOCKS.register("mnemonic_obelisk_component", () ->
            new ObeliskComponentBlock(OBELISK_PROPERTIES, MaledictItems.MNEMONIC_OBELISK));

    public static final RegistryObject<Block> SOULWOOD_OBELISK = BLOCKS.register("soulwood_obelisk", () -> new SoulwoodObeliskCoreBlock(OBELISK_PROPERTIES));
    public static final RegistryObject<Block> SOULWOOD_OBELISK_COMPONENT =
            BLOCKS.register("soulwood_obelisk_component", () -> new ObeliskComponentBlock(OBELISK_PROPERTIES, MaledictItems.SOULWOOD_OBELISK));

    private MaledictBlocks() {
    }
}
