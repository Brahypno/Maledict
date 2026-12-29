package org.brahypno.maledict.common.impetus;

import com.google.gson.JsonObject;
import com.sammy.malum.common.recipe.SpiritRepairRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.brahypno.maledict.registry.MaledictRecipeTypes;

import java.util.List;

public final class MineralRepair extends SpiritRepairRecipe {
    public final ResourceLocation material;

    MineralRepair(ResourceLocation id, ResourceLocation material, int spirits) {
        super(id, 1, List.of(Minerals.CRACKED.get()), MineralRecipes.part("cthonic_gold_fragment", 2),
                MineralRecipes.spirits(spirits));
        this.material = material;
    }

    @Override public boolean doesInputMatch(ItemStack input) {
        return input.is(Minerals.CRACKED.get()) && material.equals(Minerals.material(input));
    }

    @Override public RecipeSerializer<?> getSerializer() { return MaledictRecipeTypes.MINERAL_REPAIR.get(); }

    public static final class Serializer implements RecipeSerializer<MineralRepair> {
        public MineralRepair fromJson(ResourceLocation id, JsonObject json) {
            return new MineralRepair(id, ResourceLocation.parse(json.get("material").getAsString()),
                    MineralProfile.cost(json, "spirits", 1, 64, 16));
        }

        public MineralRepair fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new MineralRepair(id, buf.readResourceLocation(), buf.readVarInt());
        }

        public void toNetwork(FriendlyByteBuf buf, MineralRepair recipe) {
            buf.writeResourceLocation(recipe.material);
            buf.writeVarInt(recipe.spirits.get(0).count);
        }
    }
}
