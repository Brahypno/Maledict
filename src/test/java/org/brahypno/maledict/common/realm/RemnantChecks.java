package org.brahypno.maledict.common.realm;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.core.listeners.ReapingDataReloadListener;
import com.sammy.malum.core.listeners.SpiritDataReloadListener;
import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.remnant.HollowCrowned;
import org.brahypno.maledict.common.entity.remnant.MindlessRemnant;
import org.brahypno.maledict.common.entity.remnant.VoicelessPriest;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.UUID;

final class RemnantChecks {
    static void verify(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        verifyRemnant(helper, realm, pos);
        verifySmith(helper, realm, pos);
        verifyPriest(helper, realm, pos);
        verifyKeeper(helper, realm, pos);
        verifyCrowned(helper, realm, pos);
    }

    private static net.minecraft.world.entity.animal.Cow combatTarget(ServerLevel realm) {
        var cow = EntityType.COW.create(realm);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50);
        cow.setHealth(50);
        return cow;
    }

    private static void verifyCrowned(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        var id = MaledictEntities.HOLLOW_CROWNED.getId();
        var vestige = ReapingDataReloadListener.REAPING_DATA.get(id);
        helper.assertTrue(vestige.size() == 1 && vestige.get(0).chance == 0.5F
                && vestige.get(0).min == 1 && vestige.get(0).max == 1
                && vestige.get(0).drop.test(MaledictItems.VESTIGE_OF_MEANING.get().getDefaultInstance()),
                "Crowned reaping yields one vestige at 50%");
        helper.assertTrue(SpiritDataReloadListener.SPIRIT_DATA.get(id).getTotalSpirits() == 6
                && SpiritDataReloadListener.SPIRIT_DATA.get(MaledictEntities.PRIEST.getId()).getTotalSpirits() == 3
                && SpiritDataReloadListener.SPIRIT_DATA.get(MaledictEntities.SMITH.getId()).getTotalSpirits() == 3
                && SpiritDataReloadListener.SPIRIT_DATA.get(MaledictEntities.KEEPER.getId()).getTotalSpirits() == 4,
                "Civilization spirit rewards");
        var king = MaledictEntities.HOLLOW_CROWNED.get().create(realm);
        helper.assertTrue(king.getMaxHealth() == 320 && king.getBbHeight() == 4
                && king.getAttributeValue(Attributes.ATTACK_DAMAGE) == 28, "Crowned elite attributes");
        var stack = MaledictItems.HOLLOW_SCEPTER.get().getDefaultInstance();
        var stats = stack.getAttributeModifiers().modifiers();
        helper.assertTrue(stack.getMaxDamage() == 1561
                        && stats.stream().anyMatch(e -> e.attribute().equals(Attributes.ATTACK_DAMAGE) && e.modifier().amount() == 11)
                        && stats.stream().anyMatch(e -> e.attribute().equals(Attributes.ATTACK_SPEED) && Math.abs(e.modifier().amount() + 3.1) < 0.001),
                "Player scepter adds 11 damage and subtracts 3.1 attack speed");
        var target = combatTarget(realm);
        king.moveTo(pos, 0, 0);
        target.moveTo(pos.south(3), 0, 0);
        king.setTarget(target);
        king.customServerAiStep();
        helper.assertTrue(king.move() == HollowCrowned.Move.SWEEP && king.phase() == 20, "Solo sweep");
        king.hurt(realm.damageSources().genericKill(), 60);
        for (int i = 0; i < 20; i++) king.customServerAiStep();
        helper.assertTrue(king.phase() == -24 && king.move() == HollowCrowned.Move.SWEEP,
                "60 damage cannot interrupt the sweep");
        for (int i = 0; i < 24; i++) king.customServerAiStep();
        helper.assertTrue(king.phase() == 0, "Complete recovery before resonance");
        king.customServerAiStep();
        helper.assertTrue(king.move() == HollowCrowned.Move.RESONATE && king.phase() == 12,
                "One queued resonance");
        king.setTarget(null);
        for (int i = 0; i < 28; i++) king.customServerAiStep();
        king.heal(20);
        king.invulnerableTime = 0;
        king.hurt(realm.damageSources().genericKill(), 39);
        king.customServerAiStep();
        helper.assertTrue(king.phase() == 0, "10 carried over plus 39 stays below threshold");
        king.invulnerableTime = 0;
        king.hurt(realm.damageSources().genericKill(), 1);
        king.customServerAiStep();
        helper.assertTrue(king.move() == HollowCrowned.Move.RESONATE, "Healing preserves the remainder");
    }

    private static void verifyKeeper(GameTestHelper helper, ServerLevel realm, BlockPos gate) {
        var keeper = MaledictEntities.KEEPER.get().create(realm);
        helper.assertTrue(keeper.getMaxHealth() == 120 && keeper.getArmorValue() == 24,
                "keeper combat attributes");
        var cow = combatTarget(realm);
        keeper.moveTo(gate, 0, 0);
        keeper.bindGate(gate, net.minecraft.core.Direction.SOUTH);
        cow.moveTo(gate.south(5), 0, 0);
        keeper.setTarget(cow);
        keeper.customServerAiStep();
        helper.assertTrue(keeper.guarding() && keeper.action() == 0, "Approach with shield raised");
        keeper.hurt(realm.damageSources().mobAttack(cow), 10);
        float frontLoss = keeper.getMaxHealth() - keeper.getHealth();
        cow.moveTo(gate.north(5), 0, 0);
        keeper.invulnerableTime = 0;
        float before = keeper.getHealth();
        keeper.hurt(realm.damageSources().mobAttack(cow), 10);
        float rearLoss = before - keeper.getHealth();
        helper.assertTrue(Math.abs(frontLoss - 0.8F) < 0.001F && Math.abs(rearLoss - 2.4F) < 0.001F,
                "Front reduces incoming damage by 60 percent before armor, rear bypasses the slab");
        cow.moveTo(gate.south(2), 0, 0);
        keeper.customServerAiStep();
        helper.assertTrue(!keeper.guarding() && keeper.action() == 12, "Drop guard to wind up");
        for (int i = 0; i < 11; i++) keeper.customServerAiStep();
        helper.assertTrue(keeper.action() == 1 && cow.getHealth() == 50, "No early hit");
        keeper.customServerAiStep();
        helper.assertTrue(cow.getHealth() == 26 && cow.getDeltaMovement().z > 0 && keeper.action() == -20,
                "One bash deals 24 damage and pushes away");
        for (int i = 0; i < 20; i++) keeper.customServerAiStep();
        helper.assertTrue(!keeper.guarding() && keeper.action() == 0, "Guard stays down for one second");
        keeper.moveTo(gate.south(10), 0, 0);
        cow.moveTo(gate.south(12), 0, 0);
        keeper.customServerAiStep();
        helper.assertTrue(keeper.action() == 12, "Twelve blocks is still inside");
        cow.moveTo(gate.south(13), 0, 0);
        keeper.customServerAiStep();
        helper.assertTrue(keeper.returning() && keeper.getTarget() == null && keeper.action() == 0,
                "Leaving the boundary cancels the bash and sends the keeper home");
        var saved = new net.minecraft.nbt.CompoundTag();
        keeper.addAdditionalSaveData(saved);
        var restored = MaledictEntities.KEEPER.get().create(realm);
        restored.moveTo(gate, 0, 0);
        restored.readAdditionalSaveData(saved);
        restored.customServerAiStep();
        helper.assertTrue(!restored.returning() && !restored.guarding(), "Return ends at the saved gate");
        restored.moveTo(gate.south(13), 0, 0);
        cow.moveTo(gate.south(11), 0, 0);
        restored.setTarget(cow);
        restored.customServerAiStep();
        helper.assertTrue(restored.returning() && restored.getTarget() == null, "Keeper crossing also ends pursuit");
    }

    private static void verifyPriest(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        for (var id : java.util.List.of(MaledictEntities.PRIEST.getId(), MaledictEntities.SMITH.getId())) {
            var hidden = ReapingDataReloadListener.REAPING_DATA.get(id);
            helper.assertTrue(hidden != null && hidden.size() == 1
                            && hidden.get(0).drop.test(MaledictItems.VESTIGE_OF_MEANING.get().getDefaultInstance())
                            && hidden.get(0).chance == 0.25F && hidden.get(0).min == 1 && hidden.get(0).max == 1,
                    "One vestige at 25% from esoteric reaping of " + id);
        }
        helper.assertTrue(!ReapingDataReloadListener.REAPING_DATA.containsKey(MaledictEntities.REMNANT.getId()),
                "Ordinary remnants have no hidden vestige");
        var bell = MaledictEntities.PRIEST.get().create(realm);
        helper.assertTrue(bell.getMaxHealth() == 64 && bell.getArmorValue() == 12
                        && bell.getAttributeValue(Attributes.ATTACK_DAMAGE) == 10,
                "bell combat attributes");
        var target = combatTarget(realm);
        bell.moveTo(pos, 0, 0);
        target.moveTo(pos.south(5), 0, 0);
        bell.setTarget(target);
        for (int i = 0; i < 30; i++) bell.customServerAiStep();
        helper.assertTrue(bell.action() == 1 && bell.bellCooldown() == 0, "Bell is interruptible until the last tick");
        bell.hurt(realm.damageSources().generic(), 2);
        helper.assertTrue(bell.action() == 0 && bell.bellCooldown() == 160, "Damage cancels the toll");
        for (int i = 0; i < 159; i++) bell.customServerAiStep();
        helper.assertTrue(bell.action() == 0 && bell.bellCooldown() == 1, "No early retry");
        bell.customServerAiStep();
        helper.assertTrue(bell.action() == 30, "Bell can be raised again after eight seconds");
        for (int i = 0; i < 30; i++) bell.customServerAiStep();
        helper.assertTrue(bell.bellCooldown() == 160 && bell.ticksSinceRing() == 0
                && target.getHealth() == 50, "Completed toll starts cooldown without damage");

        var spear = MaledictEntities.PRIEST.get().create(realm);
        var tag = new net.minecraft.nbt.CompoundTag();
        spear.addAdditionalSaveData(tag);
        tag.putBoolean("Spear", true);
        spear.readAdditionalSaveData(tag);
        spear.moveTo(pos, 0, 0);
        target.moveTo(pos.south(3), 0, 0);
        spear.setTarget(target);
        spear.customServerAiStep();
        helper.assertTrue(spear.action() == 12, "Aim at three blocks");
        target.moveTo(pos.east(2), 0, 0);
        for (int i = 0; i < 12; i++) spear.customServerAiStep();
        helper.assertTrue(spear.action() == -10 && target.getHealth() == 50, "Sidestep avoids locked thrust");
        for (int i = 0; i < 10; i++) spear.customServerAiStep();
        helper.assertTrue(spear.action() == 0, "Recover for half a second");
        for (int i = 0; i < 13; i++) spear.customServerAiStep();
        helper.assertTrue(target.getHealth() == 30 && spear.action() == -10 && spear.bellCooldown() == 0,
                "Re-aimed spear strikes once for twenty without ringing");
    }

    private static void verifySmith(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        var smith = MaledictEntities.SMITH.get().create(realm);
        helper.assertTrue(smith.getMaxHealth() == 100 && smith.getArmorValue() == 20,
                "smith combat attributes");
        var cow = combatTarget(realm);
        smith.moveTo(pos, 0, 0);
        cow.moveTo(pos.south(2), 0, 0);
        smith.setTarget(cow);
        smith.customServerAiStep();
        helper.assertTrue(smith.stroke() == 20 && !smith.working(), "Smith plants its feet and aims");
        cow.moveTo(pos.east(2), 0, 0);
        for (int i = 0; i < 20; i++) smith.customServerAiStep();
        helper.assertTrue(cow.getHealth() == cow.getMaxHealth() && smith.stroke() == -16,
                "Sidestepping avoids the locked blow but still triggers recovery");
        for (int i = 0; i < 16; i++) smith.customServerAiStep();
        helper.assertTrue(smith.stroke() == 0, "Recovery lasts sixteen ticks");
        smith.customServerAiStep();
        for (int i = 0; i < 19; i++) smith.customServerAiStep();
        helper.assertTrue(cow.getHealth() == cow.getMaxHealth() && smith.stroke() == 1, "No early damage");
        smith.customServerAiStep();
        helper.assertTrue(cow.getHealth() == cow.getMaxHealth() - 32 && smith.stroke() == -16,
                "One hit on the twentieth tick");
        cow.moveTo(pos.east(13), 0, 0);
        for (int i = 0; i < 17; i++) smith.customServerAiStep();
        helper.assertTrue(smith.getTarget() == null && smith.working(), "Smith resumes work when the target leaves");
    }

    private static ServerPlayer notesReader(ServerLevel realm, String name) {
        var profile = new GameProfile(UUID.randomUUID(), name);
        var player = new ServerPlayer(realm.getServer(), realm, profile, net.minecraft.server.level.ClientInformation.createDefault());
        player.connection = new FakePlayer(realm, profile).connection;
        player.initInventoryMenu();
        return player;
    }

    private static ChestBlockEntity notesChest(ServerLevel realm, BlockPos pos, ResourceKey<LootTable> table, ServerPlayer opener) {
        var chest = new ChestBlockEntity(pos, Blocks.CHEST.defaultBlockState());
        chest.setLevel(realm);
        chest.setLootTable(table, 123L);
        chest.unpackLootTable(opener);
        return chest;
    }

    private static void verifyNotes(GameTestHelper helper, ServerLevel realm, BlockPos pos,
                                    ServerPlayer reader, ServerPlayer other, String kind, ResourceKey<LootTable> table) {
        var advancement = realm.getServer().getAdvancements().get(
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, kind + "_notes"));
        helper.assertTrue(advancement != null, "Missing notes advancement for " + kind);
        var progress = reader.getAdvancements().getOrStartProgress(advancement);
        var first = notesChest(realm, pos, table, reader);
        helper.assertTrue(!progress.isDone() && first.countItem(Items.WRITTEN_BOOK) == 1,
                "Opening the chest or taking other books must not unlock " + kind);
        for (int slot = 0; slot < first.getContainerSize(); slot++) {
            if (first.getItem(slot).is(Items.WRITTEN_BOOK)) reader.getInventory().add(first.removeItemNoUpdate(slot));
        }
        reader.inventoryMenu.broadcastChanges();
        helper.assertTrue(progress.isDone(), "Taking the notes awards the advancement for " + kind);
        reader.getInventory().clearContent();
        reader.inventoryMenu.broadcastChanges();
        var repeat = notesChest(realm, pos, table, reader);
        repeat.unpackLootTable(other);
        helper.assertTrue(repeat.countItem(Items.WRITTEN_BOOK) == 0 && !repeat.isEmpty(),
                "The shared chest keeps its supplies and does not reroll for another player at " + kind);
        helper.assertTrue(notesChest(realm, pos, table, other).countItem(Items.WRITTEN_BOOK) == 1
                        && notesChest(realm, pos, table, null).countItem(Items.WRITTEN_BOOK) == 1,
                "Other players and automation still find notes in fresh chests at " + kind);
    }

    private static void verifyRemnant(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        var brick = pos.offset(5, -1, 5);
        var neighbor = brick.west();
        helper.assertTrue(realm.isEmptyBlock(brick) && realm.isEmptyBlock(neighbor) && realm.isEmptyBlock(brick.above()),
                "Remnant fixtures need clear space");
        var stone = MalumBlocks.TAINTED_ROCK_BRICKS.get().defaultBlockState();
        try {
            helper.assertTrue(!MindlessRemnant.nearMasonry(realm, pos), "Open ground cannot spawn remnants");
            realm.setBlock(brick, stone, 2);
            helper.assertTrue(!VoicelessPriest.nearRite(realm, pos), "Ordinary masonry is not a failed rite");
            helper.assertTrue(!MindlessRemnant.nearMasonry(realm, pos), "A lone brick is not a ruin");
            realm.setBlock(neighbor, MalumBlocks.RUNIC_TAINTED_ROCK_BRICKS.get().defaultBlockState(), 2);
            helper.assertTrue(VoicelessPriest.nearRite(realm, pos), "Runic paving identifies the rite");
            helper.assertTrue(MindlessRemnant.nearMasonry(realm, pos), "A ruined courtyard supports remnants");
            realm.setBlock(neighbor, Blocks.AIR.defaultBlockState(), 2);
            realm.setBlock(brick.above(), Blocks.CHEST.defaultBlockState(), 2);
            helper.assertTrue(MindlessRemnant.nearMasonry(realm, pos), "Abandoned dig chest supports remnants");
            var reader = notesReader(realm, "NotesReader");
            var other = notesReader(realm, "NotesVisitor");
            verifyNotes(helper, realm, brick.above(), reader, other, "dig", BlightedRemnantFeature.DIG_LOOT);
            verifyNotes(helper, realm, brick.above(), reader, other, "rite", BlightedRemnantFeature.RITE_LOOT);
            verifyNotes(helper, realm, brick.above(), reader, other, "station", AbandonedWellStationFeature.LOOT);
        } finally {
            realm.setBlock(brick.above(), Blocks.AIR.defaultBlockState(), 2);
            realm.setBlock(neighbor, Blocks.AIR.defaultBlockState(), 2);
            realm.setBlock(brick, Blocks.AIR.defaultBlockState(), 2);
        }
        var mob = MaledictEntities.REMNANT.get().create(realm);
        mob.moveTo(pos, 0, 0);
        mob.finalizeSpawn(realm, realm.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null);
        helper.assertTrue(mob.getMaxHealth() == 60 && mob.getArmorValue() == 10
                        && mob.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) == 13
                        && mob.getMainHandItem().is(Items.IRON_PICKAXE)
                        && mob.getMainHandItem().getDamageValue() == 187, "Remnant starts with its old tool");
        helper.assertTrue(com.sammy.malum.core.systems.spirit.EntitySpiritDropData.getSpiritData(mob).orElseThrow().getTotalSpirits() == 2,
                "Remnant now yields two spirits");
    }
}
