package org.brahypno.maledict.common.entity.vicissitude.curio;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import org.brahypno.maledict.registry.MaledictItems;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossStage;
import org.brahypno.maledict.common.entity.vicissitude.curio.VicissitudeCurioLedger;
import org.brahypno.maledict.common.entity.vicissitude.curio.VicissitudeCurioReturns;
import org.brahypno.maledict.registry.MaledictEntities;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Uses real Curios inventories, validation, equipment events and slot modifiers in Forge.
 */
@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class VicissitudeCurioReturnsTest {
    @GameTest(template = "test_empty")
    public static void manyFullSlotsReturnEveryStackToItsExactPosition(GameTestHelper helper) {
        Fixture f = new Fixture(helper, Map.of("charm", 32, "head", 32, "belt", 32,
                                               "ring", 64, "necklace", 32, "hands", 32, "bracelet", 32));
        f.fillEquipment();
        f.fillBackpack();
        List<VicissitudeCurioLedger.Entry> original = f.snapshot();
        helper.assertTrue(original.size() == 256, "Fixture must actually equip 256 distinct curios");
        var cosmetic = marked("cosmetic");
        f.inventory.getCurios().get("head").getCosmeticStacks().setStackInSlot(17, cosmetic.copy());
        List<VicissitudeCurioLedger.Entry> taken = VicissitudeCurioReturns.confiscate(f.player);
        f.equalEntries(original, taken);
        f.assertEquipmentEmpty();
        f.ledger.addAll(f.player.getUUID(), taken);
        helper.assertTrue(VicissitudeCurioReturns.deliverAll(f.player), "Full backpack must not prevent return to original empty slots");
        f.assertOriginalPositions(original);
        helper.assertTrue(ItemStack.matches(cosmetic, f.inventory.getCurios().get("head").getCosmeticStacks().getStackInSlot(17)),
                          "Cosmetic slot must stay untouched");
        helper.assertTrue(VicissitudeCurioReturns.deliverAll(f.player), "Repeated delivery must remain empty");
        f.assertOriginalPositions(original);
        f.assertBackpackStillFull();
        f.assertNoDrops();
        helper.succeed();
    }

    @GameTest(template = "test_empty", timeoutTicks = 20)
    public static void nestedProvidersRebuildSlotsBeforeTheirOriginalContentsReturn(GameTestHelper helper) {
        // Dependents are visited before providers, so this cannot pass by relying on map order.
        LinkedHashMap<String, Integer> slots = new LinkedHashMap<>();
        slots.put("belt", 1);
        slots.put("head", 1);
        slots.put("charm", 8);
        Fixture f = new Fixture(helper, slots);
        f.equip("charm", 6, provider("charm-provider", "charm", "head", 12));
        f.tickCurios();
        helper.assertTrue(f.size("head") == 13, "Equipped charm must create twelve real head slots");
        f.equip("head", 11, provider("head-provider", "head", "belt", 9));
        f.tickCurios();
        helper.assertTrue(f.size("belt") == 10, "Equipped head curio must create nine real belt slots");
        f.fillEquipment();
        f.tickCurios();
        f.fillBackpack();
        List<VicissitudeCurioLedger.Entry> original = f.snapshot();
        helper.assertTrue(original.size() == 31, "All base and nested slots must be filled");
        List<VicissitudeCurioLedger.Entry> taken = VicissitudeCurioReturns.confiscate(f.player);
        f.equalEntries(original, taken);
        f.assertEquipmentEmpty();
        f.tickCurios();
        helper.assertTrue(f.size("head") == 1 && f.size("belt") == 1, "Unequipping providers must actually remove their slots");
        // A saved ledger can contain dependent items before the providers they need.
        Collections.reverse(taken);
        f.ledger.addAll(f.player.getUUID(), taken);
        f.roundTripLedger();
        VicissitudeCurioReturns.deliverAll(f.player);
        helper.runAtTickTime(2, () -> {
            f.tickCurios();
            VicissitudeCurioReturns.deliverAll(f.player);
        });
        helper.runAtTickTime(4, () -> {
            f.tickCurios();
            helper.assertTrue(VicissitudeCurioReturns.deliverAll(f.player), "Providers and dependents must all return after equipment settles");
            f.tickCurios();
            helper.assertTrue(f.size("head") == 13 && f.size("belt") == 10, "Nested slot counts must be rebuilt exactly once");
            f.assertOriginalPositions(original);
            f.assertBackpackStillFull();
            f.assertNoDrops();
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", batch = "curio_blocked", timeoutTicks = 20)
    public static void blockedChestPlacementKeepsSavedDebtUntilSpaceBecomesAvailable(GameTestHelper helper) {
        Fixture f = new Fixture(helper, Map.of("head", 1));
        f.equip("head", 0, marked("occupant"));
        f.fillBackpack();
        UUID encounter = UUID.randomUUID();
        BlockPos site = helper.absolutePos(new BlockPos(2, 2, 2));
        List<VicissitudeCurioLedger.Entry> owed = entries("blocked-box", 28);
        VicissitudeCurioReturns.retain(helper.getLevel(), f.player.getUUID(), owed, encounter);
        VicissitudeCurioReturns.finishEncounter(helper.getLevel(), encounter, site);
        Map<BlockPos, BlockState> restore = new LinkedHashMap<>();
        for (BlockPos pos : BlockPos.betweenClosed(site.offset(-4, -1, -4), site.offset(4, 1, 4))) {
            restore.put(pos.immutable(), helper.getLevel().getBlockState(pos));
            helper.getLevel().setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
        }
        VicissitudeCurioReturns.deliverAll(f.player);
        helper.runAtTickTime(2, () -> {
            f.tickCurios();
            helper.assertTrue(!VicissitudeCurioReturns.deliverAll(f.player), "No available chest location must retain every item");
            helper.assertTrue(f.ledger.entries(f.player.getUUID()).size() == 28 && chestContents(helper, site).isEmpty(),
                              "Failed placement must not remove debt or overwrite blocks");
            BlockPos barrelPos = site.above(3).east();
            restore.put(barrelPos, helper.getLevel().getBlockState(barrelPos));
            helper.getLevel().setBlock(barrelPos, Blocks.AIR.defaultBlockState(), 3);
            f.player.setPos(site.above(3).getCenter());
            VicissitudeCurioReturns.deliverAll(f.player);
            helper.assertTrue(helper.getLevel().getBlockEntity(barrelPos) instanceof BarrelBlockEntity barrel
                    && barrel.getItem(0).is(MaledictItems.CURIO_RETURN_TOKEN.get()), "A full backpack needs a token barrel");
            var saved = VicissitudeCurioLedger.load(f.ledger.save(new CompoundTag()));
            helper.assertTrue(saved.hasTokenBarrel(f.player.getUUID()), "The barrel must only be issued once across reloads");
            ((BarrelBlockEntity) helper.getLevel().getBlockEntity(barrelPos)).clearContent();
            helper.getLevel().setBlock(barrelPos, Blocks.AIR.defaultBlockState(), 3);
            VicissitudeCurioReturns.deliverAll(f.player);
            helper.assertTrue(helper.getLevel().isEmptyBlock(barrelPos), "Do not replace a collected barrel");
            f.roundTripLedger();
            helper.getLevel().setBlock(site, Blocks.AIR.defaultBlockState(), 3);
            helper.getLevel().setBlock(site.above(), Blocks.AIR.defaultBlockState(), 3);
            helper.assertTrue(VicissitudeCurioReturns.deliverAll(f.player), "Freeing two locations must deliver twenty-eight entries into two chests");
            List<ItemStack> boxed = chestContents(helper, site);
            helper.assertTrue(boxed.size() == 28, "Every saved entry must survive placement failure and retry");
            for (var entry : owed)
                helper.assertTrue(boxed.stream().filter(stack -> ItemStack.matches(stack, entry.stack())).count() == 1,
                                  "Retry must retain each entry's full NBT exactly once");
            f.assertBackpackStillFull();
            var finalEntry = entries("last-slot", 1).get(0);
            f.ledger.addAll(f.player.getUUID(), List.of(finalEntry));
            var token = new ItemStack(MaledictItems.CURIO_RETURN_TOKEN.get());
            f.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, token);
            var result = token.use(helper.getLevel(), f.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            helper.assertTrue(ItemStack.matches(result.getObject(), finalEntry.stack())
                    && ItemStack.matches(f.player.getMainHandItem(), finalEntry.stack()),
                    "Claiming into the last slot must return the real stack in hand");
            restore.forEach((pos, state) -> {
                if (helper.getLevel().getBlockEntity(pos) instanceof ChestBlockEntity chest)
                    chest.clearContent();
                helper.getLevel().setBlock(pos, state, 3);
            });
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 40)
    public static void oneDamageBatchReleasesOneItemAndNextBatchRestoresItsProvider(GameTestHelper helper) {
        Fixture f = new Fixture(helper, Map.of("head", 1, "charm", 1));
        f.fillBackpack();
        ItemStack dependent = marked("earned-head-4"), provider = provider("earned-provider", "charm", "head", 8);
        FirstVicissitudeBossEntity boss = spawnWithHeld(helper, f.player.getUUID(), List.of(
                new VicissitudeCurioLedger.Entry("head", 4, dependent), new VicissitudeCurioLedger.Entry("charm", 0, provider)), "extreme");
        DamageSource source = boss.damageSources().indirectMagic(null, f.player);
        DamageEvents events = new DamageEvents(boss);
        int[] channels = {0};
        helper.assertTrue(boss.getHealth() == 1500, "Registered extreme encounter must really have its authored health pool");
        float[] finalDamage = {6, 14, 14};
        events.damage = event -> event.setAmount(finalDamage[channels[0]++]);
        float initialHealth = boss.getHealth();
        MinecraftForge.EVENT_BUS.register(events);
        try {
            helper.assertTrue(boss.hurt(source, 6), "First channel must reach actual damage resolution");
            helper.assertTrue(Math.abs(boss.getHealth() - (initialHealth - 6)) < 0.001F, "First channel must debit six health");
            helper.assertTrue(boss.hurt(source, 14), "Larger same-tick channel must be accepted");
            helper.assertTrue(Math.abs(boss.getHealth() - (initialHealth - 14)) < 0.001F,
                              "Larger channel must top the batch up to fourteen; actual loss=" + (initialHealth - boss.getHealth())
                              + ", maximum health=" + boss.getMaxHealth());
            helper.assertTrue(boss.hurt(source, 14), "Repeated equal channel must also resolve");
        }
        finally {
            MinecraftForge.EVENT_BUS.unregister(events);
        }
        helper.assertTrue(channels[0] == 3 && Math.abs(boss.getHealth() - (initialHealth - 14)) < 0.001F,
                          "Three actual final-damage events must cost fourteen health in total");
        helper.assertTrue(f.ledger.entries(f.player.getUUID()).size() == 1
                          && heldCount(boss) == 1 && f.stack("charm", 0).isEmpty(),
                          "The whole batch must release only its first item, leaving the provider held");
        helper.runAtTickTime(2, () -> {
            f.tickCurios();
            helper.assertTrue(!VicissitudeCurioReturns.deliverAll(f.player) && f.size("head") == 1,
                              "Equipment updates must not release the still boss-held provider");
        });
        helper.runAtTickTime(22, () -> {
            f.player.setPos(boss.position());
            helper.assertTrue(boss.hurt(source, 6), "Next batch must become eligible after the real damage cooldown");
            helper.assertTrue(heldCount(boss) == 0 && ItemStack.matches(provider, f.stack("charm", 0)),
                              "Only the next batch may release the provider into its original charm slot");
        });
        helper.runAtTickTime(24, () -> {
            f.tickCurios();
            helper.assertTrue(f.size("head") == 9 && VicissitudeCurioReturns.deliverAll(f.player),
                              "Earned provider must permit the previously blocked item to return during combat");
            helper.assertTrue(ItemStack.matches(dependent, f.stack("head", 4)), "Dependent must return to head[4], never another slot");
            f.assertBackpackStillFull();
            f.assertNoDrops();
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
            helper.succeed();
        });
    }

    private static FirstVicissitudeBossEntity spawnWithHeld(
            GameTestHelper helper, UUID owner,
            List<VicissitudeCurioLedger.Entry> held) {
        return spawnWithHeld(helper, owner, held, "complete");
    }

    private static FirstVicissitudeBossEntity spawnWithHeld(
            GameTestHelper helper, UUID owner,
            List<VicissitudeCurioLedger.Entry> held, String difficulty) {
        CompoundTag setup = new CompoundTag();
        setup.putByte("VicissitudeStage", (byte) VicissitudeBossStage.PHASE_TWO.ordinal());
        setup.putBoolean("PhaseTwoReached", true);
        setup.putString("VicissitudeDifficulty", difficulty);
        ListTag items = new ListTag();
        for (var entry : held) {
            CompoundTag item = new CompoundTag();
            item.putString("Slot", entry.slotIdentifier());
            item.putInt("Index", entry.slotIndex());
            item.put("Stack", entry.stack().save(new CompoundTag()));
            items.add(item);
        }
        CompoundTag player = new CompoundTag();
        player.putUUID("Player", owner);
        player.put("Items", items);
        ListTag players = new ListTag();
        players.add(player);
        setup.put("ConfiscatedCurios", players);
        FirstVicissitudeBossEntity boss = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
        boss.readAdditionalSaveData(setup);
        boss.setPos(helper.absolutePos(new BlockPos(1, 2, 1)).getCenter());
        helper.assertTrue(helper.getLevel().addFreshEntity(boss), "Registered encounter must join the real level");
        return boss;
    }

    private static int heldCount(FirstVicissitudeBossEntity boss) {
        ListTag players = boss.saveWithoutId(new CompoundTag()).getList("ConfiscatedCurios", 10);
        int count = 0;
        for (int i = 0; i < players.size(); i++)
            count += players.getCompound(i).getList("Items", 10).size();
        return count;
    }

    private static List<VicissitudeCurioLedger.Entry> entries(String prefix, int count) {
        List<VicissitudeCurioLedger.Entry> entries = new ArrayList<>();
        for (int index = 0; index < count; index++)
            entries.add(new VicissitudeCurioLedger.Entry("head", index, marked(prefix + ":" + index)));
        return entries;
    }

    private static List<ItemStack> chestContents(GameTestHelper helper, BlockPos site) {
        List<ItemStack> contents = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(site.offset(-4, -1, -4), site.offset(4, 1, 4)))
            if (helper.getLevel().getBlockEntity(pos) instanceof ChestBlockEntity chest)
                for (int index = 0; index < chest.getContainerSize(); index++)
                    if (!chest.getItem(index).isEmpty())
                        contents.add(chest.getItem(index).copy());
        return contents;
    }

    public static final class DamageEvents {
        private final FirstVicissitudeBossEntity boss;
        Consumer<LivingHurtEvent> hurt = event -> {};
        Consumer<LivingDamageEvent> damage = event -> {};

        DamageEvents(FirstVicissitudeBossEntity boss) {this.boss = boss;}

        @SubscribeEvent
        public void hurt(LivingHurtEvent event) {
            if (event.getEntity() == boss)
                hurt.accept(event);
        }

        @SubscribeEvent
        public void damage(LivingDamageEvent event) {
            if (event.getEntity() == boss)
                damage.accept(event);
        }
    }

    private static ItemStack marked(String identity) {
        ItemStack stack = new ItemStack(Items.DIAMOND);
        stack.getOrCreateTag().putString("ReturnIdentity", identity);
        stack.setHoverName(Component.literal(identity));
        stack.enchant(Enchantments.UNBREAKING, 2);
        return stack;
    }

    private static ItemStack provider(String identity, String equippedIn, String grants, int amount) {
        ItemStack stack = marked(identity);
        CuriosApi.addSlotModifier(stack, grants, identity, UUID.randomUUID(), amount,
                                  AttributeModifier.Operation.ADDITION, equippedIn);
        return stack;
    }

    private static final class Fixture {
        final GameTestHelper helper;
        final FakePlayer player;
        final ICuriosItemHandler inventory;
        final VicissitudeCurioLedger ledger;

        Fixture(GameTestHelper helper, Map<String, Integer> sizes) {
            this.helper = helper;
            player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "CurioReturnTest"));
            player.setPos(helper.absolutePos(new BlockPos(2, 2, 2)).getCenter());
            inventory = CuriosApi.getCuriosInventory(player).orElseThrow(() -> new IllegalStateException("Missing real Curios capability"));
            Map<String, ICurioStacksHandler> handlers = new LinkedHashMap<>();
            sizes.forEach((id, size) -> handlers.put(id, new CurioStacksHandler(inventory, id, size,
                                                                                true, true, true, ICurio.DropRule.DEFAULT)));
            inventory.setCurios(handlers);
            ledger = VicissitudeCurioLedger.get(helper.getLevel());
        }

        int size(String id) {return inventory.getCurios().get(id).getStacks().getSlots();}

        ItemStack stack(String id, int index) {return inventory.getCurios().get(id).getStacks().getStackInSlot(index);}

        void equip(String id, int index, ItemStack stack) {
            helper.assertTrue(inventory.getCurios().get(id).getStacks().isItemValid(index, stack), "Fixture item must pass real Curios validation: " + id);
            inventory.setEquippedCurio(id, index, stack.copy());
        }

        void tickCurios() {
            // FakePlayer.tick is a no-op; this is the actual Forge event dispatched by living entity ticks.
            MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
        }

        void fillEquipment() {
            for (String id : inventory.getCurios().keySet())
                for (int index = 0; index < size(id); index++)
                    if (inventory.getCurios().get(id).getStacks().getStackInSlot(index).isEmpty())
                        equip(id, index, marked(id + ":" + index));
        }

        void fillBackpack() {
            for (int index = 0; index < player.getInventory().getContainerSize(); index++)
                player.getInventory().setItem(index, new ItemStack(Items.DIRT, 64));
        }

        List<VicissitudeCurioLedger.Entry> snapshot() {
            List<VicissitudeCurioLedger.Entry> result = new ArrayList<>();
            inventory.getCurios().forEach((id, handler) -> {
                for (int index = 0; index < handler.getStacks().getSlots(); index++) {
                    ItemStack stack = handler.getStacks().getStackInSlot(index);
                    if (!stack.isEmpty())
                        result.add(new VicissitudeCurioLedger.Entry(id, index, stack.copy()));
                }
            });
            return result;
        }

        void equalEntries(List<VicissitudeCurioLedger.Entry> expected, List<VicissitudeCurioLedger.Entry> actual) {
            helper.assertTrue(expected.size() == actual.size(), "Confiscation must capture every equipped stack");
            for (var entry : expected)
                helper.assertTrue(actual.stream().anyMatch(other -> other.slotIdentifier().equals(entry.slotIdentifier())
                                                                    && other.slotIndex() == entry.slotIndex() &&
                                                                    ItemStack.matches(entry.stack(), other.stack())), "Lost original entry: " + entry);
        }

        void assertOriginalPositions(List<VicissitudeCurioLedger.Entry> expected) {
            equalEntries(expected, snapshot());
            helper.assertTrue(!ledger.hasPending(player.getUUID()), "Only completed returns may clear the ledger");
        }

        void assertEquipmentEmpty() {helper.assertTrue(snapshot().isEmpty(), "All equipped stacks must be detached");}

        void assertBackpackStillFull() {
            for (int index = 0; index < player.getInventory().getContainerSize(); index++) {
                ItemStack stack = player.getInventory().getItem(index);
                helper.assertTrue(stack.is(Items.DIRT) && stack.getCount() == 64, "Return must not move curios into the backpack");
            }
        }

        void assertNoDrops() {
            helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                                                                   player.getBoundingBox().inflate(2)).isEmpty(),
                              "Slot shrink/return must not drop confiscated curios");
        }

        void roundTripLedger() {
            var loaded = VicissitudeCurioLedger.load(ledger.save(new CompoundTag()));
            ledger.replace(player.getUUID(), loaded.entries(player.getUUID()));
        }
    }
}
