package org.brahypno.maledict.common.item.weapon.antimony;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.weapon.antimony.GloamAntimonyTooltip;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.network.BestialClawPacket;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = Maledict.MODID)
public final class BestialObsession {
    public static final int MAX_BONUS_STEPS = 5;
    public static final int WINDOW_TICKS = 100;
    private static final Map<Player, Chain> CHAINS = new WeakHashMap<>();
    private static final Map<Player, Attack> ATTACKS = new WeakHashMap<>();

    private record Chain(UUID target, ResourceKey<Level> dimension, int hits, long expiresAt) {
        boolean matches(LivingEntity entity, long now) {
            return now < expiresAt && dimension.equals(entity.level().dimension()) && target.equals(entity.getUUID());
        }
    }

    private record Attack(ItemStack weapon, UUID target, long tick, int step, BestialClawPacket impact, boolean evaluated) {
        boolean matches(Player player, LivingEntity entity, ItemStack held) {
            return weapon == held && tick == player.level().getGameTime() && target.equals(entity.getUUID());
        }
    }

    /** The three weapons share the player's current target chain. */
    public interface Weapon {}

    public static void appendTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.maledict.bestial_obsession").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (FMLEnvironment.dist == Dist.CLIENT) GloamAntimonyTooltip.appendWeaponDetails(tooltip);
    }

    public static void beginAttack(ItemStack weapon, Player player, Entity entity) {
        if (player.level().isClientSide) return;
        ATTACKS.remove(player);
        Entity root = entity instanceof PartEntity<?> part ? part.getParent() : entity;
        if (!(root instanceof LivingEntity target)) {
            if (CHAINS.remove(player) != null) sync(player, -1);
            return;
        }
        if (target == player || !target.isAlive() || !entity.isAttackable() || entity.skipAttackInteraction(player)) return;
        long now = player.level().getGameTime();
        Chain chain = CHAINS.get(player);
        if (chain != null && !chain.matches(target, now)) {
            CHAINS.remove(player);
            sync(player, -1);
            chain = null;
        }
        int step = chain == null ? 0 : Math.min(chain.hits, MAX_BONUS_STEPS);
        // Capture the struck part before knockback, but publish only once the main hit lands.
        var impact = BestialClawPacket.capture(player, entity, target, weapon, step,
                chain != null && chain.hits == MAX_BONUS_STEPS);
        ATTACKS.put(player, new Attack(weapon, target.getUUID(), now, step, impact, false));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void applyPrimaryBonus(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        if (!(source.getDirectEntity() instanceof ServerPlayer player) || source.getEntity() != player
                || !source.is(DamageTypes.PLAYER_ATTACK)) return;
        Attack attack = ATTACKS.get(player);
        if (attack == null || attack.evaluated || !attack.matches(player, event.getEntity(), player.getMainHandItem())) return;
        ATTACKS.put(player, new Attack(attack.weapon, attack.target, attack.tick, attack.step, attack.impact, true));
        double bonus = attack.step * MaledictConfig.BESTIAL_OBSESSION_DAMAGE_PER_HIT.get() / 100.0;
        event.setAmount((float) (event.getAmount() * (1 + bonus)));
    }

    /** Vanilla calls hurtEnemy only when the primary hurt succeeded, after any sweep. */
    public static void landed(ItemStack weapon, LivingEntity target, LivingEntity attacker) {
        if (!(attacker instanceof ServerPlayer player)) return;
        Attack attack = ATTACKS.remove(player);
        if (attack == null || !attack.matches(player, target, weapon)) return;
        CHAINS.put(player, new Chain(target.getUUID(), target.level().dimension(), attack.step + 1,
                attack.tick + WINDOW_TICKS));
        sync(player, attack.step);
        MaledictNetwork.sendBestialClaw(player.serverLevel(), attack.impact);
    }

    private static void sync(Player player, int step) {
        if (player instanceof ServerPlayer serverPlayer && !(player instanceof FakePlayer)) {
            MaledictNetwork.sendBestialObsession(serverPlayer, step);
        }
    }

    private BestialObsession() {}
}
