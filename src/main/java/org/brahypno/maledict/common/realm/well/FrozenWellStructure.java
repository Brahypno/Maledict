package org.brahypno.maledict.common.realm.well;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.brahypno.maledict.registry.MaledictStructures;

import java.util.Optional;

public final class FrozenWellStructure extends Structure {
    public static final Codec<FrozenWellStructure> CODEC = simpleCodec(FrozenWellStructure::new);

    public FrozenWellStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int sea = context.chunkGenerator().getSeaLevel();
        var biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(sea),
                QuartPos.fromBlock(z), context.randomState().sampler());
        if (!context.validBiome().test(biome)) return Optional.empty();
        int y = height(context, x, z);
        if (y <= sea || y - FrozenWellPiece.DEPTH - 3 < context.heightAccessor().getMinBuildHeight()
                || y + 6 >= context.heightAccessor().getMaxBuildHeight()) return Optional.empty();
        for (int dx : new int[]{-4, 0, 4}) {
            for (int dz : new int[]{-4, 0, 4, 7}) {
                int ground = height(context, x + dx, z + dz);
                if (ground <= sea || Math.abs(y - ground) > (dz == 7 ? 1 : 2)) return Optional.empty();
            }
        }
        BlockPos center = new BlockPos(x, y, z);
        return Optional.of(new GenerationStub(center, pieces -> pieces.addPiece(new FrozenWellPiece(center))));
    }

    private static int height(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return MaledictStructures.FROZEN_WELL.get();
    }
}
