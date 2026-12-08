package org.brahypno.maledict.compat.farmersdelight;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.common.item.weapon.antimony.BestialObsession;
import net.minecraft.world.item.Tier;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.List;

public final class GloamAntimonyKnife extends KnifeItem implements BestialObsession.Weapon {
    private GloamAntimonyKnife(Tier tier, Item.Properties properties) {
        super(tier, 0.5F, -2.0F, properties);
    }

    public static Item create(Tier tier, Item.Properties properties) {
        return new GloamAntimonyKnife(tier, properties);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return super.onLeftClickEntity(stack, player, entity) || BestialObsession.onLeftClick(stack, player, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        BestialObsession.appendTooltip(tooltip);
    }
}
