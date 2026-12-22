package org.brahypno.maledict.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// Vanilla accumulation checks Blocks.SNOW by identity and exposes no hook for legacy snow layers.
@Mixin(ServerLevel.class)
abstract class BlightedPrecipitationMixin {
    @Redirect(method = "tickPrecipitation", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/Biome;shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean maledict$shouldPlaceSnow(Biome biome, LevelReader level, BlockPos pos) {
        if (!BlightedRealm.is((ServerLevel) (Object) this)) return biome.shouldSnow(level, pos);
        if (!level.getBiome(pos).is(BlightedRealm.SNOWFIELDS)) return false;

        // Worlds created with the original snowfields may already have custom snow layers.
        var state = level.getBlockState(pos);
        if (!state.is(MaledictBlocks.BLIGHTED_SNOW.get())) return biome.shouldSnow(level, pos);
        return !level.isOutsideBuildHeight(pos) && biome.coldEnoughToSnow(pos)
                && level.getBrightness(LightLayer.BLOCK, pos) < 10 && state.canSurvive(level, pos);
    }

    @Redirect(method = "tickPrecipitation", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean maledict$isSnowLayer(BlockState state, Block vanillaSnow) {
        return state.is(vanillaSnow)
                || BlightedRealm.is((ServerLevel) (Object) this) && state.is(MaledictBlocks.BLIGHTED_SNOW.get());
    }
}
