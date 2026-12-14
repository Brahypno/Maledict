package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.curio.fallen.FallenCollapseEffects;

import java.util.function.Supplier;

public record FallenCollapsePacket(int targetId) {
    static void encode(FallenCollapsePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.targetId);
    }

    static FallenCollapsePacket decode(FriendlyByteBuf buffer) {
        return new FallenCollapsePacket(buffer.readVarInt());
    }

    static void handle(FallenCollapsePacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> FallenCollapseEffects.show(packet.targetId)));
        context.setPacketHandled(true);
    }
}
