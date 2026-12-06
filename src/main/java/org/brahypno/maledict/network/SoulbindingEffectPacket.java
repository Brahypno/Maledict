package org.brahypno.maledict.network;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.ritual.soulbinding.SoulbindingEffects;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public record SoulbindingEffectPacket(Vec3 origin, boolean soulwood, @Nullable Capture capture) {
    public record Capture(int targetId, int ownerId, EntityType<?> targetType, float height, float yaw, Vec3 feet) {}

    public static void encode(SoulbindingEffectPacket packet, FriendlyByteBuf buffer) {
        writePosition(buffer, packet.origin);
        buffer.writeBoolean(packet.soulwood);
        buffer.writeNullable(packet.capture, (buf, capture) -> {
            buf.writeVarInt(capture.targetId);
            buf.writeVarInt(capture.ownerId);
            buf.writeId(BuiltInRegistries.ENTITY_TYPE, capture.targetType);
            buf.writeFloat(capture.height);
            buf.writeFloat(capture.yaw);
            writePosition(buf, capture.feet);
        });
    }

    public static SoulbindingEffectPacket decode(FriendlyByteBuf buffer) {
        return new SoulbindingEffectPacket(readPosition(buffer), buffer.readBoolean(),
                buffer.readNullable(buf -> new Capture(
                        buf.readVarInt(), buf.readVarInt(), buf.readById(BuiltInRegistries.ENTITY_TYPE),
                        buf.readFloat(), buf.readFloat(), readPosition(buf))));
    }

    public static void handle(SoulbindingEffectPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> SoulbindingEffects.spawn(packet)));
        context.setPacketHandled(true);
    }

    private static void writePosition(FriendlyByteBuf buffer, Vec3 position) {
        buffer.writeDouble(position.x).writeDouble(position.y).writeDouble(position.z);
    }

    private static Vec3 readPosition(FriendlyByteBuf buffer) {
        return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }
}
