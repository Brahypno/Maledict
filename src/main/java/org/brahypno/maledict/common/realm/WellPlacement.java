package org.brahypno.maledict.common.realm;

import com.sammy.malum.common.block.curiosities.weeping_well.PrimordialSoupBlock;
import com.sammy.malum.common.block.curiosities.weeping_well.VoidConduitBlock;
import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.Optional;

final class WellPlacement {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final int[][] SITES = {{0, 0}, {32, 0}, {0, 32}, {-32, 0}, {0, -32},
            {32, 32}, {-32, 32}, {32, -32}, {-32, -32}, {64, 0}, {0, 64}, {-64, 0}, {0, -64}};

    static boolean isWell(BlockState state) {
        return state.getBlock() instanceof PrimordialSoupBlock || state.getBlock() instanceof VoidConduitBlock;
    }

    static BlockPos source(ServerLevel level, LivingEntity player) {
        BlockPos contact = player.blockPosition();
        if (!isWell(level.getBlockState(contact))) contact = contact.above();
        BlockPos nearest = null;
        double distance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(contact.offset(-8, -8, -8), contact.offset(8, 8, 8))) {
            if (level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof VoidConduitBlock
                    && pos.distSqr(contact) < distance) {
                nearest = pos.immutable();
                distance = pos.distSqr(contact);
            }
        }
        if (nearest != null) return nearest;
        // Rejection itself is the entrance condition: a manually placed pool also works without a full structure.
        while (contact.getY() > level.getMinBuildHeight() && isWell(level.getBlockState(contact.below()))) {
            contact = contact.below();
        }
        return contact.immutable();
    }

    static Optional<Vec3> near(ServerLevel level, LivingEntity player, BlockPos center, int radius) {
        for (int ring = 0; ring <= radius; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    for (int dy = 6; dy >= -8; dy--) {
                        BlockPos ground = center.offset(dx, dy, dz);
                        if (!level.isLoaded(ground) || !level.isInWorldBounds(ground)) continue;
                        BlockState state = level.getBlockState(ground);
                        if (hazard(state) || !state.getFluidState().isEmpty()) continue;
                        var shape = state.getCollisionShape(level, ground, CollisionContext.of(player));
                        if (shape.isEmpty()) continue;
                        Vec3 feet = new Vec3(ground.getX() + 0.5D,
                                ground.getY() + shape.max(Direction.Axis.Y), ground.getZ() + 0.5D);
                        if (safe(level, player, feet)) return Optional.of(feet);
                    }
                }
            }
        }
        return Optional.empty();
    }

    static boolean safe(ServerLevel level, LivingEntity player, Vec3 feet) {
        var box = player.getBoundingBox().move(feet.subtract(player.position()));
        if (!clear(level, player, feet)) return false;
        BlockPos support = BlockPos.containing(feet.x, feet.y - 0.01D, feet.z);
        BlockState ground = level.getBlockState(support);
        var shape = ground.getCollisionShape(level, support, CollisionContext.of(player));
        if (hazard(ground) || !ground.getFluidState().isEmpty() || shape.isEmpty()
                || Math.abs(support.getY() + shape.max(Direction.Axis.Y) - feet.y) > 0.02D) return false;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
            if (hazard(level.getBlockState(pos))) return false;
        }
        return true;
    }

    static boolean clear(ServerLevel level, LivingEntity player, Vec3 feet) {
        var box = player.getBoundingBox().move(feet.subtract(player.position()));
        return level.getWorldBorder().isWithinBounds(box) && box.minY >= level.getMinBuildHeight()
                && box.maxY < level.getMaxBuildHeight() && level.noCollision(player, box)
                && !level.containsAnyLiquid(box);
    }

    static Optional<Vec3> exit(ServerLevel level, LivingEntity player, BlockPos core) {
        BlockPos mouth = core.above();
        for (int height = 0; height < 16 && isWell(level.getBlockState(mouth)); height++) mouth = mouth.above();
        Vec3 feet = Vec3.atBottomCenterOf(mouth);
        return clear(level, player, feet) && clear(level, player, feet.add(0, 1, 0))
                ? Optional.of(feet) : Optional.empty();
    }

    private static boolean hazard(BlockState state) {
        return isWell(state) || state.is(BlockTags.FIRE) || state.is(Blocks.CACTUS)
                || state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)
                || state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.WITHER_ROSE)
                || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.POINTED_DRIPSTONE);
    }

    static Optional<WeepingWellLinks.Endpoint> build(ServerLevel level, LivingEntity player,
                                                   BlockPos target, WeepingWellLinks links) {
        for (int[] offset : SITES) {
            int x = target.getX() + offset[0];
            int z = target.getZ() + offset[1];
            BlockPos center = new BlockPos(x, 0, z);
            if (!level.getWorldBorder().isWithinBounds(center.offset(-7, 0, -7))
                    || !level.getWorldBorder().isWithinBounds(center.offset(7, 0, 7))
                    || links.hasIntactWellNear(level, center, 20)) continue;
            level.getChunk(x >> 4, z >> 4);
            int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            while (surface > level.getMinBuildHeight() + 16
                    && level.getBlockState(new BlockPos(x, surface - 1, z)).is(BlockTags.LOGS)) surface--;
            // Native geometry extends 12 blocks below its mouth and at most 7 above it.
            int mouthY = Math.max(surface, level.getMinBuildHeight() + 13);
            BlockPos mouth = new BlockPos(x, mouthY, z);
            BlockPos min = mouth.offset(-7, -12, -7);
            BlockPos max = mouth.offset(7, 7, 7);
            if (max.getY() >= level.getMaxBuildHeight()) continue;
            boolean free = true;
            for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
                if (!natural(level.getBlockState(pos)) || level.getBlockEntity(pos) != null) {
                    LOGGER.debug("Well site {} blocked by {} at {}", center, level.getBlockState(pos), pos.immutable());
                    free = false;
                    break;
                }
            }
            if (!free) continue;
            var bounds = net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(min, max);
            // A tiny subclass exposes the supported protected constructor; the native piece owns all geometry.
            new NativeWell(mouth, bounds).postProcess(level, level.structureManager(),
                    level.getChunkSource().getGenerator(), level.random, bounds,
                    new net.minecraft.world.level.ChunkPos(mouth), mouth);
            BlockPos core = mouth.below(2);
            var landing = near(level, player, core.above(2), 8);
            if (landing.isPresent()) return Optional.of(new WeepingWellLinks.Endpoint(level.dimension(), core, landing.get()));
            LOGGER.debug("Well at {} has no safe rim for {}", core, player.getUUID());
        }
        return Optional.empty();
    }

    private static boolean natural(BlockState state) {
        // 1.20.1 的白名单里还有四种 Maledict 自己的地表装饰块；它们由本 realm 的 feature 大量生成，
        // 少了它们，压在装饰块上的井址一律判 blocked 并挪位（叠加缺失的 adopt 路径后更容易直接建不出来）。
        // BLIGHTED_SOIL 不再列：Malum 1.8.2 已删掉这个方块。
        return state.isAir() || state.canBeReplaced() || !state.getFluidState().isEmpty()
                || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)
                || state.is(org.brahypno.maledict.common.MaledictTags.BLIGHTED_ARID_GROUND)
                || state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(Blocks.GRAVEL)
                || state.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)
                || state.is(Blocks.CLAY) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.ICE)
                || state.is(Blocks.PACKED_ICE) || state.is(MalumBlocks.BLIGHTED_EARTH.get())
                || state.is(MaledictBlocks.WITHERED_LEAF_LITTER.get())
                || state.is(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get())
                || state.is(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get())
                || state.is(MaledictBlocks.WITHERLIGHT_MUSHROOM.get())
                || state.is(MalumBlocks.BLIGHTED_GROWTH.get())
                || state.is(MalumBlocks.CLINGING_BLIGHT.get()) || state.is(MalumBlocks.TAINTED_ROCK.get())
                || state.is(MalumBlocks.TWISTED_ROCK.get())
                || state.is(MalumBlocks.BLIGHTED_SOULWOOD.get());
    }

    private static final class NativeWell extends com.sammy.malum.common.worldgen.well.WeepingWellStructurePiece {
        NativeWell(BlockPos mouth, net.minecraft.world.level.levelgen.structure.BoundingBox bounds) {
            super(mouth, bounds);
        }
    }

    private WellPlacement() {
    }
}
