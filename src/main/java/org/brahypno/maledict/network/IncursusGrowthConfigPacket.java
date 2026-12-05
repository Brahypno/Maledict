package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.weapon.incursus.IncursusBladeClientEvents;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusUpgradeCurve;
import org.brahypno.maledict.config.MaledictConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Forge COMMON configs are local. Send the eight server curves used by the inventory tooltip. */
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public record IncursusGrowthConfigPacket(Map<String, IncursusUpgradeCurve> curves) {
    private static IncursusGrowthConfigPacket current() {
        Map<String, IncursusUpgradeCurve> curves = new HashMap<>();
        for (String key : IncursusBladeItem.STAT_KEYS) {
            curves.put(key, IncursusBladeItem.configuredUpgradeCurve(key));
        }
        return new IncursusGrowthConfigPacket(Map.copyOf(curves));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MaledictNetwork.sendGrowthConfig(player, current());
        }
    }

    public static void onConfigReload(ModConfigEvent.Reloading event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (event.getConfig().getSpec() == MaledictConfig.COMMON_SPEC && server != null) {
            server.execute(() -> {
                var packet = current();
                server.getPlayerList().getPlayers().forEach(player -> MaledictNetwork.sendGrowthConfig(player, packet));
            });
        }
    }

    static void encode(IncursusGrowthConfigPacket packet, FriendlyByteBuf buffer) {
        for (String key : IncursusBladeItem.STAT_KEYS) {
            var curve = packet.curves.get(key);
            buffer.writeDouble(curve.coefficient());
            buffer.writeDouble(curve.exponent());
            buffer.writeVarInt(curve.lateBreakpoint());
            buffer.writeDouble(curve.lateExponent());
        }
    }

    static IncursusGrowthConfigPacket decode(FriendlyByteBuf buffer) {
        Map<String, IncursusUpgradeCurve> curves = new HashMap<>();
        for (String key : IncursusBladeItem.STAT_KEYS) {
            curves.put(key, new IncursusUpgradeCurve(buffer.readDouble(), buffer.readDouble(),
                    buffer.readVarInt(), buffer.readDouble()));
        }
        return new IncursusGrowthConfigPacket(Map.copyOf(curves));
    }

    static void handle(IncursusGrowthConfigPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> IncursusBladeClientEvents.setServerCurves(packet.curves)));
        context.setPacketHandled(true);
    }
}
