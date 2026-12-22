package org.brahypno.maledict.client.item.codex;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.MalumMod;
import com.sammy.malum.client.screen.codex.BookEntry;
import com.sammy.malum.client.screen.codex.PlacedBookEntry;
import com.sammy.malum.client.screen.codex.PlacedBookEntryBuilder;
import com.sammy.malum.client.screen.codex.WidgetDesign;
import com.sammy.malum.client.screen.codex.WidgetDesignType;
import com.sammy.malum.client.screen.codex.objects.progression.ProgressionEntryObject;
import com.sammy.malum.client.screen.codex.objects.progression.ScreenOpenerObject;
import com.sammy.malum.client.screen.codex.pages.CyclingPage;
import com.sammy.malum.client.screen.codex.pages.recipe.SpiritInfusionPage;
import com.sammy.malum.client.screen.codex.pages.recipe.SpiritRiteRecipePage;
import com.sammy.malum.client.screen.codex.pages.recipe.vanilla.SmeltingPage;
import com.sammy.malum.client.screen.codex.pages.recipe.vanilla.CraftingPage;
import com.sammy.malum.client.screen.codex.pages.text.HeadlineTextItemPage;
import com.sammy.malum.client.screen.codex.pages.text.HeadlineTextPage;
import com.sammy.malum.client.screen.codex.pages.text.SpiritRiteTextPage;
import com.sammy.malum.client.screen.codex.pages.text.TextPage;
import com.sammy.malum.client.screen.codex.pages.text.WeepingWellTextPage;
import com.sammy.malum.client.screen.codex.screens.progression.AbstractProgressionCodexScreen;
import com.sammy.malum.client.screen.codex.screens.progression.ArcanaProgressionScreen;
import com.sammy.malum.client.screen.codex.screens.progression.ProgressionScreenHolder;
import com.sammy.malum.registry.common.MalumSoundEvents;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictRites;

import java.awt.Color;
import java.util.function.Consumer;

/**
 * The Lightfall Codex's own page. The Blighted Star entry (the Weeping Wither page) has moved
 * here from the Void book. The two nodes below it return to the Arcana and Void views.
 *
 * <p>与 1.20.1 的两点结构差异（1.8.2 的骨架决定的，不是取舍）：
 * <ul>
 *   <li>条目表就是基类的 {@code entries} 字段，由 {@code setupEntries()} 在基类构造器里填；
 *       1.20.1 是子类自建一个 {@code List} 再从 {@link #getEntries()} 交回去。</li>
 *   <li>「打开时停在哪一条」不再是覆盖 {@code setupObjects()} 去 {@code faceObject(get(0))}
 *       ——基类在 {@code setupObjects()} 之后还会调 {@code faceOrigin()}，那个覆写会被覆盖掉。
 *       1.8.2 的做法是给该条目的控件打 {@code setOrigin()}，据此把腐枯凋灵设为原点。</li>
 * </ul>
 */
public final class LightfallCodexScreen extends AbstractProgressionCodexScreen {
    public static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            Maledict.MODID, "textures/gui/book/lightfall_background.png");

    /**
     * 屏幕持有者。构造器只能交给 {@link ProgressionScreenHolder}（它才懒建实例），
     * 不能在静态初始化里直接 {@code new} 本屏幕——那样会在类初始化阶段就构造屏幕。
     */
    static final ProgressionScreenHolder<LightfallCodexScreen> SCREEN =
            new ProgressionScreenHolder<>(LightfallCodexScreen::new, MalumSoundEvents.ARCANA_TRANSITION_NORMAL);

    private static final String WEEPING_WITHER = "void.maledict.weeping_wither";
    private static final String LOVER_AXE_ENTRY = "void.maledict.lover_axe";
    private static final String AUFHEBEN_ARMOR_ENTRY = "void.maledict.aufheben_lightward";

    /**
     * 拘魂仪式位于腐枯凋灵条目的右上方。首页始终可读，配方与仪式细节在习得拘魂后解锁。
     *
     * <p>1.8.2 里两半是两条独立注册的仪式（{@code corrupted_maledict_soulbinding_rite} /
     * {@code maledict_soulbinding_rite}），1.20.1 那条「一条仪式两套木头」的写法不存在了；
     * 因此也不再需要 {@code SoulwoodSpiritRiteRecipePage}——配方页的辉光改由仪式自己的
     * {@code isCorrupted()} 决定，两条仪式各说各的。
     */
    private static final String SOULBINDING_RITE_ENTRY = "void.maledict.soulbinding_rite";
    private static final int SOULBINDING_RITE_X = 1;
    private static final int SOULBINDING_RITE_Y = 8;

    /**
     * 扬弃逐光盔甲 (4,12)，坐标与 1.20.1 相同。
     */
    private static final int AUFHEBEN_ARMOR_X = 4;
    private static final int AUFHEBEN_ARMOR_Y = 12;

    private static final String LUMENFALL_BISMUTH_ENTRY = "void.maledict.lumenfall_bismuth";
    private static final int LUMENFALL_BISMUTH_X = 2;
    private static final int LUMENFALL_BISMUTH_Y = 3;
    private static final String EUTECTIC_ENTRY = "void.maledict.refracted_lead_bismuth_eutectic";
    private static final int EUTECTIC_X = 3;
    private static final int EUTECTIC_Y = 9;

    private static final String SOUL_BACK = "chronicles_of_the_soul";
    private static final String VOID_BACK = "chronicles_of_the_void";
    private static final ResourceLocation SOUL_ICON =
            MalumMod.malumPath("textures/gui/book/icons/arcana_button.png");
    private static final ResourceLocation VOID_ICON =
            MalumMod.malumPath("textures/gui/book/icons/void_button.png");

    private boolean showingSoulbindingDetails = LightfallCodex.knowsSoulbinding();

    private LightfallCodexScreen() {
        super(MalumSoundEvents.ARCANA_SWEETENER_NORMAL, 1024, 2560);
    }

    public static LightfallCodexScreen getScreenInstance() {
        return SCREEN.getScreen();
    }

    public static void openCodexViaItem() {
        LightfallCodex.rememberView(LightfallCodex.View.LIGHTFALL);
        // false：这一页不是虚空之书，1.20.1 也没给它设 isVoidTouched。
        LightfallCodex.withoutBecomingMalumsMostRecent(() -> SCREEN.openCodexViaItem(false));
    }

    @Override
    public void init() {
        super.init();
        boolean knowsSoulbinding = LightfallCodex.knowsSoulbinding();
        if (showingSoulbindingDetails != knowsSoulbinding) {
            entries.replaceAll(entry -> SOULBINDING_RITE_ENTRY.equals(entry.identifier)
                    ? buildSoulbindingRite() : entry);
            setupObjects();
            showingSoulbindingDetails = knowsSoulbinding;
        }
    }

    @Override
    public Color getOutlineColor() {
        // 1.20.1 没有描边色的概念（1.8.2 才有），沿用奥秘全典那一支的颜色。
        return ArcanaProgressionScreen.OUTLINE_COLOR;
    }

    @Override
    public void renderBackground(PoseStack poseStack) {
        renderBackground(poseStack, BACKGROUND, 0.2F, 0.4F);
    }

    @Override
    public void setupEntries() {
        // 这里只能碰基类的 entries 字段：此刻子类的实例字段还没初始化。
        entries.add(buildWeepingWither());
        entries.add(buildPitchBlackTower());
        entries.add(buildSoulbindingRite());
        entries.add(buildAufhebenArmor());
        entries.add(buildLumenfallBismuth());
        entries.add(buildEutectic());
        entries.add(buildUmbralGlass());
        entries.add(buildBlightedBeacon());
        entries.add(buildAshenSulfur());
        entries.add(buildGloamAntimony());
        entries.add(buildLoverAxe());
        entries.add(buildLumenfallBismuthStudy());
        entries.add(buildCankerbringer());
        entries.add(buildBack(SOUL_BACK, 0, 1, SOUL_ICON,
                              WidgetDesignType.GRAND.createDesign(
                                      WidgetDesignType.FrameType.SOULWOOD, WidgetDesignType.FillingType.DARK),
                              LightfallArcanaScreen.SCREEN));
        entries.add(buildBack(VOID_BACK, 0, 0, VOID_ICON,
                              WidgetDesignType.GRAND.createDesign(
                                      WidgetDesignType.FrameType.RUNEWOOD, WidgetDesignType.FillingType.DARK),
                              LightfallVoidScreen.SCREEN));
    }

    /**
     * 腐枯凋灵：原来在虚空之书里，搬到本页 (0,10) 并设为原点——打开法典就停在它上面，
     * 下方紧跟着两枚回程节点。1.20.1 用 {@code faceObject(bookObjectHandler.get(0))} 达到同样效果。
     */
    private PlacedBookEntry buildWeepingWither() {
        PlacedBookEntryBuilder builder = BookEntry.create(WEEPING_WITHER, 0, 10);
        builder.configureWidget(soulwood().andThen(ProgressionEntryObject::setOrigin)
                                             .andThen(widget -> widget.setIcon(MaledictItems.BLIGHTED_STAR)));
        builder.addPage(new HeadlineTextPage(WEEPING_WITHER, WEEPING_WITHER + ".1"));
        builder.addPage(new TextPage(WEEPING_WITHER + ".2"));
        builder.addPage(new TextPage(WEEPING_WITHER + ".summoning"));
        builder.addPage(SpiritInfusionPage.fromOutput(MaledictItems.CRYING_TAINTED_ROCK.get()));
        builder.addPage(SpiritInfusionPage.fromOutput(MaledictItems.CRYING_TWISTED_ROCK.get()));
        builder.addPage(SpiritInfusionPage.fromOutput(MaledictItems.BLIGHTED_WITHER_SKULL.get()));
        return builder.build();
    }

    private PlacedBookEntry buildSoulbindingRite() {
        PlacedBookEntryBuilder builder = BookEntry.create(
                SOULBINDING_RITE_ENTRY, SOULBINDING_RITE_X, SOULBINDING_RITE_Y);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(MaledictItems.SOULBINDING_SEAL)));
        builder.addPage(new HeadlineTextPage(SOULBINDING_RITE_ENTRY, SOULBINDING_RITE_ENTRY + ".1"));
        if (!LightfallCodex.knowsSoulbinding()) {
            return builder.build();
        }
        builder.addPage(SpiritInfusionPage.fromOutput(MaledictItems.SOULBINDING_SEAL.get()));
        // 灵魂木（腐化）半：附加封印。仪式页正文与配方页的辉光都取自这项仪式本身。
        builder.addPage(new SpiritRiteTextPage(
                MaledictRites.holder(MaledictRites.CORRUPTED_SOULBINDING.get())));
        builder.addPage(new SpiritRiteRecipePage(
                MaledictRites.holder(MaledictRites.CORRUPTED_SOULBINDING.get())));
        // 符文木（天然）半：解除封印，精魂与封印都不返还。
        builder.addPage(new SpiritRiteTextPage(
                MaledictRites.holder(MaledictRites.SOULBINDING.get())));
        builder.addPage(new SpiritRiteRecipePage(
                MaledictRites.holder(MaledictRites.SOULBINDING.get())));
        return builder.build();
    }

    private PlacedBookEntry buildPitchBlackTower() {
        String entry = "void.maledict.pitch_black_tower";
        var tower = MaledictItems.PITCH_BLACK_TOWER;
        PlacedBookEntryBuilder builder = BookEntry.create(entry, -1, 12);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(tower)));
        builder.addPage(new HeadlineTextPage(entry, entry + ".1"));
        builder.addPage(new TextPage(entry + ".2"));
        builder.addPage(new TextPage(entry + ".3"));
        builder.addPage(SpiritInfusionPage.fromOutput(tower.get()));
        return builder.build();
    }

    /**
     * 扬弃逐光盔甲：四件共用一张翻页配方页，写法与 Malum 的恶念要塞盔甲一致。
     */
    private PlacedBookEntry buildAufhebenArmor() {
        PlacedBookEntryBuilder builder = BookEntry.create(
                AUFHEBEN_ARMOR_ENTRY, AUFHEBEN_ARMOR_X, AUFHEBEN_ARMOR_Y);
        builder.configureWidget(
                soulwood().andThen(widget -> widget.setIcon(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET)));
        builder.addPage(new HeadlineTextItemPage(
                AUFHEBEN_ARMOR_ENTRY,
                AUFHEBEN_ARMOR_ENTRY + ".1",
                MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get()));
        builder.addPage(new TextPage(AUFHEBEN_ARMOR_ENTRY + ".2"));
        builder.addPage(new TextPage(AUFHEBEN_ARMOR_ENTRY + ".3"));
        builder.addPage(new TextPage(AUFHEBEN_ARMOR_ENTRY + ".4"));
        builder.addPage(new TextPage(AUFHEBEN_ARMOR_ENTRY + ".5"));
        builder.addPage(new CyclingPage(
                SpiritInfusionPage.fromOutput(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get()),
                SpiritInfusionPage.fromOutput(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get()),
                SpiritInfusionPage.fromOutput(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get()),
                SpiritInfusionPage.fromOutput(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get())));
        return builder.build();
    }

    private PlacedBookEntry buildLumenfallBismuth() {
        PlacedBookEntryBuilder builder = BookEntry.create(
                LUMENFALL_BISMUTH_ENTRY, LUMENFALL_BISMUTH_X, LUMENFALL_BISMUTH_Y);
        builder.configureWidget(
                soulwood().andThen(widget -> widget.setIcon(MaledictItems.LUMENFALL_BISMUTH_INGOT)));
        builder.addPage(new HeadlineTextItemPage(
                LUMENFALL_BISMUTH_ENTRY,
                LUMENFALL_BISMUTH_ENTRY + ".1",
                MaledictItems.LUMENFALL_BISMUTH_INGOT.get()));
        builder.addPage(new TextPage(LUMENFALL_BISMUTH_ENTRY + ".2"));
        builder.addPage(new TextPage(LUMENFALL_BISMUTH_ENTRY + ".3"));
        builder.addPage(new SmeltingPage(
                MaledictItems.LUMENFALL_BISMUTH_ORE.get(),
                MaledictItems.LUMENFALL_BISMUTH_INGOT.get()));
        return builder.build();
    }

    private PlacedBookEntry buildLumenfallBismuthStudy() {
        String key = "void.maledict.lumenfall_bismuth_study";
        PlacedBookEntryBuilder builder = BookEntry.create(key, 3, 4);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(MaledictItems.LUMENFALL_BISMUTH_BLOCK)));
        builder.addPage(new WeepingWellTextPage(key, key + ".1", MaledictItems.LUMENFALL_BISMUTH_INGOT.get()));
        builder.addPage(new TextPage(key + ".2"));
        builder.addPage(CraftingPage.fullPage(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get(),
                                              MaledictItems.LUMENFALL_BISMUTH_INGOT.get()));
        return builder.build();
    }

    private PlacedBookEntry buildCankerbringer() {
        String key = "void.maledict.cankerbringer";
        PlacedBookEntryBuilder builder = BookEntry.create(key, 4, 6);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(MaledictItems.CANKERBRINGER)));
        builder.addPage(new WeepingWellTextPage(key, key + ".1", MaledictItems.CANKERBRINGER.get()));
        builder.addPage(new TextPage(key + ".2"));
        builder.addPage(SpiritInfusionPage.fromOutput(MaledictItems.CANKERBRINGER.get()));
        builder.addPage(new CraftingPage(
                new net.minecraft.world.item.ItemStack(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get(), 9),
                new net.minecraft.world.item.ItemStack(com.sammy.malum.registry.common.item.MalumItems.FUSED_CONSCIOUSNESS.get())));
        return builder.build();
    }

    private PlacedBookEntry buildEutectic() {
        PlacedBookEntryBuilder builder = BookEntry.create(EUTECTIC_ENTRY, EUTECTIC_X, EUTECTIC_Y);
        builder.configureWidget(soulwood().andThen(
                widget -> widget.setIcon(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC)));
        builder.addPage(new HeadlineTextPage(EUTECTIC_ENTRY, EUTECTIC_ENTRY + ".1"));
        builder.addPage(new TextPage(EUTECTIC_ENTRY + ".2"));
        builder.addPage(new TextPage(EUTECTIC_ENTRY + ".3"));
        builder.addPage(SpiritInfusionPage.fromOutput(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get()));
        return builder.build();
    }

    private PlacedBookEntry buildUmbralGlass() {
        String entry = "void.maledict.umbral_spirited_glass";
        var glass = MaledictItems.UMBRAL_SPIRITED_GLASS;
        PlacedBookEntryBuilder builder = BookEntry.create(entry, -2, 4);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(glass)));
        builder.addPage(new HeadlineTextPage(entry, entry + ".1"));
        builder.addPage(SpiritInfusionPage.fromOutput(glass.get()));
        return builder.build();
    }

    private PlacedBookEntry buildBlightedBeacon() {
        String entry = "void.maledict.blighted_beacon";
        var beacon = MaledictItems.BLIGHTED_BEACON;
        PlacedBookEntryBuilder builder = BookEntry.create(entry, -6, 12);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(beacon)));
        builder.addPage(new HeadlineTextPage(entry, entry + ".1"));
        builder.addPage(new TextPage(entry + ".2"));
        builder.addPage(new TextPage(entry + ".3"));
        var glass = MaledictItems.UMBRAL_SPIRITED_GLASS.get();
        var obsidian = net.minecraft.world.item.Items.CRYING_OBSIDIAN;
        builder.addPage(new CraftingPage(beacon.get(), glass, glass, glass,
                glass, MaledictItems.BLIGHTED_STAR.get(), glass, obsidian, obsidian, obsidian));
        return builder.build();
    }

    private PlacedBookEntry buildAshenSulfur() {
        String entry = "void.maledict.ashen_sulfur";
        var sulfur = MaledictItems.ASHEN_SULFUR;
        PlacedBookEntryBuilder builder = BookEntry.create(entry, -1, 5);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(sulfur)));
        builder.addPage(new HeadlineTextItemPage(entry, entry + ".1", sulfur.get()));
        builder.addPage(new TextPage(entry + ".2"));
        return builder.build();
    }

    private PlacedBookEntry buildGloamAntimony() {
        String entry = "void.maledict.gloam_antimony";
        var antimony = MaledictItems.GLOAM_ANTIMONY;
        PlacedBookEntryBuilder builder = BookEntry.create(entry, 0, 4);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(antimony)));
        builder.addPage(new HeadlineTextItemPage(entry, entry + ".1", antimony.get()));
        builder.addPage(new TextPage(entry + ".2"));
        return builder.build();
    }

    private PlacedBookEntry buildLoverAxe() {
        PlacedBookEntryBuilder builder = BookEntry.create(LOVER_AXE_ENTRY, 2, 10);
        builder.configureWidget(soulwood().andThen(widget -> widget.setIcon(MaledictItems.LOVER_AXE)));
        builder.addPage(new HeadlineTextItemPage(LOVER_AXE_ENTRY, LOVER_AXE_ENTRY + ".1", MaledictItems.LOVER_AXE.get()));
        builder.addPage(SpiritInfusionPage.fromOutput(MaledictItems.LOVER_AXE.get()));
        return builder.build();
    }

    /**
     * 回程节点：1.8.2 的 {@link ScreenOpenerObject} 收的是目标屏幕的持有者（1.20.1 收 Runnable），
     * 所以这里直接传目标视野的 {@code SCREEN}，跳转一律走它自己的 {@code openCodexViaTransition()}。
     * 跳转会把 Malum 的 {@code mostRecentScreen} 改写成目标持有者，因此都包一层
     * {@link MaledictScreenOpener}，跳完再还回去。
     */
    private PlacedBookEntry buildBack(
            String identifier, int x, int y, ResourceLocation icon,
            WidgetDesign design, ProgressionScreenHolder<?> destination) {
        PlacedBookEntryBuilder builder = BookEntry.create(identifier, x, y);
        builder.setWidgetSupplier((entry, posX, posY) ->
                new MaledictScreenOpener(entry, posX, posY, destination, icon, null));
        builder.configureWidget(widget -> widget.setDesign(design));
        return builder.build();
    }

    /** 灵魂木、纸底：1.20.1 的 {@code BookWidgetStyle.SOULWOOD}。 */
    private static Consumer<ProgressionEntryObject> soulwood() {
        return widget -> widget.setDesign(WidgetDesignType.DEFAULT.createDesign(
                WidgetDesignType.FrameType.SOULWOOD, WidgetDesignType.FillingType.PAPER));
    }
}
