package org.brahypno.maledict.compat.goety;

import com.Polarice3.Goety.api.entities.ally.IServant;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.entities.projectiles.SoulBolt;
import com.Polarice3.Goety.common.events.spell.GoetyEventFactory;
import com.Polarice3.Goety.utils.MobUtil;
import com.Polarice3.Goety.utils.SEHelper;
import com.Polarice3.Goety.utils.TotemFinder;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.item.curio.midheaven.LunarReflection;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

final class ReflectedVolley implements LunarReflection.Cast {
    private final ServerPlayer player;
    private final ServerLevel level;
    private final List<Projectile> originals;
    private final LivingEntity aim;

    ReflectedVolley(ServerPlayer player, List<Projectile> originals) {
        this.player = player;
        this.level = player.serverLevel();
        this.originals = originals;
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(48));
        var hit = ProjectileUtil.getEntityHitResult(player, eye, end, new AABB(eye, end).inflate(1),
                entity -> entity instanceof LivingEntity living && living.isPickable() && legal(living), 48 * 48);
        aim = hit != null && clear(eye, hit.getLocation()) ? (LivingEntity) hit.getEntity() : null;
    }

    private boolean legal(LivingEntity target) {
        return target != null && target.isAlive() && target.level() == level && player.canAttack(target)
                && !target.isSpectator() && !MobUtil.areAllies(player, target)
                && (!(target instanceof Player other) || !other.isCreative() && player.canHarmPlayer(other));
    }

    private boolean clear(Vec3 start, Vec3 end) {
        return level.hasChunksAt(BlockPos.containing(start), BlockPos.containing(end))
                && level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }

    @Override
    public boolean fromShadow(Vec3 origin, int cost) {
        return aim != null && launch(origin, aim, cost, 0.75F);
    }

    @Override
    public int fromServants(int limit, int cost) {
        if (cost > SEHelper.getSoulAmountInt(player)) return 0;
        var servants = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32),
                mob -> mob instanceof IServant servant && mob.isAlive() && player.distanceToSqr(mob) <= 32 * 32
                        && servant.getMasterOwner() == player && legal(mob.getTarget())
                        && mob.distanceToSqr(mob.getTarget()) <= 24 * 24);
        servants.sort(Comparator.comparing((Mob mob) -> mob.getTarget() != aim)
                .thenComparingDouble(mob -> mob.distanceToSqr(player)));
        int used = 0;
        for (Mob mob : servants) {
            if (launch(mob.getEyePosition(), mob.getTarget(), cost, 0.5F) && ++used == limit) break;
        }
        return used;
    }

    private boolean launch(Vec3 origin, LivingEntity target, int cost, float factor) {
        if (!legal(target) || cost > SEHelper.getSoulAmountInt(player)) return false;
        Vec3 end = target.getBoundingBox().getCenter();
        if (origin.distanceToSqr(end) < 1.0E-6 || !clear(origin, end)) return false;
        Vec3 direction = end.subtract(origin).normalize();
        List<Projectile> copies = new ArrayList<>();
        for (Projectile shot : originals) {
            Vec3 heading = direction;
            if (shot instanceof AbstractArrow && !shot.isNoGravity()) {
                double speed = shot.getDeltaMovement().length();
                if (speed < 1.0E-5) return false;
                double ticks = origin.distanceTo(end) / speed;
                heading = end.add(0, 0.025 * ticks * Math.max(0, ticks - 1), 0).subtract(origin).normalize();
            }
            Quaternionf rotation = new Quaternionf().rotationTo(player.getLookAngle().toVector3f(), heading.toVector3f());
            Vec3 offset = shot.position().subtract(originals.get(0).position());
            Vec3 start = origin.add(new Vec3(rotation.transform(offset.toVector3f())));
            if (offset.lengthSqr() > 0 && (!clear(origin, start) || !clear(start, end))) return false;
            Projectile copy;
            try {
                copy = copy(shot, start, rotation, heading, factor);
            } catch (RuntimeException failure) {
                LogUtils.getLogger().warn("Could not reproduce {} for Lunar Midheaven", shot.getType(), failure);
                return false;
            }
            if (copy == null) return false;
            copies.add(copy);
        }
        boolean committed = false;
        try {
            for (Projectile shot : copies) {
                if (!level.addFreshEntity(shot) || shot.isRemoved()) return false;
            }
            if (cost > 0 && !pay(cost)) return false;
            committed = true;
        } finally {
            if (!committed) copies.stream().filter(Entity::isAddedToWorld).forEach(Entity::discard);
        }
        level.sendParticles(factor == 0.5F ? ParticleTypes.END_ROD : ParticleTypes.SQUID_INK,
                origin.x, origin.y, origin.z, 12, 0.25, 0.35, 0.25, 0.02);
        return true;
    }

    private boolean pay(int cost) {
        // decreaseSouls would reapply the discount. Validate the loss event
        // before committing so a veto or changed price cannot leave a partial debit.
        if (GoetyEventFactory.onSoulEnergyLoss(player, cost) != cost || !SEHelper.getSoulsAmount(player, cost)) {
            return false;
        }
        if (SEHelper.getSEActive(player)) {
            if (!SEHelper.decreaseSESouls(player, cost)) return false;
            SEHelper.sendSEUpdatePacket(player);
        } else {
            var totem = TotemFinder.FindTotem(player);
            if (ITotem.currentSouls(totem) < cost) return false;
            ITotem.decreaseSouls(totem, cost);
        }
        return true;
    }

    private Projectile copy(Projectile shot, Vec3 origin, Quaternionf rotation, Vec3 direction, float factor) {
        if (!(shot.getType().create(level) instanceof Projectile copy) || copy.getClass() != shot.getClass()) return null;
        CompoundTag data = shot.saveWithoutId(new CompoundTag());
        data.remove("UUID");
        data.remove("Passengers");
        copy.load(data);
        copy.setOwner(player);
        copy.getPersistentData().putFloat(GoetyEvents.FACTOR, factor);
        Vec3 motion = new Vec3(rotation.transform(shot.getDeltaMovement().toVector3f()));
        Vec3 forward = motion.lengthSqr() > 1.0E-8 ? motion.normalize() : direction;
        if (copy instanceof AbstractHurtingProjectile bolt && shot instanceof AbstractHurtingProjectile source) {
            var power = rotation.transform(new Vec3(source.xPower, source.yPower, source.zPower).toVector3f());
            bolt.xPower = power.x;
            bolt.yPower = power.y;
            bolt.zPower = power.z;
        }
        if (copy instanceof SoulBolt bolt && shot instanceof SoulBolt source) bolt.setNecro(source.isNecro());
        copy.setPos(origin);
        copy.setDeltaMovement(motion);
        copy.setYRot((float) Math.toDegrees(Math.atan2(forward.x, forward.z)));
        copy.setXRot((float) Math.toDegrees(Math.atan2(forward.y, forward.horizontalDistance())));
        copy.setOldPosAndRot();
        var box = copy.getBoundingBox();
        if (!level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ),
                BlockPos.containing(box.maxX, box.maxY, box.maxZ))) return null;
        return level.noCollision(copy, box) ? copy : null;
    }
}
