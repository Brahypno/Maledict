package org.brahypno.maledict.common.item.weapon.pitchblacktower;

import com.sammy.malum.registry.common.DamageTypeRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.brahypno.changelib.DamageHelper.DamageProbe;
import org.brahypno.changelib.DamageHelper.LivingTargetHelper;
import org.brahypno.maledict.config.MaledictConfig;
import org.jetbrains.annotations.Nullable;
import team.lodestar.lodestone.helpers.DamageTypeHelper;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public final class PitchBlackTowerStaffBeam {
    private static final double RANGE = 32.0;

    static Vec3 fire(ServerPlayer caster, boolean piercing) {
        var level = caster.serverLevel();
        Vec3 start = caster.getEyePosition();
        Vec3 end = blockEndpoint(caster, start, caster.getLookAngle());
        List<Hit> hits = piercing ? new ArrayList<>() : null;
        Hit nearest = traceEntities(caster, start, end, hits);
        Vec3 endpoint = nearest == null ? end : nearest.point();
        if (nearest == null && (hits == null || hits.isEmpty())) {
            return endpoint;
        }

        float amount = (float) (caster.getAttributeValue(LodestoneAttributeRegistry.MAGIC_DAMAGE.get())
                * MaledictConfig.PITCH_BLACK_TOWER_STAFF_DAMAGE_MULTIPLIER.get());
        if (amount <= 0.0F) {
            return endpoint;
        }
        var source = DamageTypeHelper.create(level, DamageTypeRegistry.VOODOO, caster);
        if (nearest != null) {
            DamageProbe.lighterDamageMethod(nearest.target(), source, amount, false);
        } else if (hits != null) {
            hits.sort(Comparator.comparingDouble(Hit::distance));
            var hitRoots = new HashSet<LivingEntity>();
            for (Hit hit : hits) {
                if (hitRoots.add(hit.root()) && hit.root().isAlive()) {
                    DamageProbe.lighterDamageMethod(hit.target(), source, amount, false);
                }
            }
        }
        return endpoint;
    }

    public static Vec3 previewEndpoint(Player caster, Vec3 start, Vec3 direction, boolean piercing) {
        Vec3 end = blockEndpoint(caster, start, direction);
        Hit nearest = piercing ? null : traceEntities(caster, start, end, null);
        return nearest == null ? end : nearest.point();
    }

    private static Vec3 blockEndpoint(Player caster, Vec3 start, Vec3 direction) {
        Vec3 reach = start.add(direction.scale(RANGE));
        return caster.level().clip(new ClipContext(start, reach, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, caster)).getLocation();
    }

    @Nullable
    private static Hit traceEntities(Player caster, Vec3 start, Vec3 end, @Nullable List<Hit> piercedHits) {
        Hit nearest = null;
        for (Entity target : caster.level().getEntities(caster, new AABB(start, end).inflate(0.001),
                entity -> entity.isPickable() && !entity.isSpectator())) {
            LivingEntity root = LivingTargetHelper.getLivingTarget(target);
            if (root == null || root == caster || !root.isAlive()) {
                continue;
            }
            AABB box = target.getBoundingBox();
            Vec3 point = box.contains(start) ? start : box.clip(start, end).orElse(null);
            if (point == null) {
                continue;
            }
            double distance = start.distanceToSqr(point);
            if (piercedHits != null) {
                piercedHits.add(new Hit(target, root, point, distance));
            } else if (nearest == null || distance < nearest.distance()) {
                nearest = new Hit(target, root, point, distance);
            }
        }
        return nearest;
    }

    private record Hit(Entity target, LivingEntity root, Vec3 point, double distance) {}

    private PitchBlackTowerStaffBeam() {}
}
