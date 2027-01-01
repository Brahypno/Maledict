package org.brahypno.maledict.common.beacon;

import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.registry.common.AttributeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.*;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.network.MaledictNetwork;
import java.util.*;
import java.util.function.Predicate;
import static org.brahypno.maledict.common.beacon.BlightedBeacon.Power.*;

@Mod.EventBusSubscriber(modid="maledict")
public final class BeaconPowers {
    public static final TagKey<MobEffect> BLACKLIST=TagKey.create(Registries.MOB_EFFECT,ResourceLocation.fromNamespaceAndPath("maledict","afterglow_blacklist"));
    public static final String AFTERGLOW_RATE="maledict.afterglowRate";
    private static final Map<LivingEntity,Float> HEALTH=new WeakHashMap<>();
    @SubscribeEvent public static void join(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof LivingEntity living) HEALTH.put(living,living.getHealth());
        if (e.getEntity() instanceof ServerPlayer player) player.getPersistentData().remove(AFTERGLOW_RATE);
    }
    public static void observeHealth(LivingEntity entity,float health) {
        if (entity.level().isClientSide || !HEALTH.containsKey(entity)) return;
        Float before=HEALTH.put(entity,health);
        if (before>health && !BlightedBeacon.loaded(entity).isEmpty())
            BlightedBeacon.covering(entity).forEach(b -> b.collect(before-health));
    }
    public static int strength(Entity entity,BlightedBeacon.Power power) {
        var loaded = BlightedBeacon.loaded(entity);
        if (loaded.isEmpty()) return 0;
        int rank = 0;
        for (var beacon : loaded) {
            if (!beacon.active(power) || !beacon.covers(entity)) continue;
            if (beacon.boosted(power)) return 2;
            rank = 1;
        }
        return rank;
    }
    private static Optional<BlightedBeacon> nearest(Entity entity,Predicate<BlightedBeacon> accepts) {
        return BlightedBeacon.covering(entity).filter(accepts).min(Comparator
                .comparingDouble((BlightedBeacon b) -> b.getBlockPos().distToCenterSqr(entity.position()))
                .thenComparing(BlightedBeacon::getBlockPos));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void damage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount()<=0) return;
        if (BlightedBeacon.loaded(player).isEmpty()) return;
        var source=event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.BYPASSES_COOLDOWN)) return;
        int rank=strength(player,ENDURANCE);
        if (rank>0) {
            float ratio=net.minecraft.util.Mth.clamp(player.getHealth()/player.getMaxHealth(),0,1);
            event.setAmount(event.getAmount()*(1-(rank==2?0.50F:0.40F)*(1-ratio)));
        }
        nearest(player,b -> b.active(RESONANCE) && b.capacity>0).ifPresent(b -> {
            float paid=Math.min(b.capacity,event.getAmount()*(b.boosted(RESONANCE)?0.35F:0.25F));
            event.setAmount(event.getAmount()-paid); b.capacity-=paid; b.setChanged();
        });
    }
    @SubscribeEvent public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase!=TickEvent.Phase.START || !(event.player instanceof ServerPlayer player)) return;
        int rate=strength(player,AFTERGLOW);
        if (!player.getPersistentData().contains(AFTERGLOW_RATE) || player.getPersistentData().getInt(AFTERGLOW_RATE)!=rate) {
            player.getPersistentData().putInt(AFTERGLOW_RATE,rate);
            MaledictNetwork.sendAfterglow(player,rate);
        }
        if (player.tickCount%20!=0 || BlightedBeacon.loaded(player).isEmpty()) return;
        var ward=MalumPlayerDataCapability.getCapability(player).soulWardHandler;
        double missing=player.getAttributeValue(AttributeRegistry.SOUL_WARD_CAP.get())-ward.soulWard;
        if (missing<=0) return;
        nearest(player,b -> b.active(GRIEF) && b.target==null && b.stored>0).ifPresent(b -> {
            double restored=Math.min(1,Math.min(missing,b.stored/4));
            ward.soulWard+=restored; b.stored-=4*restored; b.setChanged();
            MalumPlayerDataCapability.syncTrackingAndSelf(player);
        });
    }
}
