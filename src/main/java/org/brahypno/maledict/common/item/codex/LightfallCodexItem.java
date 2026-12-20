package org.brahypno.maledict.common.item.codex;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.network.MaledictNetwork;

public final class LightfallCodexItem extends Item {
    public LightfallCodexItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return open(level, player, hand);
    }

    public static InteractionResultHolder<ItemStack> open(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            MaledictNetwork.openLightfallCodex(serverPlayer);
        }
        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
