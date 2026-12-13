package org.brahypno.maledict.mixin.goety;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.compat.goety.GoetyEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = DarkWand.class, remap = false)
public abstract class WandMixin {
    // CastMagicEvent runs before cost and eligibility checks. Goety exposes no post-cast event.
    @WrapOperation(method = {"use", "finishUsingItem", "m_7203_", "m_5922_"}, at = @At(value = "INVOKE",
            target = "Lcom/Polarice3/Goety/common/items/magic/DarkWand;MagicResults(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)V"))
    private void maledict$cast(DarkWand wand, ItemStack stack, Level level, LivingEntity caster,
                               ISpell spell, Operation<Void> original) {
        GoetyEvents.cast(caster, spell, () -> original.call(wand, stack, level, caster, spell));
    }
}
