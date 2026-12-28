package org.brahypno.maledict.common.item.curio;

import com.Polarice3.Goety.api.entities.IOwned;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import org.brahypno.maledict.compat.irons.Transcendence;

import java.lang.reflect.Method;

final class CompanionOwner {
    private static final boolean GOETY = ModList.get().isLoaded("goety");
    private static final boolean IRONS = ModList.get().isLoaded("irons_spellbooks");

    private CompanionOwner() {}

    static boolean belongsTo(LivingEntity mob, ServerPlayer player) {
        // Bound indirect summons without allocating a visited set per nearby entity.
        Entity current = mob;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (current instanceof Player) return current == player;
            if (current instanceof OwnableEntity pet && pet.getOwnerUUID() != null) {
                if (player.getUUID().equals(pet.getOwnerUUID())) return true;
                current = player.serverLevel().getEntity(pet.getOwnerUUID());
            } else if (current instanceof Vex vex) {
                current = vex.getOwner();
            } else if (GOETY && Goety.ownedBy(current, player)) {
                return true;
            } else if (IRONS) {
                current = Transcendence.MODERN ? ModernIrons.owner(current) : LegacyIrons.owner(current);
            } else {
                return false;
            }
        }
        return false;
    }

    private static final class Goety {
        static boolean ownedBy(Entity entity, Player player) {
            return entity instanceof IOwned owned && (player.getUUID().equals(owned.getOwnerId())
                    || owned.getMasterOwner() == player);
        }
    }

    private static final class ModernIrons {
        static Entity owner(Entity entity) {
            return entity instanceof IMagicSummon summon ? summon.getSummoner() : SummonManager.getOwner(entity);
        }
    }

    // Older Iron's builds expose MagicSummon instead of the compile-time IMagicSummon.
    private static final class LegacyIrons {
        private static final Method SUMMONER = lookup();

        private static Method lookup() {
            try {
                return Class.forName("io.redspace.ironsspellbooks.entity.mobs.MagicSummon").getMethod("getSummoner");
            } catch (ReflectiveOperationException ignored) {
                return null;
            }
        }

        static Entity owner(Entity entity) {
            if (SUMMONER == null || !SUMMONER.getDeclaringClass().isInstance(entity)) return null;
            try {
                return (Entity) SUMMONER.invoke(entity);
            } catch (ReflectiveOperationException ignored) {
                return null;
            }
        }
    }
}
