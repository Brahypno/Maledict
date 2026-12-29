package org.brahypno.maledict.mixin.client;

import com.sammy.malum.common.recipe.SpiritRepairRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.common.impetus.MineralRepair;
import org.brahypno.maledict.common.impetus.Minerals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Pseudo
@Mixin(targets = "com.sammy.malum.compability.jei.categories.SpiritRepairRecipeCategory", remap = false)
abstract class MineralRepairCategoryMixin {
    @ModifyVariable(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lcom/sammy/malum/common/recipe/SpiritRepairRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
            at = @At("STORE"), index = 4)
    private List<ItemStack> maledict$material(List<ItemStack> inputs, IRecipeLayoutBuilder builder,
                                              SpiritRepairRecipe recipe, IFocusGroup focus) {
        return recipe instanceof MineralRepair repair
                ? List.of(Minerals.stack(Minerals.CRACKED.get(), repair.material)) : inputs;
    }
}
