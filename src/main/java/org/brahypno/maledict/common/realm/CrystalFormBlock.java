package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/** A static mineral. Only a nearby torch can charge it, never another crystal's light. */
public final class CrystalFormBlock extends HorizontalDirectionalBlock {
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 3);
    private final VoxelShape shape;
    private final boolean torchlit;
    private final Supplier<CrystalFormBlock> counterpart;

    public CrystalFormBlock(VoxelShape shape, boolean torchlit, Supplier<CrystalFormBlock> counterpart) {
        super(Properties.copy(Blocks.AMETHYST_BLOCK).noOcclusion()
                .lightLevel(state -> torchlit ? 14 : state.getValue(CHARGE) * 3));
        this.torchlit = torchlit;
        this.counterpart = counterpart;
        this.shape = shape;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CHARGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CHARGE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        boolean remove = torchlit && stack.isEmpty() && player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND;
        if (!remove && !stack.is(Items.TORCH)) return InteractionResult.PASS;
        if (torchlit && !remove) return InteractionResult.SUCCESS;
        if (!player.mayBuild()) return InteractionResult.FAIL;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        var next = counterpart.get().defaultBlockState().setValue(FACING, state.getValue(FACING));
        if (!level.setBlockAndUpdate(pos, next)) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) {
            if (remove) player.getInventory().placeItemBackInInventory(new ItemStack(Items.TORCH));
            else stack.shrink(1);
        }
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.BLOCKS, 0.8F, remove ? 0.8F : 1.2F);
        return InteractionResult.CONSUME;
    }

    private static boolean hasTorch(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            var source = level.getBlockState(pos.relative(side));
            if (source.is(Blocks.TORCH) || source.is(Blocks.WALL_TORCH)
                    || source.is(Blocks.SOUL_TORCH) || source.is(Blocks.SOUL_WALL_TORCH)) return true;
        }
        return false;
    }

    private void schedule(Level level, BlockPos pos, int charge, boolean lit) {
        if (lit && charge < 3) level.scheduleTick(pos, this, 10);
        if (!lit && charge > 0) level.scheduleTick(pos, this, 20);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (!torchlit && !level.isClientSide && !oldState.is(this)) {
            schedule(level, pos, state.getValue(CHARGE), hasTorch(level, pos));
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (!torchlit && !level.isClientSide) schedule(level, pos, state.getValue(CHARGE), hasTorch(level, pos));
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (torchlit) return;
        boolean lit = hasTorch(level, pos);
        int charge = state.getValue(CHARGE);
        if (charge == (lit ? 3 : 0)) return;
        int next = charge + (lit ? 1 : -1);
        level.setBlock(pos, state.setValue(CHARGE, next), Block.UPDATE_CLIENTS);
        schedule(level, pos, next, lit);
    }
}
