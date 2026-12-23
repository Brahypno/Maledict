package org.brahypno.maledict.common.effect;

import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;

// Freeze only while the owning field exists. Clear stale marks after reloading a chunk.
@EventBusSubscriber(modid = Maledict.MODID)
public final class StoppedProjectile {
    private static final String KEY = "maledict:paused_shot";

    public static void pause(Projectile shot) {
        shot.getPersistentData().putBoolean(KEY, true);
    }

    public static void resume(Projectile shot) {
        shot.getPersistentData().remove(KEY);
    }

    @SubscribeEvent
    public static void restore(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk()
                && event.getEntity() instanceof Projectile shot && shot.getPersistentData().getBoolean(KEY))
            resume(shot);
    }

    private StoppedProjectile() {}

    @SubscribeEvent
    public static void freeze(net.neoforged.neoforge.event.tick.EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof Projectile shot && shot.getPersistentData().getBoolean(KEY))
            event.setCanceled(true);
    }
}
