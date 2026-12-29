package org.brahypno.maledict.data;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.common.realm.CrystalFire;
import org.brahypno.maledict.common.realm.CrystalForm;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class MaledictBlockTags extends BlockTagsProvider {
    // Shared defaults for ingots and storage blocks. Include common mod aliases for Cr and W.
    static final List<String> OPTIONAL_AMALGAMATION_BLACKLIST = List.of(
            "platinum", "tungsten", "wolfram", "tantalum", "niobium", "vanadium", "molybdenum",
            "chromium", "chrome", "cobalt", "nickel", "iridium", "osmium", "ruthenium", "rhenium",
            "stainless_steel", "stainlesssteel");

    private static final TagKey<Block> FORGE_ORES_LUMENFALL_BISMUTH = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("forge", "ores/lumenfall_bismuth"));
    private static final TagKey<Block> FORGE_STORAGE_BLOCKS_LUMENFALL_BISMUTH = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/lumenfall_bismuth"));

    public MaledictBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, Maledict.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var blacklist = tag(MaledictTags.AMALGAMATION_BLACKLIST_BLOCKS).addTag(Tags.Blocks.STORAGE_BLOCKS_IRON);
        for (String metal : OPTIONAL_AMALGAMATION_BLACKLIST) {
            blacklist.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/" + metal));
        }

        tag(BlockTags.SAND).add(MaledictBlocks.BLIGHTED_SAND.get());
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(MaledictBlocks.BLIGHTED_SAND.get(),
                MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(), MaledictBlocks.PALE_SALT_CRUST.get(), MaledictBlocks.BLIGHTED_SNOW.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.BLIGHTED_SANDSTONE.get(), MaledictBlocks.BLIGHTED_ICE.get());
        tag(BlockTags.SNOW).add(MaledictBlocks.BLIGHTED_SNOW.get());
        tag(BlockTags.ICE).add(MaledictBlocks.BLIGHTED_ICE.get());
        // Malum's blighted soils have a full-height model and support shape, with a recessed collision box.
        tag(BlockTags.SNOW_LAYER_CAN_SURVIVE_ON).add(BlockRegistry.BLIGHTED_EARTH.get(), BlockRegistry.BLIGHTED_SOIL.get());
        tag(BlockTags.SNOW_LAYER_CANNOT_SURVIVE_ON).add(MaledictBlocks.BLIGHTED_ICE.get());
        tag(MaledictTags.BLIGHTED_ARID_GROUND).add(MaledictBlocks.BLIGHTED_SAND.get(),
                MaledictBlocks.BLIGHTED_SANDSTONE.get(), MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(),
                MaledictBlocks.PALE_SALT_CRUST.get());
        tag(BlockTags.WITHER_IMMUNE).add(MaledictBlocks.UMBRAL_SPIRITED_GLASS.get());
        var pickaxe = tag(BlockTags.MINEABLE_WITH_PICKAXE);
        pickaxe.add(MaledictBlocks.CRYSTALLIZED_LOG.get(), MaledictBlocks.CRYSTALLIZED_LEAVES.get());
        for (var form : CrystalForm.values()) {
            pickaxe.add(form.block());
            for (var fire : CrystalFire.values()) pickaxe.add(form.lamp(fire));
        }
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.VENTSTONE.get(),
                MaledictBlocks.SULFUROUS_SEDIMENT.get(), MaledictBlocks.ASHEN_SULFUR_CLUSTER.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.CRYING_TAINTED_ROCK.get(),
                MaledictBlocks.CRYING_TWISTED_ROCK.get());
        tag(com.sammy.malum.registry.common.block.BlockTagRegistry.TAINTED_ROCK)
                .add(MaledictBlocks.CRYING_TAINTED_ROCK.get());
        tag(com.sammy.malum.registry.common.block.BlockTagRegistry.TWISTED_ROCK)
                .add(MaledictBlocks.CRYING_TWISTED_ROCK.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.OFFERING_PEDESTAL.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.RELIQUARY_ALTAR.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(MaledictBlocks.WITHERED_LEAF_LITTER.get());
        // These covers have no collision, so footsteps must explicitly select the block above the ground.
        tag(BlockTags.INSIDE_STEP_SOUND_BLOCKS).add(MaledictBlocks.WITHERED_LEAF_LITTER.get(), MaledictBlocks.BLIGHTED_SNOW.get());
        tag(BlockTags.COMBINATION_STEP_SOUND_BLOCKS).add(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(),
                MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get());
        // Match the realm's upper/lower host layers to vanilla ore variants.
        tag(BlockTags.STONE_ORE_REPLACEABLES).add(BlockRegistry.TAINTED_ROCK.get());
        tag(BlockTags.DEEPSLATE_ORE_REPLACEABLES).add(BlockRegistry.TWISTED_ROCK.get());
        tag(BlockTags.BASE_STONE_OVERWORLD).add(BlockRegistry.TAINTED_ROCK.get(), BlockRegistry.TWISTED_ROCK.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.AMALGAM.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(), MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get(),
                MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(), MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get());
        Block[] fleshCopper = {
                MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get(),
                MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get(), MaledictBlocks.FLESH_COPPER_BLOCK.get(),
                MaledictBlocks.CUT_FLESH_COPPER.get(), MaledictBlocks.CUT_FLESH_COPPER_SLAB.get(),
                MaledictBlocks.CUT_FLESH_COPPER_STAIRS.get(), MaledictBlocks.FLESH_COPPER_PILLAR.get(),
                MaledictBlocks.FLESH_COPPER_GRATE.get(), MaledictBlocks.FLESH_COPPER_BULB.get()
        };
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(fleshCopper);
        tag(BlockTags.NEEDS_STONE_TOOL).add(fleshCopper);
        tag(Tags.Blocks.ORES).add(MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get());
        tag(Tags.Blocks.ORE_RATES_DENSE).add(MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores/flesh_copper")))
                .add(MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get());
        tag(BlockTags.SLABS).add(MaledictBlocks.CUT_FLESH_COPPER_SLAB.get());
        tag(BlockTags.STAIRS).add(MaledictBlocks.CUT_FLESH_COPPER_STAIRS.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).add(MaledictBlocks.FLESH_COPPER_BLOCK.get(), MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/raw_flesh_copper")))
                .add(MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/flesh_copper")))
                .add(MaledictBlocks.FLESH_COPPER_BLOCK.get());

        tag(Tags.Blocks.ORES).add(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(Tags.Blocks.ORES).add(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get());
        tag(Tags.Blocks.ORE_RATES_DENSE).add(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(Tags.Blocks.ORE_RATES_DENSE).add(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores/terminal_cinnabar")))
                .add(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores/blindsky")))
                .add(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get());
        tag(Tags.Blocks.ORES).add(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).add(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "ores/gloam_antimony")))
                .add(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/gloam_antimony")))
                .add(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(Tags.Blocks.ORES).add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).add(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(FORGE_ORES_LUMENFALL_BISMUTH).add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get());
        tag(FORGE_STORAGE_BLOCKS_LUMENFALL_BISMUTH).add(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(MaledictTags.BLIGHTED_REALM_ORES).add(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(MaledictTags.BLIGHTED_REALM_ORES).add(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get());
        tag(MaledictTags.BLIGHTED_REALM_ORES).add(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get());
        tag(MaledictTags.BLIGHTED_REALM_ORES).add(
                MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get(),
                MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_ORE.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(MaledictBlocks.WITHERLIGHT_LAMP.get())
                .add(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(), MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get())
                .add(MaledictBlocks.SOULWOOD_STILT_ROOTS.get())
                .add(MaledictBlocks.MNEMONIC_OBELISK.get())
                .add(MaledictBlocks.MNEMONIC_OBELISK_COMPONENT.get())
                .add(MaledictBlocks.SOULWOOD_OBELISK.get())
                .add(MaledictBlocks.SOULWOOD_OBELISK_COMPONENT.get());
    }
}
