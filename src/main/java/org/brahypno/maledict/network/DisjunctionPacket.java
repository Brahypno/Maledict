package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.curio.priestess.DisjunctionEffects;

import java.util.function.Supplier;

public record DisjunctionPacket(int caster, int target, long start, int duration) {
    void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(caster);
        buffer.writeVarInt(target);
        buffer.writeLong(start);
        buffer.writeVarInt(duration);
    }

    static DisjunctionPacket decode(FriendlyByteBuf buffer) {
        return new DisjunctionPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readLong(), buffer.readVarInt());
    }

    static void handle(DisjunctionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> DisjunctionEffects.update(packet)));
        context.setPacketHandled(true);
    }
}
