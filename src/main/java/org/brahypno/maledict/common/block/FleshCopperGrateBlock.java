package org.brahypno.maledict.common.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.MangroveRootsBlock;
import net.minecraft.world.level.block.state.BlockState;

// Reuse the full-cube waterlogging behavior, but cull adjoining grates along every axis.
public final class FleshCopperGrateBlock extends MangroveRootsBlock {
    public FleshCopperGrateBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction direction) {
        return adjacent.is(this);
    }
}
