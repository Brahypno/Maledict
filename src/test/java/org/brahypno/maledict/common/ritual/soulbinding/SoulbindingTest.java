package org.brahypno.maledict.common.ritual.soulbinding;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.common.block.curiosities.totem.TotemBaseBlockEntity;
import com.sammy.malum.common.block.curiosities.totem.TotemPoleBlockEntity;
import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.common.ritual.offering.OfferingPedestal;
import org.brahypno.maledict.common.ritual.soulbinding.*;
import org.brahypno.maledict.compat.maid.MaidBondData;
import org.brahypno.maledict.compat.maid.MaledictMaidBondSavedData;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.test.GameTestScene;
import team.lodestar.lodestone.helpers.DamageTypeHelper;

import java.util.UUID;

/**
 * Soulwood prepares the offered tool. The first eligible kill after retrieval records the victim
 * and exposes a main-hand attribute. Runewood then releases the spirit from the same tool.
 *
 * <p>Forge refuses normal advancement awards for fake players, so the test grants the progress
 * directly; the ritual's own {@link Soulbinding#knows} gate is still exercised.
 */
@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class SoulbindingTest {
    @GameTest(template = "test_empty", batch = "soulbinding", timeoutTicks = 270)
    public static void soulwoodArmsBindsFirstKillAndRunewoodReleases(GameTestHelper helper) {
        helper.assertTrue(SoulbindingRite.get() != null, "the soulbinding rite must be installed");
        TotemBaseBlockEntity soulwood = arena(helper, true, 18);
        final String[] feedback = {""};
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "Soulbinding")) {
            @Override
            public void displayClientMessage(Component message, boolean overlay) {
                feedback[0] = message.getString();
            }
        };
        player.moveTo(soulwood.getBlockPos().getX() + 5.5D, soulwood.getBlockPos().getY(),
                      soulwood.getBlockPos().getZ() + .5D);

        Advancement advancement = helper.getLevel().getServer().getAdvancements()
                                        .getAdvancement(Soulbinding.ADVANCEMENT);
        helper.assertTrue(advancement != null, "the soulbinding advancement must be loaded");
        // Forge deliberately refuses PlayerAdvancements#award for fake players.
        player.getAdvancements().getOrStartProgress(advancement).grantProgress("impossible");
        helper.assertTrue(Soulbinding.knows(player), "the advancement must read back as known");
        helper.assertTrue(SoulbindingRite.matches(helper.getLevel(), soulwood),
                          "the built poles must match the rite");

        // 音效解析顺序：显式表优先于受击声。铁傀儡既在表里、又有自己的受击声，
        // 解析结果必须是攻击声——反过来就说明顺序被写成了"先受击、最后攻击"。
        IronGolem golem = EntityType.IRON_GOLEM.create(helper.getLevel());
        helper.assertTrue(golem != null, "the iron golem must be creatable");
        DamageSource probe = DamageTypeHelper.create(helper.getLevel(), DamageTypes.MAGIC, player);
        helper.assertTrue(ResourceLocation.fromNamespaceAndPath("minecraft", "entity.iron_golem.attack")
                                          .equals(SoulbindingSoundResolver.resolve(golem, probe)),
                          "the explicit table must win over the hurt sound for a tabled creature; got "
                          + SoulbindingSoundResolver.resolve(golem, probe));

        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        helper.assertTrue(sword.is(MaledictTags.SOUL_BINDABLE),
                          "iron swords must be in the soul_bindable tag");
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        player.setItemInHand(InteractionHand.OFF_HAND,
                             new ItemStack(MaledictItems.SOULBINDING_SEAL.get(), 2));

        click(helper, player, soulwood);
        helper.assertTrue(!soulwood.isActiveOrAssembling() && !SoulbindingData.isArmed(sword)
                && player.getOffhandItem().getCount() == 2, "The old two-hand gesture cannot arm a tool");
        var scene = new GameTestScene(helper);
        BlockPos center = soulwood.getBlockPos().north(2);
        BlockPos opposite = center.north(2);
        var tool = put(helper, scene, center, new ItemStack(Items.IRON_SWORD));
        var seals = put(helper, scene, center.east(2), new ItemStack(MaledictItems.SOULBINDING_SEAL.get(), 2));
        var duplicate = put(helper, scene, center.west(2), new ItemStack(MaledictItems.SOULBINDING_SEAL.get()));
        click(helper, player, soulwood);
        helper.assertTrue(!soulwood.isActiveOrAssembling() && player.getOffhandItem().getCount() == 2,
                "Two valid sides must reject the attempt without using either hand");
        duplicate.extractItem(0, 1, false);
        click(helper, player, soulwood);
        helper.assertTrue(soulwood.isActiveOrAssembling() && !SoulbindingData.isArmed(tool.getStackInSlot(0))
                && seals.getStackInSlot(0).getCount() == 2 && seals.extractItem(0, 1, false).isEmpty(),
                "Both inputs must be reserved until the rite fires");
        helper.runAfterDelay(120, () -> {
            helper.assertTrue(!soulwood.isActiveOrAssembling() && !SoulbindingData.isArmed(sword)
                    && seals.getStackInSlot(0).getCount() == 1 && player.getOffhandItem().getCount() == 2,
                    "Only the offered seal is spent");
            ItemStack equipped = tool.extractItem(0, 1, false);
            helper.assertTrue(SoulbindingData.isArmed(equipped), "Take the prepared sword off the pedestal");
            player.setItemInHand(InteractionHand.MAIN_HAND, equipped);
            Cow actionTarget = EntityType.COW.create(helper.getLevel());
            helper.assertTrue(actionTarget != null, "action target must exist");
            actionTarget.moveTo(player.getX() + 1.0D, player.getY(), player.getZ());
            helper.getLevel().addFreshEntity(actionTarget);
            player.attack(actionTarget);

            Zombie zombie = EntityType.ZOMBIE.create(helper.getLevel());
            helper.assertTrue(zombie != null, "zombie must exist");
            zombie.moveTo(player.getX() + 2.0D, player.getY(), player.getZ());
            zombie.setHealth(0.01F);
            helper.getLevel().addFreshEntity(zombie);
            zombie.hurt(DamageTypeHelper.create(helper.getLevel(), DamageTypes.MAGIC, player), 1.0F);
            helper.assertTrue(SoulbindingData.state(equipped) == SoulbindingData.State.BOUND,
                              "the first valid kill must bind the spirit even when the killing damage type is not melee");
            SoulbindingData.Snapshot snapshot = SoulbindingData.snapshot(equipped);
            helper.assertTrue(snapshot != null
                              && BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.ZOMBIE)
                                                              .equals(snapshot.entityType()),
                              "the snapshot must record the killed entity type");
            helper.assertTrue(snapshot.soundId() != null
                              && snapshot.soundId().equals(BuiltInRegistries.SOUND_EVENT.getKey(
                                      net.minecraft.sounds.SoundEvents.ZOMBIE_HURT)),
                              "a zombie has no entity.zombie.attack sound, so the hurt sound fallback must be"
                              + " recorded at sealing time; got " + snapshot.soundId());
            helper.assertTrue(equipped.getAttributeModifiers(EquipmentSlot.MAINHAND)
                                   .get(Attributes.ATTACK_DAMAGE).stream()
                                   .anyMatch(modifier -> modifier.getId()
                                                                 .equals(SoulbindingData.BONUSES.get(0).uuid())),
                              "the bound snapshot must surface as a main-hand attribute modifier");

            equipped.setDamageValue(19);
            player.setItemInHand(InteractionHand.MAIN_HAND, sword);
            helper.assertTrue(tool.insertItem(0, equipped, false).isEmpty(), "Return the bound sword for release");
            UUID giver = UUID.randomUUID();
            ItemStack yearning = MaidBondData.createGiftSword(giver, player.getUUID(), "Test Owner",
                                                              Component.literal("Test Maid"), 2, "sound_pack", "model");
            MaidBondData.Gift gift = MaidBondData.read(yearning);
            helper.assertTrue(yearning.is(MaledictTags.SOUL_BINDABLE)
                              && !yearning.is(MaledictTags.SOUL_BINDING_TOOL_BLACKLIST)
                              && gift != null && gift.giverMaid().equals(giver)
                              && gift.originalOwner().equals(player.getUUID())
                              && "Test Owner".equals(gift.originalOwnerName())
                              && gift.customName() != null
                              && "Test Maid".equals(gift.customName().getString())
                              && gift.giftLevel() == 2,
                              "the gifted sword must keep both names, its relation and stay soul-bindable");

            ItemStack forsaken = new ItemStack(MaledictItems.FORSAKEN_VOW.get());
            double yearningAttack = yearning.getAttributeModifiers(EquipmentSlot.MAINHAND)
                                            .get(Attributes.ATTACK_DAMAGE).stream()
                                            .mapToDouble(net.minecraft.world.entity.ai.attributes.AttributeModifier::getAmount)
                                            .sum();
            double forsakenAttack = forsaken.getAttributeModifiers(EquipmentSlot.MAINHAND)
                                            .get(Attributes.ATTACK_DAMAGE).stream()
                                            .mapToDouble(net.minecraft.world.entity.ai.attributes.AttributeModifier::getAmount)
                                            .sum();
            helper.assertTrue(yearningAttack == 6.0D
                              && !MaledictItems.YEARNING_SWORD.get().isFireResistant(),
                              "the original sword must use a 6 attack modifier and stay flammable");
            helper.assertTrue(forsaken.is(MaledictTags.SOUL_BINDABLE)
                              && forsaken.is(MaledictTags.SOUL_BINDING_TOOL_BLACKLIST),
                              "the transformed sword is a sword but must be in the soulbinding tool blacklist");
            helper.assertTrue(forsakenAttack == 12.0D
                              && MaledictItems.FORSAKEN_VOW.get().isFireResistant(),
                              "the transformed sword must use a 12 attack modifier and survive lava");
            SoulbindingData.arm(forsaken);
            player.setItemInHand(InteractionHand.MAIN_HAND, forsaken);
            helper.assertTrue(!SoulbindingRitual.isSoulBindable(forsaken)
                              && SoulbindingData.state(forsaken) == SoulbindingData.State.ARMED,
                              "the transformed sword must never be released by the Runewood rite");

            Cow maid = EntityType.COW.create(helper.getLevel());
            helper.assertTrue(maid != null, "the transformed test fixture must exist");
            helper.assertTrue(SoulbindingData.bindingName(maid) == null,
                              "an unchanged localized type name must not be frozen into the record");
            maid.setCustomName(Component.literal("Test Maid"));
            helper.assertTrue(SoulbindingData.bindingName(maid) != null
                              && "Test Maid".equals(SoulbindingData.bindingName(maid).getString()),
                              "a real custom name must take priority over the type description");
            ItemStack enchanted = yearning.copy();
            enchanted.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 3);
            ItemStack transformed = MaidBondData.createTransformedSword(enchanted, maid);
            SoulbindingData.Snapshot transformedSnapshot = SoulbindingData.snapshot(transformed);
            MaidBondData.Gift transformedGift = MaidBondData.read(transformed);
            helper.assertTrue(transformed.is(MaledictItems.FORSAKEN_VOW.get())
                              && SoulbindingData.state(transformed) == SoulbindingData.State.BOUND
                              && transformedSnapshot != null
                              && transformedSnapshot.soundId() == null
                              && transformedGift != null
                              && "sound_pack".equals(transformedGift.soundPackId())
                              && transformedSnapshot.customName() != null
                              && "Test Maid".equals(transformedSnapshot.customName().getString())
                              && net.minecraft.world.item.enchantment.EnchantmentHelper
                                         .getItemEnchantmentLevel(
                                                 net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, transformed) == 3
                              && MaidBondData.sameGift(transformed, yearning),
                              "the transformation must keep the maid snapshot, relation, stored voice pack and enchantments");

            MaledictMaidBondSavedData bond = MaledictMaidBondSavedData.get(helper.getLevel());
            UUID playerId = UUID.randomUUID();
            UUID maidId = UUID.randomUUID();
            helper.assertTrue(!bond.isGiftedPlayer(playerId) && !bond.hasGiftAttempt(maidId, 1),
                              "a fresh relation must start without gift marks");
            bond.markGiftAttempt(maidId, 1);
            helper.assertTrue(bond.hasGiftAttempt(maidId, 1) && !bond.hasGiftAttempt(maidId, 2),
                              "each level bit must be consumed separately");
            bond.markGifted(playerId, maidId);
            bond.setRefusedDeaths(maidId, 2);
            bond.imprison(maidId);
            helper.assertTrue(bond.isGiftedPlayer(playerId) && bond.isGiftedMaid(maidId)
                              && bond.refusedDeaths(maidId) == 2 && bond.isImprisoned(maidId),
                              "the world record must persist the player/maid limit, refused count and imprisonment");
            bond.addPendingGift(playerId, new ItemStack(Items.STONE, 1));
            ItemStack pending = bond.takePendingGift(playerId);
            helper.assertTrue(pending != null && pending.is(Items.STONE)
                              && bond.takePendingGift(playerId) == null,
                              "an offline gift must be delivered once and removed from the pending record");
            scene.setBlock(opposite, BlockRegistry.RUNEWOOD_TOTEM_BASE.get().defaultBlockState());
            for (int i = 1; i <= 3; i++) {
                scene.setBlock(opposite.above(i), BlockRegistry.RUNEWOOD_TOTEM_POLE.get().defaultBlockState()
                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
                ((TotemPoleBlockEntity) helper.getLevel().getBlockEntity(opposite.above(i))).type =
                        SoulbindingRite.get().spirits.get(i - 1);
            }
            player.moveTo(center.getX() + 1.5, center.getY(), center.getZ() + .5);
            var table = (OfferingPedestal) helper.getLevel().getBlockEntity(center);
            var side = (OfferingPedestal) helper.getLevel().getBlockEntity(center.east(2));
            click(helper, player, (TotemBaseBlockEntity) helper.getLevel().getBlockEntity(opposite));
            helper.assertTrue(opposite.equals(table.owner()) && side.owner() == null, "Release needs only the center");
        });
        helper.runAfterDelay(225, () -> {
            var table = (OfferingPedestal) helper.getLevel().getBlockEntity(center);
            var side = (OfferingPedestal) helper.getLevel().getBlockEntity(center.east(2));
            helper.assertTrue(SoulbindingData.state(table.stack()) == SoulbindingData.State.EMPTY
                    && table.stack().getDamageValue() == 19 && side.stack().getCount() == 1 && table.owner() == null,
                    "Release must preserve the sword without refunding a seal");
            helper.assertTrue(table.stack().getAttributeModifiers(EquipmentSlot.MAINHAND)
                    .get(Attributes.ATTACK_DAMAGE).stream().noneMatch(modifier ->
                            modifier.getId().equals(SoulbindingData.BONUSES.get(0).uuid())),
                    "Releasing the bound spirit must remove its attribute");
            helper.succeed();
        });
    }

    private static IItemHandler put(GameTestHelper helper, GameTestScene scene, BlockPos pos, ItemStack stack) {
        scene.setBlock(pos, MaledictBlocks.OFFERING_PEDESTAL.get().defaultBlockState());
        var table = (OfferingPedestal) helper.getLevel().getBlockEntity(pos);
        var handler = table.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
        helper.assertTrue(handler.insertItem(0, stack, false).isEmpty(), "Fixture must fit");
        scene.onCleanup(() -> handler.extractItem(0, 64, false));
        return handler;
    }

    private static TotemBaseBlockEntity arena(GameTestHelper helper, boolean soulwood, int layer) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 65 + layer * 12, 2));
        for (var entity : helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.Entity.class,
                                                               new AABB(pos).inflate(7, 5, 7), entity -> entity instanceof net.minecraft.world.entity.Mob)) {
            entity.discard();
        }
        for (BlockPos clear : BlockPos.betweenClosed(pos.offset(-6, 0, -6), pos.offset(6, 6, 6))) {
            helper.getLevel().setBlockAndUpdate(clear, Blocks.AIR.defaultBlockState());
        }
        for (BlockPos floor : BlockPos.betweenClosed(pos.offset(-6, -1, -6), pos.offset(6, -1, 6))) {
            helper.getLevel().setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        }
        helper.getLevel().setBlockAndUpdate(pos,
                                            (soulwood ? BlockRegistry.SOULWOOD_TOTEM_BASE : BlockRegistry.RUNEWOOD_TOTEM_BASE)
                                                    .get().defaultBlockState());
        TotemBaseBlockEntity base = (TotemBaseBlockEntity) helper.getLevel().getBlockEntity(pos);
        for (int index = 0; index < SoulbindingRite.get().spirits.size(); index++) {
            BlockPos at = pos.above(index + 1);
            helper.getLevel().setBlockAndUpdate(at,
                                                (soulwood ? BlockRegistry.SOULWOOD_TOTEM_POLE : BlockRegistry.RUNEWOOD_TOTEM_POLE)
                                                        .get().defaultBlockState()
                                                        .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
            ((TotemPoleBlockEntity) helper.getLevel().getBlockEntity(at)).type =
                    SoulbindingRite.get().spirits.get(index);
        }
        return base;
    }

    private static void click(GameTestHelper helper, FakePlayer player, TotemBaseBlockEntity base) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(base.getBlockPos()), Direction.NORTH,
                                                base.getBlockPos(), false);
        player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(),
                                  InteractionHand.MAIN_HAND, hit);
    }

    private SoulbindingTest() {
    }
}
