package org.brahypno.maledict.network;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.brahypno.maledict.common.block.AmalgamBlock;
import java.util.ArrayList;
import java.util.List;

public record AmalgamPalettePacket(List<String> metals, List<Item> samples) implements CustomPacketPayload {
    public static final Type<AmalgamPalettePacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "amalgam_palette"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AmalgamPalettePacket> CODEC =
            StreamCodec.ofMember(AmalgamPalettePacket::encode, AmalgamPalettePacket::decode);

    @Override public Type<AmalgamPalettePacket> type() { return TYPE; }

    static void encode(AmalgamPalettePacket packet, RegistryFriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.metals.size());
        for (int i = 0; i < packet.metals.size(); i++) {
            buffer.writeUtf(packet.metals.get(i));
            buffer.writeVarInt(BuiltInRegistries.ITEM.getId(packet.samples.get(i)));
        }
    }

    static AmalgamPalettePacket decode(RegistryFriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        if (size < 1 || size > AmalgamBlock.CAPACITY) throw new IllegalArgumentException("Invalid amalgam palette");
        List<String> metals = new ArrayList<>(size);
        List<Item> samples = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            metals.add(buffer.readUtf());
            samples.add(BuiltInRegistries.ITEM.byId(buffer.readVarInt()));
        }
        return new AmalgamPalettePacket(metals, samples);
    }

}
