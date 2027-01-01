package org.brahypno.maledict.common.realm.well;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictStructures;

public final class FrozenWellPiece extends StructurePiece {
    public static final ResourceLocation LOOT = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "chests/frozen_well");
    public static final int DEPTH = 18;

    public FrozenWellPiece(BlockPos center) {
        super(MaledictStructures.FROZEN_WELL_PIECE.get(), 0, new BoundingBox(
                center.getX()-4, center.getY()-DEPTH-3, center.getZ()-7,
                center.getX()+7, center.getY()+6, center.getZ()+7));
    }

    public FrozenWellPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(MaledictStructures.FROZEN_WELL_PIECE.get(), tag);
    }

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {}

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                            RandomSource random, BoundingBox clip, ChunkPos chunk, BlockPos pivot) {
        // The entire footprint fits in the start chunk. Seal both rooms before placing the liquid.
        BlockPos top = new BlockPos(boundingBox.minX()+4, boundingBox.maxY()-6, boundingBox.minZ()+7);
        if (!clip.isInside(top)) return;
        BlockPos base = top.below(DEPTH);
        chamber(level, base, random);
        hut(level, top);
        for (int y = 4; y < DEPTH-1; y++) {
            fill(level, base, -1,y,-1, 1,y,1, y % 4 == 0
                    ? BlockRegistry.STRIPPED_SOULWOOD_LOG.get() : BlockRegistry.TWISTED_ROCK_BRICKS.get());
        }
        for (int y = 0; y < DEPTH-1; y++) {
            level.setBlock(base.above(y), Blocks.LADDER.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 2);
        }
        level.setBlock(top.below(), BlockRegistry.SOLID_SOULWOOD_TRAPDOOR.get().defaultBlockState()
                .setValue(BlockStateProperties.HALF, Half.TOP)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 2);
        level.setBlock(top, Blocks.LIGHT_GRAY_CARPET.defaultBlockState(), 2);
        for (int x : new int[]{-1, 1}) {
            level.setBlock(top.offset(x,-1,0), MaledictBlocks.CUT_FLESH_COPPER.get().defaultBlockState(), 2);
        }
    }

    private static void hut(WorldGenLevel level, BlockPos top) {
        int[] radius = {20, 20, 17, 13, 8, 2};
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                int r = x*x + z*z;
                if (r > radius[0]) continue;
                fill(level, top, x,-3,z, x,-1,z, Blocks.SNOW_BLOCK);
                if (r <= 10) level.setBlock(top.offset(x,-1,z), BlockRegistry.SOULWOOD_PLANKS.get().defaultBlockState(), 2);
                for (int y = 0; y < radius.length; y++) {
                    boolean shell = r <= radius[y] && r > (y < 2 ? 10 : y == 2 ? 8 : y == 3 ? 4 : -1);
                    level.setBlock(top.offset(x,y,z), (shell ? Blocks.SNOW_BLOCK : Blocks.AIR).defaultBlockState(), 2);
                }
            }
        }
        fill(level, top, -1,-3,4, 1,2,6, Blocks.SNOW_BLOCK);
        fill(level, top, 0,0,3, 0,1,7, Blocks.AIR);
        fill(level, top, -1,3,5, 1,4,6, Blocks.AIR);
        fill(level, top, 0,-1,3, 0,-1,6, BlockRegistry.SOULWOOD_PLANKS.get());
        for (int x : new int[]{-4, 4}) fill(level, top, x,1,-1, x,1,1, Blocks.PACKED_ICE);
        fill(level, top, -2,0,-1, -2,0,1, BlockRegistry.SOULWOOD_PLANKS_SLAB.get());
        fill(level, top, -1,0,-2, 1,0,-2, BlockRegistry.SOULWOOD_PLANKS.get());
        level.setBlock(top.offset(0,1,-2), Blocks.LANTERN.defaultBlockState(), 2);
        level.setBlock(top.offset(2,0,0), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        fill(level, top, 0,0,1, 0,0,2, Blocks.GRAY_CARPET);
    }

    private static void chamber(WorldGenLevel level, BlockPos base, RandomSource random) {
        fill(level, base, -4,-3,-7, 4,5,3, BlockRegistry.TWISTED_ROCK_BRICKS.get());
        fill(level, base, 3,-1,-3, 7,3,2, BlockRegistry.TWISTED_ROCK_BRICKS.get());
        fill(level, base, -3,0,-6, 3,3,2, Blocks.AIR);
        fill(level, base, 4,0,-1, 4,1,0, Blocks.AIR);
        fill(level, base, 5,0,-2, 6,2,1, Blocks.AIR);
        fill(level, base, -1,0,-1, 1,3,-1, BlockRegistry.TWISTED_ROCK_BRICKS.get());
        var beam = BlockRegistry.SOULWOOD_BEAM.get().defaultBlockState()
                .setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        for (int z : new int[]{-5, -2, 1}) {
            for (int x : new int[]{-3, 3}) fill(level, base, x,0,z, x,3,z, BlockRegistry.SOULWOOD_LOG.get());
            for (int x = -3; x <= 3; x++) level.setBlock(base.offset(x,3,z), beam, 2);
        }
        fill(level, base, -2,0,-6, 2,2,-6, Blocks.BLUE_ICE);
        fill(level, base, -2,-1,-5, 2,-1,-3, BlockRegistry.POLISHED_TWISTED_ROCK.get());
        fill(level, base, -1,-1,-3, 1,-1,-3, MaledictBlocks.FLESH_COPPER_GRATE.get());
        fill(level, base, -1,-1,-4, 1,-1,-4, Blocks.PACKED_ICE);
        // Protochunks skip onPlace, so start the same vapor ticks as a natural pool.
        var mercury = MaledictBlocks.MERCURIAL_REMNANT.get();
        for (int x = -1; x <= 1; x++) {
            var pos = base.offset(x,-2,-4);
            level.setBlock(pos, mercury.defaultBlockState(), 2);
            level.scheduleTick(pos, mercury, 20);
        }
        for (int x : new int[]{-2, 2}) {
            fill(level, base, x,0,-6, x,2,-6, MaledictBlocks.FLESH_COPPER_PILLAR.get());
            level.setBlock(base.offset(x,2,-5), Blocks.SOUL_LANTERN.defaultBlockState()
                    .setValue(BlockStateProperties.HANGING, true), 2);
        }
        level.setBlock(base.offset(5,0,1), Blocks.LANTERN.defaultBlockState(), 2);
        var chest = base.offset(6,0,-2);
        level.setBlock(chest, Blocks.CHEST.defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH), 2);
        RandomizableContainerBlockEntity.setLootTable(level, random, chest, LOOT);
    }

    private static void fill(WorldGenLevel level, BlockPos origin, int x, int y, int z,
                             int endX, int endY, int endZ, Block block) {
        for (var pos : BlockPos.betweenClosed(origin.offset(x,y,z), origin.offset(endX,endY,endZ))) {
            level.setBlock(pos, block.defaultBlockState(), 2);
        }
    }
}
