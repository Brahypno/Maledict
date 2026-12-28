package org.brahypno.maledict.common.entity.vicissitude;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.changelib.DamageHelper.DamageStage;
import org.brahypno.changelib.HealthHelper.CombatProtection;
import org.brahypno.changelib.protection.ai.AiProtection;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.changelib.HealthHelper.HealthLedger;
import org.brahypno.changelib.HealthHelper.HealthLedgerProbe;
import org.brahypno.changelib.mixin.HealthDataAccess;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertTrue;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class VicissitudeVitalityTest {
    @BeforeAll
    static void initializeMinecraftVersion() {
        SharedConstants.tryDetectVersion();
    }

    @Test
    void persistenceKeepsWoundsAndDeadIdentities(@TempDir Path directory) throws IOException {
        UUID woundedId = UUID.randomUUID();
        UUID deadId = UUID.randomUUID();
        var owner = ResourceLocation.fromNamespaceAndPath("maledict", "test_vitality");
        HealthLedger ledger = HealthLedgerProbe.detached();
        HealthLedgerProbe.commit(ledger, owner, woundedId, 1386, 1400, 15, 2, 12);
        HealthLedgerProbe.commit(ledger, owner, deadId, 0, 1000, 15, 3, 3);
        Path file = directory.resolve("ledger.dat");
        NbtIo.writeCompressed(ledger.save(new CompoundTag()), file.toFile());
        HealthLedger restored = HealthLedger.load(NbtIo.readCompressed(file.toFile()));
        var wounded = HealthLedgerProbe.find(restored, owner, woundedId);
        var corpse = HealthLedgerProbe.find(restored, owner, deadId);
        assertTrue(wounded != null && wounded.committed() == 1386 && wounded.maximum() == 1400
                   && wounded.killAttempts() == 2 && wounded.lastKillTick() == 12, "Saving retains wounds and pending attempts");
        assertTrue(corpse != null && corpse.committed() == 0 && corpse.killAttempts() == 3, "A dead UUID stays dead");
        assertTrue(HealthLedgerProbe.find(restored, owner, UUID.randomUUID()) == null,
                   "Different UUIDs must not share vitality");
    }

    /**
     * 血脉权威与客户端镜像：账本才是血量，同步字段只是画给客户端的那一份。
     *
     * <p>外部写同步字段改不动血池，下一次读取还会把镜像修回去；归零写入与直接 die() 不是击杀路径；
     * 非零写低下限的写入要重新走过 Boss 的命中规则（节奏门 + 单次上限）；属性只当上限来源，改它既不
     * 改已捕获的生命池也不补血；账本记录被外部删掉时从绑定检查点恢复，而不是当新个体满血重来。
     */
    @GameTest(template = "test_empty", timeoutTicks = 40)
    public static void ledgerAuthorityAndClientMirrorOutliveWrites(GameTestHelper helper) {
        TestBoss boss = spawn(helper);
        var owner = VicissitudeBossEntity.VITALITY_OWNER;
        HealthLedger ledger = HealthLedgerProbe.ledger(helper.getLevel());
        var display = HealthDataAccess.changelib$healthKey();
        float initial = boss.getHealth();
        boss.hurt(boss.damageSources().mobAttack(boss), 40);
        equal(helper, initial - 40, boss.getHealth(), "A resolved hit debits the ledger pool");
        var record = HealthLedgerProbe.find(ledger, owner, boss.getUUID());
        helper.assertTrue(record != null && record.committed() == initial - 40 && record.maximum() == initial,
                          "The committed ledger record must be the pool the entity reports");
        equal(helper, initial - 40, boss.getEntityData().get(display),
              "The synced health the client draws must mirror the committed value");
        // 改同步字段只改画出来的那一份；读一次血池就把它修回来。
        overwriteDisplay(boss, 1.0F);
        equal(helper, initial - 40, boss.getHealth(), "A display write must not move the ledger pool");
        equal(helper, initial - 40, boss.getEntityData().get(display), "Reading the pool must repair the display mirror");
        // 普通归零写入与直接 die() 都不能终结一个还活着的受保护血池。
        boss.setHealth(0);
        boss.die(boss.damageSources().genericKill());
        equal(helper, initial - 40, boss.getHealth(), "Zero writes and direct death calls cannot finalize a living pool");
        helper.runAtTickTime(25, () -> {
            // 节奏门已经开了：非零写低仍要过单次上限，而不是直接落库。
            boss.setHealth(initial - 100);
            equal(helper, initial - 100, boss.getHealth(), "A nonzero setter settles through the boss's hit rules");
            boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(2000);
            helper.assertTrue(boss.getVitalityMaximum() == initial && boss.getHealth() == initial - 100,
                              "MAX_HEALTH may only feed the per-hit cap, never resize or refill the captured pool");
            // 往回调属性也不能把已捕获的生命池压下来（这里仍高于已提交血量，避开原版自己的钳制路径）。
            boss.getAttribute(Attributes.MAX_HEALTH).setBaseValue(950);
            helper.assertTrue(boss.getVitalityMaximum() == initial && boss.getHealth() == initial - 100,
                              "A lowered MAX_HEALTH must not resize the captured pool");
            HealthLedgerProbe.forget(ledger, owner, boss.getUUID());
            equal(helper, initial - 100, boss.getHealth(), "A deleted record must not hand out a fresh pool");
            var restored = HealthLedgerProbe.find(ledger, owner, boss.getUUID());
            helper.assertTrue(restored != null && restored.committed() == initial - 100,
                              "The binding must restore its own last committed record");
            UUID identity = boss.getUUID();
            CompoundTag forged = boss.saveWithoutId(new CompoundTag());
            forged.putFloat("Health", 0);
            forged.putShort("DeathTime", (short) 19);
            forged.putBoolean("LedgerBossDeathHandled", true);
            forged.putBoolean("DeathConfirmed", true);
            forged.putUUID("UUID", UUID.randomUUID());
            boss.load(forged);
            boss.die(boss.damageSources().genericKill());
            boss.remove(Entity.RemovalReason.KILLED);
            boss.setRemoved(Entity.RemovalReason.KILLED);
            boss.setRemoved(Entity.RemovalReason.DISCARDED);
            boss.discard();
            var access = (org.brahypno.changelib.DamageHelper.removal.EntityRemovalAccess) (Object) boss;
            access.changelib$levelCallback().onRemove(Entity.RemovalReason.KILLED);
            helper.assertTrue(!boss.isRemoved() && boss.getUUID().equals(identity)
                    && helper.getLevel().getEntity(identity) == boss && boss.getHealth() == initial - 100
                    && boss.finalDeaths == 0 && boss.lootDrops == 0
                    && restored.equals(HealthLedgerProbe.find(ledger, owner, identity)),
                    "Forged death NBT and forced removal cannot change a living owner or its record");
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 30)
    public static void sameTickChannelsSettleOnce(GameTestHelper helper) {
        // 被取消的更大通道既不扣血，也不会推迟到下一 tick 再回来。
        TestBoss canceled = spawn(helper, new BlockPos(1, 2, 1));
        float canceledInitial = canceled.getHealth();
        Events cancelEvents = new Events(canceled);
        cancelEvents.hurt = event -> {
            if (event.getAmount() > 8)
                event.setCanceled(true);
        };
        withListener(cancelEvents, () -> {
            canceled.hurt(canceled.damageSources().generic(), 6);
            canceled.hurt(canceled.damageSources().generic(), 14);
        });
        equal(helper, canceledInitial - 6, canceled.getHealth(), "Canceled channel must not debit");
        // 嵌套的更大通道替换外层事务，而不是把两笔加起来。
        TestBoss nested = spawn(helper, new BlockPos(3, 2, 3));
        float nestedInitial = nested.getHealth();
        Events nestedEvents = new Events(nested);
        nestedEvents.hurt = event -> {
            if (event.getAmount() == 2)
                nested.hurt(nested.damageSources().magic(), 10);
        };
        withListener(nestedEvents, () -> nested.hurt(nested.damageSources().generic(), 2));
        equal(helper, nestedInitial - 10, nested.getHealth(), "Outer 2 and nested 10 must total 10");
        helper.runAtTickTime(2, () -> {
            equal(helper, canceledInitial - 6, canceled.getHealth(), "No deferred canceled damage");
            equal(helper, nestedInitial - 10, nested.getHealth(), "A nested transaction must settle exactly once");
            org.brahypno.maledict.common.entity.BossUnload.unload(canceled);
            org.brahypno.maledict.common.entity.BossUnload.unload(nested);
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 30)
    @SuppressWarnings("unchecked")
    public static void canceledDeathRevivesAndNeverFinalizes(GameTestHelper helper) throws ReflectiveOperationException {
        TestBoss boss = spawn(helper);
        boss.restoreTestHealth(5);
        Events listener = new Events(boss);
        listener.death = event -> {
            equal(helper, 0, boss.getHealth(), "The death event observes a zero pool before confirmation");
            boss.setRemoved(Entity.RemovalReason.KILLED);
            boss.discard();
            helper.assertTrue(!boss.isRemoved() && boss.hasSavedVitality(helper.getLevel()),
                    "A pending death event cannot authorize removal at zero health");
            event.setCanceled(true);
        };
        withListener(listener, () -> boss.hurt(boss.damageSources().generic(), 10));
        equal(helper, 1, boss.getHealth(), "Canceled death must restore one health");
        var display = HealthDataAccess.changelib$healthKey();
        var getItem = SynchedEntityData.class.getDeclaredMethod("getItem", EntityDataAccessor.class);
        getItem.setAccessible(true);
        ((SynchedEntityData.DataItem<Float>) getItem.invoke(boss.getEntityData(), display)).setValue(0.0F);
        helper.runAtTickTime(25, () -> {
            try {
                helper.assertTrue(!boss.isRemoved() && boss.isAlive(), "Canceled death must survive removal deadline"
                                                                       + ": removed=" + boss.isRemoved() + ", alive="
                                                                       + boss.isAlive() + ", deathTime=" + boss.deathTime
                                                                       + ", health=" + boss.getHealth());
                helper.assertTrue(boss.finalDeaths == 0 && boss.lootDrops == 0, "No death callbacks or rewards");
                equal(helper, 1, boss.getEntityData().get(display), "A stale zero display must recover without a new health commit");
            } finally {
                org.brahypno.maledict.common.entity.BossUnload.unload(boss);
            }
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void batchMaximumUsesArmorAndAbsorptionResults(GameTestHelper helper) {
        TestBoss boss = spawn(helper);
        boss.getAttribute(Attributes.ARMOR).setBaseValue(20);
        boss.setAbsorptionAmount(4);
        float initial = boss.getHealth();
        float first = CombatRules.getDamageAfterAbsorb(20, 20, 0) - 4;
        float second = CombatRules.getDamageAfterAbsorb(28, 20, 0);
        boss.hurt(boss.damageSources().mobAttack(boss), 20);
        equal(helper, initial - first, boss.getHealth(), "First channel must consume absorption after armor");
        boss.hurt(boss.damageSources().mobAttack(boss), 28);
        equal(helper, initial - Math.max(first, second), boss.getHealth(), "Batch must maximize reduced health loss");
        equal(helper, 0, boss.getAbsorptionAmount(), "Absorption must be consumed once available");
        for (var tier : IncursusBladeItem.DamageTier.values()) {
            TestBoss probed = spawn(helper);
            probed.getAttribute(Attributes.ARMOR).setBaseValue(20);
            probed.setAbsorptionAmount(4);
            float before = probed.getHealth();
            var result = tier.deal(probed, probed.damageSources().mobAttack(probed), 20);
            equal(helper, first, before - probed.getHealth(),
                  tier + " must settle the same mitigated loss as a direct hit");
            helper.assertTrue(result.instantEffective(), tier + " must recognize a capped authoritative hit");
            org.brahypno.maledict.common.entity.BossUnload.unload(probed);
        }
        // 刀没有「自有血池内部等级」：final 档提交的仍是自己的 D4，不再有私表把这一笔的上限换成 D5，
        // 所以打自己的 D4 池和打别人的 D4 池都按对方防御等级结算。
        TestBoss owned = spawn(helper);
        LivingEntity external = EntityType.COW.create(helper.getLevel());
        external.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        external.setHealth(100);
        external.setPos(owned.position());
        helper.getLevel().addFreshEntity(external);
        CombatProtection.protect(external, DamageStage.D4_CONSISTENCY_WRITE, 8);
        try {
            float before = owned.getHealth();
            IncursusBladeItem.DamageTier.FINAL.deal(owned, owned.damageSources().mobAttack(owned), 160);
            float ownLoss = before - owned.getHealth();
            helper.assertTrue(ownLoss > 0 && ownLoss <= 100,
                              "A final blade must be capped by Maledict's own D4 pool like any other hit: " + ownLoss);
            IncursusBladeItem.DamageTier.LIGHT.deal(external, external.damageSources().generic(), 20);
            equal(helper, 92, external.getHealth(), "The light probe respects an external D4 pool");
        }
        finally {
            org.brahypno.maledict.common.entity.BossUnload.unload(owned);
            external.discard();
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
        }
        helper.succeed();
    }

    @GameTest(template = "test_empty", timeoutTicks = 40)
    public static void anAuthoredCutShortensTheWindowWithoutReconfiguringIt(GameTestHelper helper) {
        TestBoss boss = spawn(helper);
        float initial = boss.getHealth();
        boss.hurt(boss.damageSources().mobAttack(boss), 6);
        equal(helper, initial - 6, boss.getHealth(), "The first hit must land");
        helper.runAtTickTime(1, () -> {
            helper.assertTrue(CombatProtection.rhythmRemaining(boss) > 0, "The window must be running");
            // 附魔/技能走的就是这条路：外部直接削目标的当前无敌帧，不需要经过 Boss 自己。
            int left = CombatProtection.shortenRhythm(boss, 20);
            helper.assertTrue(left == 0, "An outside shave must open the window: left=" + left);
            boss.hurt(boss.damageSources().mobAttack(boss), 6);
            equal(helper, initial - 12, boss.getHealth(), "The hit after the outside shave must land");
        });
        helper.runAtTickTime(2, () -> {
            helper.assertTrue(CombatProtection.rhythmRemaining(boss) > 15,
                              "The shave must not change the configured interval: remaining="
                              + CombatProtection.rhythmRemaining(boss));
            // Boss 自己的入口走同一条逻辑。
            boss.cutWindow(20);
            helper.assertTrue(CombatProtection.rhythmRemaining(boss) == 0, "The own-hook cut must open the window too");
            boss.hurt(boss.damageSources().mobAttack(boss), 6);
            equal(helper, initial - 18, boss.getHealth(), "The hit after the own-hook cut must land");
            org.brahypno.maledict.common.entity.BossUnload.unload(boss);
            helper.succeed();
        });
    }

    private static TestBoss spawn(GameTestHelper helper) {
        return spawn(helper, new BlockPos(1, 2, 1));
    }

    private static TestBoss spawn(GameTestHelper helper, BlockPos position) {
        TestBoss boss = new TestBoss(helper.getLevel());
        boss.setPos(helper.absolutePos(position).getCenter());
        boss.setNoGravity(true);
        helper.assertTrue(helper.getLevel().addFreshEntity(boss), "Test boss must join the real level");
        helper.assertTrue(CombatProtection.state(boss) != null && AiProtection.state(boss) != null,
                          "Joining a Vicissitude boss must bind health and AI protection");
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
        MinecraftForge.EVENT_BUS.register(listener);
        try {action.run();} finally {MinecraftForge.EVENT_BUS.unregister(listener);}
    }

    public static final class Events {
        private final TestBoss boss;
        Consumer<LivingHurtEvent> hurt = event -> {};
        Consumer<LivingDamageEvent> damage = event -> {};
        Consumer<LivingDeathEvent> death = event -> {};

        Events(TestBoss boss) {this.boss = boss;}

        @SubscribeEvent
        public void hurt(LivingHurtEvent event) {
            if (event.getEntity() == boss)
                hurt.accept(event);
        }

        @SubscribeEvent
        public void damage(LivingDamageEvent event) {
            if (event.getEntity() == boss)
                damage.accept(event);
        }

        @SubscribeEvent
        public void death(LivingDeathEvent event) {
            if (event.getEntity() == boss)
                death.accept(event);
        }
    }

    private static final class TestBoss extends VicissitudeBossEntity {
        int finalDeaths;
        int lootDrops;

        TestBoss(ServerLevel level) {
            super(MaledictEntities.FIRST_VICISSITUDE.get(), level);
            getAttribute(Attributes.ARMOR).setBaseValue(0);
            getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0);
        }

        @Override
        protected void registerGoals() {}

        @Override
        protected float getVitalityDamageLimit() {return 100;}

        @Override
        protected void onFinalDeath(DamageSource source) {finalDeaths++;}

        @Override
        protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {lootDrops++;}

        void cutWindow(int ticks) {shortenHitWindow(ticks);}

        void restoreTestHealth(float health) {restoreVitality(health);}
    }
}
