package org.brahypno.maledict.compat.goety;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.brahypno.maledict.Maledict;

@EventBusSubscriber(modid = Maledict.MODID)
public final class GoetyIntegration {
    private static boolean active;

    public static boolean isActive() {
        return active;
    }

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        ModList.get().getModContainerById("goety").ifPresent(container -> {
            String version = container.getModInfo().getVersion().toString();
            if (GoetyPlugin.VERSION.equals(version)) {
                event.enqueueWork(() -> {
                    GoetyEvents.register();
                    active = true;
                });
            } else {
                LogUtils.getLogger().warn("Lunar Midheaven disabled for Goety {}, verified with {}", version, GoetyPlugin.VERSION);
            }
        });
    }
}
