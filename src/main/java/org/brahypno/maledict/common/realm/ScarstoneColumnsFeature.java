package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.DripstoneUtils;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

public final class ScarstoneColumnsFeature extends Feature<NoneFeatureConfiguration> {
    public ScarstoneColumnsFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var origin = context.origin();
        var random = context.random();
        var chamber = ScarstoneFormationFeature.caveColumn(level, origin);
        if (chamber == null || chamber.height() < 9) return false;
        int maxRadius = Math.min(6, chamber.height() / 3);
        int radius = 3 + random.nextInt(maxRadius - 2);
        boolean placed = placeColumn(level, origin.atY(chamber.floor()), Direction.UP, radius, chamber.height(), random);
        return placeColumn(level, origin.atY(chamber.ceiling()), Direction.DOWN, radius, chamber.height(), random) || placed;
    }

    static boolean placeColumn(WorldGenLevel level, BlockPos base, Direction growth, int radius,
                               int chamberHeight, RandomSource random) {
        var scarstone = MalumBlocks.SCARSTONE.get().defaultBlockState();
        var crystal = MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get().defaultBlockState();
        double scale = 0.7 + random.nextDouble() * 0.6;
        double bluntness = 0.4 + random.nextDouble() * 0.8;
        int maxHeight = (int) (chamberHeight * (0.4 + random.nextDouble() * 0.24));
        boolean crystalTip = random.nextInt(4) == 0;
        boolean placed = false;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.hypot(x, z);
                if (distance > radius) continue;
                var root = base.offset(x, 0, z);
                if (!level.ensureCanWrite(root)) continue;
                int height = Math.min(maxHeight, Profile.height(distance, radius, scale, bluntness));
                if (height < 1) continue;
                var face = exposedFace(level, root, growth);
                if (face == null) continue;
                for (int segment = 0; segment < height; segment++) {
                    var pos = face.relative(growth, segment);
                    if (!level.isEmptyBlock(pos)) break;
                    var state = crystalTip && distance < 1 && segment == height - 1 ? crystal : scarstone;
                    placed |= level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                }
            }
        }
        return placed;
    }

    private static BlockPos exposedFace(WorldGenLevel level, BlockPos root, Direction growth) {
        var pos = root;
        for (int step = 0; step < 4; step++) {
            var state = level.getBlockState(pos);
            if (ScarstoneFormationFeature.isScarstoneHost(state)) {
                var face = pos.relative(growth);
                if (level.isEmptyBlock(face)) return face;
                pos = face;
            } else if (state.isAir()) {
                pos = pos.relative(growth.getOpposite());
            } else {
                break;
            }
        }
        return null;
    }

    private static final class Profile extends DripstoneUtils {
        static int height(double distance, int radius, double scale, double bluntness) {
            return (int) getDripstoneHeight(distance, radius, scale, bluntness);
        }
    }
}
