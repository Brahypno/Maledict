package org.brahypno.maledict.common.item.weapon.lover;

import net.minecraft.core.registries.Registries;
import org.brahypno.maledict.common.item.equipment.lightward.LightwardSet;
import java.util.List;
import org.brahypno.maledict.TestSupport;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.registry.MaledictAttributes;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.UUID;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class LoverAxeTest {

    @GameTest(template = "test_empty", batch = "lover_axe")
    public static void leftClickAppliesSharpnessAndDurabilityAndResetsCooldown(GameTestHelper helper) {
        ChargedPlayer player = player(helper);
        ItemStack weapon = player.getMainHandItem();
        weapon.enchant(org.brahypno.maledict.TestSupport.enchantment(Enchantments.SHARPNESS), 5);
        Cow victim = cow(helper);
        player.cooldownReset = false;
        player.attack(victim);
        equal(helper, 85, victim.getHealth(), "Eleven melee damage plus Sharpness V and one magic damage");
        equal(helper, 98, victim.getMaxHealth(), "Enchanted hit wounds once");
        equal(helper, 2, descent(player), "Enchanted hit rewards once");
        equal(helper, 2, weapon.getDamageValue(), "Axe melee consumes normal durability");
        helper.assertTrue(player.cooldownReset, "Left-click replacement resets attack cooldown");
        ChargedPlayer falling = player(helper);
        falling.getMainHandItem().enchant(org.brahypno.maledict.TestSupport.enchantment(Enchantments.SHARPNESS), 5);
        var worn = falling.getMainHandItem();
        worn.setDamageValue(worn.getMaxDamage() - 3);
        falling.fallDistance = 1;
        falling.setOnGround(false);
        Cow criticalTarget = cow(helper);
        falling.attack(criticalTarget);
        equal(helper, 79.5, criticalTarget.getHealth(), "Falling crit multiplies melee damage before Sharpness and magic");
        helper.assertTrue(LightwardSet.isBroken(worn), "Final attack leaves a broken axe");
        criticalTarget.invulnerableTime = 0;
        falling.attack(criticalTarget);
        equal(helper, 79.5, criticalTarget.getHealth(), "Broken axe cannot attack");
        checkRepair(helper, player);
        helper.succeed();
    }

    @GameTest(template = "test_empty", batch = "lover_axe")
    public static void confirmedSequenceAndPreHitDescent(GameTestHelper helper) {
        ChargedPlayer player = player(helper);
        Cow victim = cow(helper);
        player.attack(victim);
        equal(helper, 98, victim.getMaxHealth(), "First wound");
        equal(helper, 88, victim.getHealth(), "First hit uses Descent zero with eleven melee and one magic damage");
        equal(helper, 2, descent(player), "First full hit rewards once");
        victim.invulnerableTime = 0;
        player.attack(victim);
        equal(helper, 96.04, victim.getMaxHealth(), "Second wound multiplies remaining maximum");
        equal(helper, 88 - 12 * (1 + 3 * (1 - Math.exp(-0.2))), victim.getHealth(),
                "Second hit uses previous Descent two");
        equal(helper, 4, descent(player), "Second full hit rewards once");
        victim.heal(100);
        equal(helper, 96.04, victim.getHealth(), "Healing cannot restore lost maximum");
        Cow restored = cow(helper);
        restored.load(victim.saveWithoutId(new CompoundTag()));
        equal(helper, 96.04, restored.getMaxHealth(), "Wound survives save/load");
        helper.succeed();
    }

    public static final class CancelAttack {
        private final LivingEntity victim;
        CancelAttack(LivingEntity victim) { this.victim = victim; }
        @SubscribeEvent
        public void cancel(LivingIncomingDamageEvent event) {
            if (event.getEntity() == victim) event.setCanceled(true);
        }
    }

    public static final class CancelPlayerAttack {
        private final LivingEntity target;
        CancelPlayerAttack(LivingEntity target) { this.target = target; }
        @SubscribeEvent
        public void cancel(AttackEntityEvent event) {
            if (event.getTarget() == target) event.setCanceled(true);
        }
    }

    private static Cow cow(GameTestHelper helper) {
        // ChangeLib's guard scan invokes lavaHurt; isolate melee amplification from that incidental hit.
        Cow cow = new Cow(EntityType.COW, helper.getLevel()) {
            @Override
            public boolean fireImmune() { return true; }
        };
        cow.setPos(helper.absolutePos(new BlockPos(1, 2, 1)).getCenter());
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        cow.setHealth(100);
        return cow;
    }

    private static ChargedPlayer player(GameTestHelper helper) {
        return player(helper, new ItemStack(MaledictItems.LOVER_AXE.get()));
    }

    private static ChargedPlayer player(GameTestHelper helper, ItemStack axe) {
        ChargedPlayer player = new ChargedPlayer(helper);
        player.setItemSlot(EquipmentSlot.MAINHAND, axe);
        axe.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) ->
                player.getAttribute(attribute).addTransientModifier(modifier));
        return player;
    }

    private static double descent(LivingEntity entity) {
        return entity.getAttribute(MaledictAttributes.DESCENT).getBaseValue();
    }

    private static void equal(GameTestHelper helper, double expected, double actual, String message) {
        helper.assertTrue(Math.abs(expected - actual) < 0.0001,
                message + ": expected " + expected + ", actual " + actual);
    }

    private static final class ChargedPlayer extends FakePlayer {
        float charge = 1.0F;
        boolean cooldownReset;
        ChargedPlayer(GameTestHelper helper) {
            super(helper.getLevel(), new GameProfile(UUID.randomUUID(), "LoverAxeTest"));
            setPos(helper.absolutePos(new BlockPos(2, 2, 2)).getCenter());
        }
        @Override
        public float getAttackStrengthScale(float partialTick) { return charge; }
        @Override
        public void resetAttackStrengthTicker() {
            super.resetAttackStrengthTicker();
            cooldownReset = true;
        }
    }

    private static void checkRepair(GameTestHelper helper, ChargedPlayer player) {
        var sharpness = TestSupport.enchantment(Enchantments.SHARPNESS);
        var mending = TestSupport.enchantment(Enchantments.MENDING);
        var curse = TestSupport.enchantment(Enchantments.VANISHING_CURSE);
        for (var item : List.of(MaledictItems.LOVER_AXE.get(), MaledictItems.INCURSUS_BLADE.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get(), MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get(), MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get())) {
            var stack = item.getDefaultInstance();
            stack.enchant(sharpness, 2);
            stack.enchant(mending, 1);
            stack.enchant(curse, 1);
            stack.setDamageValue(stack.getMaxDamage() - 3);
            stack.hurtAndBreak(5, player, EquipmentSlot.MAINHAND);
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            equal(helper, 1, stack.getMaxDamage() - stack.getDamageValue(), "Last point retained " + item);
            helper.assertTrue(!LightwardSet.isSetPiece(stack) && stack.getAttributeModifiers().modifiers().isEmpty(),
                    "Broken piece loses attributes and membership " + item);
            equal(helper, 0, stack.getEnchantmentLevel(sharpness), "Broken sharpness");
            var levels = stack.getAllEnchantments(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT));
            helper.assertTrue(levels.getLevel(sharpness) == 0 && levels.getLevel(mending) == 1
                    && levels.getLevel(curse) == 1, "Only mending and curses stay active");
            stack.setDamageValue(stack.getDamageValue() - 1);
            equal(helper, 2, stack.getEnchantmentLevel(sharpness), "Repaired sharpness");
            helper.assertTrue(LightwardSet.isSetPiece(stack) && !stack.getAttributeModifiers().modifiers().isEmpty(),
                    "Repair restores attributes and membership " + item);
        }
        var meltfall = MaledictItems.MELTFALL_AXE.get().getDefaultInstance();
        meltfall.setDamageValue(meltfall.getMaxDamage() - 1);
        meltfall.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        helper.assertTrue(meltfall.isEmpty(), "Meltfall breaks normally");
    }
}
