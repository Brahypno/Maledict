package org.brahypno.maledict.data;

import com.Polarice3.Goety.common.items.ModItems;
import com.google.gson.JsonObject;
import com.sammy.malum.data.recipe.builder.RunicWorkbenchRecipeBuilder;
import com.sammy.malum.data.recipe.builder.SpiritInfusionRecipeBuilder;
import com.sammy.malum.data.recipe.builder.SpiritRepairRecipeBuilder;
import com.sammy.malum.data.recipe.builder.VoidFavorRecipeBuilder;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraftforge.common.crafting.conditions.ItemExistsCondition;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.priestess.EidolonOfTheHighPriestessItem;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowType;
import org.brahypno.maledict.compat.irons.Transcendence;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.function.Consumer;

public final class MaledictRecipes extends RecipeProvider {
    public MaledictRecipes(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> recipes) {
        fleshCopperRecipes(recipes);
        gloamAntimonyRecipes(recipes);
        if (Maledict.MODERN_IRONS){
            var id = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/ephemeral_banquet");
            new SpiritInfusionRecipeBuilder(MaledictItems.HOLLOW_SCEPTER.get(), 1,
                                            org.brahypno.maledict.compat.irons.Banquet.STAFF.get(), 1)
                    .addExtraItem(MaledictItems.VESTIGE_OF_MEANING.get(), 4)
                    .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 2)
                    .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 8)
                    .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 8)
                    .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 8)
                    .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 8)
                    .build(recipe -> ConditionalRecipe.builder().addCondition(new ItemExistsCondition(Transcendence.Upgrades.RUNE.getId()))
                                                      .addRecipe(recipe).build(recipes, id), id);

            Consumer<FinishedRecipe> optional = recipe -> ConditionalRecipe.builder()
                                                                           .addCondition(new ItemExistsCondition(recipe.getId())).addRecipe(recipe)
                                                                           .build(recipes, recipe.getId());
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Transcendence.Upgrades.RUNE.get())
                               .define('#', MaledictItemTags.FORGE_INGOTS_LUMENFALL_BISMUTH)
                               .define('R', ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blank_rune")))
                               .pattern("###").pattern("#R#").pattern("###")
                               .unlockedBy("has_bismuth", has(MaledictItems.LUMENFALL_BISMUTH_INGOT.get())).save(optional);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Transcendence.Upgrades.ORB.get())
                               .define('#', Transcendence.Upgrades.RUNE.get())
                               .define('O', ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "upgrade_orb")))
                               .pattern("###").pattern("#O#").pattern("###")
                               .unlockedBy("has_rune", has(Transcendence.Upgrades.RUNE.get())).save(optional);
        }
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, MaledictItems.BONE_ARROW.get(), 4)
                           .pattern("B").pattern("F")
                           .define('B', MaledictItems.BONE_SPIKE.get()).define('F', Items.FEATHER)
                           .unlockedBy("has_bone_spike", has(MaledictItems.BONE_SPIKE.get())).save(recipes);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, MaledictItems.PALE_SALT_CRUST.get())
                           .define('#', MaledictItems.SALT.get()).pattern("##").pattern("##")
                           .unlockedBy("has_salt", has(MaledictItems.SALT.get())).save(recipes);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, MaledictItems.BLIGHTED_SANDSTONE.get())
                           .define('#', MaledictItems.BLIGHTED_SAND.get()).pattern("##").pattern("##")
                           .unlockedBy("has_blighted_sand", has(MaledictItems.BLIGHTED_SAND.get())).save(recipes);

        new SpiritInfusionRecipeBuilder(ItemRegistry.TAINTED_ROCK_BRICKS.get(), 4,
                                        MaledictItems.OFFERING_PEDESTAL.get(), 2)
                .addExtraItem(ItemRegistry.TAINTED_ROCK_SLAB.get(), 2)
                .addExtraItem(Items.AMETHYST_SHARD, 1)
                .addExtraItem(Items.COPPER_INGOT, 1)
                .addExtraItem(ItemRegistry.RUNEWOOD_PLANKS.get(), 1)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 2)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 2)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/offering_pedestal"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MaledictItems.BLIGHTED_BEACON.get())
                           .pattern("GGG").pattern("GSG").pattern("OOO")
                           .define('G', MaledictItems.UMBRAL_SPIRITED_GLASS.get()).define('S', MaledictItems.BLIGHTED_STAR.get())
                           .define('O', Items.CRYING_OBSIDIAN).unlockedBy("has_star", has(MaledictItems.BLIGHTED_STAR.get())).save(recipes);
        new SpiritInfusionRecipeBuilder(Ingredient.of(Tags.Items.GLASS), 16, MaledictItems.UMBRAL_SPIRITED_GLASS.get(), 16)
                .addExtraItem(Items.IRON_INGOT, 1)
                .addSpirit(SpiritTypeRegistry.UMBRAL_SPIRIT, 2)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/umbral_spirited_glass"));
        InvocationRecipes.build(recipes);
        new SpiritInfusionRecipeBuilder(ItemRegistry.PROCESSED_SOULSTONE.get(), 1,
                                        MaledictItems.SOULBINDING_SEAL.get(), 1)
                .addExtraItem(ItemRegistry.HEX_ASH.get(), 4)
                .addExtraItem(ItemRegistry.VOID_SALTS.get(), 4)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/soulbinding_seal"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PAPER, 3)
                              .requires(MaledictItems.SOULBINDING_SCROLL.get())
                              .unlockedBy("has_soulbinding_scroll",
                                          has(MaledictItems.SOULBINDING_SCROLL.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(
                                      Maledict.MODID, "paper_from_soulbinding_scroll"));
        new SpiritInfusionRecipeBuilder(ItemRegistry.TAINTED_ROCK.get(), 4, MaledictItems.CRYING_TAINTED_ROCK.get(), 4)
                .addExtraItem(Items.CRYING_OBSIDIAN, 4)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 6)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 4)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/crying_tainted_rock"));
        new SpiritInfusionRecipeBuilder(ItemRegistry.TWISTED_ROCK.get(), 4, MaledictItems.CRYING_TWISTED_ROCK.get(), 4)
                .addExtraItem(Items.CRYING_OBSIDIAN, 4)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 6)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 4)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/crying_twisted_rock"));
        new SpiritInfusionRecipeBuilder(Items.WITHER_SKELETON_SKULL, 1, MaledictItems.BLIGHTED_WITHER_SKULL.get(), 1)
                .addExtraItem(ItemRegistry.BLIGHTED_GUNK.get(), 6)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 6)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 6)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/blighted_wither_skull"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.STICK, 2)
                              .requires(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get())
                              .unlockedBy("has_fallen_branches", has(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "sticks_from_fallen_branches"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, MaledictItems.WITHERLIGHT_LAMP.get())
                              .requires(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get())
                              .requires(MaledictItems.WITHERLIGHT_MUSHROOM.get())
                              .unlockedBy("has_witherlight_mushroom", has(MaledictItems.WITHERLIGHT_MUSHROOM.get()))
                              .save(recipes);
        new SpiritInfusionRecipeBuilder(ItemRegistry.SOUL_STAINED_STEEL_AXE.get(), 1, MaledictItems.MELTFALL_AXE.get(), 1)
                .addExtraItem(ItemRegistry.BLIGHTED_GUNK.get(), 6)
                .addExtraItem(ItemRegistry.LIVING_FLESH.get(), 6)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 6)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 6)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/meltfall_axe"));

        new SpiritRepairRecipeBuilder(0.75f, Ingredient.of(ItemRegistry.SOUL_STAINED_STEEL_INGOT.get()), 2)
                .addItem(MaledictItems.MELTFALL_AXE.get())
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 8)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 4)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 2)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/meltfall_axe"));

        new SpiritInfusionRecipeBuilder(MaledictItems.MELTFALL_AXE.get(), 1, MaledictItems.LOVER_AXE.get(), 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 6)
                .addExtraItem(ItemRegistry.FUSED_CONSCIOUSNESS.get(), 1)
                .addExtraItem(ItemRegistry.BLOCK_OF_NULL_SLATE.get(), 3)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 18)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 18)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 18)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 18)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/lover_axe"));

        new SpiritRepairRecipeBuilder(1.0f, Ingredient.of(ItemRegistry.MALIGNANT_PEWTER_INGOT.get()), 1)
                .addItem(MaledictItems.LOVER_AXE.get())
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 18)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 18)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 18)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 18)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/lover_axe"));

        new SpiritInfusionRecipeBuilder(ItemRegistry.TOTEMIC_STAFF.get(), 1,
                                        MaledictItems.BARON_CEREMONIAL_STAFF.get(), 1)
                .addExtraItem(ItemRegistry.HEX_ASH.get(), 4)
                .addExtraItem(ItemRegistry.TWISTED_ROCK.get(), 4)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 4)
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 4)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/baron_ceremonial_staff"));
        new SpiritInfusionRecipeBuilder(ItemRegistry.CATALYST_LOBBER.get(), 1, MaledictItems.CANKERBRINGER.get(), 1)
                .addExtraItem(ItemRegistry.LIVING_FLESH.get(), 6)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 4)
                .addExtraItem(ItemRegistry.WARPING_ENGINE.get(), 1)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/canker_bringer"));

        new SpiritInfusionRecipeBuilder(ItemRegistry.STAFF_OF_THE_AURIC_FLAME.get(), 1, MaledictItems.PITCH_BLACK_TOWER.get(), 1)
                .addExtraItem(MaledictItems.MNEMONIC_OBELISK.get(), 1)
                .addExtraItem(MaledictItems.UMBRAL_SPIRITED_GLASS.get(), 24)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 6)
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 1)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.UMBRAL_SPIRIT, 4)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/pitch_black_tower"));
        new SpiritRepairRecipeBuilder(1.0f, Ingredient.of(MaledictItems.LUMENFALL_BISMUTH_INGOT.get()), 1)
                .addItem(MaledictItems.PITCH_BLACK_TOWER.get())
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/pitch_black_tower"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.MALIGNANT_LEAD.get())
                              .requires(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get(), 9)
                              .unlockedBy("has_malignant_lead_fragment", has(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "malignant_lead_from_fragments"));

        // 沉辉铋矿整块入炉，一矿一锭；沿用远古残骸的经验与时间，高炉减半。
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(MaledictItems.LUMENFALL_BISMUTH_ORE.get()),
                                            RecipeCategory.MISC, MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 2.0F, 200)
                                  .unlockedBy("has_lumenfall_bismuth_ore", has(MaledictItems.LUMENFALL_BISMUTH_ORE.get()))
                                  .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                                                                                       "lumenfall_bismuth_ingot_from_smelting_lumenfall_bismuth_ore"));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(MaledictItems.LUMENFALL_BISMUTH_ORE.get()),
                                            RecipeCategory.MISC, MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 2.0F, 100)
                                  .unlockedBy("has_lumenfall_bismuth_ore", has(MaledictItems.LUMENFALL_BISMUTH_ORE.get()))
                                  .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                                                                                       "lumenfall_bismuth_ingot_from_blasting_lumenfall_bismuth_ore"));
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, MaledictItems.LUMENFALL_BISMUTH_BLOCK.get())
                           .define('#', MaledictItems.LUMENFALL_BISMUTH_INGOT.get())
                           .pattern("###").pattern("###").pattern("###")
                           .group("lumenfall_bismuth_block")
                           .unlockedBy("has_lumenfall_bismuth_ingot", has(MaledictItems.LUMENFALL_BISMUTH_INGOT.get()))
                           .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "lumenfall_bismuth_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 9)
                              .requires(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get())
                              .group("lumenfall_bismuth_ingot")
                              .unlockedBy("has_lumenfall_bismuth_block", has(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                                                                                   "lumenfall_bismuth_ingot_from_block"));

        // 融合意识与最小意识的肇始互为九合一、一分九。
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.FUSED_CONSCIOUSNESS.get())
                              .requires(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get(), 9)
                              .unlockedBy("has_genesis_of_microconsciousness",
                                          has(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(
                                      Maledict.MODID,
                                      "fused_consciousness_from_genesis_of_microconsciousness"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,
                                         MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get(), 9)
                              .requires(ItemRegistry.FUSED_CONSCIOUSNESS.get())
                              .unlockedBy("has_fused_consciousness",
                                          has(ItemRegistry.FUSED_CONSCIOUSNESS.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(
                                      Maledict.MODID,
                                      "genesis_of_microconsciousness_from_fused_consciousness"));

        new SpiritInfusionRecipeBuilder(Items.AMETHYST_SHARD, 4,
                                        MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 1)
                .addExtraItem(ItemRegistry.MALIGNANT_LEAD.get(), 1)
                .addExtraItem(ItemRegistry.AURIC_EMBERS.get(), 2)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 3)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/refracted_lead_bismuth_eutectic"));

        // Malum 的井配方本就把整块深岩珍金化作恶念之铅，碎片层沿用同一比一换算。
        new VoidFavorRecipeBuilder(
                ItemRegistry.CTHONIC_GOLD_FRAGMENT.get(), MaledictItems.MALIGNANT_LEAD_FRAGMENT.get())
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "void_favor/malignant_lead_fragment"));

        for (SpiritArrowType arrowType : SpiritArrowType.values()) {
            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, MaledictItems.getSpiritArrow(arrowType).get(), 1)
                               .define('S', arrowType.getSpiritType().spiritShard.get())
                               .define('#', Items.STICK)
                               .define('F', Items.FEATHER)
                               .pattern("S")
                               .pattern("#")
                               .pattern("F")
                               .unlockedBy("has_spirit", has(arrowType.getSpiritType().spiritShard.get()))
                               .save(recipes);
        }

        if (ModList.get().isLoaded("goety")){
            var id = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/lunar_midheaven");
            new SpiritInfusionRecipeBuilder(ModItems.SPIRIT_FABRIC.get(), 4, MaledictItems.LUNAR_MIDHEAVEN.get(), 1)
                    .addExtraItem(ModItems.DARK_FABRIC.get(), 2)
                    .addExtraItem(ModItems.OCCULT_FABRIC.get(), 2)
                    .addExtraItem(ModItems.VOID_ECHO.get(), 1)
                    .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 1)
                    .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 16)
                    .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 16)
                    .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 16)
                    .build(recipe -> ConditionalRecipe.builder().addCondition(new ModLoadedCondition("goety"))
                                                      .addRecipe(recipe).build(recipes, id), id);
        }

        new SpiritInfusionRecipeBuilder(MaledictItems.BLEEDING_EYE.get(), 1, MaledictItems.HANGMAN_FOOL.get(), 1)
                .addExtraItem(ItemRegistry.HEX_ASH.get(), 16)
                .addExtraItem(ItemRegistry.FUSED_CONSCIOUSNESS.get(), 8)
                .addExtraItem(ItemRegistry.VOID_SALTS.get(), 8)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/hangman_fool"));

        new SpiritInfusionRecipeBuilder(MaledictItems.BLEEDING_EYE.get(), 1,
                                        MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get(), 1)
                .addExtraItem(ItemRegistry.SPIRIT_FABRIC.get(), 16)
                .addExtraItem(ItemRegistry.ASTRAL_WEAVE.get(), 16)
                .addExtraItem(ItemRegistry.CLUSTER_OF_BRILLIANCE.get(), 8)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                                                                      "spirit_infusion/eidolon_of_the_high_priestess"));

        new NbtSpiritInfusionRecipeBuilder(
                StrictNBTIngredient.of(EidolonOfTheHighPriestessItem.create(0)), 1, EidolonOfTheHighPriestessItem.create(1))
                .addExtraItem(Items.NETHER_STAR, 2)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 4)
                .addExtraItem(Items.AMETHYST_SHARD, 32)
                .addExtraItem(ItemRegistry.MNEMONIC_FRAGMENT.get(), 8)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/eidolon_of_the_high_priestess_stage_1"));

        new NbtSpiritInfusionRecipeBuilder(
                StrictNBTIngredient.of(HangmanFoolItem.create(0)), 1, HangmanFoolItem.create(1))
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY.get(), 8)
                .addExtraItem(ItemRegistry.MALIGNANT_LEAD.get(), 8)
                .addExtraItem(ItemRegistry.FUSED_CONSCIOUSNESS.get(), 8)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/hangman_fool_stage_1"));

        new NbtSpiritInfusionRecipeBuilder(StrictNBTIngredient.of(HangmanFoolItem.create(1)), 1,
                                           HangmanFoolItem.create(2))
                .addExtraItem(MaledictItems.AGE_OF_ENLIGHTENMENT.get(), 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY_BLOCK.get(), 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 2)
                .addExtraItem(ItemRegistry.MNEMONIC_FRAGMENT.get(), 8)
                .addExtraItem(ItemRegistry.VOID_SALTS.get(), 16)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/hangman_fool_stage_2"));

        new NbtSpiritInfusionRecipeBuilder(
                StrictNBTIngredient.of(HangmanFoolItem.create(2)), 1, HangmanFoolItem.create(3))
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 4)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 6)
                .addExtraItem(ItemRegistry.FUSED_CONSCIOUSNESS.get(), 16)
                .addExtraItem(ItemRegistry.VOID_SALTS.get(), 16)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.UMBRAL_SPIRIT, 8)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/hangman_fool_stage_3"));

        new NbtSpiritInfusionRecipeBuilder(
                StrictNBTIngredient.of(EidolonOfTheHighPriestessItem.create(1)), 1, EidolonOfTheHighPriestessItem.create(2))
                .addExtraItem(MaledictItems.BLIGHTED_BEACON.get(), 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY_BLOCK.get(), 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 2)
                .addExtraItem(ItemRegistry.ASTRAL_WEAVE.get(), 16)
                .addExtraItem(ItemRegistry.AURIC_EMBERS.get(), 8)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 64)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/eidolon_of_the_high_priestess_stage_2"));

        new NbtSpiritInfusionRecipeBuilder(
                StrictNBTIngredient.of(EidolonOfTheHighPriestessItem.create(2)), 1, EidolonOfTheHighPriestessItem.create(3))
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 3)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 6)
                .addExtraItem(ItemRegistry.MNEMONIC_FRAGMENT.get(), 16)
                .addExtraItem(ItemRegistry.ASTRAL_WEAVE.get(), 16)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.UMBRAL_SPIRIT, 8)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/eidolon_of_the_high_priestess_stage_3"));

        new SpiritInfusionRecipeBuilder(ItemRegistry.EDGE_OF_DELIVERANCE.get(), 1, MaledictItems.INCURSUS_BLADE.get(), 1)
                .addExtraItem(Items.NETHER_STAR, 6)
                .addExtraItem(ItemRegistry.FUSED_CONSCIOUSNESS.get(), 6)
                .addExtraItem(Items.ENDER_EYE, 6)
                .addExtraItem(SpiritTypeRegistry.UMBRAL_SPIRIT.spiritShard.get(), 1)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 64)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 64)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/incursus_blade"));

        new SpiritRepairRecipeBuilder(1.0f, Ingredient.of(Items.NETHER_STAR), 1)
                .addItem(MaledictItems.INCURSUS_BLADE.get())
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 4)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 4)
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 4)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 4)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 4)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 4)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/incursus_blade"));

        new SpiritInfusionRecipeBuilder(ItemRegistry.BRILLIANT_OBELISK.get(), 1, MaledictItems.MNEMONIC_OBELISK.get(), 1)
                .addExtraItem(ItemRegistry.MNEMONIC_FRAGMENT.get(), 2)
                .addExtraItem(ItemRegistry.VOID_SALTS.get(), 2)
                .addExtraItem(ItemRegistry.BLOCK_OF_NULL_SLATE.get(), 2)
                .addExtraItem(ItemRegistry.SOULWOOD_PLANKS.get(), 2)
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/mnemonic_obelisk"));

        new SpiritInfusionRecipeBuilder(ItemRegistry.RUNEWOOD_OBELISK.get(), 1, MaledictItems.SOULWOOD_OBELISK.get(), 1)
                .addExtraItem(ItemRegistry.MALIGNANT_LEAD.get(), 2)
                .addExtraItem(ItemRegistry.VOID_SALTS.get(), 2)
                .addExtraItem(ItemRegistry.SOULWOOD_PLANKS.get(), 2)
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 8)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 8)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/soulwood_obelisk"));

        new SpiritInfusionRecipeBuilder(ItemRegistry.SOULWOOD_LOG.get(), 3, MaledictItems.REMEMBRANCE_BOW.get(), 1)
                .addExtraItem(ItemRegistry.WARP_FLUX.get(), 11)
                .addExtraItem(ItemRegistry.ASTRAL_WEAVE.get(), 11)
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 11)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/remembrance_bow"));

        new SpiritRepairRecipeBuilder(1.0f, Ingredient.of(ItemRegistry.SOULWOOD_LOG.get()), 1)
                .addItem(MaledictItems.REMEMBRANCE_BOW.get())
                .addSpirit(SpiritTypeRegistry.AERIAL_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 11)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/remembrance_bow"));

        new SpiritInfusionRecipeBuilder(MaledictItems.REMEMBRANCE_BOW.get(), 1, MaledictItems.ELEGY_BOW.get(), 1)
                .addExtraItem(ItemRegistry.NULL_SLATE.get(), 11)
                .addExtraItem(ItemRegistry.VOID_SALTS.get(), 11)
                .addExtraItem(ItemRegistry.MALIGNANT_PEWTER_INGOT.get(), 2)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 11)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/elegy_bow"));

        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_SATIATION.get(), 1)
                .setPrimaryInput(ItemRegistry.RUNEWOOD_TABLET.get(), 1)
                .setSecondaryInput(SpiritTypeRegistry.SACRED_SPIRIT.spiritShard.get(), 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "runeworking/rune_of_satiation"));

        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_DECAY.get(), 1)
                .setPrimaryInput(ItemRegistry.RUNEWOOD_TABLET.get(), 1)
                .setSecondaryInput(SpiritTypeRegistry.WICKED_SPIRIT.spiritShard.get(), 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "runeworking/rune_of_decay"));

        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_THE_PACK.get(), 1)
                .setPrimaryInput(ItemRegistry.SOULWOOD_TABLET.get(), 1)
                .setSecondaryInput(SpiritTypeRegistry.WICKED_SPIRIT.spiritShard.get(), 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "runeworking/rune_of_the_pack"));

        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_RIPENING.get(), 1)
                .setPrimaryInput(ItemRegistry.SOULWOOD_TABLET.get(), 1)
                .setSecondaryInput(SpiritTypeRegistry.SACRED_SPIRIT.spiritShard.get(), 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "runeworking/rune_of_ripening"));

        new SpiritInfusionRecipeBuilder(
                ItemRegistry.MALIGNANT_PEWTER_PLATING.get(), 4, MaledictItems.MALIGNANT_PEWTER_TABLET.get(), 2)
                .addExtraItem(ItemRegistry.MNEMONIC_FRAGMENT.get(), 4)
                .addSpirit(SpiritTypeRegistry.AQUEOUS_SPIRIT, 8)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 8)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 8)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 8)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 8)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/malignant_pewter_tablet"));

        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_STAGNANT_EVOLUTION.get(), 1)
                .setPrimaryInput(MaledictItems.MALIGNANT_PEWTER_TABLET.get(), 1)
                .setSecondaryInput(ItemRegistry.FUSED_CONSCIOUSNESS.get(), 2)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "runeworking/rune_of_stagnant_evolution"));

        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_ROTTEN_BONE.get(), 1)
                .setPrimaryInput(MaledictItems.MALIGNANT_PEWTER_TABLET.get(), 1)
                .setSecondaryInput(ItemRegistry.LIVING_FLESH.get(), 64)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "runeworking/rune_of_rotten_bone"));

        // 污染石符板 + 16 幽影精魂：Malum 污染石档的模子（例如 rune_of_culling 就是 16 邪恶精魂），
        // 成本差异全在幽影精魂比基础精魂稀有多少上。
        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_MELANCHOLIA.get(), 1)
                .setPrimaryInput(ItemRegistry.TAINTED_ROCK_TABLET.get(), 1)
                .setSecondaryInput(SpiritTypeRegistry.UMBRAL_SPIRIT.spiritShard.get(), 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "runeworking/rune_of_melancholia"));

        // 虚空石符板 + 32 幽影精魂：Malum 虚空档的模子（那一档都是 16 枚基础精魂），翻倍的精魂
        // 换的是「幽影精魂比基础精魂稀有得多」，与抑郁符文同档、同为这一档里最贵的一枚。
        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_BLISS.get(), 1)
                .setPrimaryInput(ItemRegistry.VOID_TABLET.get(), 1)
                .setSecondaryInput(SpiritTypeRegistry.UMBRAL_SPIRIT.spiritShard.get(), 32)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "runeworking/rune_of_bliss"));

        new RunicWorkbenchRecipeBuilder(MaledictItems.RUNE_OF_THE_FALLEN.get(), 1)
                .setPrimaryInput(MaledictItems.MALIGNANT_PEWTER_TABLET.get(), 1)
                .setSecondaryInput(ItemRegistry.AURIC_EMBERS.get(), 64)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "runeworking/rune_of_the_fallen"));

        new SpiritRepairRecipeBuilder(1.0f, Ingredient.of(ItemRegistry.NULL_SLATE.get()), 1)
                .addItem(MaledictItems.ELEGY_BOW.get())
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 11)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 11)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/elegy_bow"));

        // 扬弃逐光四件：魂染钢装备就地精魂灌注，固定 3 共晶 + 1 下界之星，32 奥术 / 16 邪术 / 16 炽炭；
        // 修复只吃 1 个共晶，精魂成本与灌注同档。
        lightwardArmorRecipes(recipes,
                              ItemRegistry.SOUL_STAINED_STEEL_HELMET.get(), MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get(),
                              "aufheben_lightward_helmet");
        lightwardArmorRecipes(recipes,
                              ItemRegistry.SOUL_STAINED_STEEL_CHESTPLATE.get(),
                              MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get(), "aufheben_lightward_chestplate");
        lightwardArmorRecipes(recipes,
                              ItemRegistry.SOUL_STAINED_STEEL_LEGGINGS.get(), MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get(),
                              "aufheben_lightward_leggings");
        lightwardArmorRecipes(recipes,
                              ItemRegistry.SOUL_STAINED_STEEL_BOOTS.get(), MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get(),
                              "aufheben_lightward_boots");

        new SpiritInfusionRecipeBuilder(MaledictItems.LIGHT_FRAGMENT.get(), 1,
                                        MaledictItems.EMPEROR_IN_THE_EGGSHELL.get(), 1)
                .addExtraItem(Ingredient.of(Tags.Items.EGGS), 4)
                .addExtraItem(Ingredient.of(Tags.Items.EGGS), 4)
                .addExtraItem(Ingredient.of(Tags.Items.EGGS), 4)
                .addExtraItem(Ingredient.of(Tags.Items.EGGS), 4)
                .addExtraItem(Ingredient.of(Tags.Items.EGGS), 4)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "spirit_infusion/emperor_in_the_eggshell"));
    }

    /**
     * 一件扬弃逐光护甲的灌注配方与同档修复配方。
     */
    private static void lightwardArmorRecipes(
            Consumer<FinishedRecipe> recipes, Item soulStainedSteel,
            Item lightward, String name) {
        new SpiritInfusionRecipeBuilder(soulStainedSteel, 1, lightward, 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 3)
                .addExtraItem(Items.NETHER_STAR, 1)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/" + name));
        new SpiritRepairRecipeBuilder(1.0f, Ingredient.of(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get()), 1)
                .addItem(lightward)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 32)
                .addSpirit(SpiritTypeRegistry.ELDRITCH_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.INFERNAL_SPIRIT, 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/" + name));
    }

    /**
     * Malum's builder omits output NBT; the altar also defaults to replacing it with the input tag.
     */
    static final class NbtSpiritInfusionRecipeBuilder extends SpiritInfusionRecipeBuilder {
        private final ItemStack nbtOutput;

        NbtSpiritInfusionRecipeBuilder(Ingredient input, int inputCount, ItemStack output) {
            super(input, inputCount, output);
            nbtOutput = output.copy();
        }

        @Override
        public void build(Consumer<FinishedRecipe> recipes, ResourceLocation id) {
            recipes.accept(new Result(id) {
                @Override
                public void serializeRecipeData(JsonObject json) {
                    super.serializeRecipeData(json);
                    json.getAsJsonObject("output").addProperty("nbt", nbtOutput.getTag().toString());
                    json.addProperty("useNbtFromInput", false);
                }
            });
        }
    }

    private void fleshCopperRecipes(Consumer<FinishedRecipe> recipes) {
        Item ingot = MaledictItems.FLESH_COPPER_INGOT.get();
        new SpiritInfusionRecipeBuilder(ingot, 4, MaledictItems.CRIMSONTHREAD_BRACELET.get(), 1)
                .addExtraItem(ItemRegistry.LIVING_FLESH.get(), 2)
                .addExtraItem(MaledictItems.HYLIC_MARROW.get(), 1)
                .addSpirit(SpiritTypeRegistry.SACRED_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 16)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/crimsonthread_bracelet"));
        Item storage = MaledictItems.FLESH_COPPER_BLOCK.get();
        Item raw = MaledictItems.RAW_FLESH_COPPER.get();
        Item rawBlock = MaledictItems.RAW_FLESH_COPPER_BLOCK.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, rawBlock)
                           .define('#', raw).pattern("###").pattern("###").pattern("###")
                           .unlockedBy("has_raw_flesh_copper", has(raw)).save(recipes);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, raw, 9).requires(rawBlock)
                              .unlockedBy("has_raw_flesh_copper_block", has(rawBlock))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "raw_flesh_copper_from_block"));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(rawBlock), RecipeCategory.BUILDING_BLOCKS, storage, 6.3F, 1800)
                                  .unlockedBy("has_raw_flesh_copper_block", has(rawBlock))
                                  .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "flesh_copper_block_from_smelting"));
        SimpleCookingRecipeBuilder.blasting(Ingredient.of(rawBlock), RecipeCategory.BUILDING_BLOCKS, storage, 6.3F, 900)
                                  .unlockedBy("has_raw_flesh_copper_block", has(rawBlock))
                                  .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "flesh_copper_block_from_blasting"));
        for (var input : java.util.List.of(MaledictItems.RAW_FLESH_COPPER, MaledictItems.TAINTED_FLESH_COPPER_ORE,
                                           MaledictItems.TWISTED_FLESH_COPPER_ORE)) {
            String name = input.getId().getPath();
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(input.get()), RecipeCategory.MISC, ingot, 0.7F, 200)
                                      .unlockedBy("has_" + name, has(input.get()))
                                      .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "flesh_copper_ingot_from_smelting_" + name));
            SimpleCookingRecipeBuilder.blasting(Ingredient.of(input.get()), RecipeCategory.MISC, ingot, 0.7F, 100)
                                      .unlockedBy("has_" + name, has(input.get()))
                                      .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "flesh_copper_ingot_from_blasting_" + name));
        }
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, storage)
                           .define('#', ingot).pattern("###").pattern("###").pattern("###")
                           .unlockedBy("has_flesh_copper_ingot", has(ingot)).save(recipes);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ingot, 9).requires(storage)
                              .unlockedBy("has_flesh_copper_block", has(storage))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "flesh_copper_ingot_from_block"));

        Item cut = MaledictItems.CUT_FLESH_COPPER.get();
        Item slab = MaledictItems.CUT_FLESH_COPPER_SLAB.get();
        Item stairs = MaledictItems.CUT_FLESH_COPPER_STAIRS.get();
        Item pillar = MaledictItems.FLESH_COPPER_PILLAR.get();
        Item grate = MaledictItems.FLESH_COPPER_GRATE.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, cut, 4)
                           .define('#', storage).pattern("##").pattern("##")
                           .unlockedBy("has_flesh_copper_block", has(storage)).save(recipes);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, pillar, 2)
                           .define('#', storage).pattern("#").pattern("#")
                           .unlockedBy("has_flesh_copper_block", has(storage)).save(recipes);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, grate, 4)
                           .define('#', storage).pattern(" # ").pattern("# #").pattern(" # ")
                           .unlockedBy("has_flesh_copper_block", has(storage)).save(recipes);
        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, MaledictItems.FLESH_COPPER_BULB.get(), 4)
                           .define('#', storage).define('B', Items.BLAZE_ROD).define('R', Items.REDSTONE)
                           .pattern(" # ").pattern("#B#").pattern(" R ")
                           .unlockedBy("has_flesh_copper_block", has(storage)).save(recipes);
        slab(recipes, RecipeCategory.BUILDING_BLOCKS, slab, cut);
        stairBuilder(stairs, Ingredient.of(cut)).unlockedBy("has_cut_flesh_copper", has(cut)).save(recipes);
        for (Item result : java.util.List.of(cut, pillar, grate)) {
            copperStonecutting(recipes, storage, result, 1);
        }
        for (Item source : java.util.List.of(storage, cut)) {
            copperStonecutting(recipes, source, slab, 2);
            copperStonecutting(recipes, source, stairs, 1);
        }
    }

    private void copperStonecutting(Consumer<FinishedRecipe> recipes, Item source, Item result, int count) {
        String name = getItemName(result) + "_from_" + getItemName(source) + "_stonecutting";
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(source), RecipeCategory.BUILDING_BLOCKS, result, count)
                               .unlockedBy("has_" + getItemName(source), has(source))
                               .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, name));
    }

    private void gloamAntimonyRecipes(Consumer<FinishedRecipe> recipes) {
        Item gem = MaledictItems.GLOAM_ANTIMONY.get();
        Item storage = MaledictItems.GLOAM_ANTIMONY_BLOCK.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, storage)
                           .define('#', gem).pattern("###").pattern("###").pattern("###")
                           .unlockedBy("has_gloam_antimony", has(gem)).save(recipes);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, gem, 9).requires(storage)
                              .unlockedBy("has_gloam_antimony_block", has(storage))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony_from_block"));

        var repair = antimonyRepair();
        repair.addItem(antimonyInfusion(recipes, Items.IRON_SWORD, MaledictItems.GLOAM_ANTIMONY_SWORD.get(), 2));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_PICKAXE, MaledictItems.GLOAM_ANTIMONY_PICKAXE.get(), 3));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_AXE, MaledictItems.GLOAM_ANTIMONY_AXE.get(), 3));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_SHOVEL, MaledictItems.GLOAM_ANTIMONY_SHOVEL.get(), 1));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_HOE, MaledictItems.GLOAM_ANTIMONY_HOE.get(), 2));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_HELMET, MaledictItems.GLOAM_ANTIMONY_HELMET.get(), 5));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_CHESTPLATE, MaledictItems.GLOAM_ANTIMONY_CHESTPLATE.get(), 8));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_LEGGINGS, MaledictItems.GLOAM_ANTIMONY_LEGGINGS.get(), 7));
        repair.addItem(antimonyInfusion(recipes, Items.IRON_BOOTS, MaledictItems.GLOAM_ANTIMONY_BOOTS.get(), 4));
        repair.build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/gloam_antimony"));

        MaledictItems.GLOAM_ANTIMONY_KNIFE.ifPresent(knife -> {
            Item ironKnife = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("farmersdelight", "iron_knife"));
            Consumer<FinishedRecipe> optional = recipe -> ConditionalRecipe.builder()
                                                                           .addCondition(new ModLoadedCondition("farmersdelight")).addRecipe(recipe)
                                                                           .build(recipes, recipe.getId());
            antimonyInfusion(optional, ironKnife, knife, 1);
            antimonyRepair().addItem(knife)
                            .build(optional, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_repair/gloam_antimony_knife"));
        });
    }

    private Item antimonyInfusion(Consumer<FinishedRecipe> recipes, Item input, Item output, int gems) {
        String path = ForgeRegistries.ITEMS.getKey(output).getPath();
        new SpiritInfusionRecipeBuilder(input, 1, output, 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY.get(), gems)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 2 * gems)
                .addSpirit(SpiritTypeRegistry.WICKED_SPIRIT, 2 * gems)
                .build(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/" + path));
        return output;
    }

    private SpiritRepairRecipeBuilder antimonyRepair() {
        // Use the bundled Malum version's diamond repair costs and recovery.
        return new SpiritRepairRecipeBuilder(0.5F, Ingredient.of(MaledictItems.GLOAM_ANTIMONY.get()), 2)
                .addSpirit(SpiritTypeRegistry.ARCANE_SPIRIT, 16)
                .addSpirit(SpiritTypeRegistry.EARTHEN_SPIRIT, 8);
    }

}
