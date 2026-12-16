package org.brahypno.maledict.common.entity.proliferant;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.registry.MaledictEntities;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class Proliferation {
    private static final String TIME = "MaledictProliferation";
    private static final int STEP = 12000;
    private static final UUID GROWTH = UUID.fromString("5533e628-9722-4e54-b194-62eb954eff95");

    @SubscribeEvent
    public static void natural(MobSpawnEvent.FinalizeSpawn event) {
        Mob mob = event.getEntity();
        if (mob.getType() == EntityType.ZOMBIE && event.getSpawnType() == MobSpawnType.NATURAL
                && BlightedRealm.is(mob.level()) && mob.level().getBiome(mob.blockPosition()).is(BlightedRealm.SALT_FLATS)
                && mob.getRandom().nextInt(4) == 0) {
            mob.getPersistentData().putInt(TIME, 2 * STEP - 1);
        }
    }

    // Max health is already synchronized to tracking clients, including late joiners.
    public static int stage(Zombie zombie) {
        var modifier = zombie.getAttribute(Attributes.MAX_HEALTH).getModifier(GROWTH);
        return modifier == null ? 0 : (int) modifier.getAmount();
    }

    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie) || zombie.getType() != EntityType.ZOMBIE
                || !(zombie.level() instanceof ServerLevel level) || !BlightedRealm.is(level)
                || zombie.isBaby() || !zombie.isAlive()) return;
        var data = zombie.getPersistentData();
        int ticks = Math.min(3 * STEP, data.getInt(TIME) + 1);
        data.putInt(TIME, ticks);
        if (ticks % STEP != 0) return;
        float fraction = zombie.getHealth() / zombie.getMaxHealth();
        if (ticks < 3 * STEP) {
            var health = zombie.getAttribute(Attributes.MAX_HEALTH);
            health.removeModifier(GROWTH);
            health.addPermanentModifier(new AttributeModifier(GROWTH, "Proliferation", ticks / STEP,
                    AttributeModifier.Operation.ADDITION));
            zombie.setHealth(fraction * zombie.getMaxHealth());
            return;
        }
        var result = MaledictEntities.PROLIFERANT.get().create(level);
        if (result == null) return;
        result.copyPosition(zombie);
        result.setCustomName(zombie.getCustomName());
        result.setCustomNameVisible(zombie.isCustomNameVisible());
        result.setNoAi(zombie.isNoAi());
        if (zombie.isPersistenceRequired()) result.setPersistenceRequired();
        result.setHealth(fraction * result.getMaxHealth());
        if (!level.addFreshEntity(result)) return;
        for (var slot : EquipmentSlot.values()) {
            ItemStack stack = zombie.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                zombie.setItemSlot(slot, ItemStack.EMPTY);
                zombie.spawnAtLocation(stack);
            }
        }
        zombie.discard();
    }
}
