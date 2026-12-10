package org.brahypno.maledict.common.entity.vicissitude.rite;

import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import com.sammy.malum.common.block.curiosities.totem.TotemPoleBlockEntity;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import org.brahypno.maledict.registry.MaledictEntities;
import org.jetbrains.annotations.Nullable;
import java.util.Set;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import org.brahypno.maledict.common.MaledictChunks;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity.BossDifficulty;


/**
 * Summons the corresponding Vicissitude encounter.
 */
public final class SummoningRite {
    /** Never stack creations: one is already a boss encounter. */
    private static final double SUMMON_GUARD_RADIUS = 64.0D;
    /** Candidates for the spawn height above the totem base, tried in order. */
    private static final int[] SUMMON_HEIGHTS = {3, 4, 6, 2, 8};

    public static VicissitudeRiteType rite(BossDifficulty difficulty) {
        return org.brahypno.maledict.registry.MaledictRites.summoning(difficulty);
    }

    /** Summons Vicissitude through a suspended rift. */
    public static void summon(TotemBaseBlockEntity totem, ServerLevel level, BossDifficulty difficulty) {
        // Peaceful never spawns the encounter, so the rite must not consume the totem there either; the
        // click handler refuses the same way. VicissitudeSpawnEvents would drop the boss after assembly.
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        BlockPos base = totem.getBlockPos();
        double x = base.getX() + 0.5D;
        double z = base.getZ() + 0.5D;
        if (hasNearbySummon(level, base)) return;
        BlockPos landing = findLanding(level, base);
        if (landing == null) return;
        FirstVicissitudeBossEntity boss = MaledictEntities.FIRST_VICISSITUDE.get().create(level);
        if (boss == null) return;
        boss.setBossDifficulty(difficulty);
        boss.moveTo(x, landing.getY(), z, totem.getTotemDirection().toYRot(), 0.0F);
        boss.beginRiteSummoning(totem);
        level.addFreshEntity(boss);
    }

    /** Same exclusion check before confirmation and immediately before entity creation. */
    static boolean hasNearbySummon(ServerLevel level, BlockPos base) {
        AABB guard = new AABB(base).inflate(SUMMON_GUARD_RADIUS);
        return !level.getEntities(MaledictEntities.FIRST_VICISSITUDE.get(), guard, entity -> true).isEmpty();
    }

    static boolean hasSummoningSpace(ServerLevel level, BlockPos base) {
        return findLanding(level, base) != null;
    }

    /** Search uses exactly the same clearance before confirmation and before entity creation. */
    @Nullable
    static BlockPos findLanding(ServerLevel level, BlockPos base) {
        Set<BlockPos> consumed = consumedBlocks(level, base);
        for (int height : SUMMON_HEIGHTS) {
            BlockPos landing = base.above(height);
            AABB space = clearance(landing);
            if (space.minY < level.getMinBuildHeight() || space.maxY > level.getMaxBuildHeight()
                    || !level.getWorldBorder().isWithinBounds(space)) continue;
            if (!MaledictChunks.loaded(level, BlockPos.containing(space.minX, space.minY, space.minZ),
                    BlockPos.containing(space.maxX, space.maxY, space.maxZ))) continue;
            boolean clear = true;
            var volume = Shapes.create(space);
            for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(space.minX, space.minY, space.minZ),
                    BlockPos.containing(Math.nextDown(space.maxX), Math.nextDown(space.maxY), Math.nextDown(space.maxZ)))) {
                if (consumed.contains(pos)) continue;
                var state = level.getBlockState(pos);
                // Fluids and visible non-solid blocks can also obscure the entrance.
                if (!state.getFluidState().isEmpty() || Shapes.joinIsNotEmpty(volume,
                        state.getShape(level, pos).move(pos.getX(), pos.getY(), pos.getZ()), BooleanOp.AND)) {
                    clear = false;
                    break;
                }
            }
            if (clear) return landing;
        }
        return null;
    }

    static AABB clearance(BlockPos landing) {
        EntityType<?> type = MaledictEntities.FIRST_VICISSITUDE.get();
        double radius = Math.max(type.getWidth() * 0.5D, VicissitudeSummoning.CLEARANCE_RADIUS);
        double height = VicissitudeSummoning.RISE + Math.max(type.getHeight(), VicissitudeSummoning.CLEARANCE_HEIGHT);
        double below = VicissitudeSummoning.CLEARANCE_BELOW;
        double x = landing.getX() + 0.5D, z = landing.getZ() + 0.5D;
        return new AABB(x - radius, landing.getY() - below, z - radius,
                x + radius, landing.getY() + height, z + radius);
    }

    /** Only blocks the existing consumption sequence actually removes are exempt. */
    private static Set<BlockPos> consumedBlocks(ServerLevel level, BlockPos base) {
        Set<BlockPos> consumed = new HashSet<>();
        consumed.add(base);
        BlockPos top = base;
        while (top.getY() + 1 < level.getMaxBuildHeight()
                && level.getBlockEntity(top.above()) instanceof TotemPoleBlockEntity) {
            top = top.above();
            consumed.add(top);
        }
        final BlockPos poleTop = top;
        for (int y : VicissitudeTotemConsumption.findUpperLogs(top.getY(), level.getMaxBuildHeight(),
                height -> level.getBlockState(poleTop.atY(height)).isAir(),
                height -> VicissitudeTotemConsumption.isRitualLog(level.getBlockState(poleTop.atY(height))))) {
            consumed.add(top.atY(y));
        }
        return consumed;
    }

    private SummoningRite() {
    }
}
