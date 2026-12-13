package org.brahypno.maledict.compat.goety;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.brahypno.maledict.Maledict;

@EventBusSubscriber(modid = Maledict.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class GoetyIntegration {
    private static boolean active;

    public static boolean isActive() {
        return active;
    }

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        ModList.get().getModContainerById("goety").ifPresent(container -> {
            String version = container.getModInfo().getVersion().toString();
            if (GoetyPlugin.supports(version)) {
                event.enqueueWork(() -> {
                    GoetyEvents.register();
                    active = true;
                });
            } else {
                LogUtils.getLogger().warn("Lunar Midheaven disabled for Goety {}, supported range {}", version, GoetyPlugin.VERSION);
            }
        });
    }
}
