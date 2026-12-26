package org.brahypno.maledict.client.jei;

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
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictItems;

final class OfferingCategory implements IRecipeCategory<OfferingDisplay> {
    static final RecipeType<OfferingDisplay> TYPE = RecipeType.create(Maledict.MODID, "offering", OfferingDisplay.class);
    private final IDrawable icon;

    OfferingCategory(IGuiHelper helper) {
        icon = helper.createDrawableItemStack(MaledictItems.OFFERING_PEDESTAL.get().getDefaultInstance());
    }

    @Override public RecipeType<OfferingDisplay> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.maledict.offering.title"); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 166; }
    @Override public int getHeight() { return 116; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, OfferingDisplay page, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 75, 36).setStandardSlotBackground().addItemStacks(page.center());
        if (page.needsSeal())
            builder.addSlot(RecipeIngredientRole.INPUT, 21, 36).setStandardSlotBackground()
                    .addItemStack(MaledictItems.SOULBINDING_SEAL.get().getDefaultInstance());
    }

    @Override
    public void draw(OfferingDisplay page, IRecipeSlotsView slots, GuiGraphics gui, double x, double y) {
        var font = Minecraft.getInstance().font;
        var wood = Component.translatable("jei.maledict.offering." + (page.soulwood() ? "soulwood" : "runewood"));
        var order = Component.translatable("jei.maledict.offering." + (page.invocation() ? "invoke" : "bind"));
        gui.drawString(font, wood, 2, 2, 0x422859, false);
        gui.drawWordWrap(font, order, 2, 13, 162, 0x363342);
        icon.draw(gui, 75, 53);
        if (page.needsSeal()){
            icon.draw(gui, 21, 53);
            gui.drawString(font, Component.translatable("jei.maledict.offering.side"), 4, 69, 0x422859, false);
        }
        gui.drawString(font, Component.translatable("jei.maledict.offering.center"), 68, 69, 0x422859, false);
        gui.drawWordWrap(font, page.result(), 2, 82, 162, 0x363342);
    }
}
