package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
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
        // Use a separate stream so a second site never moves an existing cave grove.
        var seaRandom = RandomSource.create(level.getSeed() ^ corner.asLong() ^ 0x439b37f5L);
        boolean seabed = seabed(level, corner, seaRandom);
        BlockPos pocket = null;
        for (int attempt = 0; attempt < 12; attempt++) {
            var column = corner.offset(5 + random.nextInt(6), 0, 5 + random.nextInt(6));
            for (int y = 32; y >= level.getMinBuildHeight() + 8; y--) {
                var floor = column.atY(y);
                if (!rock(level, floor) || !clear(level, floor.above(), 2) || !roof(level, floor)) continue;
                if (pocket == null) pocket = floor;
                if (palette.crown() == CrystalEcology.Crown.NONE || clear(level, floor.above(), 5)) {
                    if (grove(level, floor, random, palette)) return true;
                }
            }
        }
        return pocket != null && fragment(level, pocket, random, palette) || seabed;
    }

    private boolean seabed(WorldGenLevel level, BlockPos corner, RandomSource random) {
        var palette = CrystalEcology.ocean(random);
        if (palette == null) return false;
        for (int i = 0; i < 6; i++) {
            var center = corner.offset(4 + random.nextInt(8), 0, 4 + random.nextInt(8));
            if (underwater(level, center, random, palette)) return true;
        }
        return false;
    }

    private static BlockPos bed(WorldGenLevel level, BlockPos column) {
        var pos = column.atY(level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, column.getX(), column.getZ()));
        if (pos.getY() <= level.getMinBuildHeight() || pos.getY() + 6 > level.getMaxBuildHeight()) return null;
        var support = level.getBlockState(pos.below());
        if (!support.isFaceSturdy(level, pos.below(), Direction.UP) || support.hasBlockEntity()) return null;
        for (int i = 0; i < 6; i++) if (!CrystalFormBlock.water(level.getBlockState(pos.above(i)))) return null;
        return pos;
    }

    boolean underwater(WorldGenLevel level, BlockPos center, RandomSource random, CrystalEcology.Palette palette) {
        var root = bed(level, center);
        if (root == null) return false;
        var plan = new LinkedHashMap<BlockPos, BlockState>();
        var prototypes = new LinkedHashMap<BlockPos, CrystalPrototype>();
        var front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        var side = front.getClockWise();
        statue(level, plan, prototypes, root, null, front);
        int first = palette.firstIndex(random);
        for (var dir : new Direction[]{side, side.getOpposite()}) {
            var animal = bed(level, center.relative(dir, 2));
            if (animal != null && !palette.forms().isEmpty() && (dir == side || palette.forms().size() > 1)) {
                int index = dir == side ? first : palette.secondIndex(random, first);
                statue(level, plan, prototypes, animal, palette.forms().get(index), front);
            }
            var plant = bed(level, center.relative(dir).relative(front));
            if (plant != null && !palette.plants().isEmpty()) {
                statue(level, plan, prototypes, plant, palette.plant(random), front);
            }
        }
        if (plan.size() == 1) return false;
        commit(level, plan, prototypes);
        return true;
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

    private static void statue(WorldGenLevel level, Map<BlockPos, BlockState> plan, Map<BlockPos, CrystalPrototype> prototypes,
                               BlockPos pos, CrystalPrototype prototype, Direction facing) {
        var form = prototype == null ? CrystalForm.HOLLOW : prototype.form();
        boolean wet = CrystalFormBlock.water(level.getBlockState(pos));
        var parts = CrystalSpecimen.positions(pos, prototype);
        for (var part : parts) {
            if (plan.containsKey(part) || level.isOutsideBuildHeight(part)
                    || (wet ? !CrystalFormBlock.water(level.getBlockState(part)) : !level.isEmptyBlock(part))
                    || (part.getX() >> 4) != (pos.getX() >> 4) || (part.getZ() >> 4) != (pos.getZ() >> 4)) return;
        }
        if (parts.isEmpty()) return;
        var state = form.block().defaultBlockState().setValue(CrystalFormBlock.FACING, facing).setValue(WATERLOGGED, wet);
        for (var part : parts) plan.put(part, state);
        if (form == CrystalForm.SPECIMEN) prototypes.put(pos, prototype);
    }

    private void commit(WorldGenLevel level, Map<BlockPos, BlockState> plan, Map<BlockPos, CrystalPrototype> prototypes) {
        plan.forEach((pos, state) -> setBlock(level, pos, state));
        prototypes.forEach((root, source) -> {
            var parts = CrystalSpecimen.positions(root, source);
            for (var part : parts) CrystalSpecimen.assign(level, part, source, root, parts.size() > 1);
        });
    }

    boolean grove(WorldGenLevel level, BlockPos floor, RandomSource random, CrystalEcology.Palette palette) {
        for (var front : Direction.Plane.HORIZONTAL.shuffledCopy(random)) {
            var side = front.getClockWise();
            var clearing = floor.relative(front, 2);
            var first = ground(level, clearing.relative(side));
            if (first == null || !rock(level, clearing) || !clear(level, clearing.above(), 2)
                    || !clear(level, clearing.relative(front).above(), 2)) continue;
            var plan = new LinkedHashMap<BlockPos, BlockState>();
            var prototypes = new LinkedHashMap<BlockPos, CrystalPrototype>();
            boolean trees = palette.crown() != CrystalEcology.Crown.NONE;
            if (trees) {
                if (!tree(level, floor.above(), front, random, palette.crown(), plan)) continue;
            } else plan.put(floor.above(), CrystalForm.HOLLOW.block().defaultBlockState());
            int index = palette.firstIndex(random);
            statue(level, plan, prototypes, first, palette.forms().isEmpty() ? null : palette.forms().get(index), front);
            var second = ground(level, clearing.relative(side.getOpposite()));
            if (second != null && palette.forms().size() > 1) {
                int other = palette.secondIndex(random, index);
                statue(level, plan, prototypes, second, palette.forms().get(other), front);
            }
            for (var dir : new Direction[]{side, side.getOpposite()}) {
                var root = ground(level, floor.relative(dir, 3));
                // Leave the inner side open so the flank tree never grows through the main boughs.
                if (trees && root != null) tree(level, root, dir.getOpposite(), random, palette.crown(), plan);
                var tip = ground(level, clearing.relative(dir, 2).relative(front));
                if (tip != null) plan.putIfAbsent(tip, CrystalForm.HOLLOW.block().defaultBlockState());
                if (!palette.plants().isEmpty()) {
                    var plant = ground(level, floor.relative(dir, 2).relative(front));
                    if (plant != null && !plan.containsKey(plant)) statue(level, plan, prototypes, plant, palette.plant(random), front);
                }
            }
            commit(level, plan, prototypes);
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
            var piece = palette.crown() == CrystalEcology.Crown.NONE ? CrystalForm.HOLLOW.block().defaultBlockState()
                    : MaledictBlocks.CRYSTALLIZED_LOG.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, dir.getAxis());
            setBlock(level, branch, piece);
            var plan = new LinkedHashMap<BlockPos, BlockState>();
            var prototypes = new LinkedHashMap<BlockPos, CrystalPrototype>();
            statue(level, plan, prototypes, crystal, palette.plants().isEmpty() ? null : palette.plant(random), dir);
            statue(level, plan, prototypes, floor.above(), palette.forms().isEmpty() ? null
                    : palette.forms().get(palette.firstIndex(random)), dir.getOpposite());
            commit(level, plan, prototypes);
            return true;
        }
        return false;
    }
}
