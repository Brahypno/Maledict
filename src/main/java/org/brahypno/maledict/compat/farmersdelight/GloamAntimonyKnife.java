package org.brahypno.maledict.compat.farmersdelight;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.maledict.common.item.weapon.antimony.BestialObsession;
import net.minecraft.world.item.Tier;
import vectorwing.farmersdelight.common.item.KnifeItem;

import java.util.List;

public final class GloamAntimonyKnife extends KnifeItem implements BestialObsession.Weapon {
    private GloamAntimonyKnife(Tier tier, Item.Properties properties) {
        super(tier, properties.attributes(createAttributes(tier, 0.5F, -2.0F)));
    }

    public static Item create(Tier tier, Item.Properties properties) {
        return new GloamAntimonyKnife(tier, properties);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (super.onLeftClickEntity(stack, player, entity)) return true;
        BestialObsession.beginAttack(stack, player, entity);
        return false;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        BestialObsession.landed(stack, target, attacker);
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        BestialObsession.appendTooltip(tooltip);
    }
}
