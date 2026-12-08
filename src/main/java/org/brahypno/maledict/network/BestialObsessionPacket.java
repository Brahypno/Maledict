package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.weapon.antimony.BestialObsessionOverlay;

import java.util.function.Supplier;

public record BestialObsessionPacket(int step) {
    public static void encode(BestialObsessionPacket packet, FriendlyByteBuf buffer) {
        buffer.writeByte(packet.step);
    }

    public static BestialObsessionPacket decode(FriendlyByteBuf buffer) {
        return new BestialObsessionPacket(buffer.readByte());
    }

    public static void handle(BestialObsessionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> BestialObsessionOverlay.accept(packet.step)));
        context.setPacketHandled(true);
    }
}
