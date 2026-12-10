package org.brahypno.maledict.common.item.weapon.incursus;

import com.sammy.malum.common.block.storage.jar.SpiritJarBlockEntity;
import com.sammy.malum.common.data.component.SpiritJarContentsComponent;
import com.sammy.malum.common.data.component.pouch.SoulwovenPouchContentsComponent;
import com.sammy.malum.common.item.curiosities.pouch.SoulwovenPouchItem;
import com.sammy.malum.registry.common.item.MalumDataComponents;
import com.sammy.malum.registry.common.item.MalumItems;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.brahypno.maledict.network.serverbound.InfuseSpiritPacket;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.List;

public final class IncursusInfusionScenario {
    private IncursusInfusionScenario() {}

    public static void exercise(GameTestHelper helper, ServerPlayer player) {
        var menu = player.inventoryMenu;
        ItemStack blade = new ItemStack(MaledictItems.INCURSUS_BLADE.get());
        menu.setCarried(blade);
        Slot first = inventorySlot(player, 0);
        Slot second = inventorySlot(player, 1);
        first.set(new ItemStack(MalumSpiritTypes.ARCANE_SPIRIT.getSpiritShard(), 1));
        second.set(new ItemStack(MalumSpiritTypes.ARCANE_SPIRIT.getSpiritShard(), 3));
        var mode = InfuseSpiritPacket.Mode.MATCHING;
        new InfuseSpiritPacket(menu.containerId, (menu.getStateId() + 1) & 32767, first.index, mode).infuseOnServer(player);
        helper.assertTrue(first.getItem().getCount() == 1 && second.getItem().getCount() == 3,
                "A stale request must leave both spirit stacks intact");
        new InfuseSpiritPacket(menu.containerId, menu.getStateId(), first.index, mode).infuseOnServer(player);
        helper.assertTrue(first.getItem().isEmpty() && second.getItem().isEmpty()
                        && IncursusBladeItem.getStat(blade, IncursusBladeItem.MAGIC_DAMAGE) == 1
                        && IncursusBladeItem.getUpgradeProgress(blade, IncursusBladeItem.MAGIC_DAMAGE) == 1,
                "Matching infusion must debit both stacks exactly once");

        ItemStack pouch = new ItemStack(MalumItems.SOULWOVEN_POUCH.get());
        var pouchItem = (SoulwovenPouchItem) pouch.getItem();
        pouchItem.setContents(pouch, new SoulwovenPouchContentsComponent(List.of(
                new ItemStack(MalumSpiritTypes.EARTHEN_SPIRIT.getSpiritShard(), 3),
                new ItemStack(MalumSpiritTypes.AQUEOUS_SPIRIT.getSpiritShard(), 3), new ItemStack(Items.FLINT))));
        first.set(pouch);
        helper.assertTrue(IncursusSpiritInfusion.infuse(player, first, false), "A Soulwoven Pouch must feed both spirit types");
        helper.assertTrue(pouchItem.getContents(first.getItem()).size() == 1
                        && pouchItem.getContents(first.getItem()).getItemUnsafe(0).is(Items.FLINT)
                        && IncursusBladeItem.getStat(blade, IncursusBladeItem.ATTACK_DAMAGE) == 1
                        && IncursusBladeItem.getStat(blade, IncursusBladeItem.POWDER_SNOW_DAMAGE) == 1,
                "Pouch infusion must preserve unrelated contents");

        var jarContents = new SpiritJarContentsComponent(MalumSpiritTypes.INFERNAL_SPIRIT, 6);
        ItemStack jarStack = new ItemStack(MalumItems.SPIRIT_JAR.get());
        jarStack.set(MalumDataComponents.SPIRIT_JAR_CONTENTS, jarContents);
        first.set(jarStack);
        helper.assertTrue(IncursusSpiritInfusion.infuse(player, first, false)
                        && !first.getItem().has(MalumDataComponents.SPIRIT_JAR_CONTENTS),
                "An item jar must lose its contents component when drained");

        menu.setCarried(ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.MAIN_HAND, blade);
        BlockPos relative = new BlockPos(1, 2, 1);
        helper.setBlock(relative, ((BlockItem) jarStack.getItem()).getBlock());
        BlockPos position = helper.absolutePos(relative);
        try {
            var jar = (SpiritJarBlockEntity) helper.getLevel().getBlockEntity(position);
            jar.contents = new SpiritJarContentsComponent(MalumSpiritTypes.INFERNAL_SPIRIT, 12);
            var use = new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, position,
                    new BlockHitResult(Vec3.atCenterOf(position), Direction.UP, position, false));
            NeoForge.EVENT_BUS.post(use);
            helper.assertTrue(use.isCanceled() && (jar.contents == null || jar.contents.count() == 0)
                            && IncursusBladeItem.getStat(blade, IncursusBladeItem.INFERNAL_POWER) == 2,
                    "A placed jar must deposit through its native handler");
        } finally {
            helper.setBlock(relative, Blocks.AIR);
        }
    }

    private static Slot inventorySlot(ServerPlayer player, int index) {
        return player.inventoryMenu.slots.stream()
                .filter(slot -> slot.container == player.getInventory() && slot.getContainerSlot() == index)
                .findFirst().orElseThrow();
    }
}
