package org.brahypno.maledict.network.clientbound;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;

public record BestialObsessionPacket(int step) implements CustomPacketPayload {
    public static final Type<BestialObsessionPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "bestial_obsession"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BestialObsessionPacket> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> buffer.writeByte(packet.step),
                    buffer -> new BestialObsessionPacket(buffer.readByte()));

    @Override
    public Type<BestialObsessionPacket> type() {
        return TYPE;
    }
}
