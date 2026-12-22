package org.brahypno.maledict.network;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record YaldabaothSkyPacket(boolean enabled) implements CustomPacketPayload {
    public static final Type<YaldabaothSkyPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "yaldabaoth_sky"));
    public static final StreamCodec<io.netty.buffer.ByteBuf, YaldabaothSkyPacket> CODEC =
            ByteBufCodecs.BOOL.map(YaldabaothSkyPacket::new, YaldabaothSkyPacket::enabled);

    @Override public Type<YaldabaothSkyPacket> type() { return TYPE; }
}
