package org.brahypno.maledict.common.item.weapon.antimony;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.brahypno.maledict.client.item.weapon.antimony.GloamAntimonyTooltip;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.network.BestialClawPacket;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class BestialObsession {
    public static final int MAX_BONUS_STEPS = 5;
    public static final int WINDOW_TICKS = 100;
    private static final Map<Player, Chain> CHAINS = new WeakHashMap<>();

    private record Chain(UUID target, ResourceKey<Level> dimension, int hits, long expiresAt) {
        boolean matches(LivingEntity entity, long now) {
            return now < expiresAt && dimension.equals(entity.level().dimension()) && target.equals(entity.getUUID());
        }
    }

    private BestialObsession() {}

    /** Marks the three item classes that share a player's target chain. */
    public interface Weapon {}

    public static void appendTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.maledict.bestial_obsession").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (FMLEnvironment.dist == Dist.CLIENT) GloamAntimonyTooltip.appendWeaponDetails(tooltip);
    }

    public static boolean onLeftClick(ItemStack stack, Player player, Entity entity) {
        Entity root = entity instanceof PartEntity<?> part ? part.getParent() : entity;
        if (player.level().isClientSide) {
            if (!(root instanceof LivingEntity)) return false;
            player.resetAttackStrengthTicker();
            return true;
        }
        if (!(root instanceof LivingEntity target)) {
            if (CHAINS.remove(player) != null) sync(player, -1);
            return false;
        }
        if (target == player || !target.isAlive() || !entity.isAttackable() || entity.skipAttackInteraction(player)) return true;

        long now = player.level().getGameTime();
        Chain previous = CHAINS.get(player);
        if (previous != null && !previous.matches(target, now)) {
            CHAINS.remove(player);
            sync(player, -1);
            previous = null;
        }
        int hits = previous == null ? 0 : previous.hits();
        int step = Math.min(hits, MAX_BONUS_STEPS);
        // The hit can move or remove a part and consume the last point of weapon durability.
        var impact = BestialClawPacket.capture(player, entity, target, stack, step, hits == MAX_BONUS_STEPS);
        if (strike(stack, player, entity, target, step)) {
            int next = Math.min(hits + 1, MAX_BONUS_STEPS + 1);
            CHAINS.put(player, new Chain(target.getUUID(), target.level().dimension(), next, now + WINDOW_TICKS));
            sync(player, step);
            MaledictNetwork.sendBestialClaw((ServerLevel) player.level(), impact);
        }
        return true;
    }

    private static void sync(Player player, int step) {
        if (player instanceof ServerPlayer serverPlayer && !(player instanceof FakePlayer)) {
            MaledictNetwork.sendBestialObsession(serverPlayer, step);
        }
    }

    // Keep the normal player-melee ordering. Apply the multiplier only to the direct hurt call,
    // leaving the original damage available to Sweeping Edge and the native item callback.
    private static boolean strike(ItemStack weapon, Player player, Entity entity, LivingEntity target, int step) {
        float strength = player.getAttackStrengthScale(0.5F);
        float damage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.2F + strength * strength * 0.8F);
        float enchantment = EnchantmentHelper.getDamageBonus(weapon, target.getMobType()) * strength;
        try {
            if (damage <= 0 && enchantment <= 0) return false;

            boolean charged = strength > 0.9F;
            boolean sprinting = charged && player.isSprinting();
            float knockback = (float) player.getAttributeValue(Attributes.ATTACK_KNOCKBACK)
                    + EnchantmentHelper.getKnockbackBonus(player) + (sprinting ? 1 : 0);
            if (sprinting) sound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK);

            boolean falling = charged && entity instanceof LivingEntity && player.fallDistance > 0 && !player.onGround()
                    && !player.onClimbable() && !player.isInWater() && !player.hasEffect(MobEffects.BLINDNESS)
                    && !player.isPassenger() && !player.isSprinting();
            var critical = ForgeHooks.getCriticalHit(player, entity, falling, falling ? 1.5F : 1.0F);
            if (critical != null) damage *= critical.getDamageModifier();
            damage += enchantment;

            boolean sweep = charged && critical == null && !sprinting && player.onGround()
                    && player.walkDist - player.walkDistO < player.getSpeed()
                    && weapon.canPerformAction(ToolActions.SWORD_SWEEP);
            int fireAspect = entity instanceof LivingEntity ? EnchantmentHelper.getFireAspect(player) : 0;
            boolean ignited = fireAspect > 0 && !entity.isOnFire();
            if (ignited) entity.setSecondsOnFire(1);

            float before = target.getHealth();
            var motion = entity.getDeltaMovement();
            var source = player.damageSources().playerAttack(player);
            double bonus = step * MaledictConfig.BESTIAL_OBSESSION_DAMAGE_PER_HIT.get() / 100.0;
            if (!entity.hurt(source, (float) (damage * (1.0 + bonus)))) {
                if (ignited) entity.clearFire();
                sound(player, SoundEvents.PLAYER_ATTACK_NODAMAGE);
                return false;
            }

            float yaw = player.getYRot() * Mth.DEG_TO_RAD;
            if (knockback > 0) {
                if (entity instanceof LivingEntity living) {
                    living.knockback(knockback * 0.5F, Mth.sin(yaw), -Mth.cos(yaw));
                } else {
                    entity.push(-Mth.sin(yaw) * knockback * 0.5F, 0.1, Mth.cos(yaw) * knockback * 0.5F);
                }
                player.setDeltaMovement(player.getDeltaMovement().multiply(0.6, 1, 0.6));
                player.setSprinting(false);
            }
            if (sweep) {
                float sweepDamage = 1.0F + EnchantmentHelper.getSweepingDamageRatio(player) * damage;
                double reach = player.getAttributeValue(ForgeMod.ENTITY_REACH.get());
                for (LivingEntity other : player.level().getEntitiesOfClass(LivingEntity.class, weapon.getSweepHitBox(player, entity))) {
                    if (other != player && other != target && !player.isAlliedTo(other)
                            && (!(other instanceof ArmorStand stand) || !stand.isMarker())
                            && player.distanceToSqr(other) < reach * reach) {
                        other.knockback(0.4F, Mth.sin(yaw), -Mth.cos(yaw));
                        other.hurt(source, sweepDamage);
                    }
                }
                sound(player, SoundEvents.PLAYER_ATTACK_SWEEP);
                player.sweepAttack();
            }
            if (entity instanceof ServerPlayer serverTarget && entity.hurtMarked) {
                serverTarget.connection.send(new ClientboundSetEntityMotionPacket(entity));
                entity.hurtMarked = false;
                entity.setDeltaMovement(motion);
            }
            if (critical != null) {
                sound(player, SoundEvents.PLAYER_ATTACK_CRIT);
                player.crit(entity);
            } else if (!sweep) {
                sound(player, charged ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK);
            }
            if (enchantment > 0) player.magicCrit(entity);

            player.setLastHurtMob(entity);
            if (entity instanceof LivingEntity living) EnchantmentHelper.doPostHurtEffects(living, player);
            EnchantmentHelper.doPostDamageEffects(player, entity);
            ItemStack equipped = player.getMainHandItem();
            if (!equipped.isEmpty()) {
                ItemStack beforeWear = equipped.copy();
                equipped.hurtEnemy(target, player);
                if (equipped.isEmpty()) {
                    ForgeEventFactory.onPlayerDestroyItem(player, beforeWear, InteractionHand.MAIN_HAND);
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                }
            }
            if (entity instanceof LivingEntity) {
                float loss = before - target.getHealth();
                player.awardStat(Stats.DAMAGE_DEALT, Math.round(loss * 10));
                if (fireAspect > 0) target.setSecondsOnFire(fireAspect * 4);
                if (loss > 2 && player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(),
                            (int) (loss * 0.5F), 0.1, 0, 0.1, 0.2);
                }
            }
            player.causeFoodExhaustion(0.1F);
            return true;
        } finally {
            player.resetAttackStrengthTicker();
        }
    }

    private static void sound(Player player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound, player.getSoundSource(), 1, 1);
    }
}
