package org.brahypno.maledict.client.jei;

import com.sammy.malum.client.screen.codex.ArcanaCodexHelper;
import com.sammy.malum.registry.common.item.ItemRegistry;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.ritual.invocation.InvocationRite;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingRite;
import org.brahypno.maledict.registry.MaledictItems;

final class OfferingCategory implements IRecipeCategory<OfferingDisplay> {
    static final RecipeType<OfferingDisplay> TYPE = RecipeType.create(Maledict.MODID, "offering", OfferingDisplay.class);
    private final IDrawable icon;
    private final IDrawable parchment;

    OfferingCategory(IGuiHelper helper) {
        parchment = helper.createDrawable(ResourceLocation.fromNamespaceAndPath("malum",
                "textures/gui/spirit_rite_jei.png"), 0, 0, 142, 183);
        icon = helper.createDrawableItemStack(MaledictItems.OFFERING_PEDESTAL.get().getDefaultInstance());
    }

    @Override public RecipeType<OfferingDisplay> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.maledict.offering.title"); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 142; }
    @Override public int getHeight() { return 185; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, OfferingDisplay page, IFocusGroup focuses) {
        var spirits = page.invocation() ? InvocationRite.get().spirits : SoulbindingRite.get().spirits;
        for (int index = 0; index < spirits.size(); index++) {
            builder.addSlot(RecipeIngredientRole.CATALYST, 63, 81 - index * 20)
                    .addItemStack(spirits.get(index).spiritShard.get().getDefaultInstance());
        }
        var base = page.soulwood() ? ItemRegistry.SOULWOOD_TOTEM_BASE : ItemRegistry.RUNEWOOD_TOTEM_BASE;
        builder.addSlot(RecipeIngredientRole.CATALYST, 63, 101).addItemStack(base.get().getDefaultInstance());
        builder.addSlot(RecipeIngredientRole.INPUT, 63, 121).addItemStacks(page.center());
        if (page.needsSeal())
            builder.addSlot(RecipeIngredientRole.INPUT, 27, 121)
                    .addItemStack(MaledictItems.SOULBINDING_SEAL.get().getDefaultInstance());
    }

    @Override
    public void draw(OfferingDisplay page, IRecipeSlotsView slots, GuiGraphics gui, double x, double y) {
        parchment.draw(gui);
        icon.draw(gui, 63, 139);
        if (page.needsSeal())
            icon.draw(gui, 27, 139);
        var font = Minecraft.getInstance().font;
        ArcanaCodexHelper.renderText(gui, page.result(), 71 - font.width(page.result()) / 2, 160);
    }
}
