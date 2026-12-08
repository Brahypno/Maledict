package org.brahypno.maledict.common.item.equipment;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.brahypno.maledict.client.item.equipment.GloamAntimonyArmorModel;
import org.brahypno.maledict.client.item.weapon.antimony.GloamAntimonyTooltip;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictItems;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public final class GloamAntimonyArmor extends ArmorItem {
    private final UUID attackSpeedId;
    private final UUID toughnessId;
    private final Multimap<Attribute, AttributeModifier> equippedModifiers;

    public GloamAntimonyArmor(Type type, Properties properties) {
        super(Material.INSTANCE, type, properties);
        attackSpeedId = modifierId(type, "attack_speed");
        toughnessId = modifierId(type, "toughness");
        // Equipment updates install and remove these UUIDs when the piece is put on or taken off.
        equippedModifiers = ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .putAll(super.getDefaultAttributeModifiers(type.getSlot()))
                .put(Attributes.ATTACK_SPEED, new AttributeModifier(attackSpeedId, "Stubborn Flesh", 0,
                        AttributeModifier.Operation.MULTIPLY_BASE))
                .put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(toughnessId, "Stubborn Flesh", 0,
                        AttributeModifier.Operation.ADDITION))
                .build();
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == getType().getSlot() ? equippedModifiers : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public void onInventoryTick(ItemStack stack, Level level, Player wearer, int slotIndex, int selectedIndex) {
        super.onInventoryTick(stack, level, wearer, slotIndex, selectedIndex);
        if (level.isClientSide || slotIndex != getType().getSlot().getIndex(wearer.getInventory().items.size())) return;

        double lost = missingHealthFraction(wearer);
        double speed = attackSpeedBonus(lost, MaledictConfig.STUBBORN_FLESH_ATTACK_SPEED.get());
        double toughness = toughnessBonus(lost, MaledictConfig.STUBBORN_FLESH_TOUGHNESS.get());
        updateEquippedModifier(wearer.getAttribute(Attributes.ATTACK_SPEED), attackSpeedId, speed);
        updateEquippedModifier(wearer.getAttribute(Attributes.ARMOR_TOUGHNESS), toughnessId, toughness);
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

    private static void updateEquippedModifier(AttributeInstance attribute, UUID id, double amount) {
        if (attribute == null) return;
        var previous = attribute.getModifier(id);
        if (previous == null || previous.getAmount() == amount) return;
        attribute.removeModifier(previous);
        attribute.addTransientModifier(new AttributeModifier(id, previous.getName(), amount, previous.getOperation()));
    }

    private static UUID modifierId(Type type, String attribute) {
        return UUID.nameUUIDFromBytes(("maledict:stubborn_flesh/" + type.getName() + "/" + attribute)
                .getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.maledict.stubborn_flesh").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (FMLEnvironment.dist == Dist.CLIENT) GloamAntimonyTooltip.appendArmorDetails(tooltip);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new GloamAntimonyArmorModel());
    }

    private enum Material implements ArmorMaterial {
        INSTANCE;

        @Override
        public int getDurabilityForType(Type type) {
            return switch (type) {
                case HELMET -> 275;
                case CHESTPLATE -> 400;
                case LEGGINGS -> 375;
                case BOOTS -> 325;
            };
        }

        @Override
        public int getDefenseForType(Type type) {
            return switch (type) {
                case HELMET, BOOTS -> 3;
                case CHESTPLATE -> 9;
                case LEGGINGS -> 7;
            };
        }

        @Override public int getEnchantmentValue() { return 20; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_DIAMOND; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(MaledictItems.GLOAM_ANTIMONY.get()); }
        @Override public String getName() { return "maledict:gloam_antimony"; }
        @Override public float getToughness() { return 2.5F; }
        @Override public float getKnockbackResistance() { return 0.025F; }
    }
}
