package org.brahypno.maledict.common.ritual.invocation;

import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class InvocationEvents {
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.START && event.level instanceof ServerLevel level && level.getGameTime() % 10 == 0)
            InvocationLedger.get(level).refundLoaded(level);
    }

    private InvocationEvents() {}
}
