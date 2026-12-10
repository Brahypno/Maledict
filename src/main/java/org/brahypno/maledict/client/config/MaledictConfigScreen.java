package org.brahypno.maledict.client.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.brahypno.maledict.config.MaledictConfig;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/** Local configuration opened from NeoForge's Mods screen. */
public final class MaledictConfigScreen extends Screen {
    static final String PREFIX = "maledict.config.";
    private static final int ROW_HEIGHT = 24;
    private static final List<String> INCURSUS_SPIRITS =
            List.of("earthen", "aqueous", "arcane", "aerial", "sacred", "infernal", "eldritch", "wicked");
    private final Screen parent;
    private final List<Row> rows;
    private final boolean showingLocalNotice;
    private int page;

    public MaledictConfigScreen(Screen parent) {
        this(parent, text("title"), List.of(
                category("items", MaledictConfig.COMMON_SPEC,
                        "hangmanFool", "starwaterReflection", "pitchBlackTower", "incursusBlade",
                        "incursusBlade.ageOfEnlightenment", "incursusBlade.aufhebenLightward",
                        "incursusBlade.baronCeremonialStaff", "incursusBlade.emperorInTheEggshell",
                        "incursusBlade.lumenfall", "incursusBlade.soulbinding", "gloamAntimony"),
                category("creatures", MaledictConfig.COMMON_SPEC, "incursusBlade.demiurge", "incursusBlade.firstVicissitude"),
                category("client", MaledictConfig.CLIENT_SPEC, "firstVicissitude", "incursusRift", "infrared")), false);
    }

    private MaledictConfigScreen(Screen parent, Component title, List<Row> rows, boolean showingLocalNotice) {
        super(title);
        this.parent = parent;
        this.rows = rows;
        this.showingLocalNotice = showingLocalNotice;
    }

    private static Row category(String key, ModConfigSpec spec, String... groups) {
        Component title = text("category." + key);
        return new Row(title, screen -> {
            List<Row> groupRows = List.of(groups).stream().map(group -> group(spec, group)).toList();
            screen.minecraft.setScreen(new MaledictConfigScreen(screen, title, groupRows, spec == MaledictConfig.COMMON_SPEC));
        });
    }

    private static Row group(ModConfigSpec spec, String path) {
        List<String> segments = List.of(path.split("\\."));
        Component title = groupName(segments.get(segments.size() - 1));
        return new Row(title, screen -> {
            UnmodifiableConfig values = spec.getValues().get(segments);
            var entries = path.equals("incursusBlade") ? incursusRows(spec, values) : rows(spec, values);
            screen.minecraft.setScreen(new MaledictConfigScreen(screen, title, entries, false));
        });
    }

    private static List<Row> incursusRows(ModConfigSpec spec, UnmodifiableConfig values) {
        List<Row> rows = new ArrayList<>();
        for (String spirit : INCURSUS_SPIRITS) {
            if (spirit.equals("aerial")) {
                rows.add(row(spec, "aerialPotionEffectsOnly", values.get("aerialPotionEffectsOnly")));
            }
            rows.add(row(spec, spirit, values.get(List.of("upgradeCostCoefficients", spirit))));
            rows.add(row(spec, spirit, values.get(List.of("upgradeCostExponents", spirit))));
        }
        return rows;
    }

    private static List<Row> rows(ModConfigSpec spec, UnmodifiableConfig section) {
        return section.entrySet().stream().sorted(Comparator.comparing(UnmodifiableConfig.Entry::getKey))
                .map(entry -> row(spec, entry.getKey(), entry.getValue())).toList();
    }

    private static Row row(ModConfigSpec spec, String key, Object entry) {
        if (entry instanceof UnmodifiableConfig section) {
            Component title = groupName(key);
            return new Row(title, screen -> {
                screen.minecraft.setScreen(new MaledictConfigScreen(screen, title, rows(spec, section), false));
            });
        }
        ModConfigSpec.ConfigValue<?> value = (ModConfigSpec.ConfigValue<?>) entry;
        var setting = new MaledictConfigValue(spec, value);
        return new Row(setting.title(), screen -> screen.minecraft.setScreen(new MaledictConfigEditScreen(screen, setting))) {
            @Override
            void configure(Button button) {
                button.active = spec.isLoaded();
                Component current = spec.isLoaded() ? setting.label(value.get()) : text("unavailable");
                button.setTooltip(Tooltip.create(text("current", current)));
            }
        };
    }

    private static Component groupName(String key) {
        return text("group." + key);
    }

    static Component text(String key, Object... arguments) {
        return Component.translatable(PREFIX + key, arguments);
    }

    @Override
    protected void init() {
        int top = showingLocalNotice ? 39 + localNotice().getLineCount() * 10 : 39;
        int perPage = Math.max(1, (height - top - 37) / ROW_HEIGHT);
        int lastPage = Math.max(0, (rows.size() - 1) / perPage);
        page = Math.min(page, lastPage);
        int buttonWidth = Math.min(320, width - 28);
        for (int offset = 0; offset < perPage && page * perPage + offset < rows.size(); offset++) {
            Row row = rows.get(page * perPage + offset);
            Button button = addRenderableWidget(Button.builder(row.title, click -> row.open.accept(this))
                    .bounds((width - buttonWidth) / 2, top + offset * ROW_HEIGHT, buttonWidth, 20).build());
            row.configure(button);
        }
        int bottom = height - 29;
        addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, button -> onClose())
                .bounds(width / 2 - 50, bottom, 100, 20).build());
        if (lastPage > 0) {
            addRenderableWidget(Button.builder(text("previous"), button -> setPage(page - 1))
                    .bounds(width / 2 - 123, bottom, 67, 20).build()).active = page > 0;
            addRenderableWidget(Button.builder(text("next"), button -> setPage(page + 1))
                    .bounds(width / 2 + 56, bottom, 67, 20).build()).active = page < lastPage;
        }
    }

    private void setPage(int page) {
        this.page = page;
        rebuildWidgets();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xFFFFFF);
        if (showingLocalNotice) {
            localNotice().renderCentered(graphics, width / 2, 32, 10, 0xB0B0B0);
        }
    }

    private MultiLineLabel localNotice() {
        return MultiLineLabel.create(font, text("local"), width - 28);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private static class Row {
        private final Component title;
        private final Consumer<MaledictConfigScreen> open;

        private Row(Component title, Consumer<MaledictConfigScreen> open) {
            this.title = title;
            this.open = open;
        }

        void configure(Button button) {
        }
    }
}
