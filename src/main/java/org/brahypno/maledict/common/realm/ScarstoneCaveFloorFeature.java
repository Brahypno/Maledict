package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ScarstoneCaveFloorFeature extends Feature<NoneFeatureConfiguration> {
    public ScarstoneCaveFloorFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var origin = context.origin();
        var random = context.random();
        var chamber = ScarstoneFormationFeature.caveColumn(level, origin, 80);
        if (chamber == null || chamber.height() < 15) return false;

        var base = origin.atY(chamber.floor());
        if (!openFloor(level, base)) return false;
        int radius = 3 + random.nextInt(3);
        boolean placed = ScarstoneColumnsFeature.placeColumn(level, base, Direction.UP, radius,
                Math.min(chamber.height(), 20), random);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (random.nextBoolean()) continue;
            var neighbor = base.relative(direction, radius + 2);
            if (level.ensureCanWrite(neighbor) && openFloor(level, neighbor)) {
                placed |= ScarstoneColumnsFeature.placeColumn(level, neighbor, Direction.UP,
                        2 + random.nextInt(2), 9, random);
            }
        }
        return placed;
    }

    private static boolean openFloor(WorldGenLevel level, BlockPos base) {
        if (!ScarstoneFormationFeature.isScarstoneHost(level.getBlockState(base)) || !level.isEmptyBlock(base.above())) {
            return false;
        }
        // A broad shelf can carry a cluster. A narrow ledge or an existing spire cannot.
        int supported = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            var nearby = base.relative(direction, 2);
            if (ScarstoneFormationFeature.isScarstoneHost(level.getBlockState(nearby)) && level.isEmptyBlock(nearby.above())) {
                supported++;
            }
        }
        return supported >= 3;
    }
}
