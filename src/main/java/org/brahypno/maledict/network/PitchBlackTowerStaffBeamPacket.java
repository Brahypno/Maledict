package org.brahypno.maledict.network;

import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam.Contact;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam.End;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam.Trace;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record PitchBlackTowerStaffBeamPacket(int casterId, @Nullable Trace trace, boolean piercing,
                                            InteractionHand hand, long segmentStart, Segment segment) {
    public enum Segment { CREATIVE, RESERVE, BASE }

    public static PitchBlackTowerStaffBeamPacket stop(int casterId) {
        return new PitchBlackTowerStaffBeamPacket(casterId, null, false, InteractionHand.MAIN_HAND, 0, Segment.BASE);
    }

    public static void encode(PitchBlackTowerStaffBeamPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.casterId);
        Trace trace = packet.trace;
        buffer.writeBoolean(trace != null);
        if (trace == null) {
            return;
        }
        buffer.writeBoolean(packet.piercing);
        buffer.writeEnum(packet.hand);
        buffer.writeVarLong(packet.segmentStart);
        buffer.writeEnum(packet.segment);
        writePoint(buffer, trace.endpoint());
        buffer.writeEnum(trace.end());
        if (trace.end() == End.BLOCK) {
            buffer.writeEnum(trace.face());
        }
        buffer.writeByte(trace.contacts().size());
        for (Contact contact : trace.contacts()) {
            buffer.writeVarInt(contact.entityId());
            Vec3 offset = contact.point().subtract(trace.endpoint());
            buffer.writeFloat((float) offset.x);
            buffer.writeFloat((float) offset.y);
            buffer.writeFloat((float) offset.z);
        }
    }

    public static PitchBlackTowerStaffBeamPacket decode(FriendlyByteBuf buffer) {
        int casterId = buffer.readVarInt();
        if (!buffer.readBoolean()) {
            return stop(casterId);
        }
        boolean piercing = buffer.readBoolean();
        var hand = buffer.readEnum(InteractionHand.class);
        long start = buffer.readVarLong();
        var segment = buffer.readEnum(Segment.class);
        Vec3 endpoint = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        End end = buffer.readEnum(End.class);
        Direction face = end == End.BLOCK ? buffer.readEnum(Direction.class) : null;
        int count = buffer.readUnsignedByte();
        if (count > PitchBlackTowerStaffBeam.MAX_VISUAL_HITS) {
            throw new IllegalArgumentException("Too many Pitch Black Tower contacts: " + count);
        }
        var contacts = new ArrayList<Contact>(count);
        for (int i = 0; i < count; i++) {
            contacts.add(new Contact(buffer.readVarInt(), endpoint.add(buffer.readFloat(), buffer.readFloat(), buffer.readFloat())));
        }
        return new PitchBlackTowerStaffBeamPacket(casterId, new Trace(endpoint, end, face, List.copyOf(contacts)),
                piercing, hand, start, segment);
    }

    private static void writePoint(FriendlyByteBuf buffer, Vec3 point) {
        buffer.writeDouble(point.x);
        buffer.writeDouble(point.y);
        buffer.writeDouble(point.z);
    }

    public static void handle(PitchBlackTowerStaffBeamPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> PitchBlackTowerStaffEffects.accept(packet)));
        context.setPacketHandled(true);
    }
}
