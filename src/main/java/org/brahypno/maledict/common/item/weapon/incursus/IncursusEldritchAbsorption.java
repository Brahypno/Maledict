package org.brahypno.maledict.common.item.weapon.incursus;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.brahypno.maledict.Maledict;

/** The entity's permanent modifier stores the unspent absorption earned by Eldritch infusion. */
@EventBusSubscriber(modid = Maledict.MODID)
public final class IncursusEldritchAbsorption {
    private static final ResourceLocation RESERVE_ID =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "incursus_blade/eldritch_reserve");

    private IncursusEldritchAbsorption() {}

    static void grant(LivingEntity entity, float damage, double eldritchLevel) {
        float current = entity.getAbsorptionAmount();
        double gain = Math.min(eldritchLevel - current, damage * (eldritchLevel / 100.0));
        addReserve(entity, current, gain);
    }

    private static void addReserve(LivingEntity entity, float current, double gain) {
        if (!Float.isFinite(current) || current < 0 || !(gain > 0)) {
            return;
        }
        AttributeInstance maximum = entity.getAttribute(Attributes.MAX_ABSORPTION);
        if (maximum == null) {
            return;
        }

        float next = (float) Math.min(Float.MAX_VALUE, current + gain);
        if (next <= current) {
            return;
        }
        double reserve = Math.min(reserve(maximum), current);
        float previousMaximum = entity.getMaxAbsorption();
        double added = (double) next - current;
        setReserve(maximum, reserve + added);
        float expandedMaximum = entity.getMaxAbsorption();
        if (expandedMaximum < next) {
            double allowed = expandedMaximum - (double) current;
            double scale = additiveScale(maximum);
            if (scale < 1) {
                // Each point earned needs one point of room but adds only 'scale' points of capacity.
                allowed = Math.min(allowed, (previousMaximum - (double) current) / (1 - scale));
            }
            next = (float) (current + allowed);
            added = (double) next - current;
            setReserve(maximum, reserve + Math.max(0, added));
            if (!(added > 0) || entity.getMaxAbsorption() < next) {
                setReserve(maximum, reserve);
                return;
            }
        }

        entity.setAbsorptionAmount(next);
        double gained = Math.max(0, (double) entity.getAbsorptionAmount() - current);
        if (gained < added) {
            setReserve(maximum, Math.min(reserve + gained, entity.getAbsorptionAmount()));
        }
    }

    /** The slope of vanilla MAX_ABSORPTION with respect to an ADD_VALUE modifier. */
    private static double additiveScale(AttributeInstance maximum) {
        double baseScale = 1.0;
        double totalScale = 1.0;
        for (AttributeModifier modifier : maximum.getModifiers()) {
            switch (modifier.operation()) {
                case ADD_VALUE -> { }
                case ADD_MULTIPLIED_BASE -> baseScale += modifier.amount();
                case ADD_MULTIPLIED_TOTAL -> totalScale *= 1.0 + modifier.amount();
            }
        }
        return baseScale * totalScale;
    }

    /** Called after the vanilla setter. Ordinary absorption is spent before the reserve. */
    public static void trimReserve(LivingEntity entity) {
        if (entity.level().isClientSide() || !entity.getAttributes().hasModifier(Attributes.MAX_ABSORPTION, RESERVE_ID)) {
            return;
        }
        AttributeInstance maximum = entity.getAttribute(Attributes.MAX_ABSORPTION);
        float current = entity.getAbsorptionAmount();
        if (Float.isFinite(current) && current < reserve(maximum)) {
            setReserve(maximum, current);
        }
    }

    private static double reserve(AttributeInstance maximum) {
        AttributeModifier modifier = maximum.getModifier(RESERVE_ID);
        return modifier == null ? 0 : modifier.amount();
    }

    private static void setReserve(AttributeInstance maximum, double amount) {
        if (amount == reserve(maximum)) {
            return;
        }
        if (amount > 0) {
            maximum.addOrReplacePermanentModifier(
                    new AttributeModifier(RESERVE_ID, amount, AttributeModifier.Operation.ADD_VALUE));
        } else {
            maximum.removeModifier(RESERVE_ID);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        // Vanilla only copies the base attributes. Carry the unspent reserve across the End return.
        if (event.isWasDeath()) {
            return;
        }
        var original = event.getOriginal();
        AttributeInstance maximum = original.getAttribute(Attributes.MAX_ABSORPTION);
        if (maximum != null) {
            var player = event.getEntity();
            addReserve(player, player.getAbsorptionAmount(), Math.min(reserve(maximum), original.getAbsorptionAmount()));
        }
    }
}
