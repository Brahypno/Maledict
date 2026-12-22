package org.brahypno.maledict.registry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.brahypno.maledict.Maledict;

/**
 * 本模组的声音事件。
 *
 * <p>事件 id 带点号（{@code music.vicissitude.phase_one}）没问题，原版自己就是
 * {@code music.game} / {@code music.credits}。
 *
 * <p><b>必须用 {@link SoundEvent#createVariableRangeEvent}</b>：定长事件默认只有 16 格半径，
 * 虽然音乐走 {@code Attenuation.NONE} 不吃距离衰减，但语义上它就该是可变距离的。
 *
 * <p>对应的 {@code assets/maledict/sounds.json} 与两个 .ogg 是手写/转码进来的，
 * **不在 `src/generated` 里，不要交给 runData**。改文件名就得同时改 sounds.json 和这里。
 */
public final class MaledictSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, Maledict.MODID);

    /**
     * 一阶段（高位圣像）：人声圣咏，126 秒，不循环。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> VICISSITUDE_MUSIC_PHASE_ONE =
            register("music.vicissitude.phase_one");
    /**
     * 二阶段（前倾的执行者）：《骷髅之舞》去掉引子后的部分，374 秒，循环。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> VICISSITUDE_MUSIC_PHASE_TWO =
            register("music.vicissitude.phase_two");

    public static final DeferredHolder<SoundEvent, SoundEvent> RAVEN_AMBIENT =
            register("entity.raven.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAVEN_HURT =
            register("entity.raven.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAVEN_DEATH =
            register("entity.raven.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAVEN_STEP =
            register("entity.raven.step");
    public static final DeferredHolder<SoundEvent, SoundEvent> RAVEN_FLY =
            register("entity.raven.fly");

    /**
     * 神侵恶刃：脱手（Rebound 投掷）。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> INCURSUS_BLADE_THROW =
            register("item.incursus_blade.throw");
    /**
     * 神侵恶刃：收回（飞镰掉头回手的那一刻）。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> INCURSUS_BLADE_RECALL =
            register("item.incursus_blade.recall");
    /**
     * 神侵恶刃：飞腾（Ascension 起跳旋斩）。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> INCURSUS_BLADE_ASCENSION =
            register("item.incursus_blade.ascension");
    /**
     * 神侵恶刃：攻击（每次挥砍）。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> INCURSUS_BLADE_SLASH =
            register("item.incursus_blade.slash");
    /**
     * 神侵恶刃：暴击（一次挥砍里至少打出一个暴击时补一层）。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> INCURSUS_BLADE_CRIT =
            register("item.incursus_blade.crit");

    /**
     * 雕像苏醒时的那声怒吼，5 秒时间线里在 64 tick 处响起，也是它每次咆哮攻击的音。
     */
    public static final DeferredHolder<SoundEvent, SoundEvent> DEMIURGE_AWAKENING_ROAR =
            register("entity.demiurge.awakening_roar");

    /** 孳疮者：开锁。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> CANKERBRINGER_UNLOCK =
            register("item.cankerbringer.unlock");
    /** 孳疮者：装填。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> CANKERBRINGER_PRIME =
            register("item.cankerbringer.prime");
    /** 孳疮者：发射。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> CANKERBRINGER_FIRE =
            register("item.cankerbringer.fire");
    /** 孳疮者：上锁。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> CANKERBRINGER_LOCK =
            register("item.cankerbringer.lock");

    public static final DeferredHolder<SoundEvent, SoundEvent> TOWER_OPEN = register("item.pitch_black_tower.open");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOWER_CHANNEL = register("item.pitch_black_tower.channel");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOWER_CONTACT = register("item.pitch_black_tower.contact");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOWER_RELEASE = register("item.pitch_black_tower.release");

    public static final DeferredHolder<SoundEvent, SoundEvent> CONGREGATE_AMBIENT = register("entity.congregate.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNAL_AMBIENT = register("entity.carnal.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> CONGREGATE_HURT = register("entity.congregate.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNAL_HURT = register("entity.carnal.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> CONGREGATE_DEATH = register("entity.congregate.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> CARNAL_DEATH = register("entity.carnal.death");

    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_ROAR = register("entity.hollow_crowned.roar");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_SWEEP = register("entity.hollow_crowned.sweep");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_RESONATE = register("entity.hollow_crowned.resonate");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_HURT = register("entity.hollow_crowned.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> HOLLOW_DEATH = register("entity.hollow_crowned.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> KEEPER_GUARD = register("entity.ruin_keeper.guard");
    public static final DeferredHolder<SoundEvent, SoundEvent> KEEPER_BASH = register("entity.ruin_keeper.bash");
    public static final DeferredHolder<SoundEvent, SoundEvent> PRIEST_BELL = register("entity.voiceless_priest.bell");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMITH_AMBIENT = register("entity.witless_smith.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMNANT_AMBIENT = register("entity.mindless_remnant.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> KEEPER_HURT = register("entity.ruin_keeper.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> PRIEST_HURT = register("entity.voiceless_priest.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMITH_HURT = register("entity.witless_smith.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMNANT_HURT = register("entity.mindless_remnant.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> KEEPER_DEATH = register("entity.ruin_keeper.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> PRIEST_DEATH = register("entity.voiceless_priest.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SMITH_DEATH = register("entity.witless_smith.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> REMNANT_DEATH = register("entity.mindless_remnant.death");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, name)));
    }

    private MaledictSounds() {
    }
}
