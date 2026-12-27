package org.brahypno.maledict.common.ritual.offering;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.brahypno.maledict.registry.MaledictBlockEntities;
import org.jetbrains.annotations.Nullable;

public final class OfferingPedestal extends BlockEntity {
    private ItemStack contents = ItemStack.EMPTY;
    private BlockPos owner;
    private LazyOptional<IItemHandler> capability = LazyOptional.of(Access::new);

    public OfferingPedestal(BlockPos pos, BlockState state) {
        super(MaledictBlockEntities.OFFERING_PEDESTAL.get(), pos, state);
    }

    public ItemStack stack() {
        return contents.copy();
    }

    @Nullable
    public BlockPos owner() {
        return owner;
    }

    void reserve(@Nullable BlockPos base) {
        owner = base;
        sync();
    }

    void replace(ItemStack stack) {
        contents = stack.copy();
        setChanged();
        sync();
    }

    ItemStack takeAll() {
        ItemStack old = contents;
        contents = ItemStack.EMPTY;
        return old;
    }

    ItemStack insert(ItemStack stack, boolean simulate) {
        if (owner != null || isRemoved() || stack.isEmpty()
            || !contents.isEmpty() && !ItemHandlerHelper.canItemStacksStack(contents, stack))
            return stack;
        int amount = Math.min(stack.getCount(), Math.min(64, stack.getMaxStackSize()) - contents.getCount());
        if (amount <= 0)
            return stack;
        if (!simulate)
            replace(stack.copyWithCount(contents.getCount() + amount));
        return stack.copyWithCount(stack.getCount() - amount);
    }

    // A cached capability must also observe locks acquired after it was queried.
    private final class Access implements IItemHandler {
        private void check(int slot) {
            if (slot != 0)
                throw new IndexOutOfBoundsException(slot);
        }

        @Override public int getSlots() { return 1; }
        @Override public int getSlotLimit(int slot) { check(slot); return 64; }
        @Override public ItemStack getStackInSlot(int slot) { check(slot); return stack(); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { check(slot); return true; }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            check(slot);
            return insert(stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            check(slot);
            if (owner != null || isRemoved() || amount <= 0 || contents.isEmpty())
                return ItemStack.EMPTY;
            ItemStack rest = stack();
            ItemStack result = rest.split(amount);
            if (!simulate)
                replace(rest);
            return result;
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> type, @Nullable Direction side) {
        return type == ForgeCapabilities.ITEM_HANDLER ? capability.cast() : super.getCapability(type, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        capability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        capability = LazyOptional.of(Access::new);
    }

    private void sync() {
        if (level != null && !level.isClientSide && !isRemoved() && level.hasChunkAt(worldPosition))
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!contents.isEmpty())
            tag.put("Offering", contents.save(new CompoundTag()));
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        contents = ItemStack.of(tag.getCompound("Offering"));
        if (level == null || level.isClientSide)
            owner = tag.contains("Owner") ? BlockPos.of(tag.getLong("Owner")) : null;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = saveWithoutMetadata();
        // An empty update tag is omitted by vanilla, leaving the last offering and lock on the client.
        if (contents.isEmpty())
            tag.put("Offering", ItemStack.EMPTY.save(new CompoundTag()));
        // A client gets the live reservation. A save file only gets the actual inventory.
        if (owner != null)
            tag.putLong("Owner", owner.asLong());
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public AABB getRenderBoundingBox() {
        AABB bounds = new AABB(worldPosition).expandTowards(0, 1, 0);
        return owner == null ? bounds : bounds.minmax(new AABB(owner)).expandTowards(0, 1, 0).inflate(.2);
    }
}
