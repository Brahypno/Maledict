package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.core.component.DataComponents;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.data.worldgen.MaledictWorldgen;
import org.brahypno.maledict.common.beacon.BeaconScenario;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

import net.minecraft.world.item.context.BlockPlaceContext;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class BlightedDetailsTest {

    // Replaces the former forest-floor smoke case: both suites remain at 50 cases.
    @GameTest(template = "test_empty", batch = "blighted_details", timeoutTicks = 400)
    public static void wellStationHasAnAccessibleStoreroomAndUsableLightingSupplies(GameTestHelper helper) {
        verifyUmbralGlass(helper);
        ServerLevel level = helper.getLevel().getServer().getLevel(BlightedRealm.LEVEL);
        helper.assertTrue(level != null, "The realm loads on the game-test server");
        BeaconScenario.verify(helper, helper.getLevel());
        BeaconScenario.verify(helper, level);
        verifySwampSoulwood(helper, level);
        verifySwampMushrooms(helper, level);
        BlockPos center = new BlockPos(24150, 280, 24000);
        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(MaledictWorldgen.WELL_STATION);
        var settings = level.registryAccess().registryOrThrow(Registries.BIOME).getOrThrow(BlightedRealm.WASTES)
                .getGenerationSettings();
        helper.assertTrue(settings.features().stream().flatMap(set -> set.stream())
                        .anyMatch(placed -> placed.is(MaledictWorldgen.PLACED_WELL_STATION)),
                "The station is connected to natural biome generation");
        prepare(level, center);
        BlockPos occupied = center.offset(7, -11, 5);
        level.setBlockAndUpdate(occupied, Blocks.CHEST.defaultBlockState());
        helper.assertTrue(!feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(8), center)
                        && level.getBlockState(center).isAir() && level.getBlockState(center.below()).is(MalumBlocks.TAINTED_ROCK.get())
                        && level.getBlockEntity(occupied) instanceof ChestBlockEntity,
                "A rejected station preserves the container and leaves no partial construction");
        level.setBlockAndUpdate(occupied, MalumBlocks.TAINTED_ROCK.get().defaultBlockState());
        helper.assertTrue(feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(8), center),
                "A configured station places on supported dry terrain");
        Direction facing = null;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            var ladder = level.getBlockState(center.relative(direction.getOpposite()));
            if (ladder.is(Blocks.LADDER)) facing = ladder.getValue(LadderBlock.FACING);
        }
        helper.assertTrue(facing != null, "The dry well has a ladder at its mouth");
        for (int y = -12; y <= 0; y++) {
            var rung = center.relative(facing.getOpposite()).above(y);
            helper.assertTrue(level.getBlockState(rung).is(Blocks.LADDER)
                            && level.getBlockState(rung).canSurvive(level, rung),
                    "Every ladder segment has a backing block, from the room floor to the rim");
        }
        for (int z = 0; z <= 3; z++) checkWalkable(helper, level, at(center, facing, 0, -12, z));
        for (int x = 0; x <= 5; x++) checkWalkable(helper, level, at(center, facing, x, -12, 0));
        helper.assertTrue(level.getBlockState(at(center, facing, -3, -4, 3)).is(MalumBlocks.TAINTED_ROCK.get()),
                "The room moves down rather than leaving an upper chamber beside the longer shaft");
        var chest = (ChestBlockEntity) level.getBlockEntity(at(center, facing, 5, -12, 2));
        helper.assertTrue(chest != null, "The reachable side room contains a supply chest");
        chest.unpackLootTable(null);
        int fragments = 0;
        ItemStack notes = ItemStack.EMPTY;
        for (int slot = 0; slot < chest.getContainerSize(); slot++) {
            var stack = chest.getItem(slot);
            if (stack.is(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get())) fragments += stack.getCount();
            if (stack.is(Items.WRITTEN_BOOK)) notes = stack;
        }
        helper.assertTrue(fragments >= 3 && fragments <= 7 && notes.has(DataComponents.WRITTEN_BOOK_CONTENT)
                        && notes.get(DataComponents.WRITTEN_BOOK_CONTENT).pages().size() == 4,
                "Real station loot includes lead fragments and all four bilingual note pages");

        var grid = new TransientCraftingContainer(FakePlayerFactory.getMinecraft(level).inventoryMenu, 2, 2);
        grid.setItem(0, new ItemStack(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get()));
        var sticks = recipe(level, "sticks_from_fallen_branches");
        helper.assertTrue(sticks.matches(grid.asCraftInput(), level) && sticks.assemble(grid.asCraftInput(), level.registryAccess()).is(Items.STICK)
                        && sticks.assemble(grid.asCraftInput(), level.registryAccess()).getCount() == 2,
                "One collected branch crafts two sticks in the inventory grid");
        grid.setItem(3, new ItemStack(MaledictItems.WITHERLIGHT_MUSHROOM.get()));
        var lampRecipe = recipe(level, "witherlight_lamp");
        helper.assertTrue(lampRecipe.matches(grid.asCraftInput(), level)
                        && lampRecipe.assemble(grid.asCraftInput(), level.registryAccess()).is(MaledictItems.WITHERLIGHT_LAMP.get()),
                "A branch and a mushroom craft a lamp without a required arrangement");
        grid.setItem(0, ItemStack.EMPTY);
        helper.assertTrue(!lampRecipe.matches(grid.asCraftInput(), level), "A mushroom alone must not craft a lamp");
        var lampPos = at(center, facing, -3, 0, -3);
        var lamp = level.getBlockState(lampPos);
        helper.assertTrue(lamp.is(MaledictBlocks.WITHERLIGHT_LAMP.get()) && lamp.getLightEmission(level, lampPos) == 14,
                "The station uses the same collectible, bright branch lamp as the recipe");
        var drops = Block.getDrops(lamp, level, lampPos, null);
        helper.assertTrue(drops.size() == 1 && drops.get(0).is(MaledictItems.WITHERLIGHT_LAMP.get()),
                "Breaking a branch lamp returns the lamp itself");
        level.destroyBlock(lampPos.below(), false);
        helper.assertTrue(level.getBlockState(lampPos).isAir(), "The lamp drops away when its support is removed");

        var branches = new ItemStack(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get(), 2);
        helper.assertTrue(branches.getBurnTime(RecipeType.SMELTING) == new ItemStack(Items.STICK).getBurnTime(RecipeType.SMELTING),
                "A branch has exactly the fuel value of one vanilla stick");
        var furnacePos = helper.absolutePos(new BlockPos(1, 1, 1));
        var furnaceLevel = helper.getLevel();
        furnaceLevel.setBlockAndUpdate(furnacePos, Blocks.FURNACE.defaultBlockState());
        var furnace = (FurnaceBlockEntity) furnaceLevel.getBlockEntity(furnacePos);
        furnace.setItem(0, new ItemStack(Items.RAW_IRON));
        furnace.setItem(1, branches);
        for (int tick = 0; tick < 200; tick++) {
            FurnaceBlockEntity.serverTick(furnaceLevel, furnacePos, furnaceLevel.getBlockState(furnacePos), furnace);
        }
        helper.assertTrue(furnace.getItem(2).is(Items.IRON_INGOT) && furnace.getItem(1).isEmpty(),
                "A real furnace consumes two branches to smelt one iron ingot");
        helper.succeed();
    }

    private static void verifyUmbralGlass(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos wall = helper.absolutePos(BlockPos.ZERO).atY(level.getMaxBuildHeight() - 12);
        var previous = level.getBlockState(wall);
        var glass = MaledictBlocks.UMBRAL_SPIRITED_GLASS.get().defaultBlockState();
        var observer = EntityType.ZOMBIE.create(level);
        var target = EntityType.VILLAGER.create(level);
        observer.setPos(wall.getX() - 0.5, wall.getY() + 0.5 - observer.getEyeHeight(), wall.getZ() + 0.5);
        target.setPos(wall.getX() + 1.5, wall.getY() + 0.5 - target.getEyeHeight(), wall.getZ() + 0.5);
        try {
            level.setBlockAndUpdate(wall, Blocks.AIR.defaultBlockState());
            helper.assertTrue(observer.hasLineOfSight(target), "The open sight line is clear");
            level.setBlockAndUpdate(wall, glass);
            helper.assertTrue(!observer.hasLineOfSight(target), "Umbral glass blocks mob sight");
            var ordinaryBlast = new Explosion(level, null, wall.getX(), wall.getY(), wall.getZ(), 2,
                    false, Explosion.BlockInteraction.KEEP);
            helper.assertTrue(glass.getExplosionResistance(level, wall, ordinaryBlast) == 6.0F,
                    "Ordinary blasts see stone resistance");
            var wither = EntityType.WITHER.create(level);
            helper.assertTrue(!glass.canEntityDestroy(level, wall, wither), "Umbral glass stops direct Wither breaking");
            var skull = EntityType.WITHER_SKULL.create(level);
            for (int attack = 0; attack < 3; attack++) {
                skull.setDangerous(attack == 2);
                var source = attack == 0 ? wither : skull;
                float radius = attack == 0 ? 7.0F : 1.0F;
                for (var material : List.of(Blocks.GLASS.defaultBlockState(), glass)) {
                    level.setBlockAndUpdate(wall, material);
                    level.explode(source, wall.getX() + 0.5, wall.getY() + 0.5, wall.getZ() + 0.5,
                            radius, false, Level.ExplosionInteraction.MOB);
                    helper.assertTrue(level.getBlockState(wall).isAir() == material.is(Blocks.GLASS),
                            "Only ordinary glass breaks under Wither attack " + attack);
                }
            }
        } finally {
            level.setBlockAndUpdate(wall, previous);
        }
    }

    private static void verifySwampSoulwood(GameTestHelper helper, ServerLevel level) {
        BlockPos flooded = new BlockPos(24210, 280, 24000);
        BlockPos dry = flooded.east(20);
        for (BlockPos center : List.of(flooded, dry)) {
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -1, -8), center.offset(8, 16, 8))) {
                var block = pos.getY() < center.getY() ? Blocks.MUD
                        : center.equals(flooded) && pos.getY() <= center.getY() + 1 ? Blocks.WATER : Blocks.AIR;
                level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            var sapling = (SaplingBlock) MalumBlocks.SOULWOOD_SAPLING.get();
            var player = FakePlayerFactory.getMinecraft(level);
            var stack = new ItemStack(sapling);
            var hit = new BlockHitResult(Vec3.atBottomCenterOf(center), Direction.UP, center.below(), false);
            var placement = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, stack, hit);
            helper.assertTrue(((BlockItem) stack.getItem()).place(placement).consumesAction()
                    && level.getBlockState(center).is(sapling), "Malum's existing sapling can be planted on dry and flooded mud");

            var random = RandomSource.create(42);
            var roof = center.above(4);
            if (center.equals(flooded)) {
                level.setBlockAndUpdate(roof, Blocks.OBSIDIAN.defaultBlockState());
                sapling.advanceTree(level, center, level.getBlockState(center), random);
                sapling.advanceTree(level, center, level.getBlockState(center), random);
                helper.assertTrue(level.getBlockState(center).is(sapling) && level.getBlockState(roof).is(Blocks.OBSIDIAN),
                        "A blocked swamp tree leaves its sapling and the obstruction in place");
                level.removeBlock(roof, false);
            }
            for (int attempt = 0; attempt < 12 && level.getBlockState(center).is(sapling); attempt++) {
                sapling.advanceTree(level, center, level.getBlockState(center), random);
            }
            var tree = BlockPos.betweenClosedStream(center.offset(-8, 0, -8), center.offset(8, 16, 8))
                    .map(level::getBlockState).toList();
            helper.assertTrue(tree.stream().anyMatch(state -> state.is(MalumBlocks.SOULWOOD_LOG.get())),
                    (center.equals(flooded) ? "Flooded" : "Dry") + " planting produces a tree using Malum's Soulwood logs");
            boolean hasStiltRoots = tree.stream().anyMatch(state -> state.is(MaledictBlocks.SOULWOOD_STILT_ROOTS.get()));
            helper.assertTrue(hasStiltRoots == center.equals(flooded), "Only the flooded planting produces stilt roots");
            if (hasStiltRoots) {
                helper.assertTrue(tree.stream().anyMatch(state -> state.is(MaledictBlocks.SOULWOOD_STILT_ROOTS.get())
                        && state.getValue(BlockStateProperties.WATERLOGGED)), "Roots grown in the pond keep their water");
                helper.assertTrue(BlockPos.betweenClosedStream(center.offset(-5, 0, -5), center.offset(5, 2, 5))
                        .map(level::getBlockState).noneMatch(state -> state.is(MalumBlocks.SOULWOOD_LEAVES.get())),
                        "The lowest three layers below the canopy stay clear of Soulwood leaves");
            }
        }
    }

    private static void verifySwampMushrooms(GameTestHelper helper, ServerLevel level) {
        var center = new BlockPos(24260, 280, 24000);
        for (var pos : BlockPos.betweenClosed(center.offset(-8, -1, -8), center.offset(8, 1, 8))) {
            var block = pos.getY() < center.getY() ? Blocks.MUD
                    : pos.getY() == center.getY() && pos.getX() >= center.getX() ? Blocks.WATER : Blocks.AIR;
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        var feature = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getOrThrow(MaledictWorldgen.SWAMP_MUSHROOMS);
        helper.assertTrue(feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(4), center),
                "A shore grows a Witherlight mushroom patch");
        var patch = BlockPos.betweenClosedStream(center.offset(-6, -1, -6), center.offset(6, 1, 6))
                .filter(pos -> level.getBlockState(pos).is(MaledictBlocks.WITHERLIGHT_MUSHROOM.get()))
                .map(BlockPos::immutable).toList();
        helper.assertTrue(patch.size() >= 2 && patch.size() <= 4 && patch.stream().allMatch(pos -> pos.getX() == center.getX() - 1),
                "The patch contains two to four mushrooms and stays on the dry edge of the water");
    }

    private static CraftingRecipe recipe(ServerLevel level, String path) {
        return (CraftingRecipe) level.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("maledict", path)).orElseThrow().value();
    }

    private static void checkWalkable(GameTestHelper helper, ServerLevel level, BlockPos feet) {
        helper.assertTrue(level.getBlockState(feet).isAir() && level.getBlockState(feet.above()).isAir()
                        && level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP),
                "The ladder, chamber and storage passage connect with standing headroom at " + feet);
    }

    private static BlockPos at(BlockPos center, Direction facing, int x, int y, int z) {
        return center.relative(facing.getClockWise(), x).relative(facing, z).above(y);
    }

    private static void prepare(ServerLevel level, BlockPos center) {
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-9, -15, -9), center.offset(9, 7, 9))) {
            level.setBlockAndUpdate(pos, pos.getY() < center.getY()
                    ? MalumBlocks.TAINTED_ROCK.get().defaultBlockState() : Blocks.AIR.defaultBlockState());
        }
    }
}
