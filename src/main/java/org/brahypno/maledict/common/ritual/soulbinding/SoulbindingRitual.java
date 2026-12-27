package org.brahypno.maledict.common.ritual.soulbinding;

import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.common.MaledictTags;

/** Tool eligibility shared by the totem and recipe viewer. */
public final class SoulbindingRitual {
    public static boolean isSoulBindable(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MaledictTags.SOUL_BINDABLE)
               && !stack.is(MaledictTags.SOUL_BINDING_TOOL_BLACKLIST);
    }

    private SoulbindingRitual() {
    }
}
