package org.brahypno.maledict.test;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.brahypno.changelib.HealthHelper.LedgerBoss;

/** Owns the temporary blocks, entities and chunk tickets outside a GameTest template. */
public final class GameTestScene implements GameTestListener {
    private final ServerLevel level;
    private final Map<BlockPos, BlockState> originalBlocks = new LinkedHashMap<>();
    private final Set<ChunkPos> forcedChunks = new HashSet<>();
    private final ArrayDeque<Runnable> cleanup = new ArrayDeque<>();

    public GameTestScene(GameTestHelper helper) {
        level = helper.getLevel();
        // GameTestHelper exposes no completion callback. GameTestInfo owns the pass/failure listeners.
        GameTestInfo info = ObfuscationReflectionHelper.getPrivateValue(GameTestHelper.class, helper, "f_127595_");
        info.addListener(this);
    }

    public void onCleanup(Runnable task) {
        cleanup.addFirst(task);
    }

    public boolean spawn(Entity entity) {
        if (!level.addFreshEntity(entity)) return false;
        track(entity);
        return true;
    }

    public void track(Entity entity) {
        // A live ledger-backed boss rejects DISCARDED. Unload the fixture without saving it.
        var reason = entity instanceof LedgerBoss ? Entity.RemovalReason.UNLOADED_TO_CHUNK : Entity.RemovalReason.DISCARDED;
        onCleanup(() -> entity.remove(reason));
    }

    public void forceChunks(BlockPos center, int xRadius, int zRadius) {
        for (var chunk : ChunkPos.rangeClosed(new ChunkPos(center.offset(-xRadius, 0, -zRadius)),
                new ChunkPos(center.offset(xRadius, 0, zRadius))).toList()) {
            if (level.setChunkForced(chunk.x, chunk.z, true)) forcedChunks.add(chunk);
        }
    }

    public void setBlock(BlockPos pos, BlockState state) {
        var previous = level.getBlockState(pos);
        if (previous.equals(state)) return;
        originalBlocks.putIfAbsent(pos.immutable(), previous);
        level.setBlockAndUpdate(pos, state);
    }

    public void platform(BlockPos floor, int xRadius, int zRadius, int depth, int clearance) {
        for (var column : BlockPos.betweenClosed(floor.offset(-xRadius, 0, -zRadius), floor.offset(xRadius, 0, zRadius))) {
            for (int y = 1; y <= depth; y++) setBlock(column.below(y), Blocks.STONE.defaultBlockState());
            for (int y = 0; y < clearance; y++) setBlock(column.above(y), Blocks.AIR.defaultBlockState());
        }
    }

    private void restore() {
        cleanup.forEach(Runnable::run);
        originalBlocks.forEach(level::setBlockAndUpdate);
        forcedChunks.forEach(chunk -> level.setChunkForced(chunk.x, chunk.z, false));
    }

    @Override
    public void testStructureLoaded(GameTestInfo info) {}

    @Override
    public void testPassed(GameTestInfo info) {
        restore();
    }

    @Override
    public void testFailed(GameTestInfo info) {
        restore();
    }
}
