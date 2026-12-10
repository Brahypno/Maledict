package org.brahypno.maledict.common.item.weapon.incursus;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import org.brahypno.maledict.registry.MaledictItems;

public enum MaledictItemTiers implements Tier {
    INCURSUS,
    GLOAM_ANTIMONY;

    @Override
    public int getUses() {
        return this == GLOAM_ANTIMONY ? 1280 : 2500;
    }

    @Override
    public float getSpeed() {
        return this == GLOAM_ANTIMONY ? 9.0f : 8.0f;
    }

    @Override
    public float getAttackDamageBonus() {
        return this == GLOAM_ANTIMONY ? 3.0f : 4.0f;
    }

    @Override
    public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
        return net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
        return this == GLOAM_ANTIMONY ? 20 : 40;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(this == GLOAM_ANTIMONY ? MaledictItems.GLOAM_ANTIMONY.get() : Items.NETHER_STAR);
    }
}
