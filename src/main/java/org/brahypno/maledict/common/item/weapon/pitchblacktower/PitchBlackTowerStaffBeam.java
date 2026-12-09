package org.brahypno.maledict.common.item.weapon.pitchblacktower;

import com.sammy.malum.registry.common.DamageTypeRegistry;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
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
    public static final int MAX_VISUAL_HITS = 8;

    static Trace fire(ServerPlayer caster, boolean piercing) {
        var level = caster.serverLevel();
        Vec3 start = caster.getEyePosition();
        BlockHitResult block = traceBlock(caster, start, caster.getLookAngle());
        Vec3 end = block.getLocation();
        List<Hit> hits = piercing ? new ArrayList<>() : null;
        Hit nearest = traceEntities(caster, start, end, hits);
        float amount = (float) (caster.getAttributeValue(LodestoneAttributeRegistry.MAGIC_DAMAGE.get())
                * MaledictConfig.PITCH_BLACK_TOWER_STAFF_DAMAGE_MULTIPLIER.get());
        if (nearest != null) {
            if (amount > 0) {
                DamageProbe.lighterDamageMethod(nearest.target(), DamageTypeHelper.create(level,
                        DamageTypeRegistry.VOODOO, caster), amount, false);
            }
            return new Trace(nearest.point(), End.ENTITY, null, List.of(nearest.visual()));
        }

        List<Contact> contacts = List.of();
        if (hits != null && !hits.isEmpty()) {
            hits.sort(Comparator.comparingDouble(Hit::distance));
            var hitRoots = new HashSet<LivingEntity>();
            var visuals = new ArrayList<Contact>();
            var source = amount > 0 ? DamageTypeHelper.create(level, DamageTypeRegistry.VOODOO, caster) : null;
            for (Hit hit : hits) {
                if (hitRoots.add(hit.root()) && hit.root().isAlive()) {
                    if (visuals.size() < MAX_VISUAL_HITS) {
                        visuals.add(hit.visual());
                    }
                    if (source != null) {
                        DamageProbe.lighterDamageMethod(hit.target(), source, amount, false);
                    }
                }
            }
            contacts = List.copyOf(visuals);
        }
        boolean hitBlock = block.getType() == HitResult.Type.BLOCK;
        return new Trace(end, hitBlock ? End.BLOCK : End.RANGE, hitBlock ? block.getDirection() : null, contacts);
    }

    public static Vec3 previewEndpoint(Player caster, Vec3 start, Vec3 direction, boolean piercing) {
        Vec3 end = traceBlock(caster, start, direction).getLocation();
        Hit nearest = piercing ? null : traceEntities(caster, start, end, null);
        return nearest == null ? end : nearest.point();
    }

    private static BlockHitResult traceBlock(Player caster, Vec3 start, Vec3 direction) {
        Vec3 reach = start.add(direction.scale(RANGE));
        return caster.level().clip(new ClipContext(start, reach, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, caster));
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

    public enum End { RANGE, BLOCK, ENTITY }

    public record Contact(int entityId, Vec3 point) {}

    public record Trace(Vec3 endpoint, End end, @Nullable Direction face, List<Contact> contacts) {}

    private record Hit(Entity target, LivingEntity root, Vec3 point, double distance) {
        private Contact visual() {
            return new Contact(root.getId(), point);
        }
    }

    private PitchBlackTowerStaffBeam() {}
}
