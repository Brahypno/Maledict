package org.brahypno.maledict.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.server.level.ServerLevel;
import org.brahypno.maledict.registry.MaledictBlocks;

public final class AmalgamBlock extends Block {
    public static final int CAPACITY = 256;
    public static final IntegerProperty MATERIAL = IntegerProperty.create("material", 0, CAPACITY - 1);

    public AmalgamBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(MATERIAL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MATERIAL);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level instanceof ServerLevel && entity instanceof LivingEntity living) {
            var poison = living.getEffect(MobEffects.POISON);
            if (poison == null || poison.getDuration() <= 80) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (level instanceof ServerLevel server && !old.is(this)) {
            Amalgamation.changed(server, pos);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (level instanceof ServerLevel server && !next.is(this)) Amalgamation.changed(server, pos);
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (level instanceof ServerLevel server && pos.distManhattan(from) == 1) {
            Amalgamation.changed(server, from);
        }
    }

    public static ItemStack stack(int id, int count) {
        ItemStack result = new ItemStack(MaledictBlocks.AMALGAM.get(), count);
        result.set(net.minecraft.core.component.DataComponents.BLOCK_STATE, net.minecraft.world.item.component.BlockItemStateProperties.EMPTY.with(MATERIAL, id));
        return result;
    }

    public static int material(ItemStack stack) {
        var tag = stack.get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
        return tag == null ? 0 : java.util.Objects.requireNonNullElse(tag.get(MATERIAL), 0);
    }

    @Override
    public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
        return stack(state.getValue(MATERIAL), 1);
    }

    public static final class Item extends BlockItem {
        public Item(Block block, Properties properties) {
            super(block, properties);
        }

        @Override
        public Component getName(ItemStack stack) {
            String metal = AmalgamPalette.name(material(stack));
            if (metal.isEmpty()) return super.getName(stack);
            String fallback = metal.replace('_', ' ');
            fallback = Character.toUpperCase(fallback.charAt(0)) + fallback.substring(1);
            return Component.translatableWithFallback("block.maledict.amalgam." + metal,
                    fallback + " " + Component.translatable("block.maledict.amalgam").getString());
        }
    }
}
