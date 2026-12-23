package org.brahypno.maledict.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.FriendlyByteBuf;
import org.brahypno.maledict.client.item.curio.priestess.DisjunctionEffects;

public record DisjunctionPacket(int caster, int target, long start, int duration) implements CustomPacketPayload {
    static final Type<DisjunctionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "disjunction"));
    @Override public Type<DisjunctionPacket> type() { return TYPE; }

    void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(caster);
        buffer.writeVarInt(target);
        buffer.writeLong(start);
        buffer.writeVarInt(duration);
    }

    static DisjunctionPacket decode(FriendlyByteBuf buffer) {
        return new DisjunctionPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readLong(), buffer.readVarInt());
    }

    static final StreamCodec<FriendlyByteBuf, DisjunctionPacket> CODEC = StreamCodec.ofMember(DisjunctionPacket::encode, DisjunctionPacket::decode);

    static void handle(DisjunctionPacket packet, IPayloadContext context) {
        DisjunctionEffects.update(packet);
    }
}
