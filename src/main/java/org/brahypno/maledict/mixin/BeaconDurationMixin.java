package org.brahypno.maledict.mixin;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.brahypno.maledict.common.beacon.BeaconPowers;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Forge has no separate duration-decrement event. Keep periodic application on its own tick clock.
@Mixin(MobEffectInstance.class)
abstract class BeaconDurationMixin {
    @Shadow private int duration;
    @Shadow public abstract MobEffect getEffect();
    @Unique private int maledict$heldTicks;
    @Unique private boolean maledict$hold;
    @Inject(method="tick",at=@At("HEAD"))
    private void maledict$clock(LivingEntity owner,Runnable update,CallbackInfoReturnable<Boolean> ci) {
        int rate=owner instanceof Player ? owner.getPersistentData().getInt(BeaconPowers.AFTERGLOW_RATE) : 0;
        maledict$hold=rate>0 && duration>0 && getEffect().isBeneficial() &&
                !net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.tags().getTag(BeaconPowers.BLACKLIST).contains(getEffect()) && owner.tickCount%(rate+1)!=0;
    }
    @ModifyArg(method="tick",at=@At(value="INVOKE",target="Lnet/minecraft/world/effect/MobEffect;isDurationEffectTick(II)Z"),index=0)
    private int maledict$period(int ticks) { return ticks-maledict$heldTicks; }
    @Inject(method="tickDownDuration",at=@At("HEAD"),cancellable=true)
    private void maledict$retain(CallbackInfoReturnable<Integer> cir) {
        if (maledict$hold) { maledict$hold=false; maledict$heldTicks++; cir.setReturnValue(duration); }
    }
}
