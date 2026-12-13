package org.brahypno.maledict.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.common.block.AmalgamBlock;
import org.brahypno.maledict.common.block.AmalgamPalette;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictFluids;
import org.brahypno.maledict.registry.MaledictItems;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class MercurialRemnantTest {
    @GameTest(template = "test_empty", timeoutTicks = 960)
    public static void unsupportedRemnantStaysStillUntilCollected(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        var bucket = (BucketItem) MaledictItems.MERCURIAL_REMNANT_BUCKET.get();
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        helper.assertTrue(bucket.emptyContents(null, level, pos, null, new ItemStack(bucket)), "Bucket placement failed");
        level.removeBlock(pos.below(), false);

        helper.runAfterDelay(20, () -> {
            var state = level.getBlockState(pos);
            var fluid = state.getFluidState();
            helper.assertTrue(fluid.is(MaledictFluids.MERCURIAL_REMNANT.get()) && fluid.isSource(), "Source changed");
            helper.assertTrue(fluid.getFlow(level, pos).equals(Vec3.ZERO), "Unexpected current");
            helper.assertTrue(state.getCollisionShape(level, pos).isEmpty(), "Solid collision");
            for (Direction direction : Direction.values()) {
                helper.assertTrue(level.getFluidState(pos.relative(direction)).isEmpty(), "Spread " + direction);
            }
            level.setBlockAndUpdate(pos.below(), Blocks.GOLD_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.north(), Blocks.IRON_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.north(2), Blocks.GOLD_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.east(), Blocks.COPPER_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(pos.west(), Blocks.DIAMOND_BLOCK.defaultBlockState());
        });

        var cow = helper.spawn(EntityType.COW, new Vec3(2.5, 3.5, 2.5));
        cow.setNoAi(true);
        cow.setNoGravity(true);
        var ingots = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
                new ItemStack(Items.GOLD_INGOT, 3), 0, 0, 0);
        var nugget = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
                new ItemStack(Items.GOLD_NUGGET), 0, 0, 0);
        var iron = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
                new ItemStack(Items.IRON_INGOT, 2), 0, 0, 0);
        var brick = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
                new ItemStack(Items.BRICK), 0, 0, 0);
        helper.runAfterDelay(25, () -> {
            level.addFreshEntity(iron);
            level.addFreshEntity(brick);
            level.addFreshEntity(ingots);
            level.addFreshEntity(nugget);
        });
        helper.runAfterDelay(55, () -> {
            var poison = cow.getEffect(MobEffects.POISON);
            helper.assertTrue(poison != null && poison.getAmplifier() == 0, "Missing vapor poison");
            helper.assertTrue(ingots.getItem().is(Items.GOLD_INGOT), "Ingots converted early");
            cow.setPos(Vec3.atBottomCenterOf(pos));
            level.removeBlock(pos.east(), false);
        });
        helper.runAfterDelay(70, () -> {
            var poison = cow.getEffect(MobEffects.POISON);
            helper.assertTrue(poison != null && poison.getAmplifier() == 1, "Missing immersion poison");
            helper.assertTrue(ingots.getItem().is(MaledictItems.AMALGAM.get()) && ingots.getItem().getCount() == 3,
                    "Expected one amalgam per ingot");
            int gold = AmalgamBlock.material(ingots.getItem());
            helper.assertTrue(gold > 0 && gold == AmalgamPalette.id(level, "gold"), "Gold stack lost its material");
            helper.assertTrue(nugget.getItem().is(Items.GOLD_NUGGET), "Nugget converted");
            helper.assertTrue(brick.getItem().is(Items.BRICK) && AmalgamPalette.id(level, "nether_brick") == 0,
                    "Forge brick tags were treated as metal");
            helper.assertTrue(AmalgamPalette.id(level, "iron") == 0 && AmalgamPalette.id(level, "stainless_steel") == 0,
                    "Blacklisted metals occupied palette slots");
            helper.assertTrue(iron.getItem().is(Items.IRON_INGOT) && iron.getItem().getCount() == 2,
                    "Blacklisted iron ingots changed");
            iron.discard();
            brick.discard();
            cow.discard();
            ingots.discard();
            nugget.discard();
            level.setBlockAndUpdate(pos.east(), Blocks.COPPER_BLOCK.defaultBlockState());
        });
        helper.runAfterDelay(118, () ->
                helper.assertTrue(level.getBlockState(pos.below()).is(Blocks.GOLD_BLOCK), "Gold converted early"));
        helper.runAfterDelay(125, () -> {
            helper.assertTrue(level.getBlockState(pos.below()).is(MaledictBlocks.AMALGAM.get()), "Gold did not convert");
            helper.assertTrue(level.getBlockState(pos.east()).is(Blocks.COPPER_BLOCK), "Interrupted contact carried over");
            helper.assertTrue(level.getBlockState(pos.west()).is(Blocks.DIAMOND_BLOCK), "Gem block converted");
        });
        // The first step is copper. Turn the path upward to keep all six steps inside test_empty.
        BlockPos second = pos.east().south();
        helper.runAfterDelay(125, () -> {
            for (int i = 0; i < 5; i++) level.setBlockAndUpdate(second.above(i), Blocks.GOLD_BLOCK.defaultBlockState());
        });
        helper.runAfterDelay(175, () -> {
            helper.assertTrue(level.getBlockState(pos.east()).is(MaledictBlocks.AMALGAM.get()), "Copper did not convert");
            var copper = level.getBlockState(pos.east());
            int slot = copper.getValue(AmalgamBlock.MATERIAL);
            helper.assertTrue(slot > 0 && slot == AmalgamPalette.id(level, "copper"), "Wrong copper slot");
            var drops = net.minecraft.world.level.block.Block.getDrops(copper, level, pos.east(), null);
            helper.assertTrue(drops.size() == 1 && AmalgamBlock.material(drops.get(0)) == slot, "Drop lost copper slot");
            helper.assertTrue(level.getBlockEntity(pos.east()) == null, "Amalgam has a block entity");
        });
        helper.runAfterDelay(220, () -> level.removeBlock(pos.east(), false));
        helper.runAfterDelay(285, () -> {
            helper.assertTrue(level.getBlockState(second).is(Blocks.GOLD_BLOCK), "Broken path still transmitted");
            level.setBlockAndUpdate(pos.east(), MaledictBlocks.AMALGAM.get().defaultBlockState());
        });
        helper.runAfterDelay(380, () ->
                helper.assertTrue(level.getBlockState(second).is(Blocks.GOLD_BLOCK), "Old contact time carried over"));
        helper.runAfterDelay(390, () -> {
            helper.assertTrue(level.getBlockState(second).is(MaledictBlocks.AMALGAM.get())
                    && level.getBlockState(second).getValue(AmalgamBlock.MATERIAL) == AmalgamPalette.id(level, "gold"),
                    "Player-placed bridge did not transmit to gold");
            helper.assertTrue(level.getBlockState(second.above()).is(Blocks.GOLD_BLOCK), "More than one step per interval");
        });
        helper.runAfterDelay(790, () -> {
            helper.assertTrue(level.getBlockState(pos.north()).is(Blocks.IRON_BLOCK), "Blacklisted iron converted");
            helper.assertTrue(level.getBlockState(pos.north(2)).is(Blocks.GOLD_BLOCK), "Iron relayed amalgamation");
            helper.assertTrue(level.getBlockState(second.above(3)).is(MaledictBlocks.AMALGAM.get()), "Step five missed");
            helper.assertTrue(level.getBlockState(second.above(4)).is(Blocks.GOLD_BLOCK), "Exceeded five steps");
            var state = level.getBlockState(pos);
            var collected = MaledictBlocks.MERCURIAL_REMNANT.get().pickupBlock(level, pos, state);
            helper.assertTrue(collected.is(bucket) && level.isEmptyBlock(pos), "Bucket pickup failed");
            // The liquid is gone. Only the converted gold below the empty cell can poison the walker.
            var walker = helper.spawn(EntityType.COW, new Vec3(1.5, 3, 2.5));
            walker.setNoAi(true);
            walker.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            helper.startSequence().thenExecuteAfter(10, () -> {
                helper.assertTrue(!walker.hasEffect(MobEffects.POISON), "Nearby amalgam poisoned without contact");
                walker.setPos(Vec3.atBottomCenterOf(pos));
                walker.move(MoverType.SELF, new Vec3(0, -0.08, 0));
                var effect = walker.getEffect(MobEffects.POISON);
                helper.assertTrue(effect != null && effect.getAmplifier() == 0 && effect.getDuration() == 100,
                        "Boots prevented five-second contact poison");
            }).thenExecuteAfter(25, () -> {
                walker.move(MoverType.SELF, new Vec3(0, -0.08, 0));
                var effect = walker.getEffect(MobEffects.POISON);
                helper.assertTrue(effect != null && effect.getDuration() > 90, "Standing poison did not refresh");
                walker.setPos(Vec3.atBottomCenterOf(pos.west().above()));
            }).thenExecuteAfter(105, () -> {
                boolean expired = !walker.hasEffect(MobEffects.POISON);
                walker.discard();
                helper.assertTrue(expired, "Amalgam contact poison persisted after leaving");
                helper.succeed();
            });
        });
    }
}
