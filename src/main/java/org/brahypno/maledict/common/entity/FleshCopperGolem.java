package org.brahypno.maledict.common.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.FakePlayer;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.Comparator;
import java.util.UUID;

public final class FleshCopperGolem extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> PATROLLING =
            SynchedEntityData.defineId(FleshCopperGolem.class, EntityDataSerializers.BOOLEAN);
    private Attacker attacker;

    public FleshCopperGolem(EntityType<? extends FleshCopperGolem> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setGuaranteedDrop(EquipmentSlot.MAINHAND);
    }

    public static AttributeSupplier.Builder attributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(PATROLLING, false);
    }

    public boolean isPatrolling() {
        return entityData.get(PATROLLING);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Patrolling", isPatrolling());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(PATROLLING, tag.getBoolean("Patrolling"));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (player.isShiftKeyDown()) {
                entityData.set(PATROLLING, !isPatrolling());
                getNavigation().stop();
                playSound(SoundEvents.COPPER_HIT, 1, isPatrolling() ? 1.4F : 0.7F);
            } else if (getHealth() < getMaxHealth() && player.getMainHandItem().is(MaledictItems.FLESH_COPPER_INGOT.get())) {
                float before = getHealth();
                heal(5);
                if (getHealth() > before) {
                    if (!player.getAbilities().instabuild) player.getMainHandItem().shrink(1);
                    playSound(SoundEvents.IRON_GOLEM_REPAIR, 1, 1.2F);
                }
            } else if (player.getMainHandItem().isEmpty() != getMainHandItem().isEmpty()) {
                var held = getMainHandItem();
                setItemInHand(hand, player.getMainHandItem());
                player.setItemInHand(hand, held);
                attacker = null;
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean playerKill) {
        super.dropCustomDeathLoot(source, looting, playerKill);
        spawnAtLocation(MaledictBlocks.FLESH_COPPER_BLOCK.get());
        spawnAtLocation(Items.CARVED_PUMPKIN);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RandomStrollGoal(this, 0.8, 60, false) {
            @Override
            public boolean canUse() {
                return isPatrolling() && getTarget() == null && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return isPatrolling() && getTarget() == null && super.canContinueToUse();
            }
        });
    }

    private boolean hostile(LivingEntity candidate) {
        return candidate instanceof Enemy && canAttack(candidate) && candidate.isAttackable()
                && hasLineOfSight(candidate);
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
    }

    @Override
    protected void customServerAiStep() {
        if (attacker != null) attacker.charge();
        if (tickCount % 5 == 0) {
            double range = getAttributeValue(Attributes.FOLLOW_RANGE);
            setTarget(level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(range),
                    mob -> distanceToSqr(mob) <= range * range && hostile(mob))
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null));
        }
        var target = getTarget();
        if (target == null || !hostile(target)) return;
        if (attacker == null) attacker = new Attacker((ServerLevel) level());
        getLookControl().setLookAt(target, 30, 30);
        attacker.prepare(getMainHandItem());
        if (!attacker.canReach(target, 0)) {
            if (isPatrolling() && (tickCount % 10 == 0 || getNavigation().isDone())) {
                getNavigation().moveTo(target, 1);
            }
            return;
        }
        getNavigation().stop();
        if (attacker.getAttackStrengthScale(0.5F) < 1) return;
        swing(InteractionHand.MAIN_HAND);
        attacker.attack(target);
        setItemInHand(InteractionHand.MAIN_HAND, attacker.getMainHandItem());
    }

    // FakePlayer.tick is empty. Supply only the cooldown and equipment updates needed by Player.attack.
    private final class Attacker extends FakePlayer {
        private ItemStack equipped = ItemStack.EMPTY;

        Attacker(ServerLevel level) {
            super(level, new GameProfile(UUID.nameUUIDFromBytes(FleshCopperGolem.this.getStringUUID()
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8)), "[CopperGolem]"));
        }

        void charge() {
            tickCount++;
            attackStrengthTicker++;
        }

        void prepare(ItemStack stack) {
            var golem = FleshCopperGolem.this;
            moveTo(golem.getX(), golem.getEyeY() - getEyeHeight(), golem.getZ(), golem.getYHeadRot(), golem.getXRot());
            setItemInHand(InteractionHand.MAIN_HAND, stack);
            if (!ItemStack.matches(stack, equipped)) {
                getAttributes().removeAttributeModifiers(equipped.getAttributeModifiers(EquipmentSlot.MAINHAND));
                getAttributes().addTransientAttributeModifiers(stack.getAttributeModifiers(EquipmentSlot.MAINHAND));
                equipped = stack.copy();
            }
        }

        @Override
        public boolean isAlliedTo(Entity other) {
            return !(other instanceof Enemy) || FleshCopperGolem.this.isAlliedTo(other);
        }
    }
}
