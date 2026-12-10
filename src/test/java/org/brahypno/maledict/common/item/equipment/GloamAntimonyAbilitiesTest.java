package org.brahypno.maledict.common.item.equipment;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.registry.common.MalumAttributes;
import org.brahypno.maledict.TestSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.UUID;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class GloamAntimonyAbilitiesTest {
    @GameTest(template = "test_empty", batch = "gloam_antimony", timeoutTicks = 130)
    public static void armorScalesWithHealthAndObsessionCountsOnlyPrimaryHits(GameTestHelper helper) {
        verifyStubbornFlesh(helper);
        var player = player(helper);
        player.setOnGround(true);
        player.setSpeed(0.1F);
        player.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(10);
        var sword = new ItemStack(MaledictItems.GLOAM_ANTIMONY_SWORD.get());
        sword.enchant(TestSupport.enchantment(Enchantments.SWEEPING_EDGE), 3);
        player.setItemSlot(EquipmentSlot.MAINHAND, sword);
        // The fake player does not tick the equipment effect that installs Sweeping Edge III.
        player.getAttribute(Attributes.SWEEPING_DAMAGE_RATIO).setBaseValue(0.75);
        var target = cow(helper, new BlockPos(1, 2, 1));
        var bystander = cow(helper, new BlockPos(1, 2, 2));
        double increment = 10 * MaledictConfig.BESTIAL_OBSESSION_DAMAGE_PER_HIT.get() / 100;
        try {
            hit(helper, player, target, 10);
            equal(helper, 8.5, 200 - bystander.getHealth(), "First sweep calculation");
            bystander.invulnerableTime = 0;
            double before = bystander.getHealth();
            hit(helper, player, target, 10 + increment);
            equal(helper, 8.5, before - bystander.getHealth(), "Sweep stays unchanged with a stack");

            target.setInvulnerable(true);
            hit(helper, player, target, 0);
            target.setInvulnerable(false);
            hit(helper, player, target, 10 + 2 * increment);
            hit(helper, player, target, 10 + 3 * increment);
            player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MaledictItems.GLOAM_ANTIMONY_AXE.get()));
            hit(helper, player, target, 10 + 4 * increment);
            hit(helper, player, target, 10 + 5 * increment);
            if (MaledictItems.GLOAM_ANTIMONY_KNIFE.isBound()) {
                player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MaledictItems.GLOAM_ANTIMONY_KNIFE.get()));
            }
            hit(helper, player, target, 10 + 5 * increment);
            hit(helper, player, bystander, 10);
            hit(helper, player, bystander, 10 + increment);
            helper.runAfterDelay(100, () -> {
                try {
                    hit(helper, player, bystander, 10);
                    helper.succeed();
                } finally {
                    target.discard();
                    bystander.discard();
                }
            });
        } catch (RuntimeException failure) {
            target.discard();
            bystander.discard();
            throw failure;
        }
    }

    private static void verifyStubbornFlesh(GameTestHelper helper) {
        var player = player(helper);
        var armor = new ItemStack[]{
                new ItemStack(MaledictItems.GLOAM_ANTIMONY_HELMET.get()),
                new ItemStack(MaledictItems.GLOAM_ANTIMONY_CHESTPLATE.get()),
                new ItemStack(MaledictItems.GLOAM_ANTIMONY_LEGGINGS.get()),
                new ItemStack(MaledictItems.GLOAM_ANTIMONY_BOOTS.get())
        };
        var slots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        double baseSpeed = player.getAttributeValue(Attributes.ATTACK_SPEED);
        double baseWard = player.getAttributeValue(MalumAttributes.SOUL_WARD_CAPACITY);
        for (int i = 0; i < armor.length; i++) {
            player.setItemSlot(slots[i], armor[i]);
            armor[i].forEachModifier(slots[i], (attribute, modifier) -> player.getAttribute(attribute).addTransientModifier(modifier));
        }
        equal(helper, 22, player.getAttributeValue(Attributes.ARMOR), "Full set armor");
        equal(helper, 10, player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), "Full set base toughness");
        equal(helper, 0.1, player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), "Full set knockback resistance");
        equal(helper, baseWard, player.getAttributeValue(MalumAttributes.SOUL_WARD_CAPACITY), "Soul ward unchanged");

        player.setHealth(player.getMaxHealth() * 0.75F);
        player.getInventory().tick();
        double speedBonus = 4 * 5 * MaledictConfig.STUBBORN_FLESH_ATTACK_SPEED.get() / 100;
        double toughnessBonus = 4 * MaledictConfig.STUBBORN_FLESH_TOUGHNESS.get();
        equal(helper, baseSpeed * (1 + speedBonus), player.getAttributeValue(Attributes.ATTACK_SPEED), "Four pieces add configured speed");
        equal(helper, 10 + toughnessBonus, player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), "Four pieces add configured toughness");

        player.setHealth(player.getMaxHealth() * 0.875F);
        player.getInventory().tick();
        equal(helper, baseSpeed * (1 + speedBonus / 2), player.getAttributeValue(Attributes.ATTACK_SPEED), "Half the missing health gives half the bonus");
        equal(helper, 10 + toughnessBonus / 2, player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), "Toughness is linear");
        player.setHealth(player.getMaxHealth());
        player.getInventory().tick();
        equal(helper, baseSpeed, player.getAttributeValue(Attributes.ATTACK_SPEED), "Healing removes the speed bonus");
        equal(helper, 10, player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), "Healing restores base toughness");

        player.setHealth(player.getMaxHealth() * 0.75F);
        player.getInventory().tick();
        for (int i = 0; i < armor.length; i++) {
            player.setItemSlot(slots[i], ItemStack.EMPTY);
            // FakePlayer does not tick equipment. Use the same removal as LivingEntity's equipment update.
            armor[i].forEachModifier(slots[i], (attribute, modifier) -> player.getAttribute(attribute).removeModifier(modifier.id()));
        }
        player.getInventory().setItem(0, armor[0]);
        player.getInventory().tick();
        equal(helper, baseSpeed, player.getAttributeValue(Attributes.ATTACK_SPEED), "Unequipping the last piece clears speed");
        equal(helper, 0, player.getAttributeValue(Attributes.ARMOR_TOUGHNESS), "Unequipping clears base and bonus toughness");
    }

    private static FakePlayer player(GameTestHelper helper) {
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "AntimonyTest")) {
            @Override
            public float getAttackStrengthScale(float partialTick) { return 1.0F; }
        };
        player.setPos(helper.absolutePos(new BlockPos(2, 2, 1)).getCenter());
        return player;
    }

    private static Cow cow(GameTestHelper helper, BlockPos position) {
        var cow = helper.spawn(EntityType.COW, position);
        cow.setNoAi(true);
        cow.setNoGravity(true);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        cow.setHealth(200);
        return cow;
    }

    private static void hit(GameTestHelper helper, FakePlayer player, Cow target, double expected) {
        target.invulnerableTime = 0;
        double before = target.getHealth();
        player.attack(target);
        equal(helper, expected, before - target.getHealth(), "Primary hit damage");
    }

    private static void equal(GameTestHelper helper, double expected, double actual, String message) {
        helper.assertTrue(Math.abs(expected - actual) < 0.001,
                message + ": expected " + expected + ", got " + actual);
    }
}
