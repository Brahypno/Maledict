package org.brahypno.maledict.data.tags;

import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import com.sammy.malum.registry.common.MalumTags;
import com.sammy.malum.registry.common.block.MalumBlocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.concurrent.CompletableFuture;

public final class MaledictBlockTags extends BlockTagsProvider {
    static final List<String> OPTIONAL_AMALGAMATION_BLACKLIST = List.of(
            "platinum", "tungsten", "wolfram", "tantalum", "niobium", "vanadium", "molybdenum",
            "chromium", "chrome", "cobalt", "nickel", "iridium", "osmium", "ruthenium", "rhenium",
            "stainless_steel", "stainlesssteel");
    public MaledictBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, Maledict.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var blacklist = tag(MaledictTags.AMALGAMATION_BLACKLIST_BLOCKS).addTag(Tags.Blocks.STORAGE_BLOCKS_IRON);
        for (String metal : OPTIONAL_AMALGAMATION_BLACKLIST) {
            blacklist.addOptionalTag(ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + metal));
        }
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(MaledictBlocks.BLIGHTED_SNOW.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.BLIGHTED_ICE.get());
        tag(BlockTags.SNOW).add(MaledictBlocks.BLIGHTED_SNOW.get());
        tag(BlockTags.ICE).add(MaledictBlocks.BLIGHTED_ICE.get());
        // Malum's blighted soils have a full-height model and support shape, with a recessed collision box.
        tag(BlockTags.SNOW_LAYER_CAN_SURVIVE_ON).add(MalumBlocks.BLIGHTED_EARTH.get());
        tag(BlockTags.SNOW_LAYER_CANNOT_SURVIVE_ON).add(MaledictBlocks.BLIGHTED_ICE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.VENTSTONE.get(),
                MaledictBlocks.SULFUROUS_SEDIMENT.get(), MaledictBlocks.ASHEN_SULFUR_CLUSTER.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.AMALGAM.get());
        tag(MaledictTags.BLIGHTED_ARID_GROUND).add(MaledictBlocks.BLIGHTED_SAND.get(), MaledictBlocks.BLIGHTED_SANDSTONE.get(),
                MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(), MaledictBlocks.PALE_SALT_CRUST.get());
        tag(BlockTags.SAND).add(MaledictBlocks.BLIGHTED_SAND.get());
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(MaledictBlocks.BLIGHTED_SAND.get(),
                MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(), MaledictBlocks.PALE_SALT_CRUST.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.BLIGHTED_SANDSTONE.get());
        tag(BlockTags.WITHER_IMMUNE).add(MaledictBlocks.UMBRAL_SPIRITED_GLASS.get());
        // 哭泣石照 Malum 的污秽石/扭曲石登记：可镐采、并计入 Malum 自身的岩石标签。
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.CRYING_TAINTED_ROCK.get(),
                MaledictBlocks.CRYING_TWISTED_ROCK.get());
        // 祭坛是深板岩砖的仿制品，用镐挖。
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.RELIQUARY_ALTAR.get(),
                MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get(), MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get());
        tag(MalumTags.BlockTags.TAINTED_ROCK).add(MaledictBlocks.CRYING_TAINTED_ROCK.get());
        tag(MalumTags.BlockTags.TWISTED_ROCK).add(MaledictBlocks.CRYING_TWISTED_ROCK.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(MaledictBlocks.WITHERED_LEAF_LITTER.get());
        // These covers have no collision, so footsteps must explicitly select the block above the ground.
        tag(BlockTags.INSIDE_STEP_SOUND_BLOCKS).add(MaledictBlocks.WITHERED_LEAF_LITTER.get());
        tag(BlockTags.COMBINATION_STEP_SOUND_BLOCKS).add(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(),
                MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get());
        // Match the realm's upper/lower host layers to vanilla ore variants.
        tag(BlockTags.STONE_ORE_REPLACEABLES).add(MalumBlocks.TAINTED_ROCK.get());
        tag(BlockTags.DEEPSLATE_ORE_REPLACEABLES).add(MalumBlocks.TWISTED_ROCK.get());
        tag(BlockTags.BASE_STONE_OVERWORLD).add(MalumBlocks.TAINTED_ROCK.get(), MalumBlocks.TWISTED_ROCK.get());
        var antimonyOre = MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get();
        var deepAntimonyOre = MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get();
        var antimonyCluster = MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get();
        var antimonyBlock = MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get();
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(antimonyOre, deepAntimonyOre, antimonyCluster, antimonyBlock);
        tag(BlockTags.NEEDS_IRON_TOOL).add(antimonyOre, deepAntimonyOre, antimonyCluster);
        tag(Tags.Blocks.ORES).add(antimonyOre, deepAntimonyOre);
        tag(Tags.Blocks.STORAGE_BLOCKS).add(antimonyBlock);
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores/gloam_antimony")))
                .add(antimonyOre, deepAntimonyOre);
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/gloam_antimony")))
                .add(antimonyBlock);
        tag(MaledictTags.BLIGHTED_REALM_ORES).add(antimonyOre, deepAntimonyOre);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL).add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(Tags.Blocks.ORES).add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).add(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores/lumenfall_bismuth")))
                .add(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get());
        tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/lumenfall_bismuth")))
                .add(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
        tag(MaledictTags.BLIGHTED_REALM_ORES).add(
                MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_ORE.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(MaledictBlocks.WITHERLIGHT_LAMP.get())
                .add(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(), MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get(),
                        MaledictBlocks.SOULWOOD_STILT_ROOTS.get())
                .add(MaledictBlocks.MNEMONIC_OBELISK.get())
                .add(MaledictBlocks.MNEMONIC_OBELISK_COMPONENT.get())
                .add(MaledictBlocks.SOULWOOD_OBELISK.get())
                .add(MaledictBlocks.SOULWOOD_OBELISK_COMPONENT.get());
    }
}
