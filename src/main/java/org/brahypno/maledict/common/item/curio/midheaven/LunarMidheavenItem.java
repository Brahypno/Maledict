package org.brahypno.maledict.common.item.curio.midheaven;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.EffectTooltip;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

public final class LunarMidheavenItem extends Item implements ICurioItem {
    private static final String TOOLTIP = "tooltip.maledict.lunar_midheaven.";
    public static final ResourceLocation MOONLIGHT = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "moonlight");

    public LunarMidheavenItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        boolean expanded = EffectTooltip.isExpanded();
        tooltip.add(Component.translatable(TOOLTIP + "moon").withStyle(ChatFormatting.AQUA));
        if (expanded) {
            tooltip.add(Component.translatable(TOOLTIP + "moon.desc").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(TOOLTIP + "mourning").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (expanded) {
            tooltip.add(Component.translatable(TOOLTIP + "mourning.desc").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(TOOLTIP + "phase").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(TOOLTIP + "cost").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(EffectTooltip.hint());
        }
    }

    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
