package org.brahypno.maledict.common.item.equipment.lightward;

import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.core.handlers.SoulWardHandler;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.combat.refulgence.RefulgenceAbility;
import org.brahypno.maledict.common.combat.refulgence.RefulgencePending;
import org.brahypno.maledict.config.MaledictConfig;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 2 级弃形与 3 级以魂代形。
 *
 * <p>两件套只要灵魂护盾还有一点存量就加 15% 移速；三件套在灵魂护盾尚存时，对
 * {@code LivingDamageEvent} 里的最终伤害再抵消一份，被抵消的部分照 Malum 的规矩从护盾里扣。
 */
@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LightwardSetEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void removeBrokenAttributes(ItemAttributeModifierEvent event) {
        if (LightwardSet.isBroken(event.getItemStack())) event.clearModifiers();
    }

    @SubscribeEvent
    public static void preventBrokenAttack(AttackEntityEvent event) {
        if (LightwardSet.isBroken(event.getEntity().getMainHandItem())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void preventBrokenMining(PlayerInteractEvent.LeftClickBlock event) {
        if (LightwardSet.isBroken(event.getItemStack())) event.setCanceled(true);
    }

    private static final Set<ServerPlayer> WEARERS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final UUID SPEED_MODIFIER_ID = UUID.nameUUIDFromBytes(
            "maledict:aufheben_lightward/abnegation_speed".getBytes(StandardCharsets.UTF_8));
    private static final double SPEED_BONUS = 0.15D;

    @SubscribeEvent
    public static void equipmentChanged(LivingEquipmentChangeEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) refreshEquipment(player);
    }

    @SubscribeEvent
    public static void syncEquipment(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) refreshEquipment(event.getPlayer());
        else event.getPlayerList().getPlayers().forEach(LightwardSetEvents::refreshEquipment);
    }

    private static void refreshEquipment(ServerPlayer player) {
        if (LightwardSet.equippedPieces(player) >= LightwardSet.SPEED_THRESHOLD) {
            WEARERS.add(player);
            updateSpeed(player, LightwardSet.hasSoulWard(player));
        } else if (WEARERS.remove(player)) updateSpeed(player, false);
    }

    // Malum exposes no event for every ward change, including passive recovery.
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && event.player instanceof ServerPlayer player && WEARERS.contains(player))
            updateSpeed(player, LightwardSet.hasSoulWard(player));
    }

    private static void updateSpeed(ServerPlayer player, boolean wanted) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null){
            return;
        }
        boolean present = speed.getModifier(SPEED_MODIFIER_ID) != null;
        if (wanted && !present){
            speed.addTransientModifier(new AttributeModifier(
                    SPEED_MODIFIER_ID, "Lightward abnegation speed", SPEED_BONUS,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }else if (!wanted && present){
            speed.removeModifier(SPEED_MODIFIER_ID);
        }
    }

    /**
     * <p>挂 {@code LivingDamageEvent} 而不是 {@code LivingHurtEvent}：这个事件里的量已经过了护甲、
     * 附魔保护与伤害吸收的结算，正是会被从生命里扣掉的那份「最终伤害」。Malum 的灵魂护盾在前面的
     * {@code LivingHurtEvent} 里已经跑完，所以这里不再有物理 30% / 魔法 90% 的分流可重复，只补一份
     * 统一比例的抵消。{@link EventPriority#LOWEST} 是为了排在其它同类修改之后。
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntity().level().isClientSide()){
            return;
        }
        if (event.isCanceled() || event.getAmount() <= 0.0F){
            return;
        }
        if (!(event.getEntity() instanceof Player player) || !LightwardSet.grantsAbnegation(player)){
            return;
        }
        double reduction = MaledictConfig.LIGHTWARD_ABNEGATION_REDUCTION.get();
        float amount = event.getAmount();
        float absorbed = (float) (amount * reduction);
        if (absorbed <= 0.0F){
            return;
        }
        SoulWardHandler handler = MalumPlayerDataCapability.getCapability(player).soulWardHandler;
        double integrity = player.getAttributeValue(AttributeRegistry.SOUL_WARD_INTEGRITY.get());
        if (integrity != 0.0D){
            handler.soulWard = Math.max(0.0D, handler.soulWard - absorbed / integrity);
        }else {
            handler.soulWard = 0.0D;
        }
        event.setAmount(amount - absorbed);
        // 反照的第二个充能点：这是本阶段额外减免掉的一份，和 Malum 原生护盾那一份是两笔独立账，
        // 不能互相相减，也不重复扣护盾。只在服务端玩家身上登记，等 LivingDamageEvent 的 MONITOR 确认。
        //需要有反照能力才会记录
        if (player instanceof ServerPlayer serverPlayer && RefulgenceAbility.holds(player)){
            RefulgencePending.recordAbandonment(event, serverPlayer, absorbed, event.getSource());
        }
        MalumPlayerDataCapability.syncTrackingAndSelf(player);
    }

    private LightwardSetEvents() {
    }
}
