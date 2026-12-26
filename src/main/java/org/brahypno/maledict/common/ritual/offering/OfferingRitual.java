package org.brahypno.maledict.common.ritual.offering;

import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.ritual.invocation.InvocationDefinition;
import org.brahypno.maledict.common.ritual.invocation.InvocationLedger;
import org.brahypno.maledict.common.ritual.invocation.InvocationSpawns;
import org.brahypno.maledict.common.ritual.soulbinding.Soulbinding;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingData;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static org.brahypno.maledict.common.ritual.offering.OfferingLayout.Kind;

/** One transient reservation per assembling base. Only the legacy hand path prepays a sigil. */
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class OfferingRitual {
    private static final Map<ServerLevel, Map<BlockPos, OfferingRitual>> ACTIVE = new IdentityHashMap<>();

    private record Slot(OfferingPedestal table, ItemStack before) {
        Slot(OfferingPedestal table) {
            this(table, table.stack());
        }

        boolean intact(ServerLevel level, BlockPos owner) {
            return !table.isRemoved() && OfferingLayout.at(level, table.getBlockPos()) == table
                    && owner.equals(table.owner()) && ItemStack.matches(before, table.stack());
        }
    }

    private final ServerLevel level;
    private final ServerPlayer player;
    private final OfferingLayout layout;
    private final BlockPos basePos;
    private final List<Slot> slots;
    private final long started;
    private boolean settling;

    private OfferingRitual(ServerPlayer player, OfferingLayout layout, List<Slot> slots) {
        this.level = player.serverLevel();
        this.player = player;
        this.layout = layout;
        this.basePos = layout.base().getBlockPos();
        this.slots = slots;
        this.started = level.getGameTime();
    }

    // The old hand handlers run at LOWEST. A present center owns even a failed attempt.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void click(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY
                || !(event.getLevel().getBlockEntity(event.getPos()) instanceof TotemBaseBlockEntity base))
            return;
        var layout = OfferingLayout.inspect(event.getLevel(), base);
        if (layout == null)
            return;
        var center = OfferingLayout.at(event.getLevel(), layout.center());
        if (center == null && event.getLevel().hasChunkAt(layout.center()))
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player)
                || player.isSpectator())
            return;
        if (center == null || !player.mayUseItemAt(event.getPos(), event.getFace(), event.getItemStack())
                || !player.serverLevel().mayInteract(player, event.getPos())){
            tell(player, "offering.denied");
            return;
        }
        var level = player.serverLevel();
        if (base.isActiveOrAssembling() || InvocationLedger.get(level).contains(event.getPos())
                || ACTIVE.getOrDefault(level, Map.of()).containsKey(event.getPos())){
            tell(player, "invocation.busy");
            return;
        }
        if (busy(player, center))
            return;
        if (layout.kind() != Kind.INVOKE && !Soulbinding.knows(player)){
            tell(player, "soulbinding.no_advancement");
            return;
        }
        String problem = layout.problem(level, center.stack());
        if (problem != null){
            tell(player, problem);
            return;
        }
        List<Slot> inputs = List.of(new Slot(center));
        if (layout.kind() == Kind.ARM){
            if (!level.hasChunkAt(layout.side(true)) || !level.hasChunkAt(layout.side(false))){
                tell(player, "offering.denied");
                return;
            }
            var left = OfferingLayout.at(level, layout.side(true));
            var right = OfferingLayout.at(level, layout.side(false));
            boolean useLeft = OfferingLayout.hasSeal(left);
            if (useLeft == OfferingLayout.hasSeal(right)){
                tell(player, useLeft ? "offering.both" : "offering.seal");
                return;
            }
            var seal = useLeft ? left : right;
            if (busy(player, seal))
                return;
            inputs = List.of(new Slot(center), new Slot(seal));
        }
        new OfferingRitual(player, layout, inputs).begin();
    }

    private static void tell(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("message.maledict." + key, args), true);
    }

    private static boolean busy(ServerPlayer player, OfferingPedestal table) {
        if (table.owner() == null)
            return false;
        tell(player, "offering.busy", table.owner().toShortString());
        return true;
    }

    private Mob findMob(InvocationDefinition definition) {
        Mob mob = InvocationSpawns.create(level, definition);
        return mob != null && InvocationSpawns.findSpace(level, basePos, layout.front(), definition, mob) != null
                ? mob : null;
    }

    private void begin() {
        if (slots.stream().anyMatch(s -> !level.mayInteract(player, s.table.getBlockPos()))){
            tell(player, "offering.denied");
            return;
        }
        if (layout.kind() == Kind.INVOKE){
            var definition = InvocationDefinition.find(level, slots.get(0).before);
            if (definition.soulwood() && level.getDifficulty() == Difficulty.PEACEFUL){
                tell(player, "invocation.peaceful");
                return;
            }
            if (findMob(definition) == null){
                tell(player, "invocation.space");
                return;
            }
        }
        var active = ACTIVE.computeIfAbsent(level, key -> new HashMap<>());
        if (slots.stream().anyMatch(s -> s.table.owner() != null) || active.putIfAbsent(basePos, this) != null){
            tell(player, "invocation.busy");
            return;
        }
        boolean startedAssembly = false;
        try {
            slots.forEach(s -> s.table.reserve(basePos));
            layout.base().onUse(player, InteractionHand.MAIN_HAND);
            startedAssembly = assembling();
            if (startedAssembly)
                tell(player, "offering.started");
        } finally {
            if (!startedAssembly)
                release(false);
        }
    }

    private boolean assembling() {
        return layout.base().state == TotemBaseBlockEntity.TotemRiteState.ASSEMBLING;
    }

    private boolean intact() {
        return !player.isRemoved() && player.isAlive() && player.level() == level && !player.isSpectator()
                && level.getGameTime() - started <= 200 && level.hasChunkAt(basePos)
                && level.getBlockEntity(basePos) == layout.base()
                && layout.equals(OfferingLayout.inspect(level, layout.base()))
                && slots.stream().allMatch(s -> s.intact(level, basePos));
    }

    /** Return null for an ordinary hand rite, otherwise whether this reservation committed. */
    public static Boolean complete(ServerLevel level, TotemBaseBlockEntity base) {
        OfferingRitual run = ACTIVE.getOrDefault(level, Map.of()).get(base.getBlockPos());
        if (run == null)
            return null;
        if (run.settling || run.layout.base() != base)
            return false;
        run.settling = true;
        boolean success = false;
        try {
            success = run.intact() && run.apply();
            return success;
        } finally {
            run.release(success);
        }
    }

    private boolean apply() {
        Slot center = slots.get(0);
        ItemStack result = center.before.copy();
        if (layout.problem(level, result) != null)
            return false;
        if (layout.kind() == Kind.INVOKE){
            var definition = InvocationDefinition.find(level, result);
            Mob mob = findMob(definition);
            if (mob == null || !InvocationSpawns.summon(level, definition, mob))
                return false;
            result.shrink(1);
            center.table.replace(result);
            InvocationLedger.showSummon(level, basePos, definition, mob);
            return true;
        }
        if (!Soulbinding.knows(player))
            return false;
        if (layout.kind() == Kind.ARM){
            SoulbindingData.arm(result);
            Slot seal = slots.get(1);
            seal.table.replace(seal.before.copyWithCount(seal.before.getCount() - 1));
        }else{
            SoulbindingData.clear(result);
        }
        center.table.replace(result);
        return true;
    }

    private void release(boolean success) {
        var map = ACTIVE.get(level);
        if (map == null || !map.remove(basePos, this))
            return;
        if (map.isEmpty())
            ACTIVE.remove(level);
        for (Slot slot : slots) {
            if (basePos.equals(slot.table.owner()))
                slot.table.reserve(null);
        }
        if (!success && !player.isRemoved())
            tell(player, "offering.failed");
    }

    private static List<OfferingRitual> runs(ServerLevel level) {
        return List.copyOf(ACTIVE.getOrDefault(level, Map.of()).values());
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.START && event.level instanceof ServerLevel level){
            for (var run : runs(level)) {
                if (!run.settling && (!run.assembling() || !run.intact()))
                    run.release(false);
            }
        }
    }

    @SubscribeEvent
    public static void unload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level){
            ChunkPos chunk = event.getChunk().getPos();
            for (var run : runs(level)) {
                if (!run.settling && (chunk.equals(new ChunkPos(run.basePos))
                        || run.slots.stream().anyMatch(s -> chunk.equals(new ChunkPos(s.table.getBlockPos())))))
                    run.release(false);
            }
        }
    }

    @SubscribeEvent
    public static void reload(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null)
            for (var level : event.getPlayerList().getServer().getAllLevels())
                runs(level).forEach(run -> run.release(false));
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level)
            ACTIVE.remove(level);
    }
}
