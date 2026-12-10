package org.brahypno.maledict.client.config;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

import static org.brahypno.maledict.client.config.MaledictConfigScreen.text;

record MaledictConfigValue(ModConfigSpec spec, ModConfigSpec.ConfigValue<?> value) {
    private static final Gson JSON = new Gson();

    Component title() {
        List<String> path = value.getPath();
        String key = path.get(path.size() - 1);
        String parent = path.get(path.size() - 2);
        return switch (parent) {
            case "upgradeCostCoefficients", "upgradeCostExponents" ->
                    text("option." + parent, text("spirit." + key));
            case "infrared", "incursusRift" -> text("option." + parent + "." + key);
            default -> text("option." + key);
        };
    }

    ModConfigSpec.ValueSpec rules() {
        return spec.getSpec().get(value.getPath());
    }

    Component timing() {
        if (rules().restartType() == ModConfigSpec.RestartType.WORLD) {
            return text("timing.worldRestart");
        }
        return switch (String.join(".", value.getPath())) {
            case "incursusBlade.demiurge.baseMaxHealth", "incursusBlade.firstVicissitude.baseMaxHealth",
                    "incursusBlade.demiurge.pillarHealth" -> text("timing.spawn");
            case "incursusBlade.baronCeremonialStaff.speedBonus" -> text("timing.reequip");
            default -> Component.empty();
        };
    }

    Component description() {
        return switch (String.join(".", value.getPath())) {
            case "incursusBlade.demiurge.baseMaxHealth" -> text("hint.demiurgeHealth");
            case "incursusBlade.firstVicissitude.baseMaxHealth" -> text("hint.vicissitudeHealth");
            case "incursusBlade.firstVicissitude.baseDamageCapFraction" -> text("hint.vicissitudeCap");
            case "incursusBlade.demiurge.baseDamageCapFraction" -> text("hint.capFraction");
            case "incursusBlade.demiurge.incomingDamage.scaleWithWorldDifficulty",
                    "incursusBlade.firstVicissitude.incomingDamage.scaleWithWorldDifficulty" -> text("hint.capDifficulty");
            default -> Component.empty();
        };
    }

    Component label(Object current) {
        if (current instanceof Boolean enabled) {
            return Component.translatable(enabled ? "options.on" : "options.off");
        }
        if (current instanceof Enum<?> mode) {
            return text("mode." + mode.name());
        }
        return Component.literal(inputText(current));
    }

    String inputText(Object current) {
        return current instanceof List<?> ? JSON.toJson(current) : current.toString();
    }

    Component inputHint() {
        if (value.getDefault() instanceof List<?>) {
            return text(value.getPath().contains("upgradeCostExponents") ? "input.exponent" : "input.projectiles");
        }
        var range = rules().getRange();
        return range == null ? Component.empty() : text("input.range", range.getMin(), range.getMax());
    }

    Object parse(String input) {
        Object defaultValue = value.getDefault();
        String trimmed = input.trim();
        if (defaultValue instanceof Integer) {
            return Integer.valueOf(trimmed);
        }
        if (defaultValue instanceof Double) {
            return finiteNumber(trimmed);
        }
        if (value.getPath().contains("upgradeCostExponents")) {
            if (!trimmed.startsWith("[")) {
                return finiteNumber(trimmed);
            }
            List<Number> curve = new ArrayList<>();
            for (JsonElement element : JsonParser.parseString(trimmed).getAsJsonArray()) {
                if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
                    throw new IllegalArgumentException("Expected a number");
                }
                curve.add(finiteNumber(element.getAsString()));
            }
            // Store the breakpoint as an integer just as the TOML defaults do.
            if (curve.size() == 3 && rules().test(curve)) {
                curve.set(1, curve.get(1).intValue());
            }
            return curve;
        }
        List<String> projectiles = new ArrayList<>();
        for (JsonElement element : JsonParser.parseString(trimmed).getAsJsonArray()) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Expected an entity override");
            }
            projectiles.add(element.getAsString());
        }
        return projectiles;
    }

    private static double finiteNumber(String input) {
        double number = Double.parseDouble(input);
        if (!Double.isFinite(number)) {
            throw new IllegalArgumentException("Expected a finite number");
        }
        return number;
    }

    @SuppressWarnings("unchecked")
    void save(Object updated) {
        var writable = (ModConfigSpec.ConfigValue<Object>) value;
        Object previous = writable.get();
        if (previous.equals(updated)) {
            return;
        }
        writable.set(updated);
        try {
            spec.save();
        } catch (RuntimeException failure) {
            writable.set(previous);
            throw failure;
        }
    }
}
