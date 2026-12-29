package org.brahypno.maledict.data;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelBuilder.FaceRotation;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.wither.BlightedWitherSkullBlock;
import org.brahypno.maledict.common.realm.CrystalFormBlock;
import org.brahypno.maledict.common.realm.CrystalFire;
import org.brahypno.maledict.common.realm.CrystalForm;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.HashMap;
import java.util.Map;

public final class MaledictBlockStates extends BlockStateProvider {
    public MaledictBlockStates(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, Maledict.MODID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlock(MaledictBlocks.MERCURIAL_REMNANT.get(), models().getBuilder("mercurial_remnant")
                .texture("particle", modLoc("block/mercurial_remnant")));
        simpleBlockWithItem(MaledictBlocks.BLIGHTED_BEACON.get(), models().withExistingParent("blighted_beacon", mcLoc("block/beacon"))
                .texture("glass", modLoc("block/umbral_spirited_glass")).texture("particle", modLoc("block/umbral_spirited_glass"))
                .texture("obsidian", mcLoc("block/crying_obsidian")).texture("beacon", modLoc("block/blighted_beacon_core")).renderType("translucent"));
        simpleBlockWithItem(MaledictBlocks.UMBRAL_SPIRITED_GLASS.get(), models().cubeAll("umbral_spirited_glass",
                modLoc("block/umbral_spirited_glass")).renderType("translucent"));
        simpleBlockWithItem(MaledictBlocks.BLIGHTED_SAND.get(), cubeAll(MaledictBlocks.BLIGHTED_SAND.get()));
        simpleBlockWithItem(MaledictBlocks.BLIGHTED_SANDSTONE.get(), models().cubeColumn("blighted_sandstone",
                modLoc("block/blighted_sandstone"), modLoc("block/blighted_sandstone_top")));
        simpleBlockWithItem(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(), cubeAll(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get()));
        simpleBlockWithItem(MaledictBlocks.PALE_SALT_CRUST.get(), cubeAll(MaledictBlocks.PALE_SALT_CRUST.get()));
        frozenBlockModels();
        simpleBlockWithItem(MaledictBlocks.CRYING_TAINTED_ROCK.get(), cubeAll(MaledictBlocks.CRYING_TAINTED_ROCK.get()));
        simpleBlockWithItem(MaledictBlocks.CRYING_TWISTED_ROCK.get(), cubeAll(MaledictBlocks.CRYING_TWISTED_ROCK.get()));
        blightedWitherSkull();
        simpleBlock(MaledictBlocks.RELIQUARY_ALTAR.get(), models().cubeBottomTop("reliquary_altar",
                                                                                 ResourceLocation.fromNamespaceAndPath("malum",
                                                                                                                       "block/arcane_rock/tainted/runic_tainted_rock_bricks"),
                                                                                 mcLoc("block/end_stone_bricks"), mcLoc("block/crying_obsidian")));
        layeredOre(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(), "tainted/tainted_rock", "malignant_lead");
        layeredOre(MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get(), "twisted/twisted_rock", "malignant_lead");
        layeredOre(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), "tainted/tainted_rock", "tainted_terminal_cinnabar");
        layeredOre(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), "tainted/tainted_rock", "tainted_blindsky");
        layeredOre(MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get(), "twisted/twisted_rock", "twisted_terminal_cinnabar");
        layeredOre(MaledictBlocks.TWISTED_BLINDSKY_ORE.get(), "twisted/twisted_rock", "twisted_blindsky");
        layeredOre(MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), "tainted/tainted_rock", "tainted_flesh_copper");
        layeredOre(MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get(), "twisted/twisted_rock", "twisted_flesh_copper");
        fleshCopperBlock();
        fleshCopperBuildingBlocks();
        simpleBlockWithItem(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                            cubeAll(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get()));
        simpleBlockWithItem(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get(),
                            cubeAll(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get()));
        simpleBlockWithItem(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), cubeAll(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get()));
        simpleBlockWithItem(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(), cubeAll(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get()));
        var amalgam = models().withExistingParent("amalgam", mcLoc("block/block"))
                .texture("particle", modLoc("block/amalgam")).renderType("cutout");
        for (int layer = 0; layer < 3; layer++) {
            int tint = layer;
            String texture = "layer" + layer;
            amalgam.texture(texture, modLoc("block/amalgam_" + layer));
            amalgam.element().from(0, 0, 0).to(16, 16, 16)
                    .allFaces((dir, face) -> face.texture("#" + texture).cullface(dir).tintindex(tint)).end();
        }
        simpleBlockWithItem(MaledictBlocks.AMALGAM.get(), amalgam);
        simpleBlockWithItem(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get(), cubeAll(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get()));
        for (var form : CrystalForm.values()) crystalForm(form);
        var log = MaledictBlocks.CRYSTALLIZED_LOG.get();
        axisBlock(log, modLoc("block/crystallized_log"), modLoc("block/crystallized_log_top"));
        simpleBlockItem(log, models().getExistingFile(modLoc("block/crystallized_log")));
        simpleBlockWithItem(MaledictBlocks.CRYSTALLIZED_LEAVES.get(), models()
                .cubeAll("crystallized_leaves", modLoc("block/crystallized_leaves")).renderType("cutout_mipped"));
        simpleBlockWithItem(MaledictBlocks.VENTSTONE.get(), cubeAll(MaledictBlocks.VENTSTONE.get()));
        simpleBlockWithItem(MaledictBlocks.SULFUROUS_SEDIMENT.get(), cubeAll(MaledictBlocks.SULFUROUS_SEDIMENT.get()));
        clusterModel(MaledictBlocks.ASHEN_SULFUR_CLUSTER.get(), "ashen_sulfur_cluster");
        clusterModel(MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get(), "gloam_antimony_cluster");
        groundcoverModels();

        ModelFile mnemonic = models().getBuilder("mnemonic_obelisk")
                                     .parent(new ModelFile.UncheckedModelFile(
                                             ResourceLocation.fromNamespaceAndPath("malum", "block/runewood_obelisk")))
                                     .texture("obelisk", modLoc("block/mnemonic_obelisk"));
        ModelFile mnemonicComponent = models().getBuilder("mnemonic_obelisk_component")
                                              .parent(new ModelFile.UncheckedModelFile(
                                                      ResourceLocation.fromNamespaceAndPath("malum", "block/runewood_obelisk_component")))
                                              .texture("obelisk", modLoc("block/mnemonic_obelisk"));
        simpleBlock(MaledictBlocks.MNEMONIC_OBELISK.get(), mnemonic);
        simpleBlock(MaledictBlocks.MNEMONIC_OBELISK_COMPONENT.get(), mnemonicComponent);

        ModelFile soulwood = models().getBuilder("soulwood_obelisk")
                                     .parent(new ModelFile.UncheckedModelFile(
                                             ResourceLocation.fromNamespaceAndPath("malum", "block/runewood_obelisk")))
                                     .texture("obelisk", modLoc("block/runewood_obelisk"));
        ModelFile soulwoodComponent = models().getBuilder("soulwood_obelisk_component")
                                              .parent(new ModelFile.UncheckedModelFile(
                                                      ResourceLocation.fromNamespaceAndPath("malum", "block/runewood_obelisk_component")))
                                              .texture("obelisk", modLoc("block/runewood_obelisk"));
        simpleBlock(MaledictBlocks.SOULWOOD_OBELISK.get(), soulwood);
        simpleBlock(MaledictBlocks.SOULWOOD_OBELISK_COMPONENT.get(), soulwoodComponent);
    }

    private void frozenBlockModels() {
        var iceTexture = mcLoc("block/ice_maledict_blighted");
        var snowTexture = mcLoc("block/snow_maledict_blighted");
        // The block atlas takes these sprites from the current Minecraft snow and ice textures.
        models().existingFileHelper.trackGenerated(iceTexture, PackType.CLIENT_RESOURCES, ".png", "textures");
        models().existingFileHelper.trackGenerated(snowTexture, PackType.CLIENT_RESOURCES, ".png", "textures");
        simpleBlockWithItem(MaledictBlocks.BLIGHTED_ICE.get(), models().cubeAll("blighted_ice", iceTexture).renderType("translucent"));

        var snow = MaledictBlocks.BLIGHTED_SNOW.get();
        var variants = getVariantBuilder(snow);
        for (int layers : SnowLayerBlock.LAYERS.getPossibleValues()) {
            int height = layers * 2;
            var model = layers == 8 ? models().cubeAll("blighted_snow_full", snowTexture)
                    : models().withExistingParent("blighted_snow_height" + height, mcLoc("block/snow_height" + height))
                            .texture("texture", snowTexture).texture("particle", snowTexture);
            variants.partialState().with(SnowLayerBlock.LAYERS, layers).setModels(new ConfiguredModel(model));
            if (layers == 1) simpleBlockItem(snow, model);
        }
    }

    private void clusterModel(net.minecraft.world.level.block.Block cluster, String name) {
        var clusterModel = models().cross(name, modLoc("block/" + name)).renderType("cutout");
        getVariantBuilder(cluster).forAllStates(state -> {
            var face = state.getValue(net.minecraft.world.level.block.AmethystClusterBlock.FACING);
            int x = switch (face) {
                case UP -> 0;
                case DOWN -> 180;
                default -> 90;
            };
            int y = face.getAxis().isHorizontal() ? ((int) face.toYRot() + 180) % 360 : 0;
            return ConfiguredModel.builder().modelFile(clusterModel).rotationX(x).rotationY(y).build();
        });
    }

    private void crystalForm(CrystalForm form) {
        var dark = crystalModel(form, null);
        var lit = new java.util.EnumMap<CrystalFire, ModelFile>(CrystalFire.class);
        for (var fire : CrystalFire.values()) {
            var model = crystalModel(form, fire);
            lit.put(fire, model);
            if (form == CrystalForm.HOLLOW) simpleBlock(form.lamp(fire), model);
            else horizontalBlock(form.lamp(fire), model);
            crystalItem(form, form.lamp(fire), model, fire.cluster);
        }
        getVariantBuilder(form.block()).forAllStatesExcept(state -> {
            int rotation = form == CrystalForm.HOLLOW ? 0 : ((int) state.getValue(CrystalFormBlock.FACING).toYRot() + 180) % 360;
            var model = state.getValue(CrystalFormBlock.CHARGE) == 0 ? dark : lit.get(state.getValue(CrystalFormBlock.FIRE));
            return ConfiguredModel.builder().modelFile(model).rotationY(rotation).build();
        }, net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
        crystalItem(form, form.block(), dark, "");
    }

    private ModelFile crystalModel(CrystalForm form, CrystalFire fire) {
        if (form == CrystalForm.HOLLOW) {
            String name = "hollow_crystal" + (fire == null ? "" : fire.cluster);
            return models().cross(name, modLoc("block/" + name)).renderType("cutout");
        }
        String suffix = fire == null ? "" : fire.facet;
        var texture = modLoc("block/crystal_facet" + suffix);
        if (form == CrystalForm.FOX || form == CrystalForm.SLIME) {
            String name = "crystallized_" + form.key();
            if (fire == null) return models().getExistingFile(modLoc("block/" + name));
            return models().withExistingParent(name + fire.suffix, modLoc("block/" + name)).texture("crystal", texture);
        }
        // CrystalModels replaces these shared material models with static meshes at resource reload.
        return models().cubeAll("crystal_facet" + suffix, texture);
    }

    private void crystalItem(CrystalForm form, Block block, ModelFile model, String suffix) {
        if (form == CrystalForm.HOLLOW) {
            itemModels().withExistingParent(ForgeRegistries.BLOCKS.getKey(block).getPath(), mcLoc("item/generated"))
                    .texture("layer0", modLoc("block/hollow_crystal" + suffix));
        } else simpleBlockItem(block, model);
    }

    private void groundcoverModels() {
        var leaves = models().getBuilder("withered_leaf_litter").renderType("cutout")
                             .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                             .texture("particle", "malum:block/soulwood/soulwood_leaves")
                             .texture("cover", "malum:block/soulwood/soulwood_leaves");
        piece(leaves, 1, 0, 2, 10, 1, 9, "cover");
        piece(leaves, 6, 0, 7, 15, 1, 15, "cover");
        piece(leaves, 2, 0, 11, 6, 1, 15, "cover");
        cover(MaledictBlocks.WITHERED_LEAF_LITTER.get(), leaves);

        var roots = woodCover("exposed_soulwood_roots");
        piece(roots, 1, 0, 6, 15, 3, 9, "wood");
        piece(roots, 3, 0, 2, 6, 2, 14, "wood");
        piece(roots, 10, 0, 5, 12, 4, 13, "wood");
        cover(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(), roots);

        var rootSide = mcLoc("block/mangrove_roots_side_maledict_soulwood");
        var rootTop = mcLoc("block/mangrove_roots_top_maledict_soulwood");
        // The block atlas creates these sprites by applying the Soulwood palette to the vanilla root textures.
        models().existingFileHelper.trackGenerated(rootSide, PackType.CLIENT_RESOURCES, ".png", "textures");
        models().existingFileHelper.trackGenerated(rootTop, PackType.CLIENT_RESOURCES, ".png", "textures");
        simpleBlockWithItem(MaledictBlocks.SOULWOOD_STILT_ROOTS.get(), models()
                .withExistingParent("soulwood_stilt_roots", mcLoc("block/mangrove_roots"))
                .texture("side", rootSide).texture("top", rootTop).renderType("cutout_mipped"));

        var branches = woodCover("fallen_soulwood_branches");
        piece(branches, 2, 0, 5, 14, 2, 7, "wood");
        piece(branches, 7, 0, 3, 9, 2, 14, "wood");
        piece(branches, 9, 0, 10, 14, 1, 12, "wood");
        cover(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get(), branches);

        var mushroom = woodCover("witherlight_mushroom")
                .texture("cap", mcLoc("block/quartz_block_top"));
        piece(mushroom, 6, 0, 6, 8, 5, 8, "wood");
        piece(mushroom, 3, 4, 3, 11, 6, 11, "cap");
        piece(mushroom, 5, 6, 5, 9, 7, 9, "cap");
        piece(mushroom, 11, 0, 10, 12, 3, 11, "wood");
        piece(mushroom, 9, 2, 8, 14, 4, 13, "cap");
        cover(MaledictBlocks.WITHERLIGHT_MUSHROOM.get(), mushroom);

        var lamp = woodCover("witherlight_lamp").texture("cap", mcLoc("block/quartz_block_top"));
        piece(lamp, 2, 0, 6, 14, 2, 9, "wood");
        piece(lamp, 6, 0, 2, 9, 2, 14, "wood");
        piece(lamp, 4, 2, 4, 6, 10, 6, "wood");
        piece(lamp, 10, 2, 10, 12, 10, 12, "wood");
        piece(lamp, 4, 7, 4, 12, 9, 6, "wood");
        piece(lamp, 10, 7, 4, 12, 9, 12, "wood");
        piece(lamp, 7, 8, 7, 9, 11, 9, "cap");
        piece(lamp, 3, 10, 3, 13, 12, 13, "cap");
        piece(lamp, 5, 12, 5, 11, 13, 11, "cap");
        cover(MaledictBlocks.WITHERLIGHT_LAMP.get(), lamp);
    }

    private void blightedWitherSkull() {
        // Each face copies the boss's main head UVs into its own full sprite, avoiding transparent atlas bleed.
        Map<Integer, ModelFile> offsets = new HashMap<>();
        // Blockstate rotations accept only 90-degree steps. Element rotations supply the 22.5-degree offsets.
        for (int offset = -2; offset <= 1; offset++) {
            String name = offset == 0 ? "blighted_wither_skull" : "blighted_wither_skull_offset_" + (offset + 2);
            var model = models().getBuilder(name)
                                .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                                .ao(false)
                                .texture("particle", modLoc("block/blighted_wither_skull/north"));
            var head = model.element().from(4, 0, 4).to(12, 8, 12);
            if (offset != 0)
                head.rotation().origin(8, 0, 8)
                    .axis(net.minecraft.core.Direction.Axis.Y).angle(-offset * 22.5F).end();
            for (var direction : net.minecraft.core.Direction.values()) {
                String face = direction.getName();
                model.texture(face, modLoc("block/blighted_wither_skull/" + face));
                head.face(direction).texture("#" + face).uvs(0, 0, 16, 16).end();
            }
            head.end();
            offsets.put(offset, model);
        }
        getVariantBuilder(MaledictBlocks.BLIGHTED_WITHER_SKULL.get()).forAllStates(state -> {
            int rotation = state.getValue(BlightedWitherSkullBlock.ROTATION);
            int quadrant = (rotation + 2) / 4;
            return new ConfiguredModel[]{new ConfiguredModel(offsets.get(rotation - quadrant * 4),
                                                             0, quadrant % 4 * 90, false)};
        });
    }

    private BlockModelBuilder woodCover(String name) {
        return models().getBuilder(name).parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                       .texture("particle", "malum:block/soulwood/soulwood_log")
                       .texture("wood", "malum:block/soulwood/soulwood_log");
    }

    private void piece(BlockModelBuilder model, int x, int y, int z, int endX, int endY, int endZ, String texture) {
        model.element().from(x, y, z).to(endX, endY, endZ)
             .allFaces((direction, face) -> face.texture("#" + texture)).end();
    }

    private void cover(Block block, ModelFile model) {
        getVariantBuilder(block).partialState().setModels(
                new ConfiguredModel(model, 0, 0, false), new ConfiguredModel(model, 0, 90, false),
                new ConfiguredModel(model, 0, 180, false), new ConfiguredModel(model, 0, 270, false));
        simpleBlockItem(block, model);
    }

    private void fleshCopperBuildingBlocks() {
        Block raw = MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get();
        simpleBlockWithItem(raw, cubeAll(raw));
        Block cut = MaledictBlocks.CUT_FLESH_COPPER.get();
        simpleBlockWithItem(cut, cubeAll(cut));
        var slab = MaledictBlocks.CUT_FLESH_COPPER_SLAB.get();
        slabBlock(slab, blockTexture(cut), blockTexture(cut));
        simpleBlockItem(slab, models().getExistingFile(blockTexture(slab)));
        var stairs = MaledictBlocks.CUT_FLESH_COPPER_STAIRS.get();
        stairsBlock(stairs, blockTexture(cut));
        simpleBlockItem(stairs, models().getExistingFile(blockTexture(stairs)));
        var pillar = MaledictBlocks.FLESH_COPPER_PILLAR.get();
        axisBlock(pillar);
        simpleBlockItem(pillar, models().getExistingFile(blockTexture(pillar)));
        Block grate = MaledictBlocks.FLESH_COPPER_GRATE.get();
        simpleBlockWithItem(grate, models().cubeAll("flesh_copper_grate", blockTexture(grate)).renderType("cutout"));
        Block bulb = MaledictBlocks.FLESH_COPPER_BULB.get();
        ModelFile off = cubeAll(bulb);
        ModelFile lit = models().cubeAll("flesh_copper_bulb_lit", modLoc("block/flesh_copper_bulb_lit"));
        var variants = getVariantBuilder(bulb);
        variants.partialState().with(BlockStateProperties.LIT, false).setModels(new ConfiguredModel(off));
        variants.partialState().with(BlockStateProperties.LIT, true).setModels(new ConfiguredModel(lit));
        simpleBlockItem(bulb, off);
    }

    private void fleshCopperBlock() {
        Block block = MaledictBlocks.FLESH_COPPER_BLOCK.get();
        var model = models().withExistingParent("flesh_copper_block", mcLoc("block/block"))
                .texture("all", blockTexture(block)).texture("particle", "#all");
        // The texture's bottom-right corner meets at the upper NE and lower SW vertices.
        model.element().from(0, 0, 0).to(16, 16, 16)
                .allFaces((dir, face) -> face.texture("#all").cullface(dir).rotation(switch (dir) {
                    case UP, EAST -> FaceRotation.COUNTERCLOCKWISE_90;
                    case NORTH, DOWN -> FaceRotation.UPSIDE_DOWN;
                    case SOUTH -> FaceRotation.CLOCKWISE_90;
                    case WEST -> FaceRotation.ZERO;
                })).end();
        simpleBlockWithItem(block, model);
    }

    private void layeredOre(Block block, String host, String metal) {
        var model = models().getBuilder(ForgeRegistries.BLOCKS.getKey(block).getPath())
                            .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                            .renderType("cutout_mipped")
                            .texture("particle", ResourceLocation.fromNamespaceAndPath("malum", "block/arcane_rock/" + host))
                            .texture("host", ResourceLocation.fromNamespaceAndPath("malum", "block/arcane_rock/" + host))
                            .texture("ore", modLoc("block/" + metal + "_ore_overlay"));
        model.element().from(0, 0, 0).to(16, 16, 16)
             .allFaces((direction, face) -> face.texture("#host").cullface(direction)).end();
        model.element().from(0, 0, 0).to(16, 16, 16)
             .allFaces((direction, face) -> face.texture("#ore").cullface(direction)).end();
        simpleBlockWithItem(block, model);
    }

}
