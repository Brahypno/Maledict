package org.brahypno.maledict.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import org.brahypno.maledict.common.beacon.*;
import org.brahypno.maledict.common.item.equipment.lightward.LightwardSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

// Forge's damageItem hook belongs to the item implementation; a field affecting arbitrary equipment needs the shared roll.
@Mixin(ItemStack.class)
abstract class BeaconDurabilityMixin {
    // damageItem runs before Unbreaking and misses direct hurt calls. setDamage runs too late:
    // vanilla tests the unclamped local for breakage. Limit the amount stored after Unbreaking.
    @ModifyVariable(method = "hurt", at = @At("STORE"), argsOnly = true, index = 1)
    private int maledict$retainLastPoint(int amount) {
        ItemStack stack = (ItemStack) (Object) this;
        if (amount <= 0 || !LightwardSet.retainsLastPoint(stack)) return amount;
        return Math.min(amount, Math.max(0, stack.getMaxDamage() - stack.getDamageValue() - 1));
    }

    @ModifyVariable(method="hurt",at=@At("HEAD"),argsOnly=true,ordinal=0)
    private int maledict$durability(int amount,int original,RandomSource random,ServerPlayer player) {
        if (player==null || amount<=0) return amount;
        int rank=BeaconPowers.strength(player,BlightedBeacon.Power.DECAY);
        if (rank==0) return amount;
        int kept=0;
        for(int i=0;i<amount;i++) if (random.nextInt(rank+1)==0) kept++;
        return kept;
    }
}
