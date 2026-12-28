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
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A static mineral. Only a nearby torch can charge it, never another crystal's light. */
public class CrystalFormBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
    public static final IntegerProperty CHARGE = IntegerProperty.create("charge", 0, 3);
    public static final EnumProperty<CrystalFire> FIRE = EnumProperty.create("fire", CrystalFire.class);
    private final VoxelShape shape;
    private final CrystalForm form;
    private final CrystalFire embedded;

    CrystalFormBlock(CrystalForm form, CrystalFire embedded) {
        super(Properties.copy(Blocks.AMETHYST_BLOCK).noOcclusion().dynamicShape()
                .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)
                .lightLevel(state -> embedded != null ? 14 : state.getValue(CHARGE) * 3));
        this.form = form;
        this.embedded = embedded;
        this.shape = form.shape();
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level,
                                  BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    static boolean water(BlockState state) {
        return state.is(Blocks.WATER) && state.getFluidState().isSource();
    }

    private static BlockState inPlace(Level level, BlockPos pos, BlockState next) {
        return next.setValue(WATERLOGGED, level.getFluidState(pos).isSourceOfType(Fluids.WATER));
    }

    static class Rechargeable extends CrystalFormBlock {
        Rechargeable(CrystalForm form) {
            super(form, null);
            registerDefaultState(defaultBlockState().setValue(CHARGE, 0).setValue(FIRE, CrystalFire.TORCH));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(CHARGE, FIRE);
        }
    }

    private interface WithPrototype extends EntityBlock {
        @Override
        default BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return new CrystalSpecimen(pos, state);
        }
    }

    static final class Specimen extends Rechargeable implements WithPrototype {
        Specimen() { super(CrystalForm.SPECIMEN); }
    }

    static final class SpecimenLamp extends CrystalFormBlock implements WithPrototype {
        SpecimenLamp(CrystalFire fire) { super(CrystalForm.SPECIMEN, fire); }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (form != CrystalForm.SPECIMEN || level.isClientSide) return;
        var source = CrystalPrototype.read(stack.getTag());
        var parts = CrystalSpecimen.positions(pos, source);
        CrystalSpecimen.assign(level, pos, source, pos, parts.size() > 1);
        for (var part : parts) {
            if (part.equals(pos)) continue;
            if ((!level.isEmptyBlock(part) && !water(level.getBlockState(part))) || !level.setBlockAndUpdate(part, inPlace(level, part, state))) {
                level.removeBlock(pos, false);
                return;
            }
            CrystalSpecimen.assign(level, part, source, pos, parts.size() > 1);
        }
        if (embedded == null) updateSource(state, level, pos);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && form == CrystalForm.SPECIMEN
                && !(next.getBlock() instanceof CrystalFormBlock other && other.form == form)
                && level.getBlockEntity(pos) instanceof CrystalSpecimen specimen) specimen.dismantle(level);
        super.onRemove(state, level, pos, next, moving);
    }

    private ItemStack copyPrototype(ItemStack stack, BlockEntity entity) {
        if (stack.is(asItem()) && entity instanceof CrystalSpecimen specimen && specimen.prototype() != null) {
            specimen.prototype().save(stack.getOrCreateTag());
        }
        return stack;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult hit, BlockGetter level, BlockPos pos, Player player) {
        return copyPrototype(new ItemStack(this), level.getBlockEntity(pos));
    }

    @Override
    public java.util.List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        var drops = super.getDrops(state, builder);
        var entity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        var result = new java.util.ArrayList<ItemStack>();
        for (var stack : drops) {
            copyPrototype(stack, entity);
            if (entity instanceof CrystalSpecimen specimen && stack.is(CrystalForm.HOLLOW.block().asItem())) {
                int count = specimen.parts().size();
                while (count > stack.getMaxStackSize()) {
                    result.add(stack.copyWithCount(stack.getMaxStackSize()));
                    count -= stack.getMaxStackSize();
                }
                stack.setCount(count);
            }
            result.add(stack);
        }
        return result;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = inPlace(context.getLevel(), context.getClickedPos(), defaultBlockState())
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
        if (form != CrystalForm.SPECIMEN) return state;
        var level = context.getLevel();
        var root = context.getClickedPos();
        var source = CrystalPrototype.read(context.getItemInHand().getTag());
        var parts = CrystalSpecimen.positions(root, source);
        if (parts.isEmpty()) return null;
        for (var part : parts) {
            if (part.equals(root)) continue;
            if (!level.isInWorldBounds(part) || !level.getWorldBorder().isWithinBounds(part)
                    || (!level.isEmptyBlock(part) && !water(level.getBlockState(part))) || !level.isUnobstructed(state, part, CollisionContext.empty())
                    || context.getPlayer() != null && !context.getPlayer().mayUseItemAt(part, context.getClickedFace(), context.getItemInHand())) return null;
        }
        return state;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (form == CrystalForm.SPECIMEN && level.getBlockEntity(pos) instanceof CrystalSpecimen specimen
                && specimen.prototype() != null) {
            var source = specimen.prototype();
            if (source.plant()) return Block.box(2, 0, 2, 14, 16, 14);
            var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(source.id()).orElse(null);
            if (type != null) {
                var delta = pos.subtract(specimen.root());
                double center = source.width() % 2 == 0 ? 1 : .5;
                double r = type.getWidth() / 2;
                return net.minecraft.world.phys.shapes.Shapes.box(
                        Math.max(0, center - r - delta.getX()), 0, Math.max(0, center - r - delta.getZ()),
                        Math.min(1, center + r - delta.getX()), Math.min(1, type.getHeight() - delta.getY()),
                        Math.min(1, center + r - delta.getZ()));
            }
        }
        return shape;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        var stack = player.getItemInHand(hand);
        CrystalFire insert = null;
        for (var fire : CrystalFire.values()) if (stack.is(fire.item)) insert = fire;
        boolean remove = embedded != null && stack.isEmpty() && player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND;
        if (!remove && insert == null) return InteractionResult.PASS;
        if (embedded != null && !remove) return InteractionResult.SUCCESS;
        if (!player.mayBuild()) return InteractionResult.FAIL;
        if (level.isClientSide) return InteractionResult.SUCCESS;

        var next = (remove ? form.block() : form.lamp(insert)).defaultBlockState().setValue(FACING, state.getValue(FACING));
        if (level.getBlockEntity(pos) instanceof CrystalSpecimen specimen) {
            var root = specimen.root();
            var parts = specimen.parts();
            for (var part : parts) {
                if (!player.mayUseItemAt(part, hit.getDirection(), stack) || !level.getBlockState(part).is(this)
                        || !(level.getBlockEntity(part) instanceof CrystalSpecimen other)
                        || !other.matches(root, specimen.prototype())) return InteractionResult.FAIL;
            }
            for (var part : parts) {
                level.setBlockAndUpdate(part, inPlace(level, part, next));
                CrystalSpecimen.assign(level, part, specimen.prototype(), root, parts.size() > 1);
            }
            if (remove) form.block().updateSource(next, level, root);
        } else if (!level.setBlockAndUpdate(pos, inPlace(level, pos, next))) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) {
            if (remove) player.getInventory().placeItemBackInInventory(new ItemStack(embedded.item));
            else stack.shrink(1);
        }
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.BLOCKS, 0.8F, remove ? 0.8F : 1.2F);
        return InteractionResult.CONSUME;
    }

    private void updateSource(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof CrystalSpecimen specimen) {
            pos = specimen.root();
            state = level.getBlockState(pos);
            if (!state.is(this)) return;
        }
        int charge = state.getValue(CHARGE);
        var fire = nearby(level, pos);
        if (fire != null && charge > 0 && state.getValue(FIRE) != fire) {
            illuminate(level, pos, state.setValue(FIRE, fire));
        }
        schedule(level, pos, charge, fire != null);
    }

    private java.util.List<BlockPos> parts(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CrystalSpecimen specimen ? specimen.parts() : java.util.List.of(pos);
    }

    private CrystalFire nearby(Level level, BlockPos pos) {
        CrystalFire best = null;
        for (var part : parts(level, pos)) {
            var fire = CrystalFire.nearby(level, part);
            if (fire != null && (best == null || fire.ordinal() < best.ordinal())) best = fire;
        }
        return best;
    }

    private void illuminate(Level level, BlockPos pos, BlockState state) {
        for (var part : parts(level, pos)) {
            if (!level.getBlockState(part).is(this)) continue;
            if (!part.equals(pos) && (!(level.getBlockEntity(part) instanceof CrystalSpecimen other)
                    || !other.root().equals(pos))) continue;
            level.setBlock(part, inPlace(level, part, state), Block.UPDATE_CLIENTS);
        }
    }

    private void schedule(Level level, BlockPos pos, int charge, boolean lit) {
        if (lit && charge < 3) level.scheduleTick(pos, this, 10);
        if (!lit && charge > 0) level.scheduleTick(pos, this, 20);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (embedded == null && !level.isClientSide && !oldState.is(this)) updateSource(state, level, pos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        if (embedded == null && !level.isClientSide) updateSource(state, level, pos);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (embedded != null) return;
        if (level.getBlockEntity(pos) instanceof CrystalSpecimen specimen && !pos.equals(specimen.root())) return;
        var fire = nearby(level, pos);
        int charge = state.getValue(CHARGE);
        if (charge == (fire != null ? 3 : 0)) return;
        int next = charge + (fire != null ? 1 : -1);
        var glow = next == 0 ? CrystalFire.TORCH : fire == null ? state.getValue(FIRE) : fire;
        illuminate(level, pos, state.setValue(CHARGE, next).setValue(FIRE, glow));
        schedule(level, pos, next, fire != null);
    }
}
