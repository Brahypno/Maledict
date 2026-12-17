package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public final class SilentVentFeature extends Feature<NoneFeatureConfiguration> {
    public SilentVentFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var origin = context.origin();
        if (!BlightedRealm.is(level.getLevel()) || !level.getChunk(origin).getAllReferences().isEmpty()) return false;
        var random = context.random();
        // Keep the entire formation inside the checked chunk, including wall crystals.
        var corner = new BlockPos(origin.getX() & ~15, 0, origin.getZ() & ~15);
        for (int attempt = 0; attempt < 12; attempt++) {
            var column = corner.offset(4 + random.nextInt(8), 0, 4 + random.nextInt(8));
            int top = random.nextInt(4) == 0 ? 32 : 0;
            for (int y = top; y >= level.getMinBuildHeight() + 8; y--) {
                var base = column.atY(y);
                if (!rock(level, base) || !level.isEmptyBlock(base.above()) || !covered(level, base)) continue;
                var plan = new LinkedHashMap<BlockPos, BlockState>();
                boolean tower = random.nextBoolean();
                if (!planVent(level, base, tower, random, plan)) continue;
                boolean group = random.nextBoolean() && addNeighbor(level, base, !tower, random, plan);
                plan.forEach((p, state) -> setBlock(level, p, state));
                decorate(level, plan, random, group ? 5 + random.nextInt(4) : 1 + random.nextInt(3));
                return true;
            }
        }
        return false;
    }

    private static boolean addNeighbor(WorldGenLevel level, BlockPos base, boolean tower, RandomSource random,
                                       Map<BlockPos, BlockState> plan) {
        for (var direction : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            var other = base.relative(direction, 6);
            int x = (other.getX() & 15);
            int z = (other.getZ() & 15);
            int margin = tower ? 1 : 4;
            if (x < margin || x > 15 - margin || z < margin || z > 15 - margin) continue;
            if ((other.getX() >> 4) != (base.getX() >> 4) || (other.getZ() >> 4) != (base.getZ() >> 4)) continue;
            for (int dy = -2; dy <= 2; dy++) {
                var second = other.above(dy);
                if (!rock(level, second) || !level.isEmptyBlock(second.above()) || !covered(level, second)) continue;
                var extra = new LinkedHashMap<BlockPos, BlockState>();
                if (planVent(level, second, tower, random, extra)) {
                    plan.putAll(extra);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean covered(WorldGenLevel level, BlockPos base) {
        for (int i = 2; i <= 40; i++) {
            if (rock(level, base.above(i))) return true;
        }
        return false;
    }

    private static boolean rock(WorldGenLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.is(BlockRegistry.TAINTED_ROCK.get()) || state.is(BlockRegistry.TWISTED_ROCK.get());
    }

    private static BlockState shell(boolean sediment) {
        return (sediment ? MaledictBlocks.SULFUROUS_SEDIMENT : MaledictBlocks.VENTSTONE).get().defaultBlockState();
    }

    private static boolean planVent(WorldGenLevel level, BlockPos base, boolean tower, RandomSource random,
                                    Map<BlockPos, BlockState> plan) {
        int height = tower ? 2 + random.nextInt(4) : 0;
        int length = tower ? 1 : 3 + random.nextInt(4);
        boolean alongX = random.nextBoolean();
        int bend = tower ? 1 : 1 + random.nextInt(length - 1);
        int turn = random.nextBoolean() ? 1 : -1;
        var peak = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int i = 0; i < length; i++) {
            // A bend takes one lateral step so the trench stays connected.
            int a = i - length / 2 - (i >= bend ? 1 : 0);
            int b = i >= bend ? turn : 0;
            var core = base.offset(alongX ? a : b, 0, alongX ? b : a);
            if (!rock(level, core) || !rock(level, core.below()) || !rock(level, core.below(2))) return false;
            for (int h = 1; h <= height + 2; h++) {
                if (!level.isEmptyBlock(core.above(h))) return false;
            }
            plan.put(core, Blocks.CAVE_AIR.defaultBlockState());
            plan.put(core.below(), Blocks.CAVE_AIR.defaultBlockState());
            for (var direction : Direction.Plane.HORIZONTAL) {
                var edge = core.relative(direction);
                if (!rock(level, edge) || !rock(level, edge.below())) return false;
                plan.putIfAbsent(edge, shell(random.nextBoolean()));
                plan.putIfAbsent(edge.below(), shell(false));
                if (!tower && !level.isEmptyBlock(edge.above())) return false;
                if (tower && !column(level, edge, height - (direction == peak ? 0 : random.nextInt(2)), random, plan)) return false;
                if (tower) {
                    var corner = edge.relative(direction.getClockWise());
                    if (!rock(level, corner) || !rock(level, corner.below())) return false;
                    plan.put(corner, shell(random.nextBoolean()));
                    if (!column(level, corner, random.nextInt(height + 1), random, plan)) return false;
                }
            }
        }
        return true;
    }

    private static boolean column(WorldGenLevel level, BlockPos foot, int height, RandomSource random,
                                  Map<BlockPos, BlockState> plan) {
        for (int h = 1; h <= height + 1; h++) {
            if (!level.isEmptyBlock(foot.above(h))) return false;
            if (h <= height) plan.put(foot.above(h), shell(h == height && random.nextBoolean()));
        }
        return true;
    }

    private void decorate(WorldGenLevel level, Map<BlockPos, BlockState> plan, RandomSource random, int count) {
        var sites = new ArrayList<BlockPos>();
        plan.forEach((pos, state) -> {
            if (!state.isAir()) sites.add(pos);
        });
        while (!sites.isEmpty() && count > 0) {
            var site = sites.remove(random.nextInt(sites.size()));
            var side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            for (var face : new Direction[]{side, Direction.UP}) {
                var pos = site.relative(face);
                if (face != Direction.UP && ((pos.getX() >> 4) != (site.getX() >> 4)
                        || (pos.getZ() >> 4) != (site.getZ() >> 4))) continue;
                if (plan.containsKey(pos) || !level.isEmptyBlock(pos)) continue;
                if (face != Direction.UP && !rock(level, pos.below())) continue;
                setBlock(level, pos, MaledictBlocks.ASHEN_SULFUR_CLUSTER.get().defaultBlockState()
                        .setValue(AmethystClusterBlock.FACING, face));
                count--;
                break;
            }
        }
    }
}
