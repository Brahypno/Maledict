package org.brahypno.maledict.mixin.client;

import com.sammy.malum.common.spiritrite.TotemicRiteType;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import org.brahypno.maledict.client.jei.OfferingDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.sammy.malum.compability.jei.categories.SpiritRiteRecipeCategory", remap = false)
public abstract class OfferingRiteCategoryMixin {
    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcom/sammy/malum/common/spiritrite/TotemicRiteType;Lmezz/jei/api/recipe/IFocusGroup;)V",
            at = @At("RETURN"))
    private void maledict$addOfferings(IRecipeLayoutBuilder builder, TotemicRiteType rite,
                                       IFocusGroup focuses, CallbackInfo ci) {
        if (rite instanceof OfferingDisplay page)
            page.addOfferings(builder);
    }
}
