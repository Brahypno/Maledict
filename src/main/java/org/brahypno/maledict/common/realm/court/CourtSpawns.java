package org.brahypno.maledict.common.realm.court;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.remnant.RuinKeeper;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.registry.MaledictEntities;

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class CourtSpawns {
    private static final String HOME = "maledict:home_court";

    private CourtSpawns() {}

    static void placeGuards(WorldGenLevel level, BlockPos floor, BoundingBox clip) {
        place(level, floor, clip, MaledictEntities.HOLLOW_CROWNED.get(), floor);
        place(level, floor, clip, MaledictEntities.KEEPER.get(), floor.offset(0,2,-25));
        place(level, floor, clip, MaledictEntities.PRIEST.get(), floor.offset(6,0,-6));
        for (int side : new int[]{-1, 1}) {
            place(level, floor, clip, MaledictEntities.REMNANT.get(), floor.offset(side*7,0,4));
            place(level, floor, clip, MaledictEntities.REMNANT.get(), floor.offset(side*17,0,2));
        }
    }

    private static void place(WorldGenLevel level, BlockPos floor, BoundingBox clip,
                              EntityType<? extends Mob> type, BlockPos pos) {
        if (!clip.isInside(pos)) return;
        Mob mob = type.create(level.getLevel());
        if (mob == null) return;
        mob.moveTo(pos.getX()+0.5, pos.getY(), pos.getZ()+0.5, 0, 0);
        ForgeEventFactory.onFinalizeSpawn(mob, level, level.getCurrentDifficultyAt(pos),
                MobSpawnType.STRUCTURE, null, null);
        if (mob.isSpawnCancelled()) return;
        bind(mob, floor);
        level.addFreshEntityWithPassengers(mob);
    }

    private static void bind(Mob mob, BlockPos floor) {
        mob.getPersistentData().putLong(HOME, floor.asLong());
        mob.setPersistenceRequired();
        if (mob instanceof RuinKeeper keeper) keeper.bindGate(floor.offset(0,2,-25), Direction.SOUTH);
    }

    private static int limit(EntityType<?> type) {
        if (type == MaledictEntities.REMNANT.get()) return 4;
        if (type == MaledictEntities.KEEPER.get() || type == MaledictEntities.HOLLOW_CROWNED.get()
                || type == MaledictEntities.PRIEST.get()) return 1;
        return 0;
    }

    private static String role(EntityType<?> type) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
    }

    private static BlockPos court(ServerLevel level, BlockPos pos) {
        if (!BlightedRealm.is(level)) return null;
        var start = level.structureManager().getStructureWithPieceAt(pos, SunkenCourtStructure.KEY);
        if (!start.isValid() || !(start.getPieces().get(0) instanceof SunkenCourtPiece piece)) return null;
        return piece.floor();
    }

    public static boolean canSpawn(EntityType<? extends net.minecraft.world.entity.monster.Monster> type, ServerLevelAccessor world,
                                   MobSpawnType reason, BlockPos pos, net.minecraft.util.RandomSource random) {
        return net.minecraft.world.entity.monster.Monster.checkMonsterSpawnRules(type, world, reason, pos, random)
                && (reason != MobSpawnType.NATURAL || Boolean.TRUE.equals(natural(type, world, pos)));
    }

    // Called after vanilla light, difficulty and ground checks. null keeps the ordinary biome rule.
    public static Boolean natural(EntityType<?> type, ServerLevelAccessor world, BlockPos pos) {
        if (!(world instanceof ServerLevel level)) return null;
        var floor = court(level, pos);
        if (floor == null) return null;
        int x = Math.abs(pos.getX()-floor.getX()), z = pos.getZ()-floor.getZ();
        int y = pos.getY()-floor.getY();
        boolean inside = type == MaledictEntities.KEEPER.get() ? y == 2 && x <= 4 && z >= -26 && z <= -20
                : y == 0 && (type == MaledictEntities.HOLLOW_CROWNED.get()
                ? x*x + z*z <= 100 : x <= 19 && z >= -17 && z <= 20);
        return inside && !CourtRoster.get(level).full(floor, role(type), limit(type));
    }

    @SubscribeEvent
    public static void onSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || !(event.getLevel() instanceof ServerLevel level)) return;
        Mob mob = event.getEntity();
        if (limit(mob.getType()) == 0) return;
        var floor = court(level, mob.blockPosition());
        if (floor != null) bind(mob, floor);
    }

    // Claim only on actual admission, including initial guards loaded from worldgen chunks.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob)) return;
        int cap = limit(mob.getType());
        if (cap == 0 || !mob.getPersistentData().contains(HOME)) return;
        var floor = BlockPos.of(mob.getPersistentData().getLong(HOME));
        if (!CourtRoster.get(level).join(floor, mob.getUUID(), role(mob.getType()), cap)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof CourtGuard guard) release(guard);
    }

    static void release(CourtGuard entity) {
        if (!(entity.level() instanceof ServerLevel level) || entity.getRemovalReason() == null
                || !entity.getRemovalReason().shouldDestroy()
                || !entity.getPersistentData().contains(HOME)) return;
        CourtRoster.get(level).remove(BlockPos.of(entity.getPersistentData().getLong(HOME)), entity.getUUID());
    }
}
