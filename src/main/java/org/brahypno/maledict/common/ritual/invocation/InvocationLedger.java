package org.brahypno.maledict.common.ritual.invocation;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/** Only refunds items already paid in saves from before offering pedestals existed. */
public final class InvocationLedger extends SavedData {
    private final Map<BlockPos, ItemStack> entries = new HashMap<>();

    public static InvocationLedger get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(InvocationLedger::load, InvocationLedger::new,
                                                      "maledict_invocations");
    }

    void refundLoaded(ServerLevel level) {
        if (!entries.isEmpty()){
            for (var pair : new ArrayList<>(entries.entrySet())) {
                if (level.hasChunkAt(pair.getKey()))
                    dropRefund(level, pair.getKey(), pair.getValue());
            }
        }
    }

    private void dropRefund(ServerLevel level, BlockPos pos, ItemStack paid) {
        for (int radius = 0; radius <= 2; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius)
                        continue;
                    for (int dy : new int[]{1, 0, 2}) {
                        BlockPos candidate = pos.offset(dx, dy, dz);
                        if (!level.hasChunkAt(candidate) || !level.isInWorldBounds(candidate)
                            || !level.getWorldBorder().isWithinBounds(candidate))
                            continue;
                        ItemEntity drop = new ItemEntity(level, candidate.getX() + .5D, candidate.getY() + .25D,
                                                         candidate.getZ() + .5D, paid.copy());
                        if (!level.noCollision(drop, drop.getBoundingBox()))
                            continue;
                        drop.setDefaultPickUpDelay();
                        if (level.addFreshEntity(drop)){
                            entries.remove(pos);
                            setDirty();
                        }
                        return; // A cancelled join stays pending, rather than trying to bypass its listener.
                    }
                }
            }
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        entries.forEach((pos, entry) -> {
            CompoundTag value = new CompoundTag();
            value.putLong("Base", pos.asLong());
            value.put("Paid", entry.save(new CompoundTag()));
            list.add(value);
        });
        tag.put("Pending", list);
        return tag;
    }

    public static InvocationLedger load(CompoundTag tag) {
        InvocationLedger ledger = new InvocationLedger();
        for (Tag element : tag.getList("Pending", Tag.TAG_COMPOUND)) {
            CompoundTag value = (CompoundTag) element;
            ItemStack paid = ItemStack.of(value.getCompound("Paid"));
            if (!paid.isEmpty())
                ledger.entries.put(BlockPos.of(value.getLong("Base")), paid);
        }
        return ledger; // Restarted summons become refunds; they never resume a partially assembled rite.
    }
}
