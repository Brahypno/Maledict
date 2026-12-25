package org.brahypno.maledict.common.entity.vicissitude;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.brahypno.changelib.HealthHelper.LedgerBoss;
import org.brahypno.changelib.HealthHelper.ProtectedBoss;
import org.brahypno.maledict.Maledict;

/** Shared encounter settings for the First Vicissitude and the Demiurge. */
public abstract class VicissitudeBossEntity extends LedgerBoss implements ProtectedBoss {
    public static final MobType VICISSITUDE = new MobType();
    public static final double BASE_MAX_HEALTH = 1000.0D;
    static final ResourceLocation VITALITY_OWNER =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "vicissitude");

    protected VicissitudeBossEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createBossAttributes() {
        return PathfinderMob.createMobAttributes()
                            .add(Attributes.MAX_HEALTH, BASE_MAX_HEALTH)
                            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    public final MobType getMobType() { return VICISSITUDE; }

    @Override
    protected final ResourceLocation vitalityOwner() { return VITALITY_OWNER; }

    @Override
    protected float maximumHitWeight() { return 1.25F; }

    @Override
    protected float getVitalityDamageLimit() { return getVitalityMaximum() * 0.01F; }
}
