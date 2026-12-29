package org.brahypno.maledict.mixin;

import com.sammy.malum.common.recipe.SpiritRepairRecipe;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.common.impetus.Minerals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpiritRepairRecipe.class, remap = false)
abstract class ImpetusRepairMixin {
    @Inject(method = "getRepairRecipeOutput", at = @At("HEAD"), cancellable = true)
    private static void maledict$restore(ItemStack input, CallbackInfoReturnable<ItemStack> cir) {
        if (!input.is(Minerals.CRACKED.get())) return;
        var id = Minerals.material(input);
        if (id != null) cir.setReturnValue(Minerals.stack(Minerals.WHOLE.get(), id).copyWithCount(input.getCount()));
    }
}
