package org.brahypno.maledict.common.entity.vicissitude;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.changelib.protection.ai.AiProtection;
import org.brahypno.maledict.common.combat.DamageAdaptation;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.common.entity.vicissitude.rig.VicissitudeRig;

import java.lang.reflect.Method;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;

/** Exercises the registered encounter itself, including virtual weapons, NBT and world ledger. */
@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class FirstVicissitudeEntityTest {
    @GameTest(template = "test_empty", batch = "vicissitude_regressions")
    public static void bystandersStaySafeAndCreativePlayersLoseAggroInBothPhases(GameTestHelper helper) throws Exception {
        Map<UUID, ServerPlayer> online = onlinePlayers(helper);
        for (boolean phaseTwo : new boolean[]{false, true}) {
            FirstVicissitudeBossEntity boss = spawn(helper, phaseTwo ? phaseTwoTag() : new CompoundTag());
            UUID identity = UUID.randomUUID();
            FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(identity, "NeutralTest"));
            player.setGameMode(GameType.SURVIVAL);
            player.setPos(boss.position().add(0, 0, 0.5));
            online.put(identity, player);
            try {
                // Malum 1.21 resolves the orb's collector by UUID in the server level.
                helper.getLevel().addNewPlayer(player);
                float health = player.getHealth();
                helper.assertTrue(!boss.isValidCombatParticipant(player)
                                  && !boss.hurtParticipant(player, boss.damageSources().mobAttack(boss), 10)
                                  && player.getHealth() == health,
                        "An unprovoked player must be protected even at the shared skill damage entry point");
                invoke(boss, "syncCombatState", new Class<?>[0], new Object[0]);
                helper.assertTrue(!boss.hasCombatOpponent(),
                        "An unprovoked encounter must not activate music for nearby listeners");

                boss.hurt(boss.damageSources().playerAttack(player), 1);
                helper.assertTrue(boss.isValidCombatParticipant(player),
                        "An actual attack must register the player, including an immune phase-one hit");
                // AI protection binds on join: only the boss's own controller may write its target,
                // and the definition guards setNoAi too. The reject counter is the live guard's own
                // record, so this cannot pass vacuously through the boss's setNoAi/isNoAi overrides.
                AiProtection.State guard = AiProtection.state(boss);
                helper.assertTrue(guard != null, "AI protection must bind when the boss joins the level");
                var selectTarget = org.brahypno.changelib.HealthHelper.LedgerBoss.class
                        .getDeclaredMethod("selectAiTarget", net.minecraft.world.entity.LivingEntity.class);
                selectTarget.setAccessible(true);
                selectTarget.invoke(boss, player);
                helper.assertTrue(boss.getTarget() == player,
                        "The controller must commit a registered combatant");
                long rejected = guard.rejectedWrites();
                boss.setTarget(null);
                helper.assertTrue(boss.getTarget() == player && guard.rejectedWrites() > rejected,
                        "An external setTarget write must be refused while a target is pinned");
                long noAiRejected = guard.rejectedWrites();
                boss.setNoAi(true);
                helper.assertTrue(guard.rejectedWrites() > noAiRejected,
                        "An external setNoAi write must be refused");
                selectTarget.invoke(boss, (Object) null);
                helper.assertTrue(boss.getTarget() == null, "The controller must be able to clear its own target");
                invoke(boss, "syncCombatState", new Class<?>[0], new Object[0]);
                helper.assertTrue(boss.hasCombatOpponent(),
                        "A nearby enemy must activate music for all nearby listeners, including bystanders");
                player.setPos(boss.position().add(300, 0, 0));
                invoke(boss, "syncCombatState", new Class<?>[0], new Object[0]);
                helper.assertTrue(!boss.hasCombatOpponent(),
                        "Remembered enemies outside the engagement range must not keep music playing");
                player.setPos(boss.position().add(0, 0, 0.5));

                VicissitudeLightOrbEntity orb = new VicissitudeLightOrbEntity(
                        MaledictEntities.VICISSITUDE_LIGHT_ORB.get(), helper.getLevel());
                CompoundTag orbTag = new CompoundTag();
                orbTag.putUUID("OrbCaster", boss.getUUID());
                orb.readAdditionalSaveData(orbTag);
                orb.setDestination(new com.sammy.malum.common.entity.FloatingItemDestinationData(player));
                orb.collect(helper.getLevel());
                helper.assertTrue(player.getHealth() == 1,
                        "A homing orb must still press the health of a registered survival player");
                player.setHealth(health);

                player.setGameMode(GameType.CREATIVE);
                orb.collect(helper.getLevel());
                helper.assertTrue(player.getHealth() == health, "An in-flight orb must not hurt a creative player");
                invoke(boss, "forgetDeadParticipants", new Class<?>[0], new Object[0]);
                invoke(boss, "syncCombatState", new Class<?>[0], new Object[0]);
                CompoundTag saved = boss.saveWithoutId(new CompoundTag());
                helper.assertTrue(saved.getList("PhaseOneTargets", Tag.TAG_INT_ARRAY).isEmpty()
                                  && saved.getList("PhaseTwoPlayers", Tag.TAG_INT_ARRAY).isEmpty()
                                  && saved.getList("PhaseOneTargetDeaths", Tag.TAG_COMPOUND).isEmpty()
                                  && saved.getList("PhaseTwoPlayerDeaths", Tag.TAG_COMPOUND).isEmpty()
                                  && boss.getTarget() == null
                                  && !boss.hasCombatOpponent(),
                        "Creative mode must remove saved aggro, the current target and music eligibility");
                player.setGameMode(GameType.SURVIVAL);
                LivingEntity selected = (LivingEntity) invoke(boss,
                        phaseTwo ? "selectBalancedPhaseTwoTarget" : "currentPhaseOneTarget",
                        new Class<?>[0], new Object[0]);
                helper.assertTrue(selected == null && !boss.isValidCombatParticipant(player),
                        "Returning to survival must stay neutral until the player attacks again");
                orb.collect(helper.getLevel());
                orb.tick();
                helper.assertTrue(player.getHealth() == health && orb.isRemoved(),
                        "A stale homing orb must disappear without hurting a player who left the enemy roster");
            } finally {
                online.remove(identity);
                player.remove(Entity.RemovalReason.DISCARDED);
                boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            }
        }
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static Map<UUID, ServerPlayer> onlinePlayers(GameTestHelper helper) throws Exception {
        var field = PlayerList.class.getDeclaredField("playersByUUID");
        field.setAccessible(true);
        return (Map<UUID, ServerPlayer>) field.get(helper.getLevel().getServer().getPlayerList());
    }

    @GameTest(template = "test_empty", batch = "vitality_pool", timeoutTicks = 20)
    public static void newExtremeHas1500HealthButExistingLedgerKeepsItsCapturedPool(GameTestHelper helper) throws Exception {
        CompoundTag setup = phaseTwoTag();
        setup.putString("VicissitudeDifficulty", "extreme");
        FirstVicissitudeBossEntity boss = spawn(helper, setup);
        helper.assertTrue(boss.getHealth() == 1500 && boss.getVitalityMaximum() == 1500,
                "New registered extreme boss must actually initialize 1500 authoritative health");
        UnmodifiableConfig incoming = MaledictConfig.COMMON_SPEC.getValues()
                .get("incursusBlade.firstVicissitude.incomingDamage");
        ModConfigSpec.BooleanValue scaling = incoming.get("scaleWithWorldDifficulty");
        ModConfigSpec.DoubleValue worldMultiplier = incoming.get(helper.getLevel().getDifficulty().getKey() + "Multiplier");
        var maximum = MaledictConfig.VICISSITUDE_BASE_MAX_HEALTH;
        var cap = MaledictConfig.VICISSITUDE_BASE_DAMAGE_CAP;
        double originalMaximum = maximum.get();
        double originalCap = cap.get();
        double originalMultiplier = worldMultiplier.get();
        boolean originalScaling = scaling.get();
        try {
            maximum.set(600.0);
            cap.set(0.02);
            worldMultiplier.set(0.25);
            scaling.set(true);
            helper.assertTrue(FirstVicissitudeBossEntity.BossDifficulty.EXTREME.maxHealth() == 1800
                            && boss.getVitalityMaximum() == 1500 && boss.getVitalityDamageLimit() == 7.5F,
                    "The health floor applies to new spawns, while caps use the saved pool and current world difficulty");
        } finally {
            maximum.set(originalMaximum);
            cap.set(originalCap);
            worldMultiplier.set(originalMultiplier);
            scaling.set(originalScaling);
        }
        boss.getAttribute(Attributes.ARMOR).setBaseValue(0);
        var attacker = helper.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        attacker.setNoAi(true);
        // The encounter intentionally rejects sources without a causing entity.
        helper.assertTrue(boss.hurt(boss.damageSources().mobAttack(attacker), 10000) && boss.getHealth() == 1485,
                "Actual body damage must use the authored pool's one-percent limit of fifteen: health="
                        + boss.getHealth() + ", armor=" + boss.getAttributeValue(Attributes.ARMOR)
                        + ", max=" + boss.getVitalityMaximum() + ", cap=" + boss.getVitalityDamageLimit());
        float wounded = boss.getHealth();
        VicissitudeVitalityTest.overwriteDisplay(boss, 1.0F);
        helper.assertTrue(boss.getHealth() == wounded
                        && boss.getEntityData().get(org.brahypno.changelib.mixin.HealthDataAccess.changelib$healthKey()) == wounded,
                "A stale display must be repaired from the committed pool");
        var eventField = FirstVicissitudeBossEntity.class.getDeclaredField("bossEvent");
        eventField.setAccessible(true);
        ServerBossEvent event = (ServerBossEvent) eventField.get(boss);
        helper.runAtTickTime(2, () -> {
            helper.assertTrue(Math.abs(event.getProgress() - 0.99F) < 0.0001F,
                    "Server boss bar must show 1485/1500, not clamp against vanilla's attribute maximum");
            CompoundTag saved = boss.saveWithoutId(new CompoundTag());
            boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            FirstVicissitudeBossEntity loaded = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            loaded.load(saved);
            helper.assertTrue(helper.getLevel().addFreshEntity(loaded) && loaded.getHealth() == 1485
                    && loaded.getVitalityMaximum() == 1500, "Real entity reload must retain both wounds and its captured pool");
            loaded.heal(100);
            helper.assertTrue(loaded.getHealth() == 1500, "Authoritative healing must reach 1500 despite the vanilla attribute cap");
            loaded.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);

            attacker.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void virtualWeaponAttributesSurviveReloadWithoutDuplication(GameTestHelper helper) {
        for (var difficulty : FirstVicissitudeBossEntity.BossDifficulty.values()) {
            CompoundTag setup = phaseTwoTag();
            setup.putString("VicissitudeDifficulty", difficulty.serializedName());
            FirstVicissitudeBossEntity boss = spawn(helper, setup);
            float[] authoredPools = {500, 750, 1000, 1500};
            helper.assertTrue(boss.getHealth() == authoredPools[difficulty.ordinal()],
                    difficulty + ": actual initial health must match the confirmed difficulty table");
            double strength = boss.getAttributeValue(Attributes.ATTACK_DAMAGE);
            var armed = helper.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
            armed.setNoAi(true);
            armed.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8);
            armed.setItemSlot(EquipmentSlot.MAINHAND, FirstVicissitudeBossEntity.createWeaponForDifficulty(difficulty));
            armed.tick(); // Vanilla equipment processing supplies the physical weapon baseline.
            double expected = armed.getAttributeValue(Attributes.ATTACK_DAMAGE);
            helper.assertTrue(strength == expected, difficulty + ": held weapon attack " + expected + ", virtual " + strength);
            armed.discard();
            CompoundTag saved = boss.saveWithoutId(new CompoundTag());
            helper.assertTrue(boss.getMainHandItem().isEmpty() && !saved.contains("StashedWeapon"), "No authoritative item stack");
            boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            FirstVicissitudeBossEntity loaded = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            loaded.load(saved);
            helper.assertTrue(helper.getLevel().addFreshEntity(loaded), "Saved boss must reload");
            helper.assertTrue(loaded.getMainHandItem().isEmpty() && loaded.shouldRenderHeldWeapon(), "Weapon state survives loading");
            helper.assertTrue(loaded.getAttributeValue(Attributes.ATTACK_DAMAGE) == strength, "Loading must not duplicate modifiers");
            loaded.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        }
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    public static void actualEntitySaveRetainsAdaptationCountersForNextHit(GameTestHelper helper) {
        DamageAdaptation adaptation = new DamageAdaptation();
        for (int hit = 0; hit < 3; hit++) adaptation.adapt("mob", 2);
        CompoundTag setup = phaseTwoTag();
        setup.put("DamageAdaptation", DamageAdaptationStorage.save(adaptation));
        FirstVicissitudeBossEntity boss = spawn(helper, setup);
        CompoundTag saved = boss.saveWithoutId(new CompoundTag());
        helper.assertTrue(saved.getList("DamageAdaptation", Tag.TAG_COMPOUND).getCompound(0).getInt("Hits") == 3,
                "Actual boss writer must preserve the loaded counter");
        var attacker = helper.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        float initial = boss.getHealth();
        boss.hurt(boss.damageSources().mobAttack(attacker), 5);
        helper.assertTrue(boss.getHealth() < initial, "The real hit must debit vitality");
        CompoundTag afterHit = boss.saveWithoutId(new CompoundTag());
        helper.assertTrue(afterHit.getList("DamageAdaptation", Tag.TAG_COMPOUND).getCompound(0).getInt("Hits") == 4,
                "Real hurt must continue the remembered counter");
        attacker.discard();
        boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    @SuppressWarnings("unchecked")
    public static void projectilePartUsesCollisionPointRatherThanProjectileOrigin(GameTestHelper helper) throws Exception {
        FirstVicissitudeBossEntity boss = spawn(helper, phaseTwoTag());
        invoke(boss, "refreshPose", new Class<?>[0], new Object[0]);
        List<VicissitudeRig.SegmentVolume> volumes = (List<VicissitudeRig.SegmentVolume>)
                invoke(boss, "segmentVolumes", new Class<?>[0], new Object[0]);
        var head = volumes.stream().filter(v -> v.segment() == VicissitudeRig.Segment.HEAD).findFirst().orElseThrow().box();
        Vec3 collision = new Vec3(head.centerX(), head.centerY(), head.centerZ());
        Arrow arrow = new Arrow(EntityType.ARROW, helper.getLevel());
        arrow.setPos(boss.position().add(0, -5, -5));
        NeoForge.EVENT_BUS.post(new ProjectileImpactEvent(arrow, new EntityHitResult(boss, collision)));
        helper.assertTrue(boss.incomingHitWeight(boss.damageSources().arrow(arrow, null)) == 1.25F,
                "Recorded head impact must take the head cap even when the arrow origin is elsewhere");
        boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    @SuppressWarnings("unchecked")
    public static void playerPartFollowsLookRayRatherThanAttackerFeet(GameTestHelper helper) throws Exception {
        FirstVicissitudeBossEntity boss = spawn(helper, phaseTwoTag());
        boss.setPos(128.5, 128, 128.5);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
            helper.getLevel().getChunk((128 >> 4) + dx, 8 + dz);
        invoke(boss, "refreshPose", new Class<?>[0], new Object[0]);
        List<VicissitudeRig.SegmentVolume> volumes = (List<VicissitudeRig.SegmentVolume>)
                invoke(boss, "segmentVolumes", new Class<?>[0], new Object[0]);
        var head = volumes.stream().filter(v -> v.segment() == VicissitudeRig.Segment.HEAD).findFirst().orElseThrow().box();
        var player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "PartHitTest"));
        // Start inside the upper head: this is an unambiguous head contact, with feet below it.
        player.setPos(head.centerX(), head.maxY() - 0.1 - player.getEyeHeight(), head.centerZ());
        player.setYRot(0);
        player.setXRot(0);
        helper.assertTrue(boss.incomingHitWeight(boss.damageSources().playerAttack(player)) == 1.25F,
                "Eye inside the upper head must resolve a head contact");
        // The broad moving wing root may occlude this head ray. Both are valid first contacts;
        // begin in front of every volume so looking away cannot begin inside an animated wing.
        double front = volumes.stream().mapToDouble(volume -> volume.box().minZ()).min().orElseThrow() - 0.25;
        player.setPos(head.centerX(), head.maxY() - 0.1 - player.getEyeHeight(), front);
        player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE)
                .setBaseValue(Math.max(3, head.centerZ() - front + 1));
        float contactWeight = boss.incomingHitWeight(boss.damageSources().playerAttack(player));
        helper.assertTrue(contactWeight == 1.25F || contactWeight == 0.75F,
                "Head/occluding-wing ray: eye=" + player.getEyePosition() + ", look=" + player.getLookAngle()
                        + ", reach=" + player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE)
                        + ", volumes=" + volumes + ", weight=" + boss.incomingHitWeight(boss.damageSources().playerAttack(player)));
        player.setYRot(180);
        helper.assertTrue(boss.incomingHitWeight(boss.damageSources().playerAttack(player)) == 1.0F,
                "The same attacker position looking away must fall back to body");
        boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    @SuppressWarnings("unchecked")
    public static void actualSwingHitsNormalTargetAndMissesOtherFloors(GameTestHelper helper) throws Exception {
        FirstVicissitudeBossEntity boss = spawn(helper, phaseTwoTag());
        LivingEntity normal = helper.spawn(EntityType.PIG, new BlockPos(1, 2, 4));
        LivingEntity above = helper.spawn(EntityType.PIG, new BlockPos(1, 2, 4));
        LivingEntity below = helper.spawn(EntityType.PIG, new BlockPos(1, 2, 4));
        normal.setPos(boss.position().add(0, 0, 3));
        above.setPos(boss.position().add(0, 8, 3));
        below.setPos(boss.position().add(0, -6, 3));
        for (LivingEntity victim : new LivingEntity[]{normal, above, below})
            boss.onIncomingAttack(boss.damageSources().mobAttack(victim), 1);
        float normalHealth = normal.getHealth(), aboveHealth = above.getHealth(), belowHealth = below.getHealth();
        boss.setYRot(0);
        invoke(boss, "startAction", new Class<?>[]{VicissitudeRig.Action.class, boolean.class},
                new Object[]{VicissitudeRig.Action.SLASH_HORIZONTAL, false});
        var clock = FirstVicissitudeBossEntity.class.getDeclaredField("DATA_ACTION_START");
        clock.setAccessible(true);
        boss.getEntityData().set((EntityDataAccessor<Long>) clock.get(null),
                helper.getLevel().getGameTime() - VicissitudeRig.Action.SLASH_HORIZONTAL.releaseTick());
        invoke(boss, "tickBladeHits", new Class<?>[0], new Object[0]);
        helper.assertTrue(normal.getHealth() < normalHealth, "Real swing must hit a standing target in front");
        helper.assertTrue(above.getHealth() == aboveHealth && below.getHealth() == belowHealth,
                "Same horizontal coordinates on different floors must stay outside the real attack");
        normal.discard();
        above.discard();
        below.discard();
        boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        helper.succeed();
    }

    @GameTest(template = "test_empty", batch = "collision")
    public static void worldUnstickSearchEscapesThePreviouslyExhaustedNegativeSide(GameTestHelper helper) throws Exception {
        FirstVicissitudeBossEntity boss = spawn(helper, phaseTwoTag());
        boss.setPos(256.5, 128, 128.5);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
            helper.getLevel().getChunk((256 >> 4) + dx, 8 + dz);
        Map<BlockPos, BlockState> restore = new LinkedHashMap<>();
        int checked = 0;
        for (int dx = -4; dx <= 4 && checked < 64; dx += 2)
            for (int dz = -4; dz <= 4 && checked < 64; dz += 2)
                for (int dy = -8; dy <= 8 && checked < 64; dy += 2) {
                    checked++;
                    BlockPos marker = BlockPos.containing(boss.getX() + dx, boss.getY() + dy, boss.getZ() + dz);
                    restore.put(marker, helper.getLevel().getBlockState(marker));
                    helper.getLevel().setBlockAndUpdate(marker, Blocks.STONE.defaultBlockState());
                }
        double oldX = boss.getX();
        try {
            boolean escaped = (boolean) invoke(boss, "tryUnstickTeleport", new Class<?>[]{net.minecraft.server.level.ServerLevel.class},
                    new Object[]{helper.getLevel()});
            helper.assertTrue(escaped && boss.getX() > oldX, "Actual collision search must reach the free positive side");
            helper.assertTrue(helper.getLevel().noCollision(boss), "Escape position must be collision free");
        } finally {
            restore.forEach((position, state) -> helper.getLevel().setBlockAndUpdate(position, state));
            boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        }
        helper.succeed();
    }

    private static CompoundTag phaseTwoTag() {
        CompoundTag tag = new CompoundTag();
        tag.putByte("VicissitudeStage", (byte) VicissitudeBossStage.PHASE_TWO.ordinal());
        tag.putBoolean("PhaseTwoReached", true);
        tag.putString("VicissitudeDifficulty", "simple");
        return tag;
    }

    private static FirstVicissitudeBossEntity spawn(GameTestHelper helper, CompoundTag setup) {
        FirstVicissitudeBossEntity boss = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
        boss.readAdditionalSaveData(setup);
        boss.setPos(helper.absolutePos(new BlockPos(1, 2, 1)).getCenter());
        helper.assertTrue(helper.getLevel().addFreshEntity(boss), "Registered boss must join the real level");
        return boss;
    }

    private static Object invoke(Object target, String name, Class<?>[] types, Object[] arguments) throws Exception {
        Method method = FirstVicissitudeBossEntity.class.getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(target, arguments);
    }
}
