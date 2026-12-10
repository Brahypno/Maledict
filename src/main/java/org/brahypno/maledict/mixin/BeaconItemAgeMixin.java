package org.brahypno.maledict.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import org.brahypno.maledict.common.beacon.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

// ItemExpireEvent only fires at expiry; local residence must slow aging before the item leaves the field.
@Mixin(ItemEntity.class)
abstract class BeaconItemAgeMixin {
    @Redirect(method="tick",at=@At(value="FIELD",target="Lnet/minecraft/world/entity/item/ItemEntity;age:I",opcode=181))
    private void maledict$age(ItemEntity item,int next) {
        int rank=item.level().isClientSide ? 0 : BeaconPowers.strength(item,BlightedBeacon.Power.DECAY);
        if (rank==0 || item.tickCount%(rank+1)==0) age=next;
    }
    @org.spongepowered.asm.mixin.Shadow private int age;
}
