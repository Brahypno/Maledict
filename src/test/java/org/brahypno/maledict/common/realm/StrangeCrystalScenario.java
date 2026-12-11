package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.brahypno.maledict.TestSupport;
import org.brahypno.maledict.registry.MaledictBlocks;

final class StrangeCrystalScenario {
    static void verify(GameTestHelper helper) {
        var level = helper.getLevel();
        var spike = MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get();
        var crystal = MalumBlocks.STRANGE_CRYSTAL.get().asItem();
        var pickaxe = new ItemStack(Items.IRON_PICKAXE);
        var silkPickaxe = pickaxe.copy();
        silkPickaxe.enchant(TestSupport.enchantment(Enchantments.SILK_TOUCH), 1);
        var position = helper.absolutePos(BlockPos.ZERO);
        var drops = Block.getDrops(spike.defaultBlockState(), level, position, null, null, pickaxe);
        helper.assertTrue(drops.size() == 1 && drops.getFirst().is(crystal) && drops.getFirst().getCount() == 1,
                "An ordinary pickaxe must recover one Strange Crystal from a spike");
        var silkDrops = Block.getDrops(spike.defaultBlockState(), level, position, null, null, silkPickaxe);
        helper.assertTrue(silkDrops.size() == 1 && silkDrops.getFirst().is(spike.asItem()) && silkDrops.getFirst().getCount() == 1,
                "Silk Touch must preserve the Strange Crystal Spike");

        var recipe = level.getRecipeManager().byKey(ResourceLocation.parse("maledict:cutting/strange_crystal_block"));
        boolean farmersDelightLoaded = ModList.get().isLoaded("farmersdelight");
        helper.assertTrue(recipe.isPresent() == farmersDelightLoaded, "The cutting recipe follows Farmer's Delight availability");
        if (farmersDelightLoaded) {
            verifyCuttingBoard(helper, pickaxe);
        }
    }

    private static void verifyCuttingBoard(GameTestHelper helper, ItemStack pickaxe) {
        var level = helper.getLevel();
        var boardPos = helper.absolutePos(new BlockPos(1, 2, 1));
        var board = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("farmersdelight:cutting_board"));
        var state = board.defaultBlockState();
        var hit = new BlockHitResult(Vec3.atCenterOf(boardPos).add(0, 0.5, 0), Direction.UP, boardPos, false);
        var bounds = new AABB(boardPos).inflate(1);
        var player = FakePlayerFactory.getMinecraft(level);
        var previousHand = player.getMainHandItem();
        var input = new ItemStack(MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get());
        level.setBlockAndUpdate(boardPos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(boardPos, state);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, input);
            state.useItemOn(input, level, player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(player.getMainHandItem().isEmpty(), "The board must take one crystal block");

            var axe = new ItemStack(Items.IRON_AXE);
            player.setItemInHand(InteractionHand.MAIN_HAND, axe);
            state.useItemOn(axe, level, player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(level.getEntitiesOfClass(ItemEntity.class, bounds).isEmpty(), "An axe must not process the crystal block");

            player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe);
            state.useItemOn(pickaxe, level, player, InteractionHand.MAIN_HAND, hit);
            var drops = level.getEntitiesOfClass(ItemEntity.class, bounds);
            var crystal = MalumBlocks.STRANGE_CRYSTAL.get().asItem();
            helper.assertTrue(drops.stream().allMatch(drop -> drop.getItem().is(crystal))
                            && drops.stream().mapToInt(drop -> drop.getItem().getCount()).sum() == 4,
                    "The board and a pickaxe must return the four Malum Strange Crystals used to craft one block");
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, previousHand);
            level.removeBlock(boardPos, false);
        }
    }
}
