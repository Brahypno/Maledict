package org.brahypno.maledict.data.client;

import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.wither.BlightedWitherSkullBlock;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class MaledictBlockStates extends BlockStateProvider {
    private static final ResourceLocation STRANGE_CRYSTAL = ResourceLocation.fromNamespaceAndPath("malum", "block/blight/scarstone/strange_crystal");

    public MaledictBlockStates(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, Maledict.MODID, existingFiles);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlock(MaledictBlocks.MERCURIAL_REMNANT.get(), models().getBuilder("mercurial_remnant")
                .texture("particle", modLoc("block/mercurial_remnant")));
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
        simpleBlockWithItem(MaledictBlocks.VENTSTONE.get(), cubeAll(MaledictBlocks.VENTSTONE.get()));
        simpleBlockWithItem(MaledictBlocks.SULFUROUS_SEDIMENT.get(), cubeAll(MaledictBlocks.SULFUROUS_SEDIMENT.get()));
        clusterModel(MaledictBlocks.ASHEN_SULFUR_CLUSTER.get(), "ashen_sulfur_cluster");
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

        simpleBlockWithItem(MaledictBlocks.BLIGHTED_SAND.get(), cubeAll(MaledictBlocks.BLIGHTED_SAND.get()));
        simpleBlockWithItem(MaledictBlocks.BLIGHTED_SANDSTONE.get(), models().cubeColumn("blighted_sandstone",
                modLoc("block/blighted_sandstone"), modLoc("block/blighted_sandstone_top")));
        simpleBlockWithItem(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(), cubeAll(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get()));
        simpleBlockWithItem(MaledictBlocks.PALE_SALT_CRUST.get(), cubeAll(MaledictBlocks.PALE_SALT_CRUST.get()));
        simpleBlockWithItem(MaledictBlocks.BLIGHTED_BEACON.get(), models().withExistingParent("blighted_beacon", mcLoc("block/beacon"))
                .texture("glass", modLoc("block/umbral_spirited_glass")).texture("particle", modLoc("block/umbral_spirited_glass"))
                .texture("obsidian", mcLoc("block/crying_obsidian")).texture("beacon", modLoc("block/blighted_beacon_core"))
                .renderType("translucent"));
        simpleBlockWithItem(MaledictBlocks.UMBRAL_SPIRITED_GLASS.get(), models().cubeAll("umbral_spirited_glass",
                modLoc("block/umbral_spirited_glass")).renderType("translucent"));
        leadOre(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(), "tainted/tainted_rock");
        leadOre(MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get(), "twisted/twisted_rock");
        simpleBlockWithItem(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), cubeAll(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get()));
        simpleBlockWithItem(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(), cubeAll(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get()));
        simpleBlockWithItem(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get(), cubeAll(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get()));
        var cluster = MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get();
        var clusterModel = models().cross("gloam_antimony_cluster", modLoc("block/gloam_antimony_cluster")).renderType("cutout");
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
        simpleBlockWithItem(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                cubeAll(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get()));
        simpleBlockWithItem(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get(),
                cubeAll(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get()));
        groundcoverModels();
        strangeCrystalSpike();
        var crystalBlock = crystalModel("strange_crystal_block");
        crystalSegment(crystalBlock, 0, 16, 8);
        simpleBlockWithItem(MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get(), crystalBlock);
        simpleBlockWithItem(MaledictBlocks.CRYING_TAINTED_ROCK.get(), cubeAll(MaledictBlocks.CRYING_TAINTED_ROCK.get()));
        simpleBlockWithItem(MaledictBlocks.CRYING_TWISTED_ROCK.get(), cubeAll(MaledictBlocks.CRYING_TWISTED_ROCK.get()));
        // 祭坛没有方块物品（见 MaledictBlocks.RELIQUARY_ALTAR 的说明），所以只出 blockstates 与 models/block：
        // 顶面用原版哭泣黑曜石、侧面用 Malum 的符文污秽石砖贴图，与 1.20.1 同一套。
        simpleBlock(MaledictBlocks.RELIQUARY_ALTAR.get(), models().cubeBottomTop("reliquary_altar",
                ResourceLocation.fromNamespaceAndPath("malum", "block/arcane_rock/tainted/runic_tainted_rock_bricks"),
                mcLoc("block/end_stone_bricks"), mcLoc("block/crying_obsidian")));
        blightedWitherSkull();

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
    private void strangeCrystalSpike() {
        var block = MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get();
        Map<DripstoneThickness, ModelFile> modelsByThickness = new EnumMap<>(DripstoneThickness.class);
        for (var thickness : DripstoneThickness.values()) {
            var model = crystalModel("strange_crystal_spike_" + thickness.getSerializedName());
            switch (thickness) {
                case BASE -> {
                    crystalSegment(model, 0, 5, 6);
                    crystalSegment(model, 5, 16, 4);
                }
                case MIDDLE -> crystalSegment(model, 0, 16, 4);
                case FRUSTUM -> {
                    crystalSegment(model, 0, 7, 4);
                    crystalSegment(model, 7, 16, 3);
                }
                case TIP, TIP_MERGE -> {
                    crystalSegment(model, 0, 5, 3);
                    crystalSegment(model, 5, 9, 2);
                    crystalSegment(model, 9, thickness == DripstoneThickness.TIP ? 12 : 16, 1);
                }
            }
            modelsByThickness.put(thickness, model);
        }
        getVariantBuilder(block).forAllStatesExcept(state -> new ConfiguredModel[]{new ConfiguredModel(
                modelsByThickness.get(state.getValue(PointedDripstoneBlock.THICKNESS)),
                state.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.DOWN ? 180 : 0, 0, false)},
                PointedDripstoneBlock.WATERLOGGED);
        simpleBlockItem(block, modelsByThickness.get(DripstoneThickness.TIP));
    }

    private BlockModelBuilder crystalModel(String name) {
        return models().getBuilder(name).parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                .texture("particle", STRANGE_CRYSTAL).texture("crystal", STRANGE_CRYSTAL);
    }

    private static void crystalSegment(BlockModelBuilder model, int bottom, int top, int halfWidth) {
        var element = model.element().from(8 - halfWidth, bottom, 8 - halfWidth).to(8 + halfWidth, top, 8 + halfWidth);
        for (Direction face : Direction.values()) {
            // Use the opaque body of Malum's crystal sprite on the solid geometry.
            element.face(face).texture("#crystal").uvs(5, 3, 11, 14).end();
        }
        element.end();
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
        // The atlas supplies these sprites by applying the Soulwood palette to the vanilla root textures.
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

    /**
     * 腐枯头颅：每个面把首领主头的 UV 摊成整张贴图，避免透明 atlas 渗色。
     * 方块状态只能按 90 度旋转，22.5 度的细分偏移由元素旋转补上。
     */
    private void blightedWitherSkull() {
        Map<Integer, ModelFile> offsets = new HashMap<>();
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

    private void leadOre(Block block, String host) {
        var model = models().getBuilder(BuiltInRegistries.BLOCK.getKey(block).getPath())
                .parent(new ModelFile.UncheckedModelFile(mcLoc("block/block")))
                .renderType("cutout_mipped")
                .texture("particle", ResourceLocation.fromNamespaceAndPath("malum", "block/arcane_rock/" + host))
                .texture("host", ResourceLocation.fromNamespaceAndPath("malum", "block/arcane_rock/" + host))
                .texture("ore", modLoc("block/malignant_lead_ore_overlay"));
        model.element().from(0, 0, 0).to(16, 16, 16)
                .allFaces((direction, face) -> face.texture("#host").cullface(direction)).end();
        model.element().from(0, 0, 0).to(16, 16, 16)
                .allFaces((direction, face) -> face.texture("#ore").cullface(direction)).end();
        simpleBlockWithItem(block, model);
    }
}
