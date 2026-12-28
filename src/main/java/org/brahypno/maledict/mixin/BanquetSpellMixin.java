package org.brahypno.maledict.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.compat.irons.Banquet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// See docs/design/ephemeral-banquet.md for the missing hooks in both supported Iron versions.
@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.api.spells.AbstractSpell", remap = false)
abstract class BanquetSpellMixin {
    @ModifyExpressionValue(method = "canBeCastedBy", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I"))
    private int maledict$check(int cost, @Local(argsOnly = true) Player player, @Local(argsOnly = true) CastSource source) {
        return Banquet.checkCost(player, source, cost);
    }

    @ModifyExpressionValue(method = "attemptInitiateCast", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getEffectiveCastTime(ILnet/minecraft/world/entity/LivingEntity;)I"))
    private int maledict$prepare(int ticks, @Local(argsOnly = true) Player player, @Local(argsOnly = true) CastSource source) {
        return Banquet.prepare(player, (AbstractSpell) (Object) this, source, ticks);
    }

    @ModifyExpressionValue(method = "castSpell", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;getManaCost(I)I"))
    private int maledict$cost(int cost, @Local(argsOnly = true) ServerPlayer player) {
        return Banquet.releaseCost(player, (AbstractSpell) (Object) this, cost);
    }

    @WrapMethod(method = "castSpell")
    private void maledict$release(Level level, int rank, ServerPlayer player, CastSource source, boolean cooldown,
                                  Operation<Void> original) {
        Banquet.release(player, (AbstractSpell) (Object) this, source, cooldown,
                apply -> original.call(level, rank, player, source, apply));
    }

    @Inject(method = "onRecastFinished", at = @At("HEAD"), cancellable = true)
    private void maledict$recast(CallbackInfo ci, @Local(argsOnly = true) RecastInstance recast) {
        if (Banquet.cut(recast)) ci.cancel();
    }
}
