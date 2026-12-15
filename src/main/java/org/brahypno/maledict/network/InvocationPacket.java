package org.brahypno.maledict.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.ritual.invocation.InvocationEffects;

import java.util.function.Supplier;

/** Assembly pulses expire locally. Only a successful world join supplies an entity id. */
public record InvocationPacket(BlockPos base, Vec3 center, boolean soulwood, int entityId) {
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

    static void handle(InvocationPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> InvocationEffects.receive(packet)));
        context.setPacketHandled(true);
    }
}
