package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.ritual.soulbinding.SoulbindingKnowledge;
import org.brahypno.maledict.common.ritual.soulbinding.Soulbinding;

import java.util.function.Supplier;

// The technical advancement has no display and isn't sent to the vanilla advancement screen.
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public record SoulbindingKnowledgePacket(boolean known) {
    @SubscribeEvent
    public static void sync(OnDatapackSyncEvent event) {
        event.getPlayers().forEach(MaledictNetwork::syncSoulbinding);
    }

    @SubscribeEvent
    public static void progress(AdvancementEvent.AdvancementProgressEvent event) {
        if (Soulbinding.ADVANCEMENT.equals(event.getAdvancement().getId())
                && event.getEntity() instanceof ServerPlayer player)
            MaledictNetwork.syncSoulbinding(player);
    }

    static void encode(SoulbindingKnowledgePacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.known);
    }

    static SoulbindingKnowledgePacket decode(FriendlyByteBuf buffer) {
        return new SoulbindingKnowledgePacket(buffer.readBoolean());
    }

    static void handle(SoulbindingKnowledgePacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> SoulbindingKnowledge.update(packet.known)));
        context.setPacketHandled(true);
    }
}
