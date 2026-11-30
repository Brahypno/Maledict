package org.brahypno.maledict.common.item.curio;

/** Suffixes consumed by Malum tooltip helpers and their corresponding language keys. */
public final class CurioEffectKeys {
    public static final String AGE_OF_ENLIGHTENMENT_COOLDOWN = "maledict.age_of_enlightenment.cooldown";
    public static final String AGE_OF_ENLIGHTENMENT_SPIRIT_VOID = "maledict.age_of_enlightenment.spirit_void";
    public static final String AGE_OF_ENLIGHTENMENT_ENLIGHTENMENT = "maledict.age_of_enlightenment.enlightenment";
    public static final String STARWATER_REFLECTION_DEFLECTION = "maledict.starwater_reflection.deflection";
    public static final String STARWATER_REFLECTION_TRACKING = "maledict.starwater_reflection.tracking";
    public static final String EMPEROR_IN_THE_EGGSHELL_WINDOW = "maledict.emperor_in_the_eggshell.window";
    public static final String EMPEROR_IN_THE_EGGSHELL_GUARD = "maledict.emperor_in_the_eggshell.guard";
    public static final String HANGMAN_FOOL_TRAP = "maledict.hangman_fool.trap";
    public static final String HANGMAN_FOOL_REFLECT = "maledict.hangman_fool.reflect";
    public static final String HANGMAN_FOOL_RELAY = "maledict.hangman_fool.relay";
    public static final String HANGMAN_FOOL_RESTRICTIONS = "maledict.hangman_fool.restrictions";
    public static final String HIGH_PRIESTESS_LIFE_MANIFESTATION = "maledict.high_priestess.life_manifestation";
    public static final String HIGH_PRIESTESS_SOUL_DISPLACEMENT = "maledict.high_priestess.soul_displacement";
    public static final String HIGH_PRIESTESS_WOUND_YET_TO_COME = "maledict.high_priestess.wound_yet_to_come";
    public static final String BLESSING_OF_LIFE = "maledict.blessing_of_life";
    public static final String DECAY = "maledict.decay";
    public static final String PACK_BOON = "maledict.pack_boon";
    public static final String RIPENING = "maledict.ripening";
    public static final String ROTTEN_BONE = "maledict.rotten_bone";
    public static final String MELANCHOLIA = "maledict.melancholia";
    public static final String BLISS_DAMAGE = "maledict.bliss.damage";
    public static final String BLISS_FORCED_HIT = "maledict.bliss.forced_hit";
    public static final String FALLEN = "maledict.fallen";

    private CurioEffectKeys() {}

    public static String translationKey(String suffix) {
        return "malum.gui.curio.effect." + suffix;
    }
}
