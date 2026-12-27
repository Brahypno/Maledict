package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CrystalGroveFeature extends Feature<NoneFeatureConfiguration> {
    public CrystalGroveFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var origin = context.origin();
        if (!BlightedRealm.is(level.getLevel()) || !level.getChunk(origin).getAllReferences().isEmpty()) return false;
        var random = context.random();
        var palette = CrystalEcology.choose(random);
        // Leave a five-block margin for the outermost bough, even on a negative chunk boundary.
        var corner = new BlockPos(origin.getX() & ~15, 0, origin.getZ() & ~15);
        BlockPos pocket = null;
        for (int attempt = 0; attempt < 12; attempt++) {
            var column = corner.offset(5 + random.nextInt(6), 0, 5 + random.nextInt(6));
            for (int y = 32; y >= level.getMinBuildHeight() + 8; y--) {
                var floor = column.atY(y);
                if (!rock(level, floor) || !clear(level, floor.above(), 2) || !roof(level, floor)) continue;
                if (pocket == null) pocket = floor;
                if (clear(level, floor.above(), 5) && grove(level, floor, random, palette)) return true;
            }
        }
        return pocket != null && fragment(level, pocket, random, palette);
    }

    private static boolean rock(WorldGenLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.is(BlockRegistry.TAINTED_ROCK.get()) || state.is(BlockRegistry.TWISTED_ROCK.get());
    }

    private static boolean roof(WorldGenLevel level, BlockPos floor) {
        for (int i = 3; i <= 40; i++) if (rock(level, floor.above(i))) return true;
        return false;
    }

    private static boolean clear(WorldGenLevel level, BlockPos pos, int height) {
        for (int i = 0; i < height; i++) if (!level.isEmptyBlock(pos.above(i))) return false;
        return true;
    }

    private static BlockPos ground(WorldGenLevel level, BlockPos floor) {
        for (int dy : new int[]{0, -1, 1}) {
            var pos = floor.above(dy);
            if (rock(level, pos) && clear(level, pos.above(), 2)) return pos.above();
        }
        return null;
    }

    private static BlockState statue(CrystalEcology.Palette palette, int index, Direction facing) {
        if (palette.forms().isEmpty()) return MaledictBlocks.HOLLOW_CRYSTAL.get().defaultBlockState();
        var block = switch (palette.forms().get(index)) {
            case FOX -> MaledictBlocks.CRYSTALLIZED_FOX;
            case SLIME -> MaledictBlocks.CRYSTALLIZED_SLIME;
        };
        return block.get().defaultBlockState().setValue(CrystalFormBlock.FACING, facing);
    }

    boolean grove(WorldGenLevel level, BlockPos floor, RandomSource random, CrystalEcology.Palette palette) {
        for (var front : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            var side = front.getClockWise();
            var clearing = floor.relative(front, 2);
            var first = ground(level, clearing.relative(side));
            if (first == null || !rock(level, clearing) || !clear(level, clearing.above(), 2)
                    || !clear(level, clearing.relative(front).above(), 2)) continue;
            var plan = new LinkedHashMap<BlockPos, BlockState>();
            if (!tree(level, floor.above(), front, random, palette.crown(), plan)) continue;
            int index = palette.firstIndex(random);
            plan.put(first, statue(palette, index, front));
            var second = ground(level, clearing.relative(side.getOpposite()));
            if (second != null && palette.forms().size() > 1) {
                int other = (index + 1) % palette.forms().size();
                plan.put(second, statue(palette, other, front));
            }
            for (var dir : new Direction[]{side, side.getOpposite()}) {
                var root = ground(level, floor.relative(dir, 3));
                // Leave the inner side open so the flank tree never grows through the main boughs.
                if (root != null) tree(level, root, dir.getOpposite(), random, palette.crown(), plan);
                var tip = ground(level, clearing.relative(dir, 2).relative(front));
                if (tip != null) plan.putIfAbsent(tip, MaledictBlocks.HOLLOW_CRYSTAL.get().defaultBlockState());
            }
            plan.forEach((pos, state) -> setBlock(level, pos, state));
            return true;
        }
        return false;
    }

    // Validate the whole tree before committing it. A failed side tree leaves no floating branches.
    private static boolean tree(WorldGenLevel level, BlockPos root, Direction front, RandomSource random,
                                CrystalEcology.Crown shape, Map<BlockPos, BlockState> plan) {
        var tree = new LinkedHashMap<BlockPos, BlockState>();
        var log = MaledictBlocks.CRYSTALLIZED_LOG.get().defaultBlockState();
        var leaves = MaledictBlocks.CRYSTALLIZED_LEAVES.get().defaultBlockState();
        int height = 4 + random.nextInt(2);
        for (int y = 0; y < height; y++) tree.put(root.above(y), log);
        var crown = root.above(height);
        tree.put(crown, leaves);
        if (shape == CrystalEcology.Crown.CONIFER) {
            tree.put(crown.above(), leaves);
            for (var dir : Direction.Plane.HORIZONTAL) {
                tree.put(crown.below().relative(dir), leaves);
                var branch = crown.below(2).relative(dir);
                tree.put(branch, leaves);
                tree.put(branch.relative(dir.getClockWise()), leaves);
                if (dir != front) tree.put(branch.relative(dir), leaves);
                if (dir != front) tree.put(branch.below(), leaves);
            }
        } else if (shape == CrystalEcology.Crown.DRAPED) {
            // A high, level canopy and trailing tips. Keep the entrance free.
            for (var dir : Direction.Plane.HORIZONTAL) {
                tree.put(crown.relative(dir), leaves);
                tree.put(crown.relative(dir).relative(dir.getClockWise()), leaves);
                if (dir == front) continue;
                var branch = crown.below().relative(dir);
                tree.put(branch, log.setValue(RotatedPillarBlock.AXIS, dir.getAxis()));
                var tip = branch.relative(dir);
                int length = 2 + random.nextInt(2);
                for (int y = 0; y < length; y++) tree.put(tip.below(y), leaves);
            }
        } else {
            for (var dir : Direction.Plane.HORIZONTAL) {
                tree.put(crown.below().relative(dir), leaves);
                if (dir != front && dir != front.getClockWise()) tree.put(crown.relative(dir), leaves);
            }
            for (var dir : Direction.Plane.HORIZONTAL) {
                if (dir == front) continue;
                var branch = root.above(height - (dir == front.getClockWise() ? 3 : 2)).relative(dir);
                tree.put(branch, log.setValue(RotatedPillarBlock.AXIS, dir.getAxis()));
                tree.put(branch.above(), leaves);
                tree.put(branch.relative(dir), leaves);
                if (random.nextBoolean()) tree.put(branch.above().relative(dir), leaves);
            }
        }
        for (var pos : tree.keySet()) {
            // The two crowns may meet at a leaf. A trunk may never replace a leaf or another trunk.
            if (!level.isEmptyBlock(pos)) return false;
            if (plan.containsKey(pos) && (plan.get(pos) != leaves || tree.get(pos) != leaves)) return false;
        }
        plan.putAll(tree);
        return true;
    }

    boolean fragment(WorldGenLevel level, BlockPos floor, RandomSource random, CrystalEcology.Palette palette) {
        for (var dir : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            var branch = ground(level, floor.relative(dir));
            var crystal = ground(level, floor.relative(dir.getClockWise()));
            if (branch == null || crystal == null) continue;
            setBlock(level, branch, MaledictBlocks.CRYSTALLIZED_LOG.get().defaultBlockState()
                    .setValue(RotatedPillarBlock.AXIS, dir.getAxis()));
            setBlock(level, crystal, MaledictBlocks.HOLLOW_CRYSTAL.get().defaultBlockState());
            setBlock(level, floor.above(), statue(palette, palette.firstIndex(random), dir.getOpposite()));
            return true;
        }
        return false;
    }
}
