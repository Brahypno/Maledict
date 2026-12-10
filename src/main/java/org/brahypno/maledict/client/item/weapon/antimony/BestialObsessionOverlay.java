package org.brahypno.maledict.client.item.weapon.antimony;

import com.sammy.malum.core.handlers.client.HiddenBladeRenderHandler;
import com.sammy.malum.registry.common.MalumAttachmentTypes;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.weapon.antimony.BestialObsession;

public final class BestialObsessionOverlay {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/gui/hud/bestial_obsession.png");
    private static LocalPlayer owner;
    private static ClientLevel level;
    private static int frame;
    private static long expiresAt;

    private BestialObsessionOverlay() {}

    public static void accept(int step) {
        var minecraft = Minecraft.getInstance();
        owner = minecraft.player;
        level = minecraft.level;
        frame = step;
        if (level != null) expiresAt = level.getGameTime() + BestialObsession.WINDOW_TICKS;
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player != owner || minecraft.level != level) {
            owner = null;
            level = null;
            return;
        }
        if (player == null || level == null || frame < 0 || frame > BestialObsession.MAX_BONUS_STEPS
                || level.getGameTime() >= expiresAt || minecraft.options.hideGui
                || player.isCreative() || player.isSpectator()
                || !(player.getMainHandItem().getItem() instanceof BestialObsession.Weapon)) return;

        var curios = player.getData(MalumAttachmentTypes.CURIO_DATA);
        boolean hiddenBladeVisible = curios.hiddenBladeNecklaceCooldown > 0 || HiddenBladeRenderHandler.fadeOut < 80;
        int top = graphics.guiHeight() - 52 - (hiddenBladeVisible ? 18 : 0);
        graphics.blit(TEXTURE, graphics.guiWidth() / 2 - 8, top, (frame % 4) * 16, (frame / 4) * 16, 16, 16, 64, 32);
    }
}
