package org.brahypno.maledict.common.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import org.brahypno.changelib.mixin.RemovalInternals.LevelAccess;

/** Exercise the real manager callback, including release of the old ledger binding. */
public final class BossUnload {
    private BossUnload() {}

    public static void unload(Entity entity) {
        if (entity.isRemoved()) return;
        if (!entity.isAddedToWorld()) {
            entity.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            return;
        }
        var manager = ((LevelAccess) entity.level()).changelib$entityManager();
        try {
            var method = manager.getClass().getDeclaredMethod("unloadEntity", EntityAccess.class);
            method.setAccessible(true);
            method.invoke(manager, entity);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError("Could not unload boss through the manager", failure);
        }
        if (!entity.isRemoved()) throw new AssertionError("Manager unload rejected");
    }
}
