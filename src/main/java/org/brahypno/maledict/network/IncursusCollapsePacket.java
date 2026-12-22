package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.item.weapon.incursus.IncursusCollapseEffects;

/** World-space snapshot, since the boss may already be gone when the packet arrives. */
public record IncursusCollapsePacket(int victimId, Vec3 center, float radius, long seed) implements CustomPacketPayload {
    public static final Type<IncursusCollapsePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "incursus_collapse"));
    public static final StreamCodec<FriendlyByteBuf, IncursusCollapsePacket> CODEC =
            StreamCodec.ofMember(IncursusCollapsePacket::encode, IncursusCollapsePacket::decode);

    @Override public Type<IncursusCollapsePacket> type() { return TYPE; }

    static void encode(IncursusCollapsePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.victimId);
        buffer.writeDouble(packet.center.x).writeDouble(packet.center.y).writeDouble(packet.center.z);
        buffer.writeFloat(packet.radius).writeLong(packet.seed);
    }

    static IncursusCollapsePacket decode(FriendlyByteBuf buffer) {
        return new IncursusCollapsePacket(buffer.readVarInt(),
                new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()),
                buffer.readFloat(), buffer.readLong());
    }

    static void handle(IncursusCollapsePacket packet, IPayloadContext context) {
        IncursusCollapseEffects.spawn(packet);
    }
}
