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
import org.brahypno.maledict.client.item.weapon.antimony.GloamAntimonyTooltip;
import org.brahypno.maledict.client.item.weapon.incursus.IncursusBladeClientEvents;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusUpgradeCurve;
import org.brahypno.maledict.config.MaledictConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Forge COMMON configs are local. Send the server values used in item tooltips. */
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public record ItemTooltipConfigPacket(Map<String, IncursusUpgradeCurve> curves, Antimony antimony) {
    public record Antimony(double damagePerHit, double attackSpeed, double toughness) {
        public static Antimony current() {
            return new Antimony(MaledictConfig.BESTIAL_OBSESSION_DAMAGE_PER_HIT.get(),
                    MaledictConfig.STUBBORN_FLESH_ATTACK_SPEED.get(), MaledictConfig.STUBBORN_FLESH_TOUGHNESS.get());
        }
    }

    private static ItemTooltipConfigPacket current() {
        Map<String, IncursusUpgradeCurve> curves = new HashMap<>();
        for (String key : IncursusBladeItem.STAT_KEYS) {
            curves.put(key, IncursusBladeItem.configuredUpgradeCurve(key));
        }
        return new ItemTooltipConfigPacket(Map.copyOf(curves), Antimony.current());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MaledictNetwork.sendItemTooltipConfig(player, current());
        }
    }

    public static void onConfigReload(ModConfigEvent.Reloading event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (event.getConfig().getSpec() == MaledictConfig.COMMON_SPEC && server != null) {
            server.execute(() -> {
                var packet = current();
                server.getPlayerList().getPlayers().forEach(player -> MaledictNetwork.sendItemTooltipConfig(player, packet));
            });
        }
    }

    static void encode(ItemTooltipConfigPacket packet, FriendlyByteBuf buffer) {
        for (String key : IncursusBladeItem.STAT_KEYS) {
            var curve = packet.curves.get(key);
            buffer.writeDouble(curve.coefficient());
            buffer.writeDouble(curve.exponent());
            buffer.writeVarInt(curve.lateBreakpoint());
            buffer.writeDouble(curve.lateExponent());
        }
        buffer.writeDouble(packet.antimony.damagePerHit());
        buffer.writeDouble(packet.antimony.attackSpeed());
        buffer.writeDouble(packet.antimony.toughness());
    }

    static ItemTooltipConfigPacket decode(FriendlyByteBuf buffer) {
        Map<String, IncursusUpgradeCurve> curves = new HashMap<>();
        for (String key : IncursusBladeItem.STAT_KEYS) {
            curves.put(key, new IncursusUpgradeCurve(buffer.readDouble(), buffer.readDouble(),
                    buffer.readVarInt(), buffer.readDouble()));
        }
        return new ItemTooltipConfigPacket(Map.copyOf(curves),
                new Antimony(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
    }

    static void handle(ItemTooltipConfigPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> {
                    IncursusBladeClientEvents.setServerCurves(packet.curves);
                    GloamAntimonyTooltip.setServerSettings(packet.antimony);
                }));
        context.setPacketHandled(true);
    }
}
