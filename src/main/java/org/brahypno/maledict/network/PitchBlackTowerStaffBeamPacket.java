package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffEffects;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public record PitchBlackTowerStaffBeamPacket(int casterId, @Nullable Vec3 endpoint, boolean piercing) {
    public static void encode(PitchBlackTowerStaffBeamPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.casterId);
        buffer.writeBoolean(packet.endpoint != null);
        if (packet.endpoint != null) {
            buffer.writeBoolean(packet.piercing);
            buffer.writeDouble(packet.endpoint.x);
            buffer.writeDouble(packet.endpoint.y);
            buffer.writeDouble(packet.endpoint.z);
        }
    }

    public static PitchBlackTowerStaffBeamPacket decode(FriendlyByteBuf buffer) {
        int casterId = buffer.readVarInt();
        if (!buffer.readBoolean()) {
            return new PitchBlackTowerStaffBeamPacket(casterId, null, false);
        }
        boolean piercing = buffer.readBoolean();
        Vec3 endpoint = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        return new PitchBlackTowerStaffBeamPacket(casterId, endpoint, piercing);
    }

    public static void handle(PitchBlackTowerStaffBeamPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> PitchBlackTowerStaffEffects.accept(packet)));
        context.setPacketHandled(true);
    }
}
