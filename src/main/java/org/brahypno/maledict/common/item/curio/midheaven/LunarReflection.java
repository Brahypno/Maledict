package org.brahypno.maledict.common.item.curio.midheaven;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.registry.MaledictItems;
import top.theillusivec4.curios.api.CuriosApi;

public final class LunarReflection {
    private static final String KEY = "maledict:lunar_midheaven";
    private static final String SHADOWS = "Shadows";
    private static final String READY = "Ready";

    private LunarReflection() {}

    public static boolean equipped(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return false;
        // Curios' item lookup may still contain this tick's previous equipment.
        var head = CuriosApi.getCuriosInventory(player).resolve().flatMap(inv -> inv.getStacksHandler("head"));
        if (head.isEmpty()) return false;
        var slots = head.get().getStacks();
        for (int i = 0; i < slots.getSlots(); i++) {
            if (slots.getStackInSlot(i).is(MaledictItems.LUNAR_MIDHEAVEN.get())) return true;
        }
        return false;
    }

    private static CompoundTag state(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag data = persisted.getCompound(KEY);
        persisted.put(KEY, data);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        return data;
    }

    private static long now(ServerPlayer player) {
        return player.serverLevel().getServer().overworld().getGameTime();
    }

    public static boolean ready(ServerPlayer player) {
        return equipped(player) && now(player) >= state(player).getLong(READY);
    }

    private static ListTag shadows(ServerPlayer player) {
        CompoundTag data = state(player);
        ListTag list = data.getList(SHADOWS, Tag.TAG_COMPOUND);
        long time = now(player);
        list.removeIf(entry -> ((CompoundTag) entry).getLong("Until") <= time);
        data.put(SHADOWS, list);
        return list;
    }

    public static void mourn(ServerPlayer player, Mob mob) {
        if (mob.level() != player.level() || mob.distanceToSqr(player) > 48 * 48 || !equipped(player)
                || mob.getPersistentData().getBoolean(KEY)) return;
        mob.getPersistentData().putBoolean(KEY, true);
        ListTag list = shadows(player);
        while (list.size() >= 4) list.remove(0);
        CompoundTag entry = new CompoundTag();
        entry.putString("Dimension", mob.level().dimension().location().toString());
        entry.putDouble("X", mob.getX());
        entry.putDouble("Y", mob.getY());
        entry.putDouble("Z", mob.getZ());
        entry.putLong("Until", now(player) + 1200);
        list.add(entry);
        player.serverLevel().sendParticles(ParticleTypes.SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(),
                14, 0.25, 0.4, 0.25, 0.01);
    }

    private static Vec3 position(CompoundTag entry) {
        return new Vec3(entry.getDouble("X"), entry.getDouble("Y"), entry.getDouble("Z"));
    }

    private static boolean nearby(ServerPlayer player, CompoundTag entry) {
        return player.level().dimension().location().toString().equals(entry.getString("Dimension"))
                && player.distanceToSqr(position(entry)) <= 48 * 48
                && player.level().isLoaded(BlockPos.containing(position(entry)));
    }

    public static void showShadows(ServerPlayer player) {
        if (player.tickCount % 10 != 0 || !player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).contains(KEY)
                || !equipped(player)) return;
        for (Tag tag : shadows(player)) {
            CompoundTag entry = (CompoundTag) tag;
            if (!nearby(player, entry)) continue;
            Vec3 pos = position(entry);
            player.serverLevel().sendParticles(ParticleTypes.ASH, pos.x, pos.y + 1, pos.z, 8, 0.2, 0.35, 0.2, 0);
            player.serverLevel().sendParticles(ParticleTypes.SMOKE, pos.x, pos.y + 1.35, pos.z, 2, 0.12, 0.1, 0.12, 0);
        }
    }

    public interface Cast {
        boolean fromShadow(Vec3 origin, int cost);
        int fromServants(int limit, int cost);
    }

    public static void reflect(ServerPlayer player, int paid, Cast cast) {
        int phase = player.serverLevel().getServer().overworld().getMoonPhase();
        int darkness = Math.min(phase, 8 - phase);
        int dead = darkness == 4 ? 2 : darkness >= 2 ? 1 : 0;
        int live = darkness == 0 ? 2 : darkness <= 2 ? 1 : 0;
        boolean success = false;
        ListTag list = shadows(player);
        for (int i = 0; i < list.size() && dead > 0; i++) {
            CompoundTag entry = list.getCompound(i);
            if (nearby(player, entry) && cast.fromShadow(position(entry).add(0, 1.25, 0), (int) ((paid + 3L) / 4))) {
                list.remove(i--);
                dead--;
                success = true;
            }
        }
        if (live > 0 && cast.fromServants(live, (int) ((paid * 35L + 99) / 100)) > 0) success = true;
        if (success) state(player).putLong(READY, now(player) + 120);
    }
}
