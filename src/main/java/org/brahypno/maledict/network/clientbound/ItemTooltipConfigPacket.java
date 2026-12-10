package org.brahypno.maledict.network.clientbound;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusUpgradeCurve;
import org.brahypno.maledict.config.MaledictConfig;

import java.util.HashMap;
import java.util.Map;

/** Sends common configuration values that the client displays in item tooltips. */
@EventBusSubscriber(modid = Maledict.MODID)
public record ItemTooltipConfigPacket(Map<String, IncursusUpgradeCurve> curves, Antimony antimony) implements CustomPacketPayload {
    public record Antimony(double damagePerHit, double attackSpeed, double toughness) {
        public static Antimony current() {
            return new Antimony(MaledictConfig.BESTIAL_OBSESSION_DAMAGE_PER_HIT.get(),
                    MaledictConfig.STUBBORN_FLESH_ATTACK_SPEED.get(), MaledictConfig.STUBBORN_FLESH_TOUGHNESS.get());
        }
    }
    public static final Type<ItemTooltipConfigPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "item_tooltip_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemTooltipConfigPacket> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> {
                for (String key : IncursusBladeItem.STAT_KEYS) {
                    var curve = packet.curves.get(key);
                    buffer.writeDouble(curve.coefficient());
                    buffer.writeDouble(curve.exponent());
                    buffer.writeVarInt(curve.lateBreakpoint());
                    buffer.writeDouble(curve.lateExponent());
                }
                buffer.writeDouble(packet.antimony.damagePerHit);
                buffer.writeDouble(packet.antimony.attackSpeed);
                buffer.writeDouble(packet.antimony.toughness);
            }, buffer -> {
                Map<String, IncursusUpgradeCurve> curves = new HashMap<>();
                for (String key : IncursusBladeItem.STAT_KEYS) {
                    curves.put(key, new IncursusUpgradeCurve(buffer.readDouble(), buffer.readDouble(),
                            buffer.readVarInt(), buffer.readDouble()));
                }
                return new ItemTooltipConfigPacket(Map.copyOf(curves),
                        new Antimony(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));
            });

    @Override
    public Type<ItemTooltipConfigPacket> type() {
        return TYPE;
    }

    private static ItemTooltipConfigPacket current() {
        Map<String, IncursusUpgradeCurve> curves = new HashMap<>();
        for (String key : IncursusBladeItem.STAT_KEYS) curves.put(key, IncursusBladeItem.configuredUpgradeCurve(key));
        return new ItemTooltipConfigPacket(Map.copyOf(curves), Antimony.current());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PacketDistributor.sendToPlayer(player, current());
    }

    @SubscribeEvent
    public static void onConfigReload(ModConfigEvent.Reloading event) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (event.getConfig().getSpec() == MaledictConfig.COMMON_FILE_SPEC && server != null) {
            server.execute(() -> {
                var packet = current();
                for (var player : server.getPlayerList().getPlayers()) PacketDistributor.sendToPlayer(player, packet);
            });
        }
    }
}
