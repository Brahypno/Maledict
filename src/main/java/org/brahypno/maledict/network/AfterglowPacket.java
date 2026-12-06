package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import java.util.function.Supplier;

public record AfterglowPacket(int rate) {
    public static void encode(AfterglowPacket packet,FriendlyByteBuf buf) { buf.writeByte(packet.rate); }
    public static AfterglowPacket decode(FriendlyByteBuf buf) { return new AfterglowPacket(buf.readByte()); }
    public static void handle(AfterglowPacket packet,Supplier<NetworkEvent.Context> supplier) {
        var ctx=supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,() -> () ->
                org.brahypno.maledict.client.beacon.BeaconClient.afterglow(packet.rate)));
        ctx.setPacketHandled(true);
    }
}
