package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

public final class ScarstoneFormationFeature extends Feature<NoneFeatureConfiguration> {
    private final boolean cave;

    public ScarstoneFormationFeature(boolean cave) {
        super(NoneFeatureConfiguration.CODEC);
        this.cave = cave;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var origin = context.origin();
        var random = context.random();
        if (!level.isEmptyBlock(origin)) return false;

        boolean placed = false;
        for (int attempt = 0; attempt < (cave ? 9 : 12); attempt++) {
            var pos = attempt == 0 ? origin : origin.offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
            if (!level.ensureCanWrite(pos)) continue;
            if (cave) {
                var range = caveColumn(level, pos);
                if (range != null && range.height() >= 4) {
                    placed |= decorate(level, pos.atY(range.floor() + 1), Direction.UP, random, true);
                    placed |= decorate(level, pos.atY(range.ceiling() - 1), Direction.DOWN, random, true);
                }
            } else {
                placed |= decorate(level, RealmFeatureGround.surface(level, pos.getX(), pos.getZ()), Direction.UP, random, false);
            }
        }
        return placed;
    }

    static Column.Range caveColumn(WorldGenLevel level, BlockPos pos) {
        return caveColumn(level, pos, 36);
    }

    static Column.Range caveColumn(WorldGenLevel level, BlockPos pos, int searchDistance) {
        var column = Column.scan(level, pos, searchDistance, BlockState::isAir, state -> !state.isAir());
        if (column.orElse(null) instanceof Column.Range range && surfaceHeight(level, pos) - range.ceiling() >= 8) {
            return range;
        }
        return null;
    }

    private static int surfaceHeight(WorldGenLevel level, BlockPos pos) {
        var map = level instanceof net.minecraft.server.level.ServerLevel
                ? Heightmap.Types.OCEAN_FLOOR : Heightmap.Types.OCEAN_FLOOR_WG;
        return level.getHeight(map, pos.getX(), pos.getZ());
    }

    private static boolean decorate(WorldGenLevel level, BlockPos pos, Direction growth, RandomSource random, boolean cave) {
        if (level.isOutsideBuildHeight(pos)) return false;
        var base = pos.relative(growth.getOpposite());
        var ground = level.getBlockState(base);
        if (!isScarstoneHost(ground) || !level.isEmptyBlock(pos)) return false;

        int choice = random.nextInt(8);
        boolean growsSpike = cave && choice < (growth == Direction.DOWN ? 3 : 2);
        var host = growsSpike ? MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get() : MalumBlocks.SCARSTONE.get();
        boolean placed = !ground.is(host) && level.setBlock(base, host.defaultBlockState(), Block.UPDATE_CLIENTS);
        if (growsSpike) {
            return placeSpike(level, pos, growth, 1 + random.nextInt(5)) || placed;
        }
        if (choice == 5) {
            var vein = MalumBlocks.BLIGHT.get().defaultBlockState()
                    .setValue(MultifaceBlock.getFaceProperty(growth.getOpposite()), true);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                var wall = pos.relative(side);
                if (level.hasChunk(wall.getX() >> 4, wall.getZ() >> 4)) {
                    var wallState = level.getBlockState(wall);
                    if (isScarstoneHost(wallState) && MultifaceBlock.canAttachTo(level, side, wall, wallState)) {
                        vein = vein.setValue(MultifaceBlock.getFaceProperty(side), true);
                    }
                }
            }
            return placeIfSupported(level, pos, vein) || placed;
        }
        if (growth == Direction.UP && choice >= 3 && choice < 7) {
            var plant = choice == 6 ? MalumBlocks.STRANGEROOT.get() : MalumBlocks.STRANGE_CRYSTAL.get();
            return placeIfSupported(level, pos, plant.defaultBlockState()) || placed;
        }
        return placed;
    }

    static boolean isScarstoneHost(BlockState state) {
        return state.is(MalumBlocks.SCARSTONE.get()) || state.is(MalumBlocks.TAINTED_ROCK.get())
                || state.is(MalumBlocks.TWISTED_ROCK.get());
    }

    private static boolean placeSpike(WorldGenLevel level, BlockPos pos, Direction growth, int maxLength) {
        int length = 0;
        while (length < maxLength && !level.isOutsideBuildHeight(pos.relative(growth, length))
                && level.isEmptyBlock(pos.relative(growth, length))) {
            length++;
        }
        var spike = MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get().defaultBlockState()
                .setValue(PointedDripstoneBlock.TIP_DIRECTION, growth);
        boolean placed = false;
        for (int segment = 0; segment < length; segment++) {
            var thickness = switch (length - segment) {
                case 1 -> DripstoneThickness.TIP;
                case 2 -> DripstoneThickness.FRUSTUM;
                default -> segment == 0 ? DripstoneThickness.BASE : DripstoneThickness.MIDDLE;
            };
            placed |= level.setBlock(pos.relative(growth, segment),
                    spike.setValue(PointedDripstoneBlock.THICKNESS, thickness), Block.UPDATE_CLIENTS);
        }
        return placed;
    }

    private static boolean placeIfSupported(WorldGenLevel level, BlockPos pos, BlockState state) {
        return state.canSurvive(level, pos) && level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }
}
