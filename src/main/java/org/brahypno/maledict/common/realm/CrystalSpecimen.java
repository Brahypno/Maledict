package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.brahypno.maledict.registry.MaledictBlockEntities;

import javax.annotation.Nullable;

/** Non-ticking identity for automatic forms. Charge and facing stay in the block state. */
public final class CrystalSpecimen extends BlockEntity {
    public static final ModelProperty<CrystalPrototype> MODEL = new ModelProperty<>();
    public static final ModelProperty<Boolean> PART = new ModelProperty<>();
    private CrystalPrototype prototype;
    private BlockPos offset = BlockPos.ZERO;
    private boolean linked;
    private boolean removing;

    public BlockPos root() {
        return worldPosition.subtract(offset);
    }

    static java.util.List<BlockPos> positions(BlockPos root, CrystalPrototype prototype) {
        if (prototype == null || prototype.form() != CrystalForm.SPECIMEN) return java.util.List.of(root);
        int w = prototype.width(), h = prototype.height();
        // Reject pathological registry dimensions before allocating a placement plan.
        if (w > 16 || h > 64) return java.util.List.of();
        int low = -(w - 1) / 2;
        return BlockPos.betweenClosedStream(root.offset(low, 0, low), root.offset(w / 2, h - 1, w / 2))
                .map(BlockPos::immutable).toList();
    }

    java.util.List<BlockPos> parts() {
        return linked ? positions(root(), prototype) : java.util.List.of(worldPosition);
    }

    boolean matches(BlockPos origin, CrystalPrototype source) {
        return root().equals(origin) && source != null && source.equals(prototype);
    }

    void dismantle(net.minecraft.world.level.Level world) {
        if (!linked || removing) return;
        removing = true;
        for (var p : parts()) {
            if (!p.equals(worldPosition) && world.getBlockEntity(p) instanceof CrystalSpecimen other
                    && other.matches(root(), prototype)) {
                other.removing = true;
                world.removeBlock(p, false);
            }
        }
    }

    public CrystalSpecimen(BlockPos pos, BlockState state) {
        super(MaledictBlockEntities.CRYSTAL_SPECIMEN.get(), pos, state);
    }

    @Nullable
    public CrystalPrototype prototype() {
        return prototype;
    }

    public static void set(LevelAccessor level, BlockPos pos, @Nullable CrystalPrototype prototype) {
        assign(level, pos, prototype, pos, false);
    }

    static void assign(LevelAccessor level, BlockPos pos, CrystalPrototype prototype, BlockPos root, boolean linked) {
        if (prototype == null || prototype.form() != CrystalForm.SPECIMEN) return;
        if (level.getBlockEntity(pos) instanceof CrystalSpecimen specimen) {
            specimen.prototype = prototype;
            specimen.offset = pos.subtract(root);
            specimen.linked = linked;
            specimen.removing = false;
            specimen.setChanged();
            if (level instanceof net.minecraft.world.level.Level world) {
                var state = level.getBlockState(pos);
                world.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (prototype != null) prototype.save(tag);
        if (linked) tag.putLong("CrystalOffset", offset.asLong());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        prototype = CrystalPrototype.read(tag);
        linked = prototype != null && tag.contains("CrystalOffset");
        offset = linked ? BlockPos.of(tag.getLong("CrystalOffset")) : BlockPos.ZERO;
        if (linked && !parts().contains(worldPosition)) {
            linked = false;
            offset = BlockPos.ZERO;
        }
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public ModelData getModelData() {
        if (!offset.equals(BlockPos.ZERO)) return ModelData.builder().with(PART, true).build();
        return prototype == null ? ModelData.EMPTY : ModelData.builder().with(MODEL, prototype).build();
    }
}
