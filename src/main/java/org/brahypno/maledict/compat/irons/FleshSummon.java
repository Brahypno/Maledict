package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.entity.mobs.goals.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.common.entity.ossiferous.Ossiferous;
import org.brahypno.maledict.common.entity.proliferant.Proliferant;
import org.brahypno.maledict.registry.MaledictEntities;

import java.util.UUID;

public interface FleshSummon extends IMagicSummon, Denial.BoundAlly {
    UUID VITALITY = UUID.fromString("ad8136f1-9e62-4feb-8c26-7bc44c6a41ae");
    UUID MIGHT = UUID.fromString("cdd9c543-a200-46a2-b5e5-a2034a6fc5e0");

    static void strengthen(Monster mob, FleshFormation.Growth growth) {
        if (growth.health() == 0 && growth.attack() == 0) return;
        // Feeding updates the Proliferant's base values. Persist the cast bonuses independently.
        mob.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
                VITALITY, "Command Flesh vitality", growth.health(), AttributeModifier.Operation.MULTIPLY_BASE));
        mob.getAttribute(Attributes.ATTACK_DAMAGE).addPermanentModifier(new AttributeModifier(
                MIGHT, "Command Flesh might", growth.attack(), AttributeModifier.Operation.MULTIPLY_BASE));
        mob.setHealth(mob.getMaxHealth());
    }

    RegistryObject<EntityType<Proliferant>> MELEE = MaledictEntities.ENTITY_TYPES.register("bound_proliferant",
            () -> EntityType.Builder.<Proliferant>of(BoundProliferant::new, MobCategory.CREATURE)
                    .sized(.94F, 2.05F).clientTrackingRange(8).noSummon().build("bound_proliferant"));
    RegistryObject<EntityType<Ossiferous>> RANGED = MaledictEntities.ENTITY_TYPES.register("bound_ossiferous",
            () -> EntityType.Builder.<Ossiferous>of(BoundOssiferous::new, MobCategory.CREATURE)
                    .sized(1.35F, 1.65F).clientTrackingRange(8).noSummon().build("bound_ossiferous"));

    static void register(IEventBus bus) {
        bus.addListener(FleshSummon::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(MELEE.get(), Proliferant.attributes().build());
        event.put(RANGED.get(), Ossiferous.attributes().build());
    }

    @Override
    default Entity getSummoner() {
        // Iron only maintains its owner map in server worlds.
        return ((Entity) this).level().isClientSide ? null : IMagicSummon.super.getSummoner();
    }

    default void bind(Monster mob, GoalSelector goals, GoalSelector targets) {
        // Keep the species' combat goals, never its player hunting or cannibal targeting.
        targets.removeAllGoals(goal -> true);
        goals.addGoal(2, new GenericFollowOwnerGoal(mob, this::getSummoner, 1.2, 10, 4, false, 25));
        targets.addGoal(1, new GenericOwnerHurtByTargetGoal(mob, this::getSummoner));
        targets.addGoal(2, new GenericOwnerHurtTargetGoal(mob, this::getSummoner));
        targets.addGoal(3, new GenericCopyOwnerTargetGoal(mob, this::getSummoner));
        targets.addGoal(4, new GenericHurtByTargetGoal(mob, mob::isAlliedTo));
        targets.addGoal(5, new GenericProtectOwnerTargetGoal(mob, this::getSummoner));
    }

    // Iron's single-summon helper sends a chat message for each discarded mob.
    // Release both manager entries silently for a group, and keep unloaded entities tracked.
    default void release(Entity mob) {
        var reason = mob.getRemovalReason();
        if (!mob.level().isClientSide && reason != null && reason.shouldDestroy()) {
            SummonManager.removeSummon(mob);
            SummonManager.stopTrackingExpiration(mob);
        }
    }

    @Override
    default void onUnSummon() {
        var mob = (Monster) this;
        if (mob.level() instanceof ServerLevel world && !mob.isRemoved()) {
            world.sendParticles(ParticleTypes.CRIMSON_SPORE, mob.getX(), mob.getY() + .8, mob.getZ(), 36, .4, .75, .4, .06);
            mob.discard();
        }
    }

    final class BoundProliferant extends Proliferant implements FleshSummon {
        @Override protected boolean accelerated() { return Denial.hasted(this); }

        BoundProliferant(EntityType<? extends Proliferant> type, Level level) {
            super(type, level);
            xpReward = 0;
            setPersistenceRequired();
        }

        @Override protected void registerGoals() {
            super.registerGoals();
            bind(this, goalSelector, targetSelector);
        }

        @Override public boolean isAlliedTo(Entity other) {return super.isAlliedTo(other) || isAlliedHelper(other);}
        @Override public boolean hurt(DamageSource source, float amount) {return !shouldIgnoreDamage(source) && super.hurt(source, amount);}
        @Override protected boolean shouldDropLoot() {return false;}
        @Override public boolean isPreventingPlayerRest(Player player) {return false;}
        @Override public void die(DamageSource source) {onDeathHelper(); super.die(source);}
        @Override public void onRemovedFromWorld() {release(this); super.onRemovedFromWorld();}
    }

    final class BoundOssiferous extends Ossiferous implements FleshSummon {
        @Override
        protected float spikeDamage() {
            var bonus = getAttribute(Attributes.ATTACK_DAMAGE).getModifier(MIGHT);
            return super.spikeDamage() * (bonus == null ? 1 : 1 + (float) bonus.getAmount());
        }

        @Override public boolean spikePassesThrough(Entity other) {return isAlliedTo(other);}

        @Override protected boolean accelerated() { return Denial.hasted(this); }

        BoundOssiferous(EntityType<? extends Ossiferous> type, Level level) {
            super(type, level);
            xpReward = 0;
            setPersistenceRequired();
        }

        @Override protected void registerGoals() {
            super.registerGoals();
            bind(this, goalSelector, targetSelector);
        }

        @Override public boolean isAlliedTo(Entity other) {return super.isAlliedTo(other) || isAlliedHelper(other);}
        @Override public boolean hurt(DamageSource source, float amount) {return !shouldIgnoreDamage(source) && super.hurt(source, amount);}
        @Override protected boolean shouldDropLoot() {return false;}
        @Override public boolean isPreventingPlayerRest(Player player) {return false;}
        @Override public void die(DamageSource source) {onDeathHelper(); super.die(source);}
        @Override public void onRemovedFromWorld() {release(this); super.onRemovedFromWorld();}
    }
}
