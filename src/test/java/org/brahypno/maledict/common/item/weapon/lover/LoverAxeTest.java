package org.brahypno.maledict.common.item.weapon.lover;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.changelib.DamageHelper.DamageRequestEvent;
import org.brahypno.maledict.common.item.equipment.lightward.LightwardSet;
import org.brahypno.maledict.registry.MaledictAttributes;
import org.brahypno.maledict.registry.MaledictItems;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class LoverAxeTest {
    @GameTest(template = "test_empty", batch = "lover_axe")
    public static void leftClickAppliesSharpnessAndDurabilityAndResetsCooldown(GameTestHelper helper) {
        ChargedPlayer player = player(helper);
        ItemStack weapon = player.getMainHandItem();
        weapon.enchant(Enchantments.SHARPNESS, 5);
        Cow victim = cow(helper);
        player.cooldownReset = false;
        List<DamageRequestEvent> magicRequests = new ArrayList<>();
        Consumer<DamageRequestEvent> listener = event -> {
            if (event.target() == victim
                    && event.attribute() == LodestoneAttributeRegistry.MAGIC_DAMAGE.get()) {
                magicRequests.add(event);
            }
        };
        MinecraftForge.EVENT_BUS.addListener(listener);
        try {
            player.attack(victim);
        } finally {
            MinecraftForge.EVENT_BUS.unregister(listener);
        }
        equal(helper, 85, victim.getHealth(), "Eleven melee damage plus Sharpness V and one magic damage");
        helper.assertTrue(magicRequests.size() == 1,
                "Maledict must dispatch exactly one Lodestone magic attribute request, got " + magicRequests.size());
        helper.assertTrue(magicRequests.get(0).source() != null
                                && magicRequests.get(0).source().is(DamageTypes.MAGIC),
                "The magic request must execute as minecraft:magic");
        helper.assertTrue(magicRequests.get(0).originalSource() != null
                                && magicRequests.get(0).originalSource().is(DamageTypes.PLAYER_ATTACK),
                "The magic request must keep the original player_attack source");
        equal(helper, 98, victim.getMaxHealth(), "Enchanted hit wounds once");
        equal(helper, 2, descent(player), "Enchanted hit rewards once");
        equal(helper, 2, weapon.getDamageValue(), "Axe melee consumes normal durability");
        helper.assertTrue(player.cooldownReset, "Left-click replacement resets attack cooldown");
        ChargedPlayer falling = player(helper);
        falling.getMainHandItem().enchant(Enchantments.SHARPNESS, 5);
        falling.getMainHandItem().setDamageValue(weapon.getMaxDamage() - 3);
        falling.getMainHandItem().enchant(Enchantments.MENDING, 1);
        falling.fallDistance = 1;
        falling.setOnGround(false);
        Cow criticalTarget = cow(helper);
        falling.attack(criticalTarget);
        equal(helper, 79.5, criticalTarget.getHealth(), "Falling crit multiplies melee damage before Sharpness and magic");
        ItemStack worn = falling.getMainHandItem();
        helper.assertTrue(!worn.isEmpty() && LightwardSet.isBroken(worn), "Last axe hit leaves a broken axe");
        falling.attack(criticalTarget);
        equal(helper, 79.5, criticalTarget.getHealth(), "Broken axe cannot attack");
        equal(helper, 0, worn.getEnchantmentLevel(Enchantments.SHARPNESS), "Sharpness suspended");
        equal(helper, 1, worn.getEnchantmentLevel(Enchantments.MENDING), "Mending remains available");
        helper.assertTrue(!worn.getAllEnchantments().containsKey(Enchantments.SHARPNESS),
                "Bulk enchantment queries must also ignore Sharpness");
        for (var item : List.of(MaledictItems.LOVER_AXE.get(), MaledictItems.INCURSUS_BLADE.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get(), MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get(),
                MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get(), MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get())) {
            ItemStack stack = item.getDefaultInstance();
            EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stack);
            stack.enchant(Enchantments.SHARPNESS, 2);
            stack.enchant(Enchantments.MENDING, 1);
            stack.enchant(Enchantments.VANISHING_CURSE, 1);
            stack.setDamageValue(stack.getMaxDamage() - 3);
            stack.hurtAndBreak(5, player, owner -> helper.fail("Unexpected break of " + item));
            stack.hurtAndBreak(1, player, owner -> helper.fail("Repeated break of " + item));
            equal(helper, 1, stack.getMaxDamage() - stack.getDamageValue(), "Durability floor of " + item);
            checkNestedEnchantmentReads(helper, stack);
            helper.assertTrue(!LightwardSet.isSetPiece(stack) && stack.getAttributeModifiers(slot).isEmpty(),
                    "Broken equipment must lose set membership and attributes: " + item);
            equal(helper, 0, stack.getEnchantmentLevel(Enchantments.SHARPNESS), "Broken enchantment: " + item);
            var active = stack.getAllEnchantments();
            helper.assertTrue(!active.containsKey(Enchantments.SHARPNESS)
                            && active.containsKey(Enchantments.MENDING) && active.containsKey(Enchantments.VANISHING_CURSE),
                    "Only mending and curses remain active: " + item);
            stack.setDamageValue(stack.getDamageValue() - 1);
            equal(helper, 2, stack.getEnchantmentLevel(Enchantments.SHARPNESS), "Repaired enchantment: " + item);
            equal(helper, 2, stack.getAllEnchantments().getOrDefault(Enchantments.SHARPNESS, 0),
                    "Repaired bulk enchantment: " + item);
            helper.assertTrue(LightwardSet.isSetPiece(stack) && !stack.getAttributeModifiers(slot).isEmpty(),
                    "Repair must restore set membership and attributes: " + item);
        }
        worn.setDamageValue(worn.getDamageValue() - 1);
        equal(helper, 5, worn.getEnchantmentLevel(Enchantments.SHARPNESS), "Repair restores Sharpness");
        worn.enchant(Enchantments.UNBREAKING, 3);
        worn.hurt(2, RandomSource.create(0), null);
        equal(helper, 2, worn.getMaxDamage() - worn.getDamageValue(), "Unbreaking can prevent shutdown");
        ItemStack meltfall = MaledictItems.MELTFALL_AXE.get().getDefaultInstance();
        helper.assertTrue(meltfall.hurt(meltfall.getMaxDamage(), player.getRandom(), null),
                "Meltfall still breaks normally");
        helper.succeed();
    }

    // Simulate a durability provider querying enchantments without requiring SMC on the test server.
    private static void checkNestedEnchantmentReads(GameTestHelper helper, ItemStack stack) {
        class DurabilityTag extends CompoundTag {
            boolean armed;
            int reads;

            @Override
            public int getInt(String key) {
                if (armed && "Damage".equals(key)) {
                    helper.assertTrue(++reads == 1, "Recursive durability lookup on " + stack.getItem());
                    equal(helper, 2, stack.getEnchantmentLevel(Enchantments.SHARPNESS), "Stored level during durability read");
                    equal(helper, 2, stack.getAllEnchantments().getOrDefault(Enchantments.SHARPNESS, 0),
                            "Stored bulk level during durability read");
                }
                return super.getInt(key);
            }
        }
        CompoundTag original = stack.getTag();
        DurabilityTag tag = new DurabilityTag();
        tag.merge(original);
        stack.setTag(tag);
        try {
            tag.armed = true;
            helper.assertTrue(LightwardSet.isBroken(stack) && tag.reads == 1, "Durability provider was queried");
        } finally {
            tag.armed = false;
            stack.setTag(original);
        }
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
        var tick = new LivingEvent.LivingTickEvent(player);
        player.tickCount = 19;
        LoverAxeEvents.tick(tick);
        equal(helper, 4, descent(player), "No change between one-second boundaries");
        player.tickCount = 20;
        LoverAxeEvents.tick(tick);
        equal(helper, 4.1, descent(player), "Holding the axe increases Descent once");
        player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        player.tickCount = 40;
        LoverAxeEvents.tick(tick);
        equal(helper, 4, descent(player), "Descent fades after unequipping");
        restored.tickCount = 20;
        restored.getAttribute(MaledictAttributes.DESCENT.get()).setBaseValue(0.05);
        LoverAxeEvents.tick(new LivingEvent.LivingTickEvent(restored));
        equal(helper, 0, descent(restored), "A non-player with external Descent decays to zero");
        helper.succeed();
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
        player.getAttributes().addTransientAttributeModifiers(axe.getAttributeModifiers(EquipmentSlot.MAINHAND));
        return player;
    }

    private static double descent(LivingEntity entity) {
        return entity.getAttribute(MaledictAttributes.DESCENT.get()).getBaseValue();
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
}
