package org.brahypno.maledict.client;

import com.mojang.datafixers.util.Either;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.common.enchantment.Blindsky;

@Mod.EventBusSubscriber(modid = "maledict", value = Dist.CLIENT)
public final class BlindskyTooltip {
    @SubscribeEvent
    public static void costsOnly(RenderTooltipEvent.GatherComponents event) {
        Minecraft mc = Minecraft.getInstance();
        if (!(mc.screen instanceof EnchantmentScreen screen) || !event.getItemStack().isEmpty()
                || !Blindsky.active(screen.getMenu()) || mc.player == null) return;
        var window = mc.getWindow();
        double x = mc.mouseHandler.xpos() * screen.width / window.getScreenWidth() - screen.getGuiLeft() - 60;
        double y = mc.mouseHandler.ypos() * screen.height / window.getScreenHeight() - screen.getGuiTop() - 14;
        if (x < -1 || x >= 109 || y < -1 || y >= 56) return;
        int slot = (int) ((y + 1) / 19);
        var menu = screen.getMenu();
        var lines = event.getTooltipElements();
        // Apotheosis also draws a separate panel with power and XP calculations.
        if (lines.isEmpty() || !(lines.get(0).left().orElse(null) instanceof Component first)
                || !(first.getContents() instanceof TranslatableContents title)) return;
        String key = title.getKey();
        if (!key.equals("container.enchant.clue") && !key.startsWith("info.apotheosis.runes")
                && !key.equals("info.apotheosis.no_clue")) return;
        lines.clear();
        if (mc.player.getAbilities().instabuild || menu.costs[slot] <= 0) {
            event.setCanceled(true);
            return;
        }
        if (mc.player.experienceLevel < menu.costs[slot]) {
            lines.add(Either.left(Component.translatable("container.enchant.level.requirement", menu.costs[slot])
                    .withStyle(ChatFormatting.RED)));
            return;
        }
        int cost = slot + 1;
        lines.add(Either.left(Component.literal(cost + " × ").append(menu.getSlot(1).getItem().getHoverName())
                .withStyle(menu.getGoldCount() >= cost ? ChatFormatting.GRAY : ChatFormatting.RED)));
        lines.add(Either.left(Component.translatable(cost == 1 ? "container.enchant.level.one" : "container.enchant.level.many", cost)
                .withStyle(ChatFormatting.GRAY)));
    }
}
