package org.brahypno.maledict.common.item.weapon.incursus;

import com.sammy.malum.registry.common.MalumDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.registry.MaledictItems;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class IncursusAbsorptionTest {
    @GameTest(template = "test_empty", batch = "incursus_absorption")
    public static void eldritchAbsorptionFollowsTheEntityUntilSpent(GameTestHelper helper) {
        var attacker = helper.spawn(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        attacker.setNoAi(true);
        var victim = helper.spawn(EntityType.COW, new BlockPos(3, 2, 1));
        victim.setNoAi(true);
        victim.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);
        victim.setHealth(200);
        ItemStack blade = MaledictItems.INCURSUS_BLADE.get().getDefaultInstance();
        IncursusBladeItem.setStat(blade, IncursusBladeItem.ELDRITCH_ABSORPTION, 7);
        attacker.setItemSlot(EquipmentSlot.MAINHAND, blade);
        attacker.tick();
        expectAbsorption(helper, attacker, 0, 0, "Equipping the blade");
        var damageType = helper.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(MalumDamageTypes.SCYTHE_MELEE);
        var source = new DamageSource(damageType, attacker);
        victim.hurt(source, 20);
        expectAbsorption(helper, attacker, 1.4F, 1.4F, "Converting 7% of 20 damage");
        attacker.setAbsorptionAmount(0);
        attacker.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(1);
        attacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100));
        attacker.setAbsorptionAmount(5);
        victim.invulnerableTime = 0;
        victim.hurt(source, 60);
        expectAbsorption(helper, attacker, 7, 7, "Existing absorption counts toward the blade's grant cap");
        IncursusBladeItem.setStat(blade, IncursusBladeItem.ELDRITCH_ABSORPTION, 3);
        victim.invulnerableTime = 0;
        victim.hurt(source, 60);
        expectAbsorption(helper, attacker, 7, 7, "A weaker blade leaves previously earned absorption intact");
        attacker.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        attacker.tick();
        expectAbsorption(helper, attacker, 7, 7, "Unequipping the blade");
        attacker.hurt(attacker.damageSources().magic(), 6);
        expectAbsorption(helper, attacker, 1, 6, "Taking six damage spends five ordinary points and one reserve point");
        attacker.removeEffect(MobEffects.ABSORPTION);
        attacker.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(0);
        expectAbsorption(helper, attacker, 1, 1, "Removing ordinary capacity");

        var restored = EntityType.ZOMBIE.create(helper.getLevel());
        restored.load(attacker.saveWithoutId(new CompoundTag()));
        expectAbsorption(helper, restored, 1, 1, "Saving and loading the unspent reserve");

        attacker.setAbsorptionAmount(0);
        attacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100));
        expectAbsorption(helper, attacker, 4, 4, "Ordinary absorption granted in the same tick after depletion");
        attacker.removeEffect(MobEffects.ABSORPTION);
        expectAbsorption(helper, attacker, 0, 0, "Removing the new effect cannot bring back spent reserve");

        checkLimitedCapacity(helper, attacker);
        checkPlayerClone(helper);
        attacker.discard();
        victim.discard();
        helper.succeed();
    }

    private static void checkLimitedCapacity(GameTestHelper helper, LivingEntity attacker) {
        var maximum = attacker.getAttribute(Attributes.MAX_ABSORPTION);
        maximum.setBaseValue(10);
        maximum.addTransientModifier(new AttributeModifier(ResourceLocation.parse("maledict:test/half_absorption"),
                -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        attacker.setAbsorptionAmount(4);
        IncursusEldritchAbsorption.grant(attacker, 100, 7);
        expectAbsorption(helper, attacker, 6, 6, "A capacity multiplier allows only two of three requested points");
        attacker.setAbsorptionAmount(0);
        expectAbsorption(helper, attacker, 0, 5, "Depleting the reserve leaves other attribute modifiers intact");
    }

    private static void checkPlayerClone(GameTestHelper helper) {
        var original = helper.makeMockPlayer(GameType.SURVIVAL);
        IncursusEldritchAbsorption.grant(original, 50, 8);
        expectAbsorption(helper, original, 4, 4, "A player can earn absorption");
        var endReturn = helper.makeMockPlayer(GameType.SURVIVAL);
        IncursusEldritchAbsorption.onPlayerClone(new PlayerEvent.Clone(endReturn, original, false));
        expectAbsorption(helper, endReturn, 4, 4, "Returning from the End copies unspent reserve");
        var respawn = helper.makeMockPlayer(GameType.SURVIVAL);
        IncursusEldritchAbsorption.onPlayerClone(new PlayerEvent.Clone(respawn, original, true));
        expectAbsorption(helper, respawn, 0, 0, "Death does not copy the reserve");
    }

    private static void expectAbsorption(GameTestHelper helper, LivingEntity entity, float amount, float maximum,
                                         String context) {
        helper.assertTrue(Math.abs(entity.getAbsorptionAmount() - amount) < 0.001F
                        && Math.abs(entity.getMaxAbsorption() - maximum) < 0.001F,
                context + ": expected " + amount + "/" + maximum + ", got "
                        + entity.getAbsorptionAmount() + "/" + entity.getMaxAbsorption());
    }
}
