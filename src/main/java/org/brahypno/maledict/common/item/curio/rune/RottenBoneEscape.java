package org.brahypno.maledict.common.item.curio.rune;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.brahypno.changelib.HealthHelper.LedgerHealth;
import org.brahypno.changelib.mask.MaskService;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictChunks;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.List;

final class RottenBoneEscape {
    private static final ResourceLocation VISION = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "rotten_bone");

    static void trigger(ServerLevel level, LivingEntity wearer) {
        Vec3 origin = wearer.position();
        Vec3 landing = chooseLanding(level, wearer);

        if (landing != null) {
            wearer.stopRiding();
            wearer.teleportTo(landing.x, landing.y, landing.z);
            wearer.setDeltaMovement(Vec3.ZERO);
            wearer.hurtMarked = true;
            wearer.fallDistance = 0;
        }
        MaledictNetwork.sendRottenBoneEscape(wearer, origin);
        if (wearer instanceof ServerPlayer player && player.connection != null) {
            MaskService.atmosphere(player, VISION, 0xFFCA102C, .65F, 2.3F, 100, 2);
            MaskService.remove(player, VISION, 5, 18, 6);
        }
    }

    private static Vec3 chooseLanding(ServerLevel level, LivingEntity wearer) {
        Vec3 origin = wearer.position();
        List<LivingEntity> threats = level.getEntitiesOfClass(LivingEntity.class, wearer.getBoundingBox().inflate(16),
                entity -> entity != wearer && entity.isAlive() && !wearer.isAlliedTo(entity)
                        && (entity instanceof Enemy || isBoss(entity) || entity instanceof Mob mob && mob.getTarget() == wearer));
        double originRisk = risk(level, wearer, origin, threats);
        double best = Double.POSITIVE_INFINITY;
        Vec3 landing = null;
        int tied = 0;
        BlockPos base = wearer.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-8, -4, -8), base.offset(8, 4, 8))) {
            Vec3 point = Vec3.atBottomCenterOf(pos);
            double horizontal = point.subtract(origin).horizontalDistanceSqr();
            if (horizontal < 9 || horizontal > 64 || Math.abs(point.y - origin.y) > 4) continue;
            double score = risk(level, wearer, point, threats);
            if (score > best || !RottenBoneRisk.improves(score, originRisk)) continue;
            if (score < best) {
                best = score;
                tied = 0;
            }
            if (wearer.getRandom().nextInt(++tied) == 0) landing = point;
        }
        return landing;
    }

    private static boolean isBoss(LivingEntity entity) {
        return entity instanceof LedgerHealth.Owner || entity.getType().is(Tags.EntityTypes.BOSSES);
    }

    private static double risk(ServerLevel level, LivingEntity wearer, Vec3 point, List<LivingEntity> threats) {
        AABB box = wearer.getBoundingBox().move(point.subtract(wearer.position()));

        BlockPos low = BlockPos.containing(box.minX + .001, box.minY - .001, box.minZ + .001);
        BlockPos high = BlockPos.containing(box.maxX - .001, box.maxY - .001, box.maxZ - .001);
        if (level.isOutsideBuildHeight(low) || level.isOutsideBuildHeight(high) || !MaledictChunks.loaded(level, low, high)
                || !level.getWorldBorder().isWithinBounds(box)
                || !level.getBlockCollisions(wearer, box.move(0, -.01, 0)).iterator().hasNext()
                || !level.noCollision(wearer, box) || level.containsAnyLiquid(box)) return Double.POSITIVE_INFINITY;

        double risk = 0;
        for (BlockPos block : BlockPos.betweenClosed(low, high)) {
            var state = level.getBlockState(block);
            if (state.is(Blocks.MAGMA_BLOCK) || state.is(BlockTags.FIRE) || CampfireBlock.isLitCampfire(state)
                    || state.is(Blocks.CACTUS) || state.is(Blocks.SWEET_BERRY_BUSH)
                    || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.WITHER_ROSE)) risk = RottenBoneRisk.CONTACT;
        }
        for (LivingEntity threat : threats) {
            double distance = Math.sqrt(threat.getBoundingBox().distanceToSqr(point));
            risk += RottenBoneRisk.threat(distance, isBoss(threat));
        }
        return risk;
    }

    private RottenBoneEscape() {}
}
