package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

public final class MercurialPoolFeature extends Feature<NoneFeatureConfiguration> {
    public MercurialPoolFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        if (!BlightedRealm.is(level.getLevel())) return false;
        BlockPos origin = context.origin();
        var biome = level.getBiome(origin).unwrapKey().orElse(null);
        if (biome != BlightedRealm.SALT_FLATS && biome != BlightedRealm.WASTES && biome != BlightedRealm.SNOWFIELDS) {
            return false;
        }

        RandomSource random = context.random();
        int radius = 1 + random.nextInt(3);
        // The placement starts at the chunk center. Even the largest pool and its rim fit in this chunk.
        for (int attempt = 0; attempt < 8; attempt++) {
            int x = origin.getX() + random.nextInt(7) - 3;
            int z = origin.getZ() + random.nextInt(7) - 3;
            BlockPos surface = RealmFeatureGround.surface(level, x, z);
            if (!level.getBiome(surface).is(biome)) continue;
            if (biome == BlightedRealm.SALT_FLATS && !level.getBlockState(surface.below()).is(MaledictBlocks.PALE_SALT_CRUST.get())) continue;
            BlockPos center = surface.below(biome == BlightedRealm.WASTES ? 9 + random.nextInt(17) : 2);
            if (tryPool(level, center, biome, radius, random)) return true;
        }
        return false;
    }

    private static boolean tryPool(WorldGenLevel level, BlockPos center, ResourceKey<Biome> biome,
                                   int radius, RandomSource random) {
        boolean buried = biome == BlightedRealm.WASTES;
        boolean frozen = biome == BlightedRealm.SNOWFIELDS;
        boolean deep = random.nextBoolean();
        Set<BlockPos> top = new LinkedHashSet<>();
        Set<BlockPos> liquid = new LinkedHashSet<>();
        var floors = new ArrayList<BlockPos>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distance = dx * dx + dz * dz;
                if (distance > radius * radius + random.nextInt(radius + 1)) continue;
                BlockPos pos = center.offset(dx, 0, dz);
                if (!level.getBiome(pos).is(biome) || !natural(level, pos)) return false;
                if (buried) {
                    if (!natural(level, pos.above()) || !natural(level, pos.above(2))) return false;
                } else if (!level.isEmptyBlock(pos.above(2))
                        || !(level.isEmptyBlock(pos.above()) || natural(level, pos.above()))) {
                    return false;
                }
                top.add(pos);
                liquid.add(pos);
                if (deep && distance < radius * radius) {
                    pos = pos.below();
                    if (!natural(level, pos)) return false;
                    liquid.add(pos);
                }
                if (!natural(level, pos.below())) return false;
                floors.add(pos.below());
            }
        }

        Set<BlockPos> rim = new LinkedHashSet<>();
        for (BlockPos pos : liquid) {
            for (Direction face : Direction.Plane.HORIZONTAL) {
                BlockPos side = pos.relative(face);
                if (liquid.contains(side)) continue;
                if (!natural(level, side)) return false;
                if (pos.getY() == center.getY()) {
                    if (buried && !natural(level, side.above())) return false;
                    rim.add(side);
                }
            }
        }

        // Validate the whole cavity before excavating. Keep a partial salt overhang and a solid ice lid.
        Direction overhang = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (BlockPos pos : top) {
            Block lid = frozen ? Blocks.ICE : Blocks.AIR;
            if (!frozen && !buried && !top.contains(pos.relative(overhang))) lid = MaledictBlocks.PALE_SALT_CRUST.get();
            level.setBlock(pos.above(), lid.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        var amalgam = MaledictBlocks.AMALGAM.get().defaultBlockState();
        level.setBlock(floors.get(random.nextInt(floors.size())), amalgam, Block.UPDATE_CLIENTS);
        var edges = new ArrayList<>(rim);
        for (int i = 0; i < radius; i++) {
            level.setBlock(edges.remove(random.nextInt(edges.size())), amalgam, Block.UPDATE_CLIENTS);
        }
        var remnant = MaledictBlocks.MERCURIAL_REMNANT.get();
        for (BlockPos pos : liquid) {
            level.setBlock(pos, remnant.defaultBlockState(), Block.UPDATE_CLIENTS);
            // WorldGenRegion writes protochunks without invoking onPlace. Start the normal vapor/metal ticks.
            level.scheduleTick(pos, remnant, 20);
        }
        return true;
    }

    private static boolean natural(WorldGenLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return !state.hasBlockEntity() && state.getFluidState().isEmpty() && RealmFeatureGround.natural(state);
    }
}
