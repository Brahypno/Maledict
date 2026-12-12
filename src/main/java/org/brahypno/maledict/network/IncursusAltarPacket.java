package org.brahypno.maledict.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarEffects;

import java.util.List;
import java.util.function.Supplier;

public record IncursusAltarPacket(BlockPos altar, long session, Kind kind, Vec3 itemPos,
                                  float progress, float rate, List<Vec3> sources, boolean lover, int resultId) {
    public enum Kind { RUNNING, MATERIAL, COMPLETE, STOP }

    public static void encode(IncursusAltarPacket packet, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(packet.altar);
        buffer.writeVarLong(packet.session);
        buffer.writeEnum(packet.kind);
        writePosition(buffer, packet.itemPos);
        buffer.writeFloat(packet.progress);
        buffer.writeFloat(packet.rate);
        buffer.writeCollection(packet.sources, IncursusAltarPacket::writePosition);
        buffer.writeBoolean(packet.lover);
        buffer.writeVarInt(packet.resultId);
    }

    public static IncursusAltarPacket decode(FriendlyByteBuf buffer) {
        return new IncursusAltarPacket(buffer.readBlockPos(), buffer.readVarLong(), buffer.readEnum(Kind.class),
                readPosition(buffer), buffer.readFloat(), buffer.readFloat(),
                buffer.readList(IncursusAltarPacket::readPosition), buffer.readBoolean(), buffer.readVarInt());
    }

    private static void writePosition(FriendlyByteBuf buffer, Vec3 pos) {
        buffer.writeDouble(pos.x);
        buffer.writeDouble(pos.y);
        buffer.writeDouble(pos.z);
    }

    private static Vec3 readPosition(FriendlyByteBuf buffer) {
        return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }

    public static void handle(IncursusAltarPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> IncursusAltarEffects.receive(packet)));
        context.setPacketHandled(true);
    }
}
