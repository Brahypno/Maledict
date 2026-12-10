package org.brahypno.maledict.common.beacon;

import com.sammy.malum.registry.common.MalumAttachmentTypes;
import com.sammy.malum.registry.common.MalumAttributes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Predicate;

import static org.brahypno.maledict.common.beacon.BlightedBeacon.Power.*;

@EventBusSubscriber(modid = Maledict.MODID)
public final class BeaconPowers {
    public static final TagKey<MobEffect> BLACKLIST = TagKey.create(Registries.MOB_EFFECT,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "afterglow_blacklist"));
    public static final String AFTERGLOW_RATE = "maledict.afterglowRate";
    private static final Map<LivingEntity, Float> HEALTH = new WeakHashMap<>();

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof LivingEntity living) {
            HEALTH.put(living, living.getHealth());
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getPersistentData().remove(AFTERGLOW_RATE);
        }
    }

    public static void observeHealth(LivingEntity entity, float health) {
        if (!entity.level().isClientSide && HEALTH.containsKey(entity)) {
            float before = HEALTH.put(entity, health);
            if (before > health) {
                BlightedBeacon.covering(entity).forEach(beacon -> beacon.collect(before - health));
            }
        }
    }

    public static int strength(Entity entity, BlightedBeacon.Power power) {
        return BlightedBeacon.covering(entity).filter(beacon -> beacon.active(power))
                .mapToInt(beacon -> beacon.boosted(power) ? 2 : 1).max().orElse(0);
    }

    private static Optional<BlightedBeacon> nearest(Entity entity, Predicate<BlightedBeacon> accepts) {
        return BlightedBeacon.covering(entity).filter(accepts).min(Comparator
                .comparingDouble((BlightedBeacon beacon) -> beacon.getBlockPos().distToCenterSqr(entity.position()))
                .thenComparing(BlightedBeacon::getBlockPos));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void damage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getNewDamage() <= 0) {
            return;
        }
        var source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
            return;
        }
        // Pre runs before vanilla absorption. Both powers reduce only the part headed to health.
        float absorbed = Math.min(player.getAbsorptionAmount(), event.getNewDamage());
        float toHealth = event.getNewDamage() - absorbed;
        if (toHealth <= 0.0F) {
            return;
        }
        int rank = strength(player, ENDURANCE);
        if (rank > 0) {
            float ratio = Mth.clamp(player.getHealth() / player.getMaxHealth(), 0, 1);
            toHealth *= 1 - (rank == 2 ? 0.50F : 0.40F) * (1 - ratio);
        }
        var resonance = nearest(player, beacon -> beacon.active(RESONANCE) && beacon.capacity > 0).orElse(null);
        if (resonance != null) {
            float paid = Math.min(resonance.capacity, toHealth * (resonance.boosted(RESONANCE) ? 0.35F : 0.25F));
            toHealth -= paid;
            resonance.capacity -= paid;
            resonance.setChanged();
        }
        event.setNewDamage(absorbed + toHealth);
    }

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int rate = strength(player, AFTERGLOW);
        var persistent = player.getPersistentData();
        if (!persistent.contains(AFTERGLOW_RATE) || persistent.getInt(AFTERGLOW_RATE) != rate) {
            persistent.putInt(AFTERGLOW_RATE, rate);
            if (player.connection != null) {
                MaledictNetwork.sendAfterglow(player, rate);
            }
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        var ward = player.getData(MalumAttachmentTypes.SOUL_WARD);
        double missing = player.getAttributeValue(MalumAttributes.SOUL_WARD_CAPACITY) - ward.getSoulWard();
        if (missing <= 0) {
            return;
        }
        nearest(player, beacon -> beacon.active(GRIEF) && beacon.target == null && beacon.stored > 0).ifPresent(beacon -> {
            double restored = Math.min(1, Math.min(missing, beacon.stored / 4));
            ward.addSoulWard(restored);
            beacon.stored -= (float) (4 * restored);
            beacon.setChanged();
        });
    }

    private BeaconPowers() {}
}
