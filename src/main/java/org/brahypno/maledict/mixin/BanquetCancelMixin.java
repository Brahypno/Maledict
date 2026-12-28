package org.brahypno.maledict.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import io.redspace.ironsspellbooks.api.magic.IMagicManager;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.server.level.ServerPlayer;
import org.brahypno.maledict.compat.irons.Banquet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// Releasing the key after a successful channel adds cooldown outside AbstractSpell.castSpell.
@Pseudo
@Mixin(targets = {"io.redspace.ironsspellbooks.network.ServerboundCancelCast",
        "io.redspace.ironsspellbooks.network.casting.CancelCastPacket"}, remap = false)
abstract class BanquetCancelMixin {
    @WrapWithCondition(method = "cancelCast", at = @At(value = "INVOKE",
            target = "Lio/redspace/ironsspellbooks/api/magic/IMagicManager;addCooldown(Lnet/minecraft/server/level/ServerPlayer;Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Lio/redspace/ironsspellbooks/api/spells/CastSource;)V"))
    private static boolean maledict$channelEnd(IMagicManager manager, ServerPlayer player, AbstractSpell spell, CastSource source) {
        return !Banquet.cutChannel(player, spell, source);
    }
}
