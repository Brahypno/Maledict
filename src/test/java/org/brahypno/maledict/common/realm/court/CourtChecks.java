package org.brahypno.maledict.common.realm.court;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraftforge.event.ForgeEventFactory;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.data.MaledictWorldgen;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public final class CourtChecks {
    private CourtChecks() {}

    public static void verify(GameTestHelper helper, ServerLevel level, BlockPos pos) {
        verifyCaches(helper, level, pos);
        var court = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getOrThrow(MaledictWorldgen.COURT);
        helper.assertTrue(court.biomes().size() == 1 && court.biomes().get(0).is(BlightedRealm.SALT_FLATS),
                "The court only starts in salt flats");
        var chunk = level.getChunkAt(pos);
        var center = chunk.getPos().getMiddleBlockPosition(pos.getY()+32);
        var starts = new HashMap<>(chunk.getAllStarts());
        var refs = new HashMap<>(chunk.getAllReferences());
        var guards = new ArrayList<Mob>();
        var remnant = MaledictEntities.REMNANT.get();
        try {
            // Install only the structure metadata in an already loaded chunk. No terrain edits.
            chunk.setStartForStructure(court, new StructureStart(court, chunk.getPos(), 0,
                    new PiecesContainer(List.of(new SunkenCourtPiece(center)))));
            var local = new HashMap<>(refs);
            local.put(court, new LongOpenHashSet(new long[]{chunk.getPos().toLong()}));
            chunk.setAllReferences(local);
            for (int i = 0; i < 4; i++) {
                var mob = remnant.create(level);
                mob.moveTo(center.east(i), 0, 0);
                ForgeEventFactory.onFinalizeSpawn(mob, level, level.getCurrentDifficultyAt(center),
                        MobSpawnType.NATURAL, null, null);
                guards.add(mob);
                helper.assertTrue(level.addFreshEntity(mob), "A free court slot admits a natural remnant");
            }
            helper.assertTrue(Boolean.FALSE.equals(CourtSpawns.natural(remnant, level, center)),
                    "Four members close the remnant pool");
            var saved = CourtRoster.load(CourtRoster.get(level).save(new CompoundTag()));
            helper.assertTrue(saved.full(center, MaledictEntities.REMNANT.getId().toString(), 4),
                    "Saving and reloading retains all four occupied slots");
            helper.assertTrue(saved.join(center, UUID.randomUUID(), "king", 1)
                    && !saved.join(center, UUID.randomUUID(), "king", 1), "Only one crowned per court");
            guards.get(0).remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
            helper.assertTrue(Boolean.TRUE.equals(CourtSpawns.natural(remnant, level, center))
                    && Boolean.FALSE.equals(CourtSpawns.natural(remnant, level, center.above())),
                    "A death reopens the court floor, not the roof");
        } finally {
            guards.forEach(Mob::discard);
            chunk.setAllReferences(refs);
            chunk.setAllStarts(starts);
        }
    }

    private static void verifyCaches(GameTestHelper helper, ServerLevel level, BlockPos floor) {
        var rolls = new java.util.Random(237189L);
        int ornaments = 0;
        var equipment = new java.util.HashSet<String>();
        for (var cache : CourtCache.values()) {
            var p = cache.offset;
            var state = CourtPlan.INSTANCE.at(p.getX(), p.getY(), p.getZ());
            helper.assertTrue(state.is(Blocks.CHEST) && CourtPlan.INSTANCE.at(p.getX(),p.getY()+1,p.getZ()).isAir(),
                    "Accessible court chest " + cache);
            for (int roll = 0; roll < 256; roll++) {
                var chest = new ChestBlockEntity(cache.position(floor), state);
                chest.setLevel(level);
                chest.setLootTable(cache.loot, rolls.nextLong());
                chest.unpackLootTable(null);
                helper.assertTrue(!chest.saveWithoutMetadata().contains("LootTable"), "A generated cache consumes its loot table");
                if (cache == CourtCache.VAULT) {
                    int ore = chest.countItem(MaledictItems.GLOAM_ANTIMONY.get());
                    helper.assertTrue(ore >= 1 && ore <= 3, "The vault always has antimony");
                    ornaments += chest.countItem(MaledictItems.OWNERLESS_CIRCLET.get());
                } else {
                    helper.assertTrue(chest.countItem(Items.COAL) > 0
                            && chest.countItem(MaledictItems.OWNERLESS_CIRCLET.get()) == 0, "Coal but no circlet outside vault");
                }
                if (cache != CourtCache.OFFERING)
                    helper.assertTrue(chest.countItem(MaledictItems.ASHEN_SULFUR.get()) > 0, "Both hidden caches have sulfur");
                for (int i=0; i<chest.getContainerSize(); i++) {
                    var stack = chest.getItem(i);
                    if (stack.isEmpty()) continue;
                    var path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                    helper.assertTrue(!path.contains("spirit") && !path.contains("gold"), "Unexpected court loot " + path);
                    if (path.startsWith("gloam_antimony_")) {
                        helper.assertTrue(cache == CourtCache.VAULT, "Antimony equipment only in the vault");
                        equipment.add(path);
                    }
                }
            }
        }
        helper.assertTrue(ornaments > 0 && ornaments < 256 && equipment.size() == 8,
                "Vault rolls include the rare circlet and all four tools and armor pieces");
    }
}
