package org.brahypno.maledict.client.item.weapon.incursus;

import org.brahypno.maledict.common.item.equipment.lightward.LightwardSet;
import com.mojang.blaze3d.platform.InputConstants;
import com.sammy.malum.core.systems.spirit.type.SpiritLike;
import com.sammy.malum.registry.common.magic.MalumSpiritTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeEffects;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusSpiritInfusion;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusUpgradeCurve;
import org.brahypno.maledict.network.MaledictNetwork;
import org.brahypno.maledict.network.serverbound.InfuseSpiritPacket;
import org.lwjgl.glfw.GLFW;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;

/**
 * 神侵恶刃的客户端交互与物品提示。
 */
@EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class IncursusBladeClientEvents {
    private static Map<String, IncursusUpgradeCurve> serverCurves = Map.of();

    public static void setServerCurves(Map<String, IncursusUpgradeCurve> curves) {
        serverCurves = curves;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        serverCurves = Map.of();
        infusionPress = null;
        infusionMenu = null;
    }

    public static IncursusUpgradeCurve tooltipCurve(String statKey) {
        IncursusUpgradeCurve curve = serverCurves.get(statKey);
        return curve != null ? curve : IncursusBladeItem.configuredUpgradeCurve(statKey);
    }

    /**
     * 按下锁：一次按下只放一刀。清空时机是攻击键抬起，见 {@link #onClientTick}。
     */
    private static boolean attackLatched;
    private static Screen infusionPress;
    private static AbstractContainerMenu infusionMenu;
    private static int nextInfusionRevision;

    @SubscribeEvent
    public static void onInventoryPress(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_RIGHT){
            return;
        }
        infusionPress = null;
        if (Screen.hasShiftDown() || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)){
            return;
        }
        var player = Minecraft.getInstance().player;
        if (player == null || player.containerMenu != screen.getMenu()){
            return;
        }
        Slot slot = screen.findSlot(event.getMouseX(), event.getMouseY());
        if (slot == null){
            return;
        }
        if (screen instanceof CreativeModeInventoryScreen){
            if (IncursusSpiritInfusion.infuseCreativeStorage(player, slot, IncursusBladeClientEvents::tooltipCurve)){
                player.inventoryMenu.broadcastChanges();
                consumeInfusionClick(event, screen);
            }
            return;
        }
        long window = Minecraft.getInstance().getWindow().getWindow();
        boolean control = InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                          || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_CONTROL);
        InfuseSpiritPacket.Mode mode = InfuseSpiritPacket.modeFor(player, slot, control);
        if (mode != null){
            AbstractContainerMenu menu = screen.getMenu();
            int revision = menu.getStateId();
            // Each request returns exactly one snapshot. Reserve its revision so that a second click
            // made before that snapshot arrives can address the state produced by the first.
            if (menu == infusionMenu && ((nextInfusionRevision - revision) & 32767) < 16384){
                revision = nextInfusionRevision;
            }
            infusionMenu = menu;
            nextInfusionRevision = (revision + 1) & 32767;
            consumeInfusionClick(event, screen);
            MaledictNetwork.sendInfuseSpirit(new InfuseSpiritPacket(menu.containerId, revision, slot.index, mode));
        }
    }

    private static void consumeInfusionClick(ScreenEvent.MouseButtonPressed.Pre event, AbstractContainerScreen<?> screen) {
        infusionPress = screen;
        // This press breaks a vanilla double-click sequence even though vanilla won't receive it.
        screen.lastClickSlot = null;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onInventoryRelease(ScreenEvent.MouseButtonReleased.Pre event) {
        // With an occupied cursor vanilla sends PICKUP on release, including when the press was cancelled.
        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && event.getScreen() == infusionPress){
            infusionPress = null;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        if (event.getScreen() == infusionPress){
            infusionPress = null;
        }
        infusionMenu = null;
    }

    @SubscribeEvent
    public static void onCreativeInfusion(ItemStackedOnOtherEvent event) {
        var player = event.getPlayer();
        Slot slot = event.getSlot();
        if (!player.level().isClientSide() || !player.isCreative()
            || !(Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen)
            || event.getClickAction() != ClickAction.SECONDARY || slot.container != player.getInventory()
            || !slot.mayPickup(player) || !(slot.getItem().getItem() instanceof IncursusBladeItem)){
            return;
        }
        // The creative catalog owns its cursor locally. Preserve its original, single loose-stack edit
        // through vanilla creative slot synchronization; no infusion request carries client-owned items.
        ItemStack cursor = player.containerMenu.getCarried();
        if (IncursusBladeItem.absorbSpiritStack(slot.getItem(), cursor.copy(), IncursusBladeClientEvents::tooltipCurve)){
            slot.setChanged();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.isAttack()
                || event.getHand() != InteractionHand.MAIN_HAND
                || minecraft.player == null
                || !(minecraft.player.getMainHandItem().getItem() instanceof IncursusBladeItem)) {
            return;
        }

        // 按住左键对着方块时，原版会在 Minecraft#continueAttack 里每 tick 触发一次这个点击事件，
        // 所以按住期间重复来的那一份只压掉原版出手：不再发包、不摆手、也不清蓄力。
        // 一次按下仍然是一刀，轻点照原版规则出弱刀——出伤层不加频率闸。
        event.setCanceled(true);
        if (attackLatched || LightwardSet.isBroken(minecraft.player.getMainHandItem())){
            // 摆手开关默认是 true，而且取消与否都生效；不显式关掉的话，按住时手臂仍会每 tick 摆一次。
            event.setSwingHand(false);
            return;
        }
        attackLatched = true;
        event.setSwingHand(true);
        MaledictNetwork.sendRadialAttack();
        minecraft.player.resetAttackStrengthTicker();
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!Minecraft.getInstance().options.keyAttack.isDown()) {
            attackLatched = false;
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof IncursusBladeItem)){
            return;
        }

        List<Component> tooltip = event.getToolTip();
        addDescription(event, tooltip);
        // 冻结属性已经是主手属性修饰符，原版属性 tooltip 会自己列出；
        // 这里不再手写一行，避免同一条修饰符出现两次。
    }

    private static void addDescription(ItemTooltipEvent event, List<Component> tooltip) {
        int index = Math.min(1, tooltip.size());
        tooltip.add(index++, Component.translatable("tooltip.maledict.incursus_blade.description")
                                      .withStyle(ChatFormatting.GRAY));
        if (!IncursusBladeItem.hasAllStatsAtLeast(
                event.getItemStack(), IncursusBladeItem.FINAL_DAMAGE_LEVEL)){
            tooltip.add(index++, Component.translatable("tooltip.maledict.incursus_blade.unlock_hint")
                                          .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (!Screen.hasShiftDown()){
            tooltip.add(index, Component.translatable("tooltip.maledict.incursus_blade.hold_shift")
                                        .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        tooltip.add(index++, Component.translatable("tooltip.maledict.incursus_blade.infusion")
                                      .withStyle(ChatFormatting.GRAY));
        tooltip.add(index++, Component.translatable("tooltip.maledict.incursus_blade.infuse_jar")
                                      .withStyle(ChatFormatting.GRAY));
        tooltip.add(index++, Component.translatable("tooltip.maledict.incursus_blade.infuse_matching")
                                      .withStyle(ChatFormatting.GRAY));
        index = addSpiritLine(event, tooltip, index, MalumSpiritTypes.EARTHEN_SPIRIT,
                              IncursusBladeItem.ATTACK_DAMAGE, "earthen");
        index = addSpiritLine(event, tooltip, index, MalumSpiritTypes.AQUEOUS_SPIRIT,
                              IncursusBladeItem.POWDER_SNOW_DAMAGE, "aqueous");
        index = addSpiritLine(event, tooltip, index, MalumSpiritTypes.ARCANE_SPIRIT,
                              IncursusBladeItem.MAGIC_DAMAGE, "arcane");
        index = addSpiritLine(event, tooltip, index, MalumSpiritTypes.AERIAL_SPIRIT,
                              IncursusBladeItem.AERIAL_PROGRESS, "aerial");
        index = addSpiritLine(event, tooltip, index, MalumSpiritTypes.SACRED_SPIRIT,
                              IncursusBladeItem.SACRED_POWER, "sacred");
        index = addSpiritLine(event, tooltip, index, MalumSpiritTypes.INFERNAL_SPIRIT,
                              IncursusBladeItem.INFERNAL_POWER, "infernal");
        index = addSpiritLine(event, tooltip, index, MalumSpiritTypes.ELDRITCH_SPIRIT,
                              IncursusBladeItem.ELDRITCH_ABSORPTION, "eldritch");
        addSpiritLine(event, tooltip, index, MalumSpiritTypes.WICKED_SPIRIT,
                      IncursusBladeItem.WICKED_CRITICAL_DAMAGE, "wicked");
    }

    private static int addSpiritLine(
            ItemTooltipEvent event,
            List<Component> tooltip,
            int index,
            SpiritLike spiritType,
            String statKey,
            String translationSuffix) {
        double value = IncursusBladeItem.getStat(event.getItemStack(), statKey);
        long progress = IncursusBladeItem.getUpgradeProgress(event.getItemStack(), statKey);
        long cost = tooltipCurve(statKey).nextCost(value);
        Object displayedCost = cost == IncursusUpgradeCurve.UNPAYABLE_COST
                               ? Component.translatable("tooltip.maledict.incursus_blade.cost_out_of_range") : cost;
        String translationKey = "tooltip.maledict.incursus_blade.spirit." + translationSuffix;
        MutableComponent line = statKey.equals(IncursusBladeItem.INFERNAL_POWER)
                         ? Component.translatable(translationKey, format(value), progress, displayedCost,
                                                  IncursusBladeEffects.infernalLootingBonus(value))
                         : Component.translatable(translationKey, format(value), progress, displayedCost);
        tooltip.add(index, line.withStyle(style -> style.withColor(spiritType.getTextColor(false))));
        return index + 1;
    }

    private static String format(double value) {
        return new DecimalFormat("#.##").format(value);
    }

    private IncursusBladeClientEvents() {
    }
}
