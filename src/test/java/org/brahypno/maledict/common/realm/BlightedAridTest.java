package org.brahypno.maledict.common.realm;

import com.sammy.malum.core.listeners.ReapingDataReloadListener;
import com.sammy.malum.core.listeners.SpiritDataReloadListener;
import org.brahypno.maledict.common.entity.insatiate.Insatiate;
import net.minecraft.world.level.gameevent.GameEvent;
import org.brahypno.maledict.common.entity.ossiferous.Ossiferous;
import org.brahypno.maledict.common.entity.ossiferous.OssiferousVariant;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import com.sammy.malum.registry.common.block.BlockRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.changelib.DamageHelper.DamageStage;
import org.brahypno.changelib.HealthHelper.CombatProtection;
import org.brahypno.changelib.HealthHelper.HealthLedgerProbe;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.brahypno.maledict.common.entity.proliferant.Proliferant;
import org.brahypno.maledict.common.entity.proliferant.Proliferation;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.common.realm.court.CourtCache;
import org.brahypno.maledict.common.realm.well.FrozenWellPiece;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.common.util.FakePlayer;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.FrostWalkerEnchantment;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.data.MaledictWorldgen;
import org.brahypno.maledict.common.entity.remnant.HollowCrowned;
import org.brahypno.maledict.common.entity.remnant.MindlessRemnant;
import org.brahypno.maledict.common.entity.remnant.VoicelessPriest;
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
        var pools = Map.of(BlightedRealm.SALT_FLATS, "mercurial_pool_salt",
                BlightedRealm.WASTES, "mercurial_pool_buried", BlightedRealm.SNOWFIELDS, "mercurial_pool_frozen");
        for (var entry : pools.entrySet()) {
            var pool = ResourceKey.create(Registries.PLACED_FEATURE,
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID, entry.getValue()));
            for (var biome : generator.getBiomeSource().possibleBiomes()) {
                boolean generates = generator.getBiomeGenerationSettings(biome).features().stream()
                        .flatMap(set -> set.stream()).anyMatch(feature -> feature.is(pool));
                helper.assertTrue(generates == biome.is(entry.getKey()), "Wrong biome for " + entry.getValue());
            }
        }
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
                if (flats && !flatsSalt) verifySaltFlatsPopulation(helper, realm, pos.above());
                desertSalt |= desert;
                flatsSalt |= flats;
            }
        }
        helper.assertTrue(desertSalt && flatsSalt, "New terrain exposes salt in the desert and salt flats");
        helper.succeed();
    }

    private static BlockPos biomeSample(ServerLevel realm, ResourceKey<Biome> key) {
        for (int x = -4096; x <= 4096; x += 128) {
            for (int z = -4096; z <= 4096; z += 128) {
                if (!realm.getUncachedNoiseBiome(x >> 2, 16, z >> 2).is(key)) continue;
                var pos = new BlockPos(x, 64, z);
                if (realm.getBiome(pos).is(key)) return pos;
            }
        }
        throw new AssertionError("No sample for " + key);
    }

    private static void verifySaltFlatsPopulation(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        org.brahypno.maledict.common.realm.court.CourtChecks.verify(helper, realm, pos);
        var wastes = biomeSample(realm, BlightedRealm.WASTES);
        var snow = biomeSample(realm, BlightedRealm.SNOWFIELDS);
        var biomes = realm.registryAccess().registryOrThrow(Registries.BIOME);
        for (var key : List.of(BlightedRealm.WASTES, BlightedRealm.DESERT, BlightedRealm.SALT_FLATS,
                BlightedRealm.SNOWFIELDS, BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP)) {
            var biome = biomes.getHolderOrThrow(key);
            helper.assertTrue(biome.is(MaledictTags.BLIGHT), "Missing blight tag on " + key);
            var pool = biome.value().getMobSettings().getMobs(MobCategory.MONSTER).unwrap();
            helper.assertTrue(pool.stream().noneMatch(e -> e.type == EntityType.ZOMBIE
                    || e.type == EntityType.SKELETON || e.type == EntityType.SPIDER
                    || e.type == MaledictEntities.CONGREGATE_FRAGMENT.get()), "Unexpected replacement source or bud in " + key);
            boolean swamp = BlightedRealm.isSwamp(biome);
            for (var local : List.of(EntityType.DROWNED, EntityType.SLIME, EntityType.WITCH)) {
                helper.assertTrue(pool.stream().anyMatch(e -> e.type == local) == swamp, "Swamp pool mismatch in " + key);
            }
            var dominant = key.equals(BlightedRealm.WASTES) ? MaledictEntities.PROLIFERANT.get()
                    : key.equals(BlightedRealm.SWAMP) ? MaledictEntities.MANYLIMB.get()
                    : key.equals(BlightedRealm.DESERT) || key.equals(BlightedRealm.MANGROVE_SWAMP)
                    ? MaledictEntities.CONGREGATE.get() : MaledictEntities.OSSIFEROUS.get();
            int peak = pool.stream().filter(e -> e.type == dominant).mapToInt(e -> e.getWeight().asInt()).sum();
            for (var type : List.of(MaledictEntities.PROLIFERANT.get(), MaledictEntities.OSSIFEROUS.get(),
                    MaledictEntities.MANYLIMB.get(), MaledictEntities.INSATIATE.get(), MaledictEntities.CARNAL.get(),
                    MaledictEntities.CONGREGATE.get(), MaledictEntities.REMNANT.get(), MaledictEntities.SMITH.get(),
                    MaledictEntities.PRIEST.get())) {
                helper.assertTrue(pool.stream().filter(entry -> entry.type == type).count() == 1,
                        "Expected exactly one " + type + " spawn entry in " + key);
                helper.assertTrue(pool.stream().noneMatch(e -> e.type == type && e.type != dominant
                        && e.getWeight().asInt() >= peak), "Expected " + dominant + " to lead in " + key);
            }
        }
        verifyRemnant(helper, realm, pos.above(12));
        verifySmith(helper, realm, pos.above(12));
        verifyPriest(helper, realm, pos.above(12));
        verifyKeeper(helper, realm, pos.above(12));
        verifyCrowned(helper, realm, pos.above(12));
        var zombie = EntityType.ZOMBIE.create(realm);
        zombie.moveTo(pos, 0, 0);
        zombie.setHealth(10);
        var tick = new LivingEvent.LivingTickEvent(zombie);
        for (int i = 0; i < 12000; i++) Proliferation.tick(tick);
        helper.assertTrue(Proliferation.stage(zombie) == 1, "First ten minutes");
        var away = EntityType.ZOMBIE.create(helper.getLevel());
        away.load(zombie.saveWithoutId(new CompoundTag()));
        var outside = new LivingEvent.LivingTickEvent(away);
        for (int i = 0; i < 6000; i++) Proliferation.tick(outside);
        zombie.load(away.saveWithoutId(new CompoundTag()));
        for (int i = 0; i < 11999; i++) Proliferation.tick(tick);
        helper.assertTrue(Proliferation.stage(zombie) == 1, "Travel must pause the clock");
        Proliferation.tick(tick);
        helper.assertTrue(Proliferation.stage(zombie) == 2, "Second ten minutes");
        zombie.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND));
        zombie.setCustomName(net.minecraft.network.chat.Component.literal("Salt"));
        // The sampled terrain can be outside entity tracking range. Observe the actual
        // additions so cleanup also reaches entities in non-ticking chunks.
        var spawned = new java.util.ArrayList<net.minecraft.world.entity.Entity>();
        java.util.function.Consumer<EntityJoinLevelEvent> capture = event -> {
            if (event.getLevel() == realm && (event.getEntity().blockPosition().closerThan(pos, 2)
                    || event.getEntity().blockPosition().closerThan(pos.above(8), 2)
                    || event.getEntity().blockPosition().closerThan(snow, 2))) {
                spawned.add(event.getEntity());
            }
        };
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, EntityJoinLevelEvent.class, capture);
        try {
            for (int i = 0; i < 12000; i++) Proliferation.tick(tick);
            var adult = spawned.stream().filter(Proliferant.class::isInstance)
                    .map(Proliferant.class::cast).findFirst().orElseThrow(() ->
                            new AssertionError("No proliferant after 36000 active ticks " + zombie.getPersistentData()));
            helper.assertTrue(zombie.isRemoved() && adult.getHealth() == 12, "Conversion preserves half health");
            helper.assertTrue(adult.getName().getString().equals("Salt") && adult.getMainHandItem().isEmpty()
                    && spawned.stream().filter(e -> e instanceof ItemEntity item
                    && item.getItem().is(Items.DIAMOND)).count() == 1, "Keep name and drop held item once");
            helper.assertTrue(adult.getMobType() == VicissitudeBossEntity.VICISSITUDE
                    && SpiritDataReloadListener.SPIRIT_DATA.get(MaledictEntities.PROLIFERANT.getId()).totalSpirits == 2,
                    "Proliferants have the vicissitude type and zombie spirits");
            var reaping = ReapingDataReloadListener.REAPING_DATA.get(MaledictEntities.PROLIFERANT.getId());
            helper.assertTrue(reaping != null && reaping.size() == 1
                    && reaping.get(0).drop.test(MaledictItems.HYLIC_MARROW.get().getDefaultInstance())
                    && reaping.get(0).chance == 0.25F && reaping.get(0).min == 1 && reaping.get(0).max == 1,
                    "Malum should load the proliferant's hylic marrow drop");
            var table = realm.getServer().getLootData().getLootTable(adult.getType().getDefaultLootTable());
            var killer = EntityType.ZOMBIE.create(realm);
            var params = new LootParams.Builder(realm)
                    .withParameter(LootContextParams.THIS_ENTITY, adult)
                    .withParameter(LootContextParams.ORIGIN, adult.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, realm.damageSources().mobAttack(killer))
                    .withParameter(LootContextParams.KILLER_ENTITY, killer).create(LootContextParamSets.ENTITY);
            var base = table.getRandomItems(params);
            helper.assertTrue(base.size() == 1 && base.get(0).is(ItemRegistry.LIVING_FLESH.get())
                    && base.get(0).getCount() <= 2, "Expected 1-2 living flesh, got " + base);
            var sword = new ItemStack(Items.IRON_SWORD);
            sword.enchant(Enchantments.MOB_LOOTING, 3);
            killer.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, sword);
            int maximum = 0;
            for (int seed = 1; seed <= 128; seed++) {
                maximum = Math.max(maximum, table.getRandomItems(params, seed).get(0).getCount());
            }
            helper.assertTrue(maximum == 5, "Looting III maximum should be 5, got " + maximum);
            for (int meal = 1; meal <= 3; meal++) {
                var rival = MaledictEntities.PROLIFERANT.get().create(realm);
                rival.moveTo(pos, 0, 0);
                rival.setHealth(1);
                int firstDrop = spawned.size();
                adult.doHurtTarget(rival);
                helper.assertTrue(spawned.subList(firstDrop, spawned.size()).stream().noneMatch(ItemEntity.class::isInstance),
                        "Cannibalism should leave no items");
                int stacks = Math.min(meal, 2);
                helper.assertTrue(adult.getMaxHealth() == 24 + 2 * stacks
                        && adult.getAttributeValue(Attributes.ATTACK_DAMAGE) == 4 + 0.5 * stacks,
                        "Only the first two kills increase strength");
            }
            var skeleton = EntityType.SKELETON.create(realm);
            skeleton.moveTo(wastes, 0, 0);
            skeleton.setHealth(10);
            skeleton.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            var boneTick = new LivingEvent.LivingTickEvent(skeleton);
            for (int stage = 1; stage <= 3; stage++) {
                for (int i = 0; i < 12000; i++) {
                    if (stage == 3 && i == 10800) skeleton.moveTo(snow, 0, 0);
                    Proliferation.tick(boneTick);
                }
                if (stage < 3) helper.assertTrue(Proliferation.stage(skeleton) == stage, "Skeleton stage " + stage);
            }
            var ossiferous = spawned.stream().filter(Ossiferous.class::isInstance)
                    .map(Ossiferous.class::cast).findFirst().orElseThrow();
            helper.assertTrue(skeleton.isRemoved() && ossiferous.getHealth() == 12
                    && ossiferous.getMobType() == VicissitudeBossEntity.VICISSITUDE
                    && spawned.stream().filter(e -> e instanceof ItemEntity item && item.getItem().is(Items.BOW)).count() == 1,
                    "Skeleton converts once, retains half health and releases its bow");
            helper.assertTrue(ossiferous.variant() == OssiferousVariant.FROST, "Last minute in snow determines form");
            var restored = MaledictEntities.OSSIFEROUS.get().create(realm);
            restored.load(ossiferous.saveWithoutId(new CompoundTag()));
            restored.moveTo(wastes, 0, 0);
            helper.assertTrue(restored.variant() == OssiferousVariant.FROST, "Reload and travel preserve frost form");
            var salt = MaledictEntities.OSSIFEROUS.get().create(realm);
            salt.moveTo(biomeSample(realm, BlightedRealm.SALT_FLATS), 0, 0);
            salt.adoptLocalVariant();
            restored.load(salt.saveWithoutId(new CompoundTag()));
            helper.assertTrue(restored.variant() == OssiferousVariant.SALT && restored.getArmorValue() == 8,
                    "Reload preserves salt armor");
            var id = MaledictEntities.OSSIFEROUS.getId();
            var hidden = ReapingDataReloadListener.REAPING_DATA.get(id);
            helper.assertTrue(SpiritDataReloadListener.SPIRIT_DATA.get(id).totalSpirits == 3
                    && hidden.size() == 2 && hidden.stream().anyMatch(d -> d.drop.test(ItemRegistry.GRIM_TALC.get().getDefaultInstance()))
                    && hidden.stream().anyMatch(d -> d.drop.test(MaledictItems.HYLIC_MARROW.get().getDefaultInstance())),
                    "Ossiferous spirits and both reaping entries must load");
            var boneTable = realm.getServer().getLootData().getLootTable(ossiferous.getType().getDefaultLootTable());
            var drops = new LootParams.Builder(realm).withParameter(LootContextParams.THIS_ENTITY, ossiferous)
                    .withParameter(LootContextParams.ORIGIN, ossiferous.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, realm.damageSources().generic());
            var loot = boneTable.getRandomItems(drops.create(LootContextParamSets.ENTITY));
            helper.assertTrue(loot.size() == 2
                    && loot.stream().anyMatch(stack -> stack.is(Items.BONE) && stack.getCount() >= 4 && stack.getCount() <= 8)
                    && loot.stream().anyMatch(stack -> stack.is(MaledictItems.BONE_SPIKE.get()) && stack.getCount() <= 2),
                    "Expected only bones and spikes, got " + loot);
            drops.withParameter(LootContextParams.KILLER_ENTITY, MaledictEntities.OSSIFEROUS.get().create(realm));
            helper.assertTrue(boneTable.getRandomItems(drops.create(LootContextParamSets.ENTITY)).isEmpty(),
                    "Friendly fire leaves no ordinary loot");
            for (var type : List.of(EntityType.HUSK, EntityType.DROWNED)) {
                var variant = type.create(realm);
                variant.moveTo(pos, 0, 0);
                variant.setHealth(variant.getMaxHealth() / 2);
                var progress = new LivingEvent.LivingTickEvent(variant);
                int start = spawned.size();
                for (int stage = 1; stage <= 3; stage++) {
                    for (int i = 0; i < 12000; i++) Proliferation.tick(progress);
                    if (stage < 3) helper.assertTrue(Proliferation.stage(variant) == stage,
                            type + " growth stage " + stage);
                }
                var results = spawned.subList(start, spawned.size()).stream()
                        .filter(Proliferant.class::isInstance).map(Proliferant.class::cast).toList();
                helper.assertTrue(variant.isRemoved() && results.size() == 1 && results.get(0).getHealth() == 12,
                        "Half-health proliferant conversion " + type);
            }
            var sources = MaledictTags.MANYLIMB_SOURCES;
            helper.assertTrue(EntityType.SPIDER.is(sources) && EntityType.CAVE_SPIDER.is(sources)
                    && !MaledictEntities.MANYLIMB.get().is(sources), "Vanilla spider sources, no self-conversion");
            if (net.minecraftforge.fml.ModList.get().isLoaded("goety")) {
                for (String path : List.of("web_spider", "icy_spider")) {
                    helper.assertTrue(EntityType.byString("goety:" + path).orElseThrow().is(sources),
                            "Missing Goety mutation source " + path);
                }
            }
            for (var holder : realm.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENTITY_TYPE)
                    .getTagOrEmpty(sources)) {
                var type = holder.value();
                var spider = (net.minecraft.world.entity.Mob) type.create(realm);
                spider.moveTo(pos, 0, 0);
                spider.setHealth(spider.getMaxHealth() / 2);
                var progress = new LivingEvent.LivingTickEvent(spider);
                int start = spawned.size();
                for (int stage = 1; stage <= 3; stage++) {
                    for (int i = 0; i < 12000; i++) Proliferation.tick(progress);
                    if (stage < 3) helper.assertTrue(Proliferation.stage(spider) == stage, "Spider stage " + stage);
                }
                var results = spawned.subList(start, spawned.size()).stream()
                        .filter(e -> e.getType() == MaledictEntities.MANYLIMB.get()).toList();
                helper.assertTrue(spider.isRemoved() && results.size() == 1
                        && results.get(0) instanceof net.minecraft.world.entity.Mob mob
                        && mob.getHealth() == 8 && mob.getMaxHealth() == 16
                        && mob.getMobType() == VicissitudeBossEntity.VICISSITUDE, "Half-health spider conversion " + type);
            }
            var manylimb = MaledictEntities.MANYLIMB.getId();
            helper.assertTrue(SpiritDataReloadListener.SPIRIT_DATA.get(manylimb).totalSpirits == 3
                    && ReapingDataReloadListener.REAPING_DATA.get(manylimb).size() == 1, "Manylimb rewards");
            verifyInsatiate(helper, realm, pos);
            verifyCongregate(helper, realm, pos.above(8), spawned);
            var carnal = MaledictEntities.CARNAL.get().create(realm);
            carnal.moveTo(pos, 0, 0);
            var dummy = EntityType.COW.create(realm);
            dummy.moveTo(pos, 0, 0);
            helper.assertTrue(carnal.getMobType() == VicissitudeBossEntity.VICISSITUDE
                    && carnal.getMaxHealth() == 20 && carnal.getMainHandItem().isEmpty()
                    && carnal.doHurtTarget(dummy) && dummy.getHealth() == dummy.getMaxHealth() - 4,
                    "Carnal unarmed claw damage");
            var carnalId = MaledictEntities.CARNAL.getId();
            var rewards = ReapingDataReloadListener.REAPING_DATA.get(carnalId);
            helper.assertTrue(!SpiritDataReloadListener.SPIRIT_DATA.containsKey(carnalId)
                    && rewards.size() == 1 && rewards.get(0).drop.test(MaledictItems.HYLIC_MARROW.get().getDefaultInstance()),
                    "Carnal has marrow but no spirit mapping");
            var flesh = realm.getServer().getLootData().getLootTable(carnal.getType().getDefaultLootTable())
                    .getRandomItems(new LootParams.Builder(realm).withParameter(LootContextParams.THIS_ENTITY, carnal)
                            .withParameter(LootContextParams.ORIGIN, carnal.position())
                            .withParameter(LootContextParams.DAMAGE_SOURCE, realm.damageSources().generic())
                            .create(LootContextParamSets.ENTITY));
            helper.assertTrue(flesh.size() == 1 && flesh.get(0).is(Items.ROTTEN_FLESH)
                    && flesh.get(0).getCount() >= 2 && flesh.get(0).getCount() <= 5, "Carnal drops " + flesh);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(capture);
            spawned.forEach(entity -> entity.discard());
        }
    }

    private static net.minecraft.world.entity.animal.Cow combatTarget(ServerLevel realm) {
        var cow = net.minecraft.world.entity.EntityType.COW.create(realm);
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
        helper.assertTrue(SpiritDataReloadListener.SPIRIT_DATA.get(id).totalSpirits == 6
                && SpiritDataReloadListener.SPIRIT_DATA.get(MaledictEntities.PRIEST.getId()).totalSpirits == 3
                && SpiritDataReloadListener.SPIRIT_DATA.get(MaledictEntities.SMITH.getId()).totalSpirits == 3
                && SpiritDataReloadListener.SPIRIT_DATA.get(MaledictEntities.KEEPER.getId()).totalSpirits == 4,
                "Civilization spirit rewards");
        var king = MaledictEntities.HOLLOW_CROWNED.get().create(realm);
        helper.assertTrue(king.getMaxHealth() == 320 && king.getBbHeight() == 4
                && king.getAttributeValue(Attributes.ATTACK_DAMAGE) == 28, "Crowned elite attributes");
        var scepter = MaledictItems.HOLLOW_SCEPTER.get();
        var stack = scepter.getDefaultInstance();
        var stats = stack.getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        helper.assertTrue(stack.getMaxDamage() == 1561
                && stats.get(Attributes.ATTACK_DAMAGE).iterator().next().getAmount() == 11
                && Math.abs(stats.get(Attributes.ATTACK_SPEED).iterator().next().getAmount() + 3.1) < 0.001,
                "Player scepter adds 11 damage and subtracts 3.1 attack speed");
        var player = new net.minecraftforge.common.util.FakePlayer(realm,
                new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "ScepterTest"));
        var loot = realm.getServer().getLootData().getLootTable(king.getType().getDefaultLootTable());
        var params = new LootParams.Builder(realm)
                .withParameter(LootContextParams.THIS_ENTITY, king)
                .withParameter(LootContextParams.ORIGIN, Vec3.atBottomCenterOf(pos))
                .withParameter(LootContextParams.DAMAGE_SOURCE, realm.damageSources().generic());
        var environment = params.create(LootContextParamSets.ENTITY);
        var killed = new LootParams.Builder(realm)
                .withParameter(LootContextParams.THIS_ENTITY, king)
                .withParameter(LootContextParams.ORIGIN, Vec3.atBottomCenterOf(pos))
                .withParameter(LootContextParams.DAMAGE_SOURCE, realm.damageSources().playerAttack(player))
                .withParameter(LootContextParams.KILLER_ENTITY, player)
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player).create(LootContextParamSets.ENTITY);
        int previous = 0;
        for (int level : new int[]{0, 3}) {
            var sword = Items.DIAMOND_SWORD.getDefaultInstance();
            if (level > 0) sword.enchant(net.minecraft.world.item.enchantment.Enchantments.MOB_LOOTING, level);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sword);
            int hits = 0;
            // Adjacent low Java RNG seeds have strongly correlated first rolls.
            var seeds = new java.util.Random(0x5CE97E2L);
            for (int roll = 0; roll < 512; roll++) {
                long seed = seeds.nextLong();
                if (level == 0) helper.assertTrue(loot.getRandomItems(environment, seed).stream()
                        .noneMatch(item -> item.is(scepter)), "No environmental scepter drop");
                int count = loot.getRandomItems(killed, seed).stream().filter(item -> item.is(scepter))
                        .mapToInt(ItemStack::getCount).sum();
                helper.assertTrue(count <= 1, "Looting must not multiply the scepter");
                hits += count;
            }
            helper.assertTrue(hits > previous && Math.abs(hits / 512.0 - (0.25 + level * 0.05)) < 0.07,
                    "Scepter drop rate at Looting " + level + " got " + hits + "/512");
            previous = hits;
        }
        var target = combatTarget(realm);
        king.moveTo(pos, 0, 0);
        helper.assertTrue(realm.addFreshEntity(king), "Join the realm before testing ledger damage");
        // Only the world ledger can distinguish a detached instance from a deleted record.
        var ledger = HealthLedgerProbe.ledger(realm);
        try {
            verifyCrownedCombat(helper, realm, pos, king, target);
            var blade = new ItemStack(MaledictItems.INCURSUS_BLADE.get());
            IncursusBladeItem.initializeStats(blade);
            var bladeStats = blade.getTagElement(IncursusBladeItem.STATS_TAG);
            for (var key : bladeStats.getAllKeys()) bladeStats.putDouble(key, 7);
            king.invulnerableTime = 0;
            float before = king.getHealth();
            IncursusBladeItem.dealTieredDamage(blade, king, realm.damageSources().generic(), 200, true);
            helper.assertTrue(before - king.getHealth() > 160, "Compensated higher tier penetrates D3");
            king.discard();
            king.setRemoved(RemovalReason.KILLED);
            helper.assertTrue(king.isAlive() && realm.getEntity(king.getUUID()) == king
                    && HealthLedgerProbe.hasStoredRecord(ledger, id, king.getUUID()),
                    "Forced removal cannot discard a living crowned pool");
        } finally {
            king.remove(RemovalReason.UNLOADED_TO_CHUNK);
            HealthLedgerProbe.forget(ledger, id, king.getUUID());
        }

        var original = MaledictEntities.HOLLOW_CROWNED.get().create(realm);
        original.moveTo(pos, 0, 0);
        var restored = MaledictEntities.HOLLOW_CROWNED.get().create(realm);
        try {
            helper.assertTrue(realm.addFreshEntity(original)
                    && CombatProtection.state(original).grade() == DamageStage.D3_STORAGE_WRITE, "Crowned D3");
            original.hurt(realm.damageSources().generic(), 1000);
            var saved = original.saveWithoutId(new CompoundTag());
            helper.assertTrue(original.getHealth() == 160 && !saved.contains("Health"), "Crowned half-health cap");
            original.remove(RemovalReason.UNLOADED_TO_CHUNK);
            helper.assertTrue(CombatProtection.state(original) == null
                    && HealthLedgerProbe.find(ledger, id, original.getUUID()).committed() == 160, "Unload keeps pool");
            restored.load(saved);
            helper.assertTrue(realm.addFreshEntity(restored) && restored.getHealth() == 160, "Resume wounded");
            restored.invulnerableTime = 0;
            restored.hurt(realm.damageSources().generic(), 1000);
            helper.assertTrue(restored.getHealth() == 0 && restored.isDeadOrDying(), "Second hit kills");
            restored.remove(RemovalReason.KILLED);
            original.getHealth();
            restored.getHealth();
            helper.assertTrue(!HealthLedgerProbe.hasStoredRecord(ledger, id, original.getUUID())
                    && CombatProtection.state(restored) == null, "Death permanently deletes crowned pool");
        } finally {
            if (!original.isRemoved()) original.remove(RemovalReason.UNLOADED_TO_CHUNK);
            if (!restored.isRemoved()) restored.remove(RemovalReason.UNLOADED_TO_CHUNK);
            HealthLedgerProbe.forget(ledger, id, original.getUUID());
        }
    }

    private static void verifyCrownedCombat(GameTestHelper helper, ServerLevel realm, BlockPos pos,
                                            HollowCrowned king, LivingEntity target) {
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
        // These manual AI steps share a world tick. Only the excess above 60 counts.
        king.hurt(realm.damageSources().genericKill(), 99);
        king.customServerAiStep();
        helper.assertTrue(king.phase() == 0, "10 carried over plus 39 stays below threshold");
        king.invulnerableTime = 0;
        king.hurt(realm.damageSources().genericKill(), 100);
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
        var player = new ServerPlayer(realm.getServer(), realm, profile);
        player.connection = new FakePlayer(realm, profile).connection;
        player.initInventoryMenu();
        return player;
    }

    private static ChestBlockEntity notesChest(ServerLevel realm, BlockPos pos, ResourceLocation table, ServerPlayer opener) {
        var chest = new ChestBlockEntity(pos, Blocks.CHEST.defaultBlockState());
        chest.setLevel(realm);
        chest.setLootTable(table, 123L);
        chest.unpackLootTable(opener);
        return chest;
    }

    private static void verifyNotes(GameTestHelper helper, ServerLevel realm, BlockPos pos,
                                    ServerPlayer reader, ServerPlayer other, String kind, ResourceLocation table) {
        var advancement = realm.getServer().getAdvancements().getAdvancement(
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
        var stone = BlockRegistry.TAINTED_ROCK_BRICKS.get().defaultBlockState();
        try {
            helper.assertTrue(!MindlessRemnant.nearMasonry(realm, pos), "Open ground cannot spawn remnants");
            realm.setBlock(brick, stone, 2);
            helper.assertTrue(!VoicelessPriest.nearRite(realm, pos), "Ordinary masonry is not a failed rite");
            helper.assertTrue(!MindlessRemnant.nearMasonry(realm, pos), "A lone brick is not a ruin");
            realm.setBlock(neighbor, BlockRegistry.RUNIC_TAINTED_ROCK_BRICKS.get().defaultBlockState(), 2);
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
            verifyNotes(helper, realm, brick.above(), reader, other, "court", CourtCache.OFFERING.loot);
        } finally {
            realm.setBlock(brick.above(), Blocks.AIR.defaultBlockState(), 2);
            realm.setBlock(neighbor, Blocks.AIR.defaultBlockState(), 2);
            realm.setBlock(brick, Blocks.AIR.defaultBlockState(), 2);
        }
        var mob = MaledictEntities.REMNANT.get().create(realm);
        mob.moveTo(pos, 0, 0);
        mob.finalizeSpawn(realm, realm.getCurrentDifficultyAt(pos), MobSpawnType.NATURAL, null, null);
        helper.assertTrue(mob.getMobType() == VicissitudeBossEntity.VICISSITUDE
                        && mob.getMaxHealth() == 60 && mob.getArmorValue() == 10
                        && mob.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) == 13
                        && mob.getMainHandItem().is(Items.IRON_PICKAXE)
                        && mob.getMainHandItem().getDamageValue() == 187, "Remnant starts with its old tool");
        helper.assertTrue(com.sammy.malum.core.handlers.SpiritHarvestHandler.getSpiritData(mob).orElseThrow().totalSpirits == 2,
                "Remnant now yields two spirits");
    }

    private static void verifyCongregate(GameTestHelper helper, ServerLevel realm, BlockPos pos,
                                         List<net.minecraft.world.entity.Entity> spawned) {
        var type = MaledictEntities.CONGREGATE.get();
        var bud = MaledictEntities.CONGREGATE_FRAGMENT.get();
        java.util.function.LongSupplier count = () -> spawned.stream().filter(e -> e.getType() == bud).count();
        var source = realm.damageSources().generic();
        var first = type.create(realm);
        first.moveTo(pos, 0, 0);
        first.hurt(source, 10);
        helper.assertTrue(first.getHealth() == 14 && first.shedCount() == 1 && count.getAsLong() == 1,
                "24 to 14 detaches one unit");
        var restored = type.create(realm);
        restored.load(first.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
        restored.heal(10);
        restored.invulnerableTime = 0;
        restored.hurt(source, 8);
        helper.assertTrue(restored.shedCount() == 1 && count.getAsLong() == 1, "Shed units stay lost after reload and healing");
        restored.invulnerableTime = 0;
        restored.hurt(source, 8);
        helper.assertTrue(restored.shedCount() == 2 && count.getAsLong() == 2, "Exactly 8 releases the second unit");
        var burst = type.create(realm);
        burst.moveTo(pos, 0, 0);
        burst.hurt(source, 18);
        helper.assertTrue(burst.getHealth() == 6 && burst.shedCount() == 2 && count.getAsLong() == 4,
                "24 to 6 releases both units");
        var lethal = type.create(realm);
        lethal.moveTo(pos, 0, 0);
        lethal.hurt(source, 24);
        var small = bud.create(realm);
        small.moveTo(pos, 0, 0);
        small.hurt(source, 2);
        helper.assertTrue(!lethal.isAlive() && small.getHealth() == 2 && count.getAsLong() == 4,
                "Fatal hits and wounded buds never release units");
        helper.assertTrue(!ReapingDataReloadListener.REAPING_DATA.containsKey(MaledictEntities.CONGREGATE_FRAGMENT.getId())
                && !SpiritDataReloadListener.SPIRIT_DATA.containsKey(MaledictEntities.CONGREGATE_FRAGMENT.getId()),
                "No additional rewards on detached units");
        // Malum supplies a default monster spirit even when the explicit map is empty.
        helper.assertTrue(com.sammy.malum.core.handlers.SpiritHarvestHandler.getSpiritData(small).isEmpty()
                && com.sammy.malum.core.handlers.SpiritHarvestHandler.getSpiritData(restored).isEmpty(),
                "No fallback spirits for the colony or its buds");
        var killer = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(realm);
        int checkpoint = spawned.size();
        small.invulnerableTime = 0;
        com.sammy.malum.core.handlers.SoulDataHandler.exposeSoul(small);
        small.hurt(realm.damageSources().playerAttack(killer), 10);
        helper.assertTrue(!small.isAlive() && spawned.subList(checkpoint, spawned.size()).stream().noneMatch(e ->
                        e instanceof com.sammy.malum.common.entity.spirit.SpiritItemEntity
                                || e instanceof net.minecraft.world.entity.item.ItemEntity
                                || e instanceof net.minecraft.world.entity.ExperienceOrb),
                "Exposed buds must not drop spirits, items or XP");
    }

    private static void verifyInsatiate(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        var id = MaledictEntities.INSATIATE.getId();
        helper.assertTrue(!SpiritDataReloadListener.SPIRIT_DATA.containsKey(id)
                && ReapingDataReloadListener.REAPING_DATA.get(id).size() == 2, "Independent reaping without spirits");
        var beast = MaledictEntities.INSATIATE.get().create(realm);
        // Keep this manually ticked subject away from terrain hazards and the other fixtures.
        pos = pos.above(8);
        beast.moveTo(pos, 0, 0);
        beast.setNoGravity(true);
        var ears = beast.getVibrationUser();
        var chicken = EntityType.CHICKEN.create(realm);
        var rabbit = EntityType.RABBIT.create(realm);
        chicken.moveTo(pos.east(8), 0, 0);
        rabbit.moveTo(pos.west(8), 0, 0);
        ears.onReceiveVibration(realm, chicken.blockPosition(), GameEvent.STEP, chicken, null, 8);
        ears.onReceiveVibration(realm, rabbit.blockPosition(), GameEvent.STEP, rabbit, null, 8);
        helper.assertTrue(beast.action() == Insatiate.Action.ALERT && beast.getTarget() == null,
                "Different sources do not combine");
        beast.tickCount += 201;
        ears.onReceiveVibration(realm, chicken.blockPosition(), GameEvent.STEP, chicken, null, 8);
        helper.assertTrue(beast.getTarget() == null, "Expired vibration does not count");
        beast.tickCount += 200;
        ears.onReceiveVibration(realm, chicken.blockPosition(), GameEvent.STEP, chicken, null, 8);
        helper.assertTrue(beast.getTarget() == chicken && beast.action() == Insatiate.Action.HUNT,
                "Two vibrations from one prey within ten seconds");
        beast.setHealth(30);
        float beforeMeal = beast.getHealth();
        chicken.moveTo(pos, 0, 0);
        beast.doHurtTarget(chicken);
        helper.assertTrue(beast.action() == Insatiate.Action.EAT, "Killing prey starts feeding");
        for (int i = 1; i <= 39; i++) {
            beast.tickCount++;
            beast.tick();
            helper.assertTrue(beast.getHealth() == beforeMeal && beast.action() == Insatiate.Action.EAT,
                    "Meal tick " + i + " expected " + beforeMeal + ", got " + beast.getHealth() + " " + beast.action());
        }
        beast.tickCount++;
        beast.tick();
        helper.assertTrue(beast.getHealth() == beforeMeal + 6, "Meal tick 40 got " + beast.getHealth() + " " + beast.action());
        rabbit.moveTo(pos, 0, 0);
        beast.doHurtTarget(rabbit);
        helper.assertTrue(beast.action() == Insatiate.Action.EAT, "Second kill starts another meal");
        beast.hurt(realm.damageSources().generic(), 1);
        float after = beast.getHealth();
        for (int i = 0; i < 41; i++) {
            beast.tickCount++;
            beast.tick();
        }
        helper.assertTrue(beast.getHealth() == after, "Damage cancels the meal");
    }

    @GameTest(template = "test_empty", batch = "blighted_realm")
    public static void nativeClimateProducesAllRealmBiomesAndSnowfieldWeather(GameTestHelper helper) {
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
                    if (key.equals(BlightedRealm.SNOWFIELDS)) {
                        helper.assertTrue(point.temperature() <= -4500 && point.continentalness() >= -1100,
                                "Snowfields require cold, inland climate noise");
                    }
                }
            }
            LoggerFactory.getLogger(BlightedAridTest.class).info("Blighted realm climate grid seed {}: {}", seed, counts);
            helper.assertTrue(counts.size() == 6, "All six realm biomes occur in the sampled grid for seed " + seed);
            helper.assertTrue(counts.get(BlightedRealm.SALT_FLATS) < counts.get(BlightedRealm.DESERT),
                    "The arid salt flats are the less common desert variant");
        }
        verifySnowfieldFreeze(helper, realm, source);
        verifyIndependentWeather(helper, realm);
    }

    private static void verifyFrozenWell(GameTestHelper helper, ServerLevel realm, BlockPos top) {
        var piece = new FrozenWellPiece(top);
        var box = piece.getBoundingBox();
        var base = top.below(FrozenWellPiece.DEPTH);
        var chestPos = base.offset(6,0,-2);
        var footprint = BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
        for (var pos : footprint) {
            helper.assertTrue(realm.isEmptyBlock(pos), "Snowfield fixture requires clear air");
        }
        try {
            piece.postProcess(realm, realm.structureManager(), realm.getChunkSource().getGenerator(),
                    RandomSource.create(37), box, new ChunkPos(top), top);
            helper.assertTrue(realm.getBlockState(top).is(Blocks.LIGHT_GRAY_CARPET)
                    && realm.getBlockState(top.below()).is(BlockRegistry.SOLID_SOULWOOD_TRAPDOOR.get()),
                    "Carpet hides the soulwood hatch");
            helper.assertTrue(realm.getBlockState(top.offset(1,-1,1)).is(BlockRegistry.SOULWOOD_PLANKS.get())
                    && realm.getBlockState(base.offset(0,0,-1)).is(BlockRegistry.TWISTED_ROCK_BRICKS.get())
                    && realm.getBlockState(base.offset(0,3,-5)).is(BlockRegistry.SOULWOOD_BEAM.get()),
                    "The hut and chamber use local wood and masonry");
            helper.assertTrue(realm.getBlockState(top.offset(1,-1,0)).is(MaledictBlocks.CUT_FLESH_COPPER.get())
                    && realm.getBlockState(base.offset(0,-1,-3)).is(MaledictBlocks.FLESH_COPPER_GRATE.get())
                    && realm.getBlockState(base.offset(2,1,-6)).is(MaledictBlocks.FLESH_COPPER_PILLAR.get()),
                    "Copper trim marks the hatch and the sampling area");
            realm.removeBlock(top, false);
            realm.getBlockState(top.below()).use(realm, FakePlayerFactory.getMinecraft(realm),
                    InteractionHand.MAIN_HAND, new BlockHitResult(top.getCenter(), Direction.UP, top.below(), false));
            helper.assertTrue(realm.getBlockState(top.below()).getValue(BlockStateProperties.OPEN), "Hatch opens");
            for (int i = 2; i <= FrozenWellPiece.DEPTH; i++) {
                var rung = top.below(i);
                var state = realm.getBlockState(rung);
                helper.assertTrue(state.is(Blocks.LADDER) && state.canSurvive(realm, rung), "Continuous supported ladder");
            }
            var chest = (ChestBlockEntity) realm.getBlockEntity(chestPos);
            helper.assertTrue(chest != null && chest.countItem(Items.BUCKET) == 1
                    && chest.countItem(Items.BREAD) >= 2 && chest.countItem(Items.TORCH) >= 3, "Dry room supplies");
            int copper = chest.countItem(MaledictItems.FLESH_COPPER_INGOT.get());
            helper.assertTrue(copper >= 1 && copper <= 3, "Frozen well supplies 1–3 crimsonthread copper ingots");
            var lid = base.offset(0,-1,-4);
            helper.assertTrue(realm.getBlockState(lid).is(Blocks.PACKED_ICE), "Well is sealed");
            realm.removeBlock(lid, false);
            var source = lid.below();
            var bucket = MaledictBlocks.MERCURIAL_REMNANT.get().pickupBlock(realm, source, realm.getBlockState(source));
            helper.assertTrue(bucket.is(MaledictItems.MERCURIAL_REMNANT_BUCKET.get()) && realm.isEmptyBlock(source),
                    "Breaking the cap allows one source to be collected");
        } finally {
            if (realm.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) chest.clearContent();
            for (var pos : footprint) realm.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static void verifySnowfieldFreeze(GameTestHelper helper, ServerLevel realm, MultiNoiseBiomeSource source) {
        int y = realm.getMaxBuildHeight() - 8;
        var sampler = realm.getChunkSource().randomState().sampler();
        var match = source.findClosestBiome3d(new BlockPos(0, y, 0), 6400, 32, 64,
                biome -> biome.is(BlightedRealm.SNOWFIELDS), realm.getChunkSource().randomState().sampler(), realm);
        helper.assertTrue(match != null, "The running world's climate sampler locates a snowfield");
        LevelChunk chunk = null;
        var sources = new HashSet<BlockPos>();
        var origin = new ChunkPos(match.getFirst());
        for (var candidate : ChunkPos.rangeClosed(origin, 5).toList()) {
            var center = candidate.getMiddleBlockPosition(y);
            if (!source.getNoiseBiome(QuartPos.fromBlock(center.getX()), QuartPos.fromBlock(y),
                    QuartPos.fromBlock(center.getZ()), sampler).is(BlightedRealm.SNOWFIELDS)) continue;

            var loaded = realm.getChunk(candidate.x, candidate.z);
            sources.clear();
            for (var column : BlockPos.betweenClosed(center.offset(-4, 0, -4), center.offset(4, 0, 4))) {
                if (realm.isEmptyBlock(column) && realm.isEmptyBlock(column.above())
                        && realm.getBiome(column).is(BlightedRealm.SNOWFIELDS)
                        && realm.getBiome(column.above()).is(BlightedRealm.SNOWFIELDS)) {
                    sources.add(column.immutable());
                }
            }
            if (sources.size() >= 16) {
                chunk = loaded;
                break;
            }
        }
        helper.assertTrue(chunk != null, "The snowfield has room for an exposed pool inside its biome boundary");
        verifyFrozenWell(helper, realm, chunk.getPos().getMiddleBlockPosition(y - 10));

        var originals = new HashMap<BlockPos, BlockState>();
        var ice = Blocks.ICE;
        try {
            for (var pos : sources) {
                originals.put(pos, realm.getBlockState(pos));
                originals.put(pos.below(), realm.getBlockState(pos.below()));
                realm.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
                realm.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
            }
            BlockPos frozen = null;
            for (int tick = 0; tick < 16384 && frozen == null; tick++) {
                realm.tickChunk(chunk, 0);
                frozen = sources.stream().filter(pos -> realm.getBlockState(pos).is(ice)).findFirst().orElse(null);
            }
            helper.assertTrue(frozen != null, "Natural chunk ticking freezes newly placed water into vanilla ice");

            var player = FakePlayerFactory.getMinecraft(realm);
            realm.removeBlock(frozen, false);
            ice.playerDestroy(realm, player, frozen, ice.defaultBlockState(), null, new ItemStack(Items.IRON_PICKAXE));
            helper.assertTrue(realm.getBlockState(frozen).is(Blocks.WATER), "Breaking supported ice leaves water");
            for (int tick = 0; tick < 32768 && realm.getBlockState(frozen).is(Blocks.WATER); tick++) {
                realm.tickChunk(chunk, 0);
            }
            helper.assertTrue(realm.getBlockState(frozen).is(ice), "The exposed water freezes back into vanilla ice");
            realm.setBlockAndUpdate(frozen, Blocks.WATER.defaultBlockState());
            verifyFrostWalker(helper, realm, frozen);
            verifySnowfall(helper, realm, chunk, sources, originals);
        } finally {
            originals.forEach(realm::setBlockAndUpdate);
        }
    }

    private static void verifyFrostWalker(GameTestHelper helper, ServerLevel realm, BlockPos water) {
        var player = FakePlayerFactory.getMinecraft(realm);
        var position = player.position();
        boolean grounded = player.onGround();
        try {
            player.setPos(Vec3.atBottomCenterOf(water.above()));
            player.setOnGround(true);
            FrostWalkerEnchantment.onEntityMoved(player, realm, water.above(), 1);
            var frost = realm.getBlockState(water);
            helper.assertTrue(frost.is(Blocks.FROSTED_ICE) && frost.getValue(FrostedIceBlock.AGE) == 0,
                    "Frost Walker still creates vanilla frosted ice at its first age");
            helper.assertTrue(realm.getBlockTicks().hasScheduledTick(water, Blocks.FROSTED_ICE),
                    "Frost Walker still schedules the vanilla melt tick");
        } finally {
            player.setPos(position);
            player.setOnGround(grounded);
        }
    }

    private static void verifySnowfall(GameTestHelper helper, ServerLevel realm, LevelChunk chunk,
                                       Set<BlockPos> sites, Map<BlockPos, BlockState> originals) {
        var snow = Blocks.SNOW;
        var rules = realm.getGameRules().getRule(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT);
        int previousLimit = rules.get();
        float previousRain = realm.getRainLevel(1.0F);
        var area = chunk.getPos();
        for (int x = area.getMinBlockX(); x <= area.getMaxBlockX(); x++) {
            for (int z = area.getMinBlockZ(); z <= area.getMaxBlockZ(); z++) {
                var surface = realm.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z));
                originals.putIfAbsent(surface, realm.getBlockState(surface));
                originals.putIfAbsent(surface.below(), realm.getBlockState(surface.below()));
            }
        }
        for (var pos : sites) {
            helper.assertTrue(realm.getBiome(pos).value().getPrecipitationAt(pos) == Biome.Precipitation.SNOW,
                    "The snowfield uses the vanilla snow precipitation type");
            realm.setBlockAndUpdate(pos.below(), BlockRegistry.BLIGHTED_EARTH.get().defaultBlockState());
            realm.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }

        try {
            realm.setRainLevel(1.0F);
            rules.set(0, realm.getServer());
            for (int tick = 0; tick < 2048; tick++) realm.tickChunk(chunk, 0);
            helper.assertTrue(sites.stream().allMatch(realm::isEmptyBlock), "Snow accumulation honors a zero gamerule");

            rules.set(2, realm.getServer());
            for (int tick = 0; tick < 16384; tick++) realm.tickChunk(chunk, 0);
            var layers = sites.stream().map(realm::getBlockState).filter(state -> state.is(snow))
                    .map(state -> state.getValue(SnowLayerBlock.LAYERS)).toList();
            helper.assertTrue(layers.contains(2) && layers.stream().allMatch(height -> height <= 2),
                    "Natural snowfall covers blighted earth and stacks snow up to the vanilla gamerule");
            helper.assertTrue(sites.stream().noneMatch(pos -> realm.getBlockState(pos).is(MaledictBlocks.BLIGHTED_SNOW.get())),
                    "New snowfall uses the vanilla snow state");
        } finally {
            rules.set(previousLimit, realm.getServer());
            realm.setRainLevel(previousRain);
        }
    }

    private static void verifyIndependentWeather(GameTestHelper helper, ServerLevel realm) {
        var server = realm.getServer();
        var overworld = server.overworld();
        var overworldData = (ServerLevelData) overworld.getLevelData();
        var realmData = (ServerLevelData) realm.getLevelData();
        var overworldWeather = WeatherSnapshot.read(overworldData);
        var realmWeather = WeatherSnapshot.read(realmData);
        var rule = realm.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE);
        boolean previousCycle = rule.get();
        Runnable restore = () -> {
            overworldWeather.restore(overworldData);
            realmWeather.restore(realmData);
            rule.set(previousCycle, server);
        };

        try {
            var source = server.createCommandSourceStack().withSuppressedOutput();
            server.getCommands().performPrefixedCommand(source.withLevel(realm), "weather rain 2t");
            helper.assertTrue(realmData.isRaining() && realmData.getRainTime() == 2,
                    "The vanilla weather command changes the snowfield dimension's own timer");
            helper.assertTrue(WeatherSnapshot.read(overworldData).equals(overworldWeather),
                    "A command in the realm leaves the overworld weather unchanged");

            server.getCommands().performPrefixedCommand(source.withLevel(overworld), "weather clear 600t");
            helper.assertTrue(!overworldData.isRaining() && realmData.isRaining(),
                    "Clearing the overworld does not clear the realm");
            rule.set(true, server);
        } catch (RuntimeException | AssertionError failure) {
            restore.run();
            throw failure;
        }

        helper.runAfterDelay(4, () -> {
            try {
                helper.assertTrue(!realmData.isRaining() && realmData.getRainTime() > 0,
                        "The realm's vanilla weather tick ends snowfall and schedules a clear interval");
                helper.assertTrue(overworldData.getClearWeatherTime() > 0 && !overworldData.isRaining(),
                        "The realm's weather transition leaves the overworld clear");
            } finally {
                restore.run();
            }
            helper.succeed();
        });
    }

    private record WeatherSnapshot(int clearTime, int rainTime, int thunderTime, boolean raining, boolean thundering) {
        private static WeatherSnapshot read(ServerLevelData data) {
            return new WeatherSnapshot(data.getClearWeatherTime(), data.getRainTime(), data.getThunderTime(),
                    data.isRaining(), data.isThundering());
        }

        private void restore(ServerLevelData data) {
            data.setClearWeatherTime(clearTime);
            data.setRainTime(rainTime);
            data.setThunderTime(thunderTime);
            data.setRaining(raining);
            data.setThundering(thundering);
        }
    }
}
