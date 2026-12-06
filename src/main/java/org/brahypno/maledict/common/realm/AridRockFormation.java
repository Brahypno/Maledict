package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.brahypno.maledict.common.MaledictTags;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class AridRockFormation {
    private final WorldGenLevel level;
    private final BlockPos base;
    private final ResourceKey<Biome> biome;
    private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    AridRockFormation(WorldGenLevel level, BlockPos base, ResourceKey<Biome> biome) {
        this.level = level;
        this.base = base;
        this.biome = biome;
    }

    List<BlockPos> layer(BlockPos center, Direction along, double length, double width, double phase, BlockState rock) {
        var across = along.getClockWise();
        var layer = new ArrayList<BlockPos>();
        int alongLimit = (int) Math.ceil(length * 1.12);
        int acrossLimit = (int) Math.ceil(width * 1.12);
        for (int u = -alongLimit; u <= alongLimit; u++) {
            for (int v = -acrossLimit; v <= acrossLimit; v++) {
                double x = u / length;
                double z = v / width;
                double edge = 1 + 0.16 * Math.sin(0.79 * u + 0.51 * v + phase)
                        + 0.08 * Math.cos(0.37 * u - 1.05 * v - phase);
                if (x * x + z * z > edge) continue;
                var pos = center.relative(along, u).relative(across, v);
                layer.add(pos);
                add(pos, rock);
            }
        }
        return layer;
    }

    void add(BlockPos pos, BlockState rock) {
        blocks.put(pos, rock);
    }

    boolean anchor(List<BlockPos> footprint, BlockState rock) {
        for (var foot : footprint) {
            var surface = RealmFeatureGround.surface(level, foot.getX(), foot.getZ());
            var support = surface.below();
            if (Math.abs(surface.getY() - base.getY()) > 3 || !level.getBiome(surface).is(biome)
                    || !isNaturalSupport(support) || !level.isEmptyBlock(surface)) return false;
            for (int y = surface.getY(); y < base.getY(); y++) {
                blocks.put(new BlockPos(foot.getX(), y, foot.getZ()), rock);
            }
        }
        return true;
    }

    boolean place() {
        for (var pos : blocks.keySet()) {
            if (level.isOutsideBuildHeight(pos) || !level.ensureCanWrite(pos)) return false;
            if (!level.isEmptyBlock(pos) && (pos.getY() > base.getY() + 2 || !isNaturalSupport(pos))) return false;
        }
        // Merge the base into the slope without replacing any terrain or structures.
        blocks.forEach((pos, state) -> {
            if (level.isEmptyBlock(pos)) level.setBlock(pos, state, 2);
        });
        return true;
    }

    private boolean isNaturalSupport(BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.is(MaledictTags.BLIGHTED_ARID_GROUND) && state.getFluidState().isEmpty()
                && state.isFaceSturdy(level, pos, Direction.UP);
    }
}
