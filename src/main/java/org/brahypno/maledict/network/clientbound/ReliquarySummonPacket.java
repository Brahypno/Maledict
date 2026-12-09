package org.brahypno.maledict.network.clientbound;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;

public record ReliquarySummonPacket(BlockPos altar, int witherId, boolean hasCoffin) implements CustomPacketPayload {
    public static final Type<ReliquarySummonPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "reliquary_summon"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ReliquarySummonPacket> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> {
                buffer.writeBlockPos(packet.altar);
                buffer.writeVarInt(packet.witherId);
                buffer.writeBoolean(packet.hasCoffin);
            }, buffer -> new ReliquarySummonPacket(buffer.readBlockPos(), buffer.readVarInt(), buffer.readBoolean()));

    @Override
    public Type<ReliquarySummonPacket> type() {
        return TYPE;
    }
}
