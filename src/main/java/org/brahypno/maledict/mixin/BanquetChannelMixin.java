package org.brahypno.maledict.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import org.brahypno.maledict.compat.irons.Banquet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// Continuous spells bypass canBeCastedBy for the two-pulse affordability check.
@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.capabilities.magic.MagicManager", remap = false)
abstract class BanquetChannelMixin {
    @ModifyExpressionValue(method = "lambda$tick$0", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I"))
    private int maledict$channel(int cost, @Local ServerPlayer player) {
        return Banquet.channelCost(player, cost);
    }
}
