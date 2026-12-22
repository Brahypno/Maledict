package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.brahypno.maledict.client.item.curio.fallen.FallenCollapseEffects;

public record FallenCollapsePacket(int targetId) implements CustomPacketPayload {
    public static final Type<FallenCollapsePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "fallen_collapse"));
    public static final StreamCodec<FriendlyByteBuf, FallenCollapsePacket> CODEC =
            StreamCodec.ofMember(FallenCollapsePacket::encode, FallenCollapsePacket::decode);

    @Override public Type<FallenCollapsePacket> type() { return TYPE; }

    static void encode(FallenCollapsePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.targetId);
    }

    static FallenCollapsePacket decode(FriendlyByteBuf buffer) {
        return new FallenCollapsePacket(buffer.readVarInt());
    }

    static void handle(FallenCollapsePacket packet, IPayloadContext context) {
        FallenCollapseEffects.show(packet.targetId);
    }
}
