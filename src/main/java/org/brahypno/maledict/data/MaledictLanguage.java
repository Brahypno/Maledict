package org.brahypno.maledict.data;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.LanguageProvider;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.EffectTooltip;
import org.brahypno.maledict.common.item.curio.CurioEffectKeys;
import org.brahypno.maledict.common.realm.CrystalFire;
import org.brahypno.maledict.common.realm.CrystalForm;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.function.Supplier;

public final class MaledictLanguage extends LanguageProvider {
    private static final String OBELISKS_ENTRY = "void.maledict.obelisks";
    private static final String SOULWOOD_OBELISK_PAGE = OBELISKS_ENTRY + ".soulwood_obelisk";
    private static final String MNEMONIC_OBELISK_PAGE = OBELISKS_ENTRY + ".mnemonic_obelisk";

    private static final String ELEGY_BOW_ENTRY = "void.maledict.elegy_bow";

    private static final String BLEEDING_EYE_ENTRY = "void.maledict.bleeding_eye";
    private static final String HANGMAN_FOOL_PAGE = BLEEDING_EYE_ENTRY + ".hangman_fool";
    private static final String HIGH_PRIESTESS_PAGE = BLEEDING_EYE_ENTRY + ".high_priestess";

    /**
     * 流血之眼正下方第十格的纯正文条目，标题与副标题是作者定的。
     */
    private static final String RIGHT_TO_FALL_ENTRY = "void.maledict.right_to_fall";

    private static final String TOTEMIC_RUNES_CONTINUED_ENTRY = "maledict.totemic_runes_continued";
    private static final String RUNE_OF_SATIATION_ENTRY = "maledict.rune_of_satiation";
    private static final String RUNE_OF_DECAY_ENTRY = "maledict.rune_of_decay";
    private static final String RUNE_OF_THE_PACK_ENTRY = "maledict.rune_of_the_pack";
    private static final String RUNE_OF_RIPENING_ENTRY = "maledict.rune_of_ripening";
    private static final String VOID_RUNEWORKING_ENTRY = "void.maledict.runeworking";
    private static final String RUNE_OF_STAGNANT_EVOLUTION_ENTRY = "void.maledict.rune_of_stagnant_evolution";
    private static final String RUNE_OF_ROTTEN_BONE_ENTRY = "void.maledict.rune_of_rotten_bone";
    private static final String UMBRAL_EXPERIMENT_ENTRY = "void.maledict.umbral_experiment";
    private static final String RUNE_OF_MELANCHOLIA_ENTRY = "void.maledict.rune_of_melancholia";
    private static final String RUNE_OF_BLISS_ENTRY = "void.maledict.rune_of_bliss";
    private static final String RUNE_OF_THE_FALLEN_ENTRY = "void.maledict.rune_of_the_fallen";

    private static final String RITE_ENTRY = "void.maledict.vicissitude_rite";
    private static final String VICISSITUDE_RITE_ID = "vicissitude_rite";
    private static final String GREATER_RITE_ID = "greater_vicissitude_rite";
    private static final String ELDRITCH_RITE_ID = "eldritch_vicissitude_rite";
    private static final String GREATER_ELDRITCH_RITE_ID = "greater_eldritch_vicissitude_rite";

    private static final String SACRIFICE_RITE_ID = "sacrifice_rite";

    /**
     * 牺牲仪式的键名。键值（各语言的文案）是作者写的，别动；键名按 Malum 的灵魂木惯例带 {@code corrupt}，
     * 这样 {@code RiteEntryObject} 与 {@code SpiritRiteRecipePage} 会自动画灵魂木那一套。
     * 页面文本键是短名，{@code SpiritRiteTextPage} 与 {@code HeadlineTextItemPage} 共用它。
     */
    private static final String SACRIFICE_RITE_ENTRY = "maledict.corrupt_sacrifice_rite";
    private static final String SACRIFICE_RITE_PAGE = "corrupt_sacrifice_rite";

    /**
     * 拘魂仪式在坠光秘典里的条目与两页仪式正文（灵魂木附加、符文木解除）。
     */
    private static final String SOULBINDING_RITE_ENTRY = "void.maledict.soulbinding_rite";
    private static final String SOULBINDING_ATTACH_PAGE = "corrupt_maledict_soulbinding_rite";
    private static final String SOULBINDING_RELEASE_PAGE = "maledict_soulbinding_rite";

    private static final String ASHEN_SULFUR_ENTRY = "void.maledict.ashen_sulfur";
    private static final String GLOAM_ANTIMONY_ENTRY = "void.maledict.gloam_antimony";
    private static final String LUMENFALL_BISMUTH_ENTRY = "void.maledict.lumenfall_bismuth";
    private static final String LUMENFALL_BISMUTH_STUDY_ENTRY = "void.maledict.lumenfall_bismuth_study";
    private static final String CANKERBRINGER_ENTRY = "void.maledict.cankerbringer";
    private static final String PITCH_BLACK_TOWER_ENTRY = "void.maledict.pitch_black_tower";
    private static final String EUTECTIC_ENTRY = "void.maledict.refracted_lead_bismuth_eutectic";
    private static final String LOVER_AXE_ENTRY = "void.maledict.lover_axe";
    private static final String AUFHEBEN_ARMOR_ENTRY = "void.maledict.aufheben_lightward";

    private final boolean chinese;

    public MaledictLanguage(PackOutput output, String locale) {
        super(output, Maledict.MODID, locale);
        chinese = "zh_cn".equals(locale);
    }

    // 译文按中文、英文排列。中文法典正文每 13 个可见字符加一个换行用的空格。
    @Override
    protected void addTranslations() {
        addBlock(MaledictBlocks.AMALGAM, "汞齐", "Amalgam");
        add("block.maledict.amalgam.gold", "金汞齐", "Gold Amalgam");
        add("block.maledict.amalgam.copper", "铜汞齐", "Copper Amalgam");
        add("block.maledict.amalgam.netherite", "下界合金汞齐", "Netherite Amalgam");
        add("block.maledict.amalgam.lumenfall_bismuth", "沉辉铋汞齐", "Lumenfall Bismuth Amalgam");
        add("block.maledict.amalgam.tin", "锡汞齐", "Tin Amalgam");
        add("block.maledict.amalgam.lead", "铅汞齐", "Lead Amalgam");
        add("block.maledict.amalgam.silver", "银汞齐", "Silver Amalgam");
        add("block.maledict.amalgam.zinc", "锌汞齐", "Zinc Amalgam");
        add("block.maledict.amalgam.steel", "钢汞齐", "Steel Amalgam");
        add("block.maledict.amalgam.aluminum", "铝汞齐", "Aluminum Amalgam");
        addBlock(MaledictBlocks.MERCURIAL_REMNANT, "水银遗骸", "Mercurial Remnant");
        addItem(MaledictItems.MERCURIAL_REMNANT_BUCKET, "水银遗骸桶", "Bucket of Mercurial Remnant");
        add("tooltip.maledict.mercurial_remnant.1", "水银曾是变化本身。", "Mercury was once change itself.");
        add("tooltip.maledict.mercurial_remnant.2", "如今，它甚至无法流动。", "Now it cannot even flow.");
        add("itemGroup.maledict", "咒邪", "Maledict");
        add("itemGroup.maledict.lightfall_remains", "咒邪 | 坠光孑遗", "Maledict | Lightfall Remnants");
        add(EffectTooltip.HOLD_SHIFT, "按住 Shift 查看效果", "Hold Shift for effect details");
        addConfigTranslations();

        addBlightedRealmTranslations();
        addWeepingWitherTranslations();
        addDemiurgeTranslations();
        addRavenTranslations();
        addVicissitudeTranslations();
        addSacrificeTranslations();
        addAgeOfEnlightenmentTranslations();
        addEmperorInTheEggshellTranslations();
        addBleedingEyeTranslations();
        addRightToFallTranslations();
        addEnchantmentsTranslations();
        addAxesTranslations();
        addBaronStaffTranslations();
        addPitchBlackTowerTranslations();
        addBowsTranslations();
        addSpiritArrowsTranslations();
        addIncursusBladeTranslations();
        addAufhebenLightwardTranslations();
        addTotemicRunesTranslations();
        addObelisksTranslations();
        addInvocationTranslations();
        addSoulbindingTranslations();
        addMaidBondTranslations();
        addLightfallCodexTranslations();
        addLumenfallMaterialsTranslations();
        addCankerbringerTranslations();
    }

    private void addPitchBlackTowerTranslations() {
        addItem(MaledictItems.PITCH_BLACK_TOWER, "漆黑之塔", "The Pitch-Black Tower");
        add("malum.gui.book.entry." + PITCH_BLACK_TOWER_ENTRY, "漆黑之塔", "The Pitch-Black Tower");
        add("malum.gui.book.entry." + PITCH_BLACK_TOWER_ENTRY + ".description",
            "囚禁在黑镜中的光", "Light Held in Black Mirrors");
        add("malum.gui.book.entry.page.headline." + PITCH_BLACK_TOWER_ENTRY, "漆黑之塔", "The Pitch-Black Tower");
        add("malum.gui.book.entry.page.text." + PITCH_BLACK_TOWER_ENTRY + ".1",
            "沉辉铋既能与光相合，又能否 与光的缺失相合？\n"
            + "我以沉辉铋镶嵌幽影融魂玻璃 ，意外地发现，原本应当穿过 玻璃的光竟滞留在了两者之间 ，就像镜子一样。\n"
            + "光并未消逝，而是在一面又一 面黑镜间往复，愈发凝练。",
            "Lumenfall Bismuth binds to light. Can it bind to light's absence?\n"
            + "I set Umbral Spirited Glass in Lumenfall Bismuth. To my surprise, light that should pass "
            + "through the glass lingered between the two, as in a mirror.\n"
            + "The light did not fade. It bounced from one black mirror to the next, growing more concentrated.");
        add("malum.gui.book.entry.page.text." + PITCH_BLACK_TOWER_ENTRY + ".2",
            "于是，我仿照回忆方尖碑，将 这些黑镜层叠而置，使其中积 聚的力量能够沿同一方向倾泻 。\n"
            + "与寻常咒术不同，它并不将力 量凝成一枚弹体，而是容许力 量持续地流出。\n"
            + "漆黑的塔中囚禁着光，而光终 于寻得了离开此处的道路。",
            "So I stacked the black mirrors after the fashion of the Mnemonic Obelisk, "
            + "letting the power within pour out in a single direction.\n"
            + "Unlike ordinary sorcery, it does not gather that power into a projectile. "
            + "It lets the power flow without pause.\n"
            + "The pitch-black tower held light captive. At last, the light found its way out.");
    }

    private void addCankerbringerTranslations() {
        addItem(MaledictItems.CANKERBRINGER, "孳疮者", "Cankerbringer");
        addItem(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS,
                "微观意识的肇始",
                "Genesis of Microconsciousness");
        add("tooltip.maledict.cankerbringer",
            "血肉是混沌愚盲之物",
            "Flesh is chaos, blind and witless.");
        add("malum.gui.book.entry." + CANKERBRINGER_ENTRY, "孳疮者", "Cankerbringer");
        add("malum.gui.book.entry." + CANKERBRINGER_ENTRY + ".description",
            "嬗变与腐枯的侵蚀", "The Erosion of Transmutation and Blight");
        add("malum.gui.book.entry.page.headline." + CANKERBRINGER_ENTRY, "孳疮者", "Cankerbringer");
        add("malum.gui.book.entry.page.text." + CANKERBRINGER_ENTRY + ".1",
            "我试着让血肉与沉辉铋相合， 看看这两种材料能生出什么。 "
            + "所得之物能够唤醒融合意识里 的「意识」，使它开始侵蚀现 "
            + "实。",
            "I brought flesh and Lumenfall Bismuth together to see what might come of them. What I made could "
            + "awaken the mind within Fused Consciousness and let it erode reality.");
        add("malum.gui.book.entry.page.text." + CANKERBRINGER_ENTRY + ".2",
            "那侵蚀骤然扩散，乍看如同爆 炸。意识侵入现实时，两者之 间也显出了强烈的排斥。\n"
            + "于是，我借此改造了促焰投具 ，让它能释放仍足以引发这般 "
            + "侵蚀的最小单位。我把它称作 「最小意识的肇始」。",
            "The erosion spreads so abruptly that it looks like an explosion. As the mind presses into reality, "
            + "the two repel each other.\n"
            + "With this in mind, I altered the Catalyst Lobber to release the smallest unit still capable of "
            + "causing this erosion. I call it the Genesis of Microconsciousness.");
    }

    private void addConfigTranslations() {
        addConfig("title", "咒邪配置", "Maledict Settings");
        addConfig("category.items", "物品", "Items");
        addConfig("category.creatures", "生物", "Creatures");
        addConfig("category.client", "客户端设置", "Client Settings");
        addConfig("local", "这些设置适用于本地世界。多人服务器使用自己的配置。", "Local worlds only. Multiplayer servers use their own settings.");
        addConfig("current", "当前值：%s", "Current value: %s");
        addConfig("previous", "上一页", "Previous");
        addConfig("next", "下一页", "Next");
        addConfig("save", "保存", "Save");
        addConfig("reset", "恢复默认", "Reset");
        addConfig("unavailable", "配置尚未加载", "Config not loaded");
        addConfig("error.invalid", "数值或格式无效", "Invalid value or format");
        addConfig("error.save", "无法保存配置", "Could not save settings");
        addConfig("timing.worldRestart", "重新进入世界后生效。", "Takes effect after reopening the world.");
        addConfig("timing.spawn", "只对新生成的个体生效。", "Applies to newly spawned entities.");
        addConfig("timing.reequip", "重新拿起礼杖后生效。", "Applies after re-equipping the staff.");
        addConfig("input.range", "范围：%s 至 %s", "Range: %s to %s");
        addConfig("hint.demiurgeHealth", "和平和简单 ×1，普通 ×1.5，困难 ×2。", "Peaceful/Easy ×1, Normal ×1.5, Hard ×2.");
        addConfig("hint.vicissitudeHealth", "四个召唤档依次 ×1、×1.5、×2、×3。", "Simple ×1, Difficult ×1.5, Complete ×2, Extreme ×3.");
        addConfig("hint.vicissitudeCap", "0.01 代表 1%。四个召唤档依次 ×5、×3、×1、×1。", "0.01 means 1%. Simple ×5, Difficult ×3, Complete/Extreme ×1.");
        addConfig("hint.capFraction", "0.03 代表最大生命的 3%。", "0.03 means 3% of max HP.");
        addConfig("hint.capDifficulty", "按命中时的世界难度调整单击受伤上限。", "Changes the per-hit cap using the world difficulty at the time of the hit.");
        addConfig("input.exponent", "输入 1–100 的指数，或 [指数, 分界等级, 后段指数]。分界等级至少为 7。",
                  "Enter an exponent from 1 to 100, or [exponent, level, late exponent]. The level must be at least 7.");
        addConfig("input.projectiles", "按实体指定追踪方式和强度，例如 [\"minecraft:arrow=CONSTANT_SPEED,15\"]。",
                  "Set tracking mode and strength by entity, e.g. [\"minecraft:arrow=CONSTANT_SPEED,15\"].");
        addConfig("mode.CONSTANT_SPEED", "保速转向", "Constant-Speed Turning");
        addConfig("mode.VELOCITY_INTERPOLATION", "速度插值", "Velocity Interpolation");
        addConfig("mode.ACCELERATED_STEERING", "加速转向", "Accelerated Steering");
        addConfig("group.hangmanFool", "倒吊人的愚见", "Hangman's Fool");
        addConfig("group.highPriestess", "女祭司之灵相", "Eidolon of the High Priestess");
        addConfig("option.disableBodyAi", "灵魂离位时暂停本体 AI", "Pause Body AI During Soul Displacement");
        addConfig("group.starwaterReflection", "镜水映星", "Starwater Reflection");
        addConfig("group.pitchBlackTower", "漆黑之塔", "The Pitch-Black Tower");
        addConfig("group.incursusBlade", "神侵恶刃", "The Incursus Blade");
        addConfig("group.ageOfEnlightenment", "启蒙之年", "Age of Enlightenment");
        addConfig("group.aufhebenLightward", "扬弃逐光", "Aufheben Lightward");
        addConfig("group.baronCeremonialStaff", "男爵的礼杖", "Ceremonial Staff of the Baron");
        addConfig("group.emperorInTheEggshell", "蛋壳中的皇帝", "The Emperor within the Eggshell");
        addConfig("group.lumenfall", "沉辉", "Lumenfall");
        addConfig("group.soulbinding", "拘魂", "Soulbinding");
        addConfig("group.gloamAntimony", "黯辉锑", "Gloam Antimony");
        addConfig("group.demiurge", "亚大伯斯之石像", "Yaldabaoth Statue");
        addConfig("group.firstVicissitude", "无常", "Vicissitude");
        addConfig("group.incomingDamage", "受伤难度倍率", "Incoming Damage by Difficulty");
        addConfig("group.incursusRift", "神侵恶刃挥砍裂隙", "Incursus Blade Swing Rift");
        addConfig("group.infrared", "微光视觉", "Low-Light Vision");
        addConfig("spirit.earthen", "大地", "Earthen");
        addConfig("spirit.aqueous", "碧水", "Aqueous");
        addConfig("spirit.arcane", "奥术", "Arcane");
        addConfig("spirit.aerial", "澄空", "Aerial");
        addConfig("spirit.sacred", "神圣", "Sacred");
        addConfig("spirit.infernal", "狱火", "Infernal");
        addConfig("spirit.eldritch", "邪术", "Eldritch");
        addConfig("spirit.wicked", "邪恶", "Wicked");
        addConfig("option.upgradeCostCoefficients", "%s精魂升级费用系数", "%s Upgrade Cost Coefficient");
        addConfig("option.upgradeCostExponents", "%s精魂升级费用指数", "%s Upgrade Cost Exponent");
        addConfig("option.aerialPotionEffectsOnly", "澄空效果限于药水效果", "Aerial Effects from Potions Only");
        addConfig("option.reflectionBaseChance", "基础反弹概率", "Base Reflection Chance");
        addConfig("option.trapLifetime", "陷阱持续时间（刻）", "Trap Lifetime (Ticks)");
        addConfig("option.trapRadius", "陷阱触发半径（格）", "Trap Trigger Radius (Blocks)");
        addConfig("option.deflectionMinDegrees", "最小偏射角度", "Minimum Deflection Angle");
        addConfig("option.deflectionMaxDegrees", "最大偏射角度", "Maximum Deflection Angle");
        addConfig("option.initialSearchRadius", "发射时寻敌半径（格）", "Launch Search Radius (Blocks)");
        addConfig("option.initialSearchHalfAngle", "发射时寻敌半角", "Launch Search Half-Angle");
        addConfig("option.flightSearchRadius", "飞行中寻敌半径（格）", "In-Flight Search Radius (Blocks)");
        addConfig("option.flightSearchHalfAngle", "飞行中寻敌半角", "In-Flight Search Half-Angle");
        addConfig("option.defaultMode", "默认追踪方式", "Default Tracking Mode");
        addConfig("option.constantSpeedStrength", "保速转向速度（度／刻）", "Constant-Speed Turn Rate (Degrees/Tick)");
        addConfig("option.interpolationStrength", "速度插值强度", "Interpolation Strength");
        addConfig("option.accelerationStrength", "转向加速度", "Steering Acceleration");
        addConfig("option.projectileOverrides", "各弹射物的追踪设置", "Per-Projectile Tracking Overrides");
        addConfig("option.damageMultiplier", "每刻光束伤害占法术伤害的比例", "Magic Damage Fraction per Beam Tick");
        addConfig("option.cooldownSpeed", "物品冷却恢复速度倍率", "Item Cooldown Recovery Multiplier");
        addConfig("option.meleeDamageMultiplier", "近战伤害倍率", "Melee Damage Multiplier");
        addConfig("option.abnegationReduction", "三件套额外吸收比例", "Extra Damage Absorption (3 Pieces)");
        addConfig("option.visibilityMultiplier", "持杖时被发现的距离倍率", "Mob Detection Range While Held");
        addConfig("option.speedBonus", "每持一根礼杖的移速加成比例", "Movement Speed Bonus per Held Staff");
        addConfig("option.windowTicks", "受伤后减伤衰减时长（刻）", "Damage Recovery Window (Ticks)");
        addConfig("option.guardPercentage", "单击受伤上限占生命的比例", "Per-Hit Cap as a Fraction of Max HP");
        addConfig("option.spreadRadiance", "扩散时显示大型光爆", "Show Large Spread Burst");
        addConfig("option.spreadRadianceCooldownTicks", "大型光爆最短间隔（刻）", "Minimum Large Burst Interval (Ticks)");
        addConfig("option.spreadRadianceStrength", "大型光爆强度", "Large Burst Strength");
        addConfig("option.releaseRadianceStrength", "单体释放光爆强度", "Single-Target Release Burst Strength");
        addConfig("option.releaseRadianceRadius", "单体光爆半径相对大型光爆的比例", "Single-Target Burst Radius Fraction");
        addConfig("option.spiritSoundCooldown", "命中音效最短间隔（刻）", "Minimum Hit Sound Interval (Ticks)");
        addConfig("option.bestialObsessionDamagePerHit", "兽性的执迷每次连击伤害增幅（%）", "Bestial Obsession Damage per Repeat Hit (%)");
        addConfig("option.stubbornFleshAttackSpeed", "顽抗的血肉攻速增幅（%）", "Stubborn Flesh Attack Speed Bonus (%)");
        addConfig("option.stubbornFleshToughness", "顽抗的血肉韧性增量", "Stubborn Flesh Armor Toughness Bonus");
        addConfig("option.chargeDamage", "冲撞基础伤害", "Base Charge Damage");
        addConfig("option.laserDamage", "每次激光脉冲基础伤害", "Base Damage per Laser Pulse");
        addConfig("option.rainDamage", "每滴泪雨基础伤害", "Base Damage per Tear");
        addConfig("option.sweepDamage", "横扫基础伤害", "Base Sweep Damage");
        addConfig("option.pillarRiseDamage", "石柱升起基础伤害", "Base Pillar Rise Damage");
        addConfig("option.pillarExplosionDamage", "石柱爆炸基础伤害", "Base Pillar Explosion Damage");
        addConfig("option.pillarEmpoweredDamage", "强化石柱爆炸基础伤害", "Base Empowered Pillar Damage");
        addConfig("option.pillarHealth", "石柱生命值", "Pillar Health");
        addConfig("option.easyDamageMultiplier", "简单难度攻击倍率", "Easy Outgoing Damage Multiplier");
        addConfig("option.normalDamageMultiplier", "普通难度攻击倍率", "Normal Outgoing Damage Multiplier");
        addConfig("option.hardDamageMultiplier", "困难难度攻击倍率", "Hard Outgoing Damage Multiplier");
        addConfig("option.baseMaxHealth", "基础最大生命值", "Base Max HP");
        addConfig("option.baseDamageCapFraction", "基础单击限伤比例", "Base Per-Hit Cap Fraction");
        addConfig("option.scaleWithWorldDifficulty", "单击限伤随世界难度变化", "Scale the Per-Hit Cap by World Difficulty");
        addConfig("option.peacefulMultiplier", "和平难度限伤倍率", "Peaceful Cap Multiplier");
        addConfig("option.easyMultiplier", "简单难度限伤倍率", "Easy Cap Multiplier");
        addConfig("option.normalMultiplier", "普通难度限伤倍率", "Normal Cap Multiplier");
        addConfig("option.hardMultiplier", "困难难度限伤倍率", "Hard Cap Multiplier");
        addConfig("option.engagementRange", "交战半径（格）", "Engagement Range (Blocks)");
        addConfig("option.damageRange", "满伤半径（格）", "Full Damage Range (Blocks)");
        addConfig("option.adaptationLevel", "可适应的近期伤害类型数（0 关闭）", "Recent Damage Types to Adapt To (0 Disables It)");
        addConfig("option.incursusRift.enabled", "启用挥砍裂隙", "Enable Swing Rift");
        addConfig("option.incursusRift.shader", "使用裂隙着色器", "Use Rift Shader");
        addConfig("option.incursusRift.lifetimeTicks", "裂隙持续时间（刻）", "Rift Lifetime (Ticks)");
        addConfig("option.incursusRift.fadeStart", "开始淡出时已过的时长比例", "Fade Start as a Fraction of Lifetime");
        addConfig("option.incursusRift.intensity", "裂隙不透明度倍率", "Rift Opacity Multiplier");
        addConfig("option.incursusRift.petalSize", "裂隙笔触半宽（格）", "Rift Stroke Half-Width (Blocks)");
        addConfig("option.incursusRift.radialSpeed", "笔触扩散速度（格／刻）", "Stroke Expansion Speed (Blocks/Tick)");
        addConfig("option.incursusRift.petals", "裂隙笔触数量", "Rift Stroke Count");
        addConfig("option.incursusRift.maxInstances", "同时显示的裂隙数量上限", "Maximum Active Rifts");
        addConfig("option.incursusRift.widen", "裂口额外宽度（纹理坐标）", "Extra Slit Width (Texture Coordinates)");
        addConfig("option.incursusRift.stars", "裂隙星光亮度", "Rift Star Brightness");
        addConfig("option.incursusRift.respectWorldDepth", "允许场景遮挡裂隙", "Hide Rift Behind World Geometry");
        addConfig("option.infrared.enabled", "启用微光视觉", "Enable Low-Light Vision");
        addConfig("option.infrared.intensity", "微光视觉最大不透明度", "Maximum Low-Light Opacity");
        addConfig("option.infrared.grayscaleThreshold", "转为灰度的亮度阈值", "Grayscale Brightness Threshold");
        addConfig("option.infrared.grayscaleSoftness", "灰度与色彩间的过渡宽度", "Grayscale Transition Width");
    }

    private void addConfig(String key, String chinese, String english) {
        add("maledict.config." + key, chinese, english);
    }

    private void addBlightedRealmTranslations() {
        add("dimension.maledict.blighted_realm", "腐枯界", "The Blighted Realm");
        add("biome.maledict.blighted_swamp", "腐枯沼泽", "Blighted Swamp");
        add("biome.maledict.blighted_mangrove_swamp", "腐枯红树林沼泽", "Blighted Mangrove Swamp");
        add("biome.maledict.blighted_desert", "腐枯沙漠", "Blighted Desert");
        add("biome.maledict.blighted_salt_flats", "腐枯盐原", "Blighted Salt Flats");
        add("biome.maledict.blighted_snowfields", "腐枯雪原", "Blighted Snowfields");
        addItem(MaledictItems.HOLLOW_SCEPTER, "空冕权杖", "Hollow Scepter");
        add("item.maledict.ephemeral_banquet", "顷刻的欢宴", "Ephemeral Banquet");
        add("tooltip.maledict.ephemeral_banquet.whim", "兴致", "Whim");
        add("tooltip.maledict.ephemeral_banquet.whim.desc",
                "施放过去20秒内未施放过的法术，获得1层兴致，至多4层。",
                "Cast a spell unused for 20s to gain a stack of Whim, up to 4.");
        add("tooltip.maledict.ephemeral_banquet.whim.bonus",
                "每层使法术强度和吟唱速度提高5%，法力消耗降低5%。",
                "Each stack grants 5% spell power and cast speed and reduces mana costs by 5%.");
        add("tooltip.maledict.ephemeral_banquet.rite", "小小的秘仪", "A Little Rite");
        add("tooltip.maledict.ephemeral_banquet.rite.desc",
                "施法后若兴致满层且秘仪就绪，消耗全部兴致，展开宴会。",
                "Ending a cast at full Whim consumes all stacks to start the feast if ready.");
        add("tooltip.maledict.ephemeral_banquet.rite.effects",
                "随后四次施法依次免耗法力、法强提高50%、免除冷却、吟唱时间缩至¼。",
                "Next four casts, in order: no mana cost, +50% spell power, no cooldown, ¼ cast time.");
        add("tooltip.maledict.ephemeral_banquet.rite.timing",
                "持续20秒，冷却60秒。", "Lasts 20s. 60s cooldown.");
        add("tooltip.maledict.ephemeral_banquet.leisure", "闲暇", "Leisure");
        add("tooltip.maledict.ephemeral_banquet.leisure.desc",
                "持杖平静5秒后，法力自然恢复速度提高25%，10秒后提高至50%。",
                "Stay calm with the staff in hand for 5s to gain 25% mana regeneration, rising to 50% after 10s.");
        add("malum.gui.book.entry.void.maledict.ephemeral_banquet", "顷刻的欢宴", "Ephemeral Banquet");
        add("malum.gui.book.entry.void.maledict.ephemeral_banquet.description", "一人之宴", "A Feast for One");
        add("malum.gui.book.entry.page.headline.void.maledict.ephemeral_banquet", "顷刻的欢宴", "Ephemeral Banquet");
        add("malum.gui.book.entry.page.text.void.maledict.ephemeral_banquet.1",
                "我用从腐枯界带回的沉辉铋， 把失义残痕嵌进了空冕权杖。 四种精魂融入杖身，银翼随之 舒展开来，托起了一颗红晶。",
                "I set the Vestiges of Meaning into the Hollow Scepter with Lumenfall Bismuth from the "
                + "Blighted Realm. As the four spirits sank into the shaft, silver wings unfurled around a "
                + "red crystal.");
        add("malum.gui.book.entry.page.text.void.maledict.ephemeral_banquet.2",
                "我接连试了四种不同的法术。 风声刚歇，一只杯盏便落在我 手上。紧随其后的是羽毛笔、 餐刀和圆盘。看来，今晚有人 想请我赴宴。",
                "I tried four different spells in succession. As the wind died down, a goblet settled in my "
                + "hand, followed by a quill, a knife and a plate. It seems someone has invited me to a feast "
                + "tonight.");
        add("malum.gui.book.entry.page.text.void.maledict.ephemeral_banquet.3",
                "杯盏替我付了下一道法术所需 的法力，便消散了。其余三件 也依次帮了我一回。等到圆盘 消散，我才想起还没喝上茶。 于是我搁下法杖，烧了壶水。",
                "The goblet supplied the mana for my next spell and vanished. The others each lent a hand "
                + "in turn. When the plate vanished, I realized I hadn't had a sip of tea. I put the staff "
                + "down and set the kettle on.");
        addItem(MaledictItems.OWNERLESS_CIRCLET, "无主的冠饰", "Ownerless Circlet");
        addItem(MaledictItems.VESTIGE_OF_MEANING, "失义残痕", "Vestige of Meaning");
        addItem(MaledictItems.HYLIC_MARROW, "凡性髓质", "Hylic Marrow");
        addItem(MaledictItems.ASHEN_SULFUR, "烬硫", "Ashen Sulfur");
        for (var form : CrystalForm.values()) {
            addBlock(form::block, form.zh, form.en);
            for (var fire : CrystalFire.values()) addBlock(() -> form.lamp(fire), fire.zh + form.zh, fire.en + form.en);
        }
        add(CrystalForm.SPECIMEN.block().getDescriptionId() + ".named", "晶华%s", "Crystallized %s");
        for (var fire : CrystalFire.values()) {
            add(CrystalForm.SPECIMEN.lamp(fire).getDescriptionId() + ".named", fire.zh + "晶华%s", fire.en + "Crystallized %s");
        }
        addBlock(MaledictBlocks.CRYSTALLIZED_LOG, "晶华树干", "Crystallized Log");
        addBlock(MaledictBlocks.CRYSTALLIZED_LEAVES, "晶华树叶", "Crystallized Leaves");
        addBlock(MaledictBlocks.VENTSTONE, "排气岩", "Ventstone");
        addBlock(MaledictBlocks.SULFUROUS_SEDIMENT, "硫质沉积岩", "Sulfurous Sediment");
        addBlock(MaledictBlocks.ASHEN_SULFUR_CLUSTER, "烬硫晶簇", "Ashen Sulfur Cluster");
        addItem(MaledictItems.TERMINAL_CINNABAR, "终末朱砂", "Terminal Cinnabar");
        addItem(MaledictItems.BLINDSKY, "盲天石", "Blindsky Stone");
        addItem(MaledictItems.GLOAM_ANTIMONY, "黯辉锑", "Gloam Antimony");
        add("malum.gui.book.entry." + ASHEN_SULFUR_ENTRY, "烬硫", "Ashen Sulfur");
        add("malum.gui.book.entry." + ASHEN_SULFUR_ENTRY + ".description", "燃烧之志已然消亡", "The Will to Burn Is Dead");
        add("malum.gui.book.entry.page.headline." + ASHEN_SULFUR_ENTRY, "烬硫", "Ashen Sulfur");
        add("malum.gui.book.entry.page.text." + ASHEN_SULFUR_ENTRY + ".1",
            "硫，乃物质之中潜藏的火焰， 亦是驱使万物趋向变化的内在 意志。",
            "Sulfur is the fire hidden in matter, the will within all things that urges them to change.");
        add("malum.gui.book.entry.page.text." + ASHEN_SULFUR_ENTRY + ".2",
            "腐枯界地底，死寂排气口的岩 缘尚留有苍黄的硫晶。然而， 此地的硫早已失却其可燃之性 。纵使置于烈焰之中，亦不见 半点火光。此非燃烧所余之灰 烬，而是再也无从燃烧之物。",
            "Deep beneath the Blighted Realm, pale yellow crystals still cling to the rims of silent vents. "
            + "Yet the sulfur here has long since lost the power to burn. Even cast into a roaring fire, it gives off no flame of its own. "
            + "These are no ashes left by fire. This is what can never burn again.");

        add("malum.gui.book.entry." + GLOAM_ANTIMONY_ENTRY, "黯辉锑", "Gloam Antimony");
        add("malum.gui.book.entry." + GLOAM_ANTIMONY_ENTRY + ".description", "盲目且执迷", "Blind and Obsessed");
        add("malum.gui.book.entry.page.headline." + GLOAM_ANTIMONY_ENTRY, "黯辉锑", "Gloam Antimony");
        add("malum.gui.book.entry.page.text." + GLOAM_ANTIMONY_ENTRY + ".1",
            "血肉为混沌愚盲之物，兽性乃 未经纯化的尘世自性。",
            "Flesh is a thing of blind, witless chaos. Bestiality is the unpurified nature of the mortal world.");
        add("malum.gui.book.entry.page.text." + GLOAM_ANTIMONY_ENTRY + ".2",
            "于腐枯之地析出的黯辉锑，便 是此般自性的物质显现。其结 晶彼此倾轧、撕扯，虽无光辉 ，却仍顽固地维系着自身的形 体。"
            + "愈是迫近毁灭，愈是执迷于存 续。"
            + "然兽不知何谓自由，亦不知自 身便是牢笼。",
            "In the blight, Gloam Antimony crystallizes as that nature made matter. Its crystals press and tear at one another. "
            + "Though lusterless, they stubbornly hold their shape."
            + "The closer ruin draws, the more fiercely they cling to survival."
            + "Yet the beast knows nothing of freedom, or that it is itself the cage.");
        addBlock(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE, "污秽石终末朱砂矿", "Tainted Terminal Cinnabar Ore");
        addBlock(MaledictBlocks.TAINTED_BLINDSKY_ORE, "污秽石盲天石矿", "Tainted Blindsky Stone Ore");
        addBlock(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE, "污秽石黯辉锑矿", "Tainted Gloam Antimony Ore");
        addBlock(MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE, "扭曲石终末朱砂矿", "Twisted Terminal Cinnabar Ore");
        addBlock(MaledictBlocks.TWISTED_BLINDSKY_ORE, "扭曲石盲天石矿", "Twisted Blindsky Stone Ore");
        addBlock(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE, "扭曲石黯辉锑矿", "Twisted Gloam Antimony Ore");
        addBlock(MaledictBlocks.GLOAM_ANTIMONY_BLOCK, "黯辉锑块", "Block of Gloam Antimony");
        addBlock(MaledictBlocks.GLOAM_ANTIMONY_CLUSTER, "黯辉锑晶簇", "Gloam Antimony Cluster");
        addItem(MaledictItems.GLOAM_ANTIMONY_SWORD, "黯辉锑剑", "Gloam Antimony Sword");
        addItem(MaledictItems.GLOAM_ANTIMONY_PICKAXE, "黯辉锑镐", "Gloam Antimony Pickaxe");
        addItem(MaledictItems.GLOAM_ANTIMONY_AXE, "黯辉锑斧", "Gloam Antimony Axe");
        addItem(MaledictItems.GLOAM_ANTIMONY_SHOVEL, "黯辉锑铲", "Gloam Antimony Shovel");
        addItem(MaledictItems.GLOAM_ANTIMONY_HOE, "黯辉锑锄", "Gloam Antimony Hoe");
        addItem(MaledictItems.GLOAM_ANTIMONY_HELMET, "黯辉锑头盔", "Gloam Antimony Helmet");
        addItem(MaledictItems.GLOAM_ANTIMONY_CHESTPLATE, "黯辉锑胸甲", "Gloam Antimony Chestplate");
        addItem(MaledictItems.GLOAM_ANTIMONY_LEGGINGS, "黯辉锑护腿", "Gloam Antimony Leggings");
        addItem(MaledictItems.GLOAM_ANTIMONY_BOOTS, "黯辉锑靴子", "Gloam Antimony Boots");
        add("item.maledict.gloam_antimony_knife", "黯辉锑小刀", "Gloam Antimony Knife");
        add("tooltip.maledict.bestial_obsession", "兽性的执迷", "Bestial Obsession");
        add("tooltip.maledict.bestial_obsession.damage", "重复命中同一目标，每次增加 %s%% 伤害，最高 %s%%。",
            "Each repeat hit on the same target adds %s%% damage, up to %s%%.");
        add("tooltip.maledict.stubborn_flesh", "顽抗的血肉", "Stubborn Flesh");
        add("tooltip.maledict.stubborn_flesh.attack_speed", "已损失 %s%% 生命，增加 %s%% 攻速。",
            "With %s%% health missing, gain %s%% attack speed.");
        add("tooltip.maledict.stubborn_flesh.toughness", "已损失 %s%% 生命，增加 %s 点韧性。",
            "With %s%% health missing, gain %s armor toughness.");
        addBlock(MaledictBlocks.BLIGHTED_SAND, "腐枯沙", "Blighted Sand");
        addBlock(MaledictBlocks.BLIGHTED_SANDSTONE, "腐枯砂岩", "Blighted Sandstone");
        addBlock(MaledictBlocks.CRACKED_BLIGHTED_SOIL, "龟裂腐枯土", "Cracked Blighted Soil");
        addBlock(MaledictBlocks.PALE_SALT_CRUST, "苍白盐壳", "Pale Salt Crust");
        addBlock(MaledictBlocks.BLIGHTED_SNOW, "腐枯雪", "Blighted Snow");
        addBlock(MaledictBlocks.BLIGHTED_ICE, "腐枯冰", "Blighted Ice");
        addItem(MaledictItems.SALT, "盐", "Salt");
        add("biome.maledict.blighted_wastes", "腐枯荒原", "Blighted Wastes");
        addBlock(MaledictBlocks.WITHERED_LEAF_LITTER, "败叶层", "Withered Leaf Litter");
        addBlock(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS, "灵魂木露根", "Exposed Soulwood Roots");
        addBlock(MaledictBlocks.SOULWOOD_STILT_ROOTS, "灵魂木撑根", "Soulwood Stilt Roots");
        addBlock(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES, "灵魂木折枝", "Fallen Soulwood Branches");
        addBlock(MaledictBlocks.WITHERLIGHT_LAMP, "枯枝蕈灯", "Witherlight Branch Lamp");
        add("tooltip.maledict.umbral_spirited_glass.sight", "阻挡生物视线", "Blocks mob line of sight");
        add("tooltip.maledict.umbral_spirited_glass.blast", "可抵挡凋灵的爆炸与近身破坏。", "Withstands Wither blasts and resists its grasp.");
        String glassEntry = "void.maledict.umbral_spirited_glass";
        add("malum.gui.book.entry." + glassEntry, "幽影融魂玻璃", "Umbral Spirited Glass");
        add("malum.gui.book.entry." + glassEntry + ".description", "玻璃另一侧的目光", "Eyes Beyond the Glass");
        add("malum.gui.book.entry.page.headline." + glassEntry, "幽影融魂玻璃", "Umbral Spirited Glass");
        add("malum.gui.book.entry.page.text." + glassEntry + ".1",
            "隔着这层玻璃，我仍能看清外 面的生物，它们却看不见我。 凋灵苏醒时的震爆与它吐出的 颅骨都无法震碎玻璃，即便贴 近了，它也拆不穿这堵墙。",
            "Through this glass I can see the creatures outside, yet their eyes pass over me. Neither the blast of a waking Wither nor the skulls it spits can shatter the panes. Even at arm's length, it cannot tear down the wall.");
        add("malum.gui.book.entry.void.maledict.blighted_beacon", "腐枯信标", "Blighted Beacon");
        add("malum.gui.book.entry.void.maledict.blighted_beacon.description", "以悲恸维系的光辉", "Light sustained by grief");
        add("malum.gui.book.entry.page.headline.void.maledict.blighted_beacon", "腐枯信标", "Blighted Beacon");
        add("malum.gui.book.entry.page.text.void.maledict.blighted_beacon.1",
            "每层中央埋入恶念之铅块，以 哭泣之石围住边缘，再用污秽 石或扭曲石填满其间。自上而 下，依次铺成三、五、七、九 格宽的方阵。",
            "Set a block of malignant lead at the centre of each layer. Rim it with crying rock and fill the space between with tainted or twisted rock. Build squares three, five, seven and nine blocks wide, working downwards.");
        add("malum.gui.book.entry.page.text.void.maledict.blighted_beacon.2",
            "在天光不及之处，附近生灵每 失去一点生命，星中便积下一 点悲伤。积满八十点，余辉长 明。在腐枯界，露天亦可点亮 它。",
            "Where skylight cannot reach, the star gathers one point of grief for each point of life lost nearby. At eighty, its light endures. In the Blighted Realm even the open sky permits it to shine.");
        add("malum.gui.book.entry.page.text.void.maledict.blighted_beacon.3",
            "轻触信标，选定权能后按下对 勾。三层基座可维系两项权能 ，四层可维系三项。众生之恸 可用悲伤滋养灵魂护盾，或强 化同座信标的另一项权能。",
            "Open the beacon, choose its powers and confirm. Three layers sustain two powers, four layers sustain three. Collective Grief spends stored grief to restore Soul Ward or strengthen another power of this beacon.");
        add("jei.maledict.offering.invoke", "生命召回/禁忌召唤", "Recall/Forbidden Invocation");
        add("jei.maledict.offering.arm", "拘魂", "Soulbinding");
        add("jei.maledict.offering.release", "解除拘魂", "Release");
        addBlock(MaledictBlocks.OFFERING_PEDESTAL, "仪式供奉台", "Ritual Offering Pedestal");
        addBlock(MaledictBlocks.BLIGHTED_BEACON, "腐枯信标", "Blighted Beacon");
        add("gui.maledict.beacon.tip.0", "延缓限时正面效果消退，保留其触发频率。", "Timed beneficial effects last longer and keep their usual pulse rate.");
        add("gui.maledict.beacon.tip.1", "生命越低，承受的伤害越少。", "The more health you have lost, the less damage you take.");
        add("gui.maledict.beacon.tip.2", "积存附近的损血。点击右下方选项切换补盾或强化目标。",
            "Store nearby health loss. Use the mode button to restore Soul Ward or amplify a selected power.");
        add("gui.maledict.beacon.tip.3", "减缓掉落物老化，并降低装备耐久损耗。", "Loose items age more slowly and equipment loses less durability.");
        add("gui.maledict.beacon.tip.4", "由信标承受部分伤害。范围内玩家共享承载余量。",
            "The beacon takes a share of incoming damage. Nearby players share its capacity.");
        add("gui.maledict.beacon.0", "余辉留存", "Afterglow");
        add("gui.maledict.beacon.1", "枯而不亡", "Hold Fast");
        add("gui.maledict.beacon.2", "众生之恸", "Collective Grief");
        add("gui.maledict.beacon.3", "衰亡静止", "Stay Decay");
        add("gui.maledict.beacon.4", "悲伤共鸣", "Resonance");
        add("gui.maledict.beacon.5", "补充灵魂护盾", "Restore Soul Ward");
        add("gui.maledict.beacon.6", "强化：%s", "Amplify: %s");
        add("gui.maledict.beacon.7", "基座 %s  ·  名额 %s", "Tier %s  ·  Slots %s");
        add("gui.maledict.beacon.8", "悲伤 %s/80  ·  储量 %s", "Grief %s/80  ·  Stored %s");
        add("gui.maledict.beacon.9", "承载余量 %s/40", "Capacity %s/40");
        addBlock(MaledictBlocks.UMBRAL_SPIRITED_GLASS, "幽影融魂玻璃", "Umbral Spirited Glass");
        addBlock(MaledictBlocks.WITHERLIGHT_MUSHROOM, "枯灯蕈", "Witherlight Mushroom");
        add("tooltip.maledict.witherlight_mushroom",
            "散发微光；使用骨粉可在附近空地繁生。",
            "Gives off a faint light. Bone meal spreads it onto nearby empty ground.");

        addBlock(MaledictBlocks.TAINTED_FLESH_COPPER_ORE, "污秽石绛缕铜矿石", "Tainted Crimsonthread Copper Ore");
        addBlock(MaledictBlocks.TWISTED_FLESH_COPPER_ORE, "扭曲石绛缕铜矿石", "Twisted Crimsonthread Copper Ore");
        addBlock(MaledictBlocks.FLESH_COPPER_BLOCK, "绛缕铜块", "Block of Crimsonthread Copper");
        addBlock(MaledictBlocks.RAW_FLESH_COPPER_BLOCK, "粗绛缕铜块", "Block of Raw Crimsonthread Copper");
        addBlock(MaledictBlocks.CUT_FLESH_COPPER, "切制绛缕铜", "Cut Crimsonthread Copper");
        addBlock(MaledictBlocks.CUT_FLESH_COPPER_SLAB, "切制绛缕铜台阶", "Cut Crimsonthread Copper Slab");
        addBlock(MaledictBlocks.CUT_FLESH_COPPER_STAIRS, "切制绛缕铜楼梯", "Cut Crimsonthread Copper Stairs");
        addBlock(MaledictBlocks.FLESH_COPPER_PILLAR, "绛缕铜柱", "Crimsonthread Copper Pillar");
        addBlock(MaledictBlocks.FLESH_COPPER_GRATE, "绛缕铜格栅", "Crimsonthread Copper Grate");
        addBlock(MaledictBlocks.FLESH_COPPER_BULB, "绛缕铜灯", "Crimsonthread Copper Bulb");
        addItem(MaledictItems.RAW_FLESH_COPPER, "粗绛缕铜", "Raw Crimsonthread Copper");
        addItem(MaledictItems.FLESH_COPPER_INGOT, "绛缕铜锭", "Crimsonthread Copper Ingot");
        addBlock(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE, "污秽石恶念之铅矿石", "Tainted Malignant Lead Ore");
        addBlock(MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE, "扭曲石恶念之铅矿石", "Twisted Malignant Lead Ore");
        addItem(MaledictItems.MALIGNANT_LEAD_FRAGMENT, "恶念之铅碎片", "Malignant Lead Fragment");
        add("message.maledict.well_unavailable",
            "彼端无处落足，深井将你拒回。",
            "There is no safe passage beyond. The well rejects you.");
        add("message.maledict.realm_no_respawn",
            "此界无法安置你的归处。",
            "You cannot bind your return to this realm.");

        add("advancements.maledict.court_notes.title", "无人加冕", "None to Crown");
        add("advancements.maledict.court_notes.description", "获得《空冕残记》", "Obtain Notes from the Sunken Court");
        add("book.maledict.realm.court", "空冕残记", "Notes from the Sunken Court");
        add("book.maledict.realm.court.1",
            "王座空置已久。\n\n他们仍在每日清晨列队，等待一个早已死去的人。",
            "The throne has long stood empty.\n\nEach morning they still form ranks, waiting for a man long dead.");
        add("book.maledict.realm.court.2",
            "直到有一天，那顶冠冕自己走下了台阶。",
            "Then one day, the crown came down the steps on its own.");
        add("advancements.maledict.station_notes.title", "井底留灯", "A Light Left Below");
        add("advancements.maledict.station_notes.description", "获得《井站残记》", "Obtain Well Station Notes");
        add("book.maledict.realm.station", "井站残记", "Well Station Notes");
        add("book.maledict.realm.station.1",
            "井已经干了。我们沿旧梯下到井室，把从采掘点带回的铅碎片留在侧间。梁上的缺口与那边木架上的一样，"
            + "看来先走的人也曾在这里歇脚。",
            "The well is dry. We took the old ladder down and stored the lead fragments from the dig in the "
            + "side room. The beams bear the same notches as the timber frame there. Others must have rested "
            + "here before us.");
        add("book.maledict.realm.station.2",
            "祭址那边又没有回应。回来时，井沿的刻痕还在，折枝旁的白蕈也亮着。",
            "Still no answer at the rite site. Back here, the marks on the rim remain; pale mushrooms glow by "
            + "the branches.");
        add("book.maledict.realm.station.3",
            "我用捡来的枝条托起蕈簇，放在梯口。光比单独的蕈亮，至少能看清下一根横档。",
            "I made a stand of fallen twigs for a cluster and set it by the ladder. Brighter than a lone "
            + "mushroom. Enough to see the next rung.");
        add("book.maledict.realm.station.4",
            "旧侧廊塌了，我们没有再挖。剩下的碎片收进箱里，灯留在井室。若有人循着祭址的记号来到这里，"
            + "先检查梯子，别径直跳下去。",
            "The old side passage collapsed. We left it alone. The remaining fragments are in the chest; the "
            + "lamps stay below. If you followed the rite site's marks here, check the ladder first. Do not "
            + "jump straight down.");

        add("advancements.maledict.rite_notes.title", "无人回应", "No Answer");
        add("advancements.maledict.rite_notes.description", "获得《祭址残记》", "Obtain Notes from a Failed Rite");
        add("book.maledict.realm.rite", "祭址残记", "Notes from a Failed Rite");
        add("book.maledict.realm.rite.1",
            "柱子已经撤下。基座下的石头仍有余温，可最后一份精魂没有回应。我们留下材料，准备明日重试。",
            "The poles have been taken down. The stone beneath the base is still warm, but the last spirit "
            + "gave no answer. We left the materials for another attempt tomorrow.");
        add("book.maledict.realm.rite.2",
            "又一次回到这里。井口的记号还在，树根却穿过了石缝。枯灯蕈已经长到散落的枝条旁。我带走了几株。",
            "Back again. The mark by the well remains, though roots have entered the stonework. Pale "
            + "mushrooms grow beside the fallen branches. I took a few with me.");

        add("advancements.maledict.dig_notes.title", "梁上的缺口", "A Notch in the Beam");
        add("advancements.maledict.dig_notes.description", "获得《采掘残记》", "Obtain Notes from an Abandoned Dig");
        add("book.maledict.realm.dig", "采掘残记", "Notes from an Abandoned Dig");
        add("book.maledict.realm.dig.1",
            "照旧沿着矿脉挖掘。上次标记的地方，取出的仍是灰暗而沉重的碎片。箱子上写着金，里面已经装满了铅。",
            "We followed the vein as before. The place we marked yielded the same dull, heavy fragments. The "
            + "crate says gold. It is full of lead.");
        add("book.maledict.realm.dig.2",
            "支撑梁开始断裂。我们把工具留在浅坑，沿河返回井口。若还有人来，这条路至少可以再走一次。",
            "The supports are splitting. We left our tools in the shallow pit and followed the river back to "
            + "the well. Whoever comes after us can still take that road.");
    }

    private void addWeepingWitherTranslations() {
        addBlock(MaledictBlocks.CRYING_TAINTED_ROCK, "哭泣的污秽石", "Crying Tainted Rock");
        addBlock(MaledictBlocks.CRYING_TWISTED_ROCK, "哭泣的扭曲石", "Crying Twisted Rock");
        addBlock(MaledictBlocks.BLIGHTED_WITHER_SKULL, "腐枯凋灵头颅", "Blighted Wither Skull");
        addItem(MaledictItems.BLIGHTED_STAR, "腐枯之星", "Blighted Star");
        addItem(MaledictItems.LIGHT_FRAGMENT, "光的残片", "Fragment of Light");
        add("entity.maledict.flesh_copper_golem", "绛缕铜傀儡", "Crimsonthread Copper Golem");
        add("entity.maledict.weeping_wither", "腐枯凋灵", "Weeping Wither");
        add("entity.maledict.weeping_wither_skull", "腐枯凋灵之首", "Weeping Wither Skull");
        add("entity.maledict.weeping_wither_skeleton", "腐枯凋灵骷髅", "Weeping Wither Skeleton");
        addItem(MaledictItems.WEEPING_WITHER_SPAWN_EGG, "腐枯凋灵刷怪蛋", "Weeping Wither Spawn Egg");
        addItem(MaledictItems.WEEPING_WITHER_SKELETON_SPAWN_EGG,
                "腐枯凋灵骷髅刷怪蛋",
                "Weeping Wither Skeleton Spawn Egg");

        add("malum.gui.book.entry.void.maledict.weeping_wither", "腐枯凋灵", "Weeping Wither");
        add("malum.gui.book.entry.void.maledict.weeping_wither.description",
            "世界遗留的悲伤",
            "The sorrow the world left behind");
        add("malum.gui.book.entry.page.headline.void.maledict.weeping_wither", "腐枯凋灵", "Weeping Wither");
        add("malum.gui.book.entry.page.text.void.maledict.weeping_wither.1",
            "在这个已经堕入腐枯的世界地 下，我找到了这种残存的生物 。它十分像是在下界见过的凋 灵，"
            + "只是由于世界已然腐枯， 这种凋灵承载了世界遗留的悲 伤，从而变得更加强大。",
            "Beneath this world, already fallen to blight, I found this surviving creature. It closely "
            + "resembles the Withers I once saw in the Nether. Yet, as the world has fallen to blight, this "
            + "Wither bears the sorrow the world left behind, and has become all the stronger for it.");
        add("malum.gui.book.entry.page.text.void.maledict.weeping_wither.2",
            "将世界的泪水灌注于凋灵骷髅 的头颅中，我们可以用这种腐 枯的头颅和哭泣的石头们召唤 腐枯凋灵。",
            "By infusing the tears of the world into Wither Skeleton skulls, we can use these blighted skulls "
            + "and crying stones to summon a Weeping Wither.");
        add("malum.gui.book.entry.page.text.void.maledict.weeping_wither.summoning",
            "如同召唤普通凋灵，先摆出石 头的Ｔ型：横排中间放哭泣的 污秽石，两侧和下方放哭泣的 扭曲石。"
            + "底层两侧留空，再在 顶上并排放置三个腐枯凋灵头 颅。击败它，便能获得腐枯之 星。",
            "As with an ordinary Wither, arrange the stones in a T. Place Crying Tainted Rock at the center "
            + "of the crossbar, with Crying Twisted Rock to either side and beneath it. Leave air beside the "
            + "stem. Place three Blighted Wither Skulls across the top. Defeat it to claim a Blighted Star.");
    }

    private void addDemiurgeTranslations() {
        addBlock(MaledictBlocks.RELIQUARY_ALTAR, "倒悬灵柩祭坛", "Inverted Reliquary Altar");
        add("entity.maledict.demiurge_statue", "亚大伯斯之石像", "Yaldabaoth Statue");
        addItem(MaledictItems.DEMIURGE_STATUE_SPAWN_EGG,
                "亚大伯斯之石像刷怪蛋（未激活）",
                "Yaldabaoth Statue Spawn Egg (Dormant)");
        addItem(MaledictItems.DEMIURGE_STATUE_AWAKENED_SPAWN_EGG,
                "亚大伯斯之石像刷怪蛋（激活）",
                "Yaldabaoth Statue Spawn Egg (Awakened)");
        add("tooltip.maledict.demiurge_statue_spawn_egg",
            "未激活的石像：用腐枯之星唤醒它",
            "A dormant statue: awaken it with a Blighted Star");
        add("sounds.maledict.entity.demiurge.awakening_roar", "亚大伯斯之石像怒吼", "Yaldabaoth Statue roars");
    }

    private void addRavenTranslations() {
        add("entity.maledict.ossiferous", "骨孳者", "The Ossiferous");
        add("entity.maledict.manylimb", "群肢者", "The Manylimb");
        add("entity.maledict.congregate", "群肉", "The Congregate");
        add("entity.maledict.congregate_fragment", "群肉分体", "Congregate Bud");
        add("entity.maledict.hollow_crowned", "空冕者", "The Hollow-Crowned");
        add("sounds.maledict.entity.hollow_crowned.roar", "空冕者威吓咆哮", "The Hollow-Crowned roars");
        add("sounds.maledict.entity.hollow_crowned.sweep", "空冕者横扫", "The Hollow-Crowned sweeps");
        add("sounds.maledict.entity.hollow_crowned.resonate", "空冕者空腔震鸣", "The Hollow-Crowned resonates");
        add("sounds.maledict.entity.hollow_crowned.hurt", "空冕者受伤", "The Hollow-Crowned hurts");
        add("sounds.maledict.entity.hollow_crowned.death", "空冕者死亡", "The Hollow-Crowned dies");
        add("entity.maledict.ruin_keeper", "守墟者", "Ruin Keeper");
        add("entity.maledict.voiceless_priest", "失语祭司", "Voiceless Priest");
        add("entity.maledict.witless_smith", "无智工匠", "Witless Smith");
        add("entity.maledict.mindless_remnant", "失智遗民", "Mindless Remnant");
        add("entity.maledict.carnal", "凡胎", "The Carnal");
        add("entity.maledict.insatiate", "无餍兽", "The Insatiate");
        add("entity.maledict.ossiferous.frost", "霜孳者", "Frost Ossiferous");
        add("entity.maledict.ossiferous.grit", "砾孳者", "Grit Ossiferous");
        add("entity.maledict.ossiferous.salt", "盐孳者", "Salt Ossiferous");
        add("entity.maledict.ossiferous.marsh", "沼孳者", "Marsh Ossiferous");
        add("entity.maledict.bone_arrow", "骨箭", "Bone Arrow");
        add("entity.maledict.bone_spike", "骨刺", "Bone Spike");
        addItem(MaledictItems.BONE_ARROW, "骨箭", "Bone Arrow");
        addItem(MaledictItems.BONE_SPIKE, "骨刺", "Bone Spike");
        add("entity.maledict.proliferant", "增生者", "The Proliferant");
        add("entity.maledict.raven", "渡鸦", "The Raven");
        add("entity.maledict.raven_feather", "渡鸦飞羽", "Raven Feather");
        addItem(MaledictItems.RAVEN_SPAWN_EGG, "渡鸦刷怪蛋", "The Raven Spawn Egg");
        addItem(MaledictItems.RAVEN_FEATHER, "渡鸦羽毛", "Raven Feather");
        add("sounds.maledict.entity.congregate.ambient", "群肉喘息", "Congregate rasps");
        add("sounds.maledict.entity.ruin_keeper.guard", "守墟者格挡", "Ruin Keeper blocks");
        add("sounds.maledict.entity.ruin_keeper.bash", "守墟者盾撞", "Ruin Keeper bashes");
        add("sounds.maledict.entity.voiceless_priest.bell", "失语祭司鸣钟", "Voiceless Priest tolls a bell");
        add("sounds.maledict.entity.witless_smith.ambient", "无智工匠摩擦石壳", "Witless Smith creaks");
        add("sounds.maledict.entity.mindless_remnant.ambient", "失智遗民摩擦石壳", "Mindless Remnant creaks");
        add("sounds.maledict.entity.carnal.ambient", "凡胎喘息", "Carnal rasps");
        add("sounds.maledict.entity.congregate.hurt", "群肉受伤", "Congregate hurts");
        add("sounds.maledict.entity.ruin_keeper.hurt", "守墟者受伤", "Ruin Keeper hurts");
        add("sounds.maledict.entity.voiceless_priest.hurt", "失语祭司受伤", "Voiceless Priest hurts");
        add("sounds.maledict.entity.witless_smith.hurt", "无智工匠受伤", "Witless Smith hurts");
        add("sounds.maledict.entity.mindless_remnant.hurt", "失智遗民受伤", "Mindless Remnant hurts");
        add("sounds.maledict.entity.carnal.hurt", "凡胎受伤", "Carnal hurts");
        add("sounds.maledict.entity.congregate.death", "群肉死亡", "Congregate dies");
        add("sounds.maledict.entity.ruin_keeper.death", "守墟者死亡", "Ruin Keeper dies");
        add("sounds.maledict.entity.voiceless_priest.death", "失语祭司死亡", "Voiceless Priest dies");
        add("sounds.maledict.entity.witless_smith.death", "无智工匠死亡", "Witless Smith dies");
        add("sounds.maledict.entity.mindless_remnant.death", "失智遗民死亡", "Mindless Remnant dies");
        add("sounds.maledict.entity.carnal.death", "凡胎死亡", "Carnal dies");
        add("sounds.maledict.entity.raven.ambient", "渡鸦鸣叫", "Raven calls");
        add("sounds.maledict.entity.raven.hurt", "渡鸦受伤", "Raven hurts");
        add("sounds.maledict.entity.raven.death", "渡鸦死亡", "Raven dies");
        add("sounds.maledict.entity.raven.step", "渡鸦脚步声", "Raven steps");
        add("sounds.maledict.entity.raven.fly", "渡鸦振翅", "Raven flaps");
    }

    private void addVicissitudeTranslations() {
        add("entity.maledict.first_vicissitude", "无常(WIP)", "Vicissitude(WIP)");
        addItem(MaledictItems.FIRST_VICISSITUDE_PHASE_ONE_SPAWN_EGG,
                "无常刷怪蛋（一阶段）",
                "Vicissitude Spawn Egg (Phase One)");
        addItem(MaledictItems.FIRST_VICISSITUDE_PHASE_TWO_SPAWN_EGG,
                "无常刷怪蛋（二阶段）",
                "Vicissitude Spawn Egg (Phase Two)");
        add("sounds.maledict.music.vicissitude.phase_one", "无常：恶客造访", "Vicissitude: An Unwelcome Guest");
        add("sounds.maledict.music.vicissitude.phase_two", "无常：不得已", "Vicissitude: What Cannot Be Helped");
        add("message.maledict.first_vicissitude.adaptation",
            "墨守成规，因循守旧，无常视之如粪土",
            "Rigid convention, blind adherence to the old ways: Vicissitude regards them as filth.");
        add("message.maledict.first_vicissitude.attack",
            "命运总是会将人逼上悬崖，犹如恶客造访",
            "Fate always drives people to the edge of a cliff, like an unwelcome guest calling.");
        add("message.maledict.first_vicissitude.phase_two",
            "所谓无常，就是圣人行走在正道上，依然会遇见的命运",
            "Vicissitude is the fate even sages meet while walking the righteous path.");

        addItem(MaledictItems.CURIO_RETURN_TOKEN, "保管凭证", "Custody Token");
        add("tooltip.maledict.curio_return_token",
            "右键领取被无常没收、尚未归还的饰品。全部交付后凭证才会消失。",
            "Right-click to reclaim confiscated curios that are still in custody. The token only disappears "
            + "once everything has been handed back.");
        add("message.maledict.first_vicissitude.curio_return_pending",
            "还有 %s 件饰品由无常保管：腾出背包或饰品栏空间后会自动归还",
            "%s curio(s) are still in custody: free up inventory or curio slots and they will be returned "
            + "automatically");
        add("message.maledict.first_vicissitude.curio_return_complete",
            "被没收的饰品已全部归还",
            "Every confiscated curio has been returned");

        add("message.maledict.vicissitude_rite.warning",
            "仪式已聆听你的呼唤。然而，回应你的存在必不听命于你。",
            "The ritual has heard your call. What answers will not obey you.");
        add("message.maledict.vicissitude_rite.confirm",
            "再次右键，承担随之而来的后果。",
            "Right-click again to embrace the consequences.");
        add("message.maledict.vicissitude_rite.occupied",
            "附近已有同类存在，无法再次启动召唤仪式。",
            "A being of the same kind is already nearby. The summoning ritual cannot begin.");
        add("message.maledict.vicissitude_rite.cramped",
            "周围的空间太过狭小，无法洞开创口",
            "The surrounding space is too confined to tear open a wound.");
        add("malum.gui.rite." + VICISSITUDE_RITE_ID, "无常仪式", "Rite of Vicissitude");
        add("malum.gui.rite.corrupted_" + VICISSITUDE_RITE_ID, "无常仪式", "Rite of Vicissitude");
        add("malum.gui.rite." + GREATER_RITE_ID, "无常大仪式", "Greater Rite of Vicissitude");
        add("malum.gui.rite.corrupted_" + GREATER_RITE_ID, "无常大仪式", "Greater Rite of Vicissitude");
        add("malum.gui.rite." + ELDRITCH_RITE_ID, "邪术无常仪式(WIP!)", "Eldritch Rite of Vicissitude(WIP!)");
        add("malum.gui.rite.corrupted_" + ELDRITCH_RITE_ID, "邪术无常仪式", "Eldritch Rite of Vicissitude");
        add("malum.gui.rite." + GREATER_ELDRITCH_RITE_ID, "邪术无常大仪式", "Greater Eldritch Rite of Vicissitude");
        add("malum.gui.rite.corrupted_" + GREATER_ELDRITCH_RITE_ID,
            "邪术无常大仪式",
            "Greater Eldritch Rite of Vicissitude");

        add("malum.gui.book.entry." + RITE_ENTRY, "无常仪式", "Rite of Vicissitude");
        add("malum.gui.book.entry." + RITE_ENTRY + ".description",
            "唤来无法收回之物",
            "Calling what cannot be recalled");
        add("malum.gui.book.entry.page.headline." + RITE_ENTRY, "无常仪式", "Rite of Vicissitude");
        add("malum.gui.book.entry.page.text." + RITE_ENTRY + ".1",
            "无常不是我能够创造的存在， 它只是从伤口侵入的影子。遵 从未知的法则，用三枚奥术精 魂 "
            + "开启一扇微小的门扉，四枚推 得更开； 那顺门扉而来之物即是命运的 恶客。",
            "Vicissitude is not a being I can create; it is only a shadow that enters through the wound. By "
            + "laws I do not know, three arcane spirits pry open a crack and four pry it wider - and what "
            + "comes through that door is fate's own unwelcome guest.");
        add("malum.gui.book.entry.page.text." + RITE_ENTRY + ".2",
            "使用邪术精魂会扩大无常仪式 的影响力。更完整的影子照落 在此处，虽然影子很 难说完整。"
            + "而两枚邪术精魂则 会召唤更加完整的一面。",
            "Using eldritch spirits extends the reach of the Rite of Vicissitude. A more complete shadow "
            + "falls upon this place, though a shadow can hardly be called complete. Two eldritch spirits "
            + "summon a more complete aspect still.");
    }

    private void addSacrificeTranslations() {
        add("effect.maledict.sacrifice", "献祭", "Sacrifice");
        add("effect.maledict.sacrifice.description",
            "贤者献祭生命，因而获取智慧。然而并非每一次牺牲都会带来智慧，只有模仿先贤的仪式，"
            + "才有可能获得先贤的智慧",
            "Sages gave their lives in sacrifice, and thereby gained wisdom. Yet not every sacrifice brings "
            + "wisdom: only by imitating the rites of the sages might one gain a sage's wisdom.");
        add("advancements.maledict.wisdom_sacrifice.title", "智慧的牺牲", "Wisdom's Sacrifice");
        add("advancements.maledict.wisdom_sacrifice.description",
            "熬过九天九夜的献祭，获得贤者的智慧。",
            "Survive nine days and nights of sacrifice to gain a sage's wisdom.");
        add("curios.identifier.delusion", "视界", "Vision");
        add("curios.modifiers.delusion", "装备于视界槽位时：", "When equipped in a vision slot:");

        add("malum.gui.rite.corrupted_" + SACRIFICE_RITE_ID, "牺牲仪式", "Rite of Sacrifice");
        add("malum.gui.book.entry.page.text.corrupt_" + SACRIFICE_RITE_ID + ".hover",
            "在撑过献祭后，获得一个额外 的符文槽位和一个视界槽位。",
            "Survive the sacrifice to gain an additional rune slot and a vision slot.");
        add("malum.gui.book.entry." + SACRIFICE_RITE_ENTRY, "牺牲仪式", "Rite of Sacrifice");
        add("malum.gui.book.entry." + SACRIFICE_RITE_ENTRY + ".description", "智慧的代价", "The Price of Wisdom");
        add("malum.gui.book.entry.page.text." + SACRIFICE_RITE_PAGE,
            "智慧从何而来？于一场刻意的 仪式中，使用提尔锋伤害自己 ，妄想获得贤人的智慧，这能 够实现吗？",
            "Where does wisdom come from? Could I truly gain a sage's wisdom by wounding myself with Tyrving "
            + "in a deliberate rite, as I so foolishly hope?");
        add("malum.gui.book.entry.page.text." + SACRIFICE_RITE_PAGE + ".2",
            "在九天九夜的折磨中，我确实 看到了些什么，也知道了些什 么。我的身体有额外的位置能 够刻画符文，"
            + "而我的眼睛变成 了一处门扉。 透过这献祭的视界，我能够更 清楚的看这世界。",
            "Through nine days and nine nights of torment I did see something, and came to know something as "
            + "well. My body has gained another place where runes may be carved, and my eyes have become a "
            + "doorway. Through this sacrificial vision, I can see the world more clearly.");
    }

    private void addAgeOfEnlightenmentTranslations() {
        addItem(MaledictItems.AGE_OF_ENLIGHTENMENT, "启蒙之年", "Age of Enlightenment");
        addItem(MaledictItems.LUNAR_MIDHEAVEN, "月中天", "Lunar Midheaven");
        add("tooltip.maledict.lunar_midheaven.moon", "月之疯狂", "Lunaticus");
        add("tooltip.maledict.lunar_midheaven.moon.desc",
            "施法时，附近的仆从会向各自的目标发射相同的法术投射物。",
            "When you cast a spell, nearby servants fire the same projectiles at their targets.");
        add("tooltip.maledict.lunar_midheaven.mourning", "殁之哀悼", "Mourning the Fallen");
        add("tooltip.maledict.lunar_midheaven.mourning.desc",
            "仆从战死或寿尽时留下悼影。施法时，悼影会向你瞄准的目标发射投射物。",
            "Fallen servants leave shadows that fire at your target when you cast a spell.");
        add("tooltip.maledict.lunar_midheaven.phase",
            "月亮越圆，响应的仆从越多。月光越暗，响应的悼影越多。",
            "A brighter moon calls on more servants, a darker moon on more shadows.");
        add("tooltip.maledict.lunar_midheaven.cost", "额外消耗灵魂能量，冷却时间为6秒。", "Costs extra Soul Energy. 6-second cooldown.");
        add("effect.maledict.age_of_enlightenment", "启蒙之年", "Age of Enlightenment");
        add("effect.maledict.age_of_enlightenment.description",
            "人们把蒙昧与黑暗错认为神圣，你的近战攻击伤害翻倍；每级额外给予 1 点法杖暂存弹数。",
            "People mistake ignorance and darkness for the sacred. Your melee attacks deal double damage; "
            + "each level also grants 1 additional Reserve Staff Charge.");
        add("effect.maledict.age_of_darkness", "黑暗时代", "Age of Darkness");
        add("effect.maledict.age_of_darkness.description",
            "任由野蛮焚烧文明的黑暗时代啊，每级降低 20% 魔法抗性、灵魂护盾容量与灵魂护盾稳固度。",
            "O dark age that lets barbarism burn civilization: each level reduces magic resistance, Soul Ward "
            + "capacity and Soul Ward integrity by 20%.");

        addCurioEffect(CurioEffectKeys.AGE_OF_ENLIGHTENMENT_COOLDOWN,
                       "佩戴时冷却速度加倍",
                       "Cooldowns recover twice as fast while worn");
        addCurioEffect(CurioEffectKeys.AGE_OF_ENLIGHTENMENT_SPIRIT_VOID,
                       "攻击半生命值目标时触发收获精魂时的效果",
                       "Attacking targets at half health triggers spirit-harvesting effects");
        addCurioEffect(CurioEffectKeys.AGE_OF_ENLIGHTENMENT_ENLIGHTENMENT,
                       "击杀敌人时获得启蒙之年，已有则延长时间",
                       "Slaying an enemy grants Age of Enlightenment, or extends its duration if already active");
        add("tooltip.maledict.age_of_enlightenment.hold_shift",
            "按住 Shift 追问一个不该问的问题",
            "Hold Shift to ask a question better left unasked");
        add("tooltip.maledict.age_of_enlightenment.shift",
            "黑暗的时代曾经存在过吗",
            "Did an age of darkness ever exist?");
        add("tooltip.maledict.age_of_enlightenment.shift.enlightened",
            "那无穷，无限，永动的启蒙之年啊",
            "O infinite, boundless, ever-turning Age of Enlightenment");
    }

    private void addEmperorInTheEggshellTranslations() {
        addItem(MaledictItems.EMPEROR_IN_THE_EGGSHELL, "蛋壳中的皇帝", "The Emperor within the Eggshell");
        addItem(MaledictItems.STARWATER_REFLECTION, "镜水映星", "Starwater Reflection");
        addItem(MaledictItems.CRIMSONTHREAD_FINGERS, "绯玉牵丝镯", "Ruby Threadweaver's Bangle");
        add("tooltip.maledict.crimsonthread_fingers", "攻击蓄力超过90%时挥击，牵住16格内至多5名敌人，各造成3点伤害",
                "Swing above 90% charge to thread up to 5 enemies within 16 blocks for 3 damage each.");
        addItem(MaledictItems.CRIMSONTHREAD_BRACELET, "绛缕手环", "Crimsonthread Bracelet");
        add("tooltip.maledict.crimsonthread_bracelet", "与32格内的宠物和召唤物均衡生命比例，差距越大，转移越快",
                "Share health with pets and summons within 32 blocks. Larger health percentage gaps close faster.");
        addCurioEffect(CurioEffectKeys.STARWATER_REFLECTION_DEFLECTION,
                       "佩戴时，第一枚弹射物的发射方向随机偏移。", "While worn, your first projectile veers off course at launch.");
        addCurioEffect(CurioEffectKeys.STARWATER_REFLECTION_TRACKING,
                       "第二枚弹射物通常追踪前方的敌对生物，随后循环。",
                       "Your second projectile usually homes in on hostile mobs ahead, then the cycle repeats.");
        add("tooltip.maledict.starwater_reflection.synergy", "连携：%s", "Synergy: %s");
        add("tooltip.maledict.starwater_reflection.acceleration",
            "第二枚弹射物以 1.25 倍初速飞出，随后循环。",
            "Your second projectile launches at 1.25× speed, then the cycle repeats.");
        addCurioEffect(CurioEffectKeys.EMPEROR_IN_THE_EGGSHELL_WINDOW,
                       "受击后获得 %s tick 的特殊无敌帧",
                       "Gain %s ticks special invulnerability after hit");
        addCurioEffect(CurioEffectKeys.EMPEROR_IN_THE_EGGSHELL_GUARD,
                       "受到的伤害不会超过最大生命的 %s%%",
                       "Max damage taken would not be less than %s%% of Max health");
    }

    private void addBleedingEyeTranslations() {
        addItem(MaledictItems.BLEEDING_EYE, "流血之眼", "Bleeding Eye");
        add("tooltip.maledict.bleeding_eye", "鲜红", "Bright red");
        add("malum.gui.book.entry." + BLEEDING_EYE_ENTRY, "流血之眼", "Bleeding Eye");
        add("malum.gui.book.entry." + BLEEDING_EYE_ENTRY + ".description", "门扉之遗", "The left of Door");
        add("malum.gui.book.entry.page.headline." + BLEEDING_EYE_ENTRY, "流血之眼", "Bleeding Eye");
        add("malum.gui.book.entry.page.text." + BLEEDING_EYE_ENTRY + ".1",
            "提尔锋干净的切下了我的一只 眼睛。这是预期的牺牲。",
            "Tyrving cleanly cut out one of my eyes. It was the sacrifice I had expected.");
        add("malum.gui.book.entry.page.text." + BLEEDING_EYE_ENTRY + ".2",
            "这留下的眼睛因而被祝圣，\n仍然在源源不断的露出鲜血。\n 一片鲜红。但是值得。",
            "The eye that remained was consecrated by it,\nand still bleeds without end.\nEverything is "
            + "stained crimson. But it was worth it.");

        addItem(MaledictItems.HANGMAN_FOOL, "倒吊人的愚见", "Hangman`s fool");
        add("tooltip.maledict.hangman_fool.flavor.0",
            "献出力量，以求取人智",
            "\"strength\" is sacrificed for \"human wisdom\"");
        add("tooltip.maledict.hangman_fool.flavor.1",
            "智性虽有缺陷，却并非谬误",
            "Intelligence that mortals grasp is flawed, it cannot be said to be false");
        add("tooltip.maledict.hangman_fool.flavor.2",
            "沉沦于黑暗，以期光明",
            "Light sinks into the dark, seeking to redeem the radiance.");
        add("tooltip.maledict.hangman_fool.flavor.3", "", "");
        add("tooltip.maledict.hangman_fool.flavor.4", "", "");
        add("entity.maledict.hangman_trap", "倒吊人的陷阱法阵", "Hangman's Trap Circle");
        addCurioEffect(CurioEffectKeys.HANGMAN_FOOL_TRAP,
                       "弹射物落到方块上留下陷阱法阵，接触生物时触发原有命中效果",
                       "Projectiles leave a trap on blocks, triggering their original hit effects on contact");
        addCurioEffect(CurioEffectKeys.HANGMAN_FOOL_REFLECT,
                       "有概率反弹弹射物，生命越低概率越高",
                       "Chance to reflect projectiles increases as health falls");
        addCurioEffect(CurioEffectKeys.HANGMAN_FOOL_RELAY,
                       "弹射物从自身16格内的法阵按近到远轮流射出，瞄准视线64格内的首个实体或方块，不消耗法阵",
                       "Shots cycle through your circles within 16 blocks, nearest first, aiming at the first entity or "
                       + "block within 64 blocks of your gaze without consuming circles");
        addCurioEffect(CurioEffectKeys.HANGMAN_FOOL_RESTRICTIONS,
                       "无法举盾或触发不死图腾",
                       "Cannot raise shields or activate totems of undying");
        add("malum.gui.book.entry.page.headline." + HANGMAN_FOOL_PAGE, "倒吊人的愚见", "Hangman`s fool");
        add("malum.gui.book.entry.page.text." + HANGMAN_FOOL_PAGE + ".1",
            "升临高天，\n落入深谷。\n 倒吊自身，\n坠入深井，",
            "Ascend to the highest heavens,\ndescend into the deepest abyss.\nHang thyself inverted,\nand "
            + "plunge into the bottomless well.");
        add("malum.gui.book.entry.page.text." + HANGMAN_FOOL_PAGE + ".2",
            "让灵知踏过七重长阶，\n借以倒映纯粹的真知。\n 我的功业将成。",
            "Let gnosis traverse the sevenfold stair,\nthat it may reflect the purest truth.\nMy Great Work "
            + "is nigh upon completion.");

        addItem(MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS, "女祭司之灵相", "Eidolon of the High Priestess");
        add("entity.maledict.soul_echo", "灵魂残影", "Soul Echo");
        addCurioEffect(CurioEffectKeys.HIGH_PRIESTESS_LIFE_MANIFESTATION,
                       "生命显影：看见16格内生物的轮廓，包括隔墙与隐身的生物，仅自己可见。",
                       "Life Manifestation: only you see the outlines of living creatures within 16 blocks, even through "
                       + "walls or invisibility.");
        addCurioEffect(CurioEffectKeys.HIGH_PRIESTESS_SOUL_DISPLACEMENT,
                       "灵魂离位：法术命中使目标在原地留下3秒残影。法术击中残影会伤及本体，但不会刷新残影。",
                       "Soul Displacement: spell hits leave a 3-second echo where the target stood. Spells hitting the "
                       + "echo damage its body without refreshing the echo.");
        addCurioEffect(CurioEffectKeys.HIGH_PRIESTESS_WOUND_YET_TO_COME,
                       "未至之伤：伤害与治疗缓慢结算。造成伤害时获得等量治疗，先抵消待结算伤害，余量再缓慢回复生命。",
                       "The Wound Yet to Come: damage and healing settle gradually. Damage dealt grants equal healing, "
                       + "first canceling pending damage, then gradually restoring health with any remainder.");
        add("malum.gui.book.entry.page.headline." + HIGH_PRIESTESS_PAGE,
            "女祭司之灵相",
            "Eidolon of the High Priestess");
        add("malum.gui.book.entry.page.text." + HIGH_PRIESTESS_PAGE + ".1",
            "在面纱之后，渴望超越的道路",
            "Beyond the veil, yearning for the path to transcendence.");
    }

    /**
     * 「坠落的资格」：流血之眼正下方第十格的纯正文条目，只挂一页。
     *
     * <p>中文四段、每 13 个可见字补一个空格；英文照中文同一处分段，四段之间用 {@code \n} 分行。
     * 英文十七行超过 {@code TextPage} 的十六行，作者要先看一页硬塞的实际效果，暂不拆续页。
     */
    private void addRightToFallTranslations() {
        add("malum.gui.book.entry." + RIGHT_TO_FALL_ENTRY, "坠落的资格", "The Right to Fall");
        add("malum.gui.book.entry." + RIGHT_TO_FALL_ENTRY + ".description",
            "唯有鲜血得以见证",
            "Only Blood May Bear Witness");
        add("malum.gui.book.entry.page.text." + RIGHT_TO_FALL_ENTRY + ".1",
            "并非所有坠入哭泣之井的人， 都有资格抵达它的彼岸。 \n"
            + "那些仅凭凡俗之眼窥探深渊的 人，终究只会遭到拒绝。 \n"
            + "或许，唯有抛却凡造的肉眼， 以鲜血铸就新的视界，才能看 见井底真正的道路。 \n"
            + "届时，请不必畏惧坠落。",
            "Not all who descend into the Weeping Well are worthy of reaching the realm beyond.\n"
            + "Those who gaze into the abyss with naught but mortal eyes shall find themselves rejected.\n"
            + "Perhaps only by forsaking the eyes of flesh and forging a new vision in blood can one behold "
            + "the true path at the bottom of the well.\n"
            + "Only then, fear not the fall.");
    }

    private void addEnchantmentsTranslations() {
        add("enchantment.maledict.ectoplasm", "灵质", "Ectoplasm");
        add("enchantment.maledict.ectoplasm.desc",
            "每级使射出的箭矢速度提高 8%，每发消耗背包中（等级 + 1）÷ 2 枚精魂；精魂不足时不生效。",
            "Each level increases arrow speed by 8%. Each shot consumes (level + 1) / 2 spirits from your "
            + "inventory; the enchantment has no effect without enough spirits.");

        add("enchantment.maledict.reminiscence", "追忆", "Reminiscence");
        add("enchantment.maledict.reminiscence.desc",
            "射出的箭矢可穿过一次方块，能够穿透的厚度为 2 + 等级 格。",
            "Arrows can pass through blocks once, up to a thickness of 2 + level blocks.");

        add("enchantment.maledict.aftertaste", "回味", "Aftertaste");
        add("enchantment.maledict.aftertaste.desc",
            "镰刀命中时，按这一击占目标最大生命的比例，尝到其掉落物本可提供的饥饿与饱食度；1 至 3 级分别回复 "
            + "50%、60%、70%，掉落物附带的食物效果也会一并生效。",
            "When a scythe strikes, you taste the hunger and saturation that the target's drops would "
            + "restore, scaled by the damage dealt as a fraction of its maximum health. Levels 1 to 3 restore "
            + "50%, 60% and 70% of that amount, respectively. Any food effects from those drops also apply.");

        add("enchantment.maledict.diplopia", "复视", "Diplopia");
        add("enchantment.maledict.diplopia.desc",
            "回旋投出的镰刀每级额外分裂出一把幻影镰刀。幻影造成本体 50% 的伤害。",
            "Each level of Rebound throws one additional phantom scythe. Phantoms deal 50% of the original "
            + "throw's damage");
    }

    private void addAxesTranslations() {
        addItem(MaledictItems.MELTFALL_AXE, "熔坠之斧", "Meltfall Axe");
        add("tooltip.maledict.meltfall_axe.flavor",
            "熔炼，坠落，秘仪的开始",
            "Smelting, falling, the beginning of the mysteries");
        add("malum.gui.book.entry.maledict.meltfall_axe", "熔坠之斧", "Meltfall Axe");
        add("malum.gui.book.entry.maledict.meltfall_axe.description",
            "熔炼，坠落，秘仪的开始",
            "Smelting, falling, the beginning of the mysteries");
        add("malum.gui.book.entry.page.headline.maledict.meltfall_axe", "熔坠之斧", "Meltfall Axe");
        add("malum.gui.book.entry.page.text.maledict.meltfall_axe.1",
            "将腐枯的随机性拟化为堕落， 我得到了一种极其不受控的武 器。",
            "By giving the randomness of blight the form of Descent, I have created an extremely "
            + "uncontrollable weapon.");
        add("malum.gui.book.entry.page.text.maledict.meltfall_axe.2",
            "持有它会使造成和受到的伤害 都大大提升。",
            "Holding it greatly increases both the damage I deal and the damage I take.");

        addItem(MaledictItems.LOVER_AXE, "恋人之斧", "The Lover's AX");
        add("tooltip.maledict.lover_axe.flavor", "纵然是死亡也无法使我们分离", "Even death cannot part us");
        add("malum.gui.book.entry." + LOVER_AXE_ENTRY, "恋人之斧", "The Lover's AX");
        add("malum.gui.book.entry." + LOVER_AXE_ENTRY + ".description",
            "纵然是死亡也无法使我们分离", "Even death cannot part us");
        add("malum.gui.book.entry.page.headline." + LOVER_AXE_ENTRY, "恋人之斧", "The Lover's AX");
        add("malum.gui.book.entry.page.text." + LOVER_AXE_ENTRY + ".1",
            "以熔坠之斧为底，用折辉铅铋 共晶与精魂再行灌注。斧刃每 次有效近战命中都会削去目标 "
            + "百分之二的最大生命值，创伤 在目标真正死亡后才会消失。",
            "Infuse the Meltfall Axe again with Refracted Lead–Bismuth Eutectic and spirits. "
            + "Each effective melee hit cuts the target's maximum health by 2%. The wounds fade only on true death.");
        add("tooltip.maledict.lover_axe.wound",
            "每次有效近战命中使目标最大生命值降低 2%，真正死亡后清除。",
            "Each effective melee hit reduces the target's maximum health by 2%, cleared on true death.");
        add("tooltip.maledict.lover_axe.descent",
            "主手或副手持有时每秒增加 0.1 堕落；离手每秒减少 0.1。",
            "Gain 0.1 Descent per second in either hand; lose 0.1 per second when not held.");
        add("tooltip.maledict.lover_axe.charged",
            "蓄力至少 90% 的有效命中额外增加 2 堕落。",
            "Effective hits with at least 90% charge grant 2 additional Descent.");
        add("attribute.name.maledict.descent", "堕落", "Descent");
        add("attribute.name.maledict.descent.desc",
            "提高造成与受到的伤害，倍率随双方堕落值之和增加而增加",
            "Increases damage dealt and taken, with the multiplier increasing as the sum of both entities' "
            + "Descent rises");
    }

    /**
     * 伯爵的礼杖：铁剑档的仪式剑。移速那一条由属性修饰符自己显示，这里只补可见度那一句——
     * 数字跟着配置走，所以文案里留一个百分比占位符。
     */
    private void addBaronStaffTranslations() {
        addItem(MaledictItems.BARON_CEREMONIAL_STAFF, "男爵的礼杖", "Ceremonial Staff of the Baron");
        add("tooltip.maledict.baron_ceremonial_staff.concealment",
            "手持时降低生物 %s%% 仇恨范围。",
            "In either hand: mobs only notice you within %s%% of their detection range.");
    }

    private void addBowsTranslations() {
        add("entity.maledict.probe_arrow", "箭", "Arrow");
        add("entity.maledict.probe_spectral_arrow", "光灵箭", "Spectral Arrow");
        addItem(MaledictItems.REMEMBRANCE_BOW, "思念弓", "Remembrance Bow");
        add("malum.gui.book.entry.maledict.remembrance_bow", "思念弓", "Remembrance Bow");
        add("malum.gui.book.entry.maledict.remembrance_bow.description", "穿越阻隔的思念", "Longing Beyond Barriers");
        add("malum.gui.book.entry.page.headline.maledict.remembrance_bow", "思念弓", "Remembrance Bow");
        add("malum.gui.book.entry.page.text.maledict.remembrance_bow.1",
            "若能汇集末影人的魔法并以星 灵织物承载，就能使灵魂木产 生奇妙的性质。",
            "Gathering the magic of endermen into Astral Weave can give Soulwood wondrous properties.");
        add("malum.gui.book.entry.page.text.maledict.remembrance_bow.2",
            "拉动这种材质的弓只需要一般 弓一半的时间，射出的箭矢不 仅更快，还可以有限度的穿过 "
            + "方块。逆转末影人魔法的效果 则足以让其击中末影人自身。",
            "A bow made from this wood takes half as long to draw as an ordinary bow. Its arrows fly faster "
            + "and can pass through blocks to a limited depth. Reversing the effect of enderman magic even lets "
            + "these arrows strike endermen themselves.");

        addItem(MaledictItems.ELEGY_BOW, "哀歌弓", "Elegy Bow");
        add("malum.gui.book.entry." + ELEGY_BOW_ENTRY, "哀歌弓", "Elegy Bow");
        add("malum.gui.book.entry." + ELEGY_BOW_ENTRY + ".description", "停不下的思念", "Remembrance Without Respite");
        add("malum.gui.book.entry.page.headline." + ELEGY_BOW_ENTRY, "哀歌弓", "Elegy Bow");
        add("malum.gui.book.entry.page.text." + ELEGY_BOW_ENTRY + ".1",
            "我走不出来。  我走不出来。  我走不出来。  我走不出来。  我走不出来。  我走不出来。  我走不出来。",
            "I cannot move on. I cannot move on. I cannot move on. I cannot move on. I cannot move on. I "
            + "cannot move on. I cannot move on.");
        add("malum.gui.book.entry.page.text." + ELEGY_BOW_ENTRY + ".2",
            "我走不出来。  我走不出来。  我走不出来。  我走不出来。  我将我不止息的哀歌灌注到弓 中，"
            + "使之具有了满蓄力自动发 射的能力。",
            "I cannot move on. I cannot move on. I cannot move on. I cannot move on. I poured my unceasing "
            + "elegy into the bow, allowing it to fire automatically at full draw.");
    }

    private void addSpiritArrowsTranslations() {
        add("malum.gui.book.entry.maledict.spirit_arrows", "精魂箭", "Spirit Arrows");
        add("malum.gui.book.entry.maledict.spirit_arrows.description", "以精魂为锋", "Spirits for arrowheads");
        add("malum.gui.book.entry.page.headline.maledict.spirit_arrows", "精魂箭", "Spirit Arrows");
        add("malum.gui.book.entry.page.text.maledict.spirit_arrows.1",
            "我试着以精魂代替燧石，制成 了八种箭矢。它们可以用弓或 弩射出，命中时也能暴露生物 的灵魂。"
            + "不同精魂的性质仍留 在箭头上，选对箭矢，便能省 去不少麻烦。",
            "I tried replacing flint with spirits and made eight kinds of arrows. They can be fired from bows "
            + "or crossbows, and expose the souls of creatures they strike. Each spirit retains its nature in "
            + "the arrowhead. Choosing the right arrow can spare me a good deal of trouble.");

        addItem(MaledictItems.SACRED_SPIRIT_ARROW, "神圣精魂箭", "Sacred Spirit Arrow");
        add("malum.gui.book.entry.maledict.sacred_spirit_arrow", "神圣精魂箭", "Sacred Spirit Arrow");
        add("malum.gui.book.entry.maledict.sacred_spirit_arrow.description", "驱逐亡者", "Driving back the dead");
        add("malum.gui.book.entry.page.headline.maledict.sacred_spirit_arrow", "神圣精魂箭", "Sacred Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.sacred_spirit_arrow.1",
            "神圣精魂排斥死而不息之物。 对亡灵生物造成的箭矢伤害提 高一半。",
            "Sacred spirits reject those who persist beyond death. Arrow damage against undead creatures is "
            + "increased by half.");

        addItem(MaledictItems.WICKED_SPIRIT_ARROW, "邪恶精魂箭", "Wicked Spirit Arrow");
        add("malum.gui.book.entry.maledict.wicked_spirit_arrow", "邪恶精魂箭", "Wicked Spirit Arrow");
        add("malum.gui.book.entry.maledict.wicked_spirit_arrow.description", "侵蚀生者", "Preying on the living");
        add("malum.gui.book.entry.page.headline.maledict.wicked_spirit_arrow", "邪恶精魂箭", "Wicked Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.wicked_spirit_arrow.1",
            "邪恶精魂更善于侵蚀生者。对 非亡灵生物造成的箭矢伤害提 高一半。",
            "Wicked spirits are better suited to harming the living. Arrow damage against creatures that are "
            + "not undead is increased by half.");

        addItem(MaledictItems.ARCANE_SPIRIT_ARROW, "奥术精魂箭", "Arcane Spirit Arrow");
        add("malum.gui.book.entry.maledict.arcane_spirit_arrow", "奥术精魂箭", "Arcane Spirit Arrow");
        add("malum.gui.book.entry.maledict.arcane_spirit_arrow.description", "箭锋之外", "Beyond the arrowhead");
        add("malum.gui.book.entry.page.headline.maledict.arcane_spirit_arrow", "奥术精魂箭", "Arcane Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.arcane_spirit_arrow.1",
            "奥术精魂将魔法一同送入伤口 。命中后，额外造成三点有力 的伤害。",
            "Arcane spirits carry magic into the wound. On hit, they deal 3 additional points of potent damage.");

        addItem(MaledictItems.ELDRITCH_SPIRIT_ARROW, "邪术精魂箭", "Eldritch Spirit Arrow");
        add("malum.gui.book.entry.maledict.eldritch_spirit_arrow", "邪术精魂箭", "Eldritch Spirit Arrow");
        add("malum.gui.book.entry.maledict.eldritch_spirit_arrow.description", "伤口的回响", "An echo in the wound");
        add("malum.gui.book.entry.page.headline.maledict.eldritch_spirit_arrow", "邪术精魂箭", "Eldritch Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.eldritch_spirit_arrow.1",
            "邪术精魂使箭矢的伤害有了回 响。命中后，额外造成相当于 箭矢伤害一半的有力的伤害。 "
            + "这一份不计暴击增伤。",
            "Eldritch spirits make the arrow's damage echo. On hit, they deal additional potent damage equal "
            + "to half the arrow's damage, excluding bonus damage from critical hits.");

        addItem(MaledictItems.AERIAL_SPIRIT_ARROW, "澄空精魂箭", "Aerial Spirit Arrow");
        add("malum.gui.book.entry.maledict.aerial_spirit_arrow", "澄空精魂箭", "Aerial Spirit Arrow");
        add("malum.gui.book.entry.maledict.aerial_spirit_arrow.description", "乘风而行", "Riding the wind");
        add("malum.gui.book.entry.page.headline.maledict.aerial_spirit_arrow", "澄空精魂箭", "Aerial Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.aerial_spirit_arrow.1",
            "澄空精魂使箭矢更加轻快。射 出时的速度提高一半，也因此 飞得更远，命中更重。",
            "Aerial spirits lend the arrow swiftness. Its launch speed is increased by half, allowing it to "
            + "fly farther and strike harder.");

        addItem(MaledictItems.AQUEOUS_SPIRIT_ARROW, "碧水精魂箭", "Aqueous Spirit Arrow");
        add("malum.gui.book.entry.maledict.aqueous_spirit_arrow", "碧水精魂箭", "Aqueous Spirit Arrow");
        add("malum.gui.book.entry.maledict.aqueous_spirit_arrow.description", "穿行水中", "Through the water");
        add("malum.gui.book.entry.page.headline.maledict.aqueous_spirit_arrow", "碧水精魂箭", "Aqueous Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.aqueous_spirit_arrow.1",
            "碧水精魂使箭矢得以穿行水中 。在水中不会受到额外阻力， 也不会因重力下坠。",
            "Aqueous spirits let the arrow travel through water without the added drag or the downward pull "
            + "of gravity.");

        addItem(MaledictItems.EARTHEN_SPIRIT_ARROW, "大地精魂箭", "Earthen Spirit Arrow");
        add("malum.gui.book.entry.maledict.earthen_spirit_arrow", "大地精魂箭", "Earthen Spirit Arrow");
        add("malum.gui.book.entry.maledict.earthen_spirit_arrow.description", "沉重的箭锋", "A weightier arrowhead");
        add("malum.gui.book.entry.page.headline.maledict.earthen_spirit_arrow", "大地精魂箭", "Earthen Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.earthen_spirit_arrow.1",
            "大地精魂使箭头更加沉重。基 础伤害提高一点五，实际增加 的伤害随箭矢速度而变化。",
            "Earthen spirits lend weight to the arrowhead. Base damage is increased by 1.5; the actual damage "
            + "gained varies with the arrow's speed.");

        addItem(MaledictItems.INFERNAL_SPIRIT_ARROW, "狱火精魂箭", "Infernal Spirit Arrow");
        add("malum.gui.book.entry.maledict.infernal_spirit_arrow", "狱火精魂箭", "Infernal Spirit Arrow");
        add("malum.gui.book.entry.maledict.infernal_spirit_arrow.description", "无处遁形", "Nowhere to hide");
        add("malum.gui.book.entry.page.headline.maledict.infernal_spirit_arrow", "狱火精魂箭", "Infernal Spirit Arrow");
        add("malum.gui.book.entry.page.text.maledict.infernal_spirit_arrow.1",
            "狱火精魂使箭矢燃烧，能够点 燃目标。命中后还会使目标发 光十秒，让它无处遁形。",
            "Infernal spirits set the arrow ablaze, allowing it to ignite its target. On hit, the target also "
            + "glows for 10 seconds, leaving it nowhere to hide.");
    }

    private void addIncursusBladeTranslations() {
        addItem(MaledictItems.INCURSUS_BLADE, "神侵恶刃", "The Incursus Blade");
        add("attribute.name.maledict.powder_snow_damage", "冻结伤害", "Freezing Damage");
        add("attribute.name.maledict.transcend_omen", "超越预兆", "Transcend Omen");
        add("attribute.name.maledict.transcend_omen.desc",
            "与恶念转化互相抵消，余量按转化配方消耗部分护甲、护甲韧性与魔抗，以独立乘区按百分比增强法术属性。"
            + "仅增强已偏离默认值的法术属性；多条有效路线分摊收益，共用防御只扣除一次。",
            "Cancels Malignant Conversion, then uses the remainder to trade some armor, armor toughness and "
            + "magic resistance for percentage increases to magical attributes through its conversion recipes, "
            + "multiplying their existing totals. Only magical attributes already different from their default "
            + "values participate. Active routes share the gains, while shared defenses are "
            + "consumed only once.");

        add("sounds.maledict.item.incursus_blade.throw",
            "神侵恶刃：清脆的鸣叫 回旋而去",
            "Incursus Blade: Keening, Whirling Away");
        add("sounds.maledict.item.incursus_blade.recall",
            "神侵恶刃：撕风裂帛 金声玉振",
            "Incursus Blade: Rending Wind and Silk, Ringing Gold and Jade");
        add("sounds.maledict.item.incursus_blade.ascension", "神侵恶刃：振翅", "Incursus Blade: Wings Beat");
        add("sounds.maledict.item.incursus_blade.slash", "神侵恶刃：侵蚀", "Incursus Blade: Erosion");
        add("sounds.maledict.item.incursus_blade.crit", "神侵恶刃：狂喜咆哮", "Incursus Blade: Ecstatic Roar");

        add("sounds.maledict.item.cankerbringer.unlock", "孳疮者：解扣", "Cankerbringer: Unlatched");
        add("sounds.maledict.item.cankerbringer.prime", "孳疮者：装药", "Cankerbringer: Charged");
        add("sounds.maledict.item.cankerbringer.fire", "孳疮者：开火", "Cankerbringer: Fired");
        add("sounds.maledict.item.cankerbringer.lock", "孳疮者：合扣", "Cankerbringer: Latched");

        add("tooltip.maledict.incursus_blade.description",
            "吞噬精魂成长，向周身挥出锋刃的凶邪镰刀。",
            "A sinister scythe that grows by devouring spirits and sweeps its blade around the wielder.");
        add("tooltip.maledict.incursus_blade.unlock_hint",
            "精魂之力均到达神圣之数会解锁更本征的力量",
            "When all spirit power reaches the sacred number, a more intrinsic power is unlocked.");
        add("tooltip.maledict.incursus_blade.hold_shift", "按住 Shift 查看精魂详情", "Hold Shift for spirit details");
        add("tooltip.maledict.incursus_blade.infusion",
            "拿起恶刃右键精魂或精魂袋，或拿起精魂或袋子右键恶刃。",
            "Right-click spirits or a pouch with the blade, or right-click the blade with either.");
        add("tooltip.maledict.incursus_blade.infuse_jar",
            "用恶刃右键背包里或地上的精魂罐。",
            "Right-click a spirit jar with the blade in your inventory or in the world.");
        add("tooltip.maledict.incursus_blade.infuse_matching",
            "在自己的背包中，拿起恶刃 Ctrl + 右键精魂，吞噬全部同类散装精魂。",
            "In your inventory, Ctrl + right-click a spirit with the blade to consume all loose spirits of that type.");
        add("tooltip.maledict.incursus_blade.cost_out_of_range", "超出数值范围", "Out of range");
        add("message.maledict.incursus_blade.infused_single",
            "已吞噬 %1$s 个%2$s，强化 +%3$s 级", "Consumed %1$s %2$s. Gained %3$s levels.");
        add("message.maledict.incursus_blade.infused_many",
            "已吞噬 %1$s 个精魂，强化共 +%2$s 级", "Consumed %1$s spirits. Gained %2$s levels in total.");
        add("tooltip.maledict.incursus_blade.spirit.earthen",
            "大地 %s（%s/%s）：攻击力",
            "Earthen %s (%s/%s): Attack damage");
        add("tooltip.maledict.incursus_blade.spirit.aqueous",
            "碧水 %s（%s/%s）：冻结伤害",
            "Aqueous %s (%s/%s): Freezing damage");
        add("tooltip.maledict.incursus_blade.spirit.arcane",
            "奥术 %s（%s/%s）：魔法伤害",
            "Arcane %s (%s/%s): Magic damage");
        add("tooltip.maledict.incursus_blade.spirit.aerial",
            "澄空 %s%%（%s/%s）：净化随机负面并获得随机正面效果",
            "Aerial %s%% (%s/%s): Remove random harmful effects and gain random beneficial effects");
        add("tooltip.maledict.incursus_blade.spirit.sacred",
            "神圣 %s%%（%s/%s）：缩短敌方正面效果，延长或施加负面效果",
            "Sacred %s%% (%s/%s): Shorten enemies' beneficial effects; extend or inflict harmful effects");
        add("tooltip.maledict.incursus_blade.spirit.infernal",
            "狱火 %s（%s/%s）：抢夺 +%s",
            "Infernal %s (%s/%s): Looting +%s");
        add("tooltip.maledict.incursus_blade.spirit.eldritch",
            "邪术 %s%%（%s/%s）：将部分伤害转化为伤害吸收值（有上限），并立即恢复灵魂护盾",
            "Eldritch %s%% (%s/%s): Convert a portion of damage into absorption up to a cap, and immediately "
            + "restore Soul Ward");
        add("tooltip.maledict.incursus_blade.spirit.wicked",
            "邪恶 %s%%（%s/%s）：暴击伤害",
            "Wicked %s%% (%s/%s): Critical damage");

        add("malum.gui.book.entry.void.maledict.incursus_blade", "神侵恶刃", "The Incursus Blade");
        add("malum.gui.book.entry.void.maledict.incursus_blade.description", "永无止境的饥渴", "A hunger without end");
        add("malum.gui.book.entry.page.headline.void.maledict.incursus_blade", "神侵恶刃", "The Incursus Blade");
        add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.1",
            "也许是坠井击碎了我对禁忌的 畏怖。恶念白镴对知识消退的 渴望铸造了挽魂锋镰。",
            "Perhaps falling into the well shattered my fear of the forbidden. Malignant Pewter's hunger for "
            + "the erosion of knowledge forged the Edge of Deliverance.");
        add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.2",
            "那么能否将这种排斥转化为一 种显性的魔法性质呢？之前的 研究提醒了我，如果能够构建 "
            + "一个动态稳定的环境，在八种 精魂脉动的刺激下，也许第九 种奥术能量的脉动得以显现。",
            "Could that rejection be transformed into an overt magical property? My earlier research reminded "
            + "me that, if I could construct a dynamically stable environment, the pulses of the eight spirits "
            + "might provoke the pulse of a ninth arcane energy to reveal itself.");
        add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.3",
            "最后我得到了这种武器，挽魂 锋镰本身的意志被虚空吞噬殆 尽，这片空无渴求着吞并一切 ，"
            + "而八种精魂完全受其操控， 甚至脉动被扭曲，从而对外展 现出意料之外的能力。",
            "At last I obtained this weapon. The will within the Edge of Deliverance was utterly devoured by "
            + "the void. This emptiness hungers to consume everything, while the eight spirits submit entirely "
            + "to its control; even their pulses are distorted, manifesting unexpected abilities.");
        add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.4",
            "随着投入精魂数量的增加，这 柄武器也更加的难以捉摸。我 将之称为神侵恶刃，并希望这 "
            + "片虚空能够满足于脉动。",
            "As more spirits are offered, the weapon becomes ever more inscrutable. I have named it the "
            + "Incursus Blade, and hope this void can be sated by the pulses.");
    }

    private void addAufhebenLightwardTranslations() {
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET, "扬弃逐光头盔", "Aufheben Lightward Helmet");
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE, "扬弃逐光胸甲", "Aufheben Lightward Chestplate");
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS, "扬弃逐光护腿", "Aufheben Lightward Leggings");
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS, "扬弃逐光靴子", "Aufheben Lightward Boots");
        add("tooltip.maledict.aufheben_lightward.broken", "已损坏，修复后可用", "Broken — repair to use");
        add("tooltip.maledict.aufheben_lightward.set", "套装效果（%s/6）", "Set effect (%s/6)");
        add("tooltip.maledict.aufheben_lightward.composition", "扬弃逐光套装组成：", "Aufheben Lightward set:");
        add("tooltip.maledict.aufheben_lightward.composition.armor",
            "扬弃逐光头盔，扬弃逐光胸甲，扬弃逐光护腿，扬弃逐光靴子",
            "Aufheben Lightward Helmet, Aufheben Lightward Chestplate, Aufheben Lightward Leggings, Aufheben "
            + "Lightward Boots");
        add("tooltip.maledict.aufheben_lightward.composition.weapons",
            "神侵恶刃，熔坠之斧，恋人之斧",
            "The Incursus Blade, Meltfall Axe, Lover's Axe");
        add("tooltip.maledict.aufheben_lightward.effect.2",
            "2：弃形：灵魂护盾尚存时移动速度 +15%",
            "2: Abnegation of Flesh: +15% movement speed while the Soul Ward holds");
        add("tooltip.maledict.aufheben_lightward.effect.3",
            "3：以魂代形：灵魂护盾尚存时额外抵消 %s%% 的最终伤害",
            "3: Soul over Flesh: absorb a further %s%% of the final damage while the Soul Ward holds");
        add("tooltip.maledict.aufheben_lightward.effect.4",
            "4：未竟飞升：附魔等级按灵魂护盾充盈度 +1 / +2 / +3",
            "4: Unfulfilled Ascension: enchantment levels +1 / +2 / +3 by Soul Ward fill");
        add("tooltip.maledict.aufheben_lightward.effect.5", "5：武器攻击更加真实", "5: Weapon attacks land more truly");
        add("tooltip.maledict.aufheben_lightward.enchantment", "%s（%s+%s）", "%s (%s+%s)");

        add("malum.gui.book.entry." + AUFHEBEN_ARMOR_ENTRY, "扬弃逐光盔甲", "Aufheben Lightward Armor");
        add("malum.gui.book.entry." + AUFHEBEN_ARMOR_ENTRY + ".description", "未竟的飞升", "Ascension unfulfilled");
        add("malum.gui.book.entry.page.headline." + AUFHEBEN_ARMOR_ENTRY, "扬弃逐光盔甲", "Aufheben Lightward Armor");
        add("malum.gui.book.entry.page.text." + AUFHEBEN_ARMOR_ENTRY + ".1",
            "魂染钢曾以灵魂庇护肉体。我 以折辉铅铋共晶重塑其甲胄， 又将一颗下界之星纳入锻造。",
            "Soulstained Steel once sheltered the flesh through the strength of the soul. I have reshaped "
            + "that armor with Refracted Lead–Bismuth Eutectic and worked a Nether Star into its forging.");
        add("malum.gui.book.entry.page.text." + AUFHEBEN_ARMOR_ENTRY + ".2",
            "这份庇护由此走向更为激进的 形态：舍去一部分血肉的防御 ，将更多伤害托付给灵魂承担 。"
            + "这副盔甲呈银色，晶体 表面的青紫折辉隐约流转。",
            "That protection now takes a more radical form: surrender a measure of the body's defenses, and "
            + "entrust more of its suffering to the soul. The armor is silver with crystalline surfaces "
            + "touched by faint refractions of violet and cyan.");
        add("malum.gui.book.entry.page.text." + AUFHEBEN_ARMOR_ENTRY + ".3",
            "头盔之上的冠冕始终无法闭合 ，胸前的光则仿佛被封存在残 缺的圣龛中。那不是已经完成 的飞升，"
            + "而是对飞升不肯止息 的渴望。",
            "The crown above its helm can never quite close; the light upon its breast seems sealed within a "
            + "broken reliquary. This is not ascension fulfilled, but a longing for ascension that refuses to "
            + "cease.");
        add("malum.gui.book.entry.page.text." + AUFHEBEN_ARMOR_ENTRY + ".4",
            "穿戴者没有因披上它而脱离堕 落。肉体依旧脆弱，灵魂的庇 护也终有耗尽之时。唯有当灵 魂趋近完整，"
            + "刻印于器物之上 的魔咒才得以越过原有的界限 。",
            "The wearer is not freed from the Fall by donning it. Flesh remains frail, and even the soul's "
            + "ward can be exhausted. Only as the soul approaches wholeness do the enchantments inscribed upon "
            + "one's possessions reach beyond their former limits.");
        add("malum.gui.book.entry.page.text." + AUFHEBEN_ARMOR_ENTRY + ".5",
            "我将这套甲胄称为扬弃逐光： 所弃者是对肉体的依赖，所扬 者是灵魂对圆满的追求。因为 圆满尚未抵达，"
            + "逐光便不能停 止。",
            "I call this armor AUFHEBEN_LIGHTWARD: the relinquishing of reliance upon flesh, and the "
            + "elevation of the soul's longing for the Pleroma. So long as wholeness remains beyond reach, the "
            + "pursuit of light must continue.");
    }

    private void addTotemicRunesTranslations() {
        add("malum.gui.book.entry." + TOTEMIC_RUNES_CONTINUED_ENTRY, "图腾符文：续", "Totemic Runes: Continued");
        add("malum.gui.book.entry." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".description",
            "重复实验直至推翻",
            "Repeated Until Disproven");
        add("malum.gui.book.entry.page.headline." + TOTEMIC_RUNES_CONTINUED_ENTRY,
            "图腾符文：续",
            "Totemic Runes: Continued");
        add("malum.gui.book.entry.page.text." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".1",
            "在适当调整符文仪式的画法后 ，我又成功刻印了其他灵气仪 式在符板上。",
            "After adjusting the pattern of the runic rite, I succeeded in inscribing other aura rites onto "
            + "tablets.");
        add("malum.gui.book.entry.page.text." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".2",
            "看来之前得出的只有基本元素 对应的仪式才能起效是不完 全正确的。原因是这些脉动更 加的单纯，"
            + "因而效果与完整的 仪式有些区别。",
            "My baronier conclusion that only rites of the basic elements would work was not entirely correct. "
            + "These pulses are simpler, so their effects differ somewhat from those of the full rites.");

        addItem(MaledictItems.RUNE_OF_SATIATION, "饱食符文", "Rune of Satiation");
        add("effect.maledict.blessing_of_life", "生灵之祝", "Blessing of Life");
        add("effect.maledict.blessing_of_life.description",
            "生灵的祝祷随饱足流入血脉：自然回复生命时额外回复一份。",
            "The prayers of the living flow through your veins with nourishment: natural health regeneration "
            + "restores an additional share.");
        addCurioEffect(CurioEffectKeys.BLESSING_OF_LIFE,
                       "自然回复生命时额外回复等量的一份。",
                       "Natural health regeneration restores an additional equal amount.");
        add("malum.gui.book.entry." + RUNE_OF_SATIATION_ENTRY, "饱食符文", "Rune of Satiation");
        add("malum.gui.book.entry." + RUNE_OF_SATIATION_ENTRY + ".description",
            "饱足里的第二份",
            "A Second Share of Fullness");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_SATIATION_ENTRY, "饱食符文", "Rune of Satiation");
        add("malum.gui.book.entry.page.text." + RUNE_OF_SATIATION_ENTRY + ".1",
            "饱食符文是治疗仪式的弱化延 伸。缺少了足够的场域，改由 精炼食物中的能量来恢复生命 。"
            + "由于饱足而能恢复生命时， 会额外恢复一份。这一份与原 本食物能够提供的等量。",
            "The Rune of Satiation is a weaker extension of the Rite of Healing. Without a sufficient field, "
            + "it instead refines the energy in food to restore health. Whenever nourishment restores health, "
            + "the rune restores an additional amount equal to what the food itself would provide.");

        addItem(MaledictItems.RUNE_OF_DECAY, "衰朽符文", "Rune of Decay");
        add("effect.maledict.decay", "衰朽之息", "Breath of Decay");
        add("effect.maledict.decay.description",
            "佩戴者身边的敌对之物每两秒被磨去半颗心，永不致命。",
            "Hostile creatures near the wearer lose half a heart every two seconds. This damage is never fatal.");
        addCurioEffect(CurioEffectKeys.DECAY,
                       "身边敌对之物每两秒被磨去半颗心，永不致命。",
                       "Nearby hostile creatures lose half a heart every two seconds. This damage is never fatal.");
        add("malum.gui.book.entry." + RUNE_OF_DECAY_ENTRY, "衰朽符文", "Rune of Decay");
        add("malum.gui.book.entry." + RUNE_OF_DECAY_ENTRY + ".description", "磨去血肉", "Grinding Down the Flesh");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_DECAY_ENTRY, "衰朽符文", "Rune of Decay");
        add("malum.gui.book.entry.page.text." + RUNE_OF_DECAY_ENTRY + ".1",
            "衰朽仪式的脉动刻进符板，也 变得迟钝了。佩戴者身边的敌 对之物会被缓缓磨去血肉，但 却无法因此而死。",
            "The pulse of the Rite of Decay grows sluggish when inscribed on a tablet. It slowly wears away "
            + "the flesh of hostile creatures near the wearer, but cannot kill them.");

        addItem(MaledictItems.RUNE_OF_THE_PACK, "兽群符文", "Rune of the Pack");
        addCurioEffect(CurioEffectKeys.PACK_BOON,
                       "十六格内属于自己的随从获得抗性提升、力量与迅捷各 I 级。",
                       "Your companions within sixteen blocks gain Resistance I, Strength I and Speed I.");
        add("malum.gui.book.entry." + RUNE_OF_THE_PACK_ENTRY, "兽群符文", "Rune of the Pack");
        add("malum.gui.book.entry." + RUNE_OF_THE_PACK_ENTRY + ".description", "同行的獠牙", "The Fangs That Follow");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_THE_PACK_ENTRY, "兽群符文", "Rune of the Pack");
        add("malum.gui.book.entry.page.text." + RUNE_OF_THE_PACK_ENTRY + ".1",
            "赋能的脉动从前刻在怪物身上 ， 如今拗回来只认自己的兽群。 十六格内的随从获得各一级抗 "
            + "性提升、力量与迅捷。",
            "The pulse of empowerment was once inscribed upon monsters. Now I have bent it back to recognize "
            + "only my own pack. Companions within sixteen blocks gain Resistance I, Strength I and Speed I.");

        addItem(MaledictItems.RUNE_OF_RIPENING, "熟成符文", "Rune of Ripening");
        add("effect.maledict.thinning", "汰余之令", "Edict of Thinning");
        add("effect.maledict.thinning.description",
            "佩戴者身边同种敌对生物超过八只时，每2秒对外围的敌人造成1.5的伤害。",
            "When more than eight hostile creatures of the same type surround the wearer, those on the "
            + "outskirts take 1.5 damage every two seconds.");
        add("effect.maledict.ripening", "熟成之赐", "Boon of Ripening");
        add("effect.maledict.ripening.description",
            "佩戴者获得的每一份经验都多出四分之一。",
            "The wearer gains an extra quarter of all experience earned.");
        addCurioEffect(CurioEffectKeys.RIPENING, "获得的经验多出四分之一。", "Gain a quarter more experience.");
        add("malum.gui.book.entry." + RUNE_OF_RIPENING_ENTRY, "熟成符文", "Rune of Ripening");
        add("malum.gui.book.entry." + RUNE_OF_RIPENING_ENTRY + ".description", "点滴积累", "Little by Little");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_RIPENING_ENTRY, "熟成符文", "Rune of Ripening");
        add("malum.gui.book.entry.page.text." + RUNE_OF_RIPENING_ENTRY + ".1",
            "把滋养仪式的力量拗转而导向 自身，使滋养生灵肉体的力量 改为强健我的精神。熟成符文 "
            + "可以相对稳定的增加四分之一 经验获取。不多，但是够用。",
            "I have turned the power of the Rite of Nourishment inward, strengthening my mind with what once "
            + "nourished living flesh. The Rune of Ripening provides a fairly steady increase of one quarter "
            + "to the experience I gain. Not much, but enough.");

        addItem(MaledictItems.MALIGNANT_PEWTER_TABLET, "恶念白镴符板", "Malignant Pewter Tablet");
        add("malum.gui.book.entry." + VOID_RUNEWORKING_ENTRY, "虚空符文工艺：拾遗", "Voidish Runecraft: Addenda");
        add("malum.gui.book.entry." + VOID_RUNEWORKING_ENTRY + ".description", "拗转白镴", "Bending Pewter to My Will");
        add("malum.gui.book.entry.page.headline." + VOID_RUNEWORKING_ENTRY,
            "虚空符文工艺：拾遗",
            "Voidish Runecraft: Addenda");
        add("malum.gui.book.entry.page.text." + VOID_RUNEWORKING_ENTRY + ".1",
            "作为与这本书原作者不同的魔 法施行者，将恶念白镴这一反 魔法金属拗转到能为魔法所用 "
            + "是我一直以来的研究。",
            "My practice differs from that of this book's original author. I have long sought to bend "
            + "Malignant Pewter, an anti-magic metal, to magical use.");
        add("malum.gui.book.entry.page.text." + VOID_RUNEWORKING_ENTRY + ".2",
            "基于虚空符文的工艺，我引入 了一些变量来突出白镴的一面 而拒绝其另一面。用白镴施行 "
            + "魔法既不实用又不安全，但这 就是我想要的。",
            "Building on Voidish Runecraft, I introduced variables to emphasize one aspect of the pewter "
            + "while suppressing the other. Working magic through pewter is neither practical nor safe, but it "
            + "is what I want.");

        addItem(MaledictItems.RUNE_OF_STAGNANT_EVOLUTION, "演进凝滞符文", "Rune of Stagnant Evolution");
        add("malum.gui.book.entry." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY, "演进凝滞符文", "Rune of Stagnant Evolution");
        add("malum.gui.book.entry." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY + ".description",
            "阻止演进",
            "To Halt Evolution");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY,
            "演进凝滞符文",
            "Rune of Stagnant Evolution");
        add("malum.gui.book.entry.page.text." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY + ".1",
            "阻止演进，是白镴的核心要 素。与意识相配后，具有一定 的倾向性，能够阻止由外而来 的演进。",
            "Halting evolution is pewter's defining property. When paired with consciousness, it gains a "
            + "measure of direction, allowing it to halt evolution imposed from outside.");

        addItem(MaledictItems.RUNE_OF_ROTTEN_BONE, "朽骨符文", "Rune of Rotten Bone");
        addCurioEffect(CurioEffectKeys.ROTTEN_BONE,
                       "若生命上限大于1点，则死亡时以25%最大生命值为代价逃离死亡",
                       "If your maximum health is greater than 1, escape death at the cost of 25% of your maximum health.");
        add("malum.gui.book.entry." + RUNE_OF_ROTTEN_BONE_ENTRY, "朽骨符文", "Rune of Rotten Bone");
        add("malum.gui.book.entry." + RUNE_OF_ROTTEN_BONE_ENTRY + ".description", "拥抱枯骨", "To Embrace Mortal Bone");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_ROTTEN_BONE_ENTRY, "朽骨符文", "Rune of Rotten Bone");
        add("malum.gui.book.entry.page.text." + RUNE_OF_ROTTEN_BONE_ENTRY + ".1",
            "终有一天，\n她将离开他们而独自离去， \n她会厌倦天国天使们的歌声，\n而更愿意去拥抱凡人的枯骨。",
            "One day\nshe will leave them and depart alone,\nweary of the songs of heaven's angels,\n"
            + "preferring instead to embrace the bones of mortals.");

        add("malum.gui.book.entry." + UMBRAL_EXPERIMENT_ENTRY, "幽影精魂的实验", "The Umbral Spirit Experiment");
        add("malum.gui.book.entry." + UMBRAL_EXPERIMENT_ENTRY + ".description",
            "探求禁忌……有意义吗",
            "Seeking the Forbidden… Is There Any Point?");
        add("malum.gui.book.entry.page.headline." + UMBRAL_EXPERIMENT_ENTRY,
            "幽影精魂的实验",
            "The Umbral Spirit Experiment");
        add("malum.gui.book.entry.page.text." + UMBRAL_EXPERIMENT_ENTRY + ".1",
            "在获取了大量幽影精魂后，我 用已经证明过有效的符板进行 自由的创作。在一些弯路过后 ，"
            + "我获得了以下的符板。",
            "Having gathered a great quantity of umbral spirits, I began experimenting freely with tablets "
            + "already proven to work. After a few wrong turns, I produced the following tablets.");

        addItem(MaledictItems.RUNE_OF_MELANCHOLIA, "抑郁符文", "Rune of Melancholia");
        addCurioEffect(CurioEffectKeys.MELANCHOLIA,
                       "会逐渐获得同类伤害的抗性。治疗和伤害对你来说都很麻木。",
                       "You gradually become resistant to repeated damage of the same kind. Healing and harm alike leave "
                       + "you numb.");
        add("malum.gui.book.entry." + RUNE_OF_MELANCHOLIA_ENTRY, "抑郁符文", "Rune of Melancholia");
        add("malum.gui.book.entry." + RUNE_OF_MELANCHOLIA_ENTRY + ".description",
            "谵妄的幻想，终归",
            "Delirium's Fancy, After All");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_MELANCHOLIA_ENTRY, "抑郁符文", "Rune of Melancholia");
        add("malum.gui.book.entry.page.text." + RUNE_OF_MELANCHOLIA_ENTRY + ".1",
            "我好忧愁。  我好忧愁。  我好忧愁。  我好忧愁。",
            "I am so sorrowful. I am so sorrowful. I am so sorrowful. I am so sorrowful.");

        addItem(MaledictItems.RUNE_OF_BLISS, "无忧符文", "Rune of Bliss");
        addCurioEffect(CurioEffectKeys.BLISS_DAMAGE,
                       "增加对血量比例不同的造成、受到的伤害。",
                       "Increases the damage dealt to and taken from those whose proportion of health differs from yours.");
        addCurioEffect(CurioEffectKeys.BLISS_FORCED_HIT,
                       "强制使双方的攻击可以命中。",
                       "Forces both sides' attacks to be able to land.");
        add("malum.gui.book.entry." + RUNE_OF_BLISS_ENTRY, "无忧符文", "Rune of Bliss");
        add("malum.gui.book.entry." + RUNE_OF_BLISS_ENTRY + ".description",
            "无爱亦无忧愁",
            "Untouched by Love or Sorrow");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_BLISS_ENTRY, "无忧符文", "Rune of Bliss");
        add("malum.gui.book.entry.page.text." + RUNE_OF_BLISS_ENTRY + ".1",
            "可是，有什么办法呢？\n 谁在爱，\n 谁就应该与他所爱的人 分担命运。\n  永恒的坠落，\n无爱亦无忧愁，"
            + "\n 即是最终的虚无。",
            "But what is to be done?\nWhoever loves\nmust share the fate of the one he loves.\nThe eternal "
            + "fall,\nwithout love and so without sorrow,\nis the final nothingness.");

        addItem(MaledictItems.RUNE_OF_THE_FALLEN, "堕落符文", "Rune of the Fallen");
        add("effect.maledict.fallen", "堕落", "Fallen");
        add("effect.maledict.fallen.description", "生命回复会堕落成伤口", "Healing decays into wounds.");
        addCurioEffect(CurioEffectKeys.FALLEN,
                       "使对方的生命回复堕落成伤口",
                       "Makes the target's healing decay into wounds.");
        add("malum.gui.book.entry." + RUNE_OF_THE_FALLEN_ENTRY, "堕落符文", "Rune of the Fallen");
        add("malum.gui.book.entry." + RUNE_OF_THE_FALLEN_ENTRY + ".description",
            "选择，或是未被选择",
            "Chosen, or Unchosen");
        add("malum.gui.book.entry.page.headline." + RUNE_OF_THE_FALLEN_ENTRY, "堕落符文", "Rune of the Fallen");
        add("malum.gui.book.entry.page.text." + RUNE_OF_THE_FALLEN_ENTRY + ".1",
            "由金中的金，究极的神圣堕落 为原始而沉重的铅。所谓的恶 意即是这种痛苦的具现化。我 精制了这份恶念，"
            + "制作成了这 一份符文。它会将这份恶念施 加在对方身上，使每一次回复 生命堕化为一次苦痛。",
            "The gold of golds, the ultimate holy thing, falls into base and heavy lead. So-called malice is "
            + "the embodiment of that pain. I refined that malice and made this rune of it. It lays the malice "
            + "upon the other, so that every recovery of life decays into a pang of pain.");
    }

    private void addObelisksTranslations() {
        addBlock(MaledictBlocks.MNEMONIC_OBELISK, "回忆方尖碑", "Mnemonic Obelisk");
        addBlock(MaledictBlocks.SOULWOOD_OBELISK, "灵魂木方尖碑", "Soulwood Obelisk");

        add("malum.gui.book.entry." + OBELISKS_ENTRY, "异质方尖碑", "Esoteric Obelisks");
        add("malum.gui.book.entry." + OBELISKS_ENTRY + ".description", "排斥与回忆", "Rejection and remembrance");
        add("malum.gui.book.entry.page.headline." + SOULWOOD_OBELISK_PAGE, "灵魂木方尖碑", "Soulwood Obelisk");
        add("malum.gui.book.entry.page.text." + SOULWOOD_OBELISK_PAGE + ".1",
            "巧妙的利用恶念金属对魔法的 排斥可使神圣金的力量更加集 中，从而得到二分之一的加速 效果。",
            "By exploiting malignant metal's rejection of magic, I can focus the power of Hallowed Gold more "
            + "intensely, yielding an acceleration of one half.");
        add("malum.gui.book.entry.page.headline." + MNEMONIC_OBELISK_PAGE, "回忆方尖碑", "Mnemonic Obelisk");
        add("malum.gui.book.entry.page.text." + MNEMONIC_OBELISK_PAGE + ".1",
            "经验晶已经证明了它的成功。 加入更多忆念残片中凝结的力 量则可以使附魔的力量更加辉 煌，"
            + "达到惊人的十个书架的效 果。",
            "Brilliance has already proven its worth. Adding more of the power condensed in Mnemonic "
            + "Fragments makes their enchanting power shine brighter still, reaching the astonishing strength "
            + "of ten bookshelves.");
    }

    private void addInvocationTranslations() {
        add("item.maledict.dynamic_impetus", "矿物促符", "Mineral Impetus");
        add("item.maledict.cracked_dynamic_impetus", "碎裂的矿物促符", "Cracked Mineral Impetus");
        add("item.maledict.dynamic_mineral_node", "矿物结点", "Mineral Node");
        add("item.maledict.dynamic_impetus.named", "%s促符", "%s Impetus");
        add("item.maledict.cracked_dynamic_impetus.named", "碎裂的%s促符", "Cracked %s Impetus");
        add("item.maledict.dynamic_mineral_node.named", "%s结点", "%s Node");
        addItem(MaledictItems.INVOCATION_SIGIL, "召唤印记", "Invocation Sigil");

        add("tooltip.maledict.invocation.target", "召唤对象：%s", "Summons: %s");
        add("tooltip.maledict.invocation.variant", "变种：%s", "Variant: %s");
        add("invocation.maledict.variant.blue", "蓝色", "Blue");
        add("invocation.maledict.variant.brown", "棕色", "Brown");
        add("message.maledict.invocation.invalid",
            "召唤印记无效或目标不受支持。",
            "This sigil is invalid or its target is unsupported.");
        add("message.maledict.invocation.peaceful",
            "和平难度下无法召唤怪物。",
            "Hostile mobs cannot be summoned on Peaceful.");
        add("malum.gui.rite.maledict_invocation_rite", "生命召回", "Recall of Life");
        add("malum.gui.rite.corrupted_maledict_invocation_rite", "禁忌召唤", "Forbidden Invocation");
        add("malum.gui.book.entry.page.text.maledict_invocation_rite.hover",
            "消耗召唤印记，凝聚中立或友善生物。",
            "Consume a sigil to manifest a neutral or friendly creature.");
        add("malum.gui.book.entry.page.text.corrupt_maledict_invocation_rite.hover",
            "消耗召唤印记，凝聚敌对生物。",
            "Consume a sigil to manifest a hostile creature.");

        add("malum.gui.book.entry.maledict.invocation_sigil", "召唤印记", "Invocation Sigils");
        add("malum.gui.book.entry.maledict.invocation_sigil.description",
            "形态封于印记，生命凝于精魂",
            "A form remembered, a life recalled");
        add("malum.gui.book.entry.page.headline.maledict.invocation_sigil", "召唤印记", "Invocation Sigils");
        add("malum.gui.book.entry.page.text.maledict.invocation_sigil.1",
            "精魂灌注能将生物的形态封入 印记。任选图腾一面，隔一格 安放仪式供奉台。将印记置于 台上，轻触基座，精魂便会依 照印记凝聚为活物。",
            "Spirit infusion seals a living form in a sigil. Set a Ritual Offering Pedestal two blocks from any face of the totem. Lay the sigil on it and touch the base to call the creature forth.");
        add("malum.gui.book.entry.page.text.maledict.invocation_sigil.2",
            "自下而上排列奥术、大地、神 圣、澄空精魂。中立与友善生 物使用符文木，怪物使用灵魂 木。仪式供奉台外侧须留足空 间。水生生物需要水，附着生 物还需坚实的支撑。",
            "From bottom to top, use Arcane, Earthen, Sacred and Aerial spirits. Use Runewood for friendly or neutral creatures and Soulwood for hostile ones. Leave room beyond the Ritual Offering Pedestal. Aquatic creatures need water and clinging ones need solid support.");
    }

    private void addMaidBondTranslations() {
        addItem(MaledictItems.YEARNING_SWORD, "眷恋", "Yearning");
        addItem(MaledictItems.FORSAKEN_VOW, "弃约", "Forsaken Vow");
        add("message.maledict.maid_bond.death_1",
            "「主人……是我做错了什么吗？」",
            "\"Master... did I do something wrong?\"");
        add("message.maledict.maid_bond.death_2",
            "「请不要这样……我会听话的。」",
            "\"Please don't... I will be obedient.\"");
        add("message.maledict.maid_bond.death_3",
            "「……即使如此，我也依然爱着您。」",
            "\"...Even so, I still love you.\"");
        add("tooltip.maledict.maid_bond.original",
            "羁绊证明：%s 与 %s",
            "Proof of the bond between %s and %s");
        add("tooltip.maledict.maid_bond.forsaken",
            "%s的魂魄仍在此痛苦的哀嚎",
            "%s's soul still wails here in agony");
        add("tooltip.maledict.maid_bond.unknown_owner", "未知主人", "Unknown owner");
        add("tooltip.maledict.maid_bond.unknown_maid", "未知女仆", "Unknown maid");
    }

    private void addSoulbindingTranslations() {
        addItem(MaledictItems.SOULBINDING_SCROLL, "拘魂卷轴", "Soulbinding Scroll");
        addItem(MaledictItems.SOULBINDING_SEAL, "拘魂封印", "Soulbinding Seal");
        add("tooltip.maledict.soulbinding.armed", "[待拘魂]", "[Awaiting Binding]");
        add("tooltip.maledict.soulbinding.vacant", "精魂封印：空缺", "Soul Seal: Vacant");
        add("tooltip.maledict.soulbinding.next_kill",
            "下一次有效击杀将决定封印对象",
            "The next valid kill will decide the bound spirit");
        add("tooltip.maledict.soulbinding.bound", "[已封印]", "[Bound]");
        add("tooltip.maledict.soulbinding.spirit", "精魂封印：%s", "Soul Seal: %s");
        add("tooltip.maledict.soulbinding.unknown", "未知精魂", "Unknown Spirit");

        add("message.maledict.soulbinding.already_known",
            "你已经懂得了拘魂仪式。",
            "You already know the Rite of Soulbinding.");
        add("message.maledict.soulbinding.learned", "你已习得拘魂仪式。", "You have learned the Rite of Soulbinding.");
        add("message.maledict.soulbinding.no_advancement",
            "你尚未习得拘魂仪式。",
            "You have not learned the Rite of Soulbinding.");
        add("malum.gui.rite.maledict_soulbinding_rite", "拘魂仪式", "Rite of Soulbinding");
        add("malum.gui.rite.corrupted_maledict_soulbinding_rite", "拘魂仪式", "Rite of Soulbinding");
        add("malum.gui.book.entry.page.text.maledict_soulbinding_rite.hover",
            "符文木图腾能解开工具上的封 印。",
            "A Runewood totem can break the seal on a tool.");
        add("malum.gui.book.entry.page.text.corrupt_maledict_soulbinding_rite.hover",
            "用受过仪式的工具杀死生灵， 便能将它的精魂封入其中。",
            "The tool will bind the spirit of the next creature you slay with it.");

        add("malum.gui.book.entry." + SOULBINDING_RITE_ENTRY, "拘魂仪式", "The Rite of Soulbinding");
        add("malum.gui.book.entry." + SOULBINDING_RITE_ENTRY + ".description",
            "一缕精魂，封于器物",
            "One spirit, sealed in a vessel");
        add("malum.gui.book.entry.page.headline." + SOULBINDING_RITE_ENTRY, "拘魂之术", "The Binding of Souls");
        add("malum.gui.book.entry.page.text." + SOULBINDING_RITE_ENTRY + ".1",
            "我在污秽石砌成的遗迹里拾得 这张卷轴，上面记着腐枯界居 民独有的技艺。这与沉辉铋是 "
            + "同样的恶行：封住他者的光， 据为己有。这样的技艺，未免 太过邪恶。所以我不会把它记 "
            + "载在这里。",
            "I found this scroll in ruins of tainted stone. It records a craft known only to the people of the "
            + "Blighted Realm. It is the same transgression as Lumenfall Bismuth: sealing away another's light "
            + "and claiming it as one's own. Such a rite is far too wicked. So I will not record it here.");
        add("malum.gui.book.entry.page.text." + SOULBINDING_ATTACH_PAGE,
            "任选灵魂木图腾一面，隔一格 安放仪式供奉台，置工具于其 上。在此台左侧或右侧两格处 另设一座仪式供奉台，献上拘 魂封印。轻触基座，待仪式结 束后取回工具。用它击杀的下 一个生灵，其精魂便会被封入 工具。",
            "Set a Ritual Offering Pedestal two blocks from any face of a Soulwood totem. Lay the tool on it and a seal on another two blocks to either side. Touch the base. After the rite, take the tool. It will bind the spirit of your next kill.");
        add("malum.gui.book.entry.page.text." + SOULBINDING_RELEASE_PAGE,
            "我又做了点改动。将工具置于 符文木图腾的仪式供奉台上， 轻触基座，便能解开封印，放 走困在其中的精魂。",
            "I made a small change. Lay the tool on the Ritual Offering Pedestal of a Runewood totem and touch its base. The seal will break, setting the spirit free.");
    }

    private void addLightfallCodexTranslations() {
        addItem(MaledictItems.LIGHTFALL_CODEX, "坠光秘典", "Lightfall Codex");
        add("malum.gui.book.entry.maledict.lightfall.descent", "降临别传", "The Descent");
        add("malum.gui.book.entry.maledict.lightfall.descent.description", "光不在的故事", "The Tale Without Light");
    }

    private void addLumenfallMaterialsTranslations() {
        add("item.maledict.transcendence_rune", "超验符文", "Transcendence Rune");
        add("item.maledict.transcendence_upgrade_orb", "超验升级法球", "Transcendence Upgrade Orb");
        add("school.maledict.transcendence", "超验", "Transcendence");
        add("attribute.name.maledict.transcendence_spell_power", "超验法术强度", "Transcendence Spell Power");
        add("attribute.name.maledict.transcendence_magic_resist", "超验魔法抗性", "Transcendence Magic Resist");
        add("spell.maledict.eightfold_manifestation", "八重显现", "Eightfold Manifestation");
        add("spell.maledict.eightfold_manifestation.stats", "最多选择 %s 种权柄 · 持续 %s 秒", "Up to %s spirits · %s s");
        add("spell.maledict.eightfold_manifestation.configure", "按 %s 选择权柄", "Press %s to choose spirits");
        add("spell.maledict.eightfold_manifestation.guide",
            "按选择顺序显现精魂的权柄，每级可多选一种。法术强度提高权柄效果并延长显现时间。达到八级后，可擢升一种精魂，获得额外能力。",
            "Manifest spirits in the order you chose them, one per level. Spell power strengthens their effects and extends the manifestation. At level VIII, exalt one spirit to gain an additional ability.");
        add("entity.maledict.crown_mirage", "错位残影", "Displaced Mirage");
        add("key.maledict.crown", "选择八重显现的权柄", "Choose Eightfold Manifestation spirits");
        add("crown.maledict.help", "左键选择或移除 · 右键擢升精魂（八级生效）", "Left click to toggle · Right click to exalt at level VIII");
        add("crown.maledict.cost", "%s/%s · %s 法力", "%s/%s · %s mana");
        add("crown.maledict.0", "奥术 · 迸发", "Arcane · Surge");
        add("crown.maledict.1", "神圣 · 存续", "Sacred · Endure");
        add("crown.maledict.2", "邪恶 · 荼毒", "Wicked · Blight");
        add("crown.maledict.3", "邪术 · 错位", "Eldritch · Displace");
        add("crown.maledict.4", "澄空 · 自由", "Aerial · Freedom");
        add("crown.maledict.5", "大地 · 恒常", "Earthen · Anchor");
        add("crown.maledict.6", "碧水 · 适应", "Aqueous · Adapt");
        add("crown.maledict.7", "狱火 · 燃耗", "Infernal · Immolate");
        add("crown.maledict.tip.0", "下次攻击法术对主目标额外造成 %s%% 伤害。", "Your next offensive spell deals %s%% extra damage to its primary target.");
        add("crown.maledict.tip.1", "受到重击时伤害减半，最多抵挡 %s 点。", "Halve a heavy blow, preventing up to %s damage.");
        add("crown.maledict.tip.2", "击杀敌人时射出至多三枚碎片，每枚造成 %s 点伤害。", "Kills scatter up to three shards, each dealing %s damage.");
        add("crown.maledict.tip.3", "吟唱时留下残影，引开追兵 %s 秒。", "Casting leaves a decoy that distracts pursuers for %s s.");
        add("crown.maledict.tip.4", "施法时自由行走，并抵消一次至多 %s 点摔落伤害。", "Walk freely while casting and prevent up to %s damage from one fall.");
        add("crown.maledict.tip.5", "抵抗两次击退，每次对附近敌人造成 %s 点反击伤害。", "Resist knockback twice, dealing %s damage to nearby enemies each time.");
        add("crown.maledict.tip.6", "逐渐抵抗同类伤害，每次最多抵挡 %s 点。", "Adapt to repeated damage of one type, blocking up to %s per hit.");
        add("crown.maledict.tip.7", "近战命中时释放半径 3 格的光焰，对至多 3 个敌人各造成 %s 点伤害。",
            "Melee hits release a flare that deals %s damage to up to 3 enemies within 3 blocks.");
        add("crown.maledict.fuel", "自动消耗 1 点灵魂护盾将伤害提高至 %s 点。始终保留 2 点灵魂护盾。",
            "Spend 1 Soul Ward to raise damage to %s. Always keep 2 Soul Ward in reserve.");
        add("crown.maledict.exalted.0", "擢升时，按实际附加伤害返还部分法力。", "When exalted, bonus damage restores mana.");
        add("crown.maledict.exalted.1", "擢升时提供庇所，使自己和队友获得伤害吸收。", "When exalted, grant absorption to yourself and nearby allies.");
        add("crown.maledict.exalted.2", "擢升时，碎片击杀敌人后继续散射，最多三轮。", "When exalted, shard kills trigger up to three waves in total.");
        add("crown.maledict.exalted.3", "擢升时，残影会移动，继续引开首名攻击它的敌人。", "When exalted, the decoy moves away to lure its first attacker.");
        add("crown.maledict.exalted.4", "擢升时提供悬停能力。在空中吟唱时按住 %s 即可悬停。", "When exalted, hold %s to hover while casting in midair.");
        add("crown.maledict.exalted.5", "擢升时，首次反击展开岩环，帮助队友抵抗击退。", "When exalted, the first counter protects allies from knockback.");
        add("crown.maledict.exalted.6", "擢升时，可同时适应两类伤害。", "When exalted, adapt to two damage types at once.");
        add("crown.maledict.exalted.7", "擢升时，消耗 2 点灵魂护盾可将半径扩大至 5 格，至多命中 5 个敌人。",
            "When exalted, spend 2 Soul Ward in total to hit up to 5 enemies within 5 blocks.");
        add("spell.maledict.command_flesh", "驱役血肉", "Command Flesh");
        add("spell.maledict.command_flesh.stats", "增生者 × %s · 骨孳者 × %s · 10 分钟", "%s Proliferants · %s Ossiferous · 10 min");
        add("spell.maledict.command_flesh.growth", "随从生命 +%s%% · 攻击 +%s%%", "Summon health +%s%% · Attack +%s%%");
        add("spell.maledict.command_flesh.guide",
            "唤起增生者与骨孳者，追随你并为你作战。增生者近身挥击，骨孳者在后方发射骨刺。持续 10 分钟，期间再次施法可解散全队。每级多召唤一名随从。等级和法强提高召唤时的生命上限、近战与骨刺伤害。",
            "Raise Proliferants and Ossiferous to follow and defend you. Proliferants strike in melee while Ossiferous fire bone spikes from afar. Lasts 10 minutes. Cast again to dismiss the group. Each level adds one follower. Level and spell power increase maximum health, melee damage and spike damage at summoning.");
        add("entity.maledict.bound_proliferant", "受役增生者", "Bound Proliferant");
        add("entity.maledict.bound_ossiferous", "受役骨孳者", "Bound Ossiferous");
        add("spell.maledict.denial_of_creation", "拒绝凡造", "Denial of Creation");
        add("spell.maledict.denial_of_creation.stats", "半径 %s 格，静止 %s 秒，首领减半",
                "%s block radius, %s seconds of stasis, halved for bosses");
        add("spell.maledict.denial_of_creation.defense", "压制 75% 护甲、韧性与魔抗，强化超验法术",
                "Suppresses 75% of armor, toughness and magic resistance. Empowers Transcendence spells.");
        add("spell.maledict.denial_of_creation.guide",
                "令领域内的敌人与敌方投射物静止。敌人仍会受伤，无法格挡。首领提前恢复行动，防御压制持续至领域消散。析离全额转伤，失律自动积累失稳，崩解共享失稳增长。驱役的生物攻击加快并拦截投射物，弃身时仍可施放超验法术，八重显现暂停计时。",
                "Stops enemies and hostile projectiles. Enemies still take damage and cannot block. Bosses resume moving early but remain weakened. Disjunction transfers all damage, Discord builds instability and Dissolution shares gains. Flesh summons attack faster and intercept shots. Abandon Body permits Transcendence casting and Eightfold Manifestation pauses its timer.");
        add("spell.maledict.abandon_body", "弃身", "Abandon Body");
        add("spell.maledict.abandon_body.stats", "消耗 %s 点灵魂护盾，旁观与速度 II 持续 %s 秒",
            "Costs %s Soul Ward. Spectator mode and Speed II last %s seconds.");
        add("spell.maledict.abandon_body.ward", "灵魂护盾不足，弃身需要 %s 点灵魂护盾。", "Abandon Body requires %s Soul Ward.");
        add("spell.maledict.abandon_body.guide",
            "消耗 2 点灵魂护盾，立即进入旁观模式并获得速度 II。时间一到，在当前位置恢复原来的游戏模式。卡墙时清除与身体重叠的方块，不产生掉落物。若有方块不能破坏，则保留全部方块，在周围 4×4×4 范围内寻找最近的安全位置。找不到时原地恢复，可能受到挤压伤害。",
            "Spend 2 Soul Ward to enter Spectator mode instantly and gain Speed II. When the spell ends, resume your previous game mode where you are. If trapped in a wall, clear the blocks overlapping your body without drops. If any cannot be broken, leave them intact and seek the nearest safe spot in a 4×4×4 area. If none exists, you return in place and may suffocate.");
        add("spell.maledict.somatic_discord", "形骸失律", "Somatic Discord");
        add("spell.maledict.material_dissolution", "凡质崩解", "Material Dissolution");
        add("effect.maledict.blighted_erosion", "腐枯侵蚀", "Blighted Erosion");
        add("spell.maledict.erosion.stats", "侵蚀 %s 秒 · 初始失稳 %s · 基础伤害 %s",
            "%ss erosion · %s initial instability · %s base damage");
        add("spell.maledict.somatic_discord.legendary", "首次崩解后返还 50 点失稳", "The first collapse restores 50 instability.");
        add("spell.maledict.material_dissolution.legendary", "首次崩解向周围同批目标传播 20 点失稳，最多接收 40 点",
            "First collapse spreads 20 instability to nearby targets of this cast. Each can receive up to 40.");
        add("spell.maledict.somatic_discord.guide",
            "令准星所指的非友方目标遭受腐枯侵蚀，射程 20 格。移动、攻击、施法与受伤积累失稳。每损失 4 点生命就留下 1 点缺损，上限为基础伤害的两倍。每满 100 点失稳，形骸崩裂，造成基础伤害与积存的缺损。崩解能够破碎灵魂。传说级首次崩解返还 50 点失稳。",
            "Instantly erode a non-allied target within 20 blocks. Movement, attacks, spells and wounds build instability. Every 4 health lost stores 1 point of damage, up to twice the base damage. At 100 instability the body fractures for base plus stored damage. Collapses can shatter souls. At Legendary the first collapse returns 50 instability.");
        add("spell.maledict.material_dissolution.guide",
            "在 20 格内展开半径 5 格的法阵，使其中的非友方目标遭受腐枯侵蚀。行动与受伤积累失稳，每满 100 点引发崩解，额外造成实际损血的四分之一，额外伤害上限为基础伤害的两倍。崩解能够破碎灵魂。传说级首次崩解向 5 格内同批目标传播 20 点失稳，每个目标最多接收 40 点。",
            "Raise a seal within 20 blocks. Non-allies within 5 blocks suffer Blighted Erosion. Actions and wounds build instability. At 100 the body collapses, adding a quarter of lost health up to twice the base damage. Collapses can shatter souls. At Legendary each first collapse spreads 20 instability within 5 blocks to others marked by this cast, up to 40 per recipient.");
        add("death.attack.maledict.transcendence", "%1$s的形骸崩解了", "%1$s fell apart");
        add("death.attack.maledict.somatic_discord", "%1$s的形骸在%2$s面前崩解了", "%1$s came apart before %2$s");
        add("death.attack.maledict.material_dissolution", "%1$s的形骸被%2$s瓦解了", "%2$s dissolved %1$s");
        add("spell.maledict.disjunction", "灵肉析离", "Disjunction");
        add("spell.maledict.disjunction.stats", "转伤 %s%%，持续 %s 秒", "%s%% damage transferred for %s seconds");
        add("spell.maledict.disjunction.pause", "回响存在期间暂停目标 AI", "Suspends the target’s AI while the echo is active");
        add("spell.maledict.disjunction.guide",
            "点按施法，锁定准星所指的单个非友方生物（射程 20 格）。吟唱完成后，剥离出一个跟随目标的灵魂回响。任何人攻击回响时，本体都会按比例承受伤害。传说级还会在回响存在期间暂停目标的 AI。",
            "Tap to lock onto a single non-allied creature under your crosshair within 20 blocks. When the cast completes, a Soul Echo separates from the target and follows it. The target takes a share of the damage dealt to its echo by any attacker. At Legendary rarity, the target’s AI is suspended while the echo lasts.");
        addBlock(MaledictBlocks.LUMENFALL_BISMUTH_ORE, "沉辉铋矿", "Lumenfall Bismuth Ore");
        addBlock(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK, "沉辉铋块", "Block of Lumenfall Bismuth");
        addItem(MaledictItems.LUMENFALL_BISMUTH_INGOT, "沉辉铋锭", "Lumenfall Bismuth Ingot");
        add("malum.gui.book.entry." + LUMENFALL_BISMUTH_ENTRY, "沉辉铋", "Lumenfall Bismuth");
        add("malum.gui.book.entry." + LUMENFALL_BISMUTH_ENTRY + ".description",
            "光曾抵达的证明",
            "Proof that light once reached here");
        add("malum.gui.book.entry.page.headline." + LUMENFALL_BISMUTH_ENTRY, "沉辉铋", "Lumenfall Bismuth");
        add("malum.gui.book.entry.page.text." + LUMENFALL_BISMUTH_ENTRY + ".1",
            "腐枯界早已无力孕生属于自己 的光。然而，从主世界坠入此 地的事物，仍携带着微不足道 的光辉。"
            + "它们无法使这片行将 枯竭的土地重获光明。",
            "The withering realm has long since lost the power to bring forth light of its own. Yet the "
            + "things that fall into it from the Overworld still carry the faintest traces of radiance. They "
            + "cannot restore the dying land.");
        add("malum.gui.book.entry.page.text." + LUMENFALL_BISMUTH_ENTRY + ".2",
            "那些光从坠落之物中缓缓逸散 ，沉入岩层，历经漫长的积聚 ，终于凝结为灰白色的晶体。 晶体的外表黯淡，"
            + "近乎枯骨与 冷却的灰烬。唯有经过冶炼， 其内部的虹彩才逐渐显露。",
            "Instead, that light slowly escapes its fallen vessels, sinks into the strata below, and, over "
            + "countless years, condenses into pale, ash-white crystals. Their surfaces are dull, resembling "
            + "old bone and cold ash. Only under the heat of the crucible do their hidden colors emerge.");
        add("malum.gui.book.entry.page.text." + LUMENFALL_BISMUTH_ENTRY + ".3",
            "紫、青与金色交错于晶面，仿 佛一些不属于此界的光，仍拒 绝彻底消失。它们无法拯救腐 枯界，"
            + "却证明光曾经抵达这里 。我将这种晶体称为沉辉铋。",
            "Violet, cyan, and gold pass across crystalline facets, as though some remnant of a foreign light "
            + "still refuses to vanish. These crystals cannot save the realm. They are proof, however, that "
            + "light once reached it. I call them Lumenfall Bismuth.");

        add("malum.gui.book.entry." + LUMENFALL_BISMUTH_STUDY_ENTRY,
            "材料研究：沉辉铋", "Material Study: Lumenfall Bismuth");
        add("malum.gui.book.entry." + LUMENFALL_BISMUTH_STUDY_ENTRY + ".description",
            "亲和的金属", "A Metal of Affinity");
        add("malum.gui.book.entry.page.headline." + LUMENFALL_BISMUTH_STUDY_ENTRY,
            "材料研究：沉辉铋", "Lumenfall Bismuth Study");
        add("malum.gui.book.entry.page.text." + LUMENFALL_BISMUTH_STUDY_ENTRY + ".1",
            "我试着将沉辉铋与性质迥异的 材料相合，发现它似乎总能有 "
            + "所回应。我将这种奇特的性质 称为全亲和。",
            "I tried joining Lumenfall Bismuth with materials of very different natures. It seemed to answer "
            + "each of them. I call this strange property universal affinity.");
        add("malum.gui.book.entry.page.text." + LUMENFALL_BISMUTH_STUDY_ENTRY + ".2",
            "或许光本可分作七色，由光凝 成的金属，也就有了比寻常金 属更多的可能。",
            "Perhaps a metal condensed from "
            + "light holds more possibilities than ordinary metals because light can be parted into seven colors.");

        addItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC, "折辉铅铋共晶", "Refracted Lead–Bismuth Eutectic");
        add("malum.gui.book.entry." + EUTECTIC_ENTRY, "折辉铅铋共晶", "Refracted Lead–Bismuth Eutectic");
        add("malum.gui.book.entry." + EUTECTIC_ENTRY + ".description",
            "否定而不归于虚无",
            "Negated, yet not reduced to nothing");
        add("malum.gui.book.entry.page.headline." + EUTECTIC_ENTRY, "折辉铅铋共晶", "Refracted Lead–Bismuth Eutectic");
        add("malum.gui.book.entry.page.text." + EUTECTIC_ENTRY + ".1",
            "沉辉铋保存着异乡坠落之物所 遗留的微光，恶念之铅则承载 着截然不同的沉重本质。我以 "
            + "灵气余焰促使二者熔合，借紫 水晶碎片引导其结晶，并以邪 恶与神圣的精魂完成灌注。",
            "Lumenfall Bismuth preserves the faint light left behind by things fallen from another world. "
            + "Malignant Lead bears a different, far heavier nature. I bring the two together with Auric "
            + "Embers, guide their crystallization with Amethyst Shards, and complete the infusion with Wicked "
            + "and Sacred Spirits.");
        add("malum.gui.book.entry.page.text." + EUTECTIC_ENTRY + ".2",
            "最终所得并非寻常金属，而是 一种深银色的共晶：其晶面在 暗处近乎铅黑，转动时却显现 青紫交错的折辉。"
            + "光未曾驱逐 恶念，恶念亦未曾吞没光。二 者原本的形态遭到否定，却没 有被彻底抹去。",
            "What emerges is no ordinary metal, but a dark-silver eutectic crystal: nbarony lead-black in "
            + "shadow, yet alive with refracted violet and cyan when turned toward the light. The light has "
            + "not driven out the malice, nor has the malice swallowed the light. "
            + "Their former states are negated, but neither is simply erased.");
        add("malum.gui.book.entry.page.text." + EUTECTIC_ENTRY + ".3",
            "它们在新的晶体中得以保存， 也因这种结合而发生改变。我 借用「扬弃」来理解这一过程 ："
            + "否定而不归于虚无，保存而 不拘泥于原状。然而，这种晶 体既不宣称救赎，也不许诺圆 满。"
            + "它只是将矛盾留在自身的 结构之中。",
            "Both are preserved within a new crystalline structure, and both are changed by their union. I "
            + "understand this transformation through Aufheben: to negate without reducing to nothing, to "
            + "preserve without leaving unchanged. Yet the crystal promises neither salvation nor perfection. "
            + "It merely holds the contradiction within itself.");

        // Tetra 侧的显示项：材料名、强化名、死亡讯息。
        add("tetra.material.lumenfall_bismuth", "沉辉铋", "Lumenfall Bismuth");
        add("tetra.material.lumenfall_bismuth.prefix", "沉辉铋", "Lumenfall Bismuth");
        add("tetra.improvement.maledict.lumenfall.name", "沉辉", "Lumenfall");
        add("tetra.improvement.maledict.lumenfall.description",
            "攻击积蓄残光；一定时间后或击杀时向周围扩散残光，造成伤害。",
            "Stores traces of damage as lingering light; releases after a pause or spreads on death.");
        add("death.attack.lumenfall_release", "%1$s被残光吞没", "%1$s was consumed by lingering light");
        add("death.attack.lumenfall_release.player",
            "%1$s被%2$s的残光吞没",
            "%1$s was consumed by %2$s's lingering light");

        // 反照：宝石/镶嵌两种材料定义共用一个物品，所以两个材料键都要有名字。
        add("tetra.material.refracted_lead_bismuth_eutectic", "折辉铅铋共晶", "Refracted Lead-Bismuth Eutectic");
        add("tetra.material.refracted_lead_bismuth_eutectic.prefix",
            "折辉铅铋共晶",
            "Refracted Lead-Bismuth Eutectic");
        add("tetra.material.socket_refracted_lead_bismuth_eutectic",
            "折辉铅铋共晶镶嵌",
            "Refracted eutectic socket");
        add("tetra.material.socket_refracted_lead_bismuth_eutectic.prefix",
            "折辉铅铋共晶",
            "Refracted eutectic");
        add("tetra.improvement.maledict.refulgence.name", "反照", "Refulgence");
        add("tetra.stats.maledict.refulgence", "反照", "Refulgence");
        // Tetra 的 HoloMaterialTranslation#extractEffectLevel 先读 "<名字键>.level"，读不到才退回
        // "tetra.stats.<效果键>"。只给名字键时这一行会退化成裸名字，等级为 0 更是整行消失，所以补全。
        add("tetra.stats.maledict.refulgence.level", "储光", "Stored light");
        add("tetra.stats.maledict.lumenfall", "沉辉", "Lumenfall");
        add("tetra.stats.maledict.lumenfall.level", "残光", "Lingering light");
        // 插槽模块（sword/socket）在 Tetra 的模块数据里没有 improvements 字段，强化名列不出来，
        // 由客户端 tooltip 补这一行；剑身那种已经有了强化名的不会重复贴。%s 是效果等级。
        add("tooltip.maledict.refulgence.line", "反照：储光 %s", "Refulgence: stored light %s");
        add("tooltip.maledict.lumenfall.line", "沉辉：残光 %s", "Lumenfall: lingering light %s");
        add("tetra.stats.maledict.refulgence.tooltip_short",
            "将被灵魂护盾吸收的伤害转化为光并储存起来，下一次攻击释放储存的光。",
            "Stores the damage your soul ward turns aside; the next hit releases it as light.");
        add("tetra.improvement.maledict.refulgence.description",
            "将被灵魂护盾吸收的伤害转化为光并储存起来，下一次攻击释放储存的光。",
            "Stores the damage your soul ward turns aside; the next hit releases it as light.");
        add("death.attack.refulgence", "%1$s被折辉反照", "%1$s was struck by refracted light");
        add("death.attack.refulgence.player",
            "%1$s被%2$s的折辉反照",
            "%1$s was struck by %2$s's refracted light");
    }

    private void addCurioEffect(String suffix, String zhCn, String enUs) {
        add(CurioEffectKeys.translationKey(suffix), zhCn, enUs);
    }

    private void add(String key, String zhCn, String enUs) {
        add(key, chinese ? zhCn : enUs);
    }

    private void addItem(Supplier<? extends Item> item, String zhCn, String enUs) {
        addItem(item, chinese ? zhCn : enUs);
    }

    private void addBlock(Supplier<? extends Block> block, String zhCn, String enUs) {
        addBlock(block, chinese ? zhCn : enUs);
    }
}
