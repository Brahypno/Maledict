package org.brahypno.maledict.mixin;

import com.sammy.malum.common.block.curiosities.spirit_crucible.SpiritCrucibleCoreBlockEntity;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.common.impetus.Minerals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = SpiritCrucibleCoreBlockEntity.class, remap = false)
abstract class ImpetusCrackMixin {
    @ModifyArg(method = "craft", index = 1, at = @At(value = "INVOKE",
            target = "Lteam/lodestar/lodestone/systems/blockentity/LodestoneBlockEntityInventory;setStackInSlot(ILnet/minecraft/world/item/ItemStack;)V"))
    private ItemStack maledict$crack(ItemStack result) {
        if (!result.is(Minerals.CRACKED.get())) return result;
        var input = ((SpiritCrucibleCoreBlockEntity) (Object) this).inventory.getStackInSlot(0);
        var id = Minerals.material(input);
        return id == null ? result : Minerals.stack(result.getItem(), id);
    }
}
