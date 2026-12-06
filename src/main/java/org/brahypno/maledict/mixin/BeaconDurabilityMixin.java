package org.brahypno.maledict.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import org.brahypno.maledict.common.beacon.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

// Forge's damageItem hook belongs to the item implementation; a field affecting arbitrary equipment needs the shared roll.
@Mixin(ItemStack.class)
abstract class BeaconDurabilityMixin {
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
