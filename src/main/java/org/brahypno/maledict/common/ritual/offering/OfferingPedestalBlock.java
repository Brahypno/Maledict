package org.brahypno.maledict.common.ritual.offering;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class OfferingPedestalBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 2, 15), Block.box(3, 2, 3, 13, 3, 13),
            Block.box(4, 3, 4, 12, 11, 12), Block.box(3, 11, 3, 13, 12, 13),
            Block.box(2, 12, 2, 14, 13.5, 14), Block.box(1, 13.5, 1, 15, 15, 15));

    public OfferingPedestalBlock() {
        super(Properties.copy(Blocks.STONE_BRICKS).noOcclusion().pushReaction(PushReaction.BLOCK));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public OfferingPedestal newBlockEntity(BlockPos pos, BlockState state) {
        return new OfferingPedestal(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && !player.isSpectator() && level.getBlockEntity(pos) instanceof OfferingPedestal table){
            if (table.owner() != null){
                player.displayClientMessage(Component.translatable("message.maledict.offering.busy",
                        table.owner().toShortString()), true);
            }else{
                ItemStack held = player.getItemInHand(hand);
                if (held.isEmpty()){
                    ItemStack stack = table.stack();
                    if (!stack.isEmpty()){
                        player.getInventory().add(stack);
                        table.replace(stack);
                    }
                }else{
                    ItemStack rest = table.insert(held, false);
                    if (rest.getCount() == held.getCount()){
                        player.displayClientMessage(Component.translatable("message.maledict.offering.full"), true);
                    }else{
                        player.setItemInHand(hand, rest);
                    }
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && !level.isClientSide && level.getBlockEntity(pos) instanceof OfferingPedestal table){
            Containers.dropItemStack(level, pos.getX() + .5, pos.getY() + .9, pos.getZ() + .5, table.takeAll());
        }
        super.onRemove(state, level, pos, next, moved);
    }
}
