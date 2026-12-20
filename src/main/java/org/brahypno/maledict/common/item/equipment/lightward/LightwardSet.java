package org.brahypno.maledict.common.item.equipment.lightward;

import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.brahypno.maledict.client.item.equipment.lightward.LightwardClientState;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 扬弃逐光六件套：四件护甲 + 神侵恶刃 + 一把斧；只算穿戴 / 手持的件数。
 */
public final class LightwardSet {
    /**
     * 2 级：弃形，灵魂护盾尚存时 +15% 移速。
     */
    public static final int SPEED_THRESHOLD = 2;
    /**
     * 3 级：以魂代形，灵魂护盾尚存时追加抵消最终伤害。
     */
    public static final int ABNEGATION_THRESHOLD = 3;
    /**
     * 4 级：未竟飞升，附魔增幅按灵魂护盾充盈度取 0..3。
     */
    public static final int ENCHANT_THRESHOLD = 4;
    public static final int WEAPON_THRESHOLD = 5;
    public static final int FULL_SET = 6;

    /**
     * 充盈度分档：≤30% 给 +1，≤60% 给 +2，其余 +3；0% 一点都不给。
     */
    public static final double ASCENSION_LOW_FILL = 0.30D;
    public static final double ASCENSION_MID_FILL = 0.60D;
    public static final int ASCENSION_MAX_BONUS = 3;

    public static final String ENCHANTMENT_TOOLTIP_KEY =
            "tooltip.maledict.aufheben_lightward.enchantment";

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    // Max durability can itself depend on enchantments (e.g. SMC's netherite cladding).
    // Only nested lookups on the same stack should read the stored levels directly.
    private static final ThreadLocal<Set<ItemStack>> CHECKING_DURABILITY =
            ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

    private LightwardSet() {
    }

    public static boolean retainsLastPoint(ItemStack stack) {
        return stack.getItem() instanceof LightwardArmorItem
                || stack.getItem() instanceof IncursusBladeItem
                || stack.is(MaledictItems.LOVER_AXE.get());
    }

    public static boolean isBroken(ItemStack stack) {
        if (!retainsLastPoint(stack)) return false;
        Set<ItemStack> checking = CHECKING_DURABILITY.get();
        if (!checking.add(stack)) return false;
        try {
            return stack.getDamageValue() >= stack.getMaxDamage() - 1;
        } finally {
            checking.remove(stack);
        }
    }

    public static boolean isArmor(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MaledictTags.AUFHEBEN_LIGHTWARD_ARMOR) && !isBroken(stack);
    }

    public static boolean isWeapon(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MaledictTags.AUFHEBEN_LIGHTWARD_WEAPONS) && !isBroken(stack);
    }

    public static boolean isBlade(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MaledictTags.AUFHEBEN_LIGHTWARD_BLADES) && !isBroken(stack);
    }

    public static boolean isAxe(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MaledictTags.AUFHEBEN_LIGHTWARD_AXES) && !isBroken(stack);
    }

    public static boolean isSetPiece(ItemStack stack) {
        return isArmor(stack) || isWeapon(stack);
    }

    public static int equippedPieces(LivingEntity owner) {
        if (owner == null){
            return 0;
        }
        int pieces = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (isArmor(owner.getItemBySlot(slot))){
                pieces++;
            }
        }
        if (isBlade(owner.getMainHandItem()) || isBlade(owner.getOffhandItem())){
            pieces++;
        }
        if (isAxe(owner.getMainHandItem()) || isAxe(owner.getOffhandItem())){
            pieces++;
        }
        return pieces;
    }

    public static int levelIfEquipped(LivingEntity owner, ItemStack stack) {
        if (owner == null || !isSetPiece(stack) || !isEquipped(owner, stack)){
            return 0;
        }
        return equippedPieces(owner);
    }

    /**
     * 附魔读取入口没有持有者参数，只能在查询时反查。
     */
    public static int activeLevelFor(ItemStack stack) {
        if (!isSetPiece(stack)){
            return 0;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread()){
            int best = 0;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                best = Math.max(best, levelIfEquipped(player, stack));
            }
            return best;
        }
        if (FMLEnvironment.dist == Dist.CLIENT){
            return LightwardClientState.activeLevelFor(stack);
        }
        return 0;
    }

    public static int enchantBonus(ItemStack stack) {
        if (!isSetPiece(stack)){
            return 0;
        }
        LivingEntity owner = activeOwner(stack);
        return owner == null ? 0 : enchantBonus(owner, stack);
    }

    /**
     * 未竟飞升：充盈度 = 灵魂护盾实际值 / 容量。0% 不增幅，≤30% 给 +1，≤60% 给 +2，其余 +3。
     * 容量为 0 时视作充盈度 0。
     */
    public static int enchantBonus(LivingEntity owner, ItemStack stack) {
        if (owner == null || levelIfEquipped(owner, stack) < ENCHANT_THRESHOLD){
            return 0;
        }
        double fill = soulWardFill(owner);
        if (fill <= 0.0D){
            return 0;
        }
        if (fill <= ASCENSION_LOW_FILL){
            return 1;
        }
        return fill <= ASCENSION_MID_FILL ? 2 : ASCENSION_MAX_BONUS;
    }

    /**
     * 灵魂护盾当前值，直接读 Malum 的玩家数据；非玩家恒为 0。
     */
    public static double soulWard(LivingEntity owner) {
        if (!(owner instanceof Player player)){
            return 0.0D;
        }
        return MalumPlayerDataCapability.getCapability(player).soulWardHandler.soulWard;
    }

    /**
     * 灵魂护盾理论值，即 Malum 的灵魂护盾容量属性。
     */
    public static double soulWardCapacity(LivingEntity owner) {
        return owner == null ? 0.0D : owner.getAttributeValue(AttributeRegistry.SOUL_WARD_CAP.get());
    }

    /**
     * 实际值 / 理论值，夹在 0..1；容量非正时算 0。
     */
    public static double soulWardFill(LivingEntity owner) {
        double capacity = soulWardCapacity(owner);
        if (capacity <= 0.0D){
            return 0.0D;
        }
        return Math.min(1.0D, Math.max(0.0D, soulWard(owner) / capacity));
    }

    public static boolean hasSoulWard(LivingEntity owner) {
        return soulWard(owner) > 0.0D;
    }

    /**
     * 2 件套：灵魂护盾尚存时给移速。
     */
    public static boolean grantsSpeedBonus(LivingEntity owner) {
        return owner != null && equippedPieces(owner) >= SPEED_THRESHOLD && hasSoulWard(owner);
    }

    /**
     * 3 件套：灵魂护盾尚存时追加抵消最终伤害。
     */
    public static boolean grantsAbnegation(LivingEntity owner) {
        return owner != null && equippedPieces(owner) >= ABNEGATION_THRESHOLD && hasSoulWard(owner);
    }

    /**
     * 与 {@link #activeLevelFor} 同一套反查，但返回唯一持有者本身，护盾值只能从他的数据里取。
     */
    public static LivingEntity activeOwner(ItemStack stack) {
        if (!isSetPiece(stack)){
            return null;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.isSameThread()){
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (isEquipped(player, stack)){
                    return player;
                }
            }
            return null;
        }
        if (FMLEnvironment.dist == Dist.CLIENT){
            return LightwardClientState.activeOwnerFor(stack);
        }
        return null;
    }

    /**
     * 5 级：主手这把套装武器解锁「武器攻击更加真实」。这是整次挥砍唯一的门禁读数 —— 轻档探针补满
     * （{@code compensateDamage}）与认主生物的连带一刀（{@code IncursusBladeAttack#ownerOf}）共用它。
     */
    public static boolean unlocksWeaponTopUp(LivingEntity owner, ItemStack stack) {
        if (owner == null || !isWeapon(stack) || owner.getMainHandItem() != stack){
            return false;
        }
        return equippedPieces(owner) >= WEAPON_THRESHOLD;
    }

    public static int boostedEnchantmentLevel(ItemStack stack, Enchantment enchantment) {
        int rawLevel = EnchantmentHelper.getTagEnchantmentLevel(enchantment, stack);
        if (rawLevel <= 0 || CHECKING_DURABILITY.get().contains(stack)){
            return rawLevel;
        }
        if (isBroken(stack) && enchantment != Enchantments.MENDING && !enchantment.isCurse()){
            return 0;
        }
        return rawLevel + enchantBonus(stack);
    }

    public static Map<Enchantment, Integer> boostedEnchantments(ItemStack stack) {
        Map<Enchantment, Integer> raw =
                EnchantmentHelper.deserializeEnchantments(stack.getEnchantmentTags());
        if (raw.isEmpty() || CHECKING_DURABILITY.get().contains(stack)) return raw;
        if (isBroken(stack)){
            raw.keySet().removeIf(enchantment -> enchantment != Enchantments.MENDING && !enchantment.isCurse());
            return raw;
        }
        int bonus = enchantBonus(stack);
        if (bonus <= 0){
            return raw;
        }
        Map<Enchantment, Integer> boosted = new LinkedHashMap<>(raw.size());
        raw.forEach((enchantment, level) ->
                            boosted.put(enchantment, level > 0 ? level + bonus : level));
        return boosted;
    }

    public static int viewerPieces() {
        return FMLEnvironment.dist == Dist.CLIENT ? LightwardClientState.viewerPieces() : 0;
    }

    public static boolean viewerMainhandUnlocked() {
        return FMLEnvironment.dist == Dist.CLIENT && LightwardClientState.viewerMainhandUnlocked();
    }

    public static boolean viewerHasSoulWard() {
        return FMLEnvironment.dist == Dist.CLIENT && LightwardClientState.viewerHasSoulWard();
    }

    public static double viewerSoulWardFill() {
        return FMLEnvironment.dist == Dist.CLIENT ? LightwardClientState.viewerSoulWardFill() : 0.0D;
    }

    /**
     * 原版附魔行已被藏起，这里按 NBT 顺序补回；4 级起显示「有效等级（真实等级+增幅）」。
     */
    public static void appendEnchantments(ItemStack stack, List<Component> tooltip) {
        if (isBroken(stack)){
            tooltip.add(Component.translatable("tooltip.maledict.aufheben_lightward.broken").withStyle(ChatFormatting.RED));
        }
        if (!shouldAppendEnchantments(stack)){
            return;
        }
        Map<Enchantment, Integer> raw =
                EnchantmentHelper.deserializeEnchantments(stack.getEnchantmentTags());
        int bonus = enchantBonus(stack);
        for (Map.Entry<Enchantment, Integer> entry : raw.entrySet()) {
            int level = entry.getValue();
            if (level <= 0){
                continue;
            }
            Enchantment enchantment = entry.getKey();
            if (bonus <= 0){
                tooltip.add(enchantment.getFullname(level));
                continue;
            }
            tooltip.add(Component.translatable(
                    ENCHANTMENT_TOOLTIP_KEY,
                    effectiveName(enchantment, level + bonus),
                    roman(level),
                    roman(bonus)).withStyle(ChatFormatting.GRAY));
        }
    }

    private static boolean shouldAppendEnchantments(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null || !tag.contains("HideFlags", 99);
    }

    /**
     * 原版 enchantment.level.N 只翻到 10，超过十级会露出翻译键。
     */
    private static Component effectiveName(Enchantment enchantment, int level) {
        MutableComponent name = Component.translatable(enchantment.getDescriptionId());
        name.withStyle(enchantment.isCurse() ? ChatFormatting.RED : ChatFormatting.GRAY);
        if (level != 1 || enchantment.getMaxLevel() != 1){
            name.append(Component.literal(" ")).append(Component.literal(roman(level)));
        }
        return name;
    }

    private static final int[] ROMAN_VALUES = {
            1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1
    };
    private static final String[] ROMAN_SYMBOLS = {
            "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"
    };

    private static String roman(int value) {
        if (value <= 0){
            return "0";
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (value >= ROMAN_VALUES[i]) {
                result.append(ROMAN_SYMBOLS[i]);
                value -= ROMAN_VALUES[i];
            }
        }
        return result.toString();
    }

    private static boolean isEquipped(LivingEntity owner, ItemStack stack) {
        if (isArmor(stack)){
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                if (owner.getItemBySlot(slot) == stack){
                    return true;
                }
            }
            return false;
        }
        if (isWeapon(stack)){
            return owner.getMainHandItem() == stack || owner.getOffhandItem() == stack;
        }
        return false;
    }
}
