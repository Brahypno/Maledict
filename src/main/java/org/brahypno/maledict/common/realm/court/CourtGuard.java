package org.brahypno.maledict.common.realm.court;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public abstract class CourtGuard extends Monster {
    protected CourtGuard(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override public void remove(RemovalReason reason) {
        super.remove(reason);
        // Forge's leave event only covers tracked sections. Check the actual removal after protection hooks.
        CourtSpawns.release(this);
    }
}
