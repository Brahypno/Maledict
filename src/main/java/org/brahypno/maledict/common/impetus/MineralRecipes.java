package org.brahypno.maledict.common.impetus;

import com.google.gson.JsonObject;
import com.sammy.malum.common.recipe.SpiritFocusingRecipe;
import com.sammy.malum.common.recipe.SpiritInfusionRecipe;
import com.sammy.malum.core.systems.recipe.SpiritWithCount;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.registries.ForgeRegistries;
import team.lodestar.lodestone.systems.recipe.IngredientWithCount;

import java.util.List;
import java.util.Map;
import java.util.Objects;

record MineralRecipes(ResourceLocation material, MineralProfile profile, JsonObject stages,
                      Map<ResourceLocation, Recipe<?>> recipes) {
    static IngredientWithCount part(String name, int amount) {
        var item = ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("malum", name));
        return new IngredientWithCount(Ingredient.of(Objects.requireNonNull(item)), amount);
    }

    static List<SpiritWithCount> spirits(int n) {
        return List.of(new SpiritWithCount(SpiritTypeRegistry.EARTHEN_SPIRIT, n),
                new SpiritWithCount(SpiritTypeRegistry.INFERNAL_SPIRIT, n));
    }

    private Ingredient matching(Item item) {
        var tag = new CompoundTag();
        tag.putString("Material", material.toString());
        return PartialNBTIngredient.of(item, tag);
    }

    ResourceLocation id(String stage) {
        return ResourceLocation.fromNamespaceAndPath("maledict", "dynamic_impetus/" +
                material.getNamespace() + "/" + material.getPath() + "/" + stage);
    }

    void generate(MineralDefinition definition, Ingredient product, ItemStack result) {
        MineralProfile.check(stages, "infusion", "focusing", "repair", "smelting", "blasting");
        recipes.putIfAbsent(definition.id(), definition);
        var powder = Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse("forge:gunpowder")));
        add("infusion", new SpiritInfusionRecipe(id("infusion"), part("alchemical_impetus", 1), false,
                Minerals.stack(Minerals.WHOLE.get(), material), spirits(profile.infusion()),
                List.of(new IngredientWithCount(powder, 4), part("cthonic_gold", 1),
                        new IngredientWithCount(product, profile.materialCost()))));
        add("focusing", new SpiritFocusingRecipe(id("focusing"), profile.time(), profile.damage(),
                matching(Minerals.WHOLE.get()), Minerals.stack(Minerals.NODE.get(), material).copyWithCount(profile.count()),
                spirits(profile.focusing())));
        add("repair", new MineralRepair(id("repair"), material, profile.repair()));
        add("smelting", new SmeltingRecipe(id("smelting"), "", CookingBookCategory.MISC,
                matching(Minerals.NODE.get()), result, 0.25f, 200));
        add("blasting", new BlastingRecipe(id("blasting"), "", CookingBookCategory.MISC,
                matching(Minerals.NODE.get()), result.copy(), 0.25f, 100));
    }

    private void add(String stage, Recipe<?> recipe) {
        if (stages.has(stage)) {
            var value = stages.getAsJsonPrimitive(stage);
            if (value.isBoolean() ? !value.getAsBoolean() : recipes.containsKey(ResourceLocation.parse(value.getAsString())))
                return;
        }
        recipes.putIfAbsent(recipe.getId(), recipe);
    }
}
