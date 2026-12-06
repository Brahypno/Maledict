package org.brahypno.maledict.client.config;

import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

import static org.brahypno.maledict.client.config.MaledictConfigScreen.text;

final class MaledictConfigEditScreen extends Screen {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Screen parent;
    private final MaledictConfigValue setting;
    private Object selected;
    private String input;
    private Component error = Component.empty();
    private MultiLineLabel description;
    private MultiLineLabel hint;
    private MultiLineLabel timing;
    private int controlY;
    private Button toggle;
    private EditBox editBox;

    MaledictConfigEditScreen(Screen parent, MaledictConfigValue setting) {
        super(setting.title());
        this.parent = parent;
        this.setting = setting;
        this.selected = setting.value().get();
        this.input = setting.inputText(selected);
    }

    @Override
    protected void init() {
        int editorWidth = Math.min(320, width - 28);
        description = MultiLineLabel.create(font, setting.description(), width - 28);
        hint = MultiLineLabel.create(font, setting.inputHint(), width - 28);
        timing = MultiLineLabel.create(font, setting.timing(), width - 28);
        controlY = Math.max(height / 2 - 14, 41 + (description.getLineCount() + hint.getLineCount()) * 10);
        if (selected instanceof Boolean || selected instanceof Enum<?>) {
            toggle = addRenderableWidget(Button.builder(setting.label(selected), button -> {
                if (selected instanceof Boolean enabled) {
                    selected = !enabled;
                } else if (selected instanceof Enum<?> mode) {
                    var modes = mode.getDeclaringClass().getEnumConstants();
                    selected = modes[(mode.ordinal() + 1) % modes.length];
                }
                button.setMessage(setting.label(selected));
            }).bounds((width - editorWidth) / 2, controlY, editorWidth, 20).build());
        } else {
            editBox = addRenderableWidget(new EditBox(font, (width - editorWidth) / 2, controlY, editorWidth, 20, title));
            editBox.setMaxLength(Math.max(32_767, input.length()));
            editBox.setValue(input);
            editBox.setResponder(value -> input = value);
            setInitialFocus(editBox);
        }
        int bottom = height - 29;
        int buttonWidth = Math.min(100, (width - 28) / 3);
        int left = (width - 3 * buttonWidth - 12) / 2;
        addRenderableWidget(Button.builder(text("reset"), button -> reset())
                .bounds(left, bottom, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(text("save"), button -> save())
                .bounds(left + buttonWidth + 6, bottom, buttonWidth, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(left + 2 * buttonWidth + 12, bottom, buttonWidth, 20).build());
    }

    private void reset() {
        selected = setting.value().getDefault();
        if (editBox != null) {
            editBox.setValue(setting.inputText(selected));
        } else {
            toggle.setMessage(setting.label(selected));
        }
        error = Component.empty();
    }

    private void save() {
        Object updated;
        try {
            updated = editBox == null ? selected : setting.parse(input);
            if (!setting.rules().test(updated)) {
                error = text("error.invalid");
                return;
            }
        } catch (RuntimeException invalid) {
            error = text("error.invalid");
            return;
        }
        try {
            setting.save(updated);
        } catch (RuntimeException failure) {
            LOGGER.error("Could not save Maledict config value {}", setting.value().getPath(), failure);
            error = text("error.save");
            return;
        }
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xFFFFFF);
        description.renderCentered(graphics, width / 2, 33, 10, 0xD0D0D0);
        hint.renderCentered(graphics, width / 2, 33 + description.getLineCount() * 10, 10, 0xB0B0B0);
        timing.renderCentered(graphics, width / 2, controlY + 27, 10, 0xE8CC82);
        graphics.drawCenteredString(font, error, width / 2, height - 43, 0xFF7777);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
