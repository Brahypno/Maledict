package org.brahypno.maledict.common.item.curio.midheaven;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.Maledict;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class LunarMidheavenItem extends Item implements ICurioItem {
    public static final ResourceLocation MOONLIGHT = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "moonlight");

    public LunarMidheavenItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
