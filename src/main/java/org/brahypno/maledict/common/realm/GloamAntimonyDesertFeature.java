package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

public final class GloamAntimonyDesertFeature extends Feature<NoneFeatureConfiguration> {
    private final boolean outcrop;

    public GloamAntimonyDesertFeature(boolean outcrop) {
        super(NoneFeatureConfiguration.CODEC);
        this.outcrop = outcrop;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        var random = context.random();
        return outcrop ? placeOutcrop(level, origin, random) : placeShallowVein(level, origin, random);
    }

    private boolean placeShallowVein(WorldGenLevel level, BlockPos surface, net.minecraft.util.RandomSource random) {
        BlockPos pos = surface.below(random.nextIntBetweenInclusive(5, 21));
        int size = random.nextIntBetweenInclusive(2, 4);
        boolean placed = false;
        for (int i = 0; i < size; i++) {
            int depth = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, pos.getX(), pos.getZ()) - 1 - pos.getY();
            if (depth >= 4 && depth <= 20 && level.getBlockState(pos).is(BlockRegistry.TAINTED_ROCK.get())) {
                setBlock(level, pos, MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get().defaultBlockState());
                placed = true;
            }
            pos = pos.relative(Direction.getRandom(random));
        }
        return placed;
    }

    private boolean placeOutcrop(WorldGenLevel level, BlockPos origin, net.minecraft.util.RandomSource random) {
        int remaining = random.nextIntBetweenInclusive(1, 3);
        int requested = remaining;
        var cluster = MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get().defaultBlockState();
        for (int i = 0; i < 18 && remaining > 0; i++) {
            int x = origin.getX() + random.nextIntBetweenInclusive(-4, 4);
            int z = origin.getZ() + random.nextIntBetweenInclusive(-4, 4);
            int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            for (int depth = 0; depth <= 6; depth++) {
                BlockPos pos = new BlockPos(x, top - depth, z);
                var support = level.getBlockState(pos.below());
                if (level.isEmptyBlock(pos)
                        && (support.is(BlockRegistry.TAINTED_ROCK.get()) || support.is(MaledictBlocks.BLIGHTED_SANDSTONE.get()))
                        && cluster.canSurvive(level, pos)) {
                    setBlock(level, pos, cluster);
                    remaining--;
                    break;
                }
            }
        }
        return remaining < requested;
    }
}
