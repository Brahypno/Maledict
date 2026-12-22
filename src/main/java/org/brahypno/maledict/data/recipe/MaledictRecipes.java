package org.brahypno.maledict.data.recipe;

import com.Polarice3.Goety.common.items.ModItems;
import com.sammy.malum.datagen.recipe.builder.RunicWorkbenchRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.SpiritInfusionRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.SpiritRepairRecipeBuilder;
import com.sammy.malum.datagen.recipe.builder.VoidFavorRecipeBuilder;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import com.sammy.malum.registry.common.item.MalumItems;
import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.priestess.EidolonOfTheHighPriestessItem;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowType;
import org.brahypno.maledict.registry.MaledictItems;
import vectorwing.farmersdelight.common.crafting.ingredient.ItemAbilityIngredient;
import vectorwing.farmersdelight.data.builder.CuttingBoardRecipeBuilder;


public final class MaledictRecipes extends RecipeProvider {
    public MaledictRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipes) {
        gloamAntimonyRecipes(recipes);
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
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MaledictItems.BLIGHTED_BEACON.get())
                .pattern("GGG").pattern("GSG").pattern("OOO")
                .define('G', MaledictItems.UMBRAL_SPIRITED_GLASS.get()).define('S', MaledictItems.BLIGHTED_STAR.get())
                .define('O', Items.CRYING_OBSIDIAN).unlockedBy("has_star", has(MaledictItems.BLIGHTED_STAR.get())).save(recipes);
        new SpiritInfusionRecipeBuilder(MalumItems.UNWINDING_CHAOS.get(), 1, MaledictItems.PITCH_BLACK_TOWER.get(), 1)
                .addExtraItem(MaledictItems.MNEMONIC_OBELISK.get(), 1)
                .addExtraItem(MaledictItems.UMBRAL_SPIRITED_GLASS.get(), 24)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 6)
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 1)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.UMBRAL_SPIRIT, 4)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pitch_black_tower"));
        new SpiritRepairRecipeBuilder(new SizedIngredient(Ingredient.of(MaledictItems.LUMENFALL_BISMUTH_INGOT.get()), 1), 1.0F)
                .withValidItem(MaledictItems.PITCH_BLACK_TOWER.get())
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pitch_black_tower"));
        new SpiritInfusionRecipeBuilder(Ingredient.of(Tags.Items.GLASS_BLOCKS), 16, MaledictItems.UMBRAL_SPIRITED_GLASS.get(), 16)
                .addExtraItem(Items.IRON_INGOT, 1)
                .addSpirit(MalumSpiritTypes.UMBRAL_SPIRIT, 2)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "umbral_spirited_glass"));
        new SpiritInfusionRecipeBuilder(MalumItems.CATALYST_LOBBER.get(), 1, MaledictItems.CANKERBRINGER.get(), 1)
                .addExtraItem(MalumItems.LIVING_FLESH.get(), 6)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 4)
                .addExtraItem(MalumItems.WARPING_ENGINE.get(), 1)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "canker_bringer"));

        // 融合意识与最小意识的肇始互为九合一、一分九。
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MalumItems.FUSED_CONSCIOUSNESS.get())
                              .requires(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get(), 9)
                              .unlockedBy("has_genesis_of_microconsciousness",
                                          has(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(
                                      Maledict.MODID,
                                      "fused_consciousness_from_genesis_of_microconsciousness"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,
                                         MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get(), 9)
                              .requires(MalumItems.FUSED_CONSCIOUSNESS.get())
                              .unlockedBy("has_fused_consciousness",
                                          has(MalumItems.FUSED_CONSCIOUSNESS.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(
                                      Maledict.MODID,
                                      "genesis_of_microconsciousness_from_fused_consciousness"));

        InvocationRecipes.build(recipes);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, MaledictItems.STRANGE_CRYSTAL_BLOCK.get())
                .pattern("##").pattern("##")
                .define('#', MalumBlocks.STRANGE_CRYSTAL.get())
                .unlockedBy("has_strange_crystal", has(MalumBlocks.STRANGE_CRYSTAL.get()))
                .save(recipes);
        if (ModList.get().isLoaded("farmersdelight")) {
            var pickaxes = CompoundIngredient.of(new ItemAbilityIngredient(ItemAbilities.PICKAXE_DIG).toVanilla(),
                    Ingredient.of(ItemTags.PICKAXES));
            CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(MaledictItems.STRANGE_CRYSTAL_BLOCK.get()),
                    pickaxes, MalumBlocks.STRANGE_CRYSTAL.get(), 4)
                    .save(recipes.withConditions(new ModLoadedCondition("farmersdelight")),
                            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "cutting/strange_crystal_block"));
        }
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.STICK, 2)
                .requires(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get())
                .unlockedBy("has_fallen_branches", has(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get()))
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "sticks_from_fallen_branches"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, MaledictItems.WITHERLIGHT_LAMP.get())
                .requires(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get())
                .requires(MaledictItems.WITHERLIGHT_MUSHROOM.get())
                .unlockedBy("has_witherlight_mushroom", has(MaledictItems.WITHERLIGHT_MUSHROOM.get()))
                .save(recipes);
        new SpiritInfusionRecipeBuilder(MalumItems.SOUL_STAINED_STEEL_AXE.get(), 1, MaledictItems.MELTFALL_AXE.get(), 1)
                .addExtraItem(MalumItems.BLIGHTED_GUNK.get(), 6)
                .addExtraItem(MalumItems.LIVING_FLESH.get(), 6)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 6)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 6)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "meltfall_axe"));

        // 腐枯凋灵的召唤材料：哭泣石两种 + 腐枯头颅。
        new SpiritInfusionRecipeBuilder(MalumItems.TAINTED_ROCK.get(), 4, MaledictItems.CRYING_TAINTED_ROCK.get(), 4)
                .addExtraItem(Items.CRYING_OBSIDIAN.asItem(), 4)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 6)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 4)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "crying_tainted_rock"));
        new SpiritInfusionRecipeBuilder(MalumItems.TWISTED_ROCK.get(), 4, MaledictItems.CRYING_TWISTED_ROCK.get(), 4)
                .addExtraItem(Items.CRYING_OBSIDIAN.asItem(), 4)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 6)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 4)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "crying_twisted_rock"));
        new SpiritInfusionRecipeBuilder(Items.WITHER_SKELETON_SKULL.asItem(), 1, MaledictItems.BLIGHTED_WITHER_SKULL.get(), 1)
                .addExtraItem(MalumItems.BLIGHTED_GUNK.get(), 6)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 6)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 6)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blighted_wither_skull"));

        // 伯爵的礼杖：图腾杖灌入虚空盐与扭曲石，风与水的精魂各 16。
        new SpiritInfusionRecipeBuilder(MalumItems.TOTEMIC_STAFF.get(), 1, MaledictItems.BARON_CEREMONIAL_STAFF.get(), 1)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 4)
                .addExtraItem(MalumItems.TWISTED_ROCK.get(), 4)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 16)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "baron_ceremonial_staff"));

        // 拘魂：封印由精炼灵魂石灌注而成；多余卷轴可以拆回纸。
        new SpiritInfusionRecipeBuilder(MalumItems.REFINED_SOULSTONE.get(), 1, MaledictItems.SOULBINDING_SEAL.get(), 1)
                .addExtraItem(MalumItems.HEX_ASH.get(), 4)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 4)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 16)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "soulbinding_seal"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.PAPER, 3)
                              .requires(MaledictItems.SOULBINDING_SCROLL.get())
                              .unlockedBy("has_soulbinding_scroll", has(MaledictItems.SOULBINDING_SCROLL.get()))
                              .save(recipes, ResourceLocation.fromNamespaceAndPath(
                                      Maledict.MODID, "paper_from_soulbinding_scroll"));

        new SpiritRepairRecipeBuilder(new SizedIngredient(Ingredient.of(MalumItems.SOUL_STAINED_STEEL_INGOT.get()), 2), 0.75f)
                .withValidItem(MaledictItems.MELTFALL_AXE.get())
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 8)
                .addSpirit(MalumSpiritTypes.EARTHEN_SPIRIT, 4)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 2)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "meltfall_axe"));

        new SpiritInfusionRecipeBuilder(MaledictItems.MELTFALL_AXE.get(), 1, MaledictItems.LOVER_AXE.get(), 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 6)
                .addExtraItem(MalumItems.FUSED_CONSCIOUSNESS.get(), 1)
                .addExtraItem(MalumItems.BLOCK_OF_NULL_SLATE.get(), 3)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 18)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 18)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 18)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 18)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "lover_axe"));

        new SpiritRepairRecipeBuilder(new SizedIngredient(Ingredient.of(MalumItems.MALIGNANT_PEWTER_INGOT.get()), 1), 1.0f)
                .withValidItem(MaledictItems.LOVER_AXE.get())
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 18)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 18)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 18)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 18)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "lover_axe"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MalumItems.MALIGNANT_LEAD.get())
                .requires(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get(), 9)
                .unlockedBy("has_malignant_lead_fragment", has(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get()))
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "malignant_lead_from_fragments"));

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

        new SpiritInfusionRecipeBuilder(Items.AMETHYST_SHARD, 4, MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 1)
                .addExtraItem(MalumItems.MALIGNANT_LEAD.get(), 1)
                .addExtraItem(MalumItems.AURIC_EMBERS.get(), 2)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 3)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 16)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "refracted_lead_bismuth_eutectic"));

        new VoidFavorRecipeBuilder(MalumItems.CTHONIC_GOLD_FRAGMENT.get(), MaledictItems.MALIGNANT_LEAD_FRAGMENT.get(), 1)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "malignant_lead_fragment"));

        lightwardArmorRecipes(recipes, MalumItems.SOUL_STAINED_STEEL_HELMET.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get(), "aufheben_lightward_helmet");
        lightwardArmorRecipes(recipes, MalumItems.SOUL_STAINED_STEEL_CHESTPLATE.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get(), "aufheben_lightward_chestplate");
        lightwardArmorRecipes(recipes, MalumItems.SOUL_STAINED_STEEL_LEGGINGS.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get(), "aufheben_lightward_leggings");
        lightwardArmorRecipes(recipes, MalumItems.SOUL_STAINED_STEEL_BOOTS.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get(), "aufheben_lightward_boots");

        for (SpiritArrowType arrowType : SpiritArrowType.values()) {
            ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, MaledictItems.getSpiritArrow(arrowType).get(), 1)
                               .define('S', arrowType.getSpiritType().getSpiritShard())
                               .define('#', Items.STICK)
                               .define('F', Items.FEATHER)
                               .pattern("S")
                               .pattern("#")
                               .pattern("F")
                               .unlockedBy("has_spirit", has(arrowType.getSpiritType().getSpiritShard()))
                               .save(recipes);
        }

        if (ModList.get().isLoaded("goety")) {
            var id = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "spirit_infusion/lunar_midheaven");
            var recipe = new SpiritInfusionRecipeBuilder(ModItems.SPIRIT_FABRIC.get(), 4, MaledictItems.LUNAR_MIDHEAVEN.get(), 1)
                    .addExtraItem(ModItems.DARK_FABRIC.get(), 2)
                    .addExtraItem(ModItems.OCCULT_FABRIC.get(), 2)
                    .addExtraItem(ModItems.VOID_ECHO.get(), 1)
                    .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 1)
                    .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 16)
                    .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 16)
                    .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 16)
                    .buildRecipe(id);
            recipes.withConditions(new ModLoadedCondition("goety")).accept(id, recipe, null);
        }

        new SpiritInfusionRecipeBuilder(MaledictItems.BLEEDING_EYE.get(), 1, MaledictItems.HANGMAN_FOOL.get(), 1)
                .addExtraItem(MalumItems.HEX_ASH.get(), 16)
                .addExtraItem(MalumItems.FUSED_CONSCIOUSNESS.get(), 8)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 8)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "hangman_fool"));

        new SpiritInfusionRecipeBuilder(MaledictItems.BLEEDING_EYE.get(), 1,
                                        MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get(), 1)
                .addExtraItem(MalumItems.SOULWOVEN_SILK.get(), 16)
                .addExtraItem(MalumItems.ASTRAL_WEAVE.get(), 16)
                .addExtraItem(MalumItems.RAW_BRILLIANCE.get(), 8)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                                                                      "eidolon_of_the_high_priestess"));

        // 蛋壳中的皇帝：一块光屑灌五槽各 4 枚蛋（1.20.1 那条配方也是五条同样的蛋条目，原样保留），
        // 三种后期精魂各 16。1.21 的 addExtraItem 收 TagKey，所以蛋照旧按标签写。
        new SpiritInfusionRecipeBuilder(MaledictItems.LIGHT_FRAGMENT.get(), 1,
                                       MaledictItems.EMPEROR_IN_THE_EGGSHELL.get(), 1)
                .addExtraItem(Tags.Items.EGGS, 4)
                .addExtraItem(Tags.Items.EGGS, 4)
                .addExtraItem(Tags.Items.EGGS, 4)
                .addExtraItem(Tags.Items.EGGS, 4)
                .addExtraItem(Tags.Items.EGGS, 4)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 16)
                // 1.21 的构建器自己拼 getRecipeSubfolder()，id 只写名字；照 1.20.1 写成
                // 「spirit_infusion/xxx」会落成 spirit_infusion/spirit_infusion/xxx。
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "emperor_in_the_eggshell"));

        new SpiritInfusionRecipeBuilder(
                DataComponentIngredient.of(true, EidolonOfTheHighPriestessItem.create(0)), EidolonOfTheHighPriestessItem.create(1))
                .addExtraItem(Items.NETHER_STAR, 2)
                .addExtraItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get(), 4)
                .addExtraItem(MalumItems.AURIC_EMBERS.get(), 8)
                .addExtraItem(MalumItems.MNEMONIC_FRAGMENT.get(), 8)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "eidolon_of_the_high_priestess_stage_1"));

        new SpiritInfusionRecipeBuilder(
                DataComponentIngredient.of(true, HangmanFoolItem.create(0)), HangmanFoolItem.create(1))
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY.get(), 8)
                .addExtraItem(MalumItems.MALIGNANT_LEAD.get(), 8)
                .addExtraItem(MalumItems.FUSED_CONSCIOUSNESS.get(), 8)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "hangman_fool_stage_1"));

        new SpiritInfusionRecipeBuilder(DataComponentIngredient.of(true, HangmanFoolItem.create(1)),
                                           HangmanFoolItem.create(2))
                .addExtraItem(MaledictItems.AGE_OF_ENLIGHTENMENT.get(), 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY_BLOCK.get(), 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 2)
                .addExtraItem(MalumItems.MNEMONIC_FRAGMENT.get(), 8)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 16)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "hangman_fool_stage_2"));

        new SpiritInfusionRecipeBuilder(
                DataComponentIngredient.of(true, HangmanFoolItem.create(2)), HangmanFoolItem.create(3))
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 4)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 6)
                .addExtraItem(MalumItems.FUSED_CONSCIOUSNESS.get(), 16)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 16)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.UMBRAL_SPIRIT, 8)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "hangman_fool_stage_3"));

        new SpiritInfusionRecipeBuilder(
                DataComponentIngredient.of(true, EidolonOfTheHighPriestessItem.create(1)), EidolonOfTheHighPriestessItem.create(2))
                .addExtraItem(MaledictItems.BLIGHTED_BEACON.get(), 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY_BLOCK.get(), 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 2)
                .addExtraItem(MalumItems.ASTRAL_WEAVE.get(), 16)
                .addExtraItem(MalumBlocks.STRANGE_CRYSTAL.get().asItem(), 16)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 64)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "eidolon_of_the_high_priestess_stage_2"));

        new SpiritInfusionRecipeBuilder(
                DataComponentIngredient.of(true, EidolonOfTheHighPriestessItem.create(2)), EidolonOfTheHighPriestessItem.create(3))
                .addExtraItem(MaledictItems.BLIGHTED_STAR.get(), 3)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 6)
                .addExtraItem(MalumItems.MNEMONIC_FRAGMENT.get(), 16)
                .addExtraItem(MalumItems.ASTRAL_WEAVE.get(), 16)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.UMBRAL_SPIRIT, 8)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "eidolon_of_the_high_priestess_stage_3"));

        new SpiritInfusionRecipeBuilder(MalumItems.EDGE_OF_DELIVERANCE.get(), 1, MaledictItems.INCURSUS_BLADE.get(), 1)
                .addExtraItem(Items.NETHER_STAR, 6)
                .addExtraItem(MalumItems.FUSED_CONSCIOUSNESS.get(), 6)
                .addExtraItem(Items.ENDER_EYE, 6)
                .addExtraItem(MalumSpiritTypes.UMBRAL_SPIRIT.getSpiritShard(), 1)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.EARTHEN_SPIRIT, 64)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 64)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "incursus_blade"));

        new SpiritRepairRecipeBuilder(new net.neoforged.neoforge.common.crafting.SizedIngredient(Ingredient.of(Items.NETHER_STAR), 1), 1.0f)
                .withValidItem(MaledictItems.INCURSUS_BLADE.get())
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 4)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 4)
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 4)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 4)
                .addSpirit(MalumSpiritTypes.EARTHEN_SPIRIT, 4)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 4)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "incursus_blade"));

        new SpiritInfusionRecipeBuilder(MalumItems.BRILLIANT_OBELISK.get(), 1, MaledictItems.MNEMONIC_OBELISK.get(), 1)
                .addExtraItem(MalumItems.MNEMONIC_FRAGMENT.get(), 2)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 2)
                .addExtraItem(MalumItems.BLOCK_OF_NULL_SLATE.get(), 2)
                .addExtraItem(MalumItems.SOULWOOD_PLANKS.get(), 2)
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 16)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "mnemonic_obelisk"));

        new SpiritInfusionRecipeBuilder(MalumItems.RUNEWOOD_OBELISK.get(), 1, MaledictItems.SOULWOOD_OBELISK.get(), 1)
                .addExtraItem(MalumItems.MALIGNANT_LEAD.get(), 2)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 2)
                .addExtraItem(MalumItems.SOULWOOD_PLANKS.get(), 2)
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 8)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 8)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "soulwood_obelisk"));

        new SpiritInfusionRecipeBuilder(MalumItems.SOULWOOD_LOG.get(), 3, MaledictItems.REMEMBRANCE_BOW.get(), 1)
                .addExtraItem(MalumItems.WARP_FLUX.get(), 11)
                .addExtraItem(MalumItems.ASTRAL_WEAVE.get(), 11)
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 11)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "remembrance_bow"));

        new SpiritRepairRecipeBuilder(new net.neoforged.neoforge.common.crafting.SizedIngredient(Ingredient.of(MalumItems.SOULWOOD_LOG.get()), 1), 1.0f)
                .withValidItem(MaledictItems.REMEMBRANCE_BOW.get())
                .addSpirit(MalumSpiritTypes.AERIAL_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.SACRED_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.AQUEOUS_SPIRIT, 11)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "remembrance_bow"));

        new SpiritInfusionRecipeBuilder(MaledictItems.REMEMBRANCE_BOW.get(), 1, MaledictItems.ELEGY_BOW.get(), 1)
                .addExtraItem(MalumItems.NULL_SLATE.get(), 11)
                .addExtraItem(MalumItems.VOID_SALTS.get(), 11)
                .addExtraItem(MalumItems.MALIGNANT_PEWTER_INGOT.get(), 2)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 11)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "elegy_bow"));

        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_WOODEN, MaledictItems.RUNE_OF_SATIATION.get(), 1)
                .setPrimaryInput(MalumItems.RUNEWOOD_LOG.get(), 4)
                .setSecondaryInput(MalumSpiritTypes.SACRED_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "rune_of_satiation"));

        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_WOODEN, MaledictItems.RUNE_OF_DECAY.get(), 1)
                .setPrimaryInput(MalumItems.RUNEWOOD_LOG.get(), 4)
                .setSecondaryInput(MalumSpiritTypes.WICKED_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "rune_of_decay"));

        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_WOODEN, MaledictItems.RUNE_OF_THE_PACK.get(), 1)
                .setPrimaryInput(MalumItems.SOULWOOD_LOG.get(), 4)
                .setSecondaryInput(MalumSpiritTypes.WICKED_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "rune_of_the_pack"));

        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_WOODEN, MaledictItems.RUNE_OF_RIPENING.get(), 1)
                .setPrimaryInput(MalumItems.SOULWOOD_LOG.get(), 4)
                .setSecondaryInput(MalumSpiritTypes.SACRED_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "rune_of_ripening"));

        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_GENERIC, MaledictItems.RUNE_OF_STAGNANT_EVOLUTION.get(), 1)
                .setPrimaryInput(MalumItems.MALIGNANT_PEWTER_INGOT.get(), 2)
                .setSecondaryInput(MalumItems.FUSED_CONSCIOUSNESS.get(), 2)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "rune_of_stagnant_evolution"));

        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_GENERIC, MaledictItems.RUNE_OF_ROTTEN_BONE.get(), 1)
                .setPrimaryInput(MalumItems.MALIGNANT_PEWTER_INGOT.get(), 2)
                .setSecondaryInput(MalumItems.LIVING_FLESH.get(), 64)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "rune_of_rotten_bone"));

        // 4 tainted_rock + 16 幽影精魂：Malum 污染石档的模子（例如 rune_of_culling 就是 16 邪恶精魂），
        // 成本差异全在幽影精魂比基础精魂稀有多少上。
        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_STONE, MaledictItems.RUNE_OF_MELANCHOLIA.get(), 1)
                .setPrimaryInput(MalumItems.TAINTED_ROCK.get(), 4)
                .setSecondaryInput(MalumSpiritTypes.UMBRAL_SPIRIT, 16)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "rune_of_melancholia"));

        // 4 null_slate + 32 幽影精魂：Malum 虚空档的模子（那一档都是 16 枚基础精魂），翻倍的精魂
        // 换的是「幽影精魂比基础精魂稀有得多」，与抑郁符文同档、同为这一档里最贵的一枚。
        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_VOID, MaledictItems.RUNE_OF_BLISS.get(), 1)
                .setPrimaryInput(MalumItems.NULL_SLATE.get(), 4)
                .setSecondaryInput(MalumSpiritTypes.UMBRAL_SPIRIT, 32)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "rune_of_bliss"));

        new RunicWorkbenchRecipeBuilder(com.sammy.malum.registry.common.MalumSoundEvents.RUNIC_WORKBENCH_SHAPES_RUNE_GENERIC, MaledictItems.RUNE_OF_THE_FALLEN.get(), 1)
                .setPrimaryInput(MalumItems.MALIGNANT_PEWTER_INGOT.get(), 2)
                .setSecondaryInput(MalumItems.AURIC_EMBERS.get(), 64)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(
                        Maledict.MODID, "rune_of_the_fallen"));

        new SpiritRepairRecipeBuilder(new net.neoforged.neoforge.common.crafting.SizedIngredient(Ingredient.of(MalumItems.NULL_SLATE.get()), 1), 1.0f)
                .withValidItem(MaledictItems.ELEGY_BOW.get())
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 11)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 11)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "elegy_bow"));
    }

    private static void lightwardArmorRecipes(RecipeOutput recipes, Item soulStainedSteel,
                                              Item lightward, String name) {
        new SpiritInfusionRecipeBuilder(soulStainedSteel, 1, lightward, 1)
                .addExtraItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get(), 3)
                .addExtraItem(Items.NETHER_STAR, 1)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 16)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, name));
        new SpiritRepairRecipeBuilder(new SizedIngredient(Ingredient.of(
                MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get()), 1), 1.0f)
                .withValidItem(lightward)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 32)
                .addSpirit(MalumSpiritTypes.ELDRITCH_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.INFERNAL_SPIRIT, 16)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, name));
    }


    private void gloamAntimonyRecipes(RecipeOutput recipes) {
        Item gem = MaledictItems.GLOAM_ANTIMONY.get();
        Item storage = MaledictItems.GLOAM_ANTIMONY_BLOCK.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, storage)
                .define('#', gem).pattern("###").pattern("###").pattern("###")
                .unlockedBy("has_gloam_antimony", has(gem)).save(recipes);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, gem, 9).requires(storage)
                .unlockedBy("has_gloam_antimony_block", has(storage))
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony_from_block"));

        var repair = antimonyRepair();
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_SWORD, MaledictItems.GLOAM_ANTIMONY_SWORD.get(), 2));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_PICKAXE, MaledictItems.GLOAM_ANTIMONY_PICKAXE.get(), 3));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_AXE, MaledictItems.GLOAM_ANTIMONY_AXE.get(), 3));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_SHOVEL, MaledictItems.GLOAM_ANTIMONY_SHOVEL.get(), 1));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_HOE, MaledictItems.GLOAM_ANTIMONY_HOE.get(), 2));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_HELMET, MaledictItems.GLOAM_ANTIMONY_HELMET.get(), 5));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_CHESTPLATE, MaledictItems.GLOAM_ANTIMONY_CHESTPLATE.get(), 8));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_LEGGINGS, MaledictItems.GLOAM_ANTIMONY_LEGGINGS.get(), 7));
        repair.withValidItem(antimonyInfusion(recipes, Items.IRON_BOOTS, MaledictItems.GLOAM_ANTIMONY_BOOTS.get(), 4));
        repair.save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony"));

        if (MaledictItems.GLOAM_ANTIMONY_KNIFE.isBound()) {
            Item knife = MaledictItems.GLOAM_ANTIMONY_KNIFE.get();
            Item ironKnife = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("farmersdelight", "iron_knife"));
            RecipeOutput optional = recipes.withConditions(new ModLoadedCondition("farmersdelight"));
            antimonyInfusion(optional, ironKnife, knife, 1);
            antimonyRepair().withValidItem(knife)
                    .save(optional, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony_knife"));
        }
    }

    private Item antimonyInfusion(RecipeOutput recipes, Item input, Item output, int gems) {
        String path = BuiltInRegistries.ITEM.getKey(output).getPath();
        new SpiritInfusionRecipeBuilder(input, 1, output, 1)
                .addExtraItem(MaledictItems.GLOAM_ANTIMONY.get(), gems)
                .addSpirit(MalumSpiritTypes.EARTHEN_SPIRIT, 2 * gems)
                .addSpirit(MalumSpiritTypes.WICKED_SPIRIT, 2 * gems)
                .save(recipes, ResourceLocation.fromNamespaceAndPath(Maledict.MODID, path));
        return output;
    }

    private SpiritRepairRecipeBuilder antimonyRepair() {
        // Use the bundled Malum version's diamond repair costs and recovery.
        return new SpiritRepairRecipeBuilder(new SizedIngredient(Ingredient.of(MaledictItems.GLOAM_ANTIMONY.get()), 2), 0.5F)
                .addSpirit(MalumSpiritTypes.ARCANE_SPIRIT, 16)
                .addSpirit(MalumSpiritTypes.EARTHEN_SPIRIT, 16);
    }
}
