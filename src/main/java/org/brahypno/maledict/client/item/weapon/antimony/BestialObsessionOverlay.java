package org.brahypno.maledict.client.item.weapon.antimony;

import com.sammy.malum.common.capability.MalumLivingEntityDataCapability;
import com.sammy.malum.common.item.curiosities.curios.sets.weeping.CurioHiddenBladeNecklace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;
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

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player != owner || minecraft.level != level) {
            owner = null;
            level = null;
            return;
        }
        if (player == null || level == null || frame < 0 || frame > BestialObsession.MAX_BONUS_STEPS
                || level.getGameTime() >= expiresAt || minecraft.options.hideGui || !gui.shouldDrawSurvivalElements()
                || player.isCreative() || player.isSpectator()
                || !(player.getMainHandItem().getItem() instanceof BestialObsession.Weapon)) return;

        var malumData = MalumLivingEntityDataCapability.getCapability(player);
        // Malum still draws at fadeOut == 80, but the icon is fully transparent.
        boolean hiddenBladeVisible = malumData.hiddenBladeCounterCooldown > 0
                || CurioHiddenBladeNecklace.ClientOnly.fadeOut < 80;
        int top = height - 52 - (hiddenBladeVisible ? 18 : 0);
        gui.setupOverlayRenderState(true, false);
        graphics.blit(TEXTURE, width / 2 - 8, top, (frame % 4) * 16, (frame / 4) * 16, 16, 16, 64, 32);
    }
}
