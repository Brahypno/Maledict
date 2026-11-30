package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.curio.starwater.StarwaterRoundClient;

import java.util.function.Supplier;

public record StarwaterRoundPacket(boolean nextTracks) {
    public static void encode(StarwaterRoundPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.nextTracks);
    }

    public static StarwaterRoundPacket decode(FriendlyByteBuf buffer) {
        return new StarwaterRoundPacket(buffer.readBoolean());
    }

    public static void handle(StarwaterRoundPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> StarwaterRoundClient.accept(packet.nextTracks)));
        context.setPacketHandled(true);
    }
}
