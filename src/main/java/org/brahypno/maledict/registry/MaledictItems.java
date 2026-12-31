package org.brahypno.maledict.registry;

import org.brahypno.maledict.common.item.curio.CurioEffectKeys;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;
import org.brahypno.maledict.common.entity.ossiferous.BoneArrow;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.fml.ModList;
import org.brahypno.maledict.common.item.equipment.GloamAntimonyArmor;
import org.brahypno.maledict.compat.farmersdelight.GloamAntimonyKnife;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.block.AmalgamBlock;
import org.brahypno.maledict.common.block.MnemonicObeliskBlockEntity;
import org.brahypno.maledict.common.block.SoulwoodObeliskBlockEntity;
import org.brahypno.maledict.common.entity.demiurge.DemiurgeStatueEntity;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity.BossDifficulty;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity.BossSpawnPhase;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeSpawnEggItem;
import org.brahypno.maledict.common.entity.vicissitude.curio.CurioReturnTokenItem;
import org.brahypno.maledict.common.item.StatedSpawnEggItem;
import org.brahypno.maledict.common.item.codex.LightfallCodexItem;
import org.brahypno.maledict.compat.irons.Transcendence;
import org.brahypno.maledict.common.item.curio.eggshell.EmperorInTheEggshellItem;
import org.brahypno.maledict.common.item.curio.midheaven.LunarMidheavenItem;
import org.brahypno.maledict.common.item.curio.enlightenment.AgeOfEnlightenmentItem;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.priestess.EidolonOfTheHighPriestessItem;
import org.brahypno.maledict.common.item.curio.rune.*;
import org.brahypno.maledict.common.item.curio.CrimsonthreadFingers;
import org.brahypno.maledict.common.item.curio.CrimsonthreadBracelet;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterReflectionItem;
import org.brahypno.maledict.common.item.equipment.lightward.LightwardArmorItem;
import org.brahypno.maledict.common.item.weapon.antimony.GloamAntimonyWeapons;
import org.brahypno.maledict.common.item.weapon.baron.BaronStaffItem;
import org.brahypno.maledict.common.item.weapon.cankerbringer.CankerbringerItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffItem;
import org.brahypno.maledict.common.item.weapon.incursus.MaledictItemTiers;
import org.brahypno.maledict.common.item.weapon.lover.LoverAxeItem;
import org.brahypno.maledict.common.item.weapon.remembrance.RemembranceBowItem;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowItem;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowType;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingScrollItem;
import org.brahypno.maledict.compat.maid.MaidBondSwordItem;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;
import team.lodestar.lodestone.systems.multiblock.MultiBlockItem;

import java.util.List;

public final class MaledictItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Maledict.MODID);

    public static final RegistryObject<Item> INVOCATION_SIGIL = ITEMS.register("invocation_sigil", InvocationSigilItem::new);

    /**
     * Scroll that teaches the Rite of Soulbinding; how it is acquired is out of scope.
     */
    public static final RegistryObject<Item> SOULBINDING_SCROLL =
            ITEMS.register("soulbinding_scroll", SoulbindingScrollItem::new);

    /**
     * Spirit-infused seal consumed by the Soulwood half of the rite.
     */
    public static final RegistryObject<Item> SOULBINDING_SEAL =
            ITEMS.register("soulbinding_seal", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> CRYING_TAINTED_ROCK = ITEMS.register("crying_tainted_rock",
                                                                                  () -> new BlockItem(MaledictBlocks.CRYING_TAINTED_ROCK.get(),
                                                                                                      new Item.Properties()));
    public static final RegistryObject<Item> CRYING_TWISTED_ROCK = ITEMS.register("crying_twisted_rock",
                                                                                  () -> new BlockItem(MaledictBlocks.CRYING_TWISTED_ROCK.get(),
                                                                                                      new Item.Properties()));
    public static final RegistryObject<Item> BLIGHTED_WITHER_SKULL = ITEMS.register("blighted_wither_skull",
                                                                                    () -> new BlockItem(MaledictBlocks.BLIGHTED_WITHER_SKULL.get(),
                                                                                                        new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> BLIGHTED_STAR = ITEMS.register("blighted_star",
                                                                            () -> new net.minecraft.world.item.SimpleFoiledItem(
                                                                                    new Item.Properties().rarity(Rarity.UNCOMMON).fireResistant()));

    /**
     * 巨匠之石像倒下后留下的光，比腐枯之星更稀有的一枚残片；掉落方式与下界之星相同。
     */
    public static final RegistryObject<Item> LIGHT_FRAGMENT = ITEMS.register("light_fragment",
                                                                             () -> new net.minecraft.world.item.SimpleFoiledItem(
                                                                                     new Item.Properties().rarity(Rarity.RARE).fireResistant()));

    public static final RegistryObject<Item> WITHERED_LEAF_LITTER = ITEMS.register("withered_leaf_litter",
                                                                                   () -> new BlockItem(MaledictBlocks.WITHERED_LEAF_LITTER.get(),
                                                                                                       new Item.Properties()));
    public static final RegistryObject<Item> EXPOSED_SOULWOOD_ROOTS = ITEMS.register("exposed_soulwood_roots",
                                                                                     () -> new BlockItem(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(),
                                                                                                         new Item.Properties()));
    public static final RegistryObject<Item> BLIGHTED_SAND = ITEMS.register("blighted_sand",
            () -> new BlockItem(MaledictBlocks.BLIGHTED_SAND.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLIGHTED_SANDSTONE = ITEMS.register("blighted_sandstone",
            () -> new BlockItem(MaledictBlocks.BLIGHTED_SANDSTONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRACKED_BLIGHTED_SOIL = ITEMS.register("cracked_blighted_soil",
            () -> new BlockItem(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(), new Item.Properties()));
    public static final RegistryObject<Item> PALE_SALT_CRUST = ITEMS.register("pale_salt_crust",
            () -> new BlockItem(MaledictBlocks.PALE_SALT_CRUST.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLIGHTED_SNOW = ITEMS.register("blighted_snow",
            () -> new BlockItem(MaledictBlocks.BLIGHTED_SNOW.get(), new Item.Properties()));
    public static final RegistryObject<Item> AMALGAM = ITEMS.register("amalgam",
            () -> new AmalgamBlock.Item(MaledictBlocks.AMALGAM.get(), new Item.Properties()));
    public static final RegistryObject<Item> MERCURIAL_REMNANT_BUCKET = ITEMS.register("mercurial_remnant_bucket",
            () -> new BucketItem(MaledictFluids.MERCURIAL_REMNANT,
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).rarity(Rarity.RARE)) {
                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("tooltip.maledict.mercurial_remnant.1").withStyle(net.minecraft.ChatFormatting.GRAY));
                    tooltip.add(Component.translatable("tooltip.maledict.mercurial_remnant.2").withStyle(net.minecraft.ChatFormatting.GRAY));
                }
            });
    public static final RegistryObject<Item> BLIGHTED_ICE = ITEMS.register("blighted_ice",
            () -> new BlockItem(MaledictBlocks.BLIGHTED_ICE.get(), new Item.Properties()));
    public static final RegistryObject<Item> SALT = ITEMS.register("salt",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> SOULWOOD_STILT_ROOTS = ITEMS.register("soulwood_stilt_roots", () ->
            new BlockItem(MaledictBlocks.SOULWOOD_STILT_ROOTS.get(), new Item.Properties()));

    public static final RegistryObject<Item> FALLEN_SOULWOOD_BRANCHES = ITEMS.register("fallen_soulwood_branches",
                                                                                       () -> new BlockItem(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get(),
                                                                                                           new Item.Properties()) {
                                                                                           @Override
                                                                                           public int getBurnTime(ItemStack stack, @Nullable net.minecraft.world.item.crafting.RecipeType<?> recipeType) {
                                                                                               return 100; // Same fuel value as one vanilla stick.
                                                                                           }
                                                                                       });
    public static final RegistryObject<Item> WITHERLIGHT_LAMP = ITEMS.register("witherlight_lamp",
                                                                               () -> new BlockItem(MaledictBlocks.WITHERLIGHT_LAMP.get(),
                                                                                                   new Item.Properties()));
    public static final RegistryObject<Item> OFFERING_PEDESTAL = ITEMS.register("offering_pedestal", () -> new BlockItem(MaledictBlocks.OFFERING_PEDESTAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLIGHTED_BEACON = ITEMS.register("blighted_beacon", () -> new BlockItem(MaledictBlocks.BLIGHTED_BEACON.get(), new Item.Properties()));
    public static final RegistryObject<Item> UMBRAL_SPIRITED_GLASS = ITEMS.register("umbral_spirited_glass",
            () -> new BlockItem(MaledictBlocks.UMBRAL_SPIRITED_GLASS.get(), new Item.Properties()) {
                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("tooltip.maledict.umbral_spirited_glass.sight"));
                    tooltip.add(Component.translatable("tooltip.maledict.umbral_spirited_glass.blast"));
                }
            });
    public static final RegistryObject<Item> WITHERLIGHT_MUSHROOM = ITEMS.register("witherlight_mushroom",
                                                                                   () -> new BlockItem(MaledictBlocks.WITHERLIGHT_MUSHROOM.get(),
                                                                                                       new Item.Properties()) {
                                                                                       @Override
                                                                                       public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                                                                                           tooltip.add(Component.translatable(
                                                                                                   "tooltip.maledict.witherlight_mushroom"));
                                                                                       }
                                                                                   });

    public static final RegistryObject<Item> BONE_SPIKE = ITEMS.register("bone_spike", () -> new Item(new Item.Properties()));
    public static final RegistryObject<ArrowItem> BONE_ARROW = ITEMS.register("bone_arrow", BoneArrow.Ammo::new);
    public static final RegistryObject<Item> HOLLOW_SCEPTER = ITEMS.register("hollow_scepter",
            () -> new SwordItem(Tiers.DIAMOND, 8, -3.1F, new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> VESTIGE_OF_MEANING = ITEMS.register("vestige_of_meaning", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> OWNERLESS_CIRCLET = ITEMS.register("ownerless_circlet",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final RegistryObject<Item> HYLIC_MARROW = ITEMS.register("hylic_marrow", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ASHEN_SULFUR = ITEMS.register("ashen_sulfur", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRYSTALLIZED_LOG = ITEMS.register("crystallized_log",
            () -> new BlockItem(MaledictBlocks.CRYSTALLIZED_LOG.get(), new Item.Properties()));
    public static final RegistryObject<Item> CRYSTALLIZED_LEAVES = ITEMS.register("crystallized_leaves",
            () -> new BlockItem(MaledictBlocks.CRYSTALLIZED_LEAVES.get(), new Item.Properties()));

    public static final RegistryObject<Item> VENTSTONE = ITEMS.register("ventstone",
            () -> new BlockItem(MaledictBlocks.VENTSTONE.get(), new Item.Properties()));
    public static final RegistryObject<Item> SULFUROUS_SEDIMENT = ITEMS.register("sulfurous_sediment",
            () -> new BlockItem(MaledictBlocks.SULFUROUS_SEDIMENT.get(), new Item.Properties()));
    public static final RegistryObject<Item> ASHEN_SULFUR_CLUSTER = ITEMS.register("ashen_sulfur_cluster",
            () -> new BlockItem(MaledictBlocks.ASHEN_SULFUR_CLUSTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> TERMINAL_CINNABAR = ITEMS.register("terminal_cinnabar", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BLINDSKY = ITEMS.register("blindsky", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY = ITEMS.register("gloam_antimony", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TAINTED_TERMINAL_CINNABAR_ORE = ITEMS.register("tainted_terminal_cinnabar_ore",
            () -> new BlockItem(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TAINTED_BLINDSKY_ORE = ITEMS.register("tainted_blindsky_ore",
            () -> new BlockItem(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TAINTED_GLOAM_ANTIMONY_ORE = ITEMS.register("tainted_gloam_antimony_ore",
            () -> new BlockItem(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TWISTED_TERMINAL_CINNABAR_ORE = ITEMS.register("twisted_terminal_cinnabar_ore",
            () -> new BlockItem(MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TWISTED_BLINDSKY_ORE = ITEMS.register("twisted_blindsky_ore",
            () -> new BlockItem(MaledictBlocks.TWISTED_BLINDSKY_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TWISTED_GLOAM_ANTIMONY_ORE = ITEMS.register("twisted_gloam_antimony_ore",
            () -> new BlockItem(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_BLOCK = ITEMS.register("gloam_antimony_block",
            () -> new BlockItem(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_CLUSTER = ITEMS.register("gloam_antimony_cluster",
            () -> new BlockItem(MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get(), new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_SWORD = ITEMS.register("gloam_antimony_sword",
            () -> new GloamAntimonyWeapons.Sword(new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_PICKAXE = ITEMS.register("gloam_antimony_pickaxe",
            () -> new PickaxeItem(MaledictItemTiers.GLOAM_ANTIMONY, 1, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_AXE = ITEMS.register("gloam_antimony_axe",
            () -> new GloamAntimonyWeapons.Axe(new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_SHOVEL = ITEMS.register("gloam_antimony_shovel",
            () -> new ShovelItem(MaledictItemTiers.GLOAM_ANTIMONY, 1.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_HOE = ITEMS.register("gloam_antimony_hoe",
            () -> new HoeItem(MaledictItemTiers.GLOAM_ANTIMONY, -3, 0.0F, new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_HELMET = ITEMS.register("gloam_antimony_helmet",
            () -> new GloamAntimonyArmor(ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_CHESTPLATE = ITEMS.register("gloam_antimony_chestplate",
            () -> new GloamAntimonyArmor(ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_LEGGINGS = ITEMS.register("gloam_antimony_leggings",
            () -> new GloamAntimonyArmor(ArmorItem.Type.LEGGINGS, new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_BOOTS = ITEMS.register("gloam_antimony_boots",
            () -> new GloamAntimonyArmor(ArmorItem.Type.BOOTS, new Item.Properties()));
    public static final RegistryObject<Item> GLOAM_ANTIMONY_KNIFE = ModList.get().isLoaded("farmersdelight")
            ? ITEMS.register("gloam_antimony_knife", () -> GloamAntimonyKnife.create(MaledictItemTiers.GLOAM_ANTIMONY, new Item.Properties()))
            : RegistryObject.create(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony_knife"), ForgeRegistries.ITEMS);

    public static final RegistryObject<Item> TAINTED_FLESH_COPPER_ORE = ITEMS.register("tainted_flesh_copper_ore",
            () -> new BlockItem(MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> TWISTED_FLESH_COPPER_ORE = ITEMS.register("twisted_flesh_copper_ore",
            () -> new BlockItem(MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAW_FLESH_COPPER_BLOCK = ITEMS.register("raw_flesh_copper_block",
            () -> new BlockItem(MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> CUT_FLESH_COPPER = ITEMS.register("cut_flesh_copper",
            () -> new BlockItem(MaledictBlocks.CUT_FLESH_COPPER.get(), new Item.Properties()));
    public static final RegistryObject<Item> CUT_FLESH_COPPER_SLAB = ITEMS.register("cut_flesh_copper_slab",
            () -> new BlockItem(MaledictBlocks.CUT_FLESH_COPPER_SLAB.get(), new Item.Properties()));
    public static final RegistryObject<Item> CUT_FLESH_COPPER_STAIRS = ITEMS.register("cut_flesh_copper_stairs",
            () -> new BlockItem(MaledictBlocks.CUT_FLESH_COPPER_STAIRS.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLESH_COPPER_PILLAR = ITEMS.register("flesh_copper_pillar",
            () -> new BlockItem(MaledictBlocks.FLESH_COPPER_PILLAR.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLESH_COPPER_GRATE = ITEMS.register("flesh_copper_grate",
            () -> new BlockItem(MaledictBlocks.FLESH_COPPER_GRATE.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLESH_COPPER_BULB = ITEMS.register("flesh_copper_bulb",
            () -> new BlockItem(MaledictBlocks.FLESH_COPPER_BULB.get(), new Item.Properties()));
    public static final RegistryObject<Item> FLESH_COPPER_BLOCK = ITEMS.register("flesh_copper_block",
            () -> new BlockItem(MaledictBlocks.FLESH_COPPER_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAW_FLESH_COPPER = ITEMS.register("raw_flesh_copper",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> FLESH_COPPER_INGOT = ITEMS.register("flesh_copper_ingot",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> TAINTED_MALIGNANT_LEAD_ORE = ITEMS.register("tainted_malignant_lead_ore",
                                                                                         () -> new BlockItem(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                                                                                                             new Item.Properties()));
    public static final RegistryObject<Item> TWISTED_MALIGNANT_LEAD_ORE = ITEMS.register("twisted_malignant_lead_ore",
                                                                                         () -> new BlockItem(MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get(),
                                                                                                             new Item.Properties()));
    public static final RegistryObject<Item> MALIGNANT_LEAD_FRAGMENT = ITEMS.register("malignant_lead_fragment",
                                                                                      () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> LUMENFALL_BISMUTH_ORE = ITEMS.register("lumenfall_bismuth_ore",
                                                                                    () -> new BlockItem(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                                                                                                        new Item.Properties()));
    public static final RegistryObject<Item> LUMENFALL_BISMUTH_BLOCK = ITEMS.register("lumenfall_bismuth_block",
                                                                                      () -> new BlockItem(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get(),
                                                                                                          new Item.Properties()));
    public static final RegistryObject<Item> LUMENFALL_BISMUTH_INGOT = ITEMS.register("lumenfall_bismuth_ingot",
                                                                                      () -> new Item(new Item.Properties()));

    /**
     * 折辉铅铋共晶：沉辉铋与恶念之铅经精魂灌注后析出的共晶宝石，与恶念白镴并列而非其升级品。
     * 名字里刻意不带“锭”，它是晶体，不是可再锻的金属锭。
     */
    public static final RegistryObject<Item> REFRACTED_LEAD_BISMUTH_EUTECTIC =
            ITEMS.register("refracted_lead_bismuth_eutectic", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> RAVEN_FEATHER = ITEMS.register("raven_feather", () ->
            new Item(new Item.Properties()));

    /**
     * 刷怪蛋：一个生物一枚，创造栏里统一排在最后（见 {@code MaledictCreativeTabs}）。
     * 贴图走原版刷怪蛋模板，两色染色 —— 底色铺蛋身，第二色打在标准斑纹上，不单独出 16×16 图。
     * 石像分未激活／激活两枚：后者落地时就把觉醒时间轴拨到终点，直接是站起来的样子。
     */
    public static final RegistryObject<Item> RAVEN_SPAWN_EGG = ITEMS.register("raven_spawn_egg", () ->
            new ForgeSpawnEggItem(MaledictEntities.RAVEN, 0x151820, 0xB80F22, new Item.Properties()));
    public static final RegistryObject<Item> WEEPING_WITHER_SPAWN_EGG = ITEMS.register("weeping_wither_spawn_egg", () ->
            new StatedSpawnEggItem(MaledictEntities.WEEPING_WITHER, 0x2A2232, 0xB03CE0,
                                   new Item.Properties(), true));
    public static final RegistryObject<Item> WEEPING_WITHER_SKELETON_SPAWN_EGG =
            ITEMS.register("weeping_wither_skeleton_spawn_egg", () ->
                    new ForgeSpawnEggItem(MaledictEntities.WEEPING_WITHER_SKELETON,
                                          0xC9C5CB, 0x5A2E7A, new Item.Properties()));

    /**
     * 未激活的石像：落地是一尊打不动的石像，得用腐枯之星唤醒；激活版见下一枚。
     */
    public static final RegistryObject<Item> DEMIURGE_STATUE_SPAWN_EGG =
            ITEMS.register("demiurge_statue_spawn_egg", () ->
                    new ForgeSpawnEggItem(MaledictEntities.DEMIURGE_STATUE,
                                          0x6A6472, 0xC2BCC8, new Item.Properties()) {
                        @Override
                        public void appendHoverText(
                                ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
                            tooltip.add(Component.translatable(
                                    "tooltip.maledict.demiurge_statue_spawn_egg"));
                        }
                    });
    public static final RegistryObject<Item> DEMIURGE_STATUE_AWAKENED_SPAWN_EGG =
            ITEMS.register("demiurge_statue_awakened_spawn_egg", () ->
                    new StatedSpawnEggItem(MaledictEntities.DEMIURGE_STATUE,
                                           0x9A6BD6, 0xE8C8FF, new Item.Properties(), true,
                                           entity -> {
                                               if (entity instanceof DemiurgeStatueEntity statue){
                                                   statue.activateOnSpawn();
                                               }
                                           }));

    public static final RegistryObject<Item> INCURSUS_BLADE = ITEMS.register("incursus_blade", () ->
            new IncursusBladeItem(MaledictItemTiers.INCURSUS, new Item.Properties().rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> LOVER_AXE = ITEMS.register("lover_axe", LoverAxeItem::new);
    public static final RegistryObject<Item> MELTFALL_AXE = ITEMS.register("meltfall_axe", () -> new LoverAxeItem(false));
    public static final RegistryObject<Item> BARON_CEREMONIAL_STAFF =
            ITEMS.register("baron_ceremonial_staff", BaronStaffItem::new);
    public static final RegistryObject<PitchBlackTowerStaffItem> PITCH_BLACK_TOWER =
            ITEMS.register("pitch_black_tower", PitchBlackTowerStaffItem::new);

    /**
     * 东方女仆联动：赠礼之剑与其拘魂转化形态。
     */
    public static final RegistryObject<Item> YEARNING_SWORD = ITEMS.register("yearning_sword", () -> new MaidBondSwordItem(false));
    public static final RegistryObject<Item> FORSAKEN_VOW = ITEMS.register("forsaken_vow", () -> new MaidBondSwordItem(true));

    /**
     * 扬弃逐光四件护甲。
     */
    public static final RegistryObject<Item> AUFHEBEN_LIGHTWARD_HELMET =
            ITEMS.register("aufheben_lightward_helmet", () ->
                    new LightwardArmorItem(ArmorItem.Type.HELMET, lightwardProperties()));
    public static final RegistryObject<Item> AUFHEBEN_LIGHTWARD_CHESTPLATE =
            ITEMS.register("aufheben_lightward_chestplate", () ->
                    new LightwardArmorItem(ArmorItem.Type.CHESTPLATE, lightwardProperties()));
    public static final RegistryObject<Item> AUFHEBEN_LIGHTWARD_LEGGINGS =
            ITEMS.register("aufheben_lightward_leggings", () ->
                    new LightwardArmorItem(ArmorItem.Type.LEGGINGS, lightwardProperties()));
    public static final RegistryObject<Item> AUFHEBEN_LIGHTWARD_BOOTS =
            ITEMS.register("aufheben_lightward_boots", () ->
                    new LightwardArmorItem(ArmorItem.Type.BOOTS, lightwardProperties()));

    private static Item.Properties lightwardProperties() {
        return new Item.Properties().rarity(Rarity.EPIC).fireResistant();
    }

    public static final RegistryObject<Item> REMEMBRANCE_BOW = ITEMS.register("remembrance_bow", () ->
            new RemembranceBowItem(new Item.Properties().durability(384).rarity(Rarity.RARE), false));
    public static final RegistryObject<Item> ELEGY_BOW = ITEMS.register("elegy_bow", () ->
            new RemembranceBowItem(new Item.Properties().durability(1111).rarity(Rarity.RARE), true));

    /**
     * 孳疮者：Catalyst Lobber 同构的发射工具，弹药是融合意识。
     */
    public static final RegistryObject<Item> CANKERBRINGER = ITEMS.register("cankerbringer", () ->
            new CankerbringerItem(new Item.Properties().durability(500)));

    /**
     * 融合意识的九分之一；两者互为无序合成。
     */
    public static final RegistryObject<Item> GENESIS_OF_MICROCONSCIOUSNESS =
            ITEMS.register("genesis_of_microconsciousness", () -> new Item(new Item.Properties()));

    /**
     * Curio amulet (charm slot) that renders a skull mask over the wearer's face.
     */
    public static final RegistryObject<Item> AGE_OF_ENLIGHTENMENT = ITEMS.register("age_of_enlightenment", AgeOfEnlightenmentItem::new);
    public static final RegistryObject<Item> LUNAR_MIDHEAVEN = ITEMS.register("lunar_midheaven", LunarMidheavenItem::new);
    /**
     * Curio charm: a gradient damage window after each accepted hit.
     */
    public static final RegistryObject<Item> EMPEROR_IN_THE_EGGSHELL = ITEMS.register(
            "emperor_in_the_eggshell", EmperorInTheEggshellItem::new);
    public static final RegistryObject<Item> HANGMAN_FOOL = ITEMS.register("hangman_fool", HangmanFoolItem::new);
    public static final RegistryObject<Item> CRIMSONTHREAD_FINGERS =
            ITEMS.register("crimsonthread_fingers", CrimsonthreadFingers::new);
    public static final RegistryObject<Item> CRIMSONTHREAD_BRACELET =
            ITEMS.register("crimsonthread_bracelet", CrimsonthreadBracelet::new);
    public static final RegistryObject<Item> STARWATER_REFLECTION =
            ITEMS.register("starwater_reflection", StarwaterReflectionItem::new);
    public static final RegistryObject<Item> EIDOLON_OF_THE_HIGH_PRIESTESS =
            ITEMS.register("eidolon_of_the_high_priestess", EidolonOfTheHighPriestessItem::new);
    public static final RegistryObject<Item> LIGHTFALL_CODEX =
            ITEMS.register("lightfall_codex", () -> ModList.get().isLoaded("irons_spellbooks")
                    ? Transcendence.createCodex() : new LightfallCodexItem());

    public static final RegistryObject<Item> BLEEDING_EYE = ITEMS.register("bleeding_eye", () ->
            new Item(new Item.Properties()) {
                @Override
                public Component getName(ItemStack stack) {
                    return super.getName(stack).copy().withStyle(style -> style.withColor(0xCF210A));
                }

                @Override
                public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("tooltip.maledict.bleeding_eye").withStyle(style -> style.withColor(0xCF210A)));
                }
            });

    /**
     * Claim ticket for confiscated curios that could not be delivered automatically.
     */
    public static final RegistryObject<Item> CURIO_RETURN_TOKEN = ITEMS.register("curio_return_token", CurioReturnTokenItem::new);

    public static final RegistryObject<Item> MALIGNANT_PEWTER_TABLET = ITEMS.register("malignant_pewter_tablet",
                                                                                      () -> new Item(new Item.Properties()));

    /**
     * Curio rune (rune slot) that keeps the Blessing of Life on its wearer.
     */
    public static final RegistryObject<Item> RUNE_OF_SATIATION = ITEMS.register("rune_of_satiation",
                                                                                () -> new PulseRuneItem(new Item.Properties().stacksTo(1),
                                                                                                        SpiritTypeRegistry.SACRED_SPIRIT,
                                                                                                        MaledictMobEffects.BLESSING_OF_LIFE,
                                                                                                        CurioEffectKeys.BLESSING_OF_LIFE));

    /**
     * Curio rune (rune slot): level I pulse that grinds nearby hostiles down but never kills them.
     */
    public static final RegistryObject<Item> RUNE_OF_DECAY = ITEMS.register("rune_of_decay",
                                                                            () -> new PulseRuneItem(new Item.Properties().stacksTo(1),
                                                                                                    SpiritTypeRegistry.WICKED_SPIRIT,
                                                                                                    MaledictMobEffects.DECAY, CurioEffectKeys.DECAY));

    /**
     * Curio rune (rune slot) buffing the wearer's own companions; it hands the effects out itself
     * instead of going through a mob effect, see {@link PackRuneItem}.
     */
    public static final RegistryObject<Item> RUNE_OF_THE_PACK = ITEMS.register("rune_of_the_pack",
                                                                               () -> new PackRuneItem(new Item.Properties().stacksTo(1),
                                                                                                      SpiritTypeRegistry.WICKED_SPIRIT,
                                                                                                      CurioEffectKeys.PACK_BOON));

    /**
     * Curio rune (rune slot) raising every share of experience the wearer earns by a quarter.
     */
    public static final RegistryObject<Item> RUNE_OF_RIPENING = ITEMS.register("rune_of_ripening",
                                                                               () -> new PulseRuneItem(new Item.Properties().stacksTo(1),
                                                                                                       SpiritTypeRegistry.SACRED_SPIRIT,
                                                                                                       MaledictMobEffects.RIPENING, CurioEffectKeys.RIPENING));

    /**
     * Curio rune (rune slot) carrying an attribute modifier instead of a mob effect, see
     * {@link AttributeRuneItem}.
     */
    public static final RegistryObject<Item> RUNE_OF_STAGNANT_EVOLUTION =
            ITEMS.register("rune_of_stagnant_evolution",
                           () -> new AttributeRuneItem(new Item.Properties().stacksTo(1),
                                                       SpiritTypeRegistry.ELDRITCH_SPIRIT,
                                                       LodestoneAttributeRegistry.MAGIC_RESISTANCE,
                                                       "Curio Magic Resistance",
                                                       1.0D,
                                                       AttributeModifier.Operation.MULTIPLY_TOTAL));

    /**
     * 虚空线符文：替佩戴者去死，最多四次，每次从生命上限抽走四分之一；抽走的骨头摘下符文也不还，
     * 只有真正死一次才清账。
     */
    public static final RegistryObject<Item> RUNE_OF_ROTTEN_BONE =
            ITEMS.register("rune_of_rotten_bone",
                           () -> new RuneOfRottenBoneItem(new Item.Properties().stacksTo(1),
                                                          SpiritTypeRegistry.ELDRITCH_SPIRIT));

    /**
     * 抑郁符文：污染石档 + 幽影精魂。适应的账目写在物品自己的 NBT 上，延迟池挂在玩家身上，
     * 见 {@link RuneOfMelancholiaItem} 与 {@code DelayedVitalsEvents}。
     */
    public static final RegistryObject<Item> RUNE_OF_MELANCHOLIA =
            ITEMS.register("rune_of_melancholia",
                           () -> new RuneOfMelancholiaItem(new Item.Properties().stacksTo(1),
                                                           SpiritTypeRegistry.UMBRAL_SPIRIT));

    /**
     * 无忧符文：抑郁符文的另一半，虚空石符板 + 32 幽影精魂。把自己的命运和对手绑在一起 ——
     * 血量比例差多少这一击就重多少、双方都躲不掉；佩戴者打出的探针与属性请求还会在
     * {@code BlissRuneEvents} 里统一抬一级。
     * 见 {@link RuneOfBlissItem} 与 {@code BlissRuneEvents}。
     */
    public static final RegistryObject<Item> RUNE_OF_BLISS =
            ITEMS.register("rune_of_bliss",
                           () -> new RuneOfBlissItem(new Item.Properties().stacksTo(1),
                                                     SpiritTypeRegistry.UMBRAL_SPIRIT));

    /**
     * 堕落符文：白镴档（恶念白镴符板）的第三枚，与演进凝滞、朽骨同一档。命中给目标落下 {@code Fallen}
     * （堕落窗口），窗口里目标每回复一次生命就积攒休眠腐败（每次把旧的一半转成活性），再次命中时把活性
     * 腐败收走 —— 收永远不致死，致命的那一下仍旧由这一记普通攻击完成。
     * 见 {@link RuneOfTheFallenItem} 与 {@code CorruptionRuneEvents}。
     */
    public static final RegistryObject<Item> RUNE_OF_THE_FALLEN =
            ITEMS.register("rune_of_the_fallen",
                           () -> new RuneOfTheFallenItem(new Item.Properties().stacksTo(1),
                                                         SpiritTypeRegistry.ELDRITCH_SPIRIT));

    public static final RegistryObject<Item> MNEMONIC_OBELISK = ITEMS.register("mnemonic_obelisk", () ->
            new MultiBlockItem(MaledictBlocks.MNEMONIC_OBELISK.get(), new Item.Properties(), MnemonicObeliskBlockEntity.STRUCTURE));
    public static final RegistryObject<Item> SOULWOOD_OBELISK = ITEMS.register("soulwood_obelisk", () ->
            new MultiBlockItem(MaledictBlocks.SOULWOOD_OBELISK.get(), new Item.Properties(), SoulwoodObeliskBlockEntity.STRUCTURE));

    /**
     * 调试用刷怪蛋：只做简单档（换难度请用祭坛），一颗直接开始一阶段、一颗直接落到二阶段。
     */
    public static final RegistryObject<Item> FIRST_VICISSITUDE_PHASE_ONE_SPAWN_EGG =
            ITEMS.register("first_vicissitude_phase_one_spawn_egg", () ->
                    new VicissitudeSpawnEggItem(MaledictEntities.FIRST_VICISSITUDE,
                                                BossDifficulty.SIMPLE, BossSpawnPhase.PHASE_ONE,
                                                0x1B1A24, 0xE6EDF5, new Item.Properties()));
    public static final RegistryObject<Item> FIRST_VICISSITUDE_PHASE_TWO_SPAWN_EGG =
            ITEMS.register("first_vicissitude_phase_two_spawn_egg", () ->
                    new VicissitudeSpawnEggItem(MaledictEntities.FIRST_VICISSITUDE,
                                                BossDifficulty.SIMPLE, BossSpawnPhase.PHASE_TWO,
                                                0x1B1A24, 0x8A5CF6, new Item.Properties()));

    public static final RegistryObject<Item> SACRED_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.SACRED);
    public static final RegistryObject<Item> WICKED_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.WICKED);
    public static final RegistryObject<Item> ARCANE_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.ARCANE);
    public static final RegistryObject<Item> ELDRITCH_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.ELDRITCH);
    public static final RegistryObject<Item> AERIAL_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.AERIAL);
    public static final RegistryObject<Item> AQUEOUS_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.AQUEOUS);
    public static final RegistryObject<Item> EARTHEN_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.EARTHEN);
    public static final RegistryObject<Item> INFERNAL_SPIRIT_ARROW = registerSpiritArrow(SpiritArrowType.INFERNAL);

    private static RegistryObject<Item> registerSpiritArrow(SpiritArrowType arrowType) {
        return ITEMS.register(arrowType.name().toLowerCase() + "_spirit_arrow", () ->
                new SpiritArrowItem(arrowType, new Item.Properties()));
    }

    public static RegistryObject<Item> getSpiritArrow(SpiritArrowType arrowType) {
        return switch (arrowType) {
            case SACRED -> SACRED_SPIRIT_ARROW;
            case WICKED -> WICKED_SPIRIT_ARROW;
            case ARCANE -> ARCANE_SPIRIT_ARROW;
            case ELDRITCH -> ELDRITCH_SPIRIT_ARROW;
            case AERIAL -> AERIAL_SPIRIT_ARROW;
            case AQUEOUS -> AQUEOUS_SPIRIT_ARROW;
            case EARTHEN -> EARTHEN_SPIRIT_ARROW;
            case INFERNAL -> INFERNAL_SPIRIT_ARROW;
        };
    }

    private MaledictItems() {
    }
}
