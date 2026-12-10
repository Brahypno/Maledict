package org.brahypno.maledict.common.item.equipment;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.weapon.antimony.GloamAntimonyTooltip;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictArmorMaterials;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.List;
import java.util.Map;

public final class GloamAntimonyArmor extends ArmorItem {
    private final ResourceLocation attackSpeedId;
    private final ResourceLocation toughnessId;
    private final ItemAttributeModifiers equippedModifiers;

    public GloamAntimonyArmor(Type type) {
        super(MaledictArmorMaterials.GLOAM_ANTIMONY, type, new Properties().durability(25 * type.getDurability(1)));
        attackSpeedId = modifierId(type, "attack_speed");
        toughnessId = modifierId(type, "toughness");
        var slot = EquipmentSlotGroup.bySlot(type.getSlot());
        equippedModifiers = super.getDefaultAttributeModifiers()
                .withModifierAdded(Attributes.ATTACK_SPEED,
                        new AttributeModifier(attackSpeedId, 0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slot)
                .withModifierAdded(Attributes.ARMOR_TOUGHNESS,
                        new AttributeModifier(toughnessId, 0, AttributeModifier.Operation.ADD_VALUE), slot);
    }

    public static ArmorMaterial createMaterial() {
        return new ArmorMaterial(Map.of(Type.HELMET, 3, Type.CHESTPLATE, 9, Type.LEGGINGS, 7, Type.BOOTS, 3),
                20, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.of(MaledictItems.GLOAM_ANTIMONY.get()),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "gloam_antimony"))),
                2.5F, 0.025F);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return equippedModifiers;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide || !(entity instanceof Player wearer) || wearer.getItemBySlot(getType().getSlot()) != stack) return;
        double lost = missingHealthFraction(wearer);
        updateModifier(wearer.getAttribute(Attributes.ATTACK_SPEED), attackSpeedId,
                attackSpeedBonus(lost, MaledictConfig.STUBBORN_FLESH_ATTACK_SPEED.get()));
        updateModifier(wearer.getAttribute(Attributes.ARMOR_TOUGHNESS), toughnessId,
                toughnessBonus(lost, MaledictConfig.STUBBORN_FLESH_TOUGHNESS.get()));
    }

    private static void updateModifier(AttributeInstance attribute, ResourceLocation id, double amount) {
        if (attribute == null) return;
        var previous = attribute.getModifier(id);
        if (previous == null || previous.amount() == amount) return;
        attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, previous.operation()));
    }

    private static ResourceLocation modifierId(Type type, String attribute) {
        return ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "stubborn_flesh/" + type.getName() + "/" + attribute);
    }

    public static double missingHealthFraction(Player wearer) {
        return Mth.clamp(1.0 - (double) wearer.getHealth() / wearer.getMaxHealth(), 0.0, 1.0);
    }

    public static double attackSpeedBonus(double missingHealth, double percentPerFivePercentLost) {
        return missingHealth * percentPerFivePercentLost / 5.0;
    }

    public static double toughnessBonus(double missingHealth, double pointsPerQuarterLost) {
        return missingHealth * pointsPerQuarterLost / 0.25;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.maledict.stubborn_flesh").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (FMLEnvironment.dist == Dist.CLIENT) GloamAntimonyTooltip.appendArmorDetails(tooltip);
    }
}
