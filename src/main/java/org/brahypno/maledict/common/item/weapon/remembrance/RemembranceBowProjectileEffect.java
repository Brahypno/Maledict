package org.brahypno.maledict.common.item.weapon.remembrance;

import com.sammy.malum.core.handlers.SoulDataHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.brahypno.maledict.network.BowFlightPacket;
import org.brahypno.maledict.network.MaledictNetwork;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;

@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RemembranceBowProjectileEffect {
    private static final String EXPOSE_SOUL = Maledict.MODID + ":expose_soul";
    private static final String PHASE_COUNT = Maledict.MODID + ":phase_count";
    private static final String PHASE_RANGE = Maledict.MODID + ":phase_range";
    private static final String ELEGY = Maledict.MODID + ":elegy_trail";
    private static final double SEARCH_STEP = 0.05D;

    public static void markForSoulExposure(AbstractArrow arrow) {
        arrow.getPersistentData().putBoolean(EXPOSE_SOUL, true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void exposeSoulOnImpact(ProjectileImpactEvent event) {
        if (event.getProjectile() instanceof AbstractArrow arrow
            && !arrow.level().isClientSide
            && arrow.getPersistentData().getBoolean(EXPOSE_SOUL)
            && event.getRayTraceResult() instanceof EntityHitResult hit
            && hit.getEntity() instanceof LivingEntity target){
            SoulDataHandler.exposeSoul(target);
        }
    }

    public static void markForPhasing(AbstractArrow arrow, double range, boolean elegy) {
        arrow.getPersistentData().putBoolean(ELEGY, elegy);
        arrow.getPersistentData().putInt(PHASE_COUNT, 1);
        arrow.getPersistentData().putDouble(PHASE_RANGE, range);
    }

    @SubscribeEvent
    public static void trackFlight(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof AbstractArrow arrow
                && arrow.getPersistentData().contains(ELEGY)) {
            MaledictNetwork.trackBowArrow(viewer, new BowFlightPacket(arrow.getId(),
                    arrow.getPersistentData().getBoolean(ELEGY), null));
        }
    }

    @SubscribeEvent
    @SuppressWarnings("removal")
    public static void phaseThroughBlock(ProjectileImpactEvent event) {
        if (event.getRayTraceResult().getType() != HitResult.Type.BLOCK
            || !(event.getProjectile() instanceof AbstractArrow arrow)
            || arrow.level().isClientSide
            || arrow.getPersistentData().getInt(PHASE_COUNT) <= 0){
            return;
        }

        Vec3 velocity = arrow.getDeltaMovement();
        double range = arrow.getPersistentData().getDouble(PHASE_RANGE);
        if (velocity.lengthSqr() < 1.0E-7D || range <= 0.0D){
            return;
        }

        Vec3 direction = velocity.normalize();
        Vec3 impact = event.getRayTraceResult().getLocation();
        Vec3 exit = findExit(arrow, impact, direction, range);
        if (exit == null){
            return;
        }

        arrow.getPersistentData().putInt(PHASE_COUNT,
                                         arrow.getPersistentData().getInt(PHASE_COUNT) - 1);
        // AbstractArrow.tick() applies one more full velocity movement after the impact
        // hook. Offset it here so this tick ends at the nearest exit.
        Vec3 compensatedPosition = exit.subtract(velocity);
        arrow.setPos(compensatedPosition.x, compensatedPosition.y, compensatedPosition.z);
        arrow.setDeltaMovement(velocity);
        arrow.hasImpulse = true;
        event.setCanceled(true);
        if (event.getRayTraceResult() instanceof BlockHitResult entry) {
            // The first collision-free arrow position lies beyond the wall. Trace back to its actual surface.
            var surface = arrow.level().clip(new ClipContext(exit, impact.subtract(direction.scale(.01)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, arrow));
            var passage = new BowFlightPacket.Passage(impact, entry.getDirection(), surface.getLocation(),
                    surface.getDirection(), exit);
            MaledictNetwork.sendBowPassage(arrow, new BowFlightPacket(arrow.getId(),
                    arrow.getPersistentData().getBoolean(ELEGY), passage));
        }
    }

    private static Vec3 findExit(AbstractArrow arrow, Vec3 impact, Vec3 direction, double range) {
        AABB currentBounds = arrow.getBoundingBox();
        Vec3 currentPosition = arrow.position();
        for (double distance = SEARCH_STEP; distance <= range + 1.0E-7D; distance += SEARCH_STEP) {
            Vec3 candidate = impact.add(direction.scale(Math.min(distance, range)));
            AABB candidateBounds = currentBounds.move(candidate.subtract(currentPosition));
            if (hasNoBlockCollision(arrow, candidateBounds)){
                return candidate;
            }
        }
        return null;
    }

    private static boolean hasNoBlockCollision(AbstractArrow arrow, AABB bounds) {
        for (VoxelShape shape : arrow.level().getBlockCollisions(arrow, bounds)) {
            if (!shape.isEmpty()){
                return false;
            }
        }
        return true;
    }

    private RemembranceBowProjectileEffect() {
    }
}
