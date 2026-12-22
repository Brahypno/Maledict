package org.brahypno.maledict.common;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import org.brahypno.maledict.Maledict;

/** Shared tag keys; generated JSON lives under {@code data/maledict/tags/items}. */
public final class MaledictTags {
    public static final TagKey<DamageType> SOUL_ECHO_FORWARDED = TagKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "soul_echo_forwarded"));
    public static final TagKey<Block> BLIGHTED_ARID_GROUND = TagKey.create(
            Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_arid_ground"));
    public static final TagKey<Item> TRACKING_CURIOS = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "tracking_curios"));
    public static final TagKey<Enchantment> VOID_GLINT = TagKey.create(
            Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "void_glint"));
    /** Confiscation-immune curios; the generated tag is empty on purpose, modpacks extend it via a data pack. */

    public static final TagKey<Item> VICISSITUDE_CONFISCATION_IMMUNE = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "vicissitude_confiscation_immune"));

    /**
     * 沉辉与反照的载体：数据包或自有武器直接挂上去，能力不依赖任何兼容前置。
     */
    public static final TagKey<Item> LUMENFALL_CARRIERS = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "lumenfall_carriers"));

    /**
     * 反照的载体；同上。
     */
    public static final TagKey<Item> REFULGENCE_CARRIERS = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "refulgence_carriers"));

    public static final TagKey<Block> BLIGHTED_REALM_ORES = TagKey.create(
            Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_realm_ores"));
    public static final TagKey<Item> BLIGHTED_REALM_ORE_ITEMS = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_realm_ores"));

    /**
     * 奥术通道交给 ChangeLib 的属性伤害派发器处理的武器；Lodestone 自己那笔附加魔法伤害要被取消，
     * 否则同一刀会算两次（见 {@code LodestoneAttributeEventHandlerMixin} 与
     * {@code MaledictAttributes} 里 MAGIC_DAMAGE 的注册）。
     */
    public static final TagKey<Item> LODESTONE_MAGIC_TAKEOVER = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "lodestone_magic_takeover"));

    public static final TagKey<Item> INCURSUS_SPIRIT_CONTAINERS = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "incursus_spirit_containers"));

    /**
     * 拘魂仪式可用的工具：原版四类工具 + Malum 的镰刀与灵魂锈钢制品等。
     */
    public static final TagKey<Item> SOUL_BINDABLE = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "soul_bindable"));

    /**
     * 不参与拘魂的工具（例如已经带专用羁绊实现的 {@code maledict:forsaken_vow}）。
     */
    public static final TagKey<Item> SOUL_BINDING_TOOL_BLACKLIST = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "soul_binding_tool_blacklist"));

    /**
     * 不参与拘魂的生物；默认空着生成，数据包与整合包自行扩充。
     */
    public static final TagKey<net.minecraft.world.level.biome.Biome> BLIGHT = TagKey.create(
            Registries.BIOME, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blight"));
    public static final TagKey<EntityType<?>> OSSIFEROUS_SOURCES = TagKey.create(
            Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "mutation/ossiferous"));
    public static final TagKey<EntityType<?>> MANYLIMB_SOURCES = TagKey.create(
            Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "mutation/manylimb"));
    private static final ResourceLocation AMALGAMATION_BLACKLIST =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "amalgamation_blacklist");
    public static final TagKey<Item> AMALGAMATION_BLACKLIST_ITEMS = ItemTags.create(AMALGAMATION_BLACKLIST);
    public static final TagKey<Block> AMALGAMATION_BLACKLIST_BLOCKS = BlockTags.create(AMALGAMATION_BLACKLIST);
    public static final TagKey<EntityType<?>> PROLIFERANT_SOURCES = TagKey.create(
            Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "mutation/proliferant"));

    public static final TagKey<EntityType<?>> SOUL_BINDING_BLACKLIST = TagKey.create(
            Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "soul_binding_blacklist"));

    /**
     * 扬弃逐光套装：四件护甲整体、可计入套装的两件武器，以及武器细分（刃 / 斧）。
     */
    public static final TagKey<Item> AUFHEBEN_LIGHTWARD_ARMOR = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "aufheben_lightward_armor"));
    public static final TagKey<Item> AUFHEBEN_LIGHTWARD_WEAPONS = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "aufheben_lightward_weapons"));
    public static final TagKey<Item> AUFHEBEN_LIGHTWARD_BLADES = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "aufheben_lightward_blades"));
    public static final TagKey<Item> AUFHEBEN_LIGHTWARD_AXES = ItemTags.create(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "aufheben_lightward_axes"));

    private MaledictTags() {
    }
}
