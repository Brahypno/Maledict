package org.brahypno.maledict.common.realm.court;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Membership follows an entity even when it wanders off, changes dimension or unloads. */
final class CourtRoster extends SavedData {
    private final Map<BlockPos, Map<UUID, String>> courts = new HashMap<>();

    static CourtRoster get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                CourtRoster::load, CourtRoster::new, "maledict_sunken_courts");
    }

    boolean full(BlockPos floor, String role, int limit) {
        return courts.getOrDefault(floor, Map.of()).values().stream().filter(role::equals).count() >= limit;
    }

    boolean join(BlockPos floor, UUID id, String role, int limit) {
        var members = courts.computeIfAbsent(floor, ignored -> new HashMap<>());
        if (members.containsKey(id)) return true;
        if (full(floor, role, limit)) return false;
        members.put(id, role);
        setDirty();
        return true;
    }

    void remove(BlockPos floor, UUID id) {
        var members = courts.get(floor);
        if (members == null || members.remove(id) == null) return;
        if (members.isEmpty()) courts.remove(floor);
        setDirty();
    }

    static CourtRoster load(CompoundTag tag) {
        var roster = new CourtRoster();
        for (var entry : tag.getList("Members", Tag.TAG_COMPOUND)) {
            var member = (CompoundTag) entry;
            roster.courts.computeIfAbsent(BlockPos.of(member.getLong("Court")), ignored -> new HashMap<>())
                    .put(member.getUUID("Id"), member.getString("Role"));
        }
        return roster;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        var entries = new ListTag();
        courts.forEach((floor, members) -> members.forEach((id, role) -> {
            var member = new CompoundTag();
            member.putLong("Court", floor.asLong());
            member.putUUID("Id", id);
            member.putString("Role", role);
            entries.add(member);
        }));
        tag.put("Members", entries);
        return tag;
    }
}
