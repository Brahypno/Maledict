package org.brahypno.maledict.mixin.goety;

import com.Polarice3.Goety.common.entities.projectiles.WaterHurtingProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

// travel() uses a private direction independent of motion. Neither NBT nor shoot() restores it.
@Mixin(value = WaterHurtingProjectile.class, remap = false)
public interface WaterProjectileAccess {
    @Invoker("setDirectionalPower")
    void maledict$direction(double x, double y, double z);
}
