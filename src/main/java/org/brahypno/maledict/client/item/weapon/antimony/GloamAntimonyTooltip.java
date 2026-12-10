package org.brahypno.maledict.client.item.weapon.antimony;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.brahypno.maledict.common.item.equipment.GloamAntimonyArmor;
import org.brahypno.maledict.common.item.weapon.antimony.BestialObsession;
import org.brahypno.maledict.network.clientbound.ItemTooltipConfigPacket.Antimony;

import java.lang.ref.WeakReference;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class GloamAntimonyTooltip {
    private static WeakReference<ClientPacketListener> serverConnection = new WeakReference<>(null);
    private static Antimony serverSettings;

    private GloamAntimonyTooltip() {}

    public static void setServerSettings(Antimony settings) {
        serverConnection = new WeakReference<>(Minecraft.getInstance().getConnection());
        serverSettings = settings;
    }

    private static Antimony settings() {
        Minecraft minecraft = Minecraft.getInstance();
        var connection = minecraft.getConnection();
        return connection != null && minecraft.getSingleplayerServer() == null && connection == serverConnection.get()
                ? serverSettings : Antimony.current();
    }

    public static void appendWeaponDetails(List<Component> tooltip) {
        if (!showDetails(tooltip)) return;
        var damage = BigDecimal.valueOf(settings().damagePerHit());
        add(tooltip, "bestial_obsession.damage", number(damage),
                number(damage.multiply(BigDecimal.valueOf(BestialObsession.MAX_BONUS_STEPS))));
    }

    public static void appendArmorDetails(List<Component> tooltip) {
        var player = Minecraft.getInstance().player;
        if (player == null || !showDetails(tooltip)) return;
        var settings = settings();
        double missingHealth = GloamAntimonyArmor.missingHealthFraction(player);
        String lostPercent = currentValue(missingHealth * 100);
        double attackSpeed = GloamAntimonyArmor.attackSpeedBonus(missingHealth, settings.attackSpeed());
        double toughness = GloamAntimonyArmor.toughnessBonus(missingHealth, settings.toughness());
        add(tooltip, "stubborn_flesh.attack_speed", lostPercent, currentValue(attackSpeed * 100));
        add(tooltip, "stubborn_flesh.toughness", lostPercent, currentValue(toughness));
    }

    private static boolean showDetails(List<Component> tooltip) {
        if (Screen.hasShiftDown()) return true;
        tooltip.add(Component.translatable("tooltip.maledict.gloam_antimony.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
        return false;
    }

    private static void add(List<Component> tooltip, String key, Object... args) {
        tooltip.add(Component.translatable("tooltip.maledict." + key, args).withStyle(ChatFormatting.GRAY));
    }

    private static String number(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private static String currentValue(double value) {
        return number(BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP));
    }
}
