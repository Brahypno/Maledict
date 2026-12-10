package org.brahypno.maledict.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import com.electronwill.nightconfig.core.UnmodifiableCommentedConfig;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Moves formerly nested sections before NeoForge removes keys outside the current spec. */
record IncursusConfigMigration(ModConfigSpec delegate) implements IConfigSpec {
    private static final List<String> LEGACY_SECTIONS = List.of(
            "ageOfEnlightenment", "soulbinding", "aufhebenLightward", "baronCeremonialStaff",
            "emperorInTheEggshell", "lumenfall", "firstVicissitude", "demiurge");

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public void validateSpec(ModConfig config) {
        delegate.validateSpec(config);
    }

    @Override
    public boolean isCorrect(UnmodifiableCommentedConfig config) {
        return delegate.isCorrect(config);
    }

    @Override
    public void correct(CommentedConfig config) {
        moveLegacySections(config);
        delegate.correct(config);
    }

    @Override
    public void acceptConfig(@Nullable ILoadedConfig config) {
        // FML can copy a defaultconfigs template straight to acceptConfig without correcting it first.
        if (config != null && moveLegacySections(config.config())) {
            delegate.correct(config.config());
            delegate.acceptConfig(config);
            config.save();
        } else {
            delegate.acceptConfig(config);
        }
    }

    private static boolean moveLegacySections(CommentedConfig config) {
        if (!(config.get("incursusBlade") instanceof CommentedConfig blade)) {
            return false;
        }
        boolean moved = false;
        for (String section : LEGACY_SECTIONS) {
            if (moveSection(config, blade, section)) {
                moved = true;
            }
        }
        return moved;
    }

    private static boolean moveSection(CommentedConfig config, CommentedConfig blade, String key) {
        if (!(blade.get(key) instanceof CommentedConfig legacy)) {
            return false;
        }
        if (config.get(key) instanceof CommentedConfig current) {
            fillMissingValues(current, legacy);
        } else {
            config.set(key, legacy);
        }
        blade.remove(key);
        return true;
    }

    private static void fillMissingValues(CommentedConfig current, CommentedConfig legacy) {
        for (var entry : legacy.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (!current.contains(key)) {
                current.set(key, value);
            } else if (value instanceof CommentedConfig legacyChild
                    && current.get(key) instanceof CommentedConfig currentChild) {
                fillMissingValues(currentChild, legacyChild);
            }
        }
    }
}
