package org.brahypno.maledict.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.brahypno.maledict.client.ritual.invocation.InvocationEffects;

/** Assembly pulses expire locally. Only a successful world join supplies an entity id. */
public record InvocationPacket(BlockPos base, Vec3 center, boolean soulwood, int entityId) implements CustomPacketPayload {
    public static final Type<InvocationPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "invocation"));
    public static final StreamCodec<FriendlyByteBuf, InvocationPacket> CODEC =
            StreamCodec.ofMember(InvocationPacket::encode, InvocationPacket::decode);

    @Override public Type<InvocationPacket> type() { return TYPE; }

    public static final int ASSEMBLING = -1;

    static void encode(InvocationPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.base);
        buffer.writeDouble(packet.center.x).writeDouble(packet.center.y).writeDouble(packet.center.z);
        buffer.writeBoolean(packet.soulwood);
        buffer.writeVarInt(packet.entityId);
    }

    static InvocationPacket decode(FriendlyByteBuf buffer) {
        return new InvocationPacket(buffer.readBlockPos(),
                new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()),
                buffer.readBoolean(), buffer.readVarInt());
    }

    static void handle(InvocationPacket packet, IPayloadContext context) {
        InvocationEffects.receive(packet);
    }
}
