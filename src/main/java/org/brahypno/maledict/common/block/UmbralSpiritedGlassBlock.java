package org.brahypno.maledict.common.block;

import com.sammy.malum.common.block.SpiritedGlassBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockState;

public final class UmbralSpiritedGlassBlock extends SpiritedGlassBlock {
    public UmbralSpiritedGlassBlock(Properties properties) {
        super(properties);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        if (explosion.getDirectSourceEntity() instanceof WitherBoss || explosion.getDirectSourceEntity() instanceof WitherSkull) {
            return 3600000.0F;
        }
        return super.getExplosionResistance(state, level, pos, explosion);
    }
}
