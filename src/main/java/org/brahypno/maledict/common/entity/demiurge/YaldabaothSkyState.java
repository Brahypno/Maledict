package org.brahypno.maledict.common.entity.demiurge;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = Maledict.MODID)
public final class YaldabaothSkyState {
    private static final Set<ServerLevel> ACTIVE_LEVELS = Collections.newSetFromMap(new WeakHashMap<>());

    /** Called on the server thread by the full-form ability. New level instances start off. */
    public static void setActive(ServerLevel level, boolean active) {
        if (!BlightedRealm.is(level)) return;
        boolean changed = active ? ACTIVE_LEVELS.add(level) : ACTIVE_LEVELS.remove(level);
        if (!changed) return;

        for (ServerPlayer player : level.players()) {
            MaledictNetwork.sendYaldabaothSky(player, active);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    private static void sync(ServerPlayer player) {
        MaledictNetwork.sendYaldabaothSky(player, ACTIVE_LEVELS.contains(player.serverLevel()));
    }

    private YaldabaothSkyState() {
    }
}
