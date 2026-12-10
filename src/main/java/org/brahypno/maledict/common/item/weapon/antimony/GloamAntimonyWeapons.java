package org.brahypno.maledict.common.item.weapon.antimony;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.maledict.common.item.weapon.incursus.MaledictItemTiers;

import java.util.List;

public final class GloamAntimonyWeapons {
    private GloamAntimonyWeapons() {}

    public static final class Sword extends SwordItem implements BestialObsession.Weapon {
        public Sword(Properties properties) {
            super(MaledictItemTiers.GLOAM_ANTIMONY, properties.attributes(createAttributes(MaledictItemTiers.GLOAM_ANTIMONY, 3, -2.4F)));
        }

        @Override
        public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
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

    public static final class Axe extends AxeItem implements BestialObsession.Weapon {
        public Axe(Properties properties) {
            super(MaledictItemTiers.GLOAM_ANTIMONY, properties.attributes(createAttributes(MaledictItemTiers.GLOAM_ANTIMONY, 5.0F, -3.0F)));
        }

        @Override
        public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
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
}
