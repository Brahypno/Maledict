package org.brahypno.maledict.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.brahypno.maledict.registry.MaledictEntities;

public final class FleshCopperBlock extends Block {
    public FleshCopperBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        if (side == Direction.UP && neighbor.is(Blocks.CARVED_PUMPKIN)) {
            level.scheduleTick(pos, this, 1);
        }
        return state;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        var pumpkin = level.getBlockState(pos.above());
        if (!pumpkin.is(Blocks.CARVED_PUMPKIN)) return;
        var golem = MaledictEntities.FLESH_COPPER_GOLEM.get().create(level);
        if (golem == null) return;
        golem.moveTo(pos, pumpkin.getValue(CarvedPumpkinBlock.FACING).toYRot(), 0);
        if (level.addFreshEntity(golem)) {
            level.removeBlock(pos.above(), false);
            level.removeBlock(pos, false);
        }
    }
}
