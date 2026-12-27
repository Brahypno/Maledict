package org.brahypno.maledict.common.realm;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.CavePlacements;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import org.brahypno.maledict.data.MaledictWorldgen;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictRealmFeatures;

import java.util.List;
import java.util.UUID;

final class CrystalGroveChecks {
    static void verify(GameTestHelper helper, ServerLevel realm) {
        var biomes = realm.registryAccess().registryOrThrow(Registries.BIOME);
        for (var key : List.of(BlightedRealm.WASTES, BlightedRealm.SNOWFIELDS, BlightedRealm.DESERT,
                BlightedRealm.SALT_FLATS, BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP)) {
            var features = biomes.getOrThrow(key).getGenerationSettings().features().stream()
                    .flatMap(set -> set.stream()).toList();
            helper.assertTrue(features.stream().filter(f -> f.is(MaledictWorldgen.PLACED_CRYSTAL_GROVE)).count() == 1
                            && features.stream().noneMatch(f -> f.is(CavePlacements.AMETHYST_GEODE)),
                    "One crystal grove entry instead of a geode in " + key.location());
        }
        var taiga = Biomes.TAIGA;
        var forest = Biomes.FOREST;
        var spruce = CrystalEcology.inspect(taiga.location(), biomes.getOrThrow(taiga));
        var oak = CrystalEcology.inspect(forest.location(), biomes.getOrThrow(forest));
        helper.assertTrue(spruce.crowns().contains(CrystalEcology.Crown.CONIFER)
                        && spruce.forms().contains(CrystalEcology.Form.FOX)
                        && !spruce.vegetation().isEmpty() && spruce.spawns().stream().anyMatch(s ->
                        s.id().equals(EntityType.getKey(EntityType.FOX))
                                && s.min() > 0 && s.max() >= s.min() && s.weight() > 0),
                "Nested trees, vegetation and spawn data in taiga");
        helper.assertTrue(oak.crowns().contains(CrystalEcology.Crown.SPREADING)
                        && !oak.forms().contains(CrystalEcology.Form.FOX) && oak.forms().contains(CrystalEcology.Form.SLIME),
                "Only compatible statues in the source biome");
        helper.assertTrue(oak.vegetation().stream().anyMatch(id -> id.toString().equals("malum:rare_runewood_tree"))
                        && oak.crowns().contains(CrystalEcology.Crown.DRAPED),
                "Malum runewood decorates forests through its own custom tree configuration");
        var nether = CrystalEcology.inspect(Biomes.CRIMSON_FOREST.location(), biomes.getOrThrow(Biomes.CRIMSON_FOREST));
        helper.assertTrue(nether.spawns().stream().anyMatch(entry -> entry.id().equals(
                        org.brahypno.maledict.registry.MaledictEntities.RAVEN.getId())) && nether.forms().isEmpty(),
                "Forge-added ravens are recorded without inventing an unrelated statue");
        var sources = CrystalEcology.collect(realm.registryAccess(), List.of("minecraft:overworld", "minecraft:overworld"));
        helper.assertTrue(sources.size() == 1 && !sources.get(0).habitats().isEmpty()
                        && CrystalEcology.collect(realm.registryAccess(), List.of()).isEmpty()
                        && CrystalEcology.choose(RandomSource.create(4)).equals(CrystalEcology.choose(RandomSource.create(4))),
                "Dimension filtering, deduplication and stable sampling");
        layout(helper, realm);
        var at = helper.absolutePos(new BlockPos(2, 2, 2));
        var level = helper.getLevel();
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "CrystalTest"));
        var pick = new ItemStack(Items.STONE_PICKAXE);
        var silk = pick.copy();
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        for (var form : List.of(MaledictBlocks.CRYSTALLIZED_LOG.get(), MaledictBlocks.CRYSTALLIZED_LEAVES.get(),
                MaledictBlocks.CRYSTALLIZED_SLIME.get(), MaledictBlocks.CRYSTALLIZED_FOX.get(), MaledictBlocks.HOLLOW_CRYSTAL.get())) {
            var state = form.defaultBlockState();
            var normal = Block.getDrops(state, level, at, null, player, pick);
            var intact = Block.getDrops(state, level, at, null, player, silk);
            helper.assertTrue(pick.isCorrectToolForDrops(state) && normal.size() == 1
                            && normal.get(0).is(MaledictItems.HOLLOW_CRYSTAL.get()) && normal.get(0).getCount() == 1
                            && intact.size() == 1 && intact.get(0).is(form.asItem()), "Crystal drops and Silk Touch");
            if (!(form instanceof CrystalFormBlock)) continue;
            state = state.setValue(CrystalFormBlock.FACING, Direction.WEST);
            level.setBlockAndUpdate(at, state);
            var hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH, 2));
            state.use(level, player, InteractionHand.MAIN_HAND, hit);
            var lamp = level.getBlockState(at);
            lamp.use(level, player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(lamp.getLightEmission() == 14 && lamp.getValue(CrystalFormBlock.FACING) == Direction.WEST
                    && player.getMainHandItem().getCount() == 1, "Two clicks insert just one torch and preserve facing");
            var broken = Block.getDrops(lamp, level, at, null, player, pick);
            var carried = Block.getDrops(lamp, level, at, null, player, silk);
            helper.assertTrue(broken.size() == 2 && broken.stream().anyMatch(s -> s.is(Items.TORCH))
                            && broken.stream().anyMatch(s -> s.is(MaledictItems.HOLLOW_CRYSTAL.get()))
                            && carried.size() == 1 && carried.get(0).is(lamp.getBlock().asItem()),
                    "The torch is loose or embedded, never both");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.setShiftKeyDown(true);
            lamp.use(level, player, InteractionHand.MAIN_HAND, hit);
            player.setShiftKeyDown(false);
            helper.assertTrue(level.getBlockState(at) == state && player.getInventory().countItem(Items.TORCH) == 1,
                    "Removing the torch returns it and restores the unlit form");
        }

        level.setBlockAndUpdate(at.east(), MaledictBlocks.CRYSTALLIZED_SLIME.get().defaultBlockState());
        level.setBlockAndUpdate(at.west().below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(at.west(), Blocks.TORCH.defaultBlockState());
        helper.runAfterDelay(35, () -> {
            helper.assertTrue(level.getBlockState(at).getLightEmission() == 9
                            && level.getBlockState(at.east()).getLightEmission() == 0,
                    "Only the crystal next to a real torch charges");
            level.removeBlock(at.west(), false);
            helper.runAfterDelay(25, () -> helper.assertTrue(level.getBlockState(at).getLightEmission() == 6,
                    "The glow fades one step at a time"));
            helper.runAfterDelay(65, () -> {
                helper.assertTrue(level.getBlockState(at).getLightEmission() == 0, "Afterglow expires");
                for (var pos : List.of(at, at.east(), at.west().below())) level.removeBlock(pos, false);
                helper.succeed();
            });
        });
    }

    private static void layout(GameTestHelper helper, ServerLevel level) {
        var center = new BlockPos(24104, 280, 24008);
        var feature = MaledictRealmFeatures.CRYSTAL_GROVE.get();
        var area = BlockPos.betweenClosedStream(center.offset(-5, 0, -5), center.offset(5, 7, 5))
                .map(BlockPos::immutable).toList();
        helper.assertTrue(area.stream().allMatch(level::isEmptyBlock), "The temporary crystal site must be empty");
        try {
            for (var p : area) if (p.getY() == center.getY()) level.setBlock(p, BlockRegistry.TAINTED_ROCK.get().defaultBlockState(), 2);
            level.setBlock(center.above(3), Blocks.GLASS.defaultBlockState(), 2);
            helper.assertTrue(!feature.grove(level, center, RandomSource.create(9), CrystalEcology.LOCAL) && level.isEmptyBlock(center.above()),
                    "A blocked trunk leaves no partial tree");
            level.removeBlock(center.above(3), false);
            helper.assertTrue(feature.grove(level, center, RandomSource.create(9), CrystalEcology.LOCAL)
                            && area.stream().anyMatch(p -> level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_SLIME.get()))
                            && area.stream().anyMatch(p -> level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_FOX.get()))
                            && area.stream().filter(p -> p.getY() == center.getY() + 1
                                    && level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_LOG.get())).count() == 3,
                    "An open grove has both statues and all three trees");
            for (var p : area) if (p.getY() > center.getY()) level.removeBlock(p, false);
            var pine = new CrystalEcology.Palette(CrystalEcology.Crown.CONIFER, List.of(CrystalEcology.Form.FOX));
            helper.assertTrue(feature.grove(level, center, RandomSource.create(9), pine)
                            && level.getBlockState(center.above(6)).is(MaledictBlocks.CRYSTALLIZED_LEAVES.get())
                            && area.stream().filter(p -> p.getY() == center.getY() + 1
                                    && level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_LOG.get())).count() == 3
                            && area.stream().filter(p -> level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_FOX.get())).count() == 1
                            && area.stream().noneMatch(p -> level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_SLIME.get())),
                    "A pointed crown with only the local fox");
            for (var p : area) if (p.getY() > center.getY()) level.removeBlock(p, false);
            var draped = new CrystalEcology.Palette(CrystalEcology.Crown.DRAPED, List.of());
            helper.assertTrue(feature.grove(level, center, RandomSource.create(9), draped)
                            && area.stream().anyMatch(p -> level.getBlockState(p).is(MaledictBlocks.HOLLOW_CRYSTAL.get()))
                            && area.stream().noneMatch(p -> level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_SLIME.get())
                                    || level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_FOX.get())),
                    "Unmapped mobs leave crystals under the draped canopy");
            for (var p : area) if (p.getY() > center.getY()) level.removeBlock(p, false);
            helper.assertTrue(feature.fragment(level, center, RandomSource.create(9), CrystalEcology.LOCAL)
                            && area.stream().filter(p -> p.getY() > center.getY() && !level.isEmptyBlock(p)).count() == 3,
                    "Tight sites have just a branch, a crystal and a statue");
        } finally {
            for (var p : area) level.removeBlock(p, false);
        }
    }
}
