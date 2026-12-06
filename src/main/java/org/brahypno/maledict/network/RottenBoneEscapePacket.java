package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.curio.RottenBoneVortex;

import java.util.function.Supplier;

public record RottenBoneEscapePacket(int wearer, Vec3 origin, Vec3 landing) {
    static void encode(RottenBoneEscapePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.wearer);
        buffer.writeVector3f(packet.origin.subtract(packet.landing).toVector3f());
        buffer.writeDouble(packet.landing.x);
        buffer.writeDouble(packet.landing.y);
        buffer.writeDouble(packet.landing.z);
    }

    static RottenBoneEscapePacket decode(FriendlyByteBuf buffer) {
        int wearer = buffer.readVarInt();
        Vec3 offset = new Vec3(buffer.readVector3f());
        Vec3 landing = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        return new RottenBoneEscapePacket(wearer, landing.add(offset), landing);
    }

    static void handle(RottenBoneEscapePacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RottenBoneVortex.spawn(packet)));
        context.setPacketHandled(true);
    }
}
