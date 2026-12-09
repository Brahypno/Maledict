package org.brahypno.maledict.network.clientbound;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.Maledict;

public record RottenBoneEscapePacket(int wearer, Vec3 origin, Vec3 landing) implements CustomPacketPayload {
    public static final Type<RottenBoneEscapePacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "rotten_bone_escape"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RottenBoneEscapePacket> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> {
                buffer.writeVarInt(packet.wearer);
                buffer.writeVector3f(packet.origin.subtract(packet.landing).toVector3f());
                buffer.writeVec3(packet.landing);
            }, buffer -> {
                int wearer = buffer.readVarInt();
                Vec3 offset = new Vec3(buffer.readVector3f());
                Vec3 landing = buffer.readVec3();
                return new RottenBoneEscapePacket(wearer, landing.add(offset), landing);
            });

    @Override
    public Type<RottenBoneEscapePacket> type() {
        return TYPE;
    }
}
