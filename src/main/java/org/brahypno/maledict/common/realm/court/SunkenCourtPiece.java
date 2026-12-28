package org.brahypno.maledict.common.realm.court;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictStructures;

public final class SunkenCourtPiece extends StructurePiece {
    public SunkenCourtPiece(BlockPos floor) {
        super(MaledictStructures.COURT_PIECE.get(), 0, new BoundingBox(
                floor.getX()-50, floor.getY()-12, floor.getZ()-58,
                floor.getX()+50, floor.getY()+40, floor.getZ()+58));
    }

    public SunkenCourtPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(MaledictStructures.COURT_PIECE.get(), tag);
    }

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {}

    public BlockPos floor() {
        return new BlockPos(boundingBox.minX()+50, boundingBox.minY()+12, boundingBox.minZ()+58);
    }

    @Override public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                                      RandomSource random, BoundingBox clip, ChunkPos chunk, BlockPos pivot) {
        var center = floor();
        var cursor = new BlockPos.MutableBlockPos();
        for (int wx = Math.max(clip.minX(), boundingBox.minX()); wx <= Math.min(clip.maxX(), boundingBox.maxX()); wx++) {
            for (int wz = Math.max(clip.minZ(), boundingBox.minZ()); wz <= Math.min(clip.maxZ(), boundingBox.maxZ()); wz++) {
                int x = wx - center.getX(), z = wz - center.getZ();
                int high = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, wx, wz) - center.getY();
                if (Math.abs(x) > 32 || Math.abs(z) > 40) {
                    blend(level, center, x, z, high, random);
                    continue;
                }
                // Seal caves below the exposed edge and remove salt pillars above the open court.
                for (int y = Math.max(-12, Math.min(-2, high)); y <= Math.min(40, Math.max(25, high-1)); y++) {
                    var state = y < -2 ? MaledictBlocks.BLIGHTED_SANDSTONE.get().defaultBlockState()
                            : y > 25 ? Blocks.AIR.defaultBlockState() : CourtPlan.INSTANCE.at(x,y,z);
                    cursor.set(wx, center.getY()+y, wz);
                    if (level.getBlockState(cursor) != state) level.setBlock(cursor, state, 2);
                }
            }
        }
        for (var cache : CourtCache.values()) {
            BlockPos pos = cache.position(center);
            if (clip.isInside(pos)) RandomizableContainerBlockEntity.setLootTable(level, random, pos, cache.loot);
        }
        CourtSpawns.placeGuards(level, center, clip);
    }

    private static void blend(WorldGenLevel level, BlockPos center, int x, int z, int high, RandomSource random) {
        double distance = Math.hypot(Math.max(0, Math.abs(x)-32), Math.max(0, Math.abs(z)-40));
        double reach = 13 + 3*Math.sin(x*.31+z*.17) + 2*Math.cos(z*.42);
        if (distance >= reach || high > 15 || high < -12) return;
        double weight = 1 - distance/reach;
        int lip = z > 22 ? 9 : 11;
        int surface = high + (int)Math.round((lip-high)*weight + weight*Math.sin(x*.53-z*.28));
        if (z > 40 && Math.abs(x) <= 8) {
            for (int y = surface; y < high; y++)
                level.setBlock(center.offset(x,y,z), Blocks.AIR.defaultBlockState(), 2);
        }
        for (int y = high; y < surface; y++) {
            var material = y == surface-1 && (distance < reach*.6 || random.nextBoolean())
                    ? MaledictBlocks.PALE_SALT_CRUST : MaledictBlocks.BLIGHTED_SANDSTONE;
            level.setBlock(center.offset(x,y,z), material.get().defaultBlockState(), 2);
        }
    }
}
