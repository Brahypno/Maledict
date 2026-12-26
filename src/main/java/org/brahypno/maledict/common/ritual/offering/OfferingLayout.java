package org.brahypno.maledict.common.ritual.offering;

import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.brahypno.maledict.common.ritual.invocation.InvocationDefinition;
import org.brahypno.maledict.common.ritual.invocation.InvocationRite;
import org.brahypno.maledict.common.ritual.invocation.InvocationSpawns;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingData;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingRite;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingRitual;
import org.brahypno.maledict.registry.MaledictItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Read-only geometry and item checks shared by the staff and server. */
public record OfferingLayout(TotemBaseBlockEntity base, Direction front, Kind kind, List<? extends BlockEntity> poles) {
    public enum Kind { INVOKE, ARM, RELEASE }

    @Nullable
    public static OfferingLayout inspect(Level level, TotemBaseBlockEntity base) {
        var invocation = InvocationRite.inspect(level, base);
        if (invocation != null)
            return new OfferingLayout(base, invocation.direction(), Kind.INVOKE, invocation.poles());
        if (!SoulbindingRite.matches(level, base))
            return null;
        BlockPos pos = base.getBlockPos();
        Direction front = level.getBlockState(pos.above()).getValue(BlockStateProperties.HORIZONTAL_FACING);
        return new OfferingLayout(base, front, base.isSoulwood ? Kind.ARM : Kind.RELEASE,
                List.of(level.getBlockEntity(pos.above()), level.getBlockEntity(pos.above(2)), level.getBlockEntity(pos.above(3))));
    }

    public BlockPos center() {
        return base.getBlockPos().relative(front, 2);
    }

    public BlockPos side(boolean left) {
        return center().relative(left ? front.getCounterClockWise() : front.getClockWise(), 2);
    }

    @Nullable
    public static OfferingPedestal at(Level level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof OfferingPedestal table ? table : null;
    }

    public static boolean hasSeal(@Nullable OfferingPedestal table) {
        return table != null && table.stack().is(MaledictItems.SOULBINDING_SEAL.get());
    }

    @Nullable
    public String problem(Level level, ItemStack stack) {
        if (stack.isEmpty())
            return "offering.empty";
        if (kind == Kind.INVOKE){
            InvocationDefinition definition = InvocationDefinition.find(level, stack);
            if (definition == null || !InvocationSpawns.supports(definition))
                return "invocation.invalid";
            if (definition.soulwood() != base.isSoulwood)
                return definition.soulwood() ? "invocation.soulwood" : "invocation.runewood";
            return null;
        }
        if (stack.getCount() != 1 || !SoulbindingRitual.isSoulBindable(stack))
            return "offering.tool";
        var state = SoulbindingData.state(stack);
        if (kind == Kind.ARM)
            return state == SoulbindingData.State.EMPTY ? null : "soulbinding.already_armed";
        return state == SoulbindingData.State.ARMED || state == SoulbindingData.State.BOUND ? null : "offering.release";
    }
}
