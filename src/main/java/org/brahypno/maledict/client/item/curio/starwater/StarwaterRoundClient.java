package org.brahypno.maledict.client.item.curio.starwater;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterTracking;

public final class StarwaterRoundClient {
    private StarwaterRoundClient() {}

    public static void accept(boolean nextTracks) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null){
            StarwaterTracking.setNextTracks(player, nextTracks);
        }
    }

    public static float modelProperty(LivingEntity holder) {
        LocalPlayer player = Minecraft.getInstance().player;
        // Inventory rendering also uses the local player's round when it has no holder.
        return player != null && (holder == null || holder == player) && StarwaterTracking.nextTracks(player)
               ? 1.0F : 0.0F;
    }
}
