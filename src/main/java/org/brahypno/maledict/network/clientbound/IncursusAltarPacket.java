package org.brahypno.maledict.network.clientbound;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.Maledict;

import java.util.List;

public record IncursusAltarPacket(BlockPos altar, long session, Kind kind, Vec3 itemPos,
                                  float progress, float rate, List<Vec3> sources, boolean lover, int resultId) implements CustomPacketPayload {
    public enum Kind { RUNNING, MATERIAL, COMPLETE, STOP }

    public static final Type<IncursusAltarPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "incursus_altar"));
    public static final StreamCodec<FriendlyByteBuf, IncursusAltarPacket> STREAM_CODEC = StreamCodec.of((buffer, packet) -> {
        buffer.writeBlockPos(packet.altar);
        buffer.writeVarLong(packet.session);
        buffer.writeEnum(packet.kind);
        buffer.writeVec3(packet.itemPos);
        buffer.writeFloat(packet.progress);
        buffer.writeFloat(packet.rate);
        buffer.writeCollection(packet.sources, FriendlyByteBuf::writeVec3);
        buffer.writeBoolean(packet.lover);
        buffer.writeVarInt(packet.resultId);
    }, buffer -> new IncursusAltarPacket(buffer.readBlockPos(), buffer.readVarLong(), buffer.readEnum(Kind.class),
            buffer.readVec3(), buffer.readFloat(), buffer.readFloat(), buffer.readList(FriendlyByteBuf::readVec3),
            buffer.readBoolean(), buffer.readVarInt()));

    @Override
    public Type<IncursusAltarPacket> type() {
        return TYPE;
    }
}
