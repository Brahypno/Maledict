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

import java.util.ArrayList;
import java.util.List;

/** Read-only geometry and item checks shared by the staff and server. */
public record OfferingLayout(TotemBaseBlockEntity base, Direction poleFacing, Kind kind, List<? extends BlockEntity> poles) {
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

    public record Placement(Direction direction, BlockPos center, @Nullable OfferingPedestal table,
                            boolean accepted, @Nullable OfferingPedestal left, @Nullable OfferingPedestal right) {
        public BlockPos side(boolean useLeft) {
            return center.relative(useLeft ? direction.getCounterClockWise() : direction.getClockWise(), 2);
        }

        @Nullable
        public OfferingPedestal seal() {
            return hasSeal(left) == hasSeal(right) ? null : hasSeal(left) ? left : right;
        }
    }

    public record Scan(List<Placement> placements, List<Placement> matches) {
        @Nullable
        public Placement selected() {
            return matches.size() == 1 ? matches.get(0) : null;
        }
    }

    // Pole facing only validates the column. Never break ties by scan order or load chunks to find inputs.
    public Scan scan(Level level) {
        var placements = new ArrayList<Placement>(4);
        var matches = new ArrayList<Placement>(4);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos center = base.getBlockPos().relative(direction, 2);
            if (!level.hasChunkAt(center))
                return new Scan(List.of(), List.of());
            OfferingPedestal table = at(level, center);
            boolean accepted = table != null && accepts(level, table.stack());
            OfferingPedestal left = null, right = null;
            if (kind == Kind.ARM && table != null){
                BlockPos a = center.relative(direction.getCounterClockWise(), 2);
                BlockPos b = center.relative(direction.getClockWise(), 2);
                if (accepted && (!level.hasChunkAt(a) || !level.hasChunkAt(b)))
                    return new Scan(List.of(), List.of());
                left = at(level, a);
                right = at(level, b);
            }
            var placement = new Placement(direction, center, table, accepted, left, right);
            placements.add(placement);
            if (accepted && (kind != Kind.ARM || placement.seal() != null))
                matches.add(placement);
        }
        return new Scan(List.copyOf(placements), List.copyOf(matches));
    }

    @Nullable
    public static OfferingPedestal at(Level level, BlockPos pos) {
        return level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof OfferingPedestal table ? table : null;
    }

    public static boolean hasSeal(@Nullable OfferingPedestal table) {
        return table != null && table.stack().is(MaledictItems.SOULBINDING_SEAL.get());
    }

    public boolean accepts(Level level, ItemStack stack) {
        if (stack.isEmpty())
            return false;
        if (kind == Kind.INVOKE){
            InvocationDefinition definition = InvocationDefinition.find(level, stack);
            return definition != null && InvocationSpawns.supports(definition) && definition.soulwood() == base.isSoulwood;
        }
        if (stack.getCount() != 1 || !SoulbindingRitual.isSoulBindable(stack))
            return false;
        var state = SoulbindingData.state(stack);
        return kind == Kind.ARM ? state == SoulbindingData.State.EMPTY
                : state == SoulbindingData.State.ARMED || state == SoulbindingData.State.BOUND;
    }
}
