package org.brahypno.maledict.common.corruption;

import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictMobEffects;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

import java.util.Map;
import java.util.UUID;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class FallenRuneTest {
    @GameTest(template = "test_empty")
    public static void healingActivatesBeforeTheNextCappedHit(GameTestHelper helper) {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "FallenTest"));
        var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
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
        helper.succeed();
    }

    private static void hit(GameTestHelper helper, FakePlayer player, LivingEntity victim, int level, float health) {
        victim.invulnerableTime = 0;
        victim.hurt(player.damageSources().playerAttack(player), 1);
        var effect = victim.getEffect(MaledictMobEffects.FALLEN.get());
        helper.assertTrue(effect != null && effect.getAmplifier() == level - 1, "Expected Fallen " + level);
        equal(helper, "health after hit", health, victim.getHealth());
    }

    private static void check(GameTestHelper helper, LivingEntity victim, float health, float dormant, float active) {
        var tag = CorruptionData.get(victim).state().save();
        equal(helper, "health", health, victim.getHealth());
        equal(helper, "dormant", dormant, tag.getFloat("Dormant"));
        equal(helper, "active", active, tag.getFloat("Active"));
    }

    private static void equal(GameTestHelper helper, String label, float expected, float actual) {
        helper.assertTrue(Math.abs(expected - actual) < 0.0001F, label + " expected " + expected + ", got " + actual);
    }
}
