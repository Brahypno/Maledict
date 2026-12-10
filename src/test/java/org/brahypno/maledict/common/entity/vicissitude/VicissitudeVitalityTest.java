package org.brahypno.maledict.common.entity.vicissitude;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.changelib.mixin.HealthDataAccess;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.changelib.HealthHelper.CombatProtection;
import org.brahypno.maledict.registry.MaledictEntities;

import java.util.function.Consumer;


@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class VicissitudeVitalityTest {
    @GameTest(template = "test_empty")
    public static void nestedLargerChannelRestoresOuterTransaction(GameTestHelper helper) {
        TestBoss boss = spawn(helper);
        float initial = boss.getHealth();
        Events listener = new Events(boss);
        listener.hurt = event -> {
            if (event.getAmount() == 2) boss.hurt(boss.damageSources().magic(), 10);
        };
        withListener(listener, () -> boss.hurt(boss.damageSources().generic(), 2));
        equal(helper, initial - 10, boss.getHealth(), "Outer 2 and nested 10 must total 10");
        boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        helper.succeed();
    }

    @GameTest(template = "test_empty", timeoutTicks = 30)
    public static void canceledDeathRevivesAndNeverFinalizes(GameTestHelper helper) {
        TestBoss boss = spawn(helper);
        boss.setFixtureVitality(5);
        CombatProtection.shortenRhythm(boss, Integer.MAX_VALUE);
        Events listener = new Events(boss);
        listener.death = event -> event.setCanceled(true);
        withListener(listener, () -> boss.hurt(boss.damageSources().generic(), 10));
        equal(helper, 1, boss.getHealth(), "Canceled death must restore one health");
        helper.runAtTickTime(25, () -> {
            try {
                helper.assertTrue(!boss.isRemoved() && boss.isAlive(), "Canceled death must survive removal deadline");
                helper.assertTrue(boss.finalDeaths == 0 && boss.lootDrops == 0, "No death callbacks or rewards");
            } finally {
                boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            }
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 30)
    public static void thirdDistinctKillStartsTheRealDeathTransaction(GameTestHelper helper) {
        TestBoss boss = spawn(helper);
        float initial = boss.getHealth();
        for (int call = 0; call < 20; call++) boss.kill();
        equal(helper, initial, boss.getHealth(), "One tick of kill calls counts once");
        helper.runAtTickTime(2, () -> {
            boss.kill();
            equal(helper, initial, boss.getHealth(), "Second tick must survive");
        });
        helper.runAtTickTime(3, () -> {
            boss.kill();
            helper.assertTrue(boss.finalDeaths == 1 && boss.lootDrops == 1, "Third tick must start normal death");
        });
        helper.runAtTickTime(25, () -> {
            helper.assertTrue(boss.isRemoved(), "Third kill must finish removal");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void batchMaximumUsesArmorAndAbsorptionResults(GameTestHelper helper) {
        TestBoss boss = spawn(helper);
        boss.getAttribute(Attributes.ARMOR).setBaseValue(20);
        boss.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION).setBaseValue(1000);
        boss.setAbsorptionAmount(4);
        float initial = boss.getHealth();
        float first = CombatRules.getDamageAfterAbsorb(boss, 20, boss.damageSources().mobAttack(boss), 20, 0) - 4;
        float second = CombatRules.getDamageAfterAbsorb(boss, 28, boss.damageSources().mobAttack(boss), 20, 0);
        boss.hurt(boss.damageSources().mobAttack(boss), 20);
        equal(helper, initial - first, boss.getHealth(), "First channel must consume absorption after armor");
        boss.hurt(boss.damageSources().mobAttack(boss), 28);
        equal(helper, initial - Math.max(first, second), boss.getHealth(), "Batch must maximize reduced health loss");
        equal(helper, 0, boss.getAbsorptionAmount(), "Absorption must be consumed once available");
        boss.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
        helper.succeed();
    }

    private static TestBoss spawn(GameTestHelper helper) {
        TestBoss boss = new TestBoss(helper.getLevel());
        boss.setPos(helper.absolutePos(new BlockPos(1, 2, 1)).getCenter());
        boss.setNoGravity(true);
        helper.assertTrue(helper.getLevel().addFreshEntity(boss), "Test boss must join the real level");
        return boss;
    }
    /**
     * Writes the synced health slot the way a stale client-side mirror would hold it, bypassing every
     * guard. The pool must not move, and the next read must put the mirror back.
     */
    @SuppressWarnings("unchecked")
    static void overwriteDisplay(LivingEntity entity, float value) {
        try {
            var getItem = SynchedEntityData.class.getDeclaredMethod("getItem", EntityDataAccessor.class);
            getItem.setAccessible(true);
            ((SynchedEntityData.DataItem<Float>) getItem.invoke(entity.getEntityData(),
                                                                HealthDataAccess.changelib$healthKey())).setValue(value);
        }
        catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("cannot reach the synced health slot", failure);
        }
    }

    private static void equal(GameTestHelper helper, float expected, float actual, String message) {
        helper.assertTrue(Math.abs(expected - actual) < 0.001F, message + ": expected " + expected + ", actual " + actual);
    }

    private static void withListener(Events listener, Runnable action) {
        NeoForge.EVENT_BUS.register(listener);
        try { action.run(); } finally { NeoForge.EVENT_BUS.unregister(listener); }
    }

    public static final class Events {
        private final TestBoss boss;
        Consumer<LivingIncomingDamageEvent> hurt = event -> {};
        Consumer<LivingDamageEvent.Pre> damage = event -> {};
        Consumer<LivingDeathEvent> death = event -> {};
        Events(TestBoss boss) { this.boss = boss; }
        @SubscribeEvent public void hurt(LivingIncomingDamageEvent event) { if (event.getEntity() == boss) hurt.accept(event); }
        @SubscribeEvent public void damage(LivingDamageEvent.Pre event) { if (event.getEntity() == boss) damage.accept(event); }
        @SubscribeEvent public void death(LivingDeathEvent event) { if (event.getEntity() == boss) death.accept(event); }
    }

    private static final class TestBoss extends VicissitudeBossEntity {
        int finalDeaths;
        int lootDrops;
        TestBoss(ServerLevel level) {
            super(MaledictEntities.FIRST_VICISSITUDE.get(), level);
            getAttribute(Attributes.ARMOR).setBaseValue(0);
            getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);
        }
        void setFixtureVitality(float health) { restoreVitality(health); }
        @Override protected void registerGoals() {}
        @Override protected float getVitalityDamageLimit() { return 100; }
        @Override protected void onFinalDeath(DamageSource source) { finalDeaths++; }
        @Override protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) { lootDrops++; }
    }
}
