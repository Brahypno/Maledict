package org.brahypno.maledict.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.entity.weepingWither.ReliquarySummonEffects;

import java.util.function.Supplier;

public record ReliquarySummonPacket(BlockPos altar, int witherId, boolean hasCoffin) {
    static void encode(ReliquarySummonPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.altar);
        buffer.writeVarInt(packet.witherId);
        buffer.writeBoolean(packet.hasCoffin);
    }

    static ReliquarySummonPacket decode(FriendlyByteBuf buffer) {
        return new ReliquarySummonPacket(buffer.readBlockPos(), buffer.readVarInt(), buffer.readBoolean());
    }

    static void handle(ReliquarySummonPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ReliquarySummonEffects.start(packet)));
        context.setPacketHandled(true);
    }
}
