package org.brahypno.maledict.network.clientbound;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;

public record StarwaterRoundPacket(boolean nextTracks) implements CustomPacketPayload {
    public static final Type<StarwaterRoundPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "starwater_round"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StarwaterRoundPacket> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, StarwaterRoundPacket::nextTracks, StarwaterRoundPacket::new);

    @Override
    public Type<StarwaterRoundPacket> type() {
        return TYPE;
    }
}
