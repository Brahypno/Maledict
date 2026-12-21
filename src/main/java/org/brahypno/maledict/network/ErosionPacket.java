package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.erosion.ErosionEffects;

import java.util.function.Supplier;

public record ErosionPacket(Kind kind, int id, Vec3 point, int value) {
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

    static void handle(ErosionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ErosionEffects.receive(packet)));
        context.setPacketHandled(true);
    }
}
