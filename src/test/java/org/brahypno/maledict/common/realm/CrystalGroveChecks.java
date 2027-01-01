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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import org.brahypno.maledict.registry.MaledictRealmFeatures;

import java.util.List;
import java.util.UUID;

import static org.brahypno.maledict.common.realm.CrystalPrototype.mob;
import static org.brahypno.maledict.common.realm.CrystalPrototype.plant;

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
        var residents = CrystalEcology.residents(realm.registryAccess());
        helper.assertTrue(residents.containsAll(List.of(mob(EntityType.COW), mob(EntityType.DROWNED),
                        mob(EntityType.ZOMBIE_VILLAGER), mob(EntityType.COD), CrystalPrototype.SLIME,
                        mob(org.brahypno.maledict.registry.MaledictEntities.HOLLOW_CROWNED.get()))),
                "Blighted animals, undead and structure spawns are all residents");
        var taiga = Biomes.TAIGA;
        var forest = Biomes.FOREST;
        var spruce = CrystalEcology.inspect(biomes.getHolderOrThrow(taiga), residents);
        var oak = CrystalEcology.inspect(biomes.getHolderOrThrow(forest), residents);
        helper.assertTrue(spruce.crowns().contains(CrystalEcology.Crown.CONIFER)
                        && spruce.forms().contains(CrystalPrototype.FOX)
                        && !spruce.vegetation().isEmpty() && spruce.spawns().stream().anyMatch(s ->
                        s.id().equals(EntityType.getKey(EntityType.FOX))
                                && s.min() > 0 && s.max() >= s.min() && s.weight() > 0),
                "Nested trees, vegetation and spawn data in taiga");
        helper.assertTrue(oak.crowns().contains(CrystalEcology.Crown.SPREADING)
                        && !oak.forms().contains(CrystalPrototype.FOX) && !oak.forms().contains(CrystalPrototype.SLIME),
                "Only compatible statues in the source biome");
        helper.assertTrue(oak.vegetation().stream().anyMatch(id -> id.toString().equals("malum:rare_runewood_tree"))
                        && oak.crowns().contains(CrystalEcology.Crown.DRAPED),
                "Malum runewood decorates forests through its own custom tree configuration");
        var nether = CrystalEcology.inspect(biomes.getHolderOrThrow(Biomes.CRIMSON_FOREST), residents);
        helper.assertTrue(nether.spawns().stream().anyMatch(entry -> entry.id().equals(
                        org.brahypno.maledict.registry.MaledictEntities.RAVEN.getId())) && nether.forms().contains(mob(EntityType.HOGLIN))
                        && !nether.forms().contains(mob(org.brahypno.maledict.registry.MaledictEntities.RAVEN.get()))
                        && !nether.forms().contains(CrystalPrototype.FOX),
                "The Forge-added raven stays in the spawn records but is excluded from statues");
        var ocean = CrystalEcology.inspect(biomes.getHolderOrThrow(Biomes.OCEAN), residents);
        var plains = CrystalEcology.inspect(biomes.getHolderOrThrow(Biomes.PLAINS), residents);
        helper.assertTrue(ocean.forms().contains(mob(EntityType.DOLPHIN)) && !ocean.forms().contains(mob(EntityType.COD))
                        && ocean.plants().contains(plant(Blocks.SEAGRASS)) && !ocean.forms().contains(mob(EntityType.COW))
                        && plains.forms().contains(mob(EntityType.ZOMBIE)) && !plains.forms().contains(mob(EntityType.COW))
                        && !plains.forms().contains(mob(EntityType.CREEPER))
                        && plains.plants().containsAll(List.of(plant(Blocks.TALL_GRASS), plant(Blocks.POPPY)))
                        && spruce.plants().containsAll(List.of(plant(Blocks.FERN), plant(Blocks.SWEET_BERRY_BUSH))),
                "Ocean, plains and taiga use their own spawns and nested plant providers");
        var deep = CrystalEcology.inspect(biomes.getHolderOrThrow(Biomes.DEEP_OCEAN), residents);
        var warm = CrystalEcology.inspect(biomes.getHolderOrThrow(Biomes.WARM_OCEAN), residents);
        for (var water : List.of(ocean, deep, warm)) {
            helper.assertTrue(water.crowns().isEmpty() && !water.plants().contains(plant(Blocks.PUMPKIN))
                    && !water.plants().contains(plant(Blocks.GRASS)) && !water.forms().contains(mob(EntityType.ENDERMAN))
                    && !water.forms().contains(mob(EntityType.DROWNED)) && !water.plants().isEmpty(),
                    "Only aquatic prototypes in " + water.biome() + " " + water.forms());
        }
        var observed = new java.util.TreeSet<CrystalPrototype>();
        biomes.entrySet().forEach(entry -> {
            if (!entry.getKey().location().getNamespace().equals("minecraft")) return;
            var habitat = CrystalEcology.inspect(biomes.getHolderOrThrow(entry.getKey()), residents);
            observed.addAll(habitat.forms());
            observed.addAll(habitat.plants());
        });
        var vanilla = observed.stream().filter(p -> p.id().getNamespace().equals("minecraft")).toList();
        helper.assertTrue(java.util.Collections.disjoint(observed, residents)
                        && vanilla.stream().filter(p -> !p.plant()).count()
                        + residents.stream().filter(p -> p.id().getNamespace().equals("minecraft")).count() >= 44
                        && vanilla.stream().filter(CrystalPrototype::plant).count() >= 55,
                "Biome discovery includes vanilla mobs and flora: " + vanilla);
        var cod = mob(EntityType.COD);
        helper.assertTrue(CrystalPrototype.FOX.equals(CrystalPrototype.mapped(cod, java.util.stream.Stream.of(
                        net.minecraft.resources.ResourceLocation.parse("maledict:crystal_forms/fox"))))
                        && CrystalPrototype.mapped(cod, java.util.stream.Stream.of(
                        net.minecraft.resources.ResourceLocation.parse("maledict:crystal_forms/excluded"))) == null,
                "Explicit redirects and exclusions override discovery");
        var sources = CrystalEcology.collect(realm.registryAccess(), List.of("minecraft:overworld", "minecraft:overworld"), residents);
        helper.assertTrue(sources.size() == 1 && !sources.get(0).habitats().isEmpty()
                        && CrystalEcology.collect(realm.registryAccess(), List.of(), residents).isEmpty()
                        && CrystalEcology.choose(RandomSource.create(4)).equals(CrystalEcology.choose(RandomSource.create(4))),
                "Dimension filtering, deduplication and stable sampling");
        layout(helper, realm, CrystalEcology.fallback(residents));
        var at = helper.absolutePos(new BlockPos(2, 2, 2));
        var level = helper.getLevel();
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "CrystalTest"));
        var pick = new ItemStack(Items.STONE_PICKAXE);
        var silk = pick.copy();
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        var hollow = CrystalForm.HOLLOW.block().asItem();
        for (var part : List.of(MaledictBlocks.CRYSTALLIZED_LOG.get(), MaledictBlocks.CRYSTALLIZED_LEAVES.get())) {
            for (var tool : List.of(pick, silk)) {
                var drops = Block.getDrops(part.defaultBlockState(), level, at, null, player, tool);
                helper.assertTrue(tool.isCorrectToolForDrops(part.defaultBlockState()) && drops.size() == 1
                                && drops.get(0).is(hollow) && drops.get(0).getCount() == 1,
                        "Tree parts always shatter even with Silk Touch");
            }
        }
        var hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
        observed.add(CrystalPrototype.FOX);
        observed.add(CrystalPrototype.SLIME);
        var samples = new java.util.ArrayList<>(observed);
        samples.add(null); // Empty crystal has no prototype.
        for (var sample : samples) {
            level.removeBlock(at, false);
            var form = sample == null ? CrystalForm.HOLLOW : sample.form();
            var state = form.block().defaultBlockState().setValue(CrystalFormBlock.FACING, Direction.WEST);
            level.setBlockAndUpdate(at, state);
            CrystalSpecimen.set(level, at, sample);
            var normal = Block.getDrops(state, level, at, level.getBlockEntity(at), player, pick);
            var intact = Block.getDrops(state, level, at, level.getBlockEntity(at), player, silk);
            if (form == CrystalForm.SPECIMEN) {
                helper.assertTrue(sample.equals(CrystalPrototype.read(intact.get(0).getTag())) && !normal.get(0).hasTag(),
                        "Only silk retains the prototype " + sample);
            }
            helper.assertTrue(pick.isCorrectToolForDrops(state) && normal.size() == 1 && normal.get(0).is(hollow)
                            && normal.get(0).getCount() == 1 && intact.size() == 1 && intact.get(0).is(form.block().asItem()),
                    "Crystal drops and Silk Touch for " + form);
            for (var fire : CrystalFire.values()) {
                player.getInventory().clearContent();
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(fire.item, 2));
                state.use(level, player, InteractionHand.MAIN_HAND, hit);
                var lamp = level.getBlockState(at);
                lamp.use(level, player, InteractionHand.MAIN_HAND, hit);
                helper.assertTrue(lamp.is(form.lamp(fire)) && lamp.getLightEmission() == 14 && pick.isCorrectToolForDrops(lamp)
                                && lamp.getValue(CrystalFormBlock.FACING) == Direction.WEST && player.getMainHandItem().getCount() == 1,
                        "Insert one torch and preserve facing for " + form + fire);
                var broken = Block.getDrops(lamp, level, at, level.getBlockEntity(at), player, pick);
                var carried = Block.getDrops(lamp, level, at, level.getBlockEntity(at), player, silk);
                helper.assertTrue(broken.size() == 2 && broken.stream().anyMatch(s -> s.is(fire.item))
                                && broken.stream().anyMatch(s -> s.is(hollow))
                                && carried.size() == 1 && carried.get(0).is(lamp.getBlock().asItem()),
                        "Correct torch loose or embedded for " + form + fire);
                if (form == CrystalForm.SPECIMEN) {
                    level.removeBlock(at, false);
                    player.setYRot(-90);
                    var stack = carried.get(0);
                    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                    var placement = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, stack, hit);
                    helper.assertTrue(((BlockItem) stack.getItem()).place(placement).consumesAction()
                                    && level.getBlockState(at) == lamp && matches(level, at, sample),
                            "Silk Touch item places the complete lamp facing its owner: " + form);
                }
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player.setShiftKeyDown(true);
                lamp.use(level, player, InteractionHand.MAIN_HAND, hit);
                player.setShiftKeyDown(false);
                helper.assertTrue(level.getBlockState(at) == state && player.getInventory().countItem(fire.item) == 1
                                && (form != CrystalForm.SPECIMEN || matches(level, at, sample)),
                        "Removal restores original form and torch for " + form + fire);
            }
        }
        level.removeBlock(at, false);
        for (var source : List.of(mob(EntityType.ENDERMAN), plant(Blocks.TALL_GRASS), mob(EntityType.COW))) {
            var positions = CrystalSpecimen.positions(at, source);
            int expected = source.plant() ? 2 : source.equals(mob(EntityType.ENDERMAN)) ? 3 : 2;
            var top = at.above(expected - 1);
            var stack = source.item();
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            var placement = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, stack, hit);
            var item = (BlockItem) stack.getItem();
            level.setBlockAndUpdate(top, Blocks.STONE.defaultBlockState());
            helper.assertTrue(!item.place(placement).consumesAction() && level.isEmptyBlock(at) && stack.getCount() == 1,
                    "A low ceiling rejects the whole statue");
            level.removeBlock(top, false);
            helper.assertTrue(item.place(placement).consumesAction() && positions.size() == expected
                    && positions.stream().allMatch(p -> matches(level, p, source)), "Full size " + source);
            var upperHit = new BlockHitResult(Vec3.atCenterOf(top), Direction.NORTH, top, false);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SOUL_TORCH, 2));
            level.getBlockState(top).use(level, player, InteractionHand.MAIN_HAND, upperHit);
            helper.assertTrue(player.getMainHandItem().getCount() == 1 && positions.stream().allMatch(p ->
                    level.getBlockState(p).is(CrystalForm.SPECIMEN.lamp(CrystalFire.SOUL))), "One torch lights every part");
            var normal = Block.getDrops(level.getBlockState(top), level, top, level.getBlockEntity(top), player, pick);
            var intact = Block.getDrops(level.getBlockState(top), level, top, level.getBlockEntity(top), player, silk);
            helper.assertTrue(normal.size() == 2 && normal.stream().anyMatch(s -> s.is(hollow) && s.getCount() == expected)
                    && normal.stream().anyMatch(s -> s.is(Items.SOUL_TORCH) && s.getCount() == 1)
                    && intact.size() == 1 && intact.get(0).getCount() == 1 && source.equals(CrystalPrototype.read(intact.get(0).getTag())),
                    "One whole silk item or one crystal per occupied cell plus one torch");
            level.removeBlock(top, false);
            helper.assertTrue(positions.stream().allMatch(level::isEmptyBlock), "Breaking a tip removes all parts");
        }
        var grass = plant(Blocks.TALL_GRASS).item();
        player.setItemInHand(InteractionHand.MAIN_HAND, grass);
        ((BlockItem) grass.getItem()).place(new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, grass, hit));
        var unlit = level.getBlockState(at);
        level.setBlockAndUpdate(at.east(), CrystalForm.SPECIMEN.block().defaultBlockState());
        CrystalSpecimen.set(level, at.east(), cod);
        level.setBlockAndUpdate(at.west().below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(at.north(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(at.north().above(), Blocks.SOUL_TORCH.defaultBlockState());
        level.setBlockAndUpdate(at.west(), Blocks.TORCH.defaultBlockState());
        helper.runAfterDelay(35, () -> {
            helper.assertTrue(level.getBlockState(at).getLightEmission() == 9
                            && level.getBlockState(at).getValue(CrystalFormBlock.FIRE) == CrystalFire.TORCH
                            && level.getBlockState(at.above()) == level.getBlockState(at)
                            && level.getBlockState(at.east()).getLightEmission() == 0,
                    "Ordinary fire wins without charging the next statue");
            level.removeBlock(at.west(), false);
            helper.assertTrue(level.getBlockState(at).getLightEmission() == 9
                            && level.getBlockState(at).getValue(CrystalFormBlock.FIRE) == CrystalFire.SOUL,
                    "A torch beside the upper half takes over at full brightness");
            level.removeBlock(at.north().above(), false);
            helper.runAfterDelay(25, () -> helper.assertTrue(level.getBlockState(at).getLightEmission() == 6
                            && level.getBlockState(at).getValue(CrystalFormBlock.FIRE) == CrystalFire.SOUL,
                    "The last color fades one step at a time"));
            helper.runAfterDelay(65, () -> {
                helper.assertTrue(level.getBlockState(at) == unlit && level.getBlockState(at.above()) == unlit, "Afterglow expires");
                for (var pos : List.of(at, at.east(), at.west().below(), at.north())) level.removeBlock(pos, false);
                helper.succeed();
            });
        });
    }

    private static boolean matches(ServerLevel level, BlockPos pos, CrystalPrototype sample) {
        return level.getBlockEntity(pos) instanceof CrystalSpecimen specimen && sample.equals(specimen.prototype());
    }

    private static void layout(GameTestHelper helper, ServerLevel level, CrystalEcology.Palette local) {
        var center = new BlockPos(24104, 280, 24008);
        var feature = MaledictRealmFeatures.CRYSTAL_GROVE.get();
        var area = BlockPos.betweenClosedStream(center.offset(-5, 0, -5), center.offset(5, 7, 5))
                .map(BlockPos::immutable).toList();
        helper.assertTrue(area.stream().allMatch(level::isEmptyBlock), "The temporary crystal site must be empty");
        try {
            for (var p : area) if (p.getY() == center.getY()) level.setBlock(p, BlockRegistry.TAINTED_ROCK.get().defaultBlockState(), 2);
            level.setBlock(center.above(3), Blocks.GLASS.defaultBlockState(), 2);
            helper.assertTrue(!feature.grove(level, center, RandomSource.create(9), local) && level.isEmptyBlock(center.above()),
                    "A blocked trunk leaves no partial tree");
            level.removeBlock(center.above(3), false);
            helper.assertTrue(feature.grove(level, center, RandomSource.create(9), local)
                            && area.stream().noneMatch(p -> level.getBlockState(p).is(CrystalForm.SLIME.block()))
                            && area.stream().anyMatch(p -> level.getBlockState(p).is(CrystalForm.FOX.block()))
                            && area.stream().filter(p -> p.getY() == center.getY() + 1
                                    && level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_LOG.get())).count() == 3,
                    "Fallback keeps the fox and three trees but excludes the local slime");
            for (var p : area) if (p.getY() > center.getY()) level.removeBlock(p, false);
            var pine = new CrystalEcology.Palette(CrystalEcology.Crown.CONIFER, List.of(CrystalPrototype.FOX), List.of(plant(Blocks.FERN)));
            helper.assertTrue(feature.grove(level, center, RandomSource.create(9), pine)
                            && level.getBlockState(center.above(6)).is(MaledictBlocks.CRYSTALLIZED_LEAVES.get())
                            && area.stream().filter(p -> p.getY() == center.getY() + 1
                                    && level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_LOG.get())).count() == 3
                            && area.stream().filter(p -> level.getBlockState(p).is(CrystalForm.FOX.block())).count() == 1
                            && area.stream().anyMatch(p -> matches(level, p, plant(Blocks.FERN)))
                            && area.stream().noneMatch(p -> level.getBlockState(p).is(CrystalForm.SLIME.block())),
                    "A pointed crown with only the local fox");
            for (var p : area) if (p.getY() > center.getY()) level.removeBlock(p, false);
            var draped = new CrystalEcology.Palette(CrystalEcology.Crown.DRAPED, List.of(), List.of());
            helper.assertTrue(feature.grove(level, center, RandomSource.create(9), draped)
                            && area.stream().anyMatch(p -> level.getBlockState(p).is(CrystalForm.HOLLOW.block()))
                            && area.stream().noneMatch(p -> level.getBlockState(p).is(CrystalForm.SLIME.block())
                                    || level.getBlockState(p).is(CrystalForm.FOX.block())),
                    "Unmapped mobs leave crystals under the draped canopy");
            for (var p : area) if (p.getY() > center.getY()) level.removeBlock(p, false);
            var sea = new CrystalEcology.Palette(CrystalEcology.Crown.NONE,
                    List.of(mob(EntityType.COD), mob(EntityType.SQUID), mob(EntityType.DROWNED), mob(EntityType.SALMON)), List.of(plant(Blocks.SEAGRASS)));
            var seconds = new java.util.HashSet<Integer>();
            var random = RandomSource.create(9);
            for (int i = 0; i < 64; i++) seconds.add(sea.secondIndex(random, 1));
            helper.assertTrue(seconds.equals(java.util.Set.of(0, 2, 3)), "All other forms can be paired without duplicates");
            helper.assertTrue(feature.grove(level, center, random, sea)
                            && area.stream().noneMatch(p -> level.getBlockState(p).is(MaledictBlocks.CRYSTALLIZED_LOG.get()))
                            && area.stream().anyMatch(p -> matches(level, p, plant(Blocks.SEAGRASS)))
                            && sea.forms().stream().filter(f -> area.stream().anyMatch(p -> matches(level, p, f))).count() == 2,
                    "A treeless scene has two distinct marine statues and local plants");
            for (var p : area) if (p.getY() > center.getY()) level.removeBlock(p, false);
            helper.assertTrue(feature.fragment(level, center, RandomSource.create(9), local)
                            && area.stream().filter(p -> p.getY() > center.getY() && !level.isEmptyBlock(p)).count() == 3,
                    "Tight sites have just a branch, a crystal and a statue");
            for (var p : area) if (p.getY() > center.getY()) level.setBlock(p, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(center.above(6), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            helper.assertTrue(!feature.underwater(level, center, random, sea), "Five blocks of water are too shallow");
            level.setBlock(center.above(6), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
            helper.assertTrue(feature.underwater(level, center, random, sea)
                    && area.stream().filter(p -> p.getY() > center.getY()).allMatch(p -> level.getFluidState(p).isSource())
                    && area.stream().anyMatch(p -> matches(level, p, plant(Blocks.SEAGRASS))),
                    "Seabed consumes no water and contains aquatic specimens");
            var at = center.above();
            var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "WaterTest"));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SOUL_TORCH));
            var hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
            level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(level.getBlockState(at).is(CrystalForm.HOLLOW.lamp(CrystalFire.SOUL))
                    && level.getFluidState(at).isSource(), "Embedding preserves water");
            player.setShiftKeyDown(true);
            level.getBlockState(at).use(level, player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(level.getBlockState(at).is(CrystalForm.HOLLOW.block()) && level.getFluidState(at).isSource(),
                    "Retrieving preserves water");
            level.removeBlock(at, false);
            helper.assertTrue(CrystalFormBlock.water(level.getBlockState(at)), "Removing restores water");
        } finally {
            for (var p : area) level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
