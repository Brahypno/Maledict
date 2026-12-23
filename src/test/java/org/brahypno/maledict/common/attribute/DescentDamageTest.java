package org.brahypno.maledict.common.attribute;

import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;
import java.util.Map;
import org.brahypno.maledict.registry.MaledictMobEffects;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.common.corruption.CorruptionData;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.Difficulty;
import org.brahypno.maledict.common.entity.demiurge.DemiurgeDifficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.registry.MaledictAttributes;

import java.util.UUID;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class DescentDamageTest {
    @GameTest(template = "test_empty", batch = "descent")
    public static void bothSidesSumInsteadOfTakingMaximumOrMultiplyingTwice(GameTestHelper helper) {
        double[][] cases = {{0, 0, 10}, {10, 0, 28.963617}, {0, 10, 28.963617},
                {10, 10, 35.939941}, {20, 10, 38.506388}};
        for (double[] row : cases) {
            Cow attacker = cow(helper, row[0]);
            Cow victim = cow(helper, row[1]);
            hit(helper, victim, victim.damageSources().mobAttack(attacker), 10, row[2]);
        }
        // Demiurge outgoing damage must be scaled exactly once, even against players.
        equal(helper, 0, DemiurgeDifficulty.damage(10, Difficulty.PEACEFUL), "Peaceful");
        equal(helper, 5, DemiurgeDifficulty.damage(10, Difficulty.EASY), "Easy");
        equal(helper, 10, DemiurgeDifficulty.damage(10, Difficulty.NORMAL), "Normal");
        equal(helper, 15, DemiurgeDifficulty.damage(10, Difficulty.HARD), "Hard");
        Cow boss = cow(helper, 0);
        var original = boss.damageSources().mobAttack(boss);
        var scaled = DemiurgeDifficulty.source(original);
        var target = player(helper);
        helper.assertTrue(scaled.typeHolder() == original.typeHolder() && scaled.getEntity() == boss
                        && scaled.getDirectEntity() == boss, "Preserve damage attribution");
        equal(helper, 15, scaled.type().scaling().getScalingFunction().scaleDamage(
                scaled, target, 15, Difficulty.HARD), "Player must not apply difficulty twice");
        checkFallenHealing(helper);
        helper.succeed();
    }

    public static final class CancelDamage {
        private final LivingEntity victim;

        CancelDamage(LivingEntity victim) { this.victim = victim; }

        @SubscribeEvent
        public void damage(LivingDamageEvent.Pre event) {
            if (event.getEntity() == victim) event.setNewDamage(0.0F);
        }
    }

    private static Cow cow(GameTestHelper helper, double descent) {
        Cow cow = EntityType.COW.create(helper.getLevel());
        cow.setPos(helper.absolutePos(new BlockPos(1, 2, 1)).getCenter());
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        cow.setHealth(100);
        cow.getAttribute(MaledictAttributes.DESCENT).setBaseValue(descent);
        return cow;
    }

    private static FakePlayer player(GameTestHelper helper) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "DescentTest"));
        player.setPos(helper.absolutePos(new BlockPos(2, 2, 2)).getCenter());
        return player;
    }

    private static void hit(GameTestHelper helper, LivingEntity victim, DamageSource source,
                            float amount, double expectedLoss) {
        float initial = victim.getHealth();
        victim.invulnerableTime = 0;
        victim.hurt(source, amount);
        equal(helper, expectedLoss, initial - victim.getHealth(), "Actual post-mitigation health loss");
    }

    private static void equal(GameTestHelper helper, double expected, double actual, String message) {
        helper.assertTrue(Math.abs(expected - actual) < 0.0001,
                message + ": expected " + expected + ", actual " + actual);
    }

    private static void checkFallenHealing(GameTestHelper helper) {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "FallenTest"));
        var inventory = CuriosApi.getCuriosInventory(player).orElseThrow();
        var slot = new CurioStacksHandler(inventory, "rune", 1, true, true, true, ICurio.DropRule.DEFAULT);
        inventory.setCurios(Map.of("rune", slot));
        slot.getStacks().setStackInSlot(0, MaledictItems.RUNE_OF_THE_FALLEN.get().getDefaultInstance());
        var victim = EntityType.COW.create(helper.getLevel());
        victim.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        victim.setHealth(50);

        hit(helper, player, victim, 1, 49);
        victim.heal(10);
        check(helper, victim, 59, 5, 5);
        hit(helper, player, victim, 2, 53);
        check(helper, victim, 53, 5, 0);
        victim.heal(10);
        check(helper, victim, 63, 6.75F, 8.25F);
        hit(helper, player, victim, 3, 54);
        check(helper, victim, 54, 6.75F, 0.25F);

        for (int level = 4; level <= 10; level++) {
            hit(helper, player, victim, level, 53.75F - (level - 3));
        }
        victim.heal(10);
        check(helper, victim, 56.75F, 0.8375F, 15.9125F);
    }

    private static void hit(GameTestHelper helper, FakePlayer player, LivingEntity victim, int level, float health) {
        victim.invulnerableTime = 0;
        victim.hurt(player.damageSources().playerAttack(player), 1);
        var effect = victim.getEffect(MaledictMobEffects.FALLEN);
        helper.assertTrue(effect != null && effect.getAmplifier() == level - 1, "Expected Fallen " + level);
        equal(helper, health, victim.getHealth(), "health after hit");
    }

    private static void check(GameTestHelper helper, LivingEntity victim, float health, float dormant, float active) {
        var tag = CorruptionData.get(victim).state().save();
        equal(helper, health, victim.getHealth(), "health");
        equal(helper, dormant, tag.getFloat("Dormant"), "dormant");
        equal(helper, active, tag.getFloat("Active"), "active");
    }
}
