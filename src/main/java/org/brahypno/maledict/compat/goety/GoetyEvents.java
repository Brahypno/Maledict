package org.brahypno.maledict.compat.goety;

import com.Polarice3.Goety.api.entities.IOwned;
import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.ISummonSpell;
import com.Polarice3.Goety.common.entities.projectiles.IceSpear;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.ModDamageSource;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import org.brahypno.maledict.common.item.curio.midheaven.LunarReflection;

import java.util.ArrayList;
import java.util.List;

public final class GoetyEvents {
    static final String FACTOR = "maledict:reflection";
    private static final ThreadLocal<List<Projectile>> CAPTURE = new ThreadLocal<>();

    private GoetyEvents() {}

    static void register() {
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, GoetyEvents::capture);
        bus.addListener(EventPriority.LOWEST, GoetyEvents::death);
        bus.addListener(EventPriority.LOWEST, GoetyEvents::damage);
        bus.addListener(EventPriority.LOWEST, GoetyEvents::clientPiercing);
        bus.addListener(GoetyEvents::tick);
    }

    public static void cast(LivingEntity caster, ISpell spell, Runnable original) {
        if (!(caster instanceof ServerPlayer player) || spell == null || spell instanceof ISummonSpell
                || CAPTURE.get() != null || !LunarReflection.ready(player)) {
            original.run();
            return;
        }
        int before = SEHelper.getSoulAmountInt(player);
        List<Projectile> shots = new ArrayList<>();
        CAPTURE.set(shots);
        try {
            original.run();
            shots.removeIf(shot -> !shot.isAddedToWorld() || shot.isRemoved() || shot.getOwner() != player
                    || shot.level() != player.level() || shot == SEHelper.getGrappling(player));
            if (!shots.isEmpty()) {
                int paid = player.isCreative() ? 0 : Math.max(0, before - SEHelper.getSoulAmountInt(player));
                LunarReflection.reflect(player, paid, new ReflectedVolley(player, List.copyOf(shots)));
            }
        } finally {
            CAPTURE.remove();
        }
    }

    private static void capture(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()
                || !(event.getEntity() instanceof Projectile shot)) return;
        List<Projectile> shots = CAPTURE.get();
        if (shots != null && !shot.getPersistentData().contains(FACTOR)) shots.add(shot);
    }

    // IceSpear records pierced targets only on the server. Without a client-side ignore
    // entry AbstractArrow.tick can keep finding the same target forever in one tick.
    private static void clientPiercing(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof IceSpear spear && spear.level().isClientSide()
                && event.getRayTraceResult() instanceof EntityHitResult && spear.getPierceLevel() > 0
                && event.getImpactResult() == ProjectileImpactEvent.ImpactResult.DEFAULT) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        }
    }

    private static void damage(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof Projectile shot) {
            float factor = shot.getPersistentData().getFloat(FACTOR);
            if (factor == 0.5F || factor == 0.75F) event.setAmount(event.getAmount() * factor);
        }
    }

    private static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) LunarReflection.showShadows(player);
    }

    private static void death(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !(mob instanceof IServant servant) || !(servant.getMasterOwner() instanceof ServerPlayer player)
                || event.getSource().is(ModDamageSource.DISMISSED) || event.getSource().is(DamageTypes.GENERIC_KILL)) return;
        Entity killer = event.getSource().getEntity();
        if (killer != null && (killer == player || MobUtil.areAllies(player, killer)
                || killer instanceof IOwned owned && owned.getMasterOwner() == player)) return;
        LunarReflection.mourn(player, mob);
    }

    public static void expired(IOwned owned) {
        if (owned instanceof IServant && owned instanceof Mob mob && (mob.isDeadOrDying()
                || mob.getRemovalReason() == Entity.RemovalReason.DISCARDED)
                && owned.getMasterOwner() instanceof ServerPlayer player) {
            LunarReflection.mourn(player, mob);
        }
    }
}
