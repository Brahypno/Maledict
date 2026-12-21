package org.brahypno.maledict.common.effect;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;

// Forge saves CanUpdate. Recover even when the optional spell mod was removed between sessions.
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class StoppedProjectile {
    private static final String KEY = "maledict:paused_shot";

    public static void pause(Projectile shot) {
        shot.getPersistentData().putBoolean(KEY, true);
        shot.canUpdate(false);
    }

    public static void resume(Projectile shot) {
        shot.getPersistentData().remove(KEY);
        shot.canUpdate(true);
    }

    @SubscribeEvent
    public static void restore(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk()
                && event.getEntity() instanceof Projectile shot && shot.getPersistentData().getBoolean(KEY))
            resume(shot);
    }

    private StoppedProjectile() {}
}
