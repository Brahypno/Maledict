package org.brahypno.maledict.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class Amalgamation {
    private static final int RANGE = 5;
    private static final int DELAY = 100;
    private static final Direction[] FACES = Direction.values();
    private static final Map<ServerLevel, Amalgamation> LEVELS = new WeakHashMap<>();

    // Index only sources, never decorative blocks. Coalesce all edits within one tick.
    private final Map<Long, Set<BlockPos>> sources = new HashMap<>();
    private final Set<BlockPos> dirty = new HashSet<>();
    private final Map<BlockPos, Contact> pending = new HashMap<>();
    private final Map<BlockPos, Set<BlockPos>> targetsBySource = new HashMap<>();
    private final Map<BlockPos, Integer> links = new HashMap<>();

    private record Contact(Block block, long start) {}
    private record Step(BlockPos pos, int distance) {}

    static void source(ServerLevel level, BlockPos pos) {
        var tracker = LEVELS.computeIfAbsent(level, ignored -> new Amalgamation());
        tracker.sources.computeIfAbsent(ChunkPos.asLong(pos), ignored -> new HashSet<>()).add(pos.immutable());
        tracker.dirty.add(pos.immutable());
    }

    static void removeSource(ServerLevel level, BlockPos pos) {
        var tracker = LEVELS.get(level);
        if (tracker == null) return;
        var chunk = tracker.sources.get(ChunkPos.asLong(pos));
        if (chunk != null) {
            chunk.remove(pos);
            if (chunk.isEmpty()) tracker.sources.remove(ChunkPos.asLong(pos));
        }
        tracker.dirty.add(pos.immutable());
    }

    @SubscribeEvent
    public static void unload(ChunkEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var tracker = LEVELS.get(level);
        if (tracker == null) return;
        var removed = tracker.sources.remove(event.getChunk().getPos().toLong());
        if (removed != null) tracker.dirty.addAll(removed);
    }

    static void changed(ServerLevel level, BlockPos pos) {
        var tracker = LEVELS.get(level);
        if (tracker == null || tracker.sources.isEmpty()) return;
        for (int x = (pos.getX() - RANGE) >> 4; x <= (pos.getX() + RANGE) >> 4; x++) {
            for (int z = (pos.getZ() - RANGE) >> 4; z <= (pos.getZ() + RANGE) >> 4; z++) {
                var chunk = tracker.sources.get(ChunkPos.asLong(x, z));
                if (chunk == null) continue;
                for (BlockPos source : chunk) {
                    if (source.distManhattan(pos) <= RANGE) tracker.dirty.add(source);
                }
            }
        }
    }

    private static String metal(BlockState state) {
        if (state.hasBlockEntity() || !state.is(Tags.Blocks.STORAGE_BLOCKS)
                || state.is(MaledictTags.AMALGAMATION_BLACKLIST_BLOCKS)) return "";
        return AmalgamPalette.metal(state.getTags().map(TagKey::location), "storage_blocks/");
    }

    // Breadth first, counting the final metal as a step. Unconverted metal cannot relay.
    private static void scan(ServerLevel level, BlockPos origin, Map<BlockPos, Block> reachable) {
        if (!level.hasChunkAt(origin) || !level.getBlockState(origin).is(MaledictBlocks.MERCURIAL_REMNANT.get())) return;
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<Step> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(new Step(origin, 0));
        while (!queue.isEmpty()) {
            Step step = queue.removeFirst();
            for (Direction face : FACES) {
                BlockPos pos = step.pos.relative(face);
                if (!seen.add(pos) || !level.hasChunkAt(pos)) continue;
                BlockState state = level.getBlockState(pos);
                if (state.is(MaledictBlocks.AMALGAM.get())) {
                    if (step.distance + 1 < RANGE) queue.addLast(new Step(pos, step.distance + 1));
                } else if (!metal(state).isEmpty()) {
                    reachable.put(pos, state.getBlock());
                }
            }
        }
    }

    private void update(ServerLevel level) {
        if (dirty.isEmpty()) return;
        // Remove old links and add new ones as one batch, preserving a timer while any path survives.
        Set<BlockPos> affected = new HashSet<>();
        for (BlockPos source : dirty) {
            Set<BlockPos> old = targetsBySource.remove(source);
            if (old != null) {
                for (BlockPos pos : old) {
                    affected.add(pos);
                    links.computeIfPresent(pos, (key, count) -> count == 1 ? null : count - 1);
                }
            }
            Map<BlockPos, Block> reachable = new HashMap<>();
            scan(level, source, reachable);
            if (reachable.isEmpty()) continue;
            targetsBySource.put(source, reachable.keySet());
            reachable.forEach((pos, block) -> {
                links.merge(pos, 1, Integer::sum);
                Contact previous = pending.get(pos);
                if (previous == null || previous.block != block) pending.put(pos, new Contact(block, level.getGameTime()));
            });
        }
        dirty.clear();
        for (BlockPos pos : affected) {
            if (!links.containsKey(pos)) pending.remove(pos);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        var tracker = LEVELS.get(level);
        if (tracker == null) return;
        tracker.update(level);
        if (tracker.pending.isEmpty()) return;
        var iterator = tracker.pending.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            BlockPos pos = entry.getKey();
            Contact contact = entry.getValue();
            if (level.getGameTime() - contact.start < DELAY) continue;
            iterator.remove();
            if (!level.hasChunkAt(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (!state.is(contact.block)) continue;
            String metal = metal(state);
            if (metal.isEmpty()) continue;
            int slot = AmalgamPalette.id(level, metal);
            level.setBlockAndUpdate(pos, MaledictBlocks.AMALGAM.get().defaultBlockState().setValue(AmalgamBlock.MATERIAL, slot));
        }
        tracker.update(level);
    }
}
