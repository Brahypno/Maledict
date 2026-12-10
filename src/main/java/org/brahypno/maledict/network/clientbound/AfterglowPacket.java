package org.brahypno.maledict.network.clientbound;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;

public record AfterglowPacket(int rate) implements CustomPacketPayload {
    public static final Type<AfterglowPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "afterglow"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AfterglowPacket> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> buffer.writeByte(packet.rate), buffer -> new AfterglowPacket(buffer.readByte()));

    @Override
    public Type<AfterglowPacket> type() {
        return TYPE;
    }
}
