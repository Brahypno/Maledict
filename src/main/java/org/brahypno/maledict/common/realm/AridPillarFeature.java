package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictBlocks;

public final class AridPillarFeature extends Feature<NoneFeatureConfiguration> {
    private final boolean salt;

    public AridPillarFeature(boolean salt) {
        super(NoneFeatureConfiguration.CODEC);
        this.salt = salt;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var random = context.random();
        BlockPos origin = context.origin();
        BlockPos base = RealmFeatureGround.surface(level, origin.getX(), origin.getZ());
        if (salt) return placeSaltOutcrop(level, base, random);
        int height = 4 + random.nextInt(6);
        if (!canPlaceColumn(level, base, height)) return false;

        var cap = MaledictBlocks.BLIGHTED_SANDSTONE.get().defaultBlockState();
        var footing = BlockRegistry.TAINTED_ROCK.get().defaultBlockState();
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), y < 2 ? footing : cap, 2);
        }

        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int side = 0; side < 3; side++, direction = direction.getClockWise()) {
            BlockPos neighbor = base.relative(direction);
            BlockPos shoulder = RealmFeatureGround.surface(level, neighbor.getX(), neighbor.getZ());
            int shoulderHeight = base.getY() - shoulder.getY() + 1 + random.nextInt(height - 2);
            if (Math.abs(base.getY() - shoulder.getY()) <= 1 && shoulderHeight >= 1
                    && canPlaceColumn(level, shoulder, shoulderHeight)) {
                placeShoulder(level, shoulder, shoulderHeight, footing, cap);
            }
        }
        return true;
    }

    private static boolean placeSaltOutcrop(WorldGenLevel level, BlockPos base, RandomSource random) {
        if (!level.getBiome(base).is(BlightedRealm.SALT_FLATS)) return false;
        var formation = new AridRockFormation(level, base, BlightedRealm.SALT_FLATS);
        var crust = MaledictBlocks.PALE_SALT_CRUST.get().defaultBlockState();
        var axis = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        double phase = random.nextDouble() * Math.PI * 2;
        return addSaltTower(formation, base, axis, 14 + random.nextInt(6), 4.6, phase, crust)
                && addSaltTower(formation, base.relative(axis, 4), axis.getClockWise(),
                        8 + random.nextInt(5), 2.7, phase + 1, crust)
                && addSaltTower(formation, base.relative(axis.getCounterClockWise(), 4), axis.getOpposite(),
                        6 + random.nextInt(5), 2.35, phase - 2, crust)
                && formation.place();
    }

    private static boolean addSaltTower(AridRockFormation formation, BlockPos base, Direction axis, int height,
                                        double radius, double phase, BlockState salt) {
        var footprint = formation.layer(base, axis, radius, radius * 0.86, phase, salt);
        if (!formation.anchor(footprint, salt)) return false;
        for (int y = 1; y < height; y++) {
            double progress = (double) y / (height - 1);
            double skirt = Math.max(0, 1 - y / 4.0) * 0.18;
            double tip = Math.max(0, (progress - 0.75) / 0.25) * 0.19;
            double layer = radius * (0.83 - progress * 0.26 + skirt - tip + 0.045 * Math.sin(y * 1.3 + phase));
            var center = base.above(y).relative(axis, (int) (progress * 1.9));
            formation.layer(center, axis, layer, layer * 0.86, phase + y * 0.12, salt);
        }
        return true;
    }

    private static boolean canPlaceColumn(WorldGenLevel level, BlockPos pos, int height) {
        BlockPos support = pos.below();
        var ground = level.getBlockState(support);
        if (!level.getBiome(pos).is(BlightedRealm.DESERT) || !ground.is(MaledictTags.BLIGHTED_ARID_GROUND)
                || !ground.isFaceSturdy(level, support, Direction.UP) || level.isOutsideBuildHeight(pos.above(height - 1))) {
            return false;
        }
        for (int y = 0; y < height; y++) {
            if (!level.isEmptyBlock(pos.above(y))) return false;
        }
        return true;
    }

    private static void placeShoulder(WorldGenLevel level, BlockPos base, int height, BlockState footing, BlockState cap) {
        for (int y = 0; y < height; y++) {
            level.setBlock(base.above(y), y == 0 ? footing : cap, 2);
        }
    }
}
