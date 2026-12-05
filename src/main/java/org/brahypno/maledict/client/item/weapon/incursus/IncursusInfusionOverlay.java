package org.brahypno.maledict.client.item.weapon.incursus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;

import java.util.List;

/** Moves the infusion action bar to the front of an open inventory screen. */
@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IncursusInfusionOverlay {
    @SubscribeEvent
    public static void onActionBar(RenderGuiOverlayEvent.Pre event) {
        if (event.getOverlay().id().equals(VanillaGuiOverlay.RECORD_OVERLAY.id())
                && Minecraft.getInstance().screen instanceof AbstractContainerScreen<?>
                && infusionMessage(Minecraft.getInstance().gui) != null) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInventoryRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        Component message = infusionMessage(minecraft.gui);
        if (message == null) {
            return;
        }
        int opacity = Mth.clamp((int) ((minecraft.gui.overlayMessageTime - event.getPartialTick()) * 255 / 20), 0, 255);
        if (opacity <= 8) {
            return;
        }
        List<FormattedCharSequence> lines = minecraft.font.split(message, Math.max(1, screen.width - 24));
        int lineHeight = minecraft.font.lineHeight + 2;
        int y = Math.max(8, screen.getGuiTop() - lines.size() * lineHeight - 8);
        GuiGraphics graphics = event.getGuiGraphics();
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 500);
        for (FormattedCharSequence line : lines) {
            int width = minecraft.font.width(line);
            int x = (screen.width - width) / 2;
            graphics.fill(x - 4, y - 2, x + width + 4, y + lineHeight - 2, (opacity * 3 / 4) << 24);
            graphics.drawString(minecraft.font, line, x, y, (opacity << 24) | 0xFFFFFF, true);
            y += lineHeight;
        }
        graphics.pose().popPose();
    }

    private static Component infusionMessage(Gui gui) {
        Component message = gui.overlayMessageString;
        if (gui.overlayMessageTime > 0 && message != null
                && message.getContents() instanceof TranslatableContents translation) {
            return switch (translation.getKey()) {
                case "message.maledict.incursus_blade.infused_single", "message.maledict.incursus_blade.infused_many" -> message;
                default -> null;
            };
        }
        return null;
    }

    private IncursusInfusionOverlay() {}
}
