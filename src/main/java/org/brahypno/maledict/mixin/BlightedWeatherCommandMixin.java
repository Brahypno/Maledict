package org.brahypno.maledict.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.WeatherCommand;
import net.minecraft.server.level.ServerLevel;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Vanilla hardcodes overworld() after command parsing. CommandEvent cannot change that target.
@Mixin(WeatherCommand.class)
abstract class BlightedWeatherCommandMixin {
    @ModifyExpressionValue(method = {"setClear", "setRain", "setThunder"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/MinecraftServer;overworld()Lnet/minecraft/server/level/ServerLevel;"))
    private static ServerLevel maledict$weatherLevel(ServerLevel original, CommandSourceStack source, int duration) {
        return BlightedRealm.is(source.getLevel()) ? source.getLevel() : original;
    }
}
