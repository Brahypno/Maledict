package org.brahypno.maledict.common.item.weapon.remembrance;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import org.brahypno.changelib.DamageHelper.DamageProbe;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Mirrors AbstractArrow's server-side entity impact, since its damage call has no separate override. */
final class ProbeArrowHit {
    private IntOpenHashSet piercedIds;
    private List<Entity> piercedKills;

    boolean canHit(Entity target) {
        return piercedIds == null || !piercedIds.contains(target.getId());
    }

    void resetPiercing() {
        if (piercedIds != null) {
            piercedIds.clear();
            piercedKills.clear();
        }
    }

    void onEntity(AbstractArrow arrow, Entity target, RandomSource random,
                  Consumer<LivingEntity> postHurtEffects, Supplier<SoundEvent> hitSound,
                  Supplier<ItemStack> pickupItem) {
        if (arrow.getPierceLevel() > 0) {
            if (piercedIds == null) {
                piercedIds = new IntOpenHashSet(5);
                piercedKills = new ArrayList<>(5);
            }
            if (piercedIds.size() >= arrow.getPierceLevel() + 1) {
                arrow.discard();
                return;
            }
            piercedIds.add(target.getId());
        }

        float speed = (float) arrow.getDeltaMovement().length();
        int damage = Mth.ceil(Mth.clamp(speed * arrow.getBaseDamage(), 0.0D, Integer.MAX_VALUE));
        if (arrow.isCritArrow()) {
            damage = (int) Math.min((long) damage + random.nextInt(damage / 2 + 2), Integer.MAX_VALUE);
        }

        Entity owner = arrow.getOwner();
        DamageSource source = arrow.damageSources().arrow(arrow, owner == null ? arrow : owner);
        if (owner instanceof LivingEntity shooter) {
            shooter.setLastHurtMob(target);
        }

        boolean enderman = target.getType() == EntityType.ENDERMAN;
        int previousFireTicks = target.getRemainingFireTicks();
        if (arrow.isOnFire() && !enderman) {
            target.setSecondsOnFire(5);
        }

        if (!damageTarget(target, source, damage)) {
            target.setRemainingFireTicks(previousFireTicks);
            bounce(arrow, pickupItem);
            return;
        }
        if (enderman) {
            return;
        }

        if (target instanceof LivingEntity livingTarget) {
            onLivingHit(arrow, livingTarget, owner, postHurtEffects);
        }
        arrow.playSound(hitSound.get(), 1.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));
        if (arrow.getPierceLevel() <= 0) {
            arrow.discard();
        }
    }

    private static boolean damageTarget(Entity target, DamageSource source, int damage) {
        // Vanilla vehicles and frames can accept a hit by changing state with no health loss or removal.
        int hurtDirection = vehicleHurtDirection(target);
        ItemFrame frame = target instanceof ItemFrame itemFrame ? itemFrame : null;
        boolean hadFramedItem = frame != null && !frame.getItem().isEmpty();
        return DamageProbe.lighterDamageMethod(target, source, damage, false).instantEffective()
               || hurtDirection != vehicleHurtDirection(target)
               || hadFramedItem && frame.getItem().isEmpty();
    }

    private static int vehicleHurtDirection(Entity target) {
        if (target instanceof Boat boat) {
            return boat.getHurtDir();
        }
        if (target instanceof AbstractMinecart minecart) {
            return minecart.getHurtDir();
        }
        return 0;
    }

    private void onLivingHit(AbstractArrow arrow, LivingEntity target, Entity owner,
                             Consumer<LivingEntity> postHurtEffects) {
        if (arrow.getPierceLevel() <= 0) {
            target.setArrowCount(target.getArrowCount() + 1);
        }
        if (arrow.getKnockback() > 0) {
            double resistance = target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            Vec3 push = arrow.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize()
                    .scale(arrow.getKnockback() * 0.6D * Math.max(0.0D, 1.0D - resistance));
            if (push.lengthSqr() > 0.0D) {
                target.push(push.x, 0.1D, push.z);
            }
        }
        if (owner instanceof LivingEntity shooter) {
            EnchantmentHelper.doPostHurtEffects(target, shooter);
            EnchantmentHelper.doPostDamageEffects(shooter, target);
        }

        postHurtEffects.accept(target);
        if (target != owner && target instanceof Player && owner instanceof ServerPlayer shooter && !arrow.isSilent()) {
            shooter.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.ARROW_HIT_PLAYER, 0.0F));
        }

        if (!target.isAlive() && piercedKills != null) {
            piercedKills.add(target);
        }
        if (arrow.shotFromCrossbow() && owner instanceof ServerPlayer shooter) {
            if (piercedKills != null) {
                CriteriaTriggers.KILLED_BY_CROSSBOW.trigger(shooter, piercedKills);
            } else if (!target.isAlive()) {
                CriteriaTriggers.KILLED_BY_CROSSBOW.trigger(shooter, List.of(target));
            }
        }
    }

    private static void bounce(AbstractArrow arrow, Supplier<ItemStack> pickupItem) {
        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(-0.1D));
        arrow.setYRot(arrow.getYRot() + 180.0F);
        arrow.yRotO += 180.0F;
        if (arrow.getDeltaMovement().lengthSqr() < 1.0E-7D) {
            if (arrow.pickup == AbstractArrow.Pickup.ALLOWED) {
                arrow.spawnAtLocation(pickupItem.get(), 0.1F);
            }
            arrow.discard();
        }
    }
}
