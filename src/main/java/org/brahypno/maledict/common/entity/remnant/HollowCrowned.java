package org.brahypno.maledict.common.entity.remnant;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.brahypno.maledict.common.realm.court.CourtGuard;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;
import org.brahypno.changelib.DamageHelper.DamageStage;
import org.brahypno.changelib.HealthHelper.BossDamage;
import org.brahypno.changelib.HealthHelper.CombatProtection;
import org.brahypno.changelib.HealthHelper.LedgerHealth;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeBossEntity;
import org.brahypno.maledict.registry.MaledictSounds;

import java.util.List;
import java.util.UUID;

public final class HollowCrowned extends CourtGuard implements LedgerHealth.Owner {
    private final LedgerHealth vitality = new LedgerHealth(this);
    private final BossDamage damageBatch = new BossDamage();
    private float legacyHealth = Float.NaN;

    public enum Move {
        IDLE(0, 0), ROAR(24, 12), SWEEP(20, 24), RESONATE(12, 16);

        public final int windup, recovery;

        Move(int windup, int recovery) {
            this.windup = windup;
            this.recovery = recovery;
        }
    }

    private static final EntityDataAccessor<Integer> ACTION =
            SynchedEntityData.defineId(HollowCrowned.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PHASE =
            SynchedEntityData.defineId(HollowCrowned.class, EntityDataSerializers.INT);
    private float heading, loss;
    private boolean pending;
    private int cooldown;

    public HollowCrowned(EntityType<? extends HollowCrowned> type, Level level) {
        super(type, level);
        xpReward = 20;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 320).add(Attributes.ARMOR, 24)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.MOVEMENT_SPEED, 0.24)
                .add(Attributes.ATTACK_DAMAGE, 28).add(Attributes.FOLLOW_RANGE, 16);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, 1, true, false, null));
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ACTION, Move.IDLE.ordinal());
        entityData.define(PHASE, 0);
    }

    public Move move() { return Move.values()[entityData.get(ACTION)]; }
    public int phase() { return entityData.get(PHASE); }

    @Override public boolean ownsLedgerHealth(LedgerHealth candidate) { return candidate == vitality; }

    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        if (level() instanceof ServerLevel server && !vitality.isBound()) {
            float maximum = getMaxHealth();
            float initial = Float.isFinite(legacyHealth) ? Mth.clamp(legacyHealth, 0, maximum) : maximum;
            vitality.bind(server, MaledictEntities.HOLLOW_CROWNED.getId(), DamageStage.D3_STORAGE_WRITE,
                    maximum, initial, () -> Float.POSITIVE_INFINITY);
            dead = vitality.deathConfirmed();
        }
    }

    @Override public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        vitality.releaseOnRemoval();
    }

    @Override public void setUUID(UUID identity) {
        super.setUUID(vitality != null && vitality.isBound() ? vitality.identity() : identity);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (vitality.isBound()) vitality.saveEntityData(tag);
        tag.putFloat("ResonanceLoss", loss);
        tag.putBoolean("ResonancePending", pending);
        tag.putInt("RoarCooldown", cooldown);
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        if (vitality.isBound()) super.setUUID(vitality.identity());
        else legacyHealth = tag.contains("Health", 99) ? tag.getFloat("Health") : Float.NaN;
        super.readAdditionalSaveData(vitality.readEntityData(tag));
        loss = tag.getFloat("ResonanceLoss");
        pending = tag.getBoolean("ResonancePending");
        cooldown = tag.getInt("RoarCooldown");
    }

    @Override public boolean hurt(DamageSource source, float amount) {
        if (vitality.isPaused() || !Float.isFinite(amount) || amount <= 0) return false;
        float before = getHealth();
        boolean hit = super.hurt(source, amount);
        if (!level().isClientSide && isAlive() && hit) {
            loss += Math.max(0, before - getHealth());
            if (loss >= 50) {
                loss %= 50;
                pending = true;
            }
        }
        return hit;
    }

    @Override protected void actuallyHurt(DamageSource source, float amount) {
        if (vitality.isPaused() || isInvulnerableTo(source)) return;
        float resolved = BossDamage.resolve(this, source, CombatProtection.incoming(this, source, amount),
                damage -> getDamageAfterMagicAbsorb(source, getDamageAfterArmorAbsorb(source, damage)));
        if (resolved <= 0 || isDeadOrDying() || isRemoved() || vitality.isPaused()) return;
        damageBatch.beginTick(level().getGameTime());
        float additional = damageBatch.additionalLoss(Math.min(resolved, vitality.maximum() * 0.5F));
        if (additional <= 0) return;
        getCombatTracker().recordDamage(source, additional);
        vitality.commitDamage(additional);
        gameEvent(GameEvent.ENTITY_DAMAGE);
    }

    @Override public void heal(float amount) {
        if (vitality.isPaused() || isRemoved()) return;
        amount = ForgeEventFactory.onLivingHeal(this, amount);
        if (Float.isFinite(amount) && amount > 0 && isAlive())
            vitality.commitHealth(Math.min(vitality.maximum(), getHealth() + amount));
    }

    @Override public void die(DamageSource source) {
        if (!CombatProtection.allowDeath(this) || dead) return;
        super.die(source);
        if (!level().isClientSide) {
            if (dead) vitality.confirmDeath();
            else vitality.commitHealth(1.0F);
        }
    }

    @Override public void tick() {
        // A penetrating write may reach zero outside LivingEntity.hurt.
        if (!level().isClientSide && !dead && !vitality.isPaused() && getHealth() <= 0)
            die(getLastDamageSource() != null ? getLastDamageSource() : damageSources().generic());
        super.tick();
    }

    private List<Mob> followers(LivingEntity target) {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(12), mob ->
                mob.isAlive() && distanceToSqr(mob) <= 144 && mob.canAttack(target)
                        && (mob instanceof MindlessRemnant
                        || mob instanceof WitlessSmith smith && smith.canRallyTo(target)
                        || mob instanceof RuinKeeper keeper && keeper.canRallyTo(target)
                        || mob instanceof VoicelessPriest priest && priest.action() == 0
                        && priest.distanceToSqr(target) <= 256));
    }

    private void face() {
        setYRot(heading);
        setYBodyRot(heading);
        setYHeadRot(heading);
    }

    private void begin(Move move) {
        getNavigation().stop();
        entityData.set(ACTION, move.ordinal());
        entityData.set(PHASE, move.windup);
        face();
    }

    @Override public void customServerAiStep() {
        super.customServerAiStep();
        if (cooldown > 0) cooldown--;
        int phase = phase();
        if (phase != 0) {
            getNavigation().stop();
            face();
            if (phase == 1) {
                resolve(move());
                entityData.set(PHASE, -move().recovery);
            } else {
                entityData.set(PHASE, phase > 0 ? phase - 1 : phase + 1);
                if (phase == -1) entityData.set(ACTION, Move.IDLE.ordinal());
            }
            return;
        }
        if (pending) {
            pending = false;
            heading = getYRot();
            begin(Move.RESONATE);
            return;
        }
        LivingEntity target = getTarget();
        if (target == null || !canAttack(target) || distanceToSqr(target) > 256) {
            getNavigation().stop();
            if (target != null) setTarget(null);
            return;
        }
        Vec3 delta = target.position().subtract(position());
        heading = (float) Math.toDegrees(Mth.atan2(delta.z, delta.x)) - 90;
        face();
        if (hasLineOfSight(target) && cooldown == 0 && !followers(target).isEmpty()) {
            begin(Move.ROAR);
        } else if (delta.lengthSqr() <= 12.25 && hasLineOfSight(target)) {
            begin(Move.SWEEP);
        } else if (getNavigation().isDone() || tickCount % 8 == 0) {
            getNavigation().moveTo(target, 1.1);
        }
    }

    private void resolve(Move move) {
        if (move == Move.ROAR) {
            cooldown = 320;
            playSound(MaledictSounds.HOLLOW_ROAR.get(), 2, 1);
            LivingEntity target = getTarget();
            if (target == null || !canAttack(target) || distanceToSqr(target) > 256) return;
            for (Mob mob : followers(target)) {
                mob.setTarget(target);
                mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160), this);
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160), this);
                ((ServerLevel) level()).sendParticles(ParticleTypes.ANGRY_VILLAGER,
                        mob.getX(), mob.getY(1.1), mob.getZ(), 3, 0.23, 0.08, 0.23, 0);
            }
            return;
        }
        boolean sweep = move == Move.SWEEP;
        playSound(sweep ? MaledictSounds.HOLLOW_SWEEP.get() : MaledictSounds.HOLLOW_RESONATE.get(), 1.6F, 1);
        double radius = sweep ? 3.5 : 5;
        Vec3 forward = Vec3.directionFromRotation(0, heading);
        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(radius))) {
            Vec3 gap = player.position().subtract(position());
            if (!canAttack(player) || gap.lengthSqr() > radius * radius || !hasLineOfSight(player)) continue;
            if (!sweep) {
                player.knockback(1.8, -gap.x, -gap.z);
                // No damage packet accompanies the pulse. Sync the player velocity explicitly.
                player.hurtMarked = true;
            } else if (gap.dot(forward) >= gap.horizontalDistance() * Math.cos(Math.toRadians(75))) {
                doHurtTarget(player);
            }
        }
        if (!sweep) {
            for (int i = 0; i < 48; i++) {
                double angle = Math.PI * i / 24;
                ((ServerLevel) level()).sendParticles(ParticleTypes.CLOUD, getX(), getY(0.58), getZ(),
                        0, Math.cos(angle), -0.2, Math.sin(angle), 0.34);
            }
        }
    }

    @Override public MobType getMobType() { return VicissitudeBossEntity.VICISSITUDE; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return MaledictSounds.HOLLOW_HURT.get(); }
    @Override protected SoundEvent getDeathSound() { return MaledictSounds.HOLLOW_DEATH.get(); }
}
