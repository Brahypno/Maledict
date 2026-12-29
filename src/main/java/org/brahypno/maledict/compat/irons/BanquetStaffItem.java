package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.common.item.EffectTooltip;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class BanquetStaffItem extends StaffItem {
    private static final String TOOLTIP = "tooltip.maledict.ephemeral_banquet.";

    BanquetStaffItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC), 4, -2.8, Map.of(
                AttributeRegistry.COOLDOWN_REDUCTION.get(), new AttributeModifier(
                        UUID.fromString("1c0d0a49-c37c-4bbb-a342-6e1f4a8cadd1"), "Ephemeral Banquet cooldown reduction",
                        0.05, AttributeModifier.Operation.MULTIPLY_BASE)));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        boolean expanded = EffectTooltip.isExpanded();
        tooltip.add(Component.translatable(TOOLTIP + "whim").withStyle(ChatFormatting.AQUA));
        if (expanded) {
            tooltip.add(Component.translatable(TOOLTIP + "whim.desc").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(TOOLTIP + "whim.bonus").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(TOOLTIP + "rite").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (expanded) {
            tooltip.add(Component.translatable(TOOLTIP + "rite.desc").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(TOOLTIP + "rite.effects").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable(TOOLTIP + "rite.timing").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable(TOOLTIP + "leisure").withStyle(ChatFormatting.GOLD));
        if (expanded) {
            tooltip.add(Component.translatable(TOOLTIP + "leisure.desc").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(EffectTooltip.hint());
        }
    }
}
