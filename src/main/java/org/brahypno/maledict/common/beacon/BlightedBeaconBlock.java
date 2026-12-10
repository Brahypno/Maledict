package org.brahypno.maledict.common.beacon;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.brahypno.maledict.registry.MaledictBlockEntities;

public final class BlightedBeaconBlock extends BaseEntityBlock {
    public static final MapCodec<BlightedBeaconBlock> CODEC = simpleCodec(BlightedBeaconBlock::new);

    public BlightedBeaconBlock() { this(Properties.ofFullCopy(Blocks.BEACON).lightLevel(state -> 5)); }

    private BlightedBeaconBlock(Properties properties) { super(properties); }

    @Override protected MapCodec<BlightedBeaconBlock> codec() { return CODEC; }
    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new BlightedBeacon(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, MaledictBlockEntities.BLIGHTED_BEACON.get(), BlightedBeacon::tick);
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof BlightedBeacon beacon)
            server.openMenu(new SimpleMenuProvider((id, inv, owner) -> new BeaconMenu(id, inv, beacon), getName()));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
