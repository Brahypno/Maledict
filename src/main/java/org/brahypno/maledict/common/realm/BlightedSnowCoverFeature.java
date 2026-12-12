package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.block.Blocks;

public final class BlightedSnowCoverFeature extends Feature<NoneFeatureConfiguration> {
    public BlightedSnowCoverFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var chunk = new ChunkPos(context.origin());
        var surface = new BlockPos.MutableBlockPos();
        var below = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                surface.set(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
                var biome = level.getBiome(surface);
                if (!biome.is(BlightedRealm.SNOWFIELDS)) continue;

                below.setWithOffset(surface, Direction.DOWN);
                if (biome.value().shouldFreeze(level, below, false)) {
                    placed |= level.setBlock(below, Blocks.ICE.defaultBlockState(), Block.UPDATE_CLIENTS);
                } else if (level.isEmptyBlock(surface) && biome.value().shouldSnow(level, surface)) {
                    placed |= level.setBlock(surface, Blocks.SNOW.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        return placed;
    }
}
