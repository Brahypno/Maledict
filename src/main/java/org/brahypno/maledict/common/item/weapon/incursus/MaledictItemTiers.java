package org.brahypno.maledict.common.item.weapon.incursus;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.TierSortingRegistry;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.List;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public enum MaledictItemTiers implements Tier {
    INCURSUS,
    GLOAM_ANTIMONY;

    public static void register() {
        TierSortingRegistry.registerTier(GLOAM_ANTIMONY,
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony"),
                List.of(Tiers.DIAMOND), List.of(Tiers.NETHERITE));
    }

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
    public int getLevel() {
        return 3;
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
