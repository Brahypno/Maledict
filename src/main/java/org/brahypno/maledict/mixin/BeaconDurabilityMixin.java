package org.brahypno.maledict.mixin;

import org.brahypno.maledict.common.item.equipment.lightward.LightwardSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.maledict.common.beacon.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

// The NeoForge damageItem hook belongs to each item implementation. There is no common durability event.
@Mixin(ItemStack.class)
abstract class BeaconDurabilityMixin {
    @ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
                    at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int maledict$durability(int amount, int original, ServerLevel level, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player) || amount <= 0) return amount;
        int rank=BeaconPowers.strength(player,BlightedBeacon.Power.DECAY);
        if (rank==0) return amount;
        int kept=0;
        for (int i = 0; i < amount; i++) if (player.getRandom().nextInt(rank + 1) == 0) kept++;
        return kept;
    }

    // Item.damageItem precedes Unbreaking. setDamageValue is too late because breakage uses
    // the local damage total. Clamp the amount stored after processDurabilityChange only.
    @ModifyVariable(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V",
            at = @At(value = "STORE", ordinal = 1), index = 1, argsOnly = true)
    private int maledict$retainLastPoint(int amount) {
        ItemStack stack = (ItemStack) (Object) this;
        if (amount <= 0 || !LightwardSet.retainsLastPoint(stack)) return amount;
        return Math.min(amount, Math.max(0, stack.getMaxDamage() - stack.getDamageValue() - 1));
    }
}
