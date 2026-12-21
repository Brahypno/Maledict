package org.brahypno.maledict.common.effect;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;

import java.util.LinkedHashMap;
import java.util.Map;

// Recovery must also run if Iron's was removed while the player was offline.
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class AbandonBody {
    private static final String KEY = "maledict:abandon_body";

    public static boolean active(ServerPlayer player) {
        return player.isSpectator() && player.getPersistentData().contains(KEY);
    }

    public static boolean begin(ServerPlayer player, int ticks) {
        if (player.isSpectator()) return false;
        CompoundTag state = new CompoundTag();
        state.putInt("mode", player.gameMode.getGameModeForPlayer().getId());
        state.putInt("remaining", ticks);
        if (!player.setGameMode(GameType.SPECTATOR)) return false;
        player.getPersistentData().put(KEY, state);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1));
        return true;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player)
            update(player, false);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) update(player, true);
    }

    private static void update(ServerPlayer player, boolean login) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(KEY)) return;
        if (!player.isSpectator()) {
            data.remove(KEY);
            return;
        }
        CompoundTag state = data.getCompound(KEY);
        // Count player ticks alongside potion effects, even when a cast arrives mid-world-tick.
        int remaining = state.getInt("remaining") - 1;
        if (!login && remaining > 0) {
            state.putInt("remaining", remaining);
            return;
        }
        player.setCamera(player);
        GameType original = GameType.byId(state.getInt("mode"));
        // A cancelled game-mode change may need another attempt, but never repeat the block search.
        if (remaining >= 0) {
            state.putInt("remaining", 0);
            resolveCollision(player, original);
        }
        if (player.setGameMode(original)) {
            player.fallDistance = 0;
            data.remove(KEY);
        }
    }

    private static void resolveCollision(ServerPlayer player, GameType original) {
        ServerLevel world = player.serverLevel();
        Vec3 start = player.position();
        AABB body = player.getDimensions(Pose.STANDING).makeBoundingBox(start);
        if (!world.getBlockCollisions(null, body).iterator().hasNext() || clearBody(player, original, body)) return;

        // Four nearest block centers on X/Z, four nearest foot heights on Y. Never retry next tick.
        BlockPos min = BlockPos.containing(start.x - 1.5, start.y - 1, start.z - 1.5);
        Vec3 best = null;
        double distanceSquared = Double.POSITIVE_INFINITY;
        for (BlockPos pos : BlockPos.betweenClosed(min, min.offset(3, 3, 3))) {
            if (!world.isInWorldBounds(pos) || !world.hasChunkAt(pos) || !world.getWorldBorder().isWithinBounds(pos)) continue;
            var state = world.getBlockState(pos);
            if (state.isCollisionShapeFullBlock(world, pos)) continue;
            Vec3 feet = state.getFluidState().is(FluidTags.WATER) ? Vec3.atBottomCenterOf(pos)
                    : DismountHelper.findSafeDismountLocation(EntityType.PLAYER, world, pos, true);
            if (feet == null || start.distanceToSqr(feet) >= distanceSquared) continue;
            AABB box = player.getDimensions(Pose.STANDING).makeBoundingBox(feet);
            if (!world.noCollision(box) || world.getBlockStates(box).anyMatch(AbandonBody::dangerous)) continue;
            best = feet;
            distanceSquared = start.distanceToSqr(feet);
        }
        if (best != null) player.teleportTo(best.x, best.y, best.z);
    }

    private static boolean dangerous(BlockState state) {
        return EntityType.PLAYER.isBlockDangerous(state) || state.getFluidState().is(FluidTags.LAVA);
    }

    private static boolean clearBody(ServerPlayer player, GameType original, AABB body) {
        if (original.isBlockPlacingRestricted()) return false;
        ServerLevel world = player.serverLevel();
        var shape = Shapes.create(body);
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        // Fences and other shapes may extend outside their block.
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(body.minX, body.minY, body.minZ).offset(-1, -1, -1),
                                                    BlockPos.containing(body.maxX, body.maxY, body.maxZ).offset(1, 1, 1))) {
            BlockState state = world.getBlockState(pos);
            var collision = state.getCollisionShape(world, pos).move(pos.getX(), pos.getY(), pos.getZ());
            if (!Shapes.joinIsNotEmpty(shape, collision, BooleanOp.AND)) continue;
            if (state.hasBlockEntity() || state.getDestroySpeed(world, pos) < 0
                    || !world.mayInteract(player, pos) || !state.canEntityDestroy(world, pos, player)) return false;
            blocks.put(pos.immutable(), state);
        }
        // Preflight the entire group before changing any block.
        for (var entry : blocks.entrySet()) {
            var pos = entry.getKey();
            var state = entry.getValue();
            if (!ForgeEventFactory.onEntityDestroyBlock(player, pos, state)
                    || MinecraftForge.EVENT_BUS.post(new BlockEvent.BreakEvent(world, pos, state, player))) return false;
        }
        for (var entry : blocks.entrySet()) {
            if (world.getBlockState(entry.getKey()) != entry.getValue()) return false;
        }
        for (var entry : blocks.entrySet()) {
            if (world.getBlockState(entry.getKey()) == entry.getValue())
                world.destroyBlock(entry.getKey(), false, player);
        }
        return !world.getBlockCollisions(null, body).iterator().hasNext();
    }

    private AbandonBody() {}
}
