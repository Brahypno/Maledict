package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.weapon.incursus.AscensionJumpClient;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeEnchantments;

/** Each press requests one jump. Only the server can acknowledge it. */
public record AscensionJumpPacket() implements CustomPacketPayload {
    static final Type<AscensionJumpPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "ascension_jump"));
    static final StreamCodec<FriendlyByteBuf, AscensionJumpPacket> CODEC = StreamCodec.unit(new AscensionJumpPacket());

    @Override
    public Type<AscensionJumpPacket> type() {
        return TYPE;
    }

    static void handle(AscensionJumpPacket packet, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AscensionJumpClient.jump();
        } else if (context.player() instanceof ServerPlayer player && IncursusBladeEnchantments.tryAirJump(player)) {
            PacketDistributor.sendToPlayer(player, packet);
        }
    }
}
