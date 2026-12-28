package org.brahypno.maledict.mixin;

import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.brahypno.maledict.common.enchantment.Blindsky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;

// Apotheosis overrides both methods. Its private list method also uses the vanilla SRG name.
@Pseudo
@Mixin(value = EnchantmentMenu.class, targets = "dev.shadowsoffire.apotheosis.ench.table.ApothEnchantmentMenu", remap = false)
public abstract class BlindskyMenuMixin {
    @Unique private boolean maledict$committing;
    @Unique private Set<Enchantment> maledict$excluded = Set.of();

    @Inject(method = {"clickMenuButton", "m_6366_"}, at = @At("HEAD"))
    private void maledict$begin(CallbackInfoReturnable<Boolean> cir) {
        maledict$committing = true;
    }

    @Inject(method = {"clickMenuButton", "m_6366_"}, at = @At("RETURN"))
    private void maledict$end(CallbackInfoReturnable<Boolean> cir) {
        maledict$committing = false;
    }

    @ModifyArg(method = {"getEnchantmentList", "m_39471_"}, require = 0, index = 7,
            at = @At(value = "INVOKE", target = "Ldev/shadowsoffire/apotheosis/ench/table/RealEnchantmentHelper;selectEnchantment(Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/item/ItemStack;IFFFZLjava/util/Set;)Ljava/util/List;"))
    private Set<Enchantment> maledict$rememberBlacklist(Set<Enchantment> excluded) {
        maledict$excluded = excluded;
        return excluded;
    }

    @Inject(method = {"getEnchantmentList", "m_39471_"}, at = @At("RETURN"), cancellable = true)
    private void maledict$roll(ItemStack stack, int slot, int level, CallbackInfoReturnable<List<EnchantmentInstance>> cir) {
        EnchantmentMenu menu = (EnchantmentMenu) (Object) this;
        if (Blindsky.active(menu)) {
            cir.setReturnValue(Blindsky.roll(menu, stack, slot, cir.getReturnValue().size(), maledict$excluded, maledict$committing));
            maledict$committing = false;
        }
    }
}
