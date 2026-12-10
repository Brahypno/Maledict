package org.brahypno.maledict.network.clientbound;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.Maledict;
import org.jetbrains.annotations.Nullable;

public record SoulbindingEffectPacket(Vec3 origin, boolean soulwood, @Nullable Capture capture) implements CustomPacketPayload {
    public record Capture(int targetId, int ownerId, EntityType<?> targetType, float height, float yaw, Vec3 feet) {}

    public static final Type<SoulbindingEffectPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "soulbinding_effect"));
    private static final StreamCodec<RegistryFriendlyByteBuf, EntityType<?>> ENTITY_TYPE =
            ByteBufCodecs.registry(Registries.ENTITY_TYPE);
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulbindingEffectPacket> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> {
                buffer.writeVec3(packet.origin);
                buffer.writeBoolean(packet.soulwood);
                FriendlyByteBuf.writeNullable(buffer, packet.capture, SoulbindingEffectPacket::writeCapture);
            }, buffer -> new SoulbindingEffectPacket(buffer.readVec3(), buffer.readBoolean(),
                    FriendlyByteBuf.readNullable(buffer, SoulbindingEffectPacket::readCapture)));

    private static void writeCapture(RegistryFriendlyByteBuf buffer, Capture capture) {
        buffer.writeVarInt(capture.targetId);
        buffer.writeVarInt(capture.ownerId);
        ENTITY_TYPE.encode(buffer, capture.targetType);
        buffer.writeFloat(capture.height);
        buffer.writeFloat(capture.yaw);
        buffer.writeVec3(capture.feet);
    }

    private static Capture readCapture(RegistryFriendlyByteBuf buffer) {
        return new Capture(buffer.readVarInt(), buffer.readVarInt(), ENTITY_TYPE.decode(buffer),
                buffer.readFloat(), buffer.readFloat(), buffer.readVec3());
    }

    @Override
    public Type<SoulbindingEffectPacket> type() {
        return TYPE;
    }
}
