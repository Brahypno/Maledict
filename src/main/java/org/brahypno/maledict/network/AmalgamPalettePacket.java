package org.brahypno.maledict.network;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.AmalgamColors;
import org.brahypno.maledict.common.block.AmalgamBlock;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record AmalgamPalettePacket(List<String> metals, List<Item> samples) {
    static void encode(AmalgamPalettePacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.metals.size());
        for (int i = 0; i < packet.metals.size(); i++) {
            buffer.writeUtf(packet.metals.get(i));
            buffer.writeId(BuiltInRegistries.ITEM, packet.samples.get(i));
        }
    }

    static AmalgamPalettePacket decode(FriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        if (size < 1 || size > AmalgamBlock.CAPACITY) throw new IllegalArgumentException("Invalid amalgam palette");
        List<String> metals = new ArrayList<>(size);
        List<Item> samples = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            metals.add(buffer.readUtf());
            samples.add(buffer.readById(BuiltInRegistries.ITEM));
        }
        return new AmalgamPalettePacket(metals, samples);
    }

    static void handle(AmalgamPalettePacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> AmalgamColors.apply(packet)));
        context.setPacketHandled(true);
    }
}
