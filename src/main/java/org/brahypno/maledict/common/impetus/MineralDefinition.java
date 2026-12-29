package org.brahypno.maledict.common.impetus;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.registry.MaledictRecipeTypes;

import java.util.List;

// Travel with the recipe packet so a reload replaces the display catalog and recipes together.
public record MineralDefinition(ResourceLocation id, ResourceLocation material, Item product,
                                String translation, List<Integer> palette) implements Recipe<Container> {
    @Override public ResourceLocation getId() { return id; }
    @Override public boolean matches(Container container, Level level) { return false; }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public boolean isSpecial() { return true; }
    @Override public ItemStack assemble(Container container, RegistryAccess access) { return ItemStack.EMPTY; }
    @Override public ItemStack getResultItem(RegistryAccess access) { return ItemStack.EMPTY; }
    @Override public RecipeSerializer<?> getSerializer() { return MaledictRecipeTypes.MINERAL_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return MaledictRecipeTypes.MINERAL.get(); }

    public static final class Serializer implements RecipeSerializer<MineralDefinition> {
        public MineralDefinition fromJson(ResourceLocation id, JsonObject json) {
            throw new IllegalArgumentException("Use impetus_materials for mineral definitions");
        }

        public MineralDefinition fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new MineralDefinition(id, buf.readResourceLocation(), buf.readItem().getItem(),
                    buf.readUtf(), buf.readList(b -> b.readInt()));
        }

        public void toNetwork(FriendlyByteBuf buf, MineralDefinition definition) {
            buf.writeResourceLocation(definition.material);
            buf.writeItem(new ItemStack(definition.product));
            buf.writeUtf(definition.translation);
            buf.writeCollection(definition.palette, (b, color) -> b.writeInt(color));
        }
    }
}
