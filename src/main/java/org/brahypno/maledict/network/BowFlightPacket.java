package org.brahypno.maledict.network;

import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.weapon.remembrance.BowFlightEffects;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public record BowFlightPacket(int arrowId, boolean elegy, @Nullable Passage passage) {
    public record Passage(Vec3 entry, Direction front, Vec3 surface, Direction back, Vec3 exit) {}

    static void encode(BowFlightPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.arrowId);
        buf.writeBoolean(packet.elegy);
        buf.writeNullable(packet.passage, (out, p) -> {
            point(out, p.entry);
            out.writeEnum(p.front);
            point(out, p.surface);
            out.writeEnum(p.back);
            point(out, p.exit);
        });
    }

    private static void point(FriendlyByteBuf buf, Vec3 v) {
        buf.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
    }

    private static Vec3 point(FriendlyByteBuf buf) {
        return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    static BowFlightPacket decode(FriendlyByteBuf buf) {
        return new BowFlightPacket(buf.readVarInt(), buf.readBoolean(), buf.readNullable(in ->
                new Passage(point(in), in.readEnum(Direction.class), point(in), in.readEnum(Direction.class), point(in))));
    }

    static void handle(BowFlightPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> BowFlightEffects.receive(packet)));
        context.setPacketHandled(true);
    }
}
