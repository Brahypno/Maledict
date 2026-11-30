package org.brahypno.maledict.common.realm;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.material.Fluids;

public final class StrangeCrystalSpikeBlock extends PointedDripstoneBlock {
    public static final MapCodec<PointedDripstoneBlock> CODEC = simpleCodec(StrangeCrystalSpikeBlock::new);

    public StrangeCrystalSpikeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<PointedDripstoneBlock> codec() {
        return CODEC;
    }

    // Vanilla's private placement and chain helpers recognize only minecraft:pointed_dripstone.
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        Direction tip = context.getNearestLookingVerticalDirection().getOpposite();
        if (!hasSupport(level, pos, tip)) tip = tip.getOpposite();
        if (!hasSupport(level, pos, tip)) return null;
        return defaultBlockState().setValue(TIP_DIRECTION, tip)
                .setValue(THICKNESS, thickness(level, pos, tip, !context.isSecondaryUseActive()))
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return hasSupport(level, pos, state.getValue(TIP_DIRECTION));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction neighbor, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        if (neighbor.getAxis().isHorizontal()) return state;
        Direction tip = state.getValue(TIP_DIRECTION);
        if (!hasSupport(level, pos, tip)) {
            level.scheduleTick(pos, this, tip == Direction.DOWN ? 2 : 1);
            return state;
        }
        return state.setValue(THICKNESS, thickness(level, pos, tip, state.getValue(THICKNESS) == DripstoneThickness.TIP_MERGE));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction tip = state.getValue(TIP_DIRECTION);
        if (hasSupport(level, pos, tip)) return;
        if (tip == Direction.UP) {
            level.destroyBlock(pos, true);
            return;
        }
        BlockPos cursor = pos;
        while (points(level.getBlockState(cursor), Direction.DOWN)) {
            var segment = level.getBlockState(cursor);
            var falling = FallingBlockEntity.fall(level, cursor, segment);
            var thickness = segment.getValue(THICKNESS);
            if (thickness == DripstoneThickness.TIP || thickness == DripstoneThickness.TIP_MERGE) {
                falling.setHurtsEntities(Math.max(1 + pos.getY() - cursor.getY(), 6), 40);
                break;
            }
            cursor = cursor.below();
        }
    }

    private boolean hasSupport(LevelReader level, BlockPos pos, Direction tip) {
        var support = pos.relative(tip.getOpposite());
        var state = level.getBlockState(support);
        return state.isFaceSturdy(level, support, tip) || points(state, tip);
    }

    private boolean points(BlockState state, Direction tip) {
        return state.is(this) && state.getValue(TIP_DIRECTION) == tip;
    }

    private DripstoneThickness thickness(LevelReader level, BlockPos pos, Direction tip, boolean merge) {
        var next = level.getBlockState(pos.relative(tip));
        if (points(next, tip.getOpposite()) && (merge || next.getValue(THICKNESS) == DripstoneThickness.TIP_MERGE)) {
            return DripstoneThickness.TIP_MERGE;
        }
        if (!points(next, tip)) return DripstoneThickness.TIP;
        var nextThickness = next.getValue(THICKNESS);
        if (nextThickness == DripstoneThickness.TIP || nextThickness == DripstoneThickness.TIP_MERGE) {
            return DripstoneThickness.FRUSTUM;
        }
        return points(level.getBlockState(pos.relative(tip.getOpposite())), tip)
                ? DripstoneThickness.MIDDLE : DripstoneThickness.BASE;
    }
}
