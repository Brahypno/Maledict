package org.brahypno.maledict.data;

import com.sammy.malum.registry.common.item.ItemRegistry;
import com.sammy.malum.registry.common.item.ItemTagRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.brahypno.changelib.equipment.EquipmentProtectionTags;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterReflectionItem;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.concurrent.CompletableFuture;

public final class MaledictItemTags extends ItemTagsProvider {

    private static final TagKey<Item> GOETY_GRAVE_GLOVE =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("goety", "grave_glove_boost"));

    private static final TagKey<Item> FORGE_SCYTHE =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "scythe"));

    private static final TagKey<Item> L2_NO_SEAL =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("l2hostility", "no_seal"));

    private static final TagKey<Item> CURIOS_CHARM =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "charm"));
    private static final TagKey<Item> CURIOS_DELUSION =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "delusion"));
    private static final TagKey<Item> CURIOS_HANDS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", StarwaterReflectionItem.SLOT));

    /**
     * Curios 的符文槽；同名 tag 与 Malum 自带的合并，不会被我们顶掉。
     */
    private static final TagKey<Item> CURIOS_RUNE =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "rune"));

    private static final TagKey<Item> FORGE_ORES_LUMENFALL_BISMUTH = TagKey.create(Registries.ITEM,
                                                                                   ResourceLocation.fromNamespaceAndPath("forge", "ores/lumenfall_bismuth"));
    private static final TagKey<Item> FORGE_STORAGE_BLOCKS_LUMENFALL_BISMUTH = TagKey.create(Registries.ITEM,
                                                                                             ResourceLocation.fromNamespaceAndPath("forge",
                                                                                                                                   "storage_blocks/lumenfall_bismuth"));
    static final TagKey<Item> FORGE_INGOTS_LUMENFALL_BISMUTH = TagKey.create(Registries.ITEM,
                                                                                     ResourceLocation.fromNamespaceAndPath("forge",
                                                                                                                           "ingots/lumenfall_bismuth"));
    private static final TagKey<Item> FORGE_GEMS_REFRACTED_LEAD_BISMUTH_EUTECTIC = TagKey.create(Registries.ITEM,
                                                                                                 ResourceLocation.fromNamespaceAndPath("forge",
                                                                                                                                       "gems/refracted_lead_bismuth_eutectic"));

    public MaledictItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper existingFiles) {
        super(output, lookupProvider, blockTags, Maledict.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var blacklist = tag(MaledictTags.AMALGAMATION_BLACKLIST_ITEMS).addTag(Tags.Items.INGOTS_IRON);
        for (String metal : MaledictBlockTags.OPTIONAL_AMALGAMATION_BLACKLIST) {
            blacklist.addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", "ingots/" + metal));
        }

        tag(ItemTags.SAND).add(MaledictItems.BLIGHTED_SAND.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("forge", "salt"))).add(MaledictItems.SALT.get());
        tag(ItemTags.AXES).add(MaledictItems.LOVER_AXE.get(), MaledictItems.MELTFALL_AXE.get());
        tag(ItemTags.ARROWS)
                .add(MaledictItems.BONE_ARROW.get())
                .add(MaledictItems.SACRED_SPIRIT_ARROW.get())
                .add(MaledictItems.WICKED_SPIRIT_ARROW.get())
                .add(MaledictItems.ARCANE_SPIRIT_ARROW.get())
                .add(MaledictItems.ELDRITCH_SPIRIT_ARROW.get())
                .add(MaledictItems.AERIAL_SPIRIT_ARROW.get())
                .add(MaledictItems.AQUEOUS_SPIRIT_ARROW.get())
                .add(MaledictItems.EARTHEN_SPIRIT_ARROW.get())
                .add(MaledictItems.INFERNAL_SPIRIT_ARROW.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "spellbook"))).add(MaledictItems.LIGHTFALL_CODEX.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "inscribed_rune")))
                .addOptional(ResourceLocation.fromNamespaceAndPath("maledict", "transcendence_rune"));
        tag(ItemTags.BOOKSHELF_BOOKS).add(MaledictItems.LIGHTFALL_CODEX.get());
        tag(ItemTags.SWORDS).add(MaledictItems.YEARNING_SWORD.get(), MaledictItems.FORSAKEN_VOW.get(),
                                 MaledictItems.BARON_CEREMONIAL_STAFF.get());
        tag(FORGE_SCYTHE).add(MaledictItems.INCURSUS_BLADE.get());
        tag(ItemTagRegistry.SCYTHE)
                .add(MaledictItems.INCURSUS_BLADE.get())
                .addOptionalTag(GOETY_GRAVE_GLOVE)
                .addOptional(ResourceLocation.fromNamespaceAndPath("goety", "death_scythe"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("goety", "dark_metal_scythe"))
                .addOptional(ResourceLocation.fromNamespaceAndPath("goety", "dark_scythe"));
        tag(ItemTagRegistry.SOUL_HUNTER_WEAPON)
                .add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.LOVER_AXE.get(), MaledictItems.MELTFALL_AXE.get(),
                     MaledictItems.YEARNING_SWORD.get());
        tag(ItemTagRegistry.MAGIC_CAPABLE_WEAPON)
                .add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.LOVER_AXE.get(), MaledictItems.MELTFALL_AXE.get(),
                     MaledictItems.FORSAKEN_VOW.get(), MaledictItems.PITCH_BLACK_TOWER.get());
        tag(ItemTagRegistry.STAFF).add(MaledictItems.PITCH_BLACK_TOWER.get());
        tag(ItemTagRegistry.HIDDEN_UNTIL_VOID).add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.ELEGY_BOW.get(),
                                                   MaledictItems.MALIGNANT_PEWTER_TABLET.get(),
                                                   MaledictItems.CRYING_TAINTED_ROCK.get(),
                                                   MaledictItems.CRYING_TWISTED_ROCK.get(), MaledictItems.BLIGHTED_WITHER_SKULL.get(),
                                                   MaledictItems.BLIGHTED_STAR.get(), MaledictItems.LIGHT_FRAGMENT.get(), MaledictItems.LIGHTFALL_CODEX.get());
        // 折辉铅铋共晶要等腐枯界深处的沉辉铋，且是后期精魂灌注产物；在玩家抵达虚空阶段前
        // 先别在 JEI/创造栏里剧透。
        tag(ItemTagRegistry.HIDDEN_UNTIL_VOID).add(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), MaledictItems.UMBRAL_SPIRITED_GLASS.get());
        tag(GOETY_GRAVE_GLOVE).add(MaledictItems.INCURSUS_BLADE.get());
        tag(L2_NO_SEAL)
                .add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.ELEGY_BOW.get(), MaledictItems.AGE_OF_ENLIGHTENMENT.get(),
                     MaledictItems.HANGMAN_FOOL.get(), MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get(),
                     MaledictItems.LOVER_AXE.get(), MaledictItems.EMPEROR_IN_THE_EGGSHELL.get())
                .addOptionalTag(MaledictTags.AUFHEBEN_LIGHTWARD_ARMOR);
        tag(CURIOS_CHARM).add(MaledictItems.AGE_OF_ENLIGHTENMENT.get(),
                              MaledictItems.EMPEROR_IN_THE_EGGSHELL.get());
        tag(CURIOS_DELUSION).add(MaledictItems.HANGMAN_FOOL.get(), MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get());
        tag(CURIOS_HANDS).add(MaledictItems.CRIMSONTHREAD_FINGERS.get());
        tag(CURIOS_HANDS).add(MaledictItems.STARWATER_REFLECTION.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "bracelet")))
                .add(MaledictItems.CRIMSONTHREAD_BRACELET.get());
        tag(ItemTags.create(ResourceLocation.fromNamespaceAndPath("curios", "head"))).add(MaledictItems.LUNAR_MIDHEAVEN.get());
        tag(MaledictTags.TRACKING_CURIOS)
                .addOptional(ResourceLocation.fromNamespaceAndPath("eidolon", "angels_sight"));
        tag(CURIOS_RUNE).add(MaledictItems.RUNE_OF_SATIATION.get(),
                             MaledictItems.RUNE_OF_DECAY.get(),
                             MaledictItems.RUNE_OF_THE_PACK.get(),
                             MaledictItems.RUNE_OF_RIPENING.get(),
                             MaledictItems.RUNE_OF_STAGNANT_EVOLUTION.get(),
                             MaledictItems.RUNE_OF_ROTTEN_BONE.get(),
                             MaledictItems.RUNE_OF_MELANCHOLIA.get(),
                             MaledictItems.RUNE_OF_BLISS.get(),
                             MaledictItems.RUNE_OF_THE_FALLEN.get());
        tag(MaledictTags.VICISSITUDE_CONFISCATION_IMMUNE)
                .addOptional(ResourceLocation.fromNamespaceAndPath("sophisticatedbackpacks", "backpack"));
        // 沉辉与反照的能力载体：故意空着生成，数据包或以后的 Maledict 武器直接挂进来。
        // 能力判定只认「是不是载体」，不认 Tetra —— 没装 Tetra 时这两条标签就是唯一入口。
        tag(MaledictTags.LUMENFALL_CARRIERS);
        tag(MaledictTags.REFULGENCE_CARRIERS);
        tag(EquipmentProtectionTags.MAINHAND)
                .add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.ELEGY_BOW.get());
        tag(EquipmentProtectionTags.OFFHAND)
                .add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.ELEGY_BOW.get());
        tag(EquipmentProtectionTags.CURIOS)
                .add(MaledictItems.HANGMAN_FOOL.get(), MaledictItems.AGE_OF_ENLIGHTENMENT.get(),
                     MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get(), MaledictItems.EMPEROR_IN_THE_EGGSHELL.get());
        tag(EquipmentProtectionTags.ARMOR)
                .addOptionalTag(MaledictTags.AUFHEBEN_LIGHTWARD_ARMOR);

        tag(MaledictTags.AUFHEBEN_LIGHTWARD_ARMOR)
                .add(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get(),
                     MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get(),
                     MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get(),
                     MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get());
        tag(MaledictTags.AUFHEBEN_LIGHTWARD_WEAPONS)
                .add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.LOVER_AXE.get(),
                     MaledictItems.MELTFALL_AXE.get());
        tag(MaledictTags.LODESTONE_MAGIC_TAKEOVER)
                .add(MaledictItems.INCURSUS_BLADE.get(), MaledictItems.LOVER_AXE.get(),
                     MaledictItems.MELTFALL_AXE.get());
        tag(MaledictTags.AUFHEBEN_LIGHTWARD_BLADES).add(MaledictItems.INCURSUS_BLADE.get());
        tag(MaledictTags.INCURSUS_SPIRIT_CONTAINERS).add(ItemRegistry.SPIRIT_POUCH.get(), ItemRegistry.SPIRIT_JAR.get());
        tag(MaledictTags.AUFHEBEN_LIGHTWARD_AXES)
                .add(MaledictItems.LOVER_AXE.get(), MaledictItems.MELTFALL_AXE.get());
        tag(Tags.Items.ARMORS)
                .add(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get(),
                     MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get(),
                     MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get(),
                     MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get());
        tag(Tags.Items.ARMORS_HELMETS).add(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get());
        tag(Tags.Items.ARMORS_CHESTPLATES).add(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get());
        tag(Tags.Items.ARMORS_LEGGINGS).add(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get());
        tag(Tags.Items.ARMORS_BOOTS).add(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get());

        tag(Tags.Items.ORES).add(MaledictItems.TAINTED_FLESH_COPPER_ORE.get(), MaledictItems.TWISTED_FLESH_COPPER_ORE.get());
        tag(Tags.Items.ORE_RATES_DENSE).add(MaledictItems.TAINTED_FLESH_COPPER_ORE.get(), MaledictItems.TWISTED_FLESH_COPPER_ORE.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ores/flesh_copper")))
                .add(MaledictItems.TAINTED_FLESH_COPPER_ORE.get(), MaledictItems.TWISTED_FLESH_COPPER_ORE.get());
        tag(ItemTags.SLABS).add(MaledictItems.CUT_FLESH_COPPER_SLAB.get());
        tag(ItemTags.STAIRS).add(MaledictItems.CUT_FLESH_COPPER_STAIRS.get());
        tag(Tags.Items.STORAGE_BLOCKS).add(MaledictItems.FLESH_COPPER_BLOCK.get(), MaledictItems.RAW_FLESH_COPPER_BLOCK.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/raw_flesh_copper")))
                .add(MaledictItems.RAW_FLESH_COPPER_BLOCK.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/flesh_copper")))
                .add(MaledictItems.FLESH_COPPER_BLOCK.get());
        tag(Tags.Items.RAW_MATERIALS).add(MaledictItems.RAW_FLESH_COPPER.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "raw_materials/flesh_copper")))
                .add(MaledictItems.RAW_FLESH_COPPER.get());
        tag(Tags.Items.INGOTS).add(MaledictItems.FLESH_COPPER_INGOT.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ingots/flesh_copper")))
                .add(MaledictItems.FLESH_COPPER_INGOT.get());

        tag(Tags.Items.ENCHANTING_FUELS).add(MaledictItems.BLINDSKY.get());
        tag(Tags.Items.ORES).add(MaledictItems.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictItems.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(Tags.Items.ORES).add(MaledictItems.TAINTED_BLINDSKY_ORE.get(), MaledictItems.TWISTED_BLINDSKY_ORE.get());
        tag(Tags.Items.ORE_RATES_DENSE).add(MaledictItems.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictItems.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(Tags.Items.ORE_RATES_DENSE).add(MaledictItems.TAINTED_BLINDSKY_ORE.get(), MaledictItems.TWISTED_BLINDSKY_ORE.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ores/terminal_cinnabar")))
                .add(MaledictItems.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictItems.TWISTED_TERMINAL_CINNABAR_ORE.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ores/blindsky")))
                .add(MaledictItems.TAINTED_BLINDSKY_ORE.get(), MaledictItems.TWISTED_BLINDSKY_ORE.get());
        tag(Tags.Items.GEMS).add(MaledictItems.BLINDSKY.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "gems/blindsky")))
                .add(MaledictItems.BLINDSKY.get());
        tag(Tags.Items.ORES).add(MaledictItems.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictItems.TWISTED_GLOAM_ANTIMONY_ORE.get());
        tag(Tags.Items.STORAGE_BLOCKS).add(MaledictItems.GLOAM_ANTIMONY_BLOCK.get());
        tag(Tags.Items.GEMS).add(MaledictItems.GLOAM_ANTIMONY.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ores/gloam_antimony")))
                .add(MaledictItems.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictItems.TWISTED_GLOAM_ANTIMONY_ORE.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/gloam_antimony")))
                .add(MaledictItems.GLOAM_ANTIMONY_BLOCK.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "gems/gloam_antimony")))
                .add(MaledictItems.GLOAM_ANTIMONY.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "tools/knives")))
                .addOptional(MaledictItems.GLOAM_ANTIMONY_KNIFE.getId());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("farmersdelight", "tools/knives")))
                .addOptional(MaledictItems.GLOAM_ANTIMONY_KNIFE.getId());
        tag(Tags.Items.ORES).add(MaledictItems.LUMENFALL_BISMUTH_ORE.get());
        tag(Tags.Items.STORAGE_BLOCKS).add(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get());
        tag(Tags.Items.INGOTS).add(MaledictItems.LUMENFALL_BISMUTH_INGOT.get());
        tag(FORGE_ORES_LUMENFALL_BISMUTH).add(MaledictItems.LUMENFALL_BISMUTH_ORE.get());
        tag(FORGE_STORAGE_BLOCKS_LUMENFALL_BISMUTH).add(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get());
        tag(FORGE_INGOTS_LUMENFALL_BISMUTH).add(MaledictItems.LUMENFALL_BISMUTH_INGOT.get());
        tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "school_focus")))
                .addTag(FORGE_INGOTS_LUMENFALL_BISMUTH);
        tag(Tags.Items.GEMS).add(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get());
        tag(FORGE_GEMS_REFRACTED_LEAD_BISMUTH_EUTECTIC).add(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get());
        tag(MaledictTags.BLIGHTED_REALM_ORE_ITEMS).add(
                MaledictItems.TAINTED_FLESH_COPPER_ORE.get(), MaledictItems.TWISTED_FLESH_COPPER_ORE.get(),
                MaledictItems.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictItems.TWISTED_MALIGNANT_LEAD_ORE.get(),
                MaledictItems.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictItems.TWISTED_TERMINAL_CINNABAR_ORE.get(),
                MaledictItems.TAINTED_BLINDSKY_ORE.get(), MaledictItems.TWISTED_BLINDSKY_ORE.get(),
                MaledictItems.TAINTED_GLOAM_ANTIMONY_ORE.get(), MaledictItems.TWISTED_GLOAM_ANTIMONY_ORE.get(),
                MaledictItems.LUMENFALL_BISMUTH_ORE.get());

        // The five vanilla categories cover properly classified melee tools. Malum does not add its
        // own tools to those vanilla tags, so its scythes, steel tools and special weapons are
        // named explicitly instead of pulling in another mod's weapon system.
        tag(MaledictTags.SOUL_BINDABLE)
                .addTag(ItemTags.SWORDS)
                .addTag(ItemTags.AXES)
                .addTag(ItemTags.PICKAXES)
                .addTag(ItemTags.SHOVELS)
                .addTag(ItemTags.HOES)
                .addTag(ItemTagRegistry.SCYTHE)
                .add(ItemRegistry.SOUL_STAINED_STEEL_SWORD.get(),
                     ItemRegistry.SOUL_STAINED_STEEL_AXE.get(),
                     ItemRegistry.SOUL_STAINED_STEEL_PICKAXE.get(),
                     ItemRegistry.SOUL_STAINED_STEEL_SHOVEL.get(),
                     ItemRegistry.SOUL_STAINED_STEEL_HOE.get(),
                     ItemRegistry.TYRVING.get(),
                     ItemRegistry.WEIGHT_OF_WORLDS.get());
        tag(MaledictTags.SOUL_BINDING_TOOL_BLACKLIST).add(MaledictItems.FORSAKEN_VOW.get());
    }
}
