package org.brahypno.maledict.common.realm.court;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.brahypno.maledict.registry.MaledictStructures;

import java.util.Optional;

public final class SunkenCourtStructure extends Structure {
    public static final ResourceKey<Structure> KEY = ResourceKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "sunken_court"));
    public static final Codec<SunkenCourtStructure> CODEC = simpleCodec(SunkenCourtStructure::new);

    public SunkenCourtStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        var generator = context.chunkGenerator();
        // Blighted climate bands ignore depth. Reject other biomes before sampling the terrain.
        var biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(generator.getSeaLevel()),
                QuartPos.fromBlock(z), context.randomState().sampler());
        if (!context.validBiome().test(biome)) return Optional.empty();
        int surface = height(context, x, z);
        if (surface <= generator.getSeaLevel()
                || surface - 12 < context.heightAccessor().getMinBuildHeight()
                || surface + 32 >= context.heightAccessor().getMaxBuildHeight()) return Optional.empty();

        for (int dx : new int[]{-32, 0, 32}) {
            for (int dz : new int[]{-40, 0, 40}) {
                if (dx == 0 && dz == 0) continue;
                int y = height(context, x + dx, z + dz);
                if (y <= generator.getSeaLevel() || Math.abs(y - surface) > 8) return Optional.empty();
            }
        }
        BlockPos center = new BlockPos(x, surface - 9, z);
        return Optional.of(new GenerationStub(center, pieces -> pieces.addPiece(new SunkenCourtPiece(center))));
    }

    private static int height(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG,
                context.heightAccessor(), context.randomState());
    }

    @Override public StructureType<?> type() {
        return MaledictStructures.SUNKEN_COURT.get();
    }
}
