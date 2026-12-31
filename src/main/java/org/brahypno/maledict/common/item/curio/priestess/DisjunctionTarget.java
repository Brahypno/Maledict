package org.brahypno.maledict.common.item.curio.priestess;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;

public final class DisjunctionTarget {
    private static final int RANGE = 20;

    private static LivingEntity body(Entity hit) {
        Entity root = hit instanceof PartEntity<?> part ? part.getParent() : hit;
        return root instanceof LivingEntity living ? living : null;
    }

    private static boolean eligible(LivingEntity caster, LivingEntity body) {
        return body != null && body != caster && !(body instanceof SoulEchoEntity)
                && body.isAlive() && !body.isSpectator() && !caster.isAlliedTo(body);
    }

    public static LivingEntity pick(LivingEntity caster) {
        Vec3 eye = caster.getEyePosition();
        Vec3 end = caster.pick(RANGE, 1, false).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(caster, eye, end,
                caster.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
                entity -> entity.isPickable() && eligible(caster, body(entity)), eye.distanceToSqr(end));
        if (hit == null)
            return null;
        LivingEntity target = body(hit.getEntity());
        // The block-clipped ray already established sight to the part. The parent can be hidden.
        if (hit.getEntity() instanceof PartEntity<?>)
            return target;
        return caster.distanceToSqr(target) <= RANGE * RANGE && caster.hasLineOfSight(target) ? target : null;
    }

    public static boolean inReach(LivingEntity caster, LivingEntity target) {
        if (!eligible(caster, target))
            return false;
        if (caster.distanceToSqr(target) <= RANGE * RANGE)
            return true;
        var parts = target.getParts();
        if (parts != null) {
            Vec3 eye = caster.getEyePosition();
            for (var part : parts)
                if (part.isPickable() && part.getBoundingBox().distanceToSqr(eye) <= RANGE * RANGE)
                    return true;
        }
        return false;
    }
}
