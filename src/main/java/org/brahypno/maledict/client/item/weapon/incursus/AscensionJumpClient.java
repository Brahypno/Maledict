package org.brahypno.maledict.client.item.weapon.incursus;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeEnchantments;
import org.brahypno.maledict.network.MaledictNetwork;

@EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class AscensionJumpClient {
    private static boolean held;

    @SubscribeEvent
    public static void input(MovementInputUpdateEvent event) {
        var mc = Minecraft.getInstance();
        boolean down = mc.options.keyJump.isDown();
        boolean pressed = down && !held;
        held = down;
        if (pressed && mc.screen == null && event.getInput().jumping
                && IncursusBladeEnchantments.canAirJump(event.getEntity())) {
            MaledictNetwork.requestAscensionJump();
        }
    }

    public static void jump() {
        var player = Minecraft.getInstance().player;
        if (player == null || !IncursusBladeEnchantments.canAirJump(player)) return;
        var velocity = player.getDeltaMovement();
        player.setDeltaMovement(velocity.x, 0.42F + player.getJumpBoostPower(), velocity.z);
        player.resetFallDistance();
    }

    private AscensionJumpClient() {}
}
