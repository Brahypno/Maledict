package org.brahypno.maledict.data.client;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import org.brahypno.maledict.common.item.EffectTooltip;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

public final class MaledictLanguage extends LanguageProvider {
    private final String locale;

    public MaledictLanguage(PackOutput output, String locale) {
        super(output, Maledict.MODID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        addTranscendence();
        addInvocationTranslations();
        addDemiurgeTranslations();
        addWeepingWitherTranslations();
        addSoulbindingTranslations();
        addAufhebenLightwardTranslations();
        addBaronStaffTranslations();
        addInvertedReliquaryTranslations();
        addLightfallCodexTranslations();
        addCankerbringerTranslations();
        addRightToFallTranslations();
        addMaidBondTranslations();
        addOwnDamageDeathMessages();
        addGloamAntimonyTranslations();
        addLocalized(EffectTooltip.HOLD_SHIFT, "按住 Shift 查看效果", "Hold Shift for effect details");
        addLocalized("tooltip.maledict.lunar_midheaven.moon", "月之疯狂", "Lunaticus");
        addLocalized("tooltip.maledict.lunar_midheaven.moon.desc",
            "施法时，附近的仆从会向各自的目标发射相同的法术投射物。",
            "When you cast a spell, nearby servants fire the same projectiles at their targets.");
        addLocalized("tooltip.maledict.lunar_midheaven.mourning", "殁之哀悼", "Mourning the Fallen");
        addLocalized("tooltip.maledict.lunar_midheaven.mourning.desc",
            "仆从战死或寿尽时留下悼影。施法时，悼影会向你瞄准的目标发射投射物。",
            "Fallen servants leave shadows that fire at your target when you cast a spell.");
        addLocalized("tooltip.maledict.lunar_midheaven.phase",
            "月亮越圆，响应的仆从越多。月光越暗，响应的悼影越多。",
            "A brighter moon calls on more servants, a darker moon on more shadows.");
        addLocalized("tooltip.maledict.lunar_midheaven.cost", "额外消耗灵魂能量，冷却时间为6秒。", "Costs extra Soul Energy. 6-second cooldown.");

        addConfigTranslations();
        addLocalized("malum.effect.maledict.high_priestess.life_manifestation",
                "生命显影：看见16格内生物的轮廓，包括隔墙与隐身的生物，仅自己可见。",
                "Life Manifestation: only you see the outlines of living creatures within 16 blocks, even through walls or invisibility.");
        addLocalized("malum.effect.maledict.high_priestess.soul_displacement",
                "灵魂离位：法术命中使目标在原地留下3秒残影。法术击中残影会伤及本体，但不会刷新残影。",
                "Soul Displacement: spell hits leave a 3-second echo where the target stood. Spells hitting the echo damage its body without refreshing the echo.");
        addLocalized("malum.effect.maledict.high_priestess.wound_yet_to_come",
                "未至之伤：伤害与治疗缓慢结算。造成伤害时获得等量治疗，先抵消待结算伤害，余量再缓慢回复生命。",
                "The Wound Yet to Come: damage and healing settle gradually. Damage dealt grants equal healing, "
                        + "first canceling pending damage, then gradually restoring health with any remainder.");
        addLocalized("sounds.maledict.item.cankerbringer.unlock", "孳疮者：解扣", "Cankerbringer: Unlatched");
        addLocalized("sounds.maledict.item.cankerbringer.prime", "孳疮者：装药", "Cankerbringer: Charged");
        addLocalized("sounds.maledict.item.cankerbringer.fire", "孳疮者：开火", "Cankerbringer: Fired");
        addLocalized("sounds.maledict.item.cankerbringer.lock", "孳疮者：合扣", "Cankerbringer: Latched");
        if ("zh_cn".equals(locale)){
            add("maledict.codex.arrow_index", "精魂箭目录");
            add("maledict.codex.rune_index", "符文目录");
            add("dimension.maledict.blighted_realm", "腐枯界");
            addBlock(MaledictBlocks.WITHERED_LEAF_LITTER, "败叶层");
            addBlock(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS, "灵魂木露根");
            addBlock(MaledictBlocks.SOULWOOD_STILT_ROOTS, "灵魂木撑根");
            addBlock(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES, "灵魂木折枝");
            addBlock(MaledictBlocks.WITHERLIGHT_LAMP, "枯枝蕈灯");
            addBlock(MaledictBlocks.STRANGE_CRYSTAL_SPIKE, "怪异晶体锥");
            addBlock(MaledictBlocks.STRANGE_CRYSTAL_BLOCK, "怪异晶体块");
            add("book.maledict.realm.station", "井站残记");
            add("book.maledict.realm.station.1",
                "井已经干了。我们沿旧梯下到井室，把从采掘点带回的铅碎片留在侧间。梁上的缺口与那边木架上的一样，看来先走的人也曾在这里歇脚。");
            add("book.maledict.realm.station.2", "祭址那边又没有回应。回来时，井沿的刻痕还在，折枝旁的白蕈也亮着。");
            add("book.maledict.realm.station.3", "我用捡来的枝条托起蕈簇，放在梯口。光比单独的蕈亮，至少能看清下一根横档。");
            add("book.maledict.realm.station.4", "旧侧廊塌了，我们没有再挖。剩下的碎片收进箱里，灯留在井室。若有人循着祭址的记号来到这里，先检查梯子，别径直跳下去。");
            addBlock(MaledictBlocks.WITHERLIGHT_MUSHROOM, "枯灯蕈");
            add("tooltip.maledict.witherlight_mushroom", "散发微光；使用骨粉可在附近空地繁生。");
            add("book.maledict.realm.rite", "祭址残记");
            add("book.maledict.realm.rite.1", "柱子已经撤下。基座下的石头仍有余温，可最后一份精魂没有回应。我们留下材料，准备明日重试。");
            add("book.maledict.realm.rite.2", "又一次回到这里。井口的记号还在，树根却穿过了石缝。枯灯蕈已经长到散落的枝条旁。我带走了几株。");
            add("book.maledict.realm.dig", "采掘残记");
            add("book.maledict.realm.dig.1", "照旧沿着矿脉挖掘。上次标记的地方，取出的仍是灰暗而沉重的碎片。箱子上写着金，里面已经装满了铅。");
            add("book.maledict.realm.dig.2", "支撑梁开始断裂。我们把工具留在浅坑，沿河返回井口。若还有人来，这条路至少可以再走一次。");
            add("biome.maledict.blighted_wastes", "腐枯荒原");
            add("biome.maledict.blighted_mangrove_swamp", "腐枯红树林沼泽");
            add("biome.maledict.blighted_swamp", "腐枯沼泽");
            add("biome.maledict.blighted_desert", "腐枯沙漠");
            add("biome.maledict.blighted_salt_flats", "腐枯盐原");
            addBlock(MaledictBlocks.BLIGHTED_SAND, "腐枯沙");
            addBlock(MaledictBlocks.BLIGHTED_SANDSTONE, "腐枯砂岩");
            addBlock(MaledictBlocks.CRACKED_BLIGHTED_SOIL, "龟裂腐枯土");
            addBlock(MaledictBlocks.PALE_SALT_CRUST, "苍白盐壳");
            addItem(MaledictItems.SALT, "盐");
            add("biome.maledict.scarstone_peaks", "怪异晶峰");
            add("biome.maledict.scarstone_caverns", "怪异晶溶洞");
            addBlock(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE, "污秽石恶念之铅矿石");
            addBlock(MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE, "扭曲石恶念之铅矿石");
            addItem(MaledictItems.MALIGNANT_LEAD_FRAGMENT, "恶念之铅碎片");
            addBlock(MaledictBlocks.LUMENFALL_BISMUTH_ORE, "沉辉铋矿");
            addBlock(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK, "沉辉铋块");
            addItem(MaledictItems.LUMENFALL_BISMUTH_INGOT, "沉辉铋锭");
            addItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC, "折辉铅铋共晶");
            add("message.maledict.well_unavailable", "彼端无处落足，深井将你拒回。");
            add("message.maledict.vicissitude_rite.warning", "仪式已聆听你的呼唤。然而，回应你的存在必不听命于你。");
            add("message.maledict.vicissitude_rite.confirm", "再次右键，承担随之而来的后果。");
            add("message.maledict.vicissitude_rite.occupied", "附近已有同类存在，无法再次启动召唤仪式。");
            add("message.maledict.vicissitude_rite.cramped", "周围的空间太过狭小，无法洞开创口");
            add("message.maledict.realm_no_respawn", "此界无法安置你的归处。");
            addItem(MaledictItems.HANGMAN_FOOL, "倒吊人的愚见");
            addItem(MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS, "女祭司之灵相");
            add("entity.maledict.soul_echo", "灵魂残影");
            add("tooltip.maledict.hangman_fool.flavor.0", "献出力量，以求取人智");
            add("tooltip.maledict.hangman_fool.flavor.1", "智性虽有缺陷，却并非谬误");
            add("tooltip.maledict.hangman_fool.flavor.2", "沉沦于黑暗，以期光明");
            add("tooltip.maledict.hangman_fool.flavor.3", "");
            add("tooltip.maledict.hangman_fool.flavor.4", "");
            add("entity.maledict.hangman_trap", "倒吊人的陷阱法阵");
            add("entity.maledict.spirit_arrow", "精魂箭");
            add("entity.maledict.vicissitude_spirit_bolt", "无常的精魂弹");
            add("entity.maledict.vicissitude_scythe", "无常的镰刃");
            add("entity.maledict.vicissitude_light_orb", "无常的光球");
            add("malum.effect.maledict.hangman_fool.trap", "弹射物落到方块上留下陷阱法阵，接触生物时触发原有命中效果");
            add("malum.effect.maledict.hangman_fool.reflect", "有概率反弹弹射物，生命越低概率越高");
            add("malum.effect.maledict.hangman_fool.relay", "弹射物从自身16格内的法阵按近到远轮流射出，瞄准视线64格内的首个实体或方块，不消耗法阵");
            add("malum.effect.maledict.hangman_fool.restrictions", "无法举盾或触发不死图腾");
            add("itemGroup.maledict", "咒邪");
            add("itemGroup.maledict.lightfall_remains", "咒邪 | 坠光孑遗");
            add("entity.maledict.ossiferous", "骨孳者");
            add("entity.maledict.congregate", "群肉");
            add("entity.maledict.congregate_fragment", "群肉分体");
            addItem(MaledictItems.HOLLOW_SCEPTER, "空冕权杖");
            addItem(MaledictItems.VESTIGE_OF_MEANING, "失义残痕");
            add("advancements.maledict.station_notes.title", "井底留灯");
            add("advancements.maledict.station_notes.description", "获得《井站残记》");
            add("advancements.maledict.rite_notes.title", "无人回应");
            add("advancements.maledict.rite_notes.description", "获得《祭址残记》");
            add("advancements.maledict.dig_notes.title", "梁上的缺口");
            add("advancements.maledict.dig_notes.description", "获得《采掘残记》");
            add("entity.maledict.hollow_crowned", "空冕者");
            add("sounds.maledict.entity.hollow_crowned.roar", "空冕者威吓咆哮");
            add("sounds.maledict.entity.hollow_crowned.sweep", "空冕者横扫");
            add("sounds.maledict.entity.hollow_crowned.resonate", "空冕者空腔震鸣");
            add("sounds.maledict.entity.hollow_crowned.hurt", "空冕者受伤");
            add("sounds.maledict.entity.hollow_crowned.death", "空冕者死亡");
            add("entity.maledict.ruin_keeper", "守墟者");
            add("entity.maledict.voiceless_priest", "失语祭司");
            add("entity.maledict.witless_smith", "无智工匠");
            add("entity.maledict.mindless_remnant", "失智遗民");
            add("sounds.maledict.entity.ruin_keeper.guard", "守墟者格挡");
            add("sounds.maledict.entity.ruin_keeper.bash", "守墟者盾撞");
            add("sounds.maledict.entity.voiceless_priest.bell", "失语祭司鸣钟");
            add("sounds.maledict.entity.witless_smith.ambient", "无智工匠摩擦石壳");
            add("sounds.maledict.entity.mindless_remnant.ambient", "失智遗民摩擦石壳");
            add("sounds.maledict.entity.ruin_keeper.hurt", "守墟者受伤");
            add("sounds.maledict.entity.voiceless_priest.hurt", "失语祭司受伤");
            add("sounds.maledict.entity.witless_smith.hurt", "无智工匠受伤");
            add("sounds.maledict.entity.mindless_remnant.hurt", "失智遗民受伤");
            add("sounds.maledict.entity.ruin_keeper.death", "守墟者死亡");
            add("sounds.maledict.entity.voiceless_priest.death", "失语祭司死亡");
            add("sounds.maledict.entity.witless_smith.death", "无智工匠死亡");
            add("sounds.maledict.entity.mindless_remnant.death", "失智遗民死亡");
            add("entity.maledict.carnal", "凡胎");
            add("entity.maledict.insatiate", "无餍兽");
            add("sounds.maledict.entity.congregate.ambient", "群肉喘息");
            add("sounds.maledict.entity.carnal.ambient", "凡胎喘息");
            add("sounds.maledict.entity.congregate.hurt", "群肉受伤");
            add("sounds.maledict.entity.carnal.hurt", "凡胎受伤");
            add("sounds.maledict.entity.congregate.death", "群肉死亡");
            add("sounds.maledict.entity.carnal.death", "凡胎死亡");
            add("entity.maledict.manylimb", "群肢者");
            add("entity.maledict.ossiferous.frost", "霜孳者");
            add("entity.maledict.ossiferous.grit", "砾孳者");
            add("entity.maledict.ossiferous.salt", "盐孳者");
            add("entity.maledict.ossiferous.marsh", "沼孳者");
            add("entity.maledict.bone_arrow", "骨箭");
            add("entity.maledict.bone_spike", "骨刺");
            addItem(MaledictItems.BONE_ARROW, "骨箭");
            addItem(MaledictItems.BONE_SPIKE, "骨刺");
            addBlock(MaledictBlocks.AMALGAM, "汞齐");
            add("block.maledict.amalgam.gold", "金汞齐");
            add("block.maledict.amalgam.copper", "铜汞齐");
            add("block.maledict.amalgam.netherite", "下界合金汞齐");
            add("block.maledict.amalgam.lumenfall_bismuth", "沉辉铋汞齐");
            add("block.maledict.amalgam.tin", "锡汞齐");
            add("block.maledict.amalgam.lead", "铅汞齐");
            add("block.maledict.amalgam.silver", "银汞齐");
            add("block.maledict.amalgam.zinc", "锌汞齐");
            add("block.maledict.amalgam.steel", "钢汞齐");
            add("block.maledict.amalgam.aluminum", "铝汞齐");
            addBlock(MaledictBlocks.MERCURIAL_REMNANT, "水银遗骸");
            addItem(MaledictItems.MERCURIAL_REMNANT_BUCKET, "水银遗骸桶");
            add("tooltip.maledict.mercurial_remnant.1", "水银曾是变化本身。");
            add("tooltip.maledict.mercurial_remnant.2", "如今，它甚至无法流动。");
            add("biome.maledict.blighted_snowfields", "腐枯雪原");
            addItem(MaledictItems.ASHEN_SULFUR, "烬硫");
            addBlock(MaledictBlocks.VENTSTONE, "排气岩");
            addBlock(MaledictBlocks.SULFUROUS_SEDIMENT, "硫质沉积岩");
            addBlock(MaledictBlocks.ASHEN_SULFUR_CLUSTER, "烬硫晶簇");
            addBlock(MaledictBlocks.BLIGHTED_SNOW, "腐枯雪");
            addBlock(MaledictBlocks.BLIGHTED_ICE, "腐枯冰");
            add("malum.gui.book.entry.void.maledict.ashen_sulfur", "烬硫");
            add("malum.gui.book.entry.void.maledict.ashen_sulfur.description", "燃烧之志已然消亡");
            add("malum.gui.book.entry.page.headline.void.maledict.ashen_sulfur", "烬硫");
            add("malum.gui.book.entry.page.text.void.maledict.ashen_sulfur.1", "硫，乃物质之中潜藏的火焰， 亦是驱使万物趋向变化的内在 意志。");
            add("malum.gui.book.entry.page.text.void.maledict.ashen_sulfur.2", "腐枯界地底，死寂排气口的岩 缘尚留有苍黄的硫晶。然而， 此地的硫早已失却其可燃之性 。纵使置于烈焰之中，亦不见 半点火光。此非燃烧所余之灰 烬，而是再也无从燃烧之物。");
            add("entity.maledict.proliferant", "增生者");
            addItem(MaledictItems.HYLIC_MARROW, "凡性髓质");
            add("entity.maledict.raven", "渡鸦");
            add("entity.maledict.raven_feather", "渡鸦飞羽");
            addItem(MaledictItems.RAVEN_SPAWN_EGG, "渡鸦刷怪蛋");
            addItem(MaledictItems.RAVEN_FEATHER, "渡鸦羽毛");
            add("enchantment.maledict.ectoplasm", "灵质");
            add("enchantment.maledict.reminiscence", "追忆");
            add("enchantment.maledict.aftertaste", "回味");
            add("enchantment.maledict.diplopia", "复视");
            add("enchantment.maledict.ectoplasm.desc",
                "每级使射出的箭矢速度提高 8%，每发消耗背包中（等级 + 1）÷ 2 枚精魂；精魂不足时不生效。");
            add("enchantment.maledict.reminiscence.desc",
                "射出的箭矢可穿过一次方块，能够穿透的厚度为 2 + 等级 格。");
            add("enchantment.maledict.aftertaste.desc",
                "镰刀命中时，按这一击占目标最大生命的比例，尝到其掉落物本可提供的饥饿与饱食度；"
                + "1 至 3 级分别回复 50%、60%、70%，掉落物附带的食物效果也会一并生效。");
            add("enchantment.maledict.diplopia.desc",
                "回旋投掷的镰刀每级额外多出一把幻影，从不同角度飞出，只造成 50% 的伤害；"
                + "幻影在返程时消散，不会回到手中。");
            addItem(MaledictItems.INCURSUS_BLADE, "神侵恶刃");
            addItem(MaledictItems.LOVER_AXE, "恋人之斧");
            addItem(MaledictItems.MELTFALL_AXE, "熔坠之斧");
            add("tooltip.maledict.meltfall_axe.flavor", "熔炼，坠落，秘仪的开始");
            add("tooltip.maledict.lover_axe.flavor", "纵然是死亡也无法使我们分离");
            add("malum.gui.book.entry.void.maledict.lover_axe", "恋人之斧");
            add("malum.gui.book.entry.void.maledict.lover_axe.description", "纵然是死亡也无法使我们分离");
            add("malum.gui.book.entry.page.headline.void.maledict.lover_axe", "恋人之斧");
            add("malum.gui.book.entry.page.text.void.maledict.lover_axe.1",
                "以熔坠之斧为底，用折辉铅铋 共晶与精魂再行灌注。斧刃每 次有效近战命中都会削去目标 "
                + "百分之二的最大生命值，创伤 在目标真正死亡后才会消失。");
            add("malum.gui.book.entry.maledict.meltfall_axe", "熔坠之斧");
            add("malum.gui.book.entry.maledict.meltfall_axe.description", "熔炼，坠落，秘仪的开始");
            add("malum.gui.book.entry.page.headline.maledict.meltfall_axe", "熔坠之斧");
            add("malum.gui.book.entry.page.text.maledict.meltfall_axe.1",
                "将腐枯的随机性拟化为堕落， 我得到了一种极其不受控的武 器。");
            add("malum.gui.book.entry.page.text.maledict.meltfall_axe.2",
                "持有它会使造成和受到的伤害 都大大提升。");
            add("tooltip.maledict.lover_axe.wound", "每次有效近战命中使目标最大生命值降低 2%，真正死亡后清除。");
            add("tooltip.maledict.lover_axe.descent", "主手或副手持有时每秒增加 0.1 堕落；离手每秒减少 0.1。");
            add("tooltip.maledict.lover_axe.charged", "蓄力至少 90% 的有效命中额外增加 2 堕落。");
            addItem(MaledictItems.REMEMBRANCE_BOW, "思念弓");
            add("entity.maledict.probe_spectral_arrow", "光灵箭");
            add("entity.maledict.probe_arrow", "箭");
            addItem(MaledictItems.ELEGY_BOW, "哀歌弓");
            add("malum.gui.book.entry.maledict.remembrance_bow", "思念弓");
            add("malum.gui.book.entry.maledict.remembrance_bow.description", "穿越阻隔的思念");
            add("malum.gui.book.entry.page.headline.maledict.remembrance_bow", "思念弓");
            add("malum.gui.book.entry.page.text.maledict.remembrance_bow.1",
                "若能汇集末影人的魔法并以星 灵织物承载，就能使灵魂木产 生奇妙的性质。");
            add("malum.gui.book.entry.page.text.maledict.remembrance_bow.2",
                "拉动这种材质的弓只需要一般 弓一半的时间，射出的箭矢不 仅更快，还可以有限度的穿过 "
                + "方块。逆转末影人魔法的效果 则足以让其击中末影人自身。");
            add("malum.gui.book.entry." + ELEGY_BOW_ENTRY, "哀歌弓");
            add("malum.gui.book.entry." + ELEGY_BOW_ENTRY + ".description", "停不下的思念");
            add("malum.gui.book.entry.page.headline." + ELEGY_BOW_ENTRY, "哀歌弓");
            add("malum.gui.book.entry.page.text." + ELEGY_BOW_ENTRY + ".1",
                "我走不出来。  我走不出来。  我走不出来。  我走不出来。  我走不出来。  我走不出来。  我走不出来。");
            add("malum.gui.book.entry.page.text." + ELEGY_BOW_ENTRY + ".2",
                "我走不出来。  我走不出来。  我走不出来。  我走不出来。  我将我不止息的哀歌灌注到弓 中，使之具有了满蓄力自动发 射的能力。");
            add("malum.gui.book.entry." + TOTEMIC_RUNES_CONTINUED_ENTRY, "图腾符文：续");
            add("malum.gui.book.entry." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".description", "重复实验直至推翻");
            add("malum.gui.book.entry.page.headline." + TOTEMIC_RUNES_CONTINUED_ENTRY, "图腾符文：续");
            add("malum.gui.book.entry.page.text." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".1",
                "在适当调整符文仪式的画法后 ，我又成功刻印了其他灵气仪 式在符板上。");
            add("malum.gui.book.entry.page.text." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".2",
                "看来之前得出的只有基本元素 对应的仪式才能起效是不完 全正确的。原因是这些脉动更 加的单纯，因而效果与完整的 仪式有些区别。");
            add("malum.gui.book.entry." + RUNE_OF_SATIATION_ENTRY, "饱食符文");
            add("malum.gui.book.entry." + RUNE_OF_SATIATION_ENTRY + ".description", "饱足里的第二份");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_SATIATION_ENTRY, "饱食符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_SATIATION_ENTRY + ".1",
                "饱食符文是治疗仪式的弱化延 伸。缺少了足够的场域，改由 精炼食物中的能量来恢复生命 。由于饱足而能恢复生命时， 会额外恢复一份。这一份与原 本食物能够提供的等量。");
            add("malum.gui.book.entry." + RUNE_OF_DECAY_ENTRY, "衰朽符文");
            add("malum.gui.book.entry." + RUNE_OF_DECAY_ENTRY + ".description", "磨去血肉");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_DECAY_ENTRY, "衰朽符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_DECAY_ENTRY + ".1",
                "衰朽仪式的脉动刻进符板，也 变得迟钝了。佩戴者身边的敌 对之物会被缓缓磨去血肉，但 却无法因此而死。");
            add("malum.gui.book.entry." + RUNE_OF_THE_PACK_ENTRY, "兽群符文");
            add("malum.gui.book.entry." + RUNE_OF_THE_PACK_ENTRY + ".description", "同行的獠牙");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_THE_PACK_ENTRY, "兽群符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_THE_PACK_ENTRY + ".1",
                "赋能的脉动从前刻在怪物身上 ， 如今拗回来只认自己的兽群。 十六格内的随从获得各一级抗 性提升、力量与迅捷。");
            add("malum.gui.book.entry." + RUNE_OF_RIPENING_ENTRY, "熟成符文");
            add("malum.gui.book.entry." + RUNE_OF_RIPENING_ENTRY + ".description", "点滴积累");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_RIPENING_ENTRY, "熟成符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_RIPENING_ENTRY + ".1",
                "把滋养仪式的力量拗转而导向 自身，使滋养生灵肉体的力量 改为强健我的精神。熟成符文 可以相对稳定的增加四分之一 经验获取。不多，但是够用。");
            add("malum.gui.book.entry." + VOID_RUNEWORKING_ENTRY, "虚空符文工艺：拾遗");
            add("malum.gui.book.entry." + VOID_RUNEWORKING_ENTRY + ".description", "拗转白镴");
            add("malum.gui.book.entry.page.headline." + VOID_RUNEWORKING_ENTRY, "虚空符文工艺：拾遗");
            add("malum.gui.book.entry.page.text." + VOID_RUNEWORKING_ENTRY + ".1",
                "作为与这本书原作者不同的魔 法施行者，将恶念白镴这一反 魔法金属拗转到能为魔法所用 是我一直以来的研究。");
            add("malum.gui.book.entry.page.text." + VOID_RUNEWORKING_ENTRY + ".2",
                "基于虚空符文的工艺，我引入 了一些变量来突出白镴的一面 而拒绝其另一面。用白镴施行 魔法既不实用又不安全，但这 就是我想要的。");
            add("malum.gui.book.entry." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY, "演进凝滞符文");
            add("malum.gui.book.entry." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY + ".description", "阻止演进");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY, "演进凝滞符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY + ".1",
                "阻止演进，是白镴的核心要 素。与意识相配后，具有一定 的倾向性，能够阻止由外而来 的演进。");
            add("malum.gui.book.entry." + RUNE_OF_ROTTEN_BONE_ENTRY, "朽骨符文");
            add("malum.gui.book.entry." + RUNE_OF_ROTTEN_BONE_ENTRY + ".description", "拥抱枯骨");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_ROTTEN_BONE_ENTRY, "朽骨符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_ROTTEN_BONE_ENTRY + ".1",
                "终有一天，\n她将离开他们而独自离去， \n她会厌倦天国天使们的歌声，\n而更愿意去拥抱凡人的枯骨。");
            add("malum.gui.book.entry." + UMBRAL_EXPERIMENT_ENTRY, "幽影精魂的实验");
            add("malum.gui.book.entry." + UMBRAL_EXPERIMENT_ENTRY + ".description", "探求禁忌……有意义吗");
            add("malum.gui.book.entry.page.headline." + UMBRAL_EXPERIMENT_ENTRY, "幽影精魂的实验");
            add("malum.gui.book.entry.page.text." + UMBRAL_EXPERIMENT_ENTRY + ".1",
                "在获取了大量幽影精魂后，我 用已经证明过有效的符板进行 自由的创作。在一些弯路过后 ，我获得了以下的符板。");
            add("malum.gui.book.entry." + RUNE_OF_MELANCHOLIA_ENTRY, "抑郁符文");
            add("malum.gui.book.entry." + RUNE_OF_MELANCHOLIA_ENTRY + ".description", "谵妄的幻想，终归");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_MELANCHOLIA_ENTRY, "抑郁符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_MELANCHOLIA_ENTRY + ".1",
                "我好忧愁。  我好忧愁。  我好忧愁。  我好忧愁。");
            add("malum.gui.book.entry." + RUNE_OF_BLISS_ENTRY, "无忧符文");
            add("malum.gui.book.entry." + RUNE_OF_BLISS_ENTRY + ".description", "无爱亦无忧愁");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_BLISS_ENTRY, "无忧符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_BLISS_ENTRY + ".1",
                "可是，有什么办法呢？\n 谁在爱，\n 谁就应该与他所爱的人 分担命运。\n  永恒的坠落，\n无爱亦无忧愁，\n 即是最终的虚无。");
            add("malum.gui.book.entry." + RUNE_OF_THE_FALLEN_ENTRY, "堕落符文");
            add("malum.gui.book.entry." + RUNE_OF_THE_FALLEN_ENTRY + ".description", "选择，或是未被选择");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_THE_FALLEN_ENTRY, "堕落符文");
            add("malum.gui.book.entry.page.text." + RUNE_OF_THE_FALLEN_ENTRY + ".1",
                "由金中的金，究极的神圣堕落 为原始而沉重的铅。所谓的恶 意即是这种痛苦的具现化。我 精制了这份恶念，制作成了这 一份符文。它会将这份恶念施 加在对方身上，使每一次回复 生命堕化为一次苦痛。");
            addBlock(MaledictBlocks.MNEMONIC_OBELISK, "回忆方尖碑");
            addBlock(MaledictBlocks.SOULWOOD_OBELISK, "灵魂木方尖碑");
            addBlock(MaledictBlocks.MNEMONIC_OBELISK_COMPONENT, "回忆方尖碑");
            addBlock(MaledictBlocks.SOULWOOD_OBELISK_COMPONENT, "灵魂木方尖碑");
            addCodexEntry("maledict.spirit_arrows", "精魂箭", "以精魂为锋",
                          "我试着以精魂代替燧石，制成 了八种箭矢。它们可以用弓或 弩射出，命中时也能暴露生物 的灵魂。\n不同精魂的性质仍留在箭头上 ，选对箭矢，便能省去不少麻 烦。");
            addCodexEntry("maledict.sacred_spirit_arrow", "神圣精魂箭", "驱逐亡者",
                          "神圣精魂排斥死而不息之物。 对亡灵生物造成的箭矢伤害提 高一半。");
            addCodexEntry("maledict.wicked_spirit_arrow", "邪恶精魂箭", "侵蚀生者",
                          "邪恶精魂更善于侵蚀生者。对 非亡灵生物造成的箭矢伤害提 高一半。");
            addCodexEntry("maledict.arcane_spirit_arrow", "奥术精魂箭", "箭锋之外",
                          "奥术精魂将魔法一同送入伤口 。命中后，额外造成三点有力 的伤害。");
            addCodexEntry("maledict.eldritch_spirit_arrow", "邪术精魂箭", "伤口的回响",
                          "邪术精魂使箭矢的伤害有了回 响。命中后，额外造成相当于 箭矢伤害一半的有力的伤害。 这一份不计暴击增伤。");
            addCodexEntry("maledict.aerial_spirit_arrow", "澄空精魂箭", "乘风而行",
                          "澄空精魂使箭矢更加轻快。射 出时的速度提高一半，也因此 飞得更远，命中更重。");
            addCodexEntry("maledict.aqueous_spirit_arrow", "碧水精魂箭", "穿行水中",
                          "碧水精魂使箭矢得以穿行水中 。在水中不会受到额外阻力， 也不会因重力下坠。");
            addCodexEntry("maledict.earthen_spirit_arrow", "大地精魂箭", "沉重的箭锋",
                          "大地精魂使箭头更加沉重。基 础伤害提高一点五，实际增加 的伤害随箭矢速度而变化。");
            addCodexEntry("maledict.infernal_spirit_arrow", "狱火精魂箭", "无处遁形",
                          "狱火精魂使箭矢燃烧，能够点 燃目标。命中后还会使目标发 光十秒，让它无处遁形。");
            addItem(MaledictItems.SACRED_SPIRIT_ARROW, "神圣精魂箭");
            addItem(MaledictItems.WICKED_SPIRIT_ARROW, "邪恶精魂箭");
            addItem(MaledictItems.ARCANE_SPIRIT_ARROW, "奥术精魂箭");
            addItem(MaledictItems.ELDRITCH_SPIRIT_ARROW, "邪术精魂箭");
            addItem(MaledictItems.AERIAL_SPIRIT_ARROW, "澄空精魂箭");
            addItem(MaledictItems.AQUEOUS_SPIRIT_ARROW, "碧水精魂箭");
            addItem(MaledictItems.EARTHEN_SPIRIT_ARROW, "大地精魂箭");
            addItem(MaledictItems.INFERNAL_SPIRIT_ARROW, "狱火精魂箭");
            add("attribute.name.maledict.powder_snow_damage", "冻结伤害");
            add("attribute.name.maledict.transcend_omen", "超越预兆");
            add("attribute.name.maledict.transcend_omen.desc",
                "与恶念转化互相抵消，余量按转化配方消耗护甲等防御属性，以独立乘区按百分比增强法术属性。"
                + "仅增强已偏离默认值的法术属性；多条有效路线分摊收益，共用防御只扣除一次。");
            add("attribute.name.maledict.descent", "堕落");
            add("attribute.name.maledict.descent.desc",
                "提高造成与受到的伤害，倍率随双方堕落值之和增加而增加");
            add("entity.maledict.first_vicissitude", "无常(WIP)");
            addItem(MaledictItems.AGE_OF_ENLIGHTENMENT, "启蒙之年");
            addItem(MaledictItems.LUNAR_MIDHEAVEN, "月中天");
            addItem(MaledictItems.BLEEDING_EYE, "流血之眼");
            add("tooltip.maledict.bleeding_eye", "鲜红");
            addItem(MaledictItems.CURIO_RETURN_TOKEN, "保管凭证");
            addItem(MaledictItems.FIRST_VICISSITUDE_PHASE_ONE_SPAWN_EGG, "无常刷怪蛋（一阶段）");
            addItem(MaledictItems.FIRST_VICISSITUDE_PHASE_TWO_SPAWN_EGG, "无常刷怪蛋（二阶段）");
            addItem(MaledictItems.RUNE_OF_SATIATION, "饱食符文");
            addItem(MaledictItems.RUNE_OF_DECAY, "衰朽符文");
            addItem(MaledictItems.RUNE_OF_THE_PACK, "兽群符文");
            addItem(MaledictItems.RUNE_OF_RIPENING, "熟成符文");
            addItem(MaledictItems.RUNE_OF_STAGNANT_EVOLUTION, "演进凝滞符文");
            addItem(MaledictItems.RUNE_OF_ROTTEN_BONE, "朽骨符文");
            addItem(MaledictItems.RUNE_OF_MELANCHOLIA, "抑郁符文");
            addItem(MaledictItems.RUNE_OF_BLISS, "无忧符文");
            addItem(MaledictItems.RUNE_OF_THE_FALLEN, "堕落符文");
            addItem(MaledictItems.EMPEROR_IN_THE_EGGSHELL, "蛋壳中的皇帝");
            addItem(MaledictItems.STARWATER_REFLECTION, "镜水映星");
            add("malum.effect.maledict.starwater_reflection.deflection", "佩戴时，第一枚弹射物的发射方向随机偏移。");
            add("malum.effect.maledict.starwater_reflection.tracking", "第二枚弹射物通常追踪前方的敌对生物，随后循环。");
            add("tooltip.maledict.starwater_reflection.synergy", "连携：%s");
            add("tooltip.maledict.starwater_reflection.acceleration", "第二枚弹射物以 1.25 倍初速飞出，随后循环。");
            add("malum.effect.maledict.emperor_in_the_eggshell.window", "受击后获得 %s tick 的特殊无敌帧");
            add("malum.effect.maledict.emperor_in_the_eggshell.guard",
                "受到的伤害不会超过最大生命的 %s%%");
            add("effect.maledict.age_of_enlightenment", "启蒙之年");
            add("effect.maledict.age_of_darkness", "黑暗时代");
            add("effect.maledict.age_of_enlightenment.description",
                "人们把蒙昧与黑暗错认为神圣，你的近战攻击伤害翻倍；每级额外给予 3 次法杖施法充能。");
            add("effect.maledict.age_of_darkness.description",
                "任由野蛮焚烧文明的黑暗时代啊，每级降低 20% 魔法抗性、灵魂护盾容量与灵魂护盾稳固度。");
            add("effect.maledict.blessing_of_life", "生灵之祝");
            add("effect.maledict.blessing_of_life.description",
                "生灵的祝祷随饱足流入血脉：自然回复生命时额外回复一份。");
            add("effect.maledict.decay", "衰朽之息");
            add("effect.maledict.decay.description",
                "佩戴者身边的敌对之物每两秒被磨去半颗心，永不致命。");
            add("effect.maledict.thinning", "汰余之令");
            add("effect.maledict.thinning.description",
                "佩戴者身边同种敌对生物超过八只时，每2秒对外围的敌人造成1.5的伤害。");
            add("effect.maledict.ripening", "熟成之赐");
            add("effect.maledict.ripening.description",
                "佩戴者获得的每一份经验都多出四分之一。");
            add("effect.maledict.sacrifice", "献祭");
            add("advancements.maledict.wisdom_sacrifice.title", "智慧的牺牲");
            add("advancements.maledict.wisdom_sacrifice.description", "熬过九天九夜的献祭，获得贤者的智慧。");
            add("effect.maledict.sacrifice.description",
                "贤者献祭生命，因而获取智慧。然而并非每一次牺牲都会带来智慧，只有模仿先贤的仪式，才有可能获得先贤的智慧");
            add("effect.maledict.fallen", "堕落");
            add("effect.maledict.fallen.description",
                "生命回复会堕落成伤口");
            add("curios.identifier.delusion", "视界");
            add("curios.modifiers.delusion", "装备于视界槽位时：");
            add("malum.effect.maledict.age_of_enlightenment.cooldown", "佩戴时冷却速度加倍");
            add("malum.effect.maledict.age_of_enlightenment.spirit_void", "攻击半生命值目标时触发收获精魂时的效果");
            add("malum.effect.maledict.age_of_enlightenment.enlightenment", "击杀敌人时获得启蒙之年，已有则延长时间");
            add("malum.effect.maledict.blessing_of_life", "自然回复生命时额外回复等量的一份。");
            add("malum.effect.maledict.decay", "身边敌对之物每两秒被磨去半颗心，永不致命。");
            add("malum.effect.maledict.ripening", "获得的经验多出四分之一。");
            add("malum.effect.maledict.pack_boon", "十六格内属于自己的随从获得抗性提升、力量与迅捷各 I 级。");
            add("malum.effect.maledict.rotten_bone",
                "若生命上限大于1点，则死亡时以25%最大生命值为代价逃离死亡");
            add("malum.effect.maledict.melancholia",
                "会逐渐获得同类伤害的抗性。治疗和伤害对你来说都很麻木。");
            add("malum.effect.maledict.bliss.damage",
                "增加对血量比例不同的造成、受到的伤害。");
            add("malum.effect.maledict.bliss.forced_hit",
                "强制使双方的攻击可以命中。");
            add("malum.effect.maledict.fallen",
                "使对方的生命回复堕落成伤口");
            add("tooltip.maledict.age_of_enlightenment.hold_shift", "按住 Shift 追问一个不该问的问题");
            add("tooltip.maledict.age_of_enlightenment.shift", "黑暗的时代曾经存在过吗");
            add("tooltip.maledict.age_of_enlightenment.shift.enlightened", "那无穷，无限，永动的启蒙之年啊");
            add("tooltip.maledict.curio_return_token", "右键领取被无常没收、尚未归还的饰品。全部交付后凭证才会消失。");
            add("message.maledict.first_vicissitude.curio_return_pending",
                "还有 %s 件饰品由无常保管：腾出背包或饰品栏空间后会自动归还");
            add("message.maledict.first_vicissitude.curio_return_complete", "被没收的饰品已全部归还");
            add("message.maledict.first_vicissitude.adaptation",
                "墨守成规，因循守旧，无常视之如粪土");
            add("message.maledict.first_vicissitude.attack", "命运总是会将人逼上悬崖，犹如恶客造访");
            add("message.maledict.first_vicissitude.phase_two",
                "所谓无常，就是圣人行走在正道上，依然会遇见的命运");
            add("sounds.maledict.entity.raven.ambient", "渡鸦鸣叫");
            add("sounds.maledict.entity.raven.hurt", "渡鸦受伤");
            add("sounds.maledict.entity.raven.death", "渡鸦死亡");
            add("sounds.maledict.entity.raven.step", "渡鸦脚步声");
            add("sounds.maledict.entity.raven.fly", "渡鸦振翅");
            add("sounds.maledict.music.vicissitude.phase_one", "无常：恶客造访");
            add("sounds.maledict.music.vicissitude.phase_two", "无常：不得已");
            add("sounds.maledict.item.incursus_blade.throw", "神侵恶刃：清脆的鸣叫 回旋而去");
            add("sounds.maledict.item.incursus_blade.recall", "神侵恶刃：撕风裂帛 金声玉振");
            add("sounds.maledict.item.incursus_blade.ascension", "神侵恶刃：振翅");
            add("sounds.maledict.item.incursus_blade.slash", "神侵恶刃：侵蚀");
            add("sounds.maledict.item.incursus_blade.crit", "神侵恶刃：狂喜咆哮");
            add("tooltip.maledict.incursus_blade.description", "吞噬精魂成长，向周身挥出锋刃的凶邪镰刀。");
            add("tooltip.maledict.incursus_blade.unlock_hint", "精魂之力到达神圣之数会解锁更本征的力量");
            add("tooltip.maledict.incursus_blade.hold_shift", "按住 Shift 查看精魂详情");
            add("tooltip.maledict.incursus_blade.infusion", "拿起恶刃右键精魂或织魂袋，也可拿起精魂或织魂袋右键恶刃。");
            add("tooltip.maledict.incursus_blade.infuse_jar", "用恶刃右键背包里或地上的精魂罐。");
            add("tooltip.maledict.incursus_blade.infuse_matching", "在自己的背包中，拿起恶刃 Ctrl + 右键精魂，吞噬全部同类散装精魂。");
            add("tooltip.maledict.incursus_blade.cost_out_of_range", "超出数值范围");
            add("message.maledict.incursus_blade.infused_single", "已吞噬 %1$s 个%2$s，强化 +%3$s 级");
            add("message.maledict.incursus_blade.infused_many", "已吞噬 %1$s 个精魂，强化共 +%2$s 级");
            add("tooltip.maledict.incursus_blade.spirit.earthen", "大地 %s（%s/%s）：攻击力");
            add("tooltip.maledict.incursus_blade.spirit.aqueous", "碧水 %s（%s/%s）：冻结伤害");
            add("tooltip.maledict.incursus_blade.spirit.arcane", "奥术 %s（%s/%s）：魔法伤害");
            add("tooltip.maledict.incursus_blade.spirit.aerial", "澄空 %s%%（%s/%s）：净化随机负面并获得随机正面效果");
            add("tooltip.maledict.incursus_blade.spirit.sacred", "神圣 %s%%（%s/%s）：缩短敌方正面效果，延长或施加负面效果");
            add("tooltip.maledict.incursus_blade.spirit.infernal", "狱火 %s（%s/%s）：抢夺 +%s");
            add("tooltip.maledict.incursus_blade.spirit.eldritch", "邪术 %s%%（%s/%s）：将部分伤害转化为伤害吸收值（有上限），并立即恢复灵魂护盾");
            add("tooltip.maledict.incursus_blade.spirit.wicked", "邪恶 %s%%（%s/%s）：暴击伤害");
            add("malum.gui.book.entry.void.maledict.incursus_blade", "神侵恶刃");
            add("malum.gui.book.entry.void.maledict.incursus_blade.description", "永无止境的饥渴");
            add("malum.gui.book.entry.page.headline.void.maledict.incursus_blade", "神侵恶刃");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.1",
                "也许是坠井击碎了我对禁忌的 畏怖。恶念白镴对知识消退的 渴望铸造了挽魂锋镰。");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.2",
                "那么能否将这种排斥转化为一 种显性的魔法性质呢？之前的 研究提醒了我，如果能够构建 一个动态稳定的环境，在八种 精魂脉动的刺激下，也许第九 种奥术能量的脉动得以显现。");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.3",
                "最后我得到了这种武器，挽魂 锋镰本身的意志被虚空吞噬殆 尽，这片空无渴求着吞并一切 ，而八种精魂完全受其操控， 甚至脉动被扭曲，从而对外展 现出意料之外的能力。");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.4",
                "随着投入精魂数量的增加，这 柄武器也更加的难以捉摸。我 将之称为神侵恶刃，并希望这 片虚空能够满足于脉动。");
            add("malum.gui.book.entry." + OBELISKS_ENTRY, "异质方尖碑");
            add("malum.gui.book.entry." + OBELISKS_ENTRY + ".description", "排斥与回忆");
            add("malum.gui.book.entry.page.headline." + SOULWOOD_OBELISK_PAGE, "灵魂木方尖碑");
            add("malum.gui.book.entry.page.text." + SOULWOOD_OBELISK_PAGE + ".1",
                "巧妙的利用恶念金属对魔法的 排斥可使神圣金的力量更加集 中，从而得到二分之一的加速 效果。");
            add("malum.gui.book.entry.page.headline." + MNEMONIC_OBELISK_PAGE, "回忆方尖碑");
            add("malum.gui.book.entry.page.text." + MNEMONIC_OBELISK_PAGE + ".1",
                "经验晶已经证明了它的成功。 加入更多忆念残片中凝结的力 量则可以使附魔的力量更加辉 煌，达到惊人的十个书架的效 果。");
            add("malum.gui.rite." + VICISSITUDE_RITE_ID, "无常仪式");
            add("malum.gui.rite.corrupted_" + VICISSITUDE_RITE_ID, "无常仪式");
            add("malum.gui.rite." + GREATER_RITE_ID, "无常大仪式");
            add("malum.gui.rite.corrupted_" + GREATER_RITE_ID, "无常大仪式");
            add("malum.gui.rite." + ELDRITCH_RITE_ID, "邪术无常仪式(WIP!)");
            add("malum.gui.rite.corrupted_" + ELDRITCH_RITE_ID, "邪术无常仪式");
            add("malum.gui.rite." + GREATER_ELDRITCH_RITE_ID, "邪术无常大仪式");
            add("malum.gui.rite.corrupted_" + GREATER_ELDRITCH_RITE_ID, "邪术无常大仪式");
            add("malum.gui.book.entry." + RITE_ENTRY, "无常仪式");
            add("malum.gui.book.entry." + RITE_ENTRY + ".description", "唤来无法收回之物");
            add("malum.gui.book.entry.page.headline." + RITE_ENTRY, "无常仪式");
            add("malum.gui.book.entry.page.text." + RITE_ENTRY + ".1",
                "无常不是我能够创造的存在， 它只是从伤口侵入的影子。遵 从未知的法则，用三枚奥术精 魂 开启一扇微小的门扉，四枚推 得更开； 那顺门扉而来之物即是命运的 恶客。");
            add("malum.gui.book.entry.page.text." + RITE_ENTRY + ".2",
                "使用邪术精魂会扩大无常仪式 的影响力。更完整的影子照落 在此处，虽然影子很 难说完整。而两枚邪术精魂则 会召唤更加完整的一面。");
            add("malum.gui.rite.corrupted_" + SACRIFICE_RITE_ID, "牺牲仪式");
            add("malum.gui.book.entry.page.text.corrupt_" + SACRIFICE_RITE_ID + ".hover",
                "在撑过献祭后，获得一个额外 的符文槽位和一个视界槽位。");
            add("malum.gui.book.entry." + SACRIFICE_RITE_ENTRY, "牺牲仪式");
            add("malum.gui.book.entry." + SACRIFICE_RITE_ENTRY + ".description", "智慧的代价");
            add("malum.gui.book.entry.page.text." + SACRIFICE_RITE_PAGE,
                "智慧从何而来？于一场刻意的 仪式中，使用提尔锋伤害自己 ，妄想获得贤人的智慧，这能 够实现吗？");
            add("malum.gui.book.entry.page.text." + SACRIFICE_RITE_PAGE + ".2",
                "在九天九夜的折磨中，我确实 看到了些什么，也知道了些什 么。我的身体有额外的位置能 够刻画符文，而我的眼睛变成 了一处门扉。 透过这献祭的视界，我能够更 清楚的看这世界。");
            add("malum.gui.book.entry." + BLEEDING_EYE_ENTRY, "流血之眼");
            add("malum.gui.book.entry." + BLEEDING_EYE_ENTRY + ".description", "门扉之遗");
            add("malum.gui.book.entry.page.headline." + BLEEDING_EYE_ENTRY, "流血之眼");
            add("malum.gui.book.entry.page.text." + BLEEDING_EYE_ENTRY + ".1",
                "提尔锋干净的切下了我的一只 眼睛。这是预期的牺牲。");
            add("malum.gui.book.entry.page.text." + BLEEDING_EYE_ENTRY + ".2",
                "这留下的眼睛因而被祝圣，\n仍然在源源不断的露出鲜血。\n 一片鲜红。但是值得。");
            add("malum.gui.book.entry.page.headline." + HANGMAN_FOOL_PAGE, "倒吊人的愚见");
            add("malum.gui.book.entry.page.text." + HANGMAN_FOOL_PAGE + ".1",
                "升临高天，\n落入深谷。\n 倒吊自身，\n坠入深井，");
            add("malum.gui.book.entry.page.text." + HANGMAN_FOOL_PAGE + ".2",
                "让灵知踏过七重长阶，\n借以倒映纯粹的真知。\n 我的功业将成。");
            add("malum.gui.book.entry.page.headline." + HIGH_PRIESTESS_PAGE, "女祭司之灵相");
            add("malum.gui.book.entry.page.text." + HIGH_PRIESTESS_PAGE + ".1",
                "在面纱之后，渴望超越的道路");
        }else {
            add("maledict.codex.arrow_index", "Arrow Index");
            add("maledict.codex.rune_index", "Rune Index");
            add("dimension.maledict.blighted_realm", "The Blighted Realm");
            addBlock(MaledictBlocks.WITHERED_LEAF_LITTER, "Withered Leaf Litter");
            addBlock(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS, "Exposed Soulwood Roots");
            addBlock(MaledictBlocks.SOULWOOD_STILT_ROOTS, "Soulwood Stilt Roots");
            addBlock(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES, "Fallen Soulwood Branches");
            addBlock(MaledictBlocks.WITHERLIGHT_LAMP, "Witherlight Branch Lamp");
            addBlock(MaledictBlocks.STRANGE_CRYSTAL_SPIKE, "Strange Crystal Spike");
            addBlock(MaledictBlocks.STRANGE_CRYSTAL_BLOCK, "Strange Crystal Block");
            add("book.maledict.realm.station", "Well Station Notes");
            add("book.maledict.realm.station.1",
                "The well is dry. We took the old ladder down and stored the lead fragments from the dig in the side room. The beams bear the same notches as the timber frame there. Others must have rested here before us.");
            add("book.maledict.realm.station.2",
                "Still no answer at the rite site. Back here, the marks on the rim remain; pale mushrooms glow by the branches.");
            add("book.maledict.realm.station.3",
                "I made a stand of fallen twigs for a cluster and set it by the ladder. Brighter than a lone mushroom. Enough to see the next rung.");
            add("book.maledict.realm.station.4",
                "The old side passage collapsed. We left it alone. The remaining fragments are in the chest; the lamps stay below. If you followed the rite site's marks here, check the ladder first. Do not jump straight down.");
            addBlock(MaledictBlocks.WITHERLIGHT_MUSHROOM, "Witherlight Mushroom");
            add("tooltip.maledict.witherlight_mushroom", "Gives off a faint light. Bone meal spreads it onto nearby empty ground.");
            add("book.maledict.realm.rite", "Notes from a Failed Rite");
            add("book.maledict.realm.rite.1",
                "The poles have been taken down. The stone beneath the base is still warm, but the last spirit gave no answer. We left the materials for another attempt tomorrow.");
            add("book.maledict.realm.rite.2",
                "Back again. The mark by the well remains, though roots have entered the stonework. Pale mushrooms grow beside the fallen branches. I took a few with me.");
            add("book.maledict.realm.dig", "Notes from an Abandoned Dig");
            add("book.maledict.realm.dig.1",
                "We followed the vein as before. The place we marked yielded the same dull, heavy fragments. The crate says gold. It is full of lead.");
            add("book.maledict.realm.dig.2",
                "The supports are splitting. We left our tools in the shallow pit and followed the river back to the well. Whoever comes after us can still take that road.");
            add("biome.maledict.blighted_wastes", "Blighted Wastes");
            add("biome.maledict.blighted_mangrove_swamp", "Blighted Mangrove Swamp");
            add("biome.maledict.blighted_swamp", "Blighted Swamp");
            add("biome.maledict.blighted_desert", "Blighted Desert");
            add("biome.maledict.blighted_salt_flats", "Blighted Salt Flats");
            addBlock(MaledictBlocks.BLIGHTED_SAND, "Blighted Sand");
            addBlock(MaledictBlocks.BLIGHTED_SANDSTONE, "Blighted Sandstone");
            addBlock(MaledictBlocks.CRACKED_BLIGHTED_SOIL, "Cracked Blighted Soil");
            addBlock(MaledictBlocks.PALE_SALT_CRUST, "Pale Salt Crust");
            addItem(MaledictItems.SALT, "Salt");
            add("biome.maledict.scarstone_peaks", "Scarstone Peaks");
            add("biome.maledict.scarstone_caverns", "Scarstone Caverns");
            addBlock(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE, "Tainted Malignant Lead Ore");
            addBlock(MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE, "Twisted Malignant Lead Ore");
            addItem(MaledictItems.MALIGNANT_LEAD_FRAGMENT, "Malignant Lead Fragment");
            addBlock(MaledictBlocks.LUMENFALL_BISMUTH_ORE, "Lumenfall Bismuth Ore");
            addBlock(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK, "Block of Lumenfall Bismuth");
            addItem(MaledictItems.LUMENFALL_BISMUTH_INGOT, "Lumenfall Bismuth Ingot");
            addItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC, "Refracted Lead–Bismuth Eutectic");
            add("message.maledict.well_unavailable", "There is no safe passage beyond. The well rejects you.");
            add("message.maledict.vicissitude_rite.warning", "The ritual has heard your call. What answers will not obey you.");
            add("message.maledict.vicissitude_rite.confirm", "Right-click again to embrace the consequences.");
            add("message.maledict.vicissitude_rite.occupied", "A being of the same kind is already nearby. The summoning ritual cannot begin.");
            add("message.maledict.vicissitude_rite.cramped", "The surrounding space is too confined to tear open a wound.");
            add("message.maledict.realm_no_respawn", "You cannot bind your return to this realm.");
            addItem(MaledictItems.HANGMAN_FOOL, "Hangman`s fool");
            addItem(MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS, "Eidolon of the High Priestess");
            add("entity.maledict.soul_echo", "Soul Echo");
            add("tooltip.maledict.hangman_fool.flavor.0", "\"strength\" is sacrificed for \"human wisdom\"");
            add("tooltip.maledict.hangman_fool.flavor.1", "Intelligence that mortals grasp is flawed, it cannot be said to be false");
            add("tooltip.maledict.hangman_fool.flavor.2", "Light sinks into the dark, seeking to redeem the radiance.");
            add("tooltip.maledict.hangman_fool.flavor.3", "");
            add("tooltip.maledict.hangman_fool.flavor.4", "");
            add("entity.maledict.hangman_trap", "Hangman's Trap Circle");
            add("entity.maledict.spirit_arrow", "Spirit Arrow");
            add("entity.maledict.vicissitude_spirit_bolt", "Vicissitude's Spirit Bolt");
            add("entity.maledict.vicissitude_scythe", "Vicissitude's Scythe");
            add("entity.maledict.vicissitude_light_orb", "Vicissitude's Light Orb");
            add("malum.effect.maledict.hangman_fool.trap", "Projectiles leave a trap on blocks, triggering their original hit effects on contact");
            add("malum.effect.maledict.hangman_fool.reflect", "Chance to reflect projectiles increases as health falls");
            add("malum.effect.maledict.hangman_fool.relay",
                "Shots cycle through your circles within 16 blocks, nearest first, aiming at the first entity or block within 64 blocks of your gaze without consuming circles");
            add("malum.effect.maledict.hangman_fool.restrictions", "Cannot raise shields or activate totems of undying");
            add("itemGroup.maledict", "Maledict");
            add("itemGroup.maledict.lightfall_remains", "Maledict | Lightfall Remnants");
            add("enchantment.maledict.ectoplasm", "Ectoplasm");
            add("enchantment.maledict.reminiscence", "Reminiscence");
            add("enchantment.maledict.aftertaste", "Aftertaste");
            add("enchantment.maledict.diplopia", "Diplopia");
            add("enchantment.maledict.ectoplasm.desc",
                "Each level increases arrow speed by 8%. Each shot consumes (level + 1) / 2 spirits from your inventory; "
                + "the enchantment has no effect without enough spirits.");
            add("enchantment.maledict.reminiscence.desc",
                "Arrows can pass through blocks once, up to a thickness of 2 + level blocks.");
            add("enchantment.maledict.aftertaste.desc",
                "When a scythe strikes, you taste the hunger and saturation that the target's drops would restore, scaled "
                + "by the damage dealt as a fraction of its maximum health. Levels 1 to 3 restore 50%, 60% and 70% of that "
                + "amount, respectively. Any food effects from those drops also apply.");
            add("enchantment.maledict.diplopia.desc",
                "Each level throws one additional phantom scythe alongside a Rebound throw. A phantom leaves from a "
                + "different angle and deals 50% of the original damage; it fades on the return trip and never returns "
                + "to your hand.");
            addItem(MaledictItems.INCURSUS_BLADE, "The Incursus Blade");
            addItem(MaledictItems.LOVER_AXE, "The Lover's AX");
            addItem(MaledictItems.MELTFALL_AXE, "Meltfall Axe");
            add("tooltip.maledict.meltfall_axe.flavor", "Smelting, falling, the beginning of the mysteries");
            add("tooltip.maledict.lover_axe.flavor", "Even death cannot part us");
            add("malum.gui.book.entry.void.maledict.lover_axe", "The Lover's AX");
            add("malum.gui.book.entry.void.maledict.lover_axe.description", "Even death cannot part us");
            add("malum.gui.book.entry.page.headline.void.maledict.lover_axe", "The Lover's AX");
            add("malum.gui.book.entry.page.text.void.maledict.lover_axe.1",
                "Infuse the Meltfall Axe again with Refracted Lead–Bismuth Eutectic and spirits. "
                + "Each effective melee hit cuts the target's maximum health by 2%. The wounds fade only on true death.");
            add("malum.gui.book.entry.maledict.meltfall_axe", "Meltfall Axe");
            add("malum.gui.book.entry.maledict.meltfall_axe.description", "Smelting, falling, the beginning of the mysteries");
            add("malum.gui.book.entry.page.headline.maledict.meltfall_axe", "Meltfall Axe");
            add("malum.gui.book.entry.page.text.maledict.meltfall_axe.1",
                "By giving the randomness of blight the form of Descent, I have created an extremely uncontrollable weapon.");
            add("malum.gui.book.entry.page.text.maledict.meltfall_axe.2",
                "Holding it greatly increases both the damage I deal and the damage I take.");
            add("tooltip.maledict.lover_axe.wound", "Each effective melee hit reduces the target's maximum health by 2%, cleared on true death.");
            add("tooltip.maledict.lover_axe.descent", "Gain 0.1 Descent per second in either hand; lose 0.1 per second when not held.");
            add("tooltip.maledict.lover_axe.charged", "Effective hits with at least 90% charge grant 2 additional Descent.");
            addItem(MaledictItems.REMEMBRANCE_BOW, "Remembrance Bow");
            add("entity.maledict.probe_spectral_arrow", "Spectral Arrow");
            add("entity.maledict.probe_arrow", "Arrow");
            addItem(MaledictItems.ELEGY_BOW, "Elegy Bow");
            add("malum.gui.book.entry.maledict.remembrance_bow", "Remembrance Bow");
            add("malum.gui.book.entry.maledict.remembrance_bow.description", "Longing Beyond Barriers");
            add("malum.gui.book.entry.page.headline.maledict.remembrance_bow", "Remembrance Bow");
            add("malum.gui.book.entry.page.text.maledict.remembrance_bow.1",
                "Gathering the magic of endermen into Astral Weave can give Soulwood wondrous properties.");
            add("malum.gui.book.entry.page.text.maledict.remembrance_bow.2",
                "A bow made from this wood takes half as long to draw as an ordinary bow. Its arrows fly faster and can "
                + "pass through blocks to a limited depth. Reversing the effect of enderman magic even lets these "
                + "arrows strike endermen themselves.");
            add("malum.gui.book.entry." + ELEGY_BOW_ENTRY, "Elegy Bow");
            add("malum.gui.book.entry." + ELEGY_BOW_ENTRY + ".description", "Remembrance Without Respite");
            add("malum.gui.book.entry.page.headline." + ELEGY_BOW_ENTRY, "Elegy Bow");
            add("malum.gui.book.entry.page.text." + ELEGY_BOW_ENTRY + ".1",
                "I cannot move on. I cannot move on. I cannot move on. I cannot move on. I cannot move on. I cannot move "
                + "on. I cannot move on.");
            add("malum.gui.book.entry.page.text." + ELEGY_BOW_ENTRY + ".2",
                "I cannot move on. I cannot move on. I cannot move on. I cannot move on. I poured my unceasing elegy "
                + "into the bow, allowing it to fire automatically at full draw.");
            add("malum.gui.book.entry." + TOTEMIC_RUNES_CONTINUED_ENTRY, "Totemic Runes: Continued");
            add("malum.gui.book.entry." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".description", "Repeated Until Disproven");
            add("malum.gui.book.entry.page.headline." + TOTEMIC_RUNES_CONTINUED_ENTRY, "Totemic Runes: Continued");
            add("malum.gui.book.entry.page.text." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".1",
                "After adjusting the pattern of the runic rite, I succeeded in inscribing other aura rites onto tablets.");
            add("malum.gui.book.entry.page.text." + TOTEMIC_RUNES_CONTINUED_ENTRY + ".2",
                "My earlier conclusion that only rites of the basic elements would work was not entirely correct. These "
                + "pulses are simpler, so their effects differ somewhat from those of the full rites.");
            add("malum.gui.book.entry." + RUNE_OF_SATIATION_ENTRY, "Rune of Satiation");
            add("malum.gui.book.entry." + RUNE_OF_SATIATION_ENTRY + ".description", "A Second Share of Fullness");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_SATIATION_ENTRY, "Rune of Satiation");
            add("malum.gui.book.entry.page.text." + RUNE_OF_SATIATION_ENTRY + ".1",
                "The Rune of Satiation is a weaker extension of the Rite of Healing. Without a sufficient field, it "
                + "instead refines the energy in food to restore health. Whenever nourishment restores health, the rune "
                + "restores an additional amount equal to what the food itself would provide.");
            add("malum.gui.book.entry." + RUNE_OF_DECAY_ENTRY, "Rune of Decay");
            add("malum.gui.book.entry." + RUNE_OF_DECAY_ENTRY + ".description", "Grinding Down the Flesh");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_DECAY_ENTRY, "Rune of Decay");
            add("malum.gui.book.entry.page.text." + RUNE_OF_DECAY_ENTRY + ".1",
                "The pulse of the Rite of Decay grows sluggish when inscribed on a tablet. It slowly wears away the flesh "
                + "of hostile creatures near the wearer, but cannot kill them.");
            add("malum.gui.book.entry." + RUNE_OF_THE_PACK_ENTRY, "Rune of the Pack");
            add("malum.gui.book.entry." + RUNE_OF_THE_PACK_ENTRY + ".description", "The Fangs That Follow");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_THE_PACK_ENTRY, "Rune of the Pack");
            add("malum.gui.book.entry.page.text." + RUNE_OF_THE_PACK_ENTRY + ".1",
                "The pulse of empowerment was once inscribed upon monsters. Now I have bent it back to recognize only my "
                + "own pack. Companions within sixteen blocks gain Resistance I, Strength I and Speed I.");
            add("malum.gui.book.entry." + RUNE_OF_RIPENING_ENTRY, "Rune of Ripening");
            add("malum.gui.book.entry." + RUNE_OF_RIPENING_ENTRY + ".description",
                "Little by Little");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_RIPENING_ENTRY, "Rune of Ripening");
            add("malum.gui.book.entry.page.text." + RUNE_OF_RIPENING_ENTRY + ".1",
                "I have turned the power of the Rite of Nourishment inward, strengthening my mind with what once nourished "
                + "living flesh. The Rune of Ripening provides a fairly steady increase of one quarter to the experience I "
                + "gain. Not much, but enough.");
            add("malum.gui.book.entry." + VOID_RUNEWORKING_ENTRY, "Voidish Runecraft: Addenda");
            add("malum.gui.book.entry." + VOID_RUNEWORKING_ENTRY + ".description",
                "Bending Pewter to My Will");
            add("malum.gui.book.entry.page.headline." + VOID_RUNEWORKING_ENTRY,
                "Voidish Runecraft: Addenda");
            add("malum.gui.book.entry.page.text." + VOID_RUNEWORKING_ENTRY + ".1",
                "My practice differs from that of this book's original author. I have long sought to bend Malignant "
                + "Pewter, an anti-magic metal, to magical use.");
            add("malum.gui.book.entry.page.text." + VOID_RUNEWORKING_ENTRY + ".2",
                "Building on Voidish Runecraft, I introduced variables to emphasize one aspect of the pewter while "
                + "suppressing the other. Working magic through pewter is neither practical nor safe, but it is what I want.");
            add("malum.gui.book.entry." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY, "Rune of Stagnant Evolution");
            add("malum.gui.book.entry." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY + ".description",
                "To Halt Evolution");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY,
                "Rune of Stagnant Evolution");
            add("malum.gui.book.entry.page.text." + RUNE_OF_STAGNANT_EVOLUTION_ENTRY + ".1",
                "Halting evolution is pewter's defining property. When paired with consciousness, it gains a measure of "
                + "direction, allowing it to halt evolution imposed from outside.");
            add("malum.gui.book.entry." + RUNE_OF_ROTTEN_BONE_ENTRY, "Rune of Rotten Bone");
            add("malum.gui.book.entry." + RUNE_OF_ROTTEN_BONE_ENTRY + ".description",
                "To Embrace Mortal Bone");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_ROTTEN_BONE_ENTRY,
                "Rune of Rotten Bone");
            add("malum.gui.book.entry.page.text." + RUNE_OF_ROTTEN_BONE_ENTRY + ".1",
                "One day\nshe will leave them and depart alone,\nweary of the songs of heaven's angels,\npreferring instead "
                + "to embrace the bones of mortals.");
            add("malum.gui.book.entry." + UMBRAL_EXPERIMENT_ENTRY, "The Umbral Spirit Experiment");
            add("malum.gui.book.entry." + UMBRAL_EXPERIMENT_ENTRY + ".description",
                "Seeking the Forbidden… Is There Any Point?");
            add("malum.gui.book.entry.page.headline." + UMBRAL_EXPERIMENT_ENTRY,
                "The Umbral Spirit Experiment");
            add("malum.gui.book.entry.page.text." + UMBRAL_EXPERIMENT_ENTRY + ".1",
                "Having gathered a great quantity of umbral spirits, I began experimenting freely with tablets already "
                + "proven to work. After a few wrong turns, I produced the following tablets.");
            add("malum.gui.book.entry." + RUNE_OF_MELANCHOLIA_ENTRY, "Rune of Melancholia");
            add("malum.gui.book.entry." + RUNE_OF_MELANCHOLIA_ENTRY + ".description", "Delirium's Fancy, After All");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_MELANCHOLIA_ENTRY, "Rune of Melancholia");
            add("malum.gui.book.entry.page.text." + RUNE_OF_MELANCHOLIA_ENTRY + ".1",
                "I am so sorrowful. I am so sorrowful. I am so sorrowful. I am so sorrowful.");
            add("malum.gui.book.entry." + RUNE_OF_BLISS_ENTRY, "Rune of Bliss");
            add("malum.gui.book.entry." + RUNE_OF_BLISS_ENTRY + ".description", "Untouched by Love or Sorrow");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_BLISS_ENTRY, "Rune of Bliss");
            add("malum.gui.book.entry.page.text." + RUNE_OF_BLISS_ENTRY + ".1",
                "But what is to be done?\nWhoever loves\nmust share the fate of the one he loves.\nThe eternal fall,\n"
                + "without love and so without sorrow,\nis the final nothingness.");
            add("malum.gui.book.entry." + RUNE_OF_THE_FALLEN_ENTRY, "Rune of the Fallen");
            add("malum.gui.book.entry." + RUNE_OF_THE_FALLEN_ENTRY + ".description", "Chosen, or Unchosen");
            add("malum.gui.book.entry.page.headline." + RUNE_OF_THE_FALLEN_ENTRY, "Rune of the Fallen");
            add("malum.gui.book.entry.page.text." + RUNE_OF_THE_FALLEN_ENTRY + ".1",
                "The gold of golds, the ultimate holy thing, falls into base and heavy lead. So-called malice is the "
                + "embodiment of that pain. I refined that malice and made this rune of it. It lays the malice upon "
                + "the other, so that every recovery of life decays into a pang of pain.");
            addBlock(MaledictBlocks.MNEMONIC_OBELISK, "Mnemonic Obelisk");
            addBlock(MaledictBlocks.SOULWOOD_OBELISK, "Soulwood Obelisk");
            addBlock(MaledictBlocks.MNEMONIC_OBELISK_COMPONENT, "Mnemonic Obelisk");
            addBlock(MaledictBlocks.SOULWOOD_OBELISK_COMPONENT, "Soulwood Obelisk");
            addCodexEntry("maledict.spirit_arrows", "Spirit Arrows", "Spirits for arrowheads",
                          "I tried replacing flint with spirits and made eight kinds of arrows. They can be fired from bows or crossbows, and expose the souls of creatures they strike.\nEach spirit retains its nature in the arrowhead. Choosing the right arrow can spare me a good deal of trouble.");
            addCodexEntry("maledict.sacred_spirit_arrow", "Sacred Spirit Arrow", "Driving back the dead",
                          "Sacred spirits reject those who persist beyond death. Arrow damage against undead creatures is increased by half.");
            addCodexEntry("maledict.wicked_spirit_arrow", "Wicked Spirit Arrow", "Preying on the living",
                          "Wicked spirits are better suited to harming the living. Arrow damage against creatures that are not undead is increased by half.");
            addCodexEntry("maledict.arcane_spirit_arrow", "Arcane Spirit Arrow", "Beyond the arrowhead",
                          "Arcane spirits carry magic into the wound. On hit, they deal 3 additional points of potent damage.");
            addCodexEntry("maledict.eldritch_spirit_arrow", "Eldritch Spirit Arrow", "An echo in the wound",
                          "Eldritch spirits make the arrow's damage echo. On hit, they deal additional potent damage equal to half the arrow's damage, excluding bonus damage from critical hits.");
            addCodexEntry("maledict.aerial_spirit_arrow", "Aerial Spirit Arrow", "Riding the wind",
                          "Aerial spirits lend the arrow swiftness. Its launch speed is increased by half, allowing it to fly farther and strike harder.");
            addCodexEntry("maledict.aqueous_spirit_arrow", "Aqueous Spirit Arrow", "Through the water",
                          "Aqueous spirits let the arrow travel through water without the added drag or the downward pull of gravity.");
            addCodexEntry("maledict.earthen_spirit_arrow", "Earthen Spirit Arrow", "A weightier arrowhead",
                          "Earthen spirits lend weight to the arrowhead. Base damage is increased by 1.5; the actual damage gained varies with the arrow's speed.");
            addCodexEntry("maledict.infernal_spirit_arrow", "Infernal Spirit Arrow", "Nowhere to hide",
                          "Infernal spirits set the arrow ablaze, allowing it to ignite its target. On hit, the target also glows for 10 seconds, leaving it nowhere to hide.");
            addItem(MaledictItems.SACRED_SPIRIT_ARROW, "Sacred Spirit Arrow");
            addItem(MaledictItems.WICKED_SPIRIT_ARROW, "Wicked Spirit Arrow");
            addItem(MaledictItems.ARCANE_SPIRIT_ARROW, "Arcane Spirit Arrow");
            addItem(MaledictItems.ELDRITCH_SPIRIT_ARROW, "Eldritch Spirit Arrow");
            addItem(MaledictItems.AERIAL_SPIRIT_ARROW, "Aerial Spirit Arrow");
            addItem(MaledictItems.AQUEOUS_SPIRIT_ARROW, "Aqueous Spirit Arrow");
            addItem(MaledictItems.EARTHEN_SPIRIT_ARROW, "Earthen Spirit Arrow");
            addItem(MaledictItems.INFERNAL_SPIRIT_ARROW, "Infernal Spirit Arrow");
            add("attribute.name.maledict.powder_snow_damage", "Freezing Damage");
            add("attribute.name.maledict.transcend_omen", "Transcend Omen");
            add("attribute.name.maledict.transcend_omen.desc",
                "Cancels Malignant Conversion, then uses the remainder to trade defensive attributes such as armor "
                + "for percentage increases to magical attributes through its conversion recipes, multiplying "
                + "their existing totals. Only magical attributes already "
                + "different from their default values participate. "
                + "Active routes share the gains, while shared defenses are consumed only once.");
            add("attribute.name.maledict.descent", "Descent");
            add("attribute.name.maledict.descent.desc",
                "Increases damage dealt and taken, with the multiplier increasing as the sum of both entities' Descent rises");
            add("entity.maledict.first_vicissitude", "Vicissitude(WIP)");
            addItem(MaledictItems.AGE_OF_ENLIGHTENMENT, "Age of Enlightenment");
            addItem(MaledictItems.LUNAR_MIDHEAVEN, "Lunar Midheaven");
            addItem(MaledictItems.BLEEDING_EYE, "Bleeding Eye");
            add("tooltip.maledict.bleeding_eye", "Bright red");
            addItem(MaledictItems.CURIO_RETURN_TOKEN, "Custody Token");
            addItem(MaledictItems.FIRST_VICISSITUDE_PHASE_ONE_SPAWN_EGG, "Vicissitude Spawn Egg (Phase One)");
            add("entity.maledict.ossiferous", "The Ossiferous");
            add("entity.maledict.congregate", "The Congregate");
            add("entity.maledict.congregate_fragment", "Congregate Bud");
            addItem(MaledictItems.HOLLOW_SCEPTER, "Hollow Scepter");
            addItem(MaledictItems.VESTIGE_OF_MEANING, "Vestige of Meaning");
            add("advancements.maledict.station_notes.title", "A Light Left Below");
            add("advancements.maledict.station_notes.description", "Obtain Well Station Notes");
            add("advancements.maledict.rite_notes.title", "No Answer");
            add("advancements.maledict.rite_notes.description", "Obtain Notes from a Failed Rite");
            add("advancements.maledict.dig_notes.title", "A Notch in the Beam");
            add("advancements.maledict.dig_notes.description", "Obtain Notes from an Abandoned Dig");
            add("entity.maledict.hollow_crowned", "The Hollow-Crowned");
            add("sounds.maledict.entity.hollow_crowned.roar", "The Hollow-Crowned roars");
            add("sounds.maledict.entity.hollow_crowned.sweep", "The Hollow-Crowned sweeps");
            add("sounds.maledict.entity.hollow_crowned.resonate", "The Hollow-Crowned resonates");
            add("sounds.maledict.entity.hollow_crowned.hurt", "The Hollow-Crowned hurts");
            add("sounds.maledict.entity.hollow_crowned.death", "The Hollow-Crowned dies");
            add("entity.maledict.ruin_keeper", "Ruin Keeper");
            add("entity.maledict.voiceless_priest", "Voiceless Priest");
            add("entity.maledict.witless_smith", "Witless Smith");
            add("entity.maledict.mindless_remnant", "Mindless Remnant");
            add("sounds.maledict.entity.ruin_keeper.guard", "Ruin Keeper blocks");
            add("sounds.maledict.entity.ruin_keeper.bash", "Ruin Keeper bashes");
            add("sounds.maledict.entity.voiceless_priest.bell", "Voiceless Priest tolls a bell");
            add("sounds.maledict.entity.witless_smith.ambient", "Witless Smith creaks");
            add("sounds.maledict.entity.mindless_remnant.ambient", "Mindless Remnant creaks");
            add("sounds.maledict.entity.ruin_keeper.hurt", "Ruin Keeper hurts");
            add("sounds.maledict.entity.voiceless_priest.hurt", "Voiceless Priest hurts");
            add("sounds.maledict.entity.witless_smith.hurt", "Witless Smith hurts");
            add("sounds.maledict.entity.mindless_remnant.hurt", "Mindless Remnant hurts");
            add("sounds.maledict.entity.ruin_keeper.death", "Ruin Keeper dies");
            add("sounds.maledict.entity.voiceless_priest.death", "Voiceless Priest dies");
            add("sounds.maledict.entity.witless_smith.death", "Witless Smith dies");
            add("sounds.maledict.entity.mindless_remnant.death", "Mindless Remnant dies");
            add("entity.maledict.carnal", "The Carnal");
            add("entity.maledict.insatiate", "The Insatiate");
            add("sounds.maledict.entity.congregate.ambient", "Congregate rasps");
            add("sounds.maledict.entity.carnal.ambient", "Carnal rasps");
            add("sounds.maledict.entity.congregate.hurt", "Congregate hurts");
            add("sounds.maledict.entity.carnal.hurt", "Carnal hurts");
            add("sounds.maledict.entity.congregate.death", "Congregate dies");
            add("sounds.maledict.entity.carnal.death", "Carnal dies");
            add("entity.maledict.manylimb", "The Manylimb");
            add("entity.maledict.ossiferous.frost", "Frost Ossiferous");
            add("entity.maledict.ossiferous.grit", "Grit Ossiferous");
            add("entity.maledict.ossiferous.salt", "Salt Ossiferous");
            add("entity.maledict.ossiferous.marsh", "Marsh Ossiferous");
            add("entity.maledict.bone_arrow", "Bone Arrow");
            add("entity.maledict.bone_spike", "Bone Spike");
            addItem(MaledictItems.BONE_ARROW, "Bone Arrow");
            addItem(MaledictItems.BONE_SPIKE, "Bone Spike");
            addBlock(MaledictBlocks.AMALGAM, "Amalgam");
            add("block.maledict.amalgam.gold", "Gold Amalgam");
            add("block.maledict.amalgam.copper", "Copper Amalgam");
            add("block.maledict.amalgam.netherite", "Netherite Amalgam");
            add("block.maledict.amalgam.lumenfall_bismuth", "Lumenfall Bismuth Amalgam");
            add("block.maledict.amalgam.tin", "Tin Amalgam");
            add("block.maledict.amalgam.lead", "Lead Amalgam");
            add("block.maledict.amalgam.silver", "Silver Amalgam");
            add("block.maledict.amalgam.zinc", "Zinc Amalgam");
            add("block.maledict.amalgam.steel", "Steel Amalgam");
            add("block.maledict.amalgam.aluminum", "Aluminum Amalgam");
            addBlock(MaledictBlocks.MERCURIAL_REMNANT, "Mercurial Remnant");
            addItem(MaledictItems.MERCURIAL_REMNANT_BUCKET, "Bucket of Mercurial Remnant");
            add("tooltip.maledict.mercurial_remnant.1", "Mercury was once change itself.");
            add("tooltip.maledict.mercurial_remnant.2", "Now it cannot even flow.");
            add("biome.maledict.blighted_snowfields", "Blighted Snowfields");
            addItem(MaledictItems.ASHEN_SULFUR, "Ashen Sulfur");
            addBlock(MaledictBlocks.VENTSTONE, "Ventstone");
            addBlock(MaledictBlocks.SULFUROUS_SEDIMENT, "Sulfurous Sediment");
            addBlock(MaledictBlocks.ASHEN_SULFUR_CLUSTER, "Ashen Sulfur Cluster");
            addBlock(MaledictBlocks.BLIGHTED_SNOW, "Blighted Snow");
            addBlock(MaledictBlocks.BLIGHTED_ICE, "Blighted Ice");
            add("malum.gui.book.entry.void.maledict.ashen_sulfur", "Ashen Sulfur");
            add("malum.gui.book.entry.void.maledict.ashen_sulfur.description", "The Will to Burn Is Dead");
            add("malum.gui.book.entry.page.headline.void.maledict.ashen_sulfur", "Ashen Sulfur");
            add("malum.gui.book.entry.page.text.void.maledict.ashen_sulfur.1", "Sulfur is the fire hidden in matter, the will within all things that urges them to change.");
            add("malum.gui.book.entry.page.text.void.maledict.ashen_sulfur.2", "Deep beneath the Blighted Realm, pale yellow crystals still cling to the rims of silent vents. "
            + "Yet the sulfur here has long since lost the power to burn. Even cast into a roaring fire, it gives off no flame of its own. "
            + "These are no ashes left by fire. This is what can never burn again.");
            add("entity.maledict.proliferant", "The Proliferant");
            addItem(MaledictItems.HYLIC_MARROW, "Hylic Marrow");
            add("entity.maledict.raven", "The Raven");
            add("entity.maledict.raven_feather", "Raven Feather");
            addItem(MaledictItems.RAVEN_SPAWN_EGG, "The Raven Spawn Egg");
            addItem(MaledictItems.RAVEN_FEATHER, "Raven Feather");
            addItem(MaledictItems.FIRST_VICISSITUDE_PHASE_TWO_SPAWN_EGG, "Vicissitude Spawn Egg (Phase Two)");
            addItem(MaledictItems.RUNE_OF_SATIATION, "Rune of Satiation");
            addItem(MaledictItems.RUNE_OF_DECAY, "Rune of Decay");
            addItem(MaledictItems.RUNE_OF_THE_PACK, "Rune of the Pack");
            addItem(MaledictItems.RUNE_OF_RIPENING, "Rune of Ripening");
            addItem(MaledictItems.RUNE_OF_STAGNANT_EVOLUTION, "Rune of Stagnant Evolution");
            addItem(MaledictItems.RUNE_OF_ROTTEN_BONE, "Rune of Rotten Bone");
            addItem(MaledictItems.RUNE_OF_MELANCHOLIA, "Rune of Melancholia");
            addItem(MaledictItems.RUNE_OF_BLISS, "Rune of Bliss");
            addItem(MaledictItems.RUNE_OF_THE_FALLEN, "Rune of the Fallen");
            addItem(MaledictItems.EMPEROR_IN_THE_EGGSHELL, "The Emperor within the Eggshell");
            addItem(MaledictItems.STARWATER_REFLECTION, "Starwater Reflection");
            add("malum.effect.maledict.starwater_reflection.deflection", "While worn, your first projectile veers off course at launch.");
            add("malum.effect.maledict.starwater_reflection.tracking", "Your second projectile usually homes in on hostile mobs ahead, then the cycle repeats.");
            add("tooltip.maledict.starwater_reflection.synergy", "Synergy: %s");
            add("tooltip.maledict.starwater_reflection.acceleration", "Your second projectile launches at 1.25× speed, then the cycle repeats.");
            add("malum.effect.maledict.emperor_in_the_eggshell.window",
                "Gain %s ticks of special invulnerability after being hit");
            add("malum.effect.maledict.emperor_in_the_eggshell.guard",
                "Damage taken per hit cannot exceed %s%% of max health");
            add("effect.maledict.age_of_enlightenment", "Age of Enlightenment");
            add("effect.maledict.age_of_darkness", "Age of Darkness");
            add("effect.maledict.age_of_enlightenment.description",
                "People mistake ignorance and darkness for the sacred. Your melee attacks deal double "
                + "damage; each level also grants 3 additional Spell Charges.");
            add("effect.maledict.age_of_darkness.description",
                "O dark age that lets barbarism burn civilization: each level reduces magic resistance, Soul Ward "
                + "capacity and Soul Ward integrity by 20%.");
            add("effect.maledict.blessing_of_life", "Blessing of Life");
            add("effect.maledict.blessing_of_life.description",
                "The prayers of the living flow through your veins with nourishment: natural health regeneration restores "
                + "an additional share.");
            add("effect.maledict.decay", "Breath of Decay");
            add("effect.maledict.decay.description",
                "Hostile creatures near the wearer lose half a heart every two seconds. This damage is never fatal.");
            add("effect.maledict.thinning", "Edict of Thinning");
            add("effect.maledict.thinning.description",
                "When more than eight hostile creatures of the same type surround the wearer, those on the outskirts take "
                + "1.5 damage every two seconds.");
            add("effect.maledict.ripening", "Boon of Ripening");
            add("effect.maledict.ripening.description",
                "The wearer gains an extra quarter of all experience earned.");
            add("effect.maledict.sacrifice", "Sacrifice");
            add("advancements.maledict.wisdom_sacrifice.title", "Wisdom's Sacrifice");
            add("advancements.maledict.wisdom_sacrifice.description",
                "Survive nine days and nights of sacrifice to gain a sage's wisdom.");
            add("effect.maledict.sacrifice.description",
                "Sages gave their lives in sacrifice, and thereby gained wisdom. Yet not every sacrifice "
                + "brings wisdom: only by imitating the rites of the sages might one gain a sage's wisdom.");
            add("effect.maledict.fallen", "Fallen");
            add("effect.maledict.fallen.description",
                "Healing decays into wounds.");
            add("curios.identifier.delusion", "Vision");
            add("curios.modifiers.delusion", "When equipped in a vision slot:");
            add("malum.effect.maledict.age_of_enlightenment.cooldown",
                "Cooldowns recover twice as fast while worn");
            add("malum.effect.maledict.age_of_enlightenment.spirit_void",
                "Attacking targets at half health triggers spirit-harvesting effects");
            add("malum.effect.maledict.age_of_enlightenment.enlightenment",
                "Slaying an enemy grants Age of Enlightenment, or extends its duration if already active");
            add("malum.effect.maledict.blessing_of_life",
                "Natural health regeneration restores an additional equal amount.");
            add("malum.effect.maledict.decay",
                "Nearby hostile creatures lose half a heart every two seconds. This damage is never fatal.");
            add("malum.effect.maledict.ripening",
                "Gain a quarter more experience.");
            add("malum.effect.maledict.pack_boon",
                "Your companions within sixteen blocks gain Resistance I, Strength I and Speed I.");
            add("malum.effect.maledict.rotten_bone",
                "If your maximum health is greater than 1, escape death at the cost of 25% of your maximum health.");
            add("malum.effect.maledict.melancholia",
                "You gradually become resistant to repeated damage of the same kind. Healing and harm alike leave you "
                + "numb.");
            add("malum.effect.maledict.bliss.damage",
                "Increases the damage dealt to and taken from those whose proportion of health differs from yours.");
            add("malum.effect.maledict.bliss.forced_hit",
                "Forces both sides' attacks to be able to land.");
            add("malum.effect.maledict.fallen",
                "Makes the target's healing decay into wounds.");
            add("tooltip.maledict.age_of_enlightenment.hold_shift", "Hold Shift to ask a question better left unasked");
            add("tooltip.maledict.age_of_enlightenment.shift",
                "Did an age of darkness ever exist?");
            add("tooltip.maledict.age_of_enlightenment.shift.enlightened",
                "O infinite, boundless, ever-turning Age of Enlightenment");
            add("tooltip.maledict.curio_return_token",
                "Right-click to reclaim confiscated curios that are still in custody. "
                + "The token only disappears once everything has been handed back.");
            add("message.maledict.first_vicissitude.curio_return_pending",
                "%s curio(s) are still in custody: free up inventory or curio slots and they "
                + "will be returned automatically");
            add("message.maledict.first_vicissitude.curio_return_complete",
                "Every confiscated curio has been returned");
            add("message.maledict.first_vicissitude.adaptation",
                "Rigid convention, blind adherence to the old ways: Vicissitude regards them as filth.");
            add("message.maledict.first_vicissitude.attack",
                "Fate always drives people to the edge of a cliff, like an unwelcome guest calling.");
            add("message.maledict.first_vicissitude.phase_two",
                "Vicissitude is the fate even sages meet while walking the righteous path.");
            add("sounds.maledict.entity.raven.ambient", "Raven calls");
            add("sounds.maledict.entity.raven.hurt", "Raven hurts");
            add("sounds.maledict.entity.raven.death", "Raven dies");
            add("sounds.maledict.entity.raven.step", "Raven steps");
            add("sounds.maledict.entity.raven.fly", "Raven flaps");
            add("sounds.maledict.music.vicissitude.phase_one",
                "Vicissitude: An Unwelcome Guest");
            add("sounds.maledict.music.vicissitude.phase_two",
                "Vicissitude: What Cannot Be Helped");
            add("sounds.maledict.item.incursus_blade.throw", "Incursus Blade: Keening, Whirling Away");
            add("sounds.maledict.item.incursus_blade.recall", "Incursus Blade: Rending Wind and Silk, Ringing Gold and Jade");
            add("sounds.maledict.item.incursus_blade.ascension", "Incursus Blade: Wings Beat");
            add("sounds.maledict.item.incursus_blade.slash", "Incursus Blade: Erosion");
            add("sounds.maledict.item.incursus_blade.crit", "Incursus Blade: Ecstatic Roar");
            add("tooltip.maledict.incursus_blade.description",
                "A sinister scythe that grows by devouring spirits and sweeps its blade around the wielder.");
            add("tooltip.maledict.incursus_blade.unlock_hint",
                "When spirit power reaches the sacred number, a more intrinsic power is unlocked.");
            add("tooltip.maledict.incursus_blade.hold_shift", "Hold Shift for spirit details");
            add("tooltip.maledict.incursus_blade.infusion", "Right-click spirits or a Soulwoven Pouch with the blade, or right-click the blade with either.");
            add("tooltip.maledict.incursus_blade.infuse_jar", "Right-click a spirit jar with the blade in your inventory or in the world.");
            add("tooltip.maledict.incursus_blade.infuse_matching", "In your inventory, Ctrl + right-click a spirit with the blade to consume all loose spirits of that type.");
            add("tooltip.maledict.incursus_blade.cost_out_of_range", "Out of range");
            add("message.maledict.incursus_blade.infused_single", "Consumed %1$s %2$s. Gained %3$s levels.");
            add("message.maledict.incursus_blade.infused_many", "Consumed %1$s spirits. Gained %2$s levels in total.");
            add("tooltip.maledict.incursus_blade.spirit.earthen", "Earthen %s (%s/%s): Attack damage");
            add("tooltip.maledict.incursus_blade.spirit.aqueous", "Aqueous %s (%s/%s): Freezing damage");
            add("tooltip.maledict.incursus_blade.spirit.arcane", "Arcane %s (%s/%s): Magic damage");
            add("tooltip.maledict.incursus_blade.spirit.aerial",
                "Aerial %s%% (%s/%s): Remove random harmful effects and gain random beneficial effects");
            add("tooltip.maledict.incursus_blade.spirit.sacred",
                "Sacred %s%% (%s/%s): Shorten enemies' beneficial effects; extend or inflict harmful effects");
            add("tooltip.maledict.incursus_blade.spirit.infernal", "Infernal %s (%s/%s): Looting +%s");
            add("tooltip.maledict.incursus_blade.spirit.eldritch",
                "Eldritch %s%% (%s/%s): Convert a portion of damage into absorption up to a cap, and immediately restore "
                + "Soul Ward");
            add("tooltip.maledict.incursus_blade.spirit.wicked", "Wicked %s%% (%s/%s): Critical damage");
            add("malum.gui.book.entry.void.maledict.incursus_blade", "The Incursus Blade");
            add("malum.gui.book.entry.void.maledict.incursus_blade.description", "A hunger without end");
            add("malum.gui.book.entry.page.headline.void.maledict.incursus_blade", "The Incursus Blade");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.1",
                "Perhaps falling into the well shattered my fear of the forbidden. "
                + "Malignant Pewter's hunger for the erosion of knowledge forged the Edge of Deliverance.");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.2",
                "Could that rejection be transformed into an overt magical property? My earlier research reminded me "
                + "that, if I could construct a dynamically stable environment, the pulses of the eight spirits "
                + "might provoke the pulse of a ninth arcane energy to reveal itself.");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.3",
                "At last I obtained this weapon. The will within the Edge of Deliverance was utterly devoured by the "
                + "void. This emptiness hungers to consume everything, while the eight spirits submit entirely to its "
                + "control; even their pulses are distorted, manifesting unexpected abilities.");
            add("malum.gui.book.entry.page.text.void.maledict.incursus_blade.4",
                "As more spirits are offered, the weapon becomes ever more inscrutable. I have named it the Incursus "
                + "Blade, and hope this void can be sated by the pulses.");
            add("malum.gui.book.entry." + OBELISKS_ENTRY, "Esoteric Obelisks");
            add("malum.gui.book.entry." + OBELISKS_ENTRY + ".description", "Rejection and remembrance");
            add("malum.gui.book.entry.page.headline." + SOULWOOD_OBELISK_PAGE, "Soulwood Obelisk");
            add("malum.gui.book.entry.page.text." + SOULWOOD_OBELISK_PAGE + ".1",
                "By exploiting malignant metal's rejection of magic, I can focus the power of Hallowed Gold more "
                + "intensely, yielding an acceleration of one half.");
            add("malum.gui.book.entry.page.headline." + MNEMONIC_OBELISK_PAGE, "Mnemonic Obelisk");
            add("malum.gui.book.entry.page.text." + MNEMONIC_OBELISK_PAGE + ".1",
                "Brilliance has already proven its worth. Adding more of the power condensed in Mnemonic Fragments "
                + "makes their enchanting power shine brighter still, reaching the astonishing strength of ten "
                + "bookshelves.");
            add("malum.gui.rite." + VICISSITUDE_RITE_ID, "Rite of Vicissitude");
            add("malum.gui.rite.corrupted_" + VICISSITUDE_RITE_ID, "Rite of Vicissitude");
            add("malum.gui.rite." + GREATER_RITE_ID, "Greater Rite of Vicissitude");
            add("malum.gui.rite.corrupted_" + GREATER_RITE_ID, "Greater Rite of Vicissitude");
            add("malum.gui.rite." + ELDRITCH_RITE_ID, "Eldritch Rite of Vicissitude(WIP!)");
            add("malum.gui.rite.corrupted_" + ELDRITCH_RITE_ID, "Eldritch Rite of Vicissitude");
            add("malum.gui.rite." + GREATER_ELDRITCH_RITE_ID, "Greater Eldritch Rite of Vicissitude");
            add("malum.gui.rite.corrupted_" + GREATER_ELDRITCH_RITE_ID, "Greater Eldritch Rite of Vicissitude");
            add("malum.gui.book.entry." + RITE_ENTRY, "Rite of Vicissitude");
            add("malum.gui.book.entry." + RITE_ENTRY + ".description", "Calling what cannot be recalled");
            add("malum.gui.book.entry.page.headline." + RITE_ENTRY, "Rite of Vicissitude");
            add("malum.gui.book.entry.page.text." + RITE_ENTRY + ".1",
                "Vicissitude is not a being I can create; it is only a shadow that enters through the wound. "
                + "By laws I do not know, three arcane spirits pry open a crack and four pry it wider - and "
                + "what comes through that door is fate's own unwelcome guest.");
            add("malum.gui.book.entry.page.text." + RITE_ENTRY + ".2",
                "Using eldritch spirits extends the reach of the Rite of Vicissitude. A more complete shadow falls upon "
                + "this place, though a shadow can hardly be called complete. Two eldritch spirits summon a more complete "
                + "aspect still.");
            add("malum.gui.rite.corrupted_" + SACRIFICE_RITE_ID, "Rite of Sacrifice");
            add("malum.gui.book.entry.page.text.corrupt_" + SACRIFICE_RITE_ID + ".hover",
                "Survive the sacrifice to gain an additional rune slot and a vision slot.");
            add("malum.gui.book.entry." + SACRIFICE_RITE_ENTRY, "Rite of Sacrifice");
            add("malum.gui.book.entry." + SACRIFICE_RITE_ENTRY + ".description", "The Price of Wisdom");
            add("malum.gui.book.entry.page.text." + SACRIFICE_RITE_PAGE,
                "Where does wisdom come from? Could I truly gain a sage's wisdom by wounding myself with Tyrving in a "
                + "deliberate rite, as I so foolishly hope?");
            add("malum.gui.book.entry.page.text." + SACRIFICE_RITE_PAGE + ".2",
                "Through nine days and nine nights of torment I did see something, and came to know something "
                + "as well. My body has gained another place where runes may be carved, and my eyes have "
                + "become a doorway. Through this sacrificial vision, I can see the world more clearly.");
            add("malum.gui.book.entry." + BLEEDING_EYE_ENTRY, "Bleeding Eye");
            add("malum.gui.book.entry." + BLEEDING_EYE_ENTRY + ".description", "The left of Door");
            add("malum.gui.book.entry.page.headline." + BLEEDING_EYE_ENTRY, "Bleeding Eye");
            add("malum.gui.book.entry.page.text." + BLEEDING_EYE_ENTRY + ".1",
                "Tyrving cleanly cut out one of my eyes. It was the sacrifice I had expected.");
            add("malum.gui.book.entry.page.text." + BLEEDING_EYE_ENTRY + ".2",
                "The eye that remained was consecrated by it,\nand still bleeds without end.\n"
                + "Everything is stained crimson. But it was worth it.");
            add("malum.gui.book.entry.page.headline." + HANGMAN_FOOL_PAGE, "Hangman`s fool");
            add("malum.gui.book.entry.page.text." + HANGMAN_FOOL_PAGE + ".1",
                "Ascend to the highest heavens,\ndescend into the deepest abyss.\n"
                + "Hang thyself inverted,\nand plunge into the bottomless well.");
            add("malum.gui.book.entry.page.text." + HANGMAN_FOOL_PAGE + ".2",
                "Let gnosis traverse the sevenfold stair,\nthat it may reflect the purest truth.\n"
                + "My Great Work is nigh upon completion.");
            add("malum.gui.book.entry.page.headline." + HIGH_PRIESTESS_PAGE, "Eidolon of the High Priestess");
            add("malum.gui.book.entry.page.text." + HIGH_PRIESTESS_PAGE + ".1",
                "Beyond the veil, yearning for the path to transcendence.");
        }
        for (String rite : java.util.List.of(VICISSITUDE_RITE_ID, GREATER_RITE_ID, ELDRITCH_RITE_ID, GREATER_ELDRITCH_RITE_ID)) {
            String effect = "zh_cn".equals(locale) ? "召唤无常。" : "Summons Vicissitude.";
            add("malum.gui.rite." + rite + ".effect", effect);
            add("malum.gui.rite.corrupted_" + rite + ".effect", effect);
        }
    }

    private void addCodexEntry(String identifier, String title, String description, String text) {
        add("malum.gui.book.entry." + identifier, title);
        add("malum.gui.book.entry." + identifier + ".description", description);
        add("malum.gui.book.entry.page.headline." + identifier, title);
        add("malum.gui.book.entry.page.text." + identifier + ".1", text);
    }

    /**
     * 亚大伯斯之石像那一组：实体名、两件物品、两颗刷怪蛋、怒吼字幕与沉睡蛋的提示。
     */
    private void addSoulbindingTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addItem(MaledictItems.SOULBINDING_SCROLL, chinese ? "拘魂卷轴" : "Soulbinding Scroll");
        addItem(MaledictItems.SOULBINDING_SEAL, chinese ? "拘魂封印" : "Soulbinding Seal");
        add("tooltip.maledict.soulbinding.armed", chinese ? "[待拘魂]" : "[Awaiting Binding]");
        add("tooltip.maledict.soulbinding.vacant", chinese ? "精魂封印：空缺" : "Soul Seal: Vacant");
        add("tooltip.maledict.soulbinding.next_kill",
            chinese ? "下一次有效击杀将决定封印对象" : "The next valid kill will decide the bound spirit");
        add("tooltip.maledict.soulbinding.bound", chinese ? "[已封印]" : "[Bound]");
        add("tooltip.maledict.soulbinding.spirit", chinese ? "精魂封印：%s" : "Soul Seal: %s");
        add("tooltip.maledict.soulbinding.unknown", chinese ? "未知精魂" : "Unknown Spirit");

        add("message.maledict.soulbinding.already_known",
            chinese ? "你已经懂得了拘魂仪式。" : "You already know the Rite of Soulbinding.");
        add("message.maledict.soulbinding.learned",
            chinese ? "你已习得拘魂仪式。" : "You have learned the Rite of Soulbinding.");
        add("message.maledict.soulbinding.no_advancement",
            chinese ? "你尚未习得拘魂仪式。" : "You have not learned the Rite of Soulbinding.");
        add("message.maledict.soulbinding.invalid_tool",
            chinese ? "主手必须持有一件可封印的工具。" : "Your main hand must hold a bindable tool.");
        add("message.maledict.soulbinding.already_armed",
            chinese ? "这件工具已经可以封印精魂或已封印精魂。"
                    : "This tool is already awaiting a spirit or already holds one.");
        add("message.maledict.soulbinding.no_seal",
            chinese ? "副手需要一枚拘魂封印。" : "A Soulbinding Seal is required in your offhand.");
        add("message.maledict.soulbinding.not_armed",
            chinese ? "主手的工具没有可解除的拘魂。" : "The main-hand tool has no binding to release.");
        add("message.maledict.soulbinding.cannot_use",
            chinese ? "此处无法启动拘魂仪式。" : "The Rite of Soulbinding cannot be started here.");

        add("malum.gui.rite.maledict_soulbinding_rite", chinese ? "拘魂仪式" : "Rite of Soulbinding");
        add("malum.gui.rite.corrupted_maledict_soulbinding_rite", chinese ? "拘魂仪式" : "Rite of Soulbinding");
        add("malum.gui.book.entry.page.text.maledict_soulbinding_rite.hover",
            chinese ? "副手持一枚拘魂封印，主手工具持有已经封印的工具，解除工具的精魂封印。"
                    : "Releases a tool's bound spirit on Runewood.");
        add("malum.gui.book.entry.page.text.corrupt_maledict_soulbinding_rite.hover",
            chinese ? "副手持一枚拘魂封印，主手工具持有合适的工具，使工具在下一次击杀时能够封印生物的精魂。"
                    : "On Soulwood, spends a Soulbinding Seal to ready the main-hand tool for its next kill.");

        add("malum.gui.book.entry.void.maledict.soulbinding_rite",
            chinese ? "拘魂仪式" : "The Rite of Soulbinding");
        add("malum.gui.book.entry.void.maledict.soulbinding_rite.description",
            chinese ? "一缕精魂，封于器物" : "One spirit, sealed in a vessel");
        add("malum.gui.book.entry.page.headline.void.maledict.soulbinding_rite",
            chinese ? "拘魂之术" : "The Binding of Souls");
        add("malum.gui.book.entry.page.text.void.maledict.soulbinding_rite.1",
            chinese
            ? "我在污秽石砌成的遗迹里拾得 这张卷轴，上面记着腐枯界居 民独有的技艺。这与沉辉铋是 "
              + "同样的恶行：封住他者的光， 据为己有。这样的技艺，未免 太过邪恶。所以我不会把它记 "
              + "载在这里。"
            : "I found this scroll in ruins of tainted stone. It records a craft known only to the people of the "
              + "Blighted Realm. It is the same transgression as Lumenfall Bismuth: sealing away another's light "
              + "and claiming it as one's own. Such a rite is far too wicked. So I will not record it here.");
        add("malum.gui.book.entry.page.text.corrupt_maledict_soulbinding_rite",
            chinese
            ? "施行这种腐枯秘仪极其简单： 副手拿着精魂封印，主手拿着 "
              + "工具，就这么一拍。工具就做 好了吸收灵魂的准备。"
            : "The blighted rite is simple. Hold a Soulbinding Seal in your off hand and a tool in your main "
              + "hand, then tap the totem. The tool is now ready to take in a soul.");
        add("malum.gui.book.entry.page.text.maledict_soulbinding_rite",
            chinese
            ? "我改良了一下，同样的仪式， 也能用来释放灵魂。"
            : "With a small change, I found the same rite could also release the soul.");
    }

    private void addDemiurgeTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        add("entity.maledict.demiurge_statue", chinese ? "亚大伯斯之石像" : "Yaldabaoth Statue");
        add("item.maledict.blighted_star", chinese ? "腐枯之星" : "Blighted Star");
        add("item.maledict.light_fragment", chinese ? "光的残片" : "Fragment of Light");
        add("item.maledict.demiurge_statue_spawn_egg",
            chinese ? "亚大伯斯之石像刷怪蛋（未激活）" : "Yaldabaoth Statue Spawn Egg (Dormant)");
        add("item.maledict.demiurge_statue_awakened_spawn_egg",
            chinese ? "亚大伯斯之石像刷怪蛋（激活）" : "Yaldabaoth Statue Spawn Egg (Awakened)");
        add("sounds.maledict.entity.demiurge.awakening_roar",
            chinese ? "亚大伯斯之石像怒吼" : "Yaldabaoth Statue roars");
        add("tooltip.maledict.demiurge_statue_spawn_egg",
            chinese ? "落地时是沉睡的雕像；手持腐枯之星右键将其唤醒。"
                    : "Spawns the statue dormant; right-click it with a Blighted Star to awaken it.");
    }


    /**
     * 腐枯凋灵那一组：三个方块、两枚刷怪蛋、三个实体名与法典词条。
     * <p>腐枯之星与光的残片的键已经在 {@link #addDemiurgeTranslations()} 里加过；{@code add}
     * 遇到重复键会抛异常，所以这里不重复。
     */
    /**
     * 扬弃逐光护甲：四件物品名、套装 tooltip 与法典五页。
     * <p>1.20.1 这个方法里还有两条 {@code death.attack.lightward_transfer} 死亡信息，那是武器顶补
     * （第 7 组裂隙/神侵恶刃那条线）的键，等那组落地时一起补。
     */
    private void addAufhebenLightwardTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET, chinese ? "扬弃逐光头盔" : "Aufheben Lightward Helmet");
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE,
                chinese ? "扬弃逐光胸甲" : "Aufheben Lightward Chestplate");
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS,
                chinese ? "扬弃逐光护腿" : "Aufheben Lightward Leggings");
        addItem(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS, chinese ? "扬弃逐光靴子" : "Aufheben Lightward Boots");
        add("tooltip.maledict.aufheben_lightward.set",
            chinese ? "套装效果（%s/6）" : "Set effect (%s/6)");
        add("tooltip.maledict.aufheben_lightward.composition",
            chinese ? "扬弃逐光套装组成：" : "Aufheben Lightward set:");
        add("tooltip.maledict.aufheben_lightward.composition.armor",
            chinese ? "扬弃逐光头盔，扬弃逐光胸甲，扬弃逐光护腿，扬弃逐光靴子"
                    : "Aufheben Lightward Helmet, Aufheben Lightward Chestplate, Aufheben Lightward Leggings, "
                      + "Aufheben Lightward Boots");
        add("tooltip.maledict.aufheben_lightward.composition.weapons",
            chinese ? "神侵恶刃，熔坠之斧，恋人之斧"
                    : "The Incursus Blade, Meltfall Axe, Lover's Axe");
        add("tooltip.maledict.aufheben_lightward.effect.2",
            chinese ? "2：弃形：灵魂护盾尚存时移动速度 +15%"
                    : "2: Abnegation of Flesh: +15% movement speed while the Soul Ward holds");
        add("tooltip.maledict.aufheben_lightward.effect.3",
            chinese ? "3：以魂代形：灵魂护盾尚存时额外抵消 %s%% 的最终伤害"
                    : "3: Soul over Flesh: absorb a further %s%% of the final damage while the Soul Ward holds");
        add("tooltip.maledict.aufheben_lightward.effect.4",
            chinese ? "4：未竟飞升：附魔等级按灵魂护盾充盈度 +1 / +2 / +3"
                    : "4: Unfulfilled Ascension: enchantment levels +1 / +2 / +3 by Soul Ward fill");
        add("tooltip.maledict.aufheben_lightward.effect.5",
            chinese ? "5：武器攻击更加真实" : "5: Weapon attacks land more truly");
        add("tooltip.maledict.aufheben_lightward.broken", "已损坏，修复后可用", "Broken — repair to use");
        add("tooltip.maledict.aufheben_lightward.enchantment",
            chinese ? "%s（%s+%s）" : "%s (%s+%s)");

        add("malum.gui.book.entry.void.maledict.aufheben_lightward",
            chinese ? "扬弃逐光盔甲" : "Aufheben Lightward Armor");
        add("malum.gui.book.entry.void.maledict.aufheben_lightward.description",
            chinese ? "未竟的飞升" : "Ascension unfulfilled");
        add("malum.gui.book.entry.page.headline.void.maledict.aufheben_lightward",
            chinese ? "扬弃逐光盔甲" : "Aufheben Lightward Armor");
        add("malum.gui.book.entry.page.text.void.maledict.aufheben_lightward.1",
            chinese
            ? "魂染钢曾以灵魂庇护肉体。我 以折辉铅铋共晶重塑其甲胄， 又将一颗下界之星纳入锻造。"
            : "Soulstained Steel once sheltered the flesh through the strength of the soul. I have reshaped "
              + "that armor with Refracted Lead–Bismuth Eutectic and worked a Nether Star into its forging.");
        add("malum.gui.book.entry.page.text.void.maledict.aufheben_lightward.2",
            chinese
            ? "这份庇护由此走向更为激进的 形态：舍去一部分血肉的防御 ，将更多伤害托付给灵魂承担 。"
              + "这副盔甲呈银色，晶体 表面的青紫折辉隐约流转。"
            : "That protection now takes a more radical form: surrender a measure of the body's defenses, and "
              + "entrust more of its suffering to the soul. The armor is silver with crystalline surfaces "
              + "touched by faint refractions of violet and cyan.");
        add("malum.gui.book.entry.page.text.void.maledict.aufheben_lightward.3",
            chinese
            ? "头盔之上的冠冕始终无法闭合 ，胸前的光则仿佛被封存在残 缺的圣龛中。那不是已经完成 的飞升，"
              + "而是对飞升不肯止息 的渴望。"
            : "The crown above its helm can never quite close; the light upon its breast seems sealed within a "
              + "broken reliquary. This is not ascension fulfilled, but a longing for ascension that refuses to "
              + "cease.");
        add("malum.gui.book.entry.page.text.void.maledict.aufheben_lightward.4",
            chinese
            ? "穿戴者没有因披上它而脱离堕 落。肉体依旧脆弱，灵魂的庇 护也终有耗尽之时。唯有当灵 魂趋近完整，"
              + "刻印于器物之上 的魔咒才得以越过原有的界限 。"
            : "The wearer is not freed from the Fall by donning it. Flesh remains frail, and even the soul's "
              + "ward can be exhausted. Only as the soul approaches wholeness do the enchantments inscribed upon "
              + "one's possessions reach beyond their former limits.");
        add("malum.gui.book.entry.page.text.void.maledict.aufheben_lightward.5",
            chinese
            ? "我将这套甲胄称为扬弃逐光： 所弃者是对肉体的依赖，所扬 者是灵魂对圆满的追求。因为 圆满尚未抵达，"
              + "逐光便不能停 止。"
            : "I call this armor AUFHEBEN_LIGHTWARD: the relinquishing of reliance upon flesh, and the "
              + "elevation of the soul's longing for the Pleroma. So long as wholeness remains beyond reach, the "
              + "pursuit of light must continue.");
        add("malum.gui.book.entry.void.maledict.lumenfall_bismuth",
            chinese ? "沉辉铋" : "Lumenfall Bismuth");
        add("malum.gui.book.entry.void.maledict.lumenfall_bismuth.description",
            chinese ? "光曾抵达的证明" : "Proof that light once reached here");
        add("malum.gui.book.entry.page.headline.void.maledict.lumenfall_bismuth",
            chinese ? "沉辉铋" : "Lumenfall Bismuth");
        add("malum.gui.book.entry.page.text.void.maledict.lumenfall_bismuth.1",
            chinese
            ? "腐枯界早已无力孕生属于自己 的光。然而，从主世界坠入此 地的事物，仍携带着微不足道 的光辉。"
              + "它们无法使这片行将 枯竭的土地重获光明。"
            : "The withering realm has long since lost the power to bring forth light of its own. Yet the "
              + "things that fall into it from the Overworld still carry the faintest traces of radiance. They "
              + "cannot restore the dying land.");
        add("malum.gui.book.entry.page.text.void.maledict.lumenfall_bismuth.2",
            chinese
            ? "那些光从坠落之物中缓缓逸散 ，沉入岩层，历经漫长的积聚 ，终于凝结为灰白色的晶体。 晶体的外表黯淡，"
              + "近乎枯骨与 冷却的灰烬。唯有经过冶炼， 其内部的虹彩才逐渐显露。"
            : "Instead, that light slowly escapes its fallen vessels, sinks into the strata below, and, over "
              + "countless years, condenses into pale, ash-white crystals. Their surfaces are dull, resembling "
              + "old bone and cold ash. Only under the heat of the crucible do their hidden colors emerge.");
        add("malum.gui.book.entry.page.text.void.maledict.lumenfall_bismuth.3",
            chinese
            ? "紫、青与金色交错于晶面，仿 佛一些不属于此界的光，仍拒 绝彻底消失。它们无法拯救腐 枯界，"
              + "却证明光曾经抵达这里 。我将这种晶体称为沉辉铋。"
            : "Violet, cyan, and gold pass across crystalline facets, as though some remnant of a foreign light "
              + "still refuses to vanish. These crystals cannot save the realm. They are proof, however, that "
              + "light once reached it. I call them Lumenfall Bismuth.");
        add("malum.gui.book.entry.void.maledict.refracted_lead_bismuth_eutectic",
            chinese ? "折辉铅铋共晶" : "Refracted Lead–Bismuth Eutectic");
        add("malum.gui.book.entry.void.maledict.refracted_lead_bismuth_eutectic.description",
            chinese ? "否定而不归于虚无" : "Negated, yet not reduced to nothing");
        add("malum.gui.book.entry.page.headline.void.maledict.refracted_lead_bismuth_eutectic",
            chinese ? "折辉铅铋共晶" : "Refracted Lead–Bismuth Eutectic");
        add("malum.gui.book.entry.page.text.void.maledict.refracted_lead_bismuth_eutectic.1",
            chinese
            ? "沉辉铋保存着异乡坠落之物所 遗留的微光，恶念之铅则承载 着截然不同的沉重本质。我以 "
              + "灵气余焰促使二者熔合，借紫 水晶碎片引导其结晶，并以邪 恶与神圣的精魂完成灌注。"
            : "Lumenfall Bismuth preserves the faint light left behind by things fallen from another world. "
              + "Malignant Lead bears a different, far heavier nature. I bring the two together with Auric "
              + "Embers, guide their crystallization with Amethyst Shards, and complete the infusion with Wicked "
              + "and Sacred Spirits.");
        add("malum.gui.book.entry.page.text.void.maledict.refracted_lead_bismuth_eutectic.2",
            chinese
            ? "最终所得并非寻常金属，而是 一种深银色的共晶：其晶面在 暗处近乎铅黑，转动时却显现 青紫交错的折辉。"
              + "光未曾驱逐 恶念，恶念亦未曾吞没光。二 者原本的形态遭到否定，却没 有被彻底抹去。"
            : "What emerges is no ordinary metal, but a dark-silver eutectic crystal: nearly lead-black in "
              + "shadow, yet alive with refracted violet and cyan when turned toward the light. The light has "
              + "not driven out the malice, nor has the malice swallowed the light. "
              + "Their former states are negated, but neither is simply erased.");
        add("malum.gui.book.entry.page.text.void.maledict.refracted_lead_bismuth_eutectic.3",
            chinese
            ? "它们在新的晶体中得以保存， 也因这种结合而发生改变。我 借用「扬弃」来理解这一过程 ："
              + "否定而不归于虚无，保存而 不拘泥于原状。然而，这种晶 体既不宣称救赎，也不许诺圆 满。"
              + "它只是将矛盾留在自身的 结构之中。"
            : "Both are preserved within a new crystalline structure, and both are changed by their union. I "
              + "understand this transformation through Aufheben: to negate without reducing to nothing, to "
              + "preserve without leaving unchanged. Yet the crystal promises neither salvation nor perfection. "
              + "It merely holds the contradiction within itself.");
    }

    private void addBaronStaffTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addItem(MaledictItems.BARON_CEREMONIAL_STAFF,
                chinese ? "男爵的礼杖" : "Ceremonial Staff of the Baron");
        add("tooltip.maledict.baron_ceremonial_staff.concealment",
            chinese ? "手持时降低生物 %s%% 仇恨范围。"
                    : "In either hand: mobs only notice you within %s%% of their detection range.");
    }

    private void addInvertedReliquaryTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addBlock(MaledictBlocks.RELIQUARY_ALTAR, chinese ? "倒悬灵柩祭坛" : "Inverted Reliquary Altar");
    }

    private void addWeepingWitherTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addBlock(MaledictBlocks.CRYING_TAINTED_ROCK, chinese ? "哭泣的污秽石" : "Crying Tainted Rock");
        addPitchBlackTowerTranslations();
        addBlightedBeaconTranslations(chinese);
        String glassName = chinese ? "幽影融魂玻璃" : "Umbral Spirited Glass";
        String glassEntry = "void.maledict.umbral_spirited_glass";
        addBlock(MaledictBlocks.UMBRAL_SPIRITED_GLASS, glassName);
        add("tooltip.maledict.umbral_spirited_glass.sight", chinese ? "阻挡生物视线" : "Blocks mob line of sight");
        add("tooltip.maledict.umbral_spirited_glass.blast", chinese ? "可抵挡凋灵的爆炸与近身破坏。" : "Withstands Wither blasts and resists its grasp.");
        add("malum.gui.book.entry." + glassEntry, glassName);
        add("malum.gui.book.entry." + glassEntry + ".description", chinese ? "玻璃另一侧的目光" : "Eyes Beyond the Glass");
        add("malum.gui.book.entry.page.headline." + glassEntry, glassName);
        add("malum.gui.book.entry.page.text." + glassEntry + ".1", chinese
            ? "隔着这层玻璃，我仍能看清外 面的生物，它们却看不见我。 凋灵苏醒时的震爆与它吐出的 "
              + "颅骨都无法震碎玻璃，即便贴 近了，它也拆不穿这堵墙。"
            : "Through this glass I can see the creatures outside, yet their eyes pass over me. Neither the blast of a "
              + "waking Wither nor the skulls it spits can shatter the panes. Even at arm's length, it cannot tear down the wall.");
        addBlock(MaledictBlocks.CRYING_TWISTED_ROCK, chinese ? "哭泣的扭曲石" : "Crying Twisted Rock");
        addBlock(MaledictBlocks.BLIGHTED_WITHER_SKULL, chinese ? "腐枯凋灵头颅" : "Blighted Wither Skull");
        add("entity.maledict.weeping_wither", chinese ? "腐枯凋灵" : "Weeping Wither");
        add("entity.maledict.weeping_wither_skull", chinese ? "腐枯凋灵之首" : "Weeping Wither Skull");
        add("entity.maledict.weeping_wither_skeleton", chinese ? "腐枯凋灵骷髅" : "Weeping Wither Skeleton");
        addItem(MaledictItems.WEEPING_WITHER_SPAWN_EGG,
                chinese ? "腐枯凋灵刷怪蛋" : "Weeping Wither Spawn Egg");
        addItem(MaledictItems.WEEPING_WITHER_SKELETON_SPAWN_EGG,
                chinese ? "腐枯凋灵骷髅刷怪蛋" : "Weeping Wither Skeleton Spawn Egg");

        add("malum.gui.book.entry.void.maledict.weeping_wither",
            chinese ? "腐枯凋灵" : "Weeping Wither");
        add("malum.gui.book.entry.void.maledict.weeping_wither.description",
            chinese ? "世界遗留的悲伤" : "The sorrow the world left behind");
        add("malum.gui.book.entry.page.headline.void.maledict.weeping_wither",
            chinese ? "腐枯凋灵" : "Weeping Wither");
        add("malum.gui.book.entry.page.text.void.maledict.weeping_wither.1",
            chinese
            ? "在这个已经堕入腐枯的世界地 下，我找到了这种残存的生物 。它十分像是在下界见过的凋 灵，"
              + "只是由于世界已然腐枯， 这种凋灵承载了世界遗留的悲 伤，从而变得更加强大。"
            : "Beneath this world, already fallen to blight, I found this surviving creature. It closely "
              + "resembles the Withers I once saw in the Nether. Yet, as the world has fallen to blight, this "
              + "Wither bears the sorrow the world left behind, and has become all the stronger for it.");
        add("malum.gui.book.entry.page.text.void.maledict.weeping_wither.2",
            chinese
            ? "将世界的泪水灌注于凋灵骷髅 的头颅中，我们可以用这种腐 枯的头颅和哭泣的石头们召唤 腐枯凋灵。"
            : "By infusing the tears of the world into Wither Skeleton skulls, we can use these blighted skulls "
              + "and crying stones to summon a Weeping Wither.");
        add("malum.gui.book.entry.page.text.void.maledict.weeping_wither.summoning",
            chinese
            ? "如同召唤普通凋灵，先摆出石 头的Ｔ型：横排中间放哭泣的 污秽石，两侧和下方放哭泣的 扭曲石。"
              + "底层两侧留空，再在 顶上并排放置三个腐枯凋灵头 颅。击败它，便能获得腐枯之 星。"
            : "As with an ordinary Wither, arrange the stones in a T. Place Crying Tainted Rock at the center "
              + "of the crossbar, with Crying Twisted Rock to either side and beneath it. Leave air beside the "
              + "stem. Place three Blighted Wither Skulls across the top. Defeat it to claim a Blighted Star.");
    }

    /**
     * 坠光秘典那一组：物品名与两个跳转节点的标题（节点本身只有贴图，标题用在这条条目的提示框上）。
     *
     * <p>三个键的文案与 1.20.1 生成物逐字相同。条目正文（腐枯凋灵、拘魂仪式、扬弃逐光）
     * 早就随第 2/3/6 组落进本文件了，这一组只差这三个。
     */
    private void addLightfallCodexTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addItem(MaledictItems.LIGHTFALL_CODEX, chinese ? "坠光秘典" : "Lightfall Codex");
        add("malum.gui.book.entry.maledict.lightfall.descent", chinese ? "降临别传" : "The Descent");
        add("malum.gui.book.entry.maledict.lightfall.descent.description",
            chinese ? "光不在的故事" : "The Tale Without Light");
    }

    /**
     * 女仆羁绊那一组：两把剑的物品名、三次拒绝时的台词、羁绊证明与「弃约」专用的一行。
     *
     * <p>文案与 1.20.1 的 {@code addMaidBondTranslations()} 逐字相同；键名一个都没改，所以从
     * 1.20.1 带上来的存档与资源包仍然对得上。
     */
    private void addMaidBondTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addItem(MaledictItems.YEARNING_SWORD, chinese ? "眷恋" : "Yearning");
        addItem(MaledictItems.FORSAKEN_VOW, chinese ? "弃约" : "Forsaken Vow");
        add("message.maledict.maid_bond.death_1",
            chinese ? "「主人……是我做错了什么吗？」" : "\"Master... did I do something wrong?\"");
        add("message.maledict.maid_bond.death_2",
            chinese ? "「请不要这样……我会听话的。」" : "\"Please don't... I will be obedient.\"");
        add("message.maledict.maid_bond.death_3",
            chinese ? "「……即使如此，我也依然爱着您。」" : "\"...Even so, I still love you.\"");
        add("tooltip.maledict.maid_bond.original",
            chinese ? "羁绊证明：%s 与 %s" : "Proof of the bond between %s and %s");
        add("tooltip.maledict.maid_bond.forsaken",
            chinese ? "%s的魂魄仍在此痛苦的哀嚎" : "%s's soul still wails here in agony");
        add("tooltip.maledict.maid_bond.unknown_owner", chinese ? "未知主人" : "Unknown owner");
        add("tooltip.maledict.maid_bond.unknown_maid", chinese ? "未知女仆" : "Unknown maid");
    }

    private void addInvocationTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        addItem(MaledictItems.INVOCATION_SIGIL, chinese ? "召唤印记" : "Invocation Sigil");
        String[][] translations = {
                {"tooltip.maledict.invocation.target", "召唤对象：%s", "Summons: %s"},
                {"tooltip.maledict.invocation.variant", "变种：%s", "Variant: %s"},
                {"invocation.maledict.variant.blue", "蓝色", "Blue"},
                {"invocation.maledict.variant.brown", "棕色", "Brown"},
                {"tooltip.maledict.invocation.runewood", "需要符文木图腾", "Requires a Runewood totem"},
                {"tooltip.maledict.invocation.soulwood", "需要灵魂木图腾，将召唤敌对生物", "Requires a Soulwood totem; summons a hostile mob"},
                {"tooltip.maledict.invocation.use", "主手手持印记并进行对应的图腾仪式", "Hold in your main hand and perform the matching rite"},
                {"tooltip.maledict.invocation.consume", "仪式开始时消耗；失败时掉落返还", "Consumed when the rite begins; dropped back on failure"},
                {"message.maledict.invocation.invalid", "召唤印记无效或目标不受支持。", "This sigil is invalid or its target is unsupported."},
                {"message.maledict.invocation.runewood", "此印记需要符文木图腾。", "This sigil requires a Runewood totem."},
                {"message.maledict.invocation.soulwood", "此印记需要灵魂木图腾。", "This sigil requires a Soulwood totem."},
                {"message.maledict.invocation.busy", "图腾正在召唤或仍有印记等待返还。", "This totem is busy or has a sigil awaiting return."},
                {"message.maledict.invocation.structure", "图腾精魂排列、朝向或材质不匹配。", "The totem's spirits, facing or wood do not match."},
                {"message.maledict.invocation.peaceful", "和平难度下无法召唤怪物。", "Hostile mobs cannot be summoned on Peaceful."},
                {"message.maledict.invocation.space", "图腾前方缺少合适的召唤场地。", "There is no suitable summoning space in front of the totem."},
                {"malum.gui.rite.maledict_invocation_rite", "生命召回", "Recall of Life"},
                {"malum.gui.rite.corrupted_maledict_invocation_rite", "禁忌召唤", "Forbidden Invocation"},
                {"malum.gui.book.entry.page.text.maledict_invocation_rite.hover", "消耗召唤印记，凝聚中立或友善生物。", "Consume a sigil to manifest a neutral or friendly creature."},
                {"malum.gui.book.entry.page.text.corrupt_maledict_invocation_rite.hover", "消耗召唤印记，凝聚敌对生物。", "Consume a sigil to manifest a hostile creature."},
                {"malum.gui.book.entry.maledict.invocation_sigil", "召唤印记", "Invocation Sigils"},
                {"malum.gui.book.entry.maledict.invocation_sigil.description", "形态封于印记，生命凝于精魂", "A form remembered, a life recalled"},
                {"malum.gui.book.entry.page.headline.maledict.invocation_sigil", "召唤印记", "Invocation Sigils"}
        };
        for (String[] translation : translations)
            add(translation[0], translation[chinese ? 1 : 2]);
        add("malum.gui.book.entry.page.text.maledict.invocation_sigil.1", chinese
                                                                          ? "精魂灌注能够将生物的形态封 入召唤印记。主手手持印记并 进行对应的图腾仪式，条件满 足后立即消耗一枚，精魂随之 凝聚为活物。"
                                                                          :
                                                                          "Spirit infusion can seal a creature's form within an invocation sigil. Hold the sigil in your main hand and perform the matching totemic rite. Once its conditions are met, one sigil is consumed immediately, and the spirits gather into a living creature.");
        add("malum.gui.book.entry.page.text.maledict.invocation_sigil.2", chinese
                                                                          ?
                                                                          "自下而上排列奥术、大地、神 圣、澄空精魂。中立与友善生 物使用符文木，怪物使用灵魂 木。图腾前方需留出空间；水 生生物需要水，附着生物需要 坚实支撑与足够的活动空间。"
                                                                          :
                                                                          "From bottom to top, arrange Arcane, Earthen, Sacred and Aerial spirits. Use Runewood for neutral and friendly creatures, Soulwood for hostile mobs. Leave room in front of the totem. Aquatic creatures need water; creatures that attach to surfaces need solid support and enough room to move.");
        add("malum.gui.book.entry.page.text.maledict.invocation_sigil.3", chinese
                                                                          ? "仪式开始后，无需继续手持印 记。若仪式中断或召唤失败， 已消耗的印记会在原图腾附近 作为掉落物返还。图腾可反复 使用，每次仪式消耗一枚印记 。"
                                                                          :
                                                                          "Once the rite has begun, you may put the sigil away. If the rite is interrupted or the summoning fails, the consumed sigil drops near the original totem. The totem can be reused; each rite consumes one sigil.");
    }

    /**
     * 沉辉/反照的击杀文案。两种自有伤害类型还在（{@code MaledictDamageTypes}），原版按
     * {@code death.attack.<message_id>} 与 {@code .player} 两个键取文案，缺了就直接打印原始键。
     * 文案与 1.20.1 逐字相同。
     */
    private void addOwnDamageDeathMessages() {
        boolean chinese = "zh_cn".equals(locale);
        add("death.attack.lumenfall_release",
            chinese ? "%1$s被残光吞没" : "%1$s was consumed by lingering light");
        add("death.attack.lumenfall_release.player",
            chinese ? "%1$s被%2$s的残光吞没" : "%1$s was consumed by %2$s's lingering light");
        add("death.attack.refulgence",
            chinese ? "%1$s被折辉反照" : "%1$s was struck by refracted light");
        add("death.attack.refulgence.player",
            chinese ? "%1$s被%2$s的折辉反照" : "%1$s was struck by %2$s's refracted light");
    }

    private static final String OBELISKS_ENTRY = "void.maledict.obelisks";
    private static final String ELEGY_BOW_ENTRY = "void.maledict.elegy_bow";
    private static final String SOULWOOD_OBELISK_PAGE = OBELISKS_ENTRY + ".soulwood_obelisk";
    private static final String MNEMONIC_OBELISK_PAGE = OBELISKS_ENTRY + ".mnemonic_obelisk";
    private static final String RITE_ENTRY = "void.maledict.vicissitude_rite";

    /**
     * 牺牲仪式的键名。键值（各语言的文案）是作者写的，别动；键名按 Malum 的灵魂木惯例带 {@code corrupt}，
     * 这样 {@code RiteEntryObject} 与 {@code SpiritRiteRecipePage} 会自动画灵魂木那一套。
     * 页面文本键是短名，{@code SpiritRiteTextPage} 与 {@code HeadlineTextItemPage} 共用它。
     */
    private static final String SACRIFICE_RITE_ENTRY = "maledict.corrupt_sacrifice_rite";
    private static final String SACRIFICE_RITE_PAGE = "corrupt_sacrifice_rite";
    private static final String BLEEDING_EYE_ENTRY = "void.maledict.bleeding_eye";
    private static final String HANGMAN_FOOL_PAGE = BLEEDING_EYE_ENTRY + ".hangman_fool";
    private static final String HIGH_PRIESTESS_PAGE = BLEEDING_EYE_ENTRY + ".high_priestess";
    private static final String TOTEMIC_RUNES_CONTINUED_ENTRY = "maledict.totemic_runes_continued";
    private static final String RUNE_OF_SATIATION_ENTRY = "maledict.rune_of_satiation";
    private static final String RUNE_OF_DECAY_ENTRY = "maledict.rune_of_decay";
    private static final String RUNE_OF_THE_PACK_ENTRY = "maledict.rune_of_the_pack";
    private static final String RUNE_OF_RIPENING_ENTRY = "maledict.rune_of_ripening";
    private static final String VOID_RUNEWORKING_ENTRY = "void.maledict.runeworking";
    private static final String RUNE_OF_STAGNANT_EVOLUTION_ENTRY = "void.maledict.rune_of_stagnant_evolution";
    private void addBlightedBeaconTranslations(boolean chinese) {
        add("malum.gui.book.entry.void.maledict.blighted_beacon", chinese ? "腐枯信标" : "Blighted Beacon");
        add("malum.gui.book.entry.void.maledict.blighted_beacon.description", chinese ? "以悲恸维系的光辉" : "Light sustained by grief");
        add("malum.gui.book.entry.page.headline.void.maledict.blighted_beacon", chinese ? "腐枯信标" : "Blighted Beacon");
        add("malum.gui.book.entry.page.text.void.maledict.blighted_beacon.1",
            chinese ? "每层中央埋入恶念之铅块，以 哭泣之石围住边缘，再用污秽 石或扭曲石填满其间。自上而 下，依次铺成三、五、七、九 格宽的方阵。" : "Set a block of malignant lead at the centre of each layer. Rim it with crying rock and fill the space between with tainted or twisted rock. Build squares three, five, seven and nine blocks wide, working downwards.");
        add("malum.gui.book.entry.page.text.void.maledict.blighted_beacon.2",
            chinese ? "在天光不及之处，附近生灵每 失去一点生命，星中便积下一 点悲伤。积满八十点，余辉长 明。在腐枯界，露天亦可点亮 它。" : "Where skylight cannot reach, the star gathers one point of grief for each point of life lost nearby. At eighty, its light endures. In the Blighted Realm even the open sky permits it to shine.");
        add("malum.gui.book.entry.page.text.void.maledict.blighted_beacon.3",
            chinese ? "轻触信标，选定权能后按下对 勾。三层基座可维系两项权能 ，四层可维系三项。众生之恸 可用悲伤滋养灵魂护盾，或强 化同座信标的另一项权能。" : "Open the beacon, choose its powers and confirm. Three layers sustain two powers, four layers sustain three. Collective Grief spends stored grief to restore Soul Ward or strengthen another power of this beacon.");
        addBlock(MaledictBlocks.BLIGHTED_BEACON, chinese ? "腐枯信标" : "Blighted Beacon");
        add("gui.maledict.beacon.tip.0", chinese ? "延缓限时正面效果消退，保留其触发频率。" : "Timed beneficial effects last longer and keep their usual pulse rate.");
        add("gui.maledict.beacon.tip.1", chinese ? "生命越低，承受的伤害越少。" : "The more health you have lost, the less damage you take.");
        add("gui.maledict.beacon.tip.2", chinese ? "积存附近的损血。点击右下方选项切换补盾或强化目标。" : "Store nearby health loss. Use the mode button to restore Soul Ward or amplify a selected power.");
        add("gui.maledict.beacon.tip.3", chinese ? "减缓掉落物老化，并降低装备耐久损耗。" : "Loose items age more slowly and equipment loses less durability.");
        add("gui.maledict.beacon.tip.4", chinese ? "由信标承受部分伤害。范围内玩家共享承载余量。" : "The beacon takes a share of incoming damage. Nearby players share its capacity.");
        add("gui.maledict.beacon.0", chinese ? "余辉留存" : "Afterglow");
        add("gui.maledict.beacon.1", chinese ? "枯而不亡" : "Hold Fast");
        add("gui.maledict.beacon.2", chinese ? "众生之恸" : "Collective Grief");
        add("gui.maledict.beacon.3", chinese ? "衰亡静止" : "Stay Decay");
        add("gui.maledict.beacon.4", chinese ? "悲伤共鸣" : "Resonance");
        add("gui.maledict.beacon.5", chinese ? "补充灵魂护盾" : "Restore Soul Ward");
        add("gui.maledict.beacon.6", chinese ? "强化：%s" : "Amplify: %s");
        add("gui.maledict.beacon.7", chinese ? "基座 %s  ·  名额 %s" : "Tier %s  ·  Slots %s");
        add("gui.maledict.beacon.8", chinese ? "悲伤 %s/80  ·  储量 %s" : "Grief %s/80  ·  Stored %s");
        add("gui.maledict.beacon.9", chinese ? "承载余量 %s/40" : "Capacity %s/40");
    }

    private void addPitchBlackTowerTranslations() {
        boolean chinese = "zh_cn".equals(locale);
        String name = chinese ? "漆黑之塔" : "The Pitch-Black Tower";
        String entry = "void.maledict.pitch_black_tower";
        addItem(MaledictItems.PITCH_BLACK_TOWER, name);
        add("malum.gui.book.entry." + entry, name);
        add("malum.gui.book.entry." + entry + ".description", chinese ? "囚禁在黑镜中的光" : "Light Held in Black Mirrors");
        add("malum.gui.book.entry.page.headline." + entry, name);
        add("malum.gui.book.entry.page.text." + entry + ".1", chinese
            ? "沉辉铋既能与光相合，又能否 与光的缺失相合？\n"
              + "我以沉辉铋镶嵌幽影融魂玻璃 ，意外地发现，原本应当穿过 玻璃的光竟滞留在了两者之间 ，就像镜子一样。"
            : "Lumenfall Bismuth binds to light. Can it bind to light's absence?\n"
              + "I set Umbral Spirited Glass in Lumenfall Bismuth. To my surprise, light that should pass "
              + "through the glass lingered between the two, as in a mirror.");
        add("malum.gui.book.entry.page.text." + entry + ".2", chinese
            ? "光并未消逝，而是在一面又一 面黑镜间往复，愈发凝练。\n"
              + "于是，我仿照回忆方尖碑，将 这些黑镜层叠而置，使其中积 聚的力量能够沿同一方向倾泻 。"
            : "The light did not fade. It bounced from one black mirror to the next, growing more concentrated.\n"
              + "So I stacked the black mirrors after the fashion of the Mnemonic Obelisk, "
              + "letting the power within pour out in a single direction.");
        add("malum.gui.book.entry.page.text." + entry + ".3", chinese
            ? "与寻常咒术不同，它并不将力 量凝成一枚弹体，而是容许力 量持续地流出。\n"
              + "漆黑的塔中囚禁着光，而光终 于寻得了离开此处的道路。"
            : "Unlike ordinary sorcery, it does not gather that power into a projectile. "
              + "It lets the power flow without pause.\n"
              + "The pitch-black tower held light captive. At last, the light found its way out.");
    }

    private static final String RUNE_OF_ROTTEN_BONE_ENTRY = "void.maledict.rune_of_rotten_bone";
    private static final String UMBRAL_EXPERIMENT_ENTRY = "void.maledict.umbral_experiment";
    private static final String RUNE_OF_MELANCHOLIA_ENTRY = "void.maledict.rune_of_melancholia";
    private static final String RUNE_OF_BLISS_ENTRY = "void.maledict.rune_of_bliss";
    private static final String RUNE_OF_THE_FALLEN_ENTRY = "void.maledict.rune_of_the_fallen";
    private static final String VICISSITUDE_RITE_ID = "vicissitude_rite";
    private static final String SACRIFICE_RITE_ID = "sacrifice_rite";
    private static final String GREATER_RITE_ID = "greater_vicissitude_rite";
    private static final String ELDRITCH_RITE_ID = "eldritch_vicissitude_rite";
    private static final String GREATER_ELDRITCH_RITE_ID = "greater_eldritch_vicissitude_rite";

    private void add(String key, String chinese, String english) {
        add(key, "zh_cn".equals(locale) ? chinese : english);
    }

    private void addItem(java.util.function.Supplier<? extends net.minecraft.world.item.Item> item,
                         String chinese, String english) {
        addItem(item, "zh_cn".equals(locale) ? chinese : english);
    }

    private void addCankerbringerTranslations() {
        add("malum.gui.book.entry.void.maledict.lumenfall_bismuth_study",
            "材料研究：沉辉铋", "Material Study: Lumenfall Bismuth");
        add("malum.gui.book.entry.void.maledict.lumenfall_bismuth_study.description",
            "亲和的金属", "A Metal of Affinity");
        add("malum.gui.book.entry.page.headline.void.maledict.lumenfall_bismuth_study",
            "材料研究：沉辉铋", "Lumenfall Bismuth Study");
        add("malum.gui.book.entry.page.text.void.maledict.lumenfall_bismuth_study.1",
            "我试着将沉辉铋与性质迥异的 材料相合，发现它似乎总能有 "
            + "所回应。我将这种奇特的性质 称为全亲和。",
            "I tried joining Lumenfall Bismuth with materials of very different natures. It seemed to answer "
            + "each of them. I call this strange property universal affinity.");
        add("malum.gui.book.entry.page.text.void.maledict.lumenfall_bismuth_study.2",
            "或许光本可分作七色，由光凝 成的金属，也就有了比寻常金 属更多的可能。",
            "Perhaps a metal condensed from "
            + "light holds more possibilities than ordinary metals because light can be parted into seven colors.");


        addItem(MaledictItems.CANKERBRINGER, "孳疮者", "Cankerbringer");
        addItem(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS,
                "微观意识的肇始",
                "Genesis of Microconsciousness");
        add("tooltip.maledict.cankerbringer",
            "血肉是混沌愚盲之物",
            "Flesh is chaos, blind and witless.");
        add("malum.gui.book.entry.void.maledict.cankerbringer", "孳疮者", "Cankerbringer");
        add("malum.gui.book.entry.void.maledict.cankerbringer.description",
            "嬗变与腐枯的侵蚀", "The Erosion of Transmutation and Blight");
        add("malum.gui.book.entry.page.headline.void.maledict.cankerbringer", "孳疮者", "Cankerbringer");
        add("malum.gui.book.entry.page.text.void.maledict.cankerbringer.1",
            "我试着让血肉与沉辉铋相合， 看看这两种材料能生出什么。 "
            + "所得之物能够唤醒融合意识里 的「意识」，使它开始侵蚀现 "
            + "实。",
            "I brought flesh and Lumenfall Bismuth together to see what might come of them. What I made could "
            + "awaken the mind within Fused Consciousness and let it erode reality.");
        add("malum.gui.book.entry.page.text.void.maledict.cankerbringer.2",
            "那侵蚀骤然扩散，乍看如同爆 炸。意识侵入现实时，两者之 间也显出了强烈的排斥。\n"
            + "于是，我借此改造了促焰投具 ，让它能释放仍足以引发这般 "
            + "侵蚀的最小单位。我把它称作 「最小意识的肇始」。",
            "The erosion spreads so abruptly that it looks like an explosion. As the mind presses into reality, "
            + "the two repel each other.\n"
            + "With this in mind, I altered the Catalyst Lobber to release the smallest unit still capable of "
            + "causing this erosion. I call it the Genesis of Microconsciousness.");
    }

    private void addRightToFallTranslations() {
        add("malum.gui.book.entry.void.maledict.right_to_fall", "坠落的资格", "The Right to Fall");
        add("malum.gui.book.entry.void.maledict.right_to_fall.description",
            "唯有鲜血得以见证",
            "Only Blood May Bear Witness");
        add("malum.gui.book.entry.page.text.void.maledict.right_to_fall.1",
            "并非所有坠入哭泣之井的人， 都有资格抵达它的彼岸。\n"
            + "那些仅凭凡俗之眼窥探深渊的 人，终究只会遭到拒绝。",
            "Not all who descend into the Weeping Well are worthy of reaching the realm beyond.\n"
            + "Those who gaze into the abyss with naught but mortal eyes shall find themselves rejected.");
        add("malum.gui.book.entry.page.text.void.maledict.right_to_fall.2",
            "或许，唯有抛却凡造的肉眼， 以鲜血铸就新的视界，才能看 见井底真正的道路。\n"
            + "届时，请不必畏惧坠落。",
            "Perhaps only by forsaking the eyes of flesh and forging a new vision in blood can one behold "
            + "the true path at the bottom of the well.\n"
            + "Only then, fear not the fall.");
    }


    private void addGloamAntimonyTranslations() {
        String entry = "void.maledict.gloam_antimony";
        addLocalized("maledict.config.group.gloamAntimony", "黯辉锑", "Gloam Antimony");
        addLocalized("maledict.config.option.bestialObsessionDamagePerHit", "兽性的执迷每次连击伤害增幅（%）", "Bestial Obsession Damage per Repeat Hit (%)");
        addLocalized("maledict.config.option.stubbornFleshAttackSpeed", "顽抗的血肉攻速增幅（%）", "Stubborn Flesh Attack Speed Bonus (%)");
        addLocalized("maledict.config.option.stubbornFleshToughness", "顽抗的血肉韧性增量", "Stubborn Flesh Armor Toughness Bonus");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY, "黯辉锑", "Gloam Antimony");
        addAntimonyBlock(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE, "污秽石黯辉锑矿", "Tainted Gloam Antimony Ore");
        addAntimonyBlock(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE, "扭曲石黯辉锑矿", "Twisted Gloam Antimony Ore");
        addLocalized("malum.gui.book.entry." + entry, "黯辉锑", "Gloam Antimony");
        addLocalized("malum.gui.book.entry." + entry + ".description", "盲目且执迷", "Blind and Obsessed");
        addLocalized("malum.gui.book.entry.page.headline." + entry, "黯辉锑", "Gloam Antimony");
        addLocalized("malum.gui.book.entry.page.text." + entry + ".1",
            "血肉为混沌愚盲之物，兽性乃 未经纯化的尘世自性。",
            "Flesh is a thing of blind, witless chaos. Bestiality is the unpurified nature of the mortal world.");
        addLocalized("malum.gui.book.entry.page.text." + entry + ".2",
            "于腐枯之地析出的黯辉锑，便 是此般自性的物质显现。其结 晶彼此倾轧、撕扯，虽无光辉 ，却仍顽固地维系着自身的形 体。愈是迫近毁灭，愈是执迷 于存续。然兽不知何谓自由， 亦不知自身便是牢笼。",
            "In the blight, Gloam Antimony crystallizes as that nature made matter. Its crystals press and tear at one another. "
            + "Though lusterless, they stubbornly hold their shape. "
            + "The closer ruin draws, the more fiercely they cling to survival. "
            + "Yet the beast knows nothing of freedom, or that it is itself the cage.");
        addAntimonyBlock(MaledictBlocks.GLOAM_ANTIMONY_BLOCK, "黯辉锑块", "Block of Gloam Antimony");
        addAntimonyBlock(MaledictBlocks.GLOAM_ANTIMONY_CLUSTER, "黯辉锑晶簇", "Gloam Antimony Cluster");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_SWORD, "黯辉锑剑", "Gloam Antimony Sword");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_PICKAXE, "黯辉锑镐", "Gloam Antimony Pickaxe");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_AXE, "黯辉锑斧", "Gloam Antimony Axe");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_SHOVEL, "黯辉锑铲", "Gloam Antimony Shovel");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_HOE, "黯辉锑锄", "Gloam Antimony Hoe");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_HELMET, "黯辉锑头盔", "Gloam Antimony Helmet");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_CHESTPLATE, "黯辉锑胸甲", "Gloam Antimony Chestplate");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_LEGGINGS, "黯辉锑护腿", "Gloam Antimony Leggings");
        addAntimonyItem(MaledictItems.GLOAM_ANTIMONY_BOOTS, "黯辉锑靴子", "Gloam Antimony Boots");
        addLocalized("item.maledict.gloam_antimony_knife", "黯辉锑小刀", "Gloam Antimony Knife");
        addLocalized("tooltip.maledict.bestial_obsession", "兽性的执迷", "Bestial Obsession");
        addLocalized("tooltip.maledict.bestial_obsession.damage", "重复命中同一目标，每次增加 %s%% 伤害，最高 %s%%。",
            "Each repeat hit on the same target adds %s%% damage, up to %s%%.");
        addLocalized("tooltip.maledict.stubborn_flesh", "顽抗的血肉", "Stubborn Flesh");
        addLocalized("tooltip.maledict.stubborn_flesh.attack_speed", "已损失 %s%% 生命，增加 %s%% 攻速。",
            "With %s%% health missing, gain %s%% attack speed.");
        addLocalized("tooltip.maledict.stubborn_flesh.toughness", "已损失 %s%% 生命，增加 %s 点韧性。",
            "With %s%% health missing, gain %s armor toughness.");
    }

    private void addLocalized(String key, String chinese, String english) {
        add(key, "zh_cn".equals(locale) ? chinese : english);
    }

    private void addAntimonyItem(java.util.function.Supplier<? extends net.minecraft.world.item.Item> item,
                                 String chinese, String english) {
        addLocalized(item.get().getDescriptionId(), chinese, english);
    }

    private void addAntimonyBlock(java.util.function.Supplier<? extends net.minecraft.world.level.block.Block> block,
                                  String chinese, String english) {
        addLocalized(block.get().getDescriptionId(), chinese, english);
    }

    private void addConfigTranslations() {
        addLocalized("maledict.config.title", "咒邪配置", "Maledict Settings");
        addLocalized("maledict.config.category.items", "物品", "Items");
        addLocalized("maledict.config.category.creatures", "生物", "Creatures");
        addLocalized("maledict.config.category.client", "客户端设置", "Client Settings");
        addLocalized("maledict.config.local", "这些设置适用于本地世界。多人服务器使用自己的配置。", "Local worlds only. Multiplayer servers use their own settings.");
        addLocalized("maledict.config.current", "当前值：%s", "Current value: %s");
        addLocalized("maledict.config.previous", "上一页", "Previous");
        addLocalized("maledict.config.next", "下一页", "Next");
        addLocalized("maledict.config.save", "保存", "Save");
        addLocalized("maledict.config.reset", "恢复默认", "Reset");
        addLocalized("maledict.config.unavailable", "配置尚未加载", "Config not loaded");
        addLocalized("maledict.config.error.invalid", "数值或格式无效", "Invalid value or format");
        addLocalized("maledict.config.error.save", "无法保存配置", "Could not save settings");
        addLocalized("maledict.config.timing.worldRestart", "重新进入世界后生效。", "Takes effect after reopening the world.");
        addLocalized("maledict.config.timing.spawn", "只对新生成的个体生效。", "Applies to newly spawned entities.");
        addLocalized("maledict.config.timing.reequip", "重新拿起礼杖后生效。", "Applies after re-equipping the staff.");
        addLocalized("maledict.config.input.range", "范围：%s 至 %s", "Range: %s to %s");
        addLocalized("maledict.config.hint.demiurgeHealth", "和平和简单 ×1，普通 ×1.5，困难 ×2。", "Peaceful/Easy ×1, Normal ×1.5, Hard ×2.");
        addLocalized("maledict.config.hint.vicissitudeHealth", "四个召唤档依次 ×1、×1.5、×2、×3。", "Simple ×1, Difficult ×1.5, Complete ×2, Extreme ×3.");
        addLocalized("maledict.config.hint.vicissitudeCap", "0.01 代表 1%。四个召唤档依次 ×5、×3、×1、×1。", "0.01 means 1%. Simple ×5, Difficult ×3, Complete/Extreme ×1.");
        addLocalized("maledict.config.hint.capFraction", "0.03 代表最大生命的 3%。", "0.03 means 3% of max HP.");
        addLocalized("maledict.config.hint.capDifficulty", "按命中时的世界难度调整单击受伤上限。", "Changes the per-hit cap using the world difficulty at the time of the hit.");
        addLocalized("maledict.config.input.exponent", "输入 1–100 的指数，或 [指数, 分界等级, 后段指数]。分界等级至少为 7。", "Enter an exponent from 1 to 100, or [exponent, level, late exponent]. The level must be at least 7.");
        addLocalized("maledict.config.input.projectiles", "按实体指定追踪方式和强度，例如 [\"minecraft:arrow=CONSTANT_SPEED,15\"]。", "Set tracking mode and strength by entity, e.g. [\"minecraft:arrow=CONSTANT_SPEED,15\"].");
        addLocalized("maledict.config.mode.CONSTANT_SPEED", "保速转向", "Constant-Speed Turning");
        addLocalized("maledict.config.mode.VELOCITY_INTERPOLATION", "速度插值", "Velocity Interpolation");
        addLocalized("maledict.config.mode.ACCELERATED_STEERING", "加速转向", "Accelerated Steering");
        addLocalized("maledict.config.group.highPriestess", "女祭司之灵相", "Eidolon of the High Priestess");
        addLocalized("maledict.config.option.disableBodyAi", "灵魂离位时暂停本体 AI", "Pause Body AI During Soul Displacement");
        addLocalized("maledict.config.group.hangmanFool", "倒吊人的愚见", "Hangman's Fool");
        addLocalized("maledict.config.group.starwaterReflection", "镜水映星", "Starwater Reflection");
        addLocalized("maledict.config.group.pitchBlackTower", "漆黑之塔", "The Pitch-Black Tower");
        addLocalized("maledict.config.group.incursusBlade", "神侵恶刃", "The Incursus Blade");
        addLocalized("maledict.config.group.ageOfEnlightenment", "启蒙之年", "Age of Enlightenment");
        addLocalized("maledict.config.group.aufhebenLightward", "扬弃逐光", "Aufheben Lightward");
        addLocalized("maledict.config.group.baronCeremonialStaff", "男爵的礼杖", "Ceremonial Staff of the Baron");
        addLocalized("maledict.config.group.emperorInTheEggshell", "蛋壳中的皇帝", "The Emperor within the Eggshell");
        addLocalized("maledict.config.group.lumenfall", "沉辉", "Lumenfall");
        addLocalized("maledict.config.group.soulbinding", "拘魂", "Soulbinding");
        addLocalized("maledict.config.group.demiurge", "亚大伯斯之石像", "Yaldabaoth Statue");
        addLocalized("maledict.config.group.firstVicissitude", "无常", "Vicissitude");
        addLocalized("maledict.config.group.incomingDamage", "受伤难度倍率", "Incoming Damage by Difficulty");
        addLocalized("maledict.config.group.incursusRift", "神侵恶刃挥砍裂隙", "Incursus Blade Swing Rift");
        addLocalized("maledict.config.group.infrared", "微光视觉", "Low-Light Vision");
        addLocalized("maledict.config.spirit.earthen", "大地", "Earthen");
        addLocalized("maledict.config.spirit.aqueous", "碧水", "Aqueous");
        addLocalized("maledict.config.spirit.arcane", "奥术", "Arcane");
        addLocalized("maledict.config.spirit.aerial", "澄空", "Aerial");
        addLocalized("maledict.config.spirit.sacred", "神圣", "Sacred");
        addLocalized("maledict.config.spirit.infernal", "狱火", "Infernal");
        addLocalized("maledict.config.spirit.eldritch", "邪术", "Eldritch");
        addLocalized("maledict.config.spirit.wicked", "邪恶", "Wicked");
        addLocalized("maledict.config.option.upgradeCostCoefficients", "%s精魂升级费用系数", "%s Upgrade Cost Coefficient");
        addLocalized("maledict.config.option.upgradeCostExponents", "%s精魂升级费用指数", "%s Upgrade Cost Exponent");
        addLocalized("maledict.config.option.aerialPotionEffectsOnly", "澄空效果限于药水效果", "Aerial Effects from Potions Only");
        addLocalized("maledict.config.option.reflectionBaseChance", "基础反弹概率", "Base Reflection Chance");
        addLocalized("maledict.config.option.trapLifetime", "陷阱持续时间（刻）", "Trap Lifetime (Ticks)");
        addLocalized("maledict.config.option.trapRadius", "陷阱触发半径（格）", "Trap Trigger Radius (Blocks)");
        addLocalized("maledict.config.option.deflectionMinDegrees", "最小偏射角度", "Minimum Deflection Angle");
        addLocalized("maledict.config.option.deflectionMaxDegrees", "最大偏射角度", "Maximum Deflection Angle");
        addLocalized("maledict.config.option.initialSearchRadius", "发射时寻敌半径（格）", "Launch Search Radius (Blocks)");
        addLocalized("maledict.config.option.initialSearchHalfAngle", "发射时寻敌半角", "Launch Search Half-Angle");
        addLocalized("maledict.config.option.flightSearchRadius", "飞行中寻敌半径（格）", "In-Flight Search Radius (Blocks)");
        addLocalized("maledict.config.option.flightSearchHalfAngle", "飞行中寻敌半角", "In-Flight Search Half-Angle");
        addLocalized("maledict.config.option.defaultMode", "默认追踪方式", "Default Tracking Mode");
        addLocalized("maledict.config.option.constantSpeedStrength", "保速转向速度（度／刻）", "Constant-Speed Turn Rate (Degrees/Tick)");
        addLocalized("maledict.config.option.interpolationStrength", "速度插值强度", "Interpolation Strength");
        addLocalized("maledict.config.option.accelerationStrength", "转向加速度", "Steering Acceleration");
        addLocalized("maledict.config.option.projectileOverrides", "各弹射物的追踪设置", "Per-Projectile Tracking Overrides");
        addLocalized("maledict.config.option.damageMultiplier", "每刻光束伤害占法术伤害的比例", "Magic Damage Fraction per Beam Tick");
        addLocalized("maledict.config.option.cooldownSpeed", "物品冷却恢复速度倍率", "Item Cooldown Recovery Multiplier");
        addLocalized("maledict.config.option.meleeDamageMultiplier", "近战伤害倍率", "Melee Damage Multiplier");
        addLocalized("maledict.config.option.abnegationReduction", "三件套额外吸收比例", "Extra Damage Absorption (3 Pieces)");
        addLocalized("maledict.config.option.visibilityMultiplier", "持杖时被发现的距离倍率", "Mob Detection Range While Held");
        addLocalized("maledict.config.option.speedBonus", "每持一根礼杖的移速加成比例", "Movement Speed Bonus per Held Staff");
        addLocalized("maledict.config.option.windowTicks", "受伤后减伤衰减时长（刻）", "Damage Recovery Window (Ticks)");
        addLocalized("maledict.config.option.guardPercentage", "单击受伤上限占生命的比例", "Per-Hit Cap as a Fraction of Max HP");
        addLocalized("maledict.config.option.spreadRadiance", "扩散时显示大型光爆", "Show Large Spread Burst");
        addLocalized("maledict.config.option.spreadRadianceCooldownTicks", "大型光爆最短间隔（刻）", "Minimum Large Burst Interval (Ticks)");
        addLocalized("maledict.config.option.spreadRadianceStrength", "大型光爆强度", "Large Burst Strength");
        addLocalized("maledict.config.option.releaseRadianceStrength", "单体释放光爆强度", "Single-Target Release Burst Strength");
        addLocalized("maledict.config.option.releaseRadianceRadius", "单体光爆半径相对大型光爆的比例", "Single-Target Burst Radius Fraction");
        addLocalized("maledict.config.option.spiritSoundCooldown", "命中音效最短间隔（刻）", "Minimum Hit Sound Interval (Ticks)");
        addLocalized("maledict.config.option.chargeDamage", "冲撞基础伤害", "Base Charge Damage");
        addLocalized("maledict.config.option.laserDamage", "每次激光脉冲基础伤害", "Base Damage per Laser Pulse");
        addLocalized("maledict.config.option.rainDamage", "每滴泪雨基础伤害", "Base Damage per Tear");
        addLocalized("maledict.config.option.sweepDamage", "横扫基础伤害", "Base Sweep Damage");
        addLocalized("maledict.config.option.pillarRiseDamage", "石柱升起基础伤害", "Base Pillar Rise Damage");
        addLocalized("maledict.config.option.pillarExplosionDamage", "石柱爆炸基础伤害", "Base Pillar Explosion Damage");
        addLocalized("maledict.config.option.pillarEmpoweredDamage", "强化石柱爆炸基础伤害", "Base Empowered Pillar Damage");
        addLocalized("maledict.config.option.easyDamageMultiplier", "简单难度攻击倍率", "Easy Outgoing Damage Multiplier");
        addLocalized("maledict.config.option.normalDamageMultiplier", "普通难度攻击倍率", "Normal Outgoing Damage Multiplier");
        addLocalized("maledict.config.option.hardDamageMultiplier", "困难难度攻击倍率", "Hard Outgoing Damage Multiplier");
        addLocalized("maledict.config.option.pillarHealth", "石柱生命值", "Pillar Health");
        addLocalized("maledict.config.option.baseMaxHealth", "基础最大生命值", "Base Max HP");
        addLocalized("maledict.config.option.baseDamageCapFraction", "基础单击限伤比例", "Base Per-Hit Cap Fraction");
        addLocalized("maledict.config.option.scaleWithWorldDifficulty", "单击限伤随世界难度变化", "Scale the Per-Hit Cap by World Difficulty");
        addLocalized("maledict.config.option.peacefulMultiplier", "和平难度限伤倍率", "Peaceful Cap Multiplier");
        addLocalized("maledict.config.option.easyMultiplier", "简单难度限伤倍率", "Easy Cap Multiplier");
        addLocalized("maledict.config.option.normalMultiplier", "普通难度限伤倍率", "Normal Cap Multiplier");
        addLocalized("maledict.config.option.hardMultiplier", "困难难度限伤倍率", "Hard Cap Multiplier");
        addLocalized("maledict.config.option.engagementRange", "交战半径（格）", "Engagement Range (Blocks)");
        addLocalized("maledict.config.option.damageRange", "满伤半径（格）", "Full Damage Range (Blocks)");
        addLocalized("maledict.config.option.adaptationLevel", "可适应的近期伤害类型数（0 关闭）", "Recent Damage Types to Adapt To (0 Disables It)");
        addLocalized("maledict.config.option.incursusRift.enabled", "启用挥砍裂隙", "Enable Swing Rift");
        addLocalized("maledict.config.option.incursusRift.shader", "使用裂隙着色器", "Use Rift Shader");
        addLocalized("maledict.config.option.incursusRift.lifetimeTicks", "裂隙持续时间（刻）", "Rift Lifetime (Ticks)");
        addLocalized("maledict.config.option.incursusRift.fadeStart", "开始淡出时已过的时长比例", "Fade Start as a Fraction of Lifetime");
        addLocalized("maledict.config.option.incursusRift.intensity", "裂隙不透明度倍率", "Rift Opacity Multiplier");
        addLocalized("maledict.config.option.incursusRift.petalSize", "裂隙笔触半宽（格）", "Rift Stroke Half-Width (Blocks)");
        addLocalized("maledict.config.option.incursusRift.radialSpeed", "笔触扩散速度（格／刻）", "Stroke Expansion Speed (Blocks/Tick)");
        addLocalized("maledict.config.option.incursusRift.petals", "裂隙笔触数量", "Rift Stroke Count");
        addLocalized("maledict.config.option.incursusRift.maxInstances", "同时显示的裂隙数量上限", "Maximum Active Rifts");
        addLocalized("maledict.config.option.incursusRift.widen", "裂口额外宽度（纹理坐标）", "Extra Slit Width (Texture Coordinates)");
        addLocalized("maledict.config.option.incursusRift.stars", "裂隙星光亮度", "Rift Star Brightness");
        addLocalized("maledict.config.option.incursusRift.respectWorldDepth", "允许场景遮挡裂隙", "Hide Rift Behind World Geometry");
        addLocalized("maledict.config.option.infrared.enabled", "启用微光视觉", "Enable Low-Light Vision");
        addLocalized("maledict.config.option.infrared.intensity", "微光视觉最大不透明度", "Maximum Low-Light Opacity");
        addLocalized("maledict.config.option.infrared.grayscaleThreshold", "转为灰度的亮度阈值", "Grayscale Brightness Threshold");
        addLocalized("maledict.config.option.infrared.grayscaleSoftness", "灰度与色彩间的过渡宽度", "Grayscale Transition Width");
        addLocalized("maledict.config.option.screenshakeIntensity", "屏幕震动强度", "Screen Shake Intensity");
        addLocalized("maledict.config.option.bossMusic", "启用无常战斗音乐", "Enable Vicissitude Battle Music");
        addLocalized("maledict.config.option.bossMusicVolume", "无常战斗音乐音量", "Vicissitude Battle Music Volume");
    }

    private void addTranscendence() {
        addLocalized("school.maledict.transcendence", "超验", "Transcendence");
        addLocalized("attribute.name.maledict.transcendence_spell_power", "超验法术强度", "Transcendence Spell Power");
        addLocalized("attribute.name.maledict.transcendence_magic_resist", "超验魔法抗性", "Transcendence Magic Resist");
        addLocalized("spell.maledict.eightfold_manifestation", "八重显现", "Eightfold Manifestation");
        addLocalized("spell.maledict.eightfold_manifestation.stats", "最多选择 %s 种权柄 · 持续 %s 秒", "Up to %s spirits · %s s");
        addLocalized("spell.maledict.eightfold_manifestation.configure", "按 %s 选择权柄", "Press %s to choose spirits");
        addLocalized("spell.maledict.eightfold_manifestation.guide",
            "按选择顺序显现精魂的权柄，每级可多选一种。法术强度提高权柄效果并延长显现时间。达到八级后，可擢升一种精魂，获得额外能力。",
            "Manifest spirits in the order you chose them, one per level. Spell power strengthens their effects and extends the manifestation. At level VIII, exalt one spirit to gain an additional ability.");
        addLocalized("entity.maledict.crown_mirage", "错位残影", "Displaced Mirage");
        addLocalized("key.maledict.crown", "选择八重显现的权柄", "Choose Eightfold Manifestation spirits");
        addLocalized("crown.maledict.help", "左键选择或移除 · 右键擢升精魂（八级生效）", "Left click to toggle · Right click to exalt at level VIII");
        addLocalized("crown.maledict.cost", "%s/%s · %s 法力", "%s/%s · %s mana");
        addLocalized("crown.maledict.0", "奥术 · 迸发", "Arcane · Surge");
        addLocalized("crown.maledict.1", "神圣 · 存续", "Sacred · Endure");
        addLocalized("crown.maledict.2", "邪恶 · 荼毒", "Wicked · Blight");
        addLocalized("crown.maledict.3", "邪术 · 错位", "Eldritch · Displace");
        addLocalized("crown.maledict.4", "澄空 · 自由", "Aerial · Freedom");
        addLocalized("crown.maledict.5", "大地 · 恒常", "Earthen · Anchor");
        addLocalized("crown.maledict.6", "碧水 · 适应", "Aqueous · Adapt");
        addLocalized("crown.maledict.7", "狱火 · 燃耗", "Infernal · Immolate");
        addLocalized("crown.maledict.tip.0", "下次攻击法术对主目标额外造成 %s%% 伤害。", "Your next offensive spell deals %s%% extra damage to its primary target.");
        addLocalized("crown.maledict.tip.1", "受到重击时伤害减半，最多抵挡 %s 点。", "Halve a heavy blow, preventing up to %s damage.");
        addLocalized("crown.maledict.tip.2", "击杀敌人时射出至多三枚碎片，每枚造成 %s 点伤害。", "Kills scatter up to three shards, each dealing %s damage.");
        addLocalized("crown.maledict.tip.3", "吟唱时留下残影，引开追兵 %s 秒。", "Casting leaves a decoy that distracts pursuers for %s s.");
        addLocalized("crown.maledict.tip.4", "施法时自由行走，并抵消一次至多 %s 点摔落伤害。", "Walk freely while casting and prevent up to %s damage from one fall.");
        addLocalized("crown.maledict.tip.5", "抵抗两次击退，每次对附近敌人造成 %s 点反击伤害。", "Resist knockback twice, dealing %s damage to nearby enemies each time.");
        addLocalized("crown.maledict.tip.6", "逐渐抵抗同类伤害，每次最多抵挡 %s 点。", "Adapt to repeated damage of one type, blocking up to %s per hit.");
        addLocalized("crown.maledict.tip.7", "近战命中时释放半径 3 格的光焰，对至多 3 个敌人各造成 %s 点伤害。",
            "Melee hits release a flare that deals %s damage to up to 3 enemies within 3 blocks.");
        addLocalized("crown.maledict.fuel", "自动消耗 1 点灵魂护盾将伤害提高至 %s 点。始终保留 2 点灵魂护盾。",
            "Spend 1 Soul Ward to raise damage to %s. Always keep 2 Soul Ward in reserve.");
        addLocalized("crown.maledict.exalted.0", "擢升时，按实际附加伤害返还部分法力。", "When exalted, bonus damage restores mana.");
        addLocalized("crown.maledict.exalted.1", "擢升时提供庇所，使自己和队友获得伤害吸收。", "When exalted, grant absorption to yourself and nearby allies.");
        addLocalized("crown.maledict.exalted.2", "擢升时，碎片击杀敌人后继续散射，最多三轮。", "When exalted, shard kills trigger up to three waves in total.");
        addLocalized("crown.maledict.exalted.3", "擢升时，残影会移动，继续引开首名攻击它的敌人。", "When exalted, the decoy moves away to lure its first attacker.");
        addLocalized("crown.maledict.exalted.4", "擢升时提供悬停能力。在空中吟唱时按住 %s 即可悬停。", "When exalted, hold %s to hover while casting in midair.");
        addLocalized("crown.maledict.exalted.5", "擢升时，首次反击展开岩环，帮助队友抵抗击退。", "When exalted, the first counter protects allies from knockback.");
        addLocalized("crown.maledict.exalted.6", "擢升时，可同时适应两类伤害。", "When exalted, adapt to two damage types at once.");
        addLocalized("crown.maledict.exalted.7", "擢升时，消耗 2 点灵魂护盾可将半径扩大至 5 格，至多命中 5 个敌人。",
            "When exalted, spend 2 Soul Ward in total to hit up to 5 enemies within 5 blocks.");
        addLocalized("spell.maledict.command_flesh", "驱役血肉", "Command Flesh");
        addLocalized("spell.maledict.command_flesh.stats", "增生者 × %s · 骨孳者 × %s · 10 分钟", "%s Proliferants · %s Ossiferous · 10 min");
        addLocalized("spell.maledict.command_flesh.growth", "随从生命 +%s%% · 攻击 +%s%%", "Summon health +%s%% · Attack +%s%%");
        addLocalized("spell.maledict.command_flesh.guide",
            "唤起增生者与骨孳者，追随你并为你作战。增生者近身挥击，骨孳者在后方发射骨刺。持续 10 分钟，期间再次施法可解散全队。每级多召唤一名随从。等级和法强提高召唤时的生命上限、近战与骨刺伤害。",
            "Raise Proliferants and Ossiferous to follow and defend you. Proliferants strike in melee while Ossiferous fire bone spikes from afar. Lasts 10 minutes. Cast again to dismiss the group. Each level adds one follower. Level and spell power increase maximum health, melee damage and spike damage at summoning.");
        addLocalized("entity.maledict.bound_proliferant", "受役增生者", "Bound Proliferant");
        addLocalized("entity.maledict.bound_ossiferous", "受役骨孳者", "Bound Ossiferous");
        addLocalized("spell.maledict.denial_of_creation", "拒绝凡造", "Denial of Creation");
        addLocalized("spell.maledict.denial_of_creation.stats", "半径 %s 格，静止 %s 秒，首领减半",
                "%s block radius, %s seconds of stasis, halved for bosses");
        addLocalized("spell.maledict.denial_of_creation.defense", "压制 75% 护甲、韧性与魔抗，强化超验法术",
                "Suppresses 75% of armor, toughness and magic resistance. Empowers Transcendence spells.");
        addLocalized("spell.maledict.denial_of_creation.guide",
                "令领域内的敌人与敌方投射物静止。敌人仍会受伤，无法格挡。首领提前恢复行动，防御压制持续至领域消散。析离全额转伤，失律自动积累失稳，崩解共享失稳增长。驱役的生物攻击加快并拦截投射物，弃身时仍可施放超验法术，八重显现暂停计时。",
                "Stops enemies and hostile projectiles. Enemies still take damage and cannot block. Bosses resume moving early but remain weakened. Disjunction transfers all damage, Discord builds instability and Dissolution shares gains. Flesh summons attack faster and intercept shots. Abandon Body permits Transcendence casting and Eightfold Manifestation pauses its timer.");
        addLocalized("spell.maledict.abandon_body", "弃身", "Abandon Body");
        addLocalized("spell.maledict.abandon_body.stats", "消耗 %s 点灵魂护盾，旁观与速度 II 持续 %s 秒",
            "Costs %s Soul Ward. Spectator mode and Speed II last %s seconds.");
        addLocalized("spell.maledict.abandon_body.ward", "灵魂护盾不足，弃身需要 %s 点灵魂护盾。", "Abandon Body requires %s Soul Ward.");
        addLocalized("spell.maledict.abandon_body.guide",
            "消耗 2 点灵魂护盾，立即进入旁观模式并获得速度 II。时间一到，在当前位置恢复原来的游戏模式。卡墙时清除与身体重叠的方块，不产生掉落物。若有方块不能破坏，则保留全部方块，在周围 4×4×4 范围内寻找最近的安全位置。找不到时原地恢复，可能受到挤压伤害。",
            "Spend 2 Soul Ward to enter Spectator mode instantly and gain Speed II. When the spell ends, resume your previous game mode where you are. If trapped in a wall, clear the blocks overlapping your body without drops. If any cannot be broken, leave them intact and seek the nearest safe spot in a 4×4×4 area. If none exists, you return in place and may suffocate.");
        addLocalized("spell.maledict.somatic_discord", "形骸失律", "Somatic Discord");
        addLocalized("spell.maledict.material_dissolution", "凡质崩解", "Material Dissolution");
        addLocalized("effect.maledict.blighted_erosion", "腐枯侵蚀", "Blighted Erosion");
        addLocalized("spell.maledict.erosion.stats", "侵蚀 %s 秒 · 初始失稳 %s · 基础伤害 %s",
            "%ss erosion · %s initial instability · %s base damage");
        addLocalized("spell.maledict.somatic_discord.legendary", "首次崩解后返还 50 点失稳", "The first collapse restores 50 instability.");
        addLocalized("spell.maledict.material_dissolution.legendary", "首次崩解向周围同批目标传播 20 点失稳，最多接收 40 点",
            "First collapse spreads 20 instability to nearby targets of this cast. Each can receive up to 40.");
        addLocalized("spell.maledict.somatic_discord.guide",
            "令准星所指的非友方目标遭受腐枯侵蚀，射程 20 格。移动、攻击、施法与受伤积累失稳。每损失 4 点生命就留下 1 点缺损，上限为基础伤害的两倍。每满 100 点失稳，形骸崩裂，造成基础伤害与积存的缺损。崩解能够破碎灵魂。传说级首次崩解返还 50 点失稳。",
            "Instantly erode a non-allied target within 20 blocks. Movement, attacks, spells and wounds build instability. Every 4 health lost stores 1 point of damage, up to twice the base damage. At 100 instability the body fractures for base plus stored damage. Collapses can shatter souls. At Legendary the first collapse returns 50 instability.");
        addLocalized("spell.maledict.material_dissolution.guide",
            "在 20 格内展开半径 5 格的法阵，使其中的非友方目标遭受腐枯侵蚀。行动与受伤积累失稳，每满 100 点引发崩解，额外造成实际损血的四分之一，额外伤害上限为基础伤害的两倍。崩解能够破碎灵魂。传说级首次崩解向 5 格内同批目标传播 20 点失稳，每个目标最多接收 40 点。",
            "Raise a seal within 20 blocks. Non-allies within 5 blocks suffer Blighted Erosion. Actions and wounds build instability. At 100 the body collapses, adding a quarter of lost health up to twice the base damage. Collapses can shatter souls. At Legendary each first collapse spreads 20 instability within 5 blocks to others marked by this cast, up to 40 per recipient.");
        addLocalized("death.attack.maledict.transcendence", "%1$s的形骸崩解了", "%1$s fell apart");
        addLocalized("death.attack.maledict.somatic_discord", "%1$s的形骸在%2$s面前崩解了", "%1$s came apart before %2$s");
        addLocalized("death.attack.maledict.material_dissolution", "%1$s的形骸被%2$s瓦解了", "%2$s dissolved %1$s");
        addLocalized("spell.maledict.disjunction", "灵肉析离", "Disjunction");
        addLocalized("spell.maledict.disjunction.stats", "转伤 %s%%，持续 %s 秒", "%s%% damage transferred for %s seconds");
        addLocalized("spell.maledict.disjunction.pause", "回响存在期间暂停目标 AI", "Suspends the target’s AI while the echo is active");
        addLocalized("spell.maledict.disjunction.guide",
            "点按施法，锁定准星所指的单个非友方生物（射程 20 格）。吟唱完成后，剥离出一个跟随目标的灵魂回响。任何人攻击回响时，本体都会按比例承受伤害。传说级还会在回响存在期间暂停目标的 AI。",
            "Tap to lock onto a single non-allied creature under your crosshair within 20 blocks. When the cast completes, a Soul Echo separates from the target and follows it. The target takes a share of the damage dealt to its echo by any attacker. At Legendary rarity, the target’s AI is suspended while the echo lasts.");
    }
}
