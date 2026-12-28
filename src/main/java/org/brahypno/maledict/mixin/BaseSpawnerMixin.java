package org.brahypno.maledict.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.entity.FleshCopperGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Forge spawn events run after this private proximity gate. Fake players are absent from Level.players().
@Mixin(BaseSpawner.class)
abstract class BaseSpawnerMixin {
    @Shadow private int requiredPlayerRange;

    @Inject(method = "isNearPlayer", at = @At("RETURN"), cancellable = true)
    private void maledict$checkGolems(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValue() || requiredPlayerRange <= 0) return;
        Vec3 center = Vec3.atCenterOf(pos);
        if (!level.getEntitiesOfClass(FleshCopperGolem.class, new AABB(pos).inflate(requiredPlayerRange),
                golem -> golem.isAlive() && golem.position().closerThan(center, requiredPlayerRange)).isEmpty()) {
            result.setReturnValue(true);
        }
    }
}
