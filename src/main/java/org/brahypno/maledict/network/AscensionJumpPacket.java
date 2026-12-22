package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.weapon.incursus.AscensionJumpClient;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeEnchantments;

import java.util.function.Supplier;

/** Each press requests one jump. Only the server can acknowledge it. */
public record AscensionJumpPacket() {
    static void encode(AscensionJumpPacket packet, FriendlyByteBuf buffer) {}

    static AscensionJumpPacket decode(FriendlyByteBuf buffer) {
        return new AscensionJumpPacket();
    }

    static void handle(AscensionJumpPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        var sender = context.getSender();
        context.enqueueWork(() -> {
            if (sender == null) {
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> AscensionJumpClient::jump);
            } else if (IncursusBladeEnchantments.tryAirJump(sender)) {
                MaledictNetwork.confirmAscensionJump(sender);
            }
        });
        context.setPacketHandled(true);
    }
}
