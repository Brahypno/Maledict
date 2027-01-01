package org.brahypno.maledict.common.ritual.invocation;

import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class InvocationEvents {
    private static final Map<ServerLevel, InvocationLedger> PENDING = new HashMap<>();

    @SubscribeEvent
    public static void onLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            var ledger = level.getDataStorage().get(InvocationLedger::load, "maledict_invocations");
            if (ledger != null && ledger.hasPending()) PENDING.put(level, ledger);
        }
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) PENDING.remove(level);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (PENDING.isEmpty() || event.phase != TickEvent.Phase.START
                || !(event.level instanceof ServerLevel level) || level.getGameTime() % 10 != 0) return;
        var ledger = PENDING.get(level);
        if (ledger == null) return;
        ledger.refundLoaded(level);
        if (!ledger.hasPending()) PENDING.remove(level);
    }

    private InvocationEvents() {}
}
