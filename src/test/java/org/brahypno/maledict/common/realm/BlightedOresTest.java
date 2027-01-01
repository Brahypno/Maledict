package org.brahypno.maledict.common.realm;

import com.sammy.malum.common.recipe.FavorOfTheVoidRecipe;
import com.sammy.malum.common.recipe.SpiritInfusionRecipe;
import com.sammy.malum.common.recipe.SpiritFocusingRecipe;
import com.sammy.malum.common.recipe.SpiritRepairRecipe;
import com.sammy.malum.common.block.curiosities.spirit_crucible.SpiritCrucibleCoreBlockEntity;
import com.sammy.malum.registry.common.block.BlockRegistry;
import org.brahypno.maledict.common.impetus.Minerals;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.Maledict;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import org.brahypno.maledict.common.item.curio.PuppetThreads;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.common.combat.vitals.DelayedVitals;
import org.brahypno.maledict.common.entity.FleshCopperGolem;
import org.brahypno.maledict.test.GameTestScene;
import org.brahypno.maledict.data.MaledictWorldgen;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class BlightedOresTest {

    @GameTest(template = "test_empty", batch = "blighted_realm")
    public static void realmOresDropThemselvesAndCraftIntoStorage(GameTestHelper helper) {
        verifySulfur(helper);
        verifyLeadOre(helper);
        verifyFleshCopper(helper);
        verifyRawCopperBlock(helper);
        verifyCopperBulb(helper);
        verifyCopperStonecutting(helper);
        verifyBismuthOre(helper);
        verifyMineralProcessing(helper);
        verifyBracelet(helper);
        verifyFingerstalls(helper);
        verifyCopperGolem(helper);
    }

    private static void verifyMineralProcessing(GameTestHelper helper) {
        var level = helper.getLevel();
        var manager = level.getRecipeManager();
        var staff = ForgeRegistries.ITEMS.getValue(id("ephemeral_banquet"));
        helper.assertTrue(ForgeRegistries.ITEMS.containsKey(id("ephemeral_banquet")) == Maledict.IRONS,
                "Banquet registration must follow Iron installation");
        helper.assertTrue(manager.byKey(id("spirit_infusion/ephemeral_banquet")).isPresent() == Maledict.MODERN_IRONS,
                "Only modern Iron can craft the banquet staff");
        if (Maledict.MODERN_IRONS) {
            var modifiers = new ItemStack(staff).getAttributeModifiers(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            var cooldown = ForgeRegistries.ATTRIBUTES.getValue(ResourceLocation.parse("irons_spellbooks:cooldown_reduction"));
            helper.assertTrue(modifiers.get(cooldown).stream().anyMatch(modifier -> modifier.getAmount() == 0.05
                    && modifier.getOperation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE),
                    "The modern staff must grant 5% cooldown reduction in the main hand");
        } else if (Maledict.IRONS) {
            helper.assertTrue(staff.getClass() == net.minecraft.world.item.Item.class, "Legacy Iron keeps the ID as a plain item");
        }
        String prefix = "maledict:dynamic_impetus/maledict/";
        helper.assertTrue(manager.byKey(ResourceLocation.parse("maledict:dynamic_impetus/minecraft/flint/definition")).isEmpty(),
                "Explicit exclusion beats inclusion");
        var mapped = (SpiritRepairRecipe) manager.byKey(ResourceLocation.parse("maledict:test_mineral_repair")).orElseThrow();
        var testRecipe = (SpiritInfusionRecipe) manager.byKey(ResourceLocation.parse(prefix + "test_mineral/infusion")).orElseThrow();
        var testInput = testRecipe.extraItems.get(2).ingredient;
        var testSmelt = (AbstractCookingRecipe) manager.byKey(ResourceLocation.parse(prefix + "test_mineral/smelting")).orElseThrow();
        var result = testSmelt.getResultItem(level.registryAccess());
        helper.assertTrue(testInput.test(new ItemStack(Items.BRICK)) && testInput.test(new ItemStack(Items.NETHER_BRICK))
                && result.is(Items.BRICK) && result.getCount() == 2,
                "Equivalent products share one recipe with deterministic output and configured count");
        helper.assertTrue(mapped.spirits.get(0).count == 7
                && manager.byKey(ResourceLocation.parse(prefix + "test_mineral/repair")).isEmpty()
                && manager.byKey(ResourceLocation.parse(prefix + "test_mineral/blasting")).isEmpty(),
                "Mapped repair and disabled blasting do not suppress smelting");
        for (String nativeId : List.of("iron", "gold", "copper", "lead", "tin", "osmium"))
            helper.assertTrue(manager.byKey(ResourceLocation.parse(prefix + nativeId + "/definition")).isEmpty(),
                    "Native Malum material duplicated: " + nativeId);
        String path = prefix + "lumenfall_bismuth/";
        var material = ResourceLocation.parse("maledict:lumenfall_bismuth");
        var tab = org.brahypno.maledict.registry.MaledictCreativeTabs.MALEDICT;
        var displayed = new java.util.ArrayList<ItemStack>();
        var whole = Minerals.stack(Minerals.WHOLE.get(), material);
        var taggedCracked = Minerals.stack(Minerals.CRACKED.get(), material);
        var nativeImpetus = ItemRegistry.CRACKED_ALCHEMICAL_IMPETUS.get().getDefaultInstance();
        net.minecraftforge.common.ForgeHooks.onCreativeModeTabBuildContents(tab.get(), tab.getKey(),
                (params, output) -> {
                    var blank = new ItemStack(Minerals.WHOLE.get());
                    blank.setDamageValue(1);
                    output.accept(blank);
                    output.accept(Minerals.CRACKED.get());
                    output.accept(whole);
                    output.accept(taggedCracked);
                    output.accept(nativeImpetus);
                }, new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), false, level.registryAccess()),
                (stack, visibility) -> displayed.add(stack));
        helper.assertTrue(displayed.containsAll(List.of(whole, taggedCracked, nativeImpetus))
                        && displayed.stream().noneMatch(stack -> (stack.is(Minerals.WHOLE.get())
                        || stack.is(Minerals.CRACKED.get())) && Minerals.material(stack) == null),
                "Creative tabs hide only material-less dynamic impetus, even with damage NBT");
        var diamond = ResourceLocation.parse("maledict:diamond");
        var infusion = (SpiritInfusionRecipe) manager.byKey(ResourceLocation.parse(path + "infusion")).orElseThrow();
        var focus = (SpiritFocusingRecipe) manager.byKey(ResourceLocation.parse(path + "focusing")).orElseThrow();
        var precious = (SpiritFocusingRecipe) manager.byKey(ResourceLocation.parse(prefix + "diamond/focusing")).orElseThrow();
        var repair = (SpiritRepairRecipe) manager.byKey(ResourceLocation.parse(path + "repair")).orElseThrow();
        var stack = ItemStack.of(infusion.output.save(new CompoundTag()));
        stack.setDamageValue(stack.getMaxDamage() - 1);
        helper.assertTrue(focus.doesInputMatch(stack) && !precious.doesInputMatch(stack)
                && precious.time == 2700 && focus.time == 3600 && focus.output.getCount() == 1,
                "Damaged bismuth matches only its own focusing profile");
        var tiers = Map.of("lapis", 0, "emerald", 1, "diamond", 2, "lumenfall_bismuth", 3,
                "refracted_lead_bismuth_eutectic", 4, "infinity", 6);
        for (var entry : tiers.entrySet()) {
            String base = prefix + entry.getKey() + "/";
            int tier = entry.getValue();
            if (tier == 6 && !net.minecraftforge.fml.ModList.get().isLoaded("avaritia")) {
                helper.assertTrue(manager.byKey(ResourceLocation.parse(base + "definition")).isEmpty(),
                        "Absent Avaritia must not create a phantom mineral");
                continue;
            }
            var create = (SpiritInfusionRecipe) manager.byKey(ResourceLocation.parse(base + "infusion")).orElseThrow();
            var use = (SpiritFocusingRecipe) manager.byKey(ResourceLocation.parse(base + "focusing")).orElseThrow();
            var restore = (SpiritRepairRecipe) manager.byKey(ResourceLocation.parse(base + "repair")).orElseThrow();
            helper.assertTrue(create.extraItems.get(2).count == 6 * (tier + 1)
                    && create.spirits.get(0).count == (tier == 0 ? 8 : 8 * (tier + 2))
                    && use.time == 900 * (tier + 1) && use.durabilityCost == 2 * (tier + 1)
                    && use.spirits.get(0).count == (tier == 0 ? 2 : 2 * (tier + 2))
                    && use.output.getCount() == (tier == 0 ? 3 : 1)
                    && restore.spirits.get(0).count == (tier == 0 ? 16 : 28 + 4 * tier),
                    "Unexpected mineral costs for " + entry.getKey());
        }
        var pos = helper.absolutePos(new BlockPos(1, 45, 1));
        var crucible = new SpiritCrucibleCoreBlockEntity(pos, BlockRegistry.SPIRIT_CRUCIBLE.get().defaultBlockState());
        crucible.setLevel(level);
        crucible.inventory.setStackInSlot(0, stack);
        for (int i = 0; i < focus.spirits.size(); i++) crucible.spiritInventory.setStackInSlot(i, focus.spirits.get(i).getStack());
        crucible.recipe = focus;
        try {
            crucible.craft();
            var cracked = crucible.inventory.getStackInSlot(0);
            helper.assertTrue(repair.doesInputMatch(cracked)
                    && !repair.doesInputMatch(Minerals.stack(Minerals.CRACKED.get(), diamond))
                    && ItemStack.matches(SpiritRepairRecipe.getRepairRecipeOutput(cracked), infusion.output),
                    "Cracking and restoration preserve bismuth and reset damage");
            var nodes = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3),
                    e -> e.getItem().is(Minerals.NODE.get()));
            helper.assertTrue(nodes.size() == 1 && material.equals(Minerals.material(nodes.get(0).getItem())),
                    "The crucible drops bismuth nodes");
            var furnace = new SimpleContainer(nodes.get(0).getItem());
            var smelt = manager.getRecipeFor(RecipeType.SMELTING, furnace, level).orElseThrow();
            helper.assertTrue(smelt.assemble(furnace, level.registryAccess()).is(MaledictItems.LUMENFALL_BISMUTH_INGOT.get())
                    && !smelt.matches(new SimpleContainer(precious.output), level), "Node smelting respects material");
        } finally {
            level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3),
                    e -> material.equals(Minerals.material(e.getItem()))).forEach(ItemEntity::discard);
        }
    }

    private static void verifyFingerstalls(GameTestHelper helper) {
        var level = helper.getLevel();
        var scene = new GameTestScene(helper);
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "ThreadTest")) {
            @Override public float getAttackStrengthScale(float partial) { return 1; }
        };
        var pos = helper.absolutePos(new BlockPos(1, 0, 1)).atY(250).getCenter();
        player.setPos(pos);
        player.tickCount = 100;
        var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
        inventory.setCurios(Map.of("hands", new CurioStacksHandler(inventory, "hands", 1, true, true, true,
                ICurio.DropRule.DEFAULT)));
        inventory.setEquippedCurio("hands", 0, new ItemStack(MaledictItems.CRIMSONTHREAD_FINGERS.get()));
        var mobs = new java.util.ArrayList<net.minecraft.world.entity.monster.Creeper>();
        for (int i = 1; i <= 6; i++) {
            var mob = EntityType.CREEPER.create(level);
            mob.setNoAi(true);
            mob.setPos(pos.add(i, 0, 0));
            helper.assertTrue(scene.spawn(mob), "Spawn thread target");
            mobs.add(mob);
        }
        helper.assertTrue(inventory.findFirstCurio(MaledictItems.CRIMSONTHREAD_FINGERS.get()).isPresent(), "Equipped fingerstalls");
        helper.assertTrue(level.getEntitiesOfClass(net.minecraft.world.entity.monster.Creeper.class,
                player.getBoundingBox().inflate(16)).size() == 6, "All six creepers are loaded");
        helper.assertTrue(mobs.stream().allMatch(m -> player.hasLineOfSight(m) && level.getEntity(m.getId()) == m),
                "Visible and tracked targets at " + pos);
        helper.assertTrue(player.isAlive() && !player.isSpectator(), "Active fake player");
        PuppetThreads.cast(player, mobs.get(5));
        PuppetThreads.cast(player, null);
        for (int tick = 1; tick <= PuppetThreads.END; tick++) {
            player.tickCount++;
            PuppetThreads.tick(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
            for (int i = 0; i < mobs.size(); i++) {
                var mob = mobs.get(i);
                helper.assertTrue(mob.getHealth() == mob.getMaxHealth() - (tick >= 12 && i != 4 ? 3 : 0),
                        "Expected primary and nearest four to lose 3 HP at tick 12, tick " + tick + ", target " + i
                                + ", HP " + mobs.stream().map(m -> m.getHealth()).toList());
                mob.invulnerableTime = 0;
            }
        }
        mobs.forEach(mob -> mob.discard());
    }

    private static void verifyBracelet(GameTestHelper helper) {
        var level = helper.getLevel();
        var scene = new GameTestScene(helper);
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "BraceletTest"));
        var pos = helper.absolutePos(new BlockPos(1, 65, 1)).getCenter();
        player.setPos(pos);
        var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
        var slots = new CurioStacksHandler(inventory, "bracelet", 2, true, true, true, ICurio.DropRule.DEFAULT);
        var rune = new CurioStacksHandler(inventory, "rune", 1, true, true, true, ICurio.DropRule.DEFAULT);
        inventory.setCurios(Map.of("bracelet", slots, "rune", rune));
        var bracelet = MaledictItems.CRIMSONTHREAD_BRACELET.get();
        var recipe = SpiritInfusionRecipe.getRecipe(level, r -> r.output.is(bracelet));
        helper.assertTrue(recipe != null && recipe.output.getCount() == 1 && recipe.input.count == 4
                && recipe.input.getItem() == MaledictItems.FLESH_COPPER_INGOT.get()
                && recipe.extraItems.size() == 2
                && recipe.extraItems.stream().anyMatch(i -> i.count == 2 && i.getItem() == ItemRegistry.LIVING_FLESH.get())
                && recipe.extraItems.stream().anyMatch(i -> i.count == 1 && i.getItem() == MaledictItems.HYLIC_MARROW.get())
                && recipe.spirits.size() == 2
                && recipe.spirits.stream().anyMatch(s -> s.type == SpiritTypeRegistry.SACRED_SPIRIT && s.count == 16)
                && recipe.spirits.stream().anyMatch(s -> s.type == SpiritTypeRegistry.EARTHEN_SPIRIT && s.count == 16),
                "Spirit infusion uses the two flesh materials and sixteen of each spirit");
        inventory.setEquippedCurio("bracelet", 0, new ItemStack(bracelet));
        inventory.setEquippedCurio("bracelet", 1, new ItemStack(bracelet));
        Runnable pulse = () -> {
            player.tickCount += 10;
            MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player));
        };
        var large = EntityType.WOLF.create(level);
        var small = EntityType.WOLF.create(level);
        var other = EntityType.WOLF.create(level);
        for (var wolf : List.of(large, small, other)) {
            wolf.setPos(pos);
            wolf.setNoAi(true);
            wolf.setTame(true);
            wolf.setOwnerUUID(wolf == other ? UUID.randomUUID() : player.getUUID());
            wolf.getAttribute(Attributes.MAX_HEALTH).setBaseValue(wolf == large ? 40 : 20);
            wolf.setHealth(wolf == other ? 1 : 10);
            helper.assertTrue(scene.spawn(wolf), "Spawn bracelet fixture");
        }
        player.setAbsorptionAmount(4);
        large.setPos(pos.add(0, 32, 0));
        pulse.run();
        helper.assertTrue(player.getHealth() == 17.5F && large.getHealth() == 12.5F && small.getHealth() == 10
                && other.getHealth() == 1 && player.getAbsorptionAmount() == 4 && player.hurtTime == 0,
                "Two bracelets transfer once at 32 blocks, ignoring another owner's wolf and absorption");
        for (int i = 0; i < 30; i++) pulse.run();
        helper.assertTrue(Math.abs(player.getHealth() - 10) < 0.001 && Math.abs(large.getHealth() - 20) < 0.001
                && Math.abs(small.getHealth() - 10) < 0.001, "Different capacities converge to 50 percent");
        large.setPos(pos.add(0, 32.1, 0));
        player.setHealth(0.25F);
        small.setHealth(1.25F);
        for (int i = 0; i < 25; i++) pulse.run();
        helper.assertTrue(Math.abs(player.getHealth() - 0.75F) < 0.001 && Math.abs(small.getHealth() - 0.75F) < 0.001,
                "A pet can safely give its owner health below one point, outside pets are excluded");
        inventory.setEquippedCurio("bracelet", 0, ItemStack.EMPTY);
        inventory.setEquippedCurio("rune", 0, new ItemStack(MaledictItems.RUNE_OF_MELANCHOLIA.get()));
        player.setHealth(4);
        small.setHealth(20);
        pulse.run();
        helper.assertTrue(player.getHealth() == 4 && DelayedVitals.get(player).pool().pendingHeal() == 2
                && small.getHealth() == 18, "Queued healing is paid for once, even from the second slot");
        inventory.setEquippedCurio("bracelet", 1, ItemStack.EMPTY);
        player.setHealth(20);
        pulse.run();
        helper.assertTrue(player.getHealth() == 20, "Removing the bracelet stops transfers");
        List.of(large, small, other).forEach(wolf -> wolf.discard());
    }

    private static void verifyCopperGolem(GameTestHelper helper) {
        var level = helper.getLevel();
        var scene = new GameTestScene(helper);
        var pos = helper.absolutePos(new BlockPos(1, 2, 1)).above(32);
        scene.platform(pos, 3, 2, 1, 4);
        scene.setBlock(pos, MaledictBlocks.FLESH_COPPER_BLOCK.get().defaultBlockState());
        scene.setBlock(pos.above(), Blocks.CARVED_PUMPKIN.defaultBlockState());
        helper.runAfterDelay(3, () -> {
            var golems = level.getEntitiesOfClass(FleshCopperGolem.class, new AABB(pos));
            golems.forEach(scene::track);
            helper.assertTrue(golems.size() == 1 && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above()),
                    "Pumpkin and copper become one golem");
            var golem = golems.get(0);
            var player = helper.makeMockPlayer();
            var hand = InteractionHand.MAIN_HAND;
            var ingot = MaledictItems.FLESH_COPPER_INGOT.get();
            player.getAbilities().instabuild = false;
            player.setItemInHand(hand, new ItemStack(ingot, 4));
            golem.setHealth(13);
            golem.interact(player, hand);
            helper.assertTrue(golem.getHealth() == 18 && golem.getMainHandItem().isEmpty()
                    && player.getMainHandItem().getCount() == 3, "Repair before transfer");
            golem.interact(player, hand);
            helper.assertTrue(golem.getHealth() == 20 && golem.getMainHandItem().isEmpty()
                    && player.getMainHandItem().getCount() == 2, "Last repair keeps surplus ingots");
            golem.interact(player, hand);
            helper.assertTrue(golem.getMainHandItem().is(ingot) && golem.getMainHandItem().getCount() == 2
                    && player.getMainHandItem().isEmpty(), "Only the next click hands over the stack");
            golem.interact(player, hand);
            player.setItemInHand(hand, new ItemStack(Items.DIAMOND_SWORD));
            golem.interact(player, hand);
            helper.assertTrue(!golem.isPatrolling() && player.getMainHandItem().isEmpty(), "Starts stationary");
            golem.setHealth(15);
            player.setItemInHand(hand, new ItemStack(ingot, 4));
            golem.interact(player, hand);
            helper.assertTrue(golem.getHealth() == 20 && golem.getMainHandItem().is(Items.DIAMOND_SWORD)
                    && player.getMainHandItem().getCount() == 3, "Repair while armed keeps the sword");
            golem.interact(player, hand);
            golem.setHealth(15);
            player.setShiftKeyDown(true);
            golem.interact(player, hand);
            helper.assertTrue(golem.isPatrolling() && golem.getHealth() == 15 && golem.getMainHandItem().is(Items.DIAMOND_SWORD)
                    && player.getMainHandItem().getCount() == 3, "Patrol keeps both hands intact");
            golem.interact(player, hand);
            player.setShiftKeyDown(false);
            helper.assertTrue(!golem.isPatrolling(), "Shift again stops patrol");
            golem.swing(hand);
            helper.runAfterDelay(3, () -> helper.assertTrue(golem.getAttackAnim(1) > 0,
                    "Swing advances the arm and attack flash"));

            var cage = pos.west(2);
            var spawner = new SpawnerBlockEntity(cage, Blocks.SPAWNER.defaultBlockState()).getSpawner();
            var data = spawner.save(new CompoundTag());
            data.putShort("RequiredPlayerRange", (short) 1);
            spawner.load(level, cage, data);
            spawner.serverTick(level, cage);
            helper.assertTrue(spawner.save(new CompoundTag()).getShort("Delay") == 20, "Outside cage range");
            data.putShort("RequiredPlayerRange", (short) 3);
            spawner.load(level, cage, data);
            spawner.serverTick(level, cage);
            helper.assertTrue(spawner.save(new CompoundTag()).getShort("Delay") == 19, "Golem activates cage");

            var blaze = EntityType.BLAZE.create(level);
            // Fix the 0-1 rod roll, leaving the vanilla killed_by_player condition intact.
            var tag = blaze.saveWithoutId(new CompoundTag());
            tag.putString("DeathLootTable", EntityType.BLAZE.getDefaultLootTable().toString());
            tag.putLong("DeathLootTableSeed", 1L);
            blaze.load(tag);
            blaze.setNoAi(true);
            blaze.setHealth(6);
            blaze.moveTo(pos.east(2), 0, 0);
            helper.assertTrue(scene.spawn(blaze), "Spawn combat fixture");
            helper.runAfterDelay(22, () -> {
                var area = new AABB(pos.east(2)).inflate(2);
                var loot = level.getEntitiesOfClass(ItemEntity.class, area);
                var experience = level.getEntitiesOfClass(ExperienceOrb.class, area);
                loot.forEach(scene::track);
                experience.forEach(scene::track);
                helper.assertTrue(blaze.getLastHurtByMob() instanceof FakePlayer && blaze.isDeadOrDying()
                        && golem.getMainHandItem().getDamageValue() == 1, "One charged fake player sword strike");
                helper.assertTrue(loot.stream().anyMatch(drop -> drop.getItem().is(Items.BLAZE_ROD))
                        && !experience.isEmpty(), "Player-only blaze rod and experience drop");
                loot.forEach(ItemEntity::discard);
                player.setItemInHand(hand, ItemStack.EMPTY);
                golem.interact(player, hand);
                helper.assertTrue(player.getMainHandItem().getDamageValue() == 1 && golem.getMainHandItem().isEmpty(),
                        "Empty hand retrieves the used sword");
                player.setItemInHand(hand, new ItemStack(Items.STICK, 3));
                golem.interact(player, hand);
                golem.hurt(level.damageSources().generic(), 100);
                var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1));
                drops.forEach(scene::track);
                helper.assertTrue(drops.size() == 3
                        && drops.stream().anyMatch(i -> i.getItem().is(Items.STICK) && i.getItem().getCount() == 3)
                        && drops.stream().anyMatch(i -> i.getItem().is(Items.CARVED_PUMPKIN))
                        && drops.stream().anyMatch(i -> i.getItem().is(MaledictItems.FLESH_COPPER_BLOCK.get())),
                        "Death drops materials and the full held stack once");
                helper.succeed();
            });
        });
    }

    private static void verifySulfur(GameTestHelper helper) {
        var state = MaledictBlocks.ASHEN_SULFUR_CLUSTER.get().defaultBlockState();
        var pos = helper.absolutePos(new BlockPos(1, 2, 1));
        var pick = new ItemStack(Items.WOODEN_PICKAXE);
        helper.assertTrue(state.requiresCorrectToolForDrops() && pick.isCorrectToolForDrops(state),
                "Clusters require a pickaxe of any tier");
        var silk = pick.copy();
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        var intact = Block.getDrops(state, helper.getLevel(), pos, null, null, silk);
        helper.assertTrue(intact.size() == 1 && intact.get(0).is(MaledictItems.ASHEN_SULFUR_CLUSTER.get()),
                "Silk Touch preserves a placeable cluster");
        var level = helper.getLevel();
        level.setBlockAndUpdate(pos.below(), MaledictBlocks.VENTSTONE.get().defaultBlockState());
        level.setBlockAndUpdate(pos, Block.byItem(intact.get(0).getItem()).defaultBlockState());
        level.destroyBlock(pos.below(), false);
        var detached = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1),
                item -> item.getItem().is(MaledictItems.ASHEN_SULFUR.get()));
        boolean droppedOne = detached.size() == 1 && detached.get(0).getItem().getCount() == 1;
        detached.forEach(ItemEntity::discard);
        helper.assertTrue(level.isEmptyBlock(pos) && droppedOne, "Loss of support drops one sulfur");
        for (int fortune = 0; fortune <= 3; fortune++) {
            var tool = pick.copy();
            if (fortune > 0) tool.enchant(Enchantments.BLOCK_FORTUNE, fortune);
            var params = new LootParams.Builder(helper.getLevel()).withParameter(LootContextParams.BLOCK_STATE, state)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, tool).create(LootContextParamSets.BLOCK);
            var table = helper.getLevel().getServer().getLootData().getLootTable(state.getBlock().getLootTable());
            int max = 0;
            for (long seed = 1; seed <= 256; seed++) {
                var drops = table.getRandomItems(params, seed);
                helper.assertTrue(drops.size() == 1 && drops.get(0).is(MaledictItems.ASHEN_SULFUR.get()),
                        "Mining a cluster yields sulfur");
                max = Math.max(max, drops.get(0).getCount());
            }
            helper.assertTrue(max == 3 + fortune, "Each Fortune level adds at most one sulfur");
        }
    }

    private static void verifyLeadOre(GameTestHelper helper) {
        var level = helper.getLevel();
        var pick = new ItemStack(Items.IRON_PICKAXE);
        var silk = pick.copy();
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        var fortune = pick.copy();
        fortune.enchant(Enchantments.BLOCK_FORTUNE, 3);
        for (Block ore : new Block[]{MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(), MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get()}) {
            var state = ore.defaultBlockState();
            helper.assertTrue(pick.isCorrectToolForDrops(state) && !new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(state),
                    "Both ores require an iron-tier pickaxe or better");
            var drops = Block.getDrops(state, level, helper.absolutePos(BlockPos.ZERO), null, null, pick);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get())
                            && drops.get(0).getCount() >= 3 && drops.get(0).getCount() <= 4,
                    "Either host drops three or four fragments like a Cthonic Gold Ore");
            var silkDrops = Block.getDrops(state, level, helper.absolutePos(BlockPos.ZERO), null, null, silk);
            helper.assertTrue(silkDrops.size() == 1 && silkDrops.get(0).is(ore.asItem()),
                    "Silk Touch preserves the corresponding host variant");
            var params = new LootParams.Builder(level).withParameter(LootContextParams.BLOCK_STATE, state)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .withParameter(LootContextParams.TOOL, fortune).create(LootContextParamSets.BLOCK);
            var table = level.getServer().getLootData().getLootTable(ore.getLootTable());
            for (long seed = 1; seed <= 16; seed++) {
                var fortunateDrops = table.getRandomItems(params, seed);
                helper.assertTrue(fortunateDrops.size() == 1 && fortunateDrops.get(0).is(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get())
                                && fortunateDrops.get(0).getCount() >= 3 && fortunateDrops.get(0).getCount() <= 4,
                        "Fortune III must not raise the Cthonic-Gold yield of three to four fragments");
            }
        }
        var recipe = (CraftingRecipe) level.getRecipeManager().byKey(id("malignant_lead_from_fragments")).orElseThrow();
        var grid = new TransientCraftingContainer(FakePlayerFactory.getMinecraft(level).inventoryMenu, 3, 3);
        for (int slot = 0; slot < 9; slot++) grid.setItem(slot, new ItemStack(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get()));
        helper.assertTrue(recipe.matches(grid, level), "Nine fragments craft without a required arrangement");
        var result = recipe.assemble(grid, level.registryAccess());
        helper.assertTrue(result.is(ItemRegistry.MALIGNANT_LEAD.get()) && result.getCount() == 1,
                "The result is one existing Malum malignant lead, not a second resource");
        grid.setItem(8, ItemStack.EMPTY);
        helper.assertTrue(!recipe.matches(grid, level), "Eight fragments must not craft a lead");
        var favor = (FavorOfTheVoidRecipe) level.getRecipeManager().byKey(id("void_favor/malignant_lead_fragment")).orElseThrow();
        helper.assertTrue(favor.doesInputMatch(new ItemStack(ItemRegistry.CTHONIC_GOLD_FRAGMENT.get())),
                "The weeping well swallows a Cthonic Gold Fragment");
        helper.assertTrue(favor.output.is(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get()) && favor.output.getCount() == 1,
                "The well returns one malignant lead fragment per cthonic gold fragment");
        helper.assertTrue(!favor.doesInputMatch(new ItemStack(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get())),
                "The well does not swallow the fragment it produces");
    }

    private static void verifyFleshCopper(GameTestHelper helper) {
        var level = helper.getLevel();
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        for (var key : List.of(BlightedRealm.WASTES, BlightedRealm.SNOWFIELDS, BlightedRealm.DESERT,
                BlightedRealm.SALT_FLATS, BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP)) {
            var features = biomes.getOrThrow(key).getGenerationSettings().features().stream()
                    .flatMap(set -> set.stream()).toList();
            helper.assertTrue(features.stream().filter(f -> f.is(MaledictWorldgen.PLACED_FLESH_COPPER_ORE)).count() == 1
                            && features.stream().noneMatch(f -> f.is(OrePlacements.ORE_COPPER) || f.is(OrePlacements.ORE_COPPER_LARGE)),
                    "Expected only flesh copper in " + key.location());
        }
        var router = level.registryAccess().registryOrThrow(Registries.NOISE_SETTINGS).getOrThrow(BlightedRealm.NOISE).noiseRouter();
        helper.assertTrue(router.veinToggle().maxValue() <= 0 && router.veinToggle().minValue() < 0,
                "Noise veins must allow iron but exclude vanilla copper");

        var raw = MaledictItems.RAW_FLESH_COPPER.get();
        var ingot = MaledictItems.FLESH_COPPER_INGOT.get();
        var storage = MaledictItems.FLESH_COPPER_BLOCK.get();
        var stone = new ItemStack(Items.STONE_PICKAXE);
        var silk = stone.copy();
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        var fortune = stone.copy();
        fortune.enchant(Enchantments.BLOCK_FORTUNE, 3);
        var pos = helper.absolutePos(BlockPos.ZERO);
        for (var ore : List.of(MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(), MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get())) {
            var state = ore.defaultBlockState();
            helper.assertTrue(state.is(Tags.Blocks.ORE_RATES_DENSE) && new ItemStack(ore).is(Tags.Items.ORE_RATES_DENSE),
                    "Both ore blocks and their items have the dense ore rate");
            helper.assertTrue(stone.isCorrectToolForDrops(state) && !new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(state)
                            && state.is(MaledictTags.BLIGHTED_REALM_ORES) && !state.is(Tags.Blocks.ORES_COPPER),
                    "Flesh copper requires stone and stays separate from ordinary copper");
            var drops = Block.getDrops(state, level, pos, null, null, stone);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(raw) && drops.get(0).getCount() >= 2
                            && drops.get(0).getCount() <= 5, "Stone pickaxe yields 2–5 raw flesh copper");
            var intact = Block.getDrops(state, level, pos, null, null, silk);
            helper.assertTrue(intact.size() == 1 && intact.get(0).is(ore.asItem()), "Silk Touch preserves the host");
            var params = new LootParams.Builder(level).withParameter(LootContextParams.BLOCK_STATE, state)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, fortune).create(LootContextParamSets.BLOCK);
            var table = level.getServer().getLootData().getLootTable(ore.getLootTable());
            int max = 0;
            for (long seed = 1; seed <= 32; seed++) {
                var bonus = table.getRandomItems(params, seed);
                helper.assertTrue(bonus.size() == 1 && bonus.get(0).is(raw), "Fortune preserves the raw material");
                max = Math.max(max, bonus.get(0).getCount());
            }
            helper.assertTrue(max > 5 && max <= 20, "Fortune III uses the copper multiplier");
        }

        var recipes = level.getRecipeManager();
        for (var item : List.of(raw, MaledictItems.TAINTED_FLESH_COPPER_ORE.get(), MaledictItems.TWISTED_FLESH_COPPER_ORE.get())) {
            var input = new SimpleContainer(new ItemStack(item));
            var furnace = recipes.getRecipeFor(RecipeType.SMELTING, input, level).orElseThrow();
            var blast = recipes.getRecipeFor(RecipeType.BLASTING, input, level).orElseThrow();
            helper.assertTrue(furnace.assemble(input, level.registryAccess()).is(ingot) && furnace.getCookingTime() == 200
                            && blast.assemble(input, level.registryAccess()).is(ingot) && blast.getCookingTime() == 100,
                    "Both furnaces yield flesh copper, including from silk-touched ore");
        }
        var grid = new TransientCraftingContainer(FakePlayerFactory.getMinecraft(level).inventoryMenu, 3, 3);
        for (int i = 0; i < 9; i++) grid.setItem(i, new ItemStack(ingot));
        var packed = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().assemble(grid, level.registryAccess());
        helper.assertTrue(packed.is(storage) && packed.getCount() == 1, "Nine ingots yield one storage block");
        grid.clearContent();
        grid.setItem(0, packed);
        var unpacked = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().assemble(grid, level.registryAccess());
        helper.assertTrue(unpacked.is(ingot) && unpacked.getCount() == 9, "All nine ingots are recoverable");
    }

    private static void verifyRawCopperBlock(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipes = level.getRecipeManager();
        var raw = MaledictItems.RAW_FLESH_COPPER.get();
        var rawBlock = MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get();
        var storage = MaledictBlocks.FLESH_COPPER_BLOCK.get().asItem();
        var grid = new TransientCraftingContainer(FakePlayerFactory.getMinecraft(level).inventoryMenu, 3, 3);
        for (int i = 0; i < 9; i++) grid.setItem(i, new ItemStack(raw));
        var packed = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().assemble(grid, level.registryAccess());
        helper.assertTrue(packed.is(rawBlock.asItem()) && packed.getCount() == 1, "Nine raw pieces pack into one raw block");
        grid.clearContent();
        grid.setItem(0, packed);
        var pieces = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().assemble(grid, level.registryAccess());
        helper.assertTrue(pieces.is(raw) && pieces.getCount() == 9, "Unpacking recovers all nine raw pieces");
        var state = rawBlock.defaultBlockState();
        var pick = new ItemStack(Items.STONE_PICKAXE);
        var drops = Block.getDrops(state, level, helper.absolutePos(BlockPos.ZERO), null, null, pick);
        helper.assertTrue(pick.isCorrectToolForDrops(state) && !new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(state)
                && drops.size() == 1 && drops.get(0).is(rawBlock.asItem()) && drops.get(0).getCount() == 1,
                "Mining with a stone pickaxe recovers the raw block intact");
        var input = new SimpleContainer(packed);
        var furnace = recipes.getRecipeFor(RecipeType.SMELTING, input, level).orElseThrow();
        var blast = recipes.getRecipeFor(RecipeType.BLASTING, input, level).orElseThrow();
        helper.assertTrue(furnace.getCookingTime() == 1800 && blast.getCookingTime() == 900, "Cook for nine pieces");
        for (AbstractCookingRecipe recipe : List.of(furnace, blast)) {
            var result = recipe.assemble(input, level.registryAccess());
            helper.assertTrue(result.is(storage) && result.getCount() == 1 && recipe.getExperience() == 6.3F,
                    "Both furnaces produce one refined block and 6.3 XP");
        }
    }

    private static void verifyCopperStonecutting(GameTestHelper helper) {
        var level = helper.getLevel();
        var storage = MaledictItems.FLESH_COPPER_BLOCK.get();
        var cut = MaledictItems.CUT_FLESH_COPPER.get();
        for (var source : List.of(storage, cut)) {
            var input = new SimpleContainer(new ItemStack(source));
            var results = level.getRecipeManager().getRecipesFor(RecipeType.STONECUTTING, input, level).stream()
                    .map(recipe -> recipe.assemble(input, level.registryAccess())).toList();
            helper.assertTrue(results.stream().anyMatch(stack -> stack.is(MaledictItems.CUT_FLESH_COPPER_SLAB.get()) && stack.getCount() == 2)
                    && results.stream().anyMatch(stack -> stack.is(MaledictItems.CUT_FLESH_COPPER_STAIRS.get()) && stack.getCount() == 1),
                    "Cut either block into two slabs or one stair");
            helper.assertTrue(results.stream().noneMatch(stack -> stack.is(MaledictItems.FLESH_COPPER_BULB.get())),
                    "The bulb also requires redstone and a blaze rod");
            if (source == storage) {
                for (var target : List.of(cut, MaledictItems.FLESH_COPPER_PILLAR.get(), MaledictItems.FLESH_COPPER_GRATE.get())) {
                    helper.assertTrue(results.stream().anyMatch(stack -> stack.is(target) && stack.getCount() == 1),
                            "Missing one-to-one stonecutting recipe for " + target);
                }
            }
        }
    }

    private static void verifyCopperBulb(GameTestHelper helper) {
        var level = helper.getLevel();
        var bulb = helper.absolutePos(new BlockPos(1, 2, 1));
        var source = bulb.east();
        var previous = level.getBlockState(bulb);
        var power = level.getBlockState(source);
        try {
            level.setBlockAndUpdate(source, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(bulb, MaledictBlocks.FLESH_COPPER_BULB.get().defaultBlockState());
            assertBulb(helper, bulb, false, false);
            level.setBlockAndUpdate(source, Blocks.REDSTONE_BLOCK.defaultBlockState());
            assertBulb(helper, bulb, true, true);
            level.updateNeighborsAt(source, Blocks.REDSTONE_BLOCK);
            assertBulb(helper, bulb, true, true);
            level.setBlockAndUpdate(source, Blocks.AIR.defaultBlockState());
            assertBulb(helper, bulb, false, true);
            level.setBlockAndUpdate(source, Blocks.REDSTONE_BLOCK.defaultBlockState());
            assertBulb(helper, bulb, true, false);
            level.setBlockAndUpdate(bulb, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(bulb, MaledictBlocks.FLESH_COPPER_BULB.get().defaultBlockState());
            assertBulb(helper, bulb, true, true);
        } finally {
            level.setBlockAndUpdate(source, power);
            level.setBlockAndUpdate(bulb, previous);
        }
    }

    private static void assertBulb(GameTestHelper helper, BlockPos pos, boolean powered, boolean lit) {
        var level = helper.getLevel();
        var state = level.getBlockState(pos);
        int signal = lit ? 15 : 0;
        helper.assertTrue(state.getValue(BlockStateProperties.POWERED) == powered && state.getValue(BlockStateProperties.LIT) == lit
                && state.getLightEmission(level, pos) == signal && state.hasAnalogOutputSignal()
                && state.getAnalogOutputSignal(level, pos) == signal, "Bulb powered=" + powered + ", lit=" + lit);
    }

    private static void verifyBismuthOre(GameTestHelper helper) {
        var level = helper.getLevel();
        Block ore = MaledictBlocks.LUMENFALL_BISMUTH_ORE.get();
        Block storage = MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get();
        var oreStack = new ItemStack(ore);
        var storageStack = new ItemStack(storage);
        var ingot = MaledictItems.LUMENFALL_BISMUTH_INGOT.get();
        var ingotStack = new ItemStack(ingot);
        var diamond = new ItemStack(Items.DIAMOND_PICKAXE);
        var iron = new ItemStack(Items.IRON_PICKAXE);

        helper.assertTrue(diamond.isCorrectToolForDrops(ore.defaultBlockState())
                        && !iron.isCorrectToolForDrops(ore.defaultBlockState())
                        && diamond.isCorrectToolForDrops(storage.defaultBlockState())
                        && !iron.isCorrectToolForDrops(storage.defaultBlockState()),
                "The deep ore and its storage block require a diamond pickaxe");
        var oreDrops = Block.getDrops(ore.defaultBlockState(), level, helper.absolutePos(BlockPos.ZERO), null, null, diamond);
        helper.assertTrue(oreDrops.size() == 1 && oreDrops.get(0).is(MaledictItems.LUMENFALL_BISMUTH_ORE.get())
                        && oreDrops.get(0).getCount() == 1,
                "The ore drops itself once, without Silk Touch");
        var storageDrops = Block.getDrops(storage.defaultBlockState(), level, helper.absolutePos(BlockPos.ZERO), null, null, diamond);
        helper.assertTrue(storageDrops.size() == 1 && storageDrops.get(0).is(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get()),
                "The storage block drops itself");
        var fortune = diamond.copy();
        fortune.enchant(Enchantments.BLOCK_FORTUNE, 3);
        var params = new LootParams.Builder(level).withParameter(LootContextParams.BLOCK_STATE, ore.defaultBlockState())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .withParameter(LootContextParams.TOOL, fortune).create(LootContextParamSets.BLOCK);
        var table = level.getServer().getLootData().getLootTable(ore.getLootTable());
        for (long seed = 1; seed <= 16; seed++) {
            var drops = table.getRandomItems(params, seed);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(MaledictItems.LUMENFALL_BISMUTH_ORE.get())
                            && drops.get(0).getCount() == 1,
                    "Fortune must not multiply the ore's self drop");
        }

        helper.assertTrue(ore.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE)
                        && ore.defaultBlockState().is(BlockTags.NEEDS_DIAMOND_TOOL)
                        && storage.defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE)
                        && storage.defaultBlockState().is(BlockTags.NEEDS_DIAMOND_TOOL),
                "Both blocks carry the vanilla pickaxe and diamond-tier tags");
        helper.assertTrue(ore.defaultBlockState().is(Tags.Blocks.ORES)
                        && storage.defaultBlockState().is(Tags.Blocks.STORAGE_BLOCKS)
                        && ore.defaultBlockState().is(MaledictTags.BLIGHTED_REALM_ORES)
                        && MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get().defaultBlockState()
                        .is(MaledictTags.BLIGHTED_REALM_ORES)
                        && MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get().defaultBlockState()
                        .is(MaledictTags.BLIGHTED_REALM_ORES),
                "Forge tags mark the ore and storage block, and all realm ores share a dedicated block tag");
        helper.assertTrue(oreStack.is(Tags.Items.ORES)
                        && storageStack.is(Tags.Items.STORAGE_BLOCKS)
                        && ingotStack.is(Tags.Items.INGOTS)
                        && oreStack.is(MaledictTags.BLIGHTED_REALM_ORE_ITEMS)
                        && new ItemStack(MaledictItems.TAINTED_MALIGNANT_LEAD_ORE.get())
                        .is(MaledictTags.BLIGHTED_REALM_ORE_ITEMS)
                        && new ItemStack(MaledictItems.TWISTED_MALIGNANT_LEAD_ORE.get())
                        .is(MaledictTags.BLIGHTED_REALM_ORE_ITEMS),
                "The item forms carry the matching Forge tags and the realm-ore item tag");

        var recipes = level.getRecipeManager();
        var smelting = (AbstractCookingRecipe) recipes.byKey(
                id("lumenfall_bismuth_ingot_from_smelting_lumenfall_bismuth_ore")).orElseThrow();
        helper.assertTrue(smelting.getCookingTime() == 200 && smelting.getExperience() == 2.0F
                        && smelting.getResultItem(level.registryAccess()).is(ingot),
                "A furnace turns one ore block into one ingot in 200 ticks");
        var blasting = (AbstractCookingRecipe) recipes.byKey(
                id("lumenfall_bismuth_ingot_from_blasting_lumenfall_bismuth_ore")).orElseThrow();
        helper.assertTrue(blasting.getCookingTime() == 100 && blasting.getExperience() == 2.0F
                        && blasting.getResultItem(level.registryAccess()).is(ingot),
                "A blast furnace halves the time without changing the yield");

        var grid = new TransientCraftingContainer(FakePlayerFactory.getMinecraft(level).inventoryMenu, 3, 3);
        for (int slot = 0; slot < 9; slot++) grid.setItem(slot, ingotStack.copy());
        var storageRecipe = (CraftingRecipe) recipes.byKey(id("lumenfall_bismuth_block")).orElseThrow();
        var storageResult = storageRecipe.assemble(grid, level.registryAccess());
        helper.assertTrue(storageRecipe.matches(grid, level)
                        && storageResult.is(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get()) && storageResult.getCount() == 1,
                "Nine ingots craft one storage block");
        grid.setItem(8, ItemStack.EMPTY);
        helper.assertTrue(!storageRecipe.matches(grid, level), "Eight ingots must not craft the storage block");
        grid.clearContent();
        grid.setItem(0, storageStack.copy());
        var ingotRecipe = (CraftingRecipe) recipes.byKey(id("lumenfall_bismuth_ingot_from_block")).orElseThrow();
        var ingotResult = ingotRecipe.assemble(grid, level.registryAccess());
        helper.assertTrue(ingotRecipe.matches(grid, level) && ingotResult.is(ingot) && ingotResult.getCount() == 9,
                "One storage block unpacks into nine ingots");
        grid.setItem(0, ItemStack.EMPTY);
        helper.assertTrue(!ingotRecipe.matches(grid, level), "An empty grid must not yield ingots");

        ServerLevel realm = level.getServer().getLevel(BlightedRealm.LEVEL);
        helper.assertTrue(realm != null, "The blighted realm loads on the game-test server");
        var settings = realm.getBiome(BlockPos.ZERO).value().getGenerationSettings();
        helper.assertTrue(settings.features().stream().flatMap(set -> set.stream())
                        .anyMatch(placed -> placed.is(MaledictWorldgen.PLACED_LUMENFALL_BISMUTH_ORE_LARGE))
                        && settings.features().stream().flatMap(set -> set.stream())
                        .anyMatch(placed -> placed.is(MaledictWorldgen.PLACED_LUMENFALL_BISMUTH_ORE_SMALL)),
                "Both deep ore veins are connected to natural biome generation");
        var configured = realm.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        var large = configured.getOrThrow(MaledictWorldgen.LUMENFALL_BISMUTH_ORE_LARGE);
        var largeConfig = (OreConfiguration) large.config();
        helper.assertTrue(large.feature() == Feature.SCATTERED_ORE && largeConfig.size == 3
                        && largeConfig.discardChanceOnAirExposure == 1.0F
                        && largeConfig.targetStates.size() == 1
                        && largeConfig.targetStates.get(0).state.is(ore),
                "The large vein copies ancient debris: three blocks, air exposure always discarded, twisted rock only");
        var small = configured.getOrThrow(MaledictWorldgen.LUMENFALL_BISMUTH_ORE_SMALL);
        var smallConfig = (OreConfiguration) small.config();
        helper.assertTrue(small.feature() == Feature.SCATTERED_ORE && smallConfig.size == 2
                        && smallConfig.discardChanceOnAirExposure == 1.0F
                        && smallConfig.targetStates.size() == 1
                        && smallConfig.targetStates.get(0).state.is(ore),
                "The small vein copies ancient debris: two blocks, air exposure always discarded, twisted rock only");
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("maledict", path);
    }
}
