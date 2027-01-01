package org.brahypno.maledict.client.entity.demiurge;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.demiurge.DemiurgeStatueEntity;
import team.lodestar.lodestone.handlers.ScreenshakeHandler;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.screenshake.PositionedScreenshakeInstance;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * The server's single roar pulse shakes nearby views once, with distance falloff.
 */
@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class DemiurgeAwakeningEffects {
    // Coalesce pulses per statue until the same unpaused end-of-tick as before.
    private static final Set<DemiurgeStatueEntity> ROARS = new LinkedHashSet<>();

    public static void roar(DemiurgeStatueEntity statue) {
        ROARS.add(statue);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ROARS.isEmpty()) return;
        var client = Minecraft.getInstance();
        if (client.level != null && client.isPaused()) return;
        for (var statue : ROARS) {
            if (statue.level() == client.level && statue.isAddedToWorld()){
                ScreenshakeHandler.addScreenshake(new PositionedScreenshakeInstance(
                        24, statue.position().add(0, 2.5, 0), 8, 28, Easing.QUAD_IN)
                                                          .setIntensity(0.7F, 1.1F, 0).setEasing(Easing.QUAD_IN, Easing.QUAD_OUT));
            }
        }
        ROARS.clear();
    }

    private DemiurgeAwakeningEffects() {}
}
