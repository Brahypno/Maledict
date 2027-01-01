package org.brahypno.maledict.common.item.weapon.lover;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.equipment.lightward.LightwardSet;
import org.brahypno.maledict.registry.MaledictAttributes;

@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class LoverAxeEvents {
    private LoverAxeEvents() {}

    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.tickCount % 20 != 0 || entity.level().isClientSide() || !entity.isAlive())
            return;
        var descent = entity.getAttribute(MaledictAttributes.DESCENT.get());
        if (descent == null)
            return;
        var main = entity.getMainHandItem();
        var off = entity.getOffhandItem();
        boolean holding = main.getItem() instanceof LoverAxeItem && !LightwardSet.isBroken(main)
                          || off.getItem() instanceof LoverAxeItem && !LightwardSet.isBroken(off);
        double previous = descent.getBaseValue();
        if (!holding && previous == 0) return;
        double next = Math.max(0.0D, previous + (holding ? 0.1D : -0.1D));
        if (next != previous)
            descent.setBaseValue(next);
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone event) {
        var health = event.getEntity().getAttribute(Attributes.MAX_HEALTH);
        if (health == null)
            return;
        health.removeModifier(LoverAxeItem.WOUND_ID);
        // End return also clones players; only an actual death clears the wound.
        if (!event.isWasDeath()){
            var oldHealth = event.getOriginal().getAttribute(Attributes.MAX_HEALTH);
            var wound = oldHealth == null ? null : oldHealth.getModifier(LoverAxeItem.WOUND_ID);
            if (wound != null)
                health.addPermanentModifier(wound);
        }
    }
}
