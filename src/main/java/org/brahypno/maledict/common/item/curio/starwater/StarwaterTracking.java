package org.brahypno.maledict.common.item.curio.starwater;

import com.sammy.malum.common.entity.bolt.AbstractBoltProjectileEntity;
import com.sammy.malum.common.entity.nitrate.AbstractNitrateEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.changelib.projectile.ProjectileGuidance;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StarwaterTracking {
    private static final String NEXT_TRACKS = Maledict.MODID + ":starwater_next_tracks";
    private static final String SHOT = Maledict.MODID + ":starwater_shot";
    private static final String STARTED_GUIDANCE = Maledict.MODID + ":starwater_started_guidance";
    private static final byte UNAFFECTED = 0;
    private static final byte PENDING_DEFLECTION = 1;
    private static final byte TRACKING = 2;
    private static final byte PENDING_ACCELERATION = 3;
    private static final double LAUNCH_SPEED_MULTIPLIER = 1.25D;

    // Only launches waiting for their initial velocity or for a native launch delay to end.
    private static final Map<ServerLevel, Set<Projectile>> PENDING_LAUNCHES = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLaunch(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Projectile projectile)){
            return;
        }

        CompoundTag data = projectile.getPersistentData();
        if (!data.contains(SHOT, Tag.TAG_BYTE)){
            data.putByte(SHOT, UNAFFECTED);
            if (!event.loadedFromDisk() && projectile.getOwner() instanceof Player player
                && StarwaterReflectionItem.isEquipped(player)){
                recordLaunch(player, data, !StarwaterReflectionItem.equippedTrackingCurios(player).isEmpty());
            }
        }

        if (!finishLaunch(projectile, data)){
            PENDING_LAUNCHES.computeIfAbsent(level, ignored -> new HashSet<>()).add(projectile);
        }
    }

    static void recordLaunch(Player player, CompoundTag data, boolean trackingSynergy) {
        boolean tracking = nextTracks(player);
        byte shot = PENDING_DEFLECTION;
        if (tracking) {
            shot = trackingSynergy ? PENDING_ACCELERATION : TRACKING;
        }
        data.putByte(SHOT, shot);
        setNextTracks(player, !tracking);
        syncRound(player);
    }

    public static boolean nextTracks(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(NEXT_TRACKS);
    }

    /** Server round or its synchronized copy on the local client player. */
    public static void setNextTracks(Player player, boolean tracking) {
        CompoundTag persistent = player.getPersistentData();
        CompoundTag cycle = persistent.getCompound(Player.PERSISTED_NBT_TAG);
        cycle.putBoolean(NEXT_TRACKS, tracking);
        persistent.put(Player.PERSISTED_NBT_TAG, cycle);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        syncRound(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        syncRound(event.getEntity());
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        syncRound(event.getEntity());
    }

    private static void syncRound(Player player) {
        if (player instanceof ServerPlayer serverPlayer && !(serverPlayer instanceof FakePlayer)
            && serverPlayer.connection != null){
            MaledictNetwork.sendStarwaterRound(serverPlayer, nextTracks(serverPlayer));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.level instanceof ServerLevel level)){
            return;
        }
        Set<Projectile> pending = PENDING_LAUNCHES.get(level);
        if (pending == null){
            return;
        }
        for (Iterator<Projectile> shots = pending.iterator(); shots.hasNext();) {
            Projectile projectile = shots.next();
            if (projectile.isRemoved() || level.getEntity(projectile.getId()) != projectile
                || (projectile.canUpdate() && level.isPositionEntityTicking(projectile.blockPosition())
                    && finishLaunch(projectile, projectile.getPersistentData()))){
                shots.remove();
            }
        }
        if (pending.isEmpty()){
            PENDING_LAUNCHES.remove(level);
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level){
            PENDING_LAUNCHES.remove(level);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTridentImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof ThrownTrident trident && trident.level() instanceof ServerLevel
            && event.getRayTraceResult() instanceof EntityHitResult && trident.getPersistentData().getByte(SHOT) == TRACKING){
            trident.getPersistentData().putByte(SHOT, UNAFFECTED);
        }
    }

    private static boolean finishLaunch(Projectile projectile, CompoundTag data) {
        byte shot = data.getByte(SHOT);
        if (shot == UNAFFECTED || flightEnded(projectile)){
            return true;
        }
        if ((shot == TRACKING || shot == PENDING_ACCELERATION)
            && projectile instanceof AbstractBoltProjectileEntity bolt && bolt.spawnDelay > 0){
            return false;
        }
        if (shot == PENDING_DEFLECTION || shot == PENDING_ACCELERATION){
            Vec3 velocity = projectile.getDeltaMovement();
            double speedSquared = velocity.lengthSqr();
            if (!Double.isFinite(speedSquared) || speedSquared < 1.0E-8D){
                return false;
            }
            if (shot == PENDING_ACCELERATION) {
                projectile.setDeltaMovement(velocity.scale(LAUNCH_SPEED_MULTIPLIER));
                projectile.hasImpulse = true;
            } else {
                deflectAtLaunch(projectile, velocity);
            }
            data.putByte(SHOT, UNAFFECTED);
        } else if (shot == TRACKING){
            if (ProjectileGuidance.attachedTo(projectile) == null){
                var profile = MaledictConfig.STARWATER_REFLECTION.profile(
                        BuiltInRegistries.ENTITY_TYPE.getKey(projectile.getType()), data.getBoolean(STARTED_GUIDANCE));
                new ProjectileGuidance<>(projectile, profile, LivingEntity.class,
                        target -> projectile.canUpdate() && data.getByte(SHOT) == TRACKING && !flightEnded(projectile)
                                  && isHostile(target)).attach();
                data.putBoolean(STARTED_GUIDANCE, true);
            }
        }
        return true;
    }

    private static boolean flightEnded(Projectile projectile) {
        return (projectile instanceof FishingHook hook && (hook.getHookedIn() != null || hook.isInWater() || hook.onGround()))
               || (projectile instanceof AbstractBoltProjectileEntity bolt && bolt.fadingAway)
               || (projectile instanceof AbstractNitrateEntity nitrate && nitrate.fadingAway);
    }

    private static boolean isHostile(LivingEntity target) {
        return (target instanceof Enemy || target.getType().getCategory() == MobCategory.MONSTER)
               && target.canBeSeenAsEnemy();
    }

    private static void deflectAtLaunch(Projectile projectile, Vec3 velocity) {
        var random = projectile.level().getRandom();
        double angle = MaledictConfig.STARWATER_REFLECTION.deflectionRadians(random.nextDouble());
        if (angle == 0.0D){
            return;
        }
        double azimuth = 2.0D * Math.PI * random.nextDouble();
        Vec3 forward = velocity.normalize();
        Vec3 side = forward.cross(Math.abs(forward.y) > 0.9D ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 radial = side.scale(Math.cos(azimuth)).add(forward.cross(side).scale(Math.sin(azimuth)));
        Vec3 launchVelocity = velocity.scale(Math.cos(angle)).add(radial.scale(velocity.length() * Math.sin(angle)));
        projectile.setDeltaMovement(launchVelocity);
        projectile.hasImpulse = true;

        // The spawn packet and the first rendered frame should face the actual launch direction.
        projectile.setYRot((float) Math.toDegrees(Math.atan2(launchVelocity.x, launchVelocity.z)));
        projectile.setXRot((float) Math.toDegrees(Math.atan2(launchVelocity.y, launchVelocity.horizontalDistance())));
        projectile.yRotO = projectile.getYRot();
        projectile.xRotO = projectile.getXRot();
    }

    private StarwaterTracking() {}
}
