package org.brahypno.maledict.mixin.goety;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.common.entities.ally.BearServant;
import com.Polarice3.Goety.common.entities.ally.BlackWolf;
import com.Polarice3.Goety.common.entities.ally.Doppelganger;
import com.Polarice3.Goety.common.entities.ally.EndermiteServant;
import com.Polarice3.Goety.common.entities.ally.Gnasher;
import com.Polarice3.Goety.common.entities.ally.SlimeServant;
import com.Polarice3.Goety.common.entities.ally.Snapper;
import com.Polarice3.Goety.common.entities.ally.Whisperer;
import com.Polarice3.Goety.common.entities.ally.undead.Haunt;
import com.Polarice3.Goety.common.entities.hostile.servants.Malghast;
import com.Polarice3.Goety.common.entities.neutral.BurningHoglin;
import com.Polarice3.Goety.common.entities.neutral.CarrionFly;
import com.Polarice3.Goety.common.entities.neutral.CarrionMaggot;
import com.Polarice3.Goety.common.entities.neutral.Wartling;
import org.brahypno.maledict.compat.goety.GoetyEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// The default lifespan damage fires LivingDeathEvent. Overrides can dismiss and discard
// without dying, and Forge removal events cannot distinguish that from manual dismissal.
@Mixin(value = {
        BearServant.class, BlackWolf.class, Doppelganger.class, EndermiteServant.class,
        Gnasher.class, SlimeServant.class, Snapper.class, Whisperer.class, Haunt.class,
        Malghast.class, BurningHoglin.class, CarrionFly.class, CarrionMaggot.class,
        Wartling.class
}, remap = false)
public abstract class LifespanMixin {
    @Inject(method = "lifeSpanDamage", at = @At("RETURN"))
    private void maledict$expiry(CallbackInfo ci) {
        GoetyEvents.expired((IOwned) this);
    }
}
