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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.common.entity.vicissitude.*;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictEntities;
import com.mojang.authlib.GameProfile;
import org.brahypno.maledict.common.combat.DamageAdaptation;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.brahypno.changelib.DamageHelper.DamageStage;
import org.brahypno.changelib.HealthHelper.CombatProtection;
import org.brahypno.changelib.HealthHelper.HealthLedgerProbe;
import org.brahypno.changelib.mixin.HealthDataAccess;
import org.brahypno.changelib.protection.ai.AiProtection;
import org.brahypno.maledict.common.entity.vicissitude.rig.VicissitudeRig;

import java.util.List;

/**
 * Exercises the registered encounter itself, including virtual weapons, NBT and world ledger.
 */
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
                float health = player.getHealth();
                helper.assertTrue(!boss.isValidCombatParticipant(player)
                                  && !boss.hurtParticipant(player, boss.damageSources().mobAttack(boss), 10)
                                  && player.getHealth() == health,
                                  "An unprovoked player must be protected even at the shared skill damage entry point");
                invoke(boss, "syncCombatState", new Class<?>[0], new Object[0]);
                helper.assertTrue(!boss.hasCombatOpponent(),
                                  "An unprovoked encounter must not activate music for nearby listeners");

                Difficulty originalDifficulty = helper.getLevel().getDifficulty();
                try {
                    helper.getLevel().getServer().getWorldData().setDifficulty(Difficulty.PEACEFUL);
                    if (!phaseTwo){
                        boss.hurt(boss.damageSources().playerAttack(player), 1);
                        helper.assertTrue(boss.saveWithoutId(new CompoundTag()).getByte("VicissitudeStage")
                                          == VicissitudeBossStage.DORMANT.ordinal()
                                          && !boss.isValidCombatParticipant(player),
                                          "An existing dormant Vicissitude must not awaken or register an attacker in Peaceful");
                    }
                    boss.checkDespawn();
                    helper.assertTrue(!boss.isRemoved(), "Switching to Peaceful must preserve an existing Vicissitude");
                }
                finally {
                    helper.getLevel().getServer().getWorldData().setDifficulty(originalDifficulty);
                }

                boss.hurt(boss.damageSources().playerAttack(player), 1);
                helper.assertTrue(boss.isValidCombatParticipant(player),
                                  "An actual attack must register the player, including an immune phase-one hit");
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
                orb.owner = player;
                orb.collect();
                helper.assertTrue(player.getHealth() == 1,
                                  "A homing orb must still press the health of a registered survival player");
                player.setHealth(health);

                player.setGameMode(GameType.CREATIVE);
                orb.collect();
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
                orb.collect();
                orb.tick();
                helper.assertTrue(player.getHealth() == health && orb.isRemoved(),
                                  "A stale homing orb must disappear without hurting a player who left the enemy roster");
            }
            finally {
                online.remove(identity);
                org.brahypno.maledict.common.entity.BossUnload.unload(boss);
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
        boss.getAttribute(Attributes.ARMOR).setBaseValue(0);
        var attacker = helper.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        attacker.setNoAi(true);
        // The encounter intentionally rejects sources without a causing entity.
        helper.assertTrue(boss.hurt(boss.damageSources().mobAttack(attacker), 10000) && boss.getHealth() == 1485,
                          "Actual body damage must use the authored pool's one-percent limit of fifteen: health="
                          + boss.getHealth() + ", armor=" + boss.getAttributeValue(Attributes.ARMOR)
                          + ", max=" + boss.getVitalityMaximum() + ", cap=" + boss.getVitalityDamageLimit());
        var eventField = FirstVicissitudeBossEntity.class.getDeclaredField("bossEvent");
        eventField.setAccessible(true);
        ServerBossEvent event = (ServerBossEvent) eventField.get(boss);
        helper.runAtTickTime(2, () -> {
            helper.assertTrue(Math.abs(event.getProgress() - 0.99F) < 0.0001F,
                              "Server boss bar must show 1485/1500, not clamp against vanilla's attribute maximum");
            CompoundTag saved = boss.saveWithoutId(new CompoundTag());
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
            FirstVicissitudeBossEntity loaded = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            loaded.load(saved);
            helper.assertTrue(helper.getLevel().addFreshEntity(loaded) && loaded.getHealth() == 1485
                              && loaded.getVitalityMaximum() == 1500, "Real entity reload must retain both wounds and its captured pool");
            loaded.heal(100);
            helper.assertTrue(loaded.getHealth() == 1500, "Authoritative healing must reach 1500 despite the vanilla attribute cap");
            loaded.kill();
            helper.runAtTickTime(3, loaded::kill);
            helper.runAtTickTime(4, () -> {
                loaded.kill();
                helper.assertTrue(loaded.isDeadOrDying() && loaded.hasSavedVitality(helper.getLevel()),
                        "The death sequence still owns the pool");
                var dying = loaded.saveWithoutId(new CompoundTag());
                dying.remove("LedgerBossDeathHandled");
                org.brahypno.maledict.common.entity.BossUnload.unload(loaded);
                var resumed = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
                resumed.load(dying);
                helper.assertTrue(helper.getLevel().addFreshEntity(resumed) && resumed.getHealth() == 0,
                        "A confirmed death survives unloading without relying on the entity death flag");
                resumed.remove(Entity.RemovalReason.KILLED);
                helper.assertTrue(resumed.isRemoved() && !resumed.hasSavedVitality(helper.getLevel()),
                        "Final Vicissitude removal deletes the ledger record");
                helper.succeed();
            });

            FirstVicissitudeBossEntity existing = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            existing.readAdditionalSaveData(setup);
            existing.setPos(helper.absolutePos(new BlockPos(1, 2, 1)).getCenter());
            HealthLedgerProbe.commit(HealthLedgerProbe.ledger(helper.getLevel()),
                                     VicissitudeBossEntity.VITALITY_OWNER, existing.getUUID(), 900, 1024,
                                     helper.getLevel().getGameTime());
            helper.assertTrue(helper.getLevel().addFreshEntity(existing) && existing.getHealth() == 900
                              && existing.getVitalityMaximum() == 1024,
                              "An existing world record must keep 900/1024; the fix must not migrate or heal it");
            org.brahypno.maledict.common.entity.BossUnload.unload(existing);

            // A spawn modifier from another mod is applied in EntityJoinLevelEvent (L2Hostility's hook),
            // which fires before onAddedToWorld: the one-shot capture must already see it. SIMPLE is 500,
            // so +50% must give 750 and the summit must already be full.
            FirstVicissitudeBossEntity boosted = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            boosted.readAdditionalSaveData(new CompoundTag());
            boosted.setPos(helper.absolutePos(new BlockPos(2, 2, 2)).getCenter());
            helper.assertTrue(joinWithSpawnBonus(helper, boosted, 0.5D)
                              && boosted.getVitalityMaximum() == 750 && boosted.getHealth() == 750,
                              "A spawn-time MAX_HEALTH gain must lift the captured pool and spawn it full: "
                              + boosted.getHealth() + "/" + boosted.getVitalityMaximum());
            org.brahypno.maledict.common.entity.BossUnload.unload(boosted);

            FirstVicissitudeBossEntity shrunken = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            shrunken.readAdditionalSaveData(new CompoundTag());
            shrunken.setPos(helper.absolutePos(new BlockPos(3, 2, 3)).getCenter());
            helper.assertTrue(joinWithSpawnBonus(helper, shrunken, -0.5D)
                              && shrunken.getVitalityMaximum() == 500 && shrunken.getHealth() == 500,
                              "A spawn-time reduction must not undercut the difficulty floor: "
                              + shrunken.getHealth() + "/" + shrunken.getVitalityMaximum());
            org.brahypno.maledict.common.entity.BossUnload.unload(shrunken);
            attacker.discard();
        });
    }

    /**
     * 客户端显示：同步血量与那条自定义血条都只画账本提交值。
     *
     * <p>外部写同步字段只改画出来的那一份，血池不动、下一次读取修回；血条进度按「提交值 / 捕获上限」算，
     * 治疗之后满格；存档往返带回同一份血量、上限与二阶段皮肤，不会读档退回一阶段。
     */
    @GameTest(template = "test_empty", batch = "vicissitude_display", timeoutTicks = 20)
    public static void displayAndBossBarFollowTheCommittedPool(GameTestHelper helper) {
        FirstVicissitudeBossEntity boss = spawn(helper, phaseTwoTag());
        boss.getAttribute(Attributes.ARMOR).setBaseValue(0);
        boss.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);
        var attacker = helper.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        attacker.setNoAi(true);
        VicissitudeBossEvent bar = bossBar(boss);
        var display = HealthDataAccess.changelib$healthKey();
        float initial = boss.getHealth();
        helper.assertTrue(boss.hurt(boss.damageSources().mobAttack(attacker), 10000),
                          "A real body hit must land on the registered boss");
        float wounded = boss.getHealth();
        helper.assertTrue(wounded > 0 && wounded < initial, "The hit must debit the pool");
        var record = HealthLedgerProbe.find(HealthLedgerProbe.ledger(helper.getLevel()),
                                            VicissitudeBossEntity.VITALITY_OWNER, boss.getUUID());
        helper.assertTrue(record != null && record.committed() == wounded && record.maximum() == initial,
                          "The bar's numerator and denominator are the committed ledger record");
        helper.assertTrue(boss.getEntityData().get(display) == wounded,
                          "The synced health the client draws must carry the committed value: display="
                          + boss.getEntityData().get(display) + ", committed=" + wounded);
        helper.runAtTickTime(2, () -> {
            helper.assertTrue(Math.abs(bar.getProgress() - wounded / initial) < 1.0E-4F,
                              "The bar must draw the committed ratio: progress=" + bar.getProgress()
                              + ", committed=" + wounded + ", captured=" + initial);
            helper.assertTrue(bar.getStyle() == VicissitudeBossEvent.STYLE_PHASE_TWO,
                              "A phase-two bar must use the phase-two skin");
            // 改同步字段只改画出来的那一份；读一次血池就修回来。
            VicissitudeVitalityTest.overwriteDisplay(boss, 1.0F);
            helper.assertTrue(boss.getHealth() == wounded && boss.getEntityData().get(display) == wounded,
                              "A stale display must be repaired from the committed pool");
            boss.heal(initial);
            helper.assertTrue(boss.getHealth() == initial, "Authoritative healing must reach the captured pool");
        });
        helper.runAtTickTime(4, () -> {
            helper.assertTrue(bar.getProgress() == 1.0F && boss.getHealth() == initial,
                              "The bar must follow authoritative healing: progress=" + bar.getProgress()
                              + ", health=" + boss.getHealth());
            // 存档往返带回同一套显示：血量、上限与皮肤。
            CompoundTag saved = boss.saveWithoutId(new CompoundTag());
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
            FirstVicissitudeBossEntity loaded = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            loaded.load(saved);
            helper.assertTrue(helper.getLevel().addFreshEntity(loaded), "Saved boss must reload");
            helper.assertTrue(loaded.getHealth() == initial && loaded.getVitalityMaximum() == initial,
                              "A reload must keep the committed pool it was saved with: health=" + loaded.getHealth()
                              + ", captured=" + loaded.getVitalityMaximum());
            helper.assertTrue(bossBar(loaded).getStyle() == VicissitudeBossEvent.STYLE_PHASE_TWO,
                              "A reloaded phase-two boss must keep the phase-two bar skin");
            org.brahypno.maledict.common.entity.BossUnload.unload(loaded);
            attacker.discard();
            helper.succeed();
        });
    }

    private static VicissitudeBossEvent bossBar(FirstVicissitudeBossEntity boss) {
        try {
            var field = FirstVicissitudeBossEntity.class.getDeclaredField("bossEvent");
            field.setAccessible(true);
            return (VicissitudeBossEvent) field.get(boss);
        }
        catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("cannot reach the boss bar", failure);
        }
    }

    @GameTest(template = "test_empty")
    public static void virtualWeaponAttributesSurviveReloadWithoutDuplication(GameTestHelper helper) {
        float[] authoredPools = {500, 750, 1000, 1500};
        float[] authoredCaps = {25, 22.5F, 10, 15};
        for (var difficulty : FirstVicissitudeBossEntity.BossDifficulty.values()) {
            CompoundTag setup = phaseTwoTag();
            setup.putString("VicissitudeDifficulty", difficulty.serializedName());
            FirstVicissitudeBossEntity boss = spawn(helper, setup);
            helper.assertTrue(boss.getHealth() == authoredPools[difficulty.ordinal()],
                              difficulty + ": actual initial health must match the confirmed difficulty table");
            float defaultCap = authoredCaps[difficulty.ordinal()];
            helper.assertTrue(boss.getVitalityDamageLimit() == defaultCap,
                              difficulty + ": default incoming cap must match the encounter tier");
            var baseHealth = MaledictConfig.VICISSITUDE_BASE_MAX_HEALTH;
            var baseCap = MaledictConfig.VICISSITUDE_BASE_DAMAGE_CAP;
            double originalHealth = baseHealth.get();
            double originalCap = baseCap.get();
            try {
                baseHealth.set(600.0D);
                baseCap.set(0.02D);
                helper.assertTrue(difficulty.maxHealth() == authoredPools[difficulty.ordinal()] * 1.2D
                                  && boss.getVitalityMaximum() == authoredPools[difficulty.ordinal()],
                                  difficulty + ": changing base health must keep tier ratios and preserve the live pool");
                helper.assertTrue(boss.getVitalityDamageLimit() == defaultCap * 2.0F,
                                  difficulty + ": doubling the base cap fraction must double the tier's cap");
            } finally {
                baseCap.set(originalCap);
                baseHealth.set(originalHealth);
            }
            if (difficulty == FirstVicissitudeBossEntity.BossDifficulty.EXTREME) {
                var incoming = MaledictConfig.VICISSITUDE_INCOMING_DAMAGE;
                var worldDifficulty = helper.getLevel().getDifficulty();
                var multiplier = switch (worldDifficulty) {
                    case PEACEFUL -> incoming.peacefulMultiplier;
                    case EASY -> incoming.easyMultiplier;
                    case NORMAL -> incoming.normalMultiplier;
                    case HARD -> incoming.hardMultiplier;
                };
                boolean originalScaling = incoming.scaleWithWorldDifficulty.get();
                double originalMultiplier = multiplier.get();
                try {
                    multiplier.set(0.5D);
                    incoming.scaleWithWorldDifficulty.set(false);
                    helper.assertTrue(boss.getVitalityDamageLimit() == 15.0F,
                                      "A disabled world difficulty multiplier must leave the extreme cap at 15");
                    incoming.scaleWithWorldDifficulty.set(true);
                    helper.assertTrue(boss.getVitalityDamageLimit() == 7.5F && boss.getVitalityMaximum() == 1500.0F,
                                      "The enabled world multiplier must halve the cap while preserving captured health");
                } finally {
                    incoming.scaleWithWorldDifficulty.set(originalScaling);
                    multiplier.set(originalMultiplier);
                }
            }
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
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
            FirstVicissitudeBossEntity loaded = MaledictEntities.FIRST_VICISSITUDE.get().create(helper.getLevel());
            loaded.load(saved);
            helper.assertTrue(helper.getLevel().addFreshEntity(loaded), "Saved boss must reload");
            helper.assertTrue(loaded.getMainHandItem().isEmpty() && loaded.shouldRenderHeldWeapon(), "Weapon state survives loading");
            helper.assertTrue(loaded.getAttributeValue(Attributes.ATTACK_DAMAGE) == strength, "Loading must not duplicate modifiers");
            org.brahypno.maledict.common.entity.BossUnload.unload(loaded);
        }
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    public static void actualEntitySaveRetainsAdaptationCountersForNextHit(GameTestHelper helper) {
        DamageAdaptation adaptation = new DamageAdaptation();
        for (int hit = 0; hit < 3; hit++)
            adaptation.adapt("mob", 2);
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
        org.brahypno.maledict.common.entity.BossUnload.unload(boss);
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
        MinecraftForge.EVENT_BUS.post(new ProjectileImpactEvent(arrow, new EntityHitResult(boss, collision)));
        helper.assertTrue(boss.incomingHitWeight(boss.damageSources().arrow(arrow, null)) == 1.25F,
                          "Recorded head impact must take the head cap even when the arrow origin is elsewhere");
        org.brahypno.maledict.common.entity.BossUnload.unload(boss);
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    @SuppressWarnings("unchecked")
    public static void playerPartFollowsLookRayRatherThanAttackerFeet(GameTestHelper helper) throws Exception {
        FirstVicissitudeBossEntity boss = spawn(helper, phaseTwoTag());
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
        player.getAttribute(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get())
              .setBaseValue(Math.max(3, head.centerZ() - front + 1));
        float contactWeight = boss.incomingHitWeight(boss.damageSources().playerAttack(player));
        helper.assertTrue(contactWeight == 1.25F || contactWeight == 0.75F,
                          "Head/occluding-wing ray: eye=" + player.getEyePosition() + ", look=" + player.getLookAngle()
                          + ", reach=" + player.getAttributeValue(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get())
                          + ", volumes=" + volumes + ", weight=" + boss.incomingHitWeight(boss.damageSources().playerAttack(player)));
        player.setYRot(180);
        helper.assertTrue(boss.incomingHitWeight(boss.damageSources().playerAttack(player)) == 1.0F,
                          "The same attacker position looking away must fall back to body");
        org.brahypno.maledict.common.entity.BossUnload.unload(boss);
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
        org.brahypno.maledict.common.entity.BossUnload.unload(boss);
        helper.succeed();
    }

    @GameTest(template = "test_empty", batch = "collision")
    public static void worldUnstickSearchEscapesThePreviouslyExhaustedNegativeSide(GameTestHelper helper) throws Exception {
        FirstVicissitudeBossEntity boss = spawn(helper, phaseTwoTag());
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
        }
        finally {
            restore.forEach((position, state) -> helper.getLevel().setBlockAndUpdate(position, state));
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
        }
        helper.succeed();
    }

    /**
     * Joins the boss with an extra {@code MAX_HEALTH} modifier applied from {@link EntityJoinLevelEvent},
     * the hook an outside spawn-scaling mod uses. The event fires before {@code onAddedToWorld}, so this
     * also pins the order the first capture relies on.
     */
    private static boolean joinWithSpawnBonus(GameTestHelper helper, FirstVicissitudeBossEntity boss, double multiplier) {
        SpawnHealthBonus bonus = new SpawnHealthBonus(boss, multiplier);
        MinecraftForge.EVENT_BUS.register(bonus);
        try {
            return helper.getLevel().addFreshEntity(boss);
        }
        finally {
            MinecraftForge.EVENT_BUS.unregister(bonus);
        }
    }

    private static final class SpawnHealthBonus {
        private static final UUID ID = UUID.fromString("2f1a2c1e-6f30-4d0d-9c3b-2b7d1b5f9a41");
        private final FirstVicissitudeBossEntity boss;
        private final double multiplier;

        private SpawnHealthBonus(FirstVicissitudeBossEntity boss, double multiplier) {
            this.boss = boss;
            this.multiplier = multiplier;
        }

        @SubscribeEvent
        public void onJoin(EntityJoinLevelEvent event) {
            if (event.getEntity() == boss){
                boss.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(
                        new AttributeModifier(ID, "test spawn health bonus", multiplier,
                                              AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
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
        var removal = org.brahypno.changelib.protection.RemovalProtection.state(boss);
        helper.assertTrue(removal != null && removal.grade() == org.brahypno.changelib.protection.RemovalProtection.Grade.R3_WORLD_STORAGE
                          && boss.protectionPhase() == boss.getStage().ordinal(), "Missing R3 or mismatched encounter phase");
        helper.assertTrue(CombatProtection.state(boss) != null
                          && CombatProtection.state(boss).grade() == DamageStage.D4_CONSISTENCY_WRITE
                          && AiProtection.state(boss) != null,
                          "The registered boss must bind its sealed D4 health defense and AI protection");
        return boss;
    }

    private static Object invoke(Object target, String name, Class<?>[] types, Object[] arguments) throws Exception {
        Method method = FirstVicissitudeBossEntity.class.getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(target, arguments);
    }
}
