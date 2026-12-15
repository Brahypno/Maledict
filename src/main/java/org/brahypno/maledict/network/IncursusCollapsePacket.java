package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.weapon.incursus.IncursusCollapseEffects;

import java.util.function.Supplier;

/** World-space snapshot, since the boss may already be gone when the packet arrives. */
public record IncursusCollapsePacket(int victimId, Vec3 center, float radius, long seed) {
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

    static void handle(IncursusCollapsePacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> IncursusCollapseEffects.spawn(packet)));
        context.setPacketHandled(true);
    }
}
