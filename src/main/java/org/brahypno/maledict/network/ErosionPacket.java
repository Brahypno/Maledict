package org.brahypno.maledict.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.erosion.ErosionEffects;

public record ErosionPacket(Kind kind, int id, Vec3 point, int value) implements CustomPacketPayload {
    static final Type<ErosionPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "erosion"));
    @Override public Type<ErosionPacket> type() { return TYPE; }

    public enum Kind { CHANT, CANCEL, SEAL, CLASP, STAGE, BREAK, LINK, REMOVE, FLESH_RITUAL, FLESH_RISE }

    void encode(FriendlyByteBuf buf) {
        buf.writeEnum(kind);
        buf.writeVarInt(id);
        buf.writeDouble(point.x);
        buf.writeDouble(point.y);
        buf.writeDouble(point.z);
        buf.writeVarInt(value);
    }

    static ErosionPacket decode(FriendlyByteBuf buf) {
        return new ErosionPacket(buf.readEnum(Kind.class), buf.readVarInt(),
                new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readVarInt());
    }

    static final StreamCodec<FriendlyByteBuf, ErosionPacket> CODEC = StreamCodec.ofMember(ErosionPacket::encode, ErosionPacket::decode);

    static void handle(ErosionPacket packet, IPayloadContext context) {
        ErosionEffects.receive(packet);
    }
}
