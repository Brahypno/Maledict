package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.realm.BlightedRealmClientEvents;

import java.util.function.Supplier;

record YaldabaothSkyPacket(boolean enabled) {
    static void encode(YaldabaothSkyPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBoolean(packet.enabled);
    }

    static YaldabaothSkyPacket decode(FriendlyByteBuf buffer) {
        return new YaldabaothSkyPacket(buffer.readBoolean());
    }

    static void handle(YaldabaothSkyPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> BlightedRealmClientEvents.setYaldabaothSky(packet.enabled)));
        context.setPacketHandled(true);
    }
}
