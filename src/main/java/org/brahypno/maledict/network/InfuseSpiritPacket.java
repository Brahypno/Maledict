package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusSpiritInfusion;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public record InfuseSpiritPacket(int containerId, int stateId, int slotIndex, Mode mode) {
    public enum Mode { FROM_CURSOR, FROM_SLOT, MATCHING }

    /** Resolve the requested direction against the actual cursor and the explicitly targeted player slot. */
    @Nullable
    public static Mode modeFor(Player player, Slot target, boolean matchingRequested) {
        if (player.isSpectator() || target.container != player.getInventory()
            || !target.isActive() || !target.mayPickup(player)){
            return null;
        }
        AbstractContainerMenu menu = player.containerMenu;
        ItemStack cursor = menu.getCarried();
        ItemStack clicked = target.getItem();
        if (cursor.getItem() instanceof IncursusBladeItem){
            if (matchingRequested && menu == player.inventoryMenu && target.getContainerSlot() >= 0
                && target.getContainerSlot() < Inventory.INVENTORY_SIZE && IncursusSpiritInfusion.isSpirit(clicked)){
                return Mode.MATCHING;
            }
            return IncursusSpiritInfusion.canInfuse(clicked, true) ? Mode.FROM_SLOT : null;
        }
        if (clicked.getItem() instanceof IncursusBladeItem && IncursusSpiritInfusion.canInfuse(cursor, false)){
            return Mode.FROM_CURSOR;
        }
        return null;
    }

    static void encode(InfuseSpiritPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.containerId);
        buffer.writeVarInt(packet.stateId);
        buffer.writeVarInt(packet.slotIndex);
        buffer.writeEnum(packet.mode);
    }

    static InfuseSpiritPacket decode(FriendlyByteBuf buffer) {
        return new InfuseSpiritPacket(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                                     buffer.readEnum(Mode.class));
    }

    static void handle(InfuseSpiritPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        ServerPlayer sender = context.getSender();
        if (sender != null){
            context.enqueueWork(() -> packet.infuseOnServer(sender));
        }
        context.setPacketHandled(true);
    }

    public void infuseOnServer(ServerPlayer player) {
        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != containerId || player.isSpectator() || !menu.stillValid(player)
            || slotIndex < 0 || slotIndex >= menu.slots.size()){
            return;
        }
        if (menu.getStateId() != stateId){
            menu.sendAllDataToRemote();
            return;
        }
        Slot target = menu.getSlot(slotIndex);
        if (modeFor(player, target, mode == Mode.MATCHING) == mode
            && IncursusSpiritInfusion.infuse(player, target, mode == Mode.MATCHING)){
            player.getInventory().setChanged();
        }
        // One snapshot per request acknowledges its revision, including a repeated click on an
        // already drained slot. Separate vanilla cursor updates do not advance the client's revision.
        menu.broadcastFullState();
    }
}
