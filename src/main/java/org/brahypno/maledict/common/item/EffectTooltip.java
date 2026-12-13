package org.brahypno.maledict.common.item;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class EffectTooltip {
    public static final String HOLD_SHIFT = "tooltip.maledict.hold_shift_for_effects";

    private EffectTooltip() {}

    public static boolean isExpanded() {
        return FMLEnvironment.dist == Dist.CLIENT && Screen.hasShiftDown();
    }

    public static Component hint() {
        return Component.translatable(HOLD_SHIFT).withStyle(ChatFormatting.DARK_GRAY);
    }
}
