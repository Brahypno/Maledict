package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.curio.PuppetThreadEffects;
import org.brahypno.maledict.common.item.curio.PuppetThreads;

import java.util.function.Supplier;

public record PuppetThreadPacket(int player, int[] targets) {
    void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(player);
        buf.writeVarIntArray(targets);
    }

    static PuppetThreadPacket decode(FriendlyByteBuf buf) {
        return new PuppetThreadPacket(buf.readVarInt(), buf.readVarIntArray(5));
    }

    static void handle(PuppetThreadPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PuppetThreadEffects.start(packet)));
        context.setPacketHandled(true);
    }

    record Swing() {
        static void handle(Swing packet, Supplier<NetworkEvent.Context> supplier) {
            var context = supplier.get();
            var sender = context.getSender();
            if (sender != null) context.enqueueWork(() -> PuppetThreads.cast(sender, null));
            context.setPacketHandled(true);
        }
    }
}
