package org.brahypno.maledict.common.item.weapon.antimony;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.common.item.weapon.incursus.MaledictItemTiers;

import java.util.List;

public final class GloamAntimonyWeapons {
    private GloamAntimonyWeapons() {}

    public static final class Sword extends SwordItem implements BestialObsession.Weapon {
        public Sword(Properties properties) {
            super(MaledictItemTiers.GLOAM_ANTIMONY, 3, -2.4F, properties);
        }

        @Override
        public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
            return BestialObsession.onLeftClick(stack, player, entity);
        }

        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            BestialObsession.appendTooltip(tooltip);
        }
    }

    public static final class Axe extends AxeItem implements BestialObsession.Weapon {
        public Axe(Properties properties) {
            super(MaledictItemTiers.GLOAM_ANTIMONY, 5.0F, -3.0F, properties);
        }

        @Override
        public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
            return BestialObsession.onLeftClick(stack, player, entity);
        }

        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
            super.appendHoverText(stack, level, tooltip, flag);
            BestialObsession.appendTooltip(tooltip);
        }
    }
}
