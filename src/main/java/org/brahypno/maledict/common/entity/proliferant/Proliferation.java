package org.brahypno.maledict.common.entity.proliferant;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.brahypno.maledict.common.MaledictTags;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.ossiferous.Ossiferous;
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
        if (event.getSpawnType() == MobSpawnType.NATURAL && mutation(mob) != null
                && BlightedRealm.is(mob.level()) && mob.level().getBiome(mob.blockPosition()).is(MaledictTags.BLIGHT)
                && mob.getRandom().nextInt(4) == 0) {
            mob.getPersistentData().putInt(TIME, 2 * STEP - 1);
        }
    }

    @javax.annotation.Nullable
    public static EntityType<? extends Mob> mutation(Mob mob) {
        var type = mob.getType();
        if (type.is(MaledictTags.OSSIFEROUS_SOURCES)) return MaledictEntities.OSSIFEROUS.get();
        if (type.is(MaledictTags.PROLIFERANT_SOURCES)) return MaledictEntities.PROLIFERANT.get();
        if (type.is(MaledictTags.MANYLIMB_SOURCES)) return MaledictEntities.MANYLIMB.get();
        return null;
    }

    // Max health is already synchronized to tracking clients, including late joiners.
    public static int stage(Mob mob) {
        var modifier = mob.getAttribute(Attributes.MAX_HEALTH).getModifier(GROWTH);
        return modifier == null ? 0 : (int) modifier.getAmount();
    }

    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob)
                || !(mob.level() instanceof ServerLevel level) || !BlightedRealm.is(level)
                || mob.isBaby() || !mob.isAlive()) return;
        var target = mutation(mob);
        if (target == null) return;
        var data = mob.getPersistentData();
        int ticks = Math.min(3 * STEP, data.getInt(TIME) + 1);
        data.putInt(TIME, ticks);
        if (ticks % STEP != 0) return;
        float fraction = mob.getHealth() / mob.getMaxHealth();
        if (ticks < 3 * STEP) {
            var health = mob.getAttribute(Attributes.MAX_HEALTH);
            health.removeModifier(GROWTH);
            health.addPermanentModifier(new AttributeModifier(GROWTH, "Proliferation", ticks / STEP,
                    AttributeModifier.Operation.ADDITION));
            mob.setHealth(fraction * mob.getMaxHealth());
            return;
        }
        Mob result = target.create(level);
        if (result == null) return;
        result.copyPosition(mob);
        if (result instanceof Ossiferous ossiferous) ossiferous.adoptLocalVariant();
        result.setCustomName(mob.getCustomName());
        result.setCustomNameVisible(mob.isCustomNameVisible());
        result.setNoAi(mob.isNoAi());
        if (mob.isPersistenceRequired()) result.setPersistenceRequired();
        result.setHealth(fraction * result.getMaxHealth());
        if (!level.addFreshEntity(result)) return;
        for (var slot : EquipmentSlot.values()) {
            ItemStack stack = mob.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                mob.setItemSlot(slot, ItemStack.EMPTY);
                mob.spawnAtLocation(stack);
            }
        }
        mob.discard();
    }
}
