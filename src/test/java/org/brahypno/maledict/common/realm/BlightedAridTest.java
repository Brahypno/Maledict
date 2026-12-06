package org.brahypno.maledict.common.realm;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.data.MaledictWorldgen;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;
import org.slf4j.LoggerFactory;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class BlightedAridTest {
    @GameTest(template = "test_empty", batch = "blighted_realm")
    public static void saltCrustLootAndDesertTags(GameTestHelper helper) {
        var level = helper.getLevel();
        var crust = MaledictBlocks.PALE_SALT_CRUST.get().defaultBlockState();
        var pos = helper.absolutePos(BlockPos.ZERO);
        var normal = new ItemStack(Items.IRON_SHOVEL);
        var silk = normal.copy();
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        var silkDrops = Block.getDrops(crust, level, pos, null, null, silk);
        var params = new LootParams.Builder(level).withParameter(LootContextParams.BLOCK_STATE, crust)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, normal).create(LootContextParamSets.BLOCK);
        var table = level.getServer().getLootData().getLootTable(crust.getBlock().getLootTable());
        var counts = new HashSet<Integer>();
        for (long seed = 1; seed <= 24; seed++) {
            var drops = table.getRandomItems(params, seed);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(MaledictItems.SALT.get()),
                    "Ordinary harvesting drops salt");
            counts.add(drops.get(0).getCount());
        }
        helper.assertTrue(counts.equals(java.util.Set.of(1, 2, 3)), "The salt yield ranges from one to three");
        helper.assertTrue(silkDrops.size() == 1 && silkDrops.get(0).is(MaledictItems.PALE_SALT_CRUST.get()),
                "Silk Touch gives the crust block");
        helper.assertTrue(crust.is(BlockTags.MINEABLE_WITH_SHOVEL) && crust.is(MaledictTags.BLIGHTED_ARID_GROUND)
                && !crust.is(BlockTags.STONE_ORE_REPLACEABLES), "Crust is arid ground and is dug with a shovel");

        var recipe = (CraftingRecipe) level.getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "pale_salt_crust")).orElseThrow();
        var grid = new TransientCraftingContainer(FakePlayerFactory.getMinecraft(level).inventoryMenu, 2, 2);
        for (int slot = 0; slot < 4; slot++) grid.setItem(slot, new ItemStack(MaledictItems.SALT.get()));
        var crafted = recipe.assemble(grid, level.registryAccess());
        helper.assertTrue(recipe.matches(grid, level) && crafted.is(MaledictItems.PALE_SALT_CRUST.get())
                && crafted.getCount() == 1, "Four salt in a 2 by 2 grid craft one crust");
        grid.setItem(0, ItemStack.EMPTY);
        helper.assertTrue(!recipe.matches(grid, level), "Three salt cannot craft crust");

        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        for (var key : List.of(BlightedRealm.DESERT, BlightedRealm.SALT_FLATS)) {
            var biome = biomes.getHolderOrThrow(key);
            helper.assertTrue(biome.is(BiomeTags.IS_OVERWORLD) && biome.is(Tags.Biomes.IS_DESERT)
                    && biome.is(Tags.Biomes.IS_DRY_OVERWORLD) && biome.is(Tags.Biomes.IS_HOT_OVERWORLD),
                    "Both dry biomes are classified as hot Overworld deserts");
        }
        helper.succeed();
    }

    @GameTest(template = "test_empty", batch = "blighted_realm", timeoutTicks = 400)
    public static void bothDryBiomesExposeSaltAndGenerateTheirOwnLandforms(GameTestHelper helper) {
        var realm = helper.getLevel().getServer().getLevel(BlightedRealm.LEVEL);
        var chunks = realm.getChunkSource();
        var generator = chunks.getGenerator();
        var state = chunks.randomState();
        var surface = state.getOrCreateNoise(Noises.SURFACE);
        var crust = MaledictBlocks.PALE_SALT_CRUST.get();
        var biomes = realm.registryAccess().registryOrThrow(Registries.BIOME);
        var saltPillar = ResourceKey.create(Registries.PLACED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "salt_pillar"));
        var mushroomRock = ResourceKey.create(Registries.PLACED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "mushroom_rock"));
        helper.assertTrue(biomes.getOrThrow(BlightedRealm.SALT_FLATS).getGenerationSettings().features().stream()
                .flatMap(set -> set.stream()).anyMatch(feature -> feature.is(saltPillar)),
                "Salt pillars are part of natural salt flats generation");
        helper.assertTrue(biomes.getOrThrow(BlightedRealm.DESERT).getGenerationSettings().features().stream()
                .flatMap(set -> set.stream()).anyMatch(feature -> feature.is(mushroomRock)),
                "Mushroom rocks are part of natural desert generation");
        for (var key : List.of(BlightedRealm.DESERT, BlightedRealm.SALT_FLATS)) {
            helper.assertTrue(biomes.getOrThrow(key).getGenerationSettings().features().stream()
                    .flatMap(set -> set.stream()).noneMatch(feature -> feature.is(MaledictWorldgen.PLACED_WELL_STATION)),
                    "The two desert variants do not generate abandoned well stations");
        }
        helper.assertTrue(biomes.getOrThrow(BlightedRealm.WASTES).getGenerationSettings().features().stream()
                .flatMap(set -> set.stream()).anyMatch(feature -> feature.is(MaledictWorldgen.PLACED_WELL_STATION)),
                "The wastes still generate abandoned well stations");
        boolean desertSalt = false;
        boolean flatsSalt = false;
        for (int x = -8192; x <= 8192 && !(desertSalt && flatsSalt); x += 64) {
            for (int z = -8192; z <= 8192 && !(desertSalt && flatsSalt); z += 64) {
                var biome = realm.getUncachedNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(64), QuartPos.fromBlock(z));
                boolean desert = biome.is(BlightedRealm.DESERT);
                boolean flats = biome.is(BlightedRealm.SALT_FLATS);
                double noise = surface.getValue(x, 0, z);
                if (!(desert && !desertSalt && noise >= 0.42 && noise <= 0.56) && !(flats && !flatsSalt)) continue;
                if (generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, realm, state) <= generator.getSeaLevel()) continue;
                var chunk = realm.getChunk(x >> 4, z >> 4);
                int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
                var pos = new BlockPos(x, y, z);
                if (!chunk.getBlockState(pos).is(crust)) continue;
                desertSalt |= desert;
                flatsSalt |= flats;
            }
        }
        helper.assertTrue(desertSalt && flatsSalt, "New terrain exposes salt in the desert and salt flats");
        helper.succeed();
    }

    @GameTest(template = "test_empty", batch = "blighted_realm")
    public static void nativeClimateProducesAllRealmBiomes(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        var realm = server.getLevel(BlightedRealm.LEVEL);
        var source = (MultiNoiseBiomeSource) realm.getChunkSource().getGenerator().getBiomeSource();
        var registries = realm.registryAccess();
        for (long seed : new long[] {12L, 129L, 1201L}) {
            var settings = registries.registryOrThrow(Registries.NOISE_SETTINGS).getOrThrow(BlightedRealm.NOISE);
            var sampler = RandomState.create(settings, registries.lookupOrThrow(Registries.NOISE), seed).sampler();
            var counts = new HashMap<ResourceKey<Biome>, Integer>();
            for (int x = -8192; x <= 8192; x += 128) {
                for (int z = -8192; z <= 8192; z += 128) {
                    var point = sampler.sample(QuartPos.fromBlock(x), QuartPos.fromBlock(64), QuartPos.fromBlock(z));
                    var biome = source.getNoiseBiome(point);
                    var key = biome.unwrapKey().orElseThrow();
                    counts.merge(key, 1, Integer::sum);
                    if (key.equals(BlightedRealm.DESERT) || key.equals(BlightedRealm.SALT_FLATS)) {
                        helper.assertTrue(point.temperature() >= 2000 && point.humidity() <= -3500,
                                "Both desert variants require warm, dry climate noise");
                    }
                }
            }
            LoggerFactory.getLogger(BlightedAridTest.class).info("Blighted realm climate grid seed {}: {}", seed, counts);
            helper.assertTrue(counts.size() == 5, "All five realm biomes occur in the sampled grid for seed " + seed);
            helper.assertTrue(counts.get(BlightedRealm.SALT_FLATS) < counts.get(BlightedRealm.DESERT),
                    "The arid salt flats are the less common desert variant");
        }
        helper.succeed();
    }
}
