package org.brahypno.maledict.common.entity.demiurge;

import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.changelib.DamageHelper.DamageOptions;
import org.brahypno.changelib.DamageHelper.DamageProbe;
import org.brahypno.maledict.config.MaledictConfig;

/**
 * Configurable proportional damage; the same final amount applies to players and other living targets.
 */
public final class DemiurgeDifficulty {
    public static float maxHealth(Difficulty difficulty) {
        double multiplier = switch (difficulty) {
            case PEACEFUL, EASY -> 1.0D;
            case NORMAL -> 1.5D;
            case HARD -> 2.0D;
        };
        return (float) (MaledictConfig.DEMIURGE_BASE_MAX_HEALTH.get() * multiplier);
    }

    public static float damage(double base, Difficulty difficulty) {
        double multiplier = switch (difficulty) {
            case PEACEFUL -> 0;
            case EASY -> MaledictConfig.DEMIURGE_EASY_DAMAGE_MULTIPLIER.get();
            case NORMAL -> MaledictConfig.DEMIURGE_NORMAL_DAMAGE_MULTIPLIER.get();
            case HARD -> MaledictConfig.DEMIURGE_HARD_DAMAGE_MULTIPLIER.get();
        };
        return (float) (base * multiplier);
    }

    public static DamageSource source(DamageSource original) {
        // NeoForge's IScalingFunction.DEFAULT still consults this hook in Player#hurt.
        // Preserve damage type tags and attribution while skipping the second scaling pass.
        return new DamageSource(original.typeHolder(), original.getDirectEntity(), original.getEntity(), original.sourcePositionRaw()) {
            @Override
            @SuppressWarnings("deprecation")
            public boolean scalesWithDifficulty() {return false;}
        };
    }

    public static boolean hurt(LivingEntity victim, DamageSource original, double base) {
        return hurt(victim, original, base, victim.level().getDifficulty());
    }

    static boolean hurt(LivingEntity victim, DamageSource original, double base, Difficulty difficulty) {
        // The caller merges overlapping body contacts; ChangeLib owns delivery
        // and cooldown handling without a separate i-frame filter here.
        float amount = damage(base, difficulty);
        if (amount <= 0)
            return false;
        DamageSource source = source(original);
        return switch (difficulty) {
            case EASY -> DamageProbe.lighterDamageMethod(victim, source, amount, false).totalDealt() > 0;
            case NORMAL -> DamageProbe.mediumDamageMethod(victim, source, amount, false).totalDealt() > 0;
            case HARD -> DamageProbe.finalDamageMethod(victim, source, amount, DamageOptions.finalNoRemove(), false).totalDealt() > 0;
            case PEACEFUL -> false;
        };
    }

    private DemiurgeDifficulty() {}
}
