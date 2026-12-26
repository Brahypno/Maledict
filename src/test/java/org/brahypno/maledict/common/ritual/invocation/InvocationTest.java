package org.brahypno.maledict.common.ritual.invocation;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import com.sammy.malum.common.block.curiosities.totem.TotemPoleBlockEntity;
import com.sammy.malum.registry.common.block.BlockRegistry;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;
import org.brahypno.maledict.common.ritual.invocation.InvocationDefinition;
import org.brahypno.maledict.common.ritual.invocation.InvocationLedger;
import org.brahypno.maledict.common.ritual.invocation.InvocationRite;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.common.ritual.offering.OfferingPedestal;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.test.GameTestScene;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class InvocationTest {
    @Test
    void definitionRoundTripPreservesItsMediumAndRejectsUnknownPolicies() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("maledict", "invocation/test");
        for (var profile : InvocationDefinition.Profile.values()) {
            var definition = new InvocationDefinition(id, ResourceLocation.fromNamespaceAndPath("minecraft", "shulker"),
                                                      "default", true, profile, 0xB28DD1);
            assertEquals(definition, InvocationDefinition.fromJson(id, definition.toJson()));
            var serializer = new InvocationDefinition.Serializer();
            FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                serializer.toNetwork(buffer, definition);
                assertEquals(definition, serializer.fromNetwork(id, buffer));
                assertEquals(0, buffer.readableBytes());
            }
            finally {
                buffer.release();
            }
        }
        assertThrows(JsonSyntaxException.class, () -> InvocationDefinition.fromJson(id, JsonParser.parseString(
                "{\"entity\":\"minecraft:shulker\",\"medium\":\"any_wood\",\"spawn_profile\":\"ground\"}").getAsJsonObject()));
        assertThrows(JsonSyntaxException.class, () -> InvocationDefinition.fromJson(id, JsonParser.parseString(
                "{\"entity\":\"minecraft:shulker\",\"medium\":\"soulwood\",\"spawn_profile\":\"arbitrary_nbt\"}").getAsJsonObject()));
    }

    @GameTest(template = "test_empty", batch = "invocation", timeoutTicks = 270)
    public static void paysOnRightClickAndCompletesOnceAfterChangingHands(GameTestHelper helper) {
        var scene = new GameTestScene(helper);
        var base = arena(helper, scene, 0);
        FakePlayer player = player(helper, base, "sniffer", 2);
        click(helper, player, base, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.getMainHandItem().getCount() == 1 && base.isActiveOrAssembling(),
                          "The initial right-click must consume one sigil immediately");
        click(helper, player, base, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.OFF_HAND, InvocationSigilItem.create("sniffer"));
        click(helper, player, base, InteractionHand.OFF_HAND);
        helper.assertTrue(player.getMainHandItem().getCount() == 1 && player.getOffhandItem().getCount() == 1,
                          "Repeated and offhand interactions must not pay again");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        List<Mob> summoned = new java.util.ArrayList<>();
        Consumer<EntityJoinLevelEvent> observe = event -> {
            if (event.getLevel() == helper.getLevel() && event.getEntity() instanceof Mob mob
                && mob.getType() == EntityType.SNIFFER && area(base).contains(mob.position())) {
                summoned.add(mob);
                scene.track(mob);
            }
        };
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, observe);
        scene.onCleanup(() -> MinecraftForge.EVENT_BUS.unregister(observe));
        helper.runAfterDelay(110, () -> {
            assertDry(helper, base.getBlockPos());
            helper.assertTrue(summoned.size() == 1 && summoned.get(0).isAddedToWorld(),
                    "Real Malum assembly must create one sniffer after switching hands: joins=" + summoned.size()
                            + ", refunds=" + drops(helper, base).size() + ", totem=" + base.state);
            InvocationLedger.get(helper.getLevel()).complete(helper.getLevel(), base);
            helper.assertTrue(summoned.size() == 1
                              && !InvocationLedger.get(helper.getLevel()).contains(base.getBlockPos()), "A completed rite cannot pay out again");
            helper.assertTrue(helper.getLevel().getBlockEntity(base.getBlockPos()) == base
                              && helper.getLevel().getBlockEntity(base.getBlockPos().above(4)) instanceof TotemPoleBlockEntity,
                              "Ordinary summons must preserve the totem");
            summoned.get(0).discard();
            var table = pedestal(helper, scene, base);
            var handler = table.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
            player.setItemInHand(InteractionHand.MAIN_HAND, InvocationSigilItem.create("allay"));
            click(helper, player, base, InteractionHand.MAIN_HAND);
            helper.assertTrue(!base.isActiveOrAssembling() && !player.getMainHandItem().isEmpty(),
                    "An empty center must not fall back to a held sigil");
            handler.insertItem(0, InvocationSigilItem.create("sniffer").copyWithCount(2), false);
            click(helper, player, base, InteractionHand.MAIN_HAND);
            helper.assertTrue(base.getBlockPos().equals(table.owner()) && table.stack().getCount() == 2
                    && handler.extractItem(0, 1, false).isEmpty()
                    && !handler.insertItem(0, InvocationSigilItem.create("sniffer"), false).isEmpty(),
                    "Cached automation must respect the reservation without prepayment");
            BlockPos other = base.getBlockPos().north(4);
            scene.setBlock(other, BlockRegistry.RUNEWOOD_TOTEM_BASE.get().defaultBlockState());
            for (int i = 1; i <= 4; i++) {
                scene.setBlock(other.above(i), BlockRegistry.RUNEWOOD_TOTEM_POLE.get().defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
                ((TotemPoleBlockEntity) helper.getLevel().getBlockEntity(other.above(i))).type = InvocationRite.get().spirits.get(i - 1);
            }
            var rival = (TotemBaseBlockEntity) helper.getLevel().getBlockEntity(other);
            FakePlayer second = player(helper, rival, "sniffer", 1);
            click(helper, second, rival, InteractionHand.MAIN_HAND);
            helper.assertTrue(!rival.isActiveOrAssembling() && !second.getMainHandItem().isEmpty()
                    && base.getBlockPos().equals(table.owner()), "Another totem cannot steal a reserved center");
        });
        helper.runAfterDelay(220, () -> {
            var table = (OfferingPedestal) helper.getLevel().getBlockEntity(base.getBlockPos().north(2));
            helper.assertTrue(summoned.size() == 2 && table.stack().getCount() == 1 && table.owner() == null
                    && !player.getMainHandItem().isEmpty(), "A pedestal summon must spend only one stored sigil");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            click(helper, player, base, InteractionHand.MAIN_HAND);
            helper.assertTrue(table.owner() != null, "The empty-hand path must start a second assembly");
            scene.setBlock(base.getBlockPos().above(4), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        });
        helper.runAfterDelay(230, () -> {
            var table = (OfferingPedestal) helper.getLevel().getBlockEntity(base.getBlockPos().north(2));
            helper.assertTrue(table.owner() == null && table.stack().getCount() == 1 && drops(helper, base).isEmpty(),
                    "An interrupted offering must unlock without making a refund");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", batch = "invocation", timeoutTicks = 160)
    public static void changingThePolesStopsAssemblyAndAnUnpaidRestartCannotSummon(GameTestHelper helper) {
        var base = arena(helper, new GameTestScene(helper), 1);
        FakePlayer player = player(helper, base, "allay", 1);
        click(helper, player, base, InteractionHand.MAIN_HAND);
        var pole = (TotemPoleBlockEntity) helper.getLevel().getBlockEntity(base.getBlockPos().above());
        pole.type = com.sammy.malum.registry.common.SpiritTypeRegistry.WICKED_SPIRIT;
        helper.runAfterDelay(15, () -> {
            helper.assertTrue(!base.isActiveOrAssembling() && drops(helper, base).size() == 1,
                              "Changing spirits must stop the original assembly as well as refunding payment");
            pole.type = InvocationRite.get().spirits.get(0);
            click(helper, player, base, InteractionHand.MAIN_HAND);
        });
        helper.runAfterDelay(125, () -> {
            helper.assertTrue(mobs(helper, base, EntityType.ALLAY).isEmpty() && drops(helper, base).size() == 1,
                              "An empty-hand restart after refund must not produce a creature or another refund");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", batch = "invocation", timeoutTicks = 270)
    public static void cancelledMobJoinRefundsAndCancelledDropWaitsForRetry(GameTestHelper helper) {
        var scene = new GameTestScene(helper);
        var base = arena(helper, scene, 2);
        FakePlayer player = player(helper, base, "sniffer", 1);
        AtomicBoolean allowDrop = new AtomicBoolean(false);
        AtomicBoolean blockedSniffer = new AtomicBoolean(false);
        Consumer<EntityJoinLevelEvent> deny = event -> {
            if (event.getLevel() != helper.getLevel() || !area(base).contains(event.getEntity().position()))
                return;
            if (event.getEntity().getType() == EntityType.SNIFFER) {
                blockedSniffer.set(true);
                event.setCanceled(true);
            } else if (event.getEntity() instanceof ItemEntity item
                    && item.getItem().is(MaledictItems.INVOCATION_SIGIL.get()) && !allowDrop.get()) {
                event.setCanceled(true);
            }
        };
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, deny);
        scene.onCleanup(() -> MinecraftForge.EVENT_BUS.unregister(deny));
        click(helper, player, base, InteractionHand.MAIN_HAND);
        helper.runAfterDelay(110, () -> {
            assertDry(helper, base.getBlockPos());
            helper.assertTrue(blockedSniffer.get(), "The sniffer must reach the join event for the cancellation test");
            helper.assertTrue(mobs(helper, base, EntityType.SNIFFER).isEmpty() && drops(helper, base).isEmpty()
                              && InvocationLedger.get(helper.getLevel()).contains(base.getBlockPos()),
                              "Cancelled mob and item joins must leave a pending refund");
            allowDrop.set(true);
        });
        helper.runAfterDelay(130, () -> {
            helper.assertTrue(drops(helper, base).size() == 1 && mobs(helper, base, EntityType.SNIFFER).isEmpty()
                              && !InvocationLedger.get(helper.getLevel()).contains(base.getBlockPos()),
                              "Once the item join is allowed, exactly one physical refund must complete");
            blockedSniffer.set(false);
            var table = pedestal(helper, scene, base);
            table.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new)
                    .insertItem(0, InvocationSigilItem.create("sniffer"), false);
            click(helper, player, base, InteractionHand.MAIN_HAND);
        });
        helper.runAfterDelay(245, () -> {
            var table = (OfferingPedestal) helper.getLevel().getBlockEntity(base.getBlockPos().north(2));
            helper.assertTrue(blockedSniffer.get() && table.owner() == null && table.stack().getCount() == 1
                    && drops(helper, base).size() == 1 && !InvocationLedger.get(helper.getLevel()).contains(base.getBlockPos()),
                    "A refused pedestal spawn must leave the sigil in place with no new refund");
            helper.succeed();
        });
    }

    private static OfferingPedestal pedestal(GameTestHelper helper, GameTestScene scene, TotemBaseBlockEntity base) {
        BlockPos pos = base.getBlockPos().north(2);
        scene.setBlock(pos, MaledictBlocks.OFFERING_PEDESTAL.get().defaultBlockState());
        var table = (OfferingPedestal) helper.getLevel().getBlockEntity(pos);
        IItemHandler handler = table.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
        scene.onCleanup(() -> handler.extractItem(0, 16, false));
        return table;
    }

    private static TotemBaseBlockEntity arena(GameTestHelper helper, GameTestScene scene, int layer) {
        // Adjacent tests can share X/Z. Keep their volumes apart vertically above natural terrain.
        BlockPos pos = helper.absolutePos(new BlockPos(2, 0, 2)).atY(240 + layer * 16);
        scene.onCleanup(() -> {
            var ledger = InvocationLedger.get(helper.getLevel());
            // These entries represent fixture items. Drop any unfinished entries along with the scene.
            if (ledger.contains(pos)) ledger.abandonUnpaid(pos);
        });
        scene.platform(pos, 7, 7, 1, 7);
        assertDry(helper, pos);
        scene.setBlock(pos, BlockRegistry.RUNEWOOD_TOTEM_BASE.get().defaultBlockState());
        TotemBaseBlockEntity base = (TotemBaseBlockEntity) helper.getLevel().getBlockEntity(pos);
        for (int index = 0; index < 4; index++) {
            BlockPos at = pos.above(index + 1);
            scene.setBlock(at, BlockRegistry.RUNEWOOD_TOTEM_POLE.get().defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            ((TotemPoleBlockEntity) helper.getLevel().getBlockEntity(at)).type = InvocationRite.get().spirits.get(index);
        }
        scene.onCleanup(() -> drops(helper, base).forEach(ItemEntity::discard));
        return base;
    }

    private static void assertDry(GameTestHelper helper, BlockPos base) {
        for (var pos : BlockPos.betweenClosed(base.offset(-3, 0, -6), base.offset(3, 2, 0))) {
            helper.assertTrue(helper.getLevel().getFluidState(pos).isEmpty(), "Invocation landing space has fluid at " + pos);
        }
    }

    private static FakePlayer player(GameTestHelper helper, TotemBaseBlockEntity base, String target, int count) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "Invocation")) {
            @Override
            public void displayClientMessage(Component message, boolean overlay) {}
        };
        player.moveTo(base.getBlockPos().getX() + 5.5D, base.getBlockPos().getY(), base.getBlockPos().getZ() + .5D);
        player.setItemInHand(InteractionHand.MAIN_HAND, InvocationSigilItem.create(target).copyWithCount(count));
        return player;
    }

    private static void click(GameTestHelper helper, FakePlayer player, TotemBaseBlockEntity base, InteractionHand hand) {
        var hit = new BlockHitResult(Vec3.atCenterOf(base.getBlockPos()), Direction.NORTH, base.getBlockPos(), false);
        player.gameMode.useItemOn(player, helper.getLevel(), player.getItemInHand(hand), hand, hit);
    }

    private static AABB area(TotemBaseBlockEntity base) {
        return new AABB(base.getBlockPos()).inflate(7, 5, 7);
    }

    private static List<Mob> mobs(GameTestHelper helper, TotemBaseBlockEntity base, EntityType<?> type) {
        return helper.getLevel().getEntitiesOfClass(Mob.class, area(base), mob -> mob.getType() == type);
    }

    private static List<ItemEntity> drops(GameTestHelper helper, TotemBaseBlockEntity base) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, area(base), item -> item.getItem().is(MaledictItems.INVOCATION_SIGIL.get()));
    }
}
