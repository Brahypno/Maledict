package org.brahypno.maledict.common.impetus;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import java.util.Set;

record MineralProfile(ResourceLocation id, ResourceLocation tag, int priority, int materialCost,
                      int infusion, int focusing, int time, int damage, int count, int repair) {
    static final MineralProfile DEFAULT = new MineralProfile(null, null, 0, 6, 8, 2, 900, 2, 3, 16);

    static MineralProfile parse(ResourceLocation id, JsonObject json) {
        check(json, "ingredient", "priority", "infusion", "focusing", "repair");
        var ingredient = GsonHelper.getAsJsonObject(json, "ingredient");
        check(ingredient, "tag");
        var infusion = GsonHelper.getAsJsonObject(json, "infusion", new JsonObject());
        var focusing = GsonHelper.getAsJsonObject(json, "focusing", new JsonObject());
        var repair = GsonHelper.getAsJsonObject(json, "repair", new JsonObject());
        check(infusion, "material_cost_multiplier", "spirit_cost_multiplier");
        check(focusing, "spirit_cost_multiplier", "duration_multiplier", "durability_cost_multiplier", "output_count");
        check(repair, "spirit_cost_multiplier");
        return new MineralProfile(id, ResourceLocation.parse(GsonHelper.getAsString(ingredient, "tag")),
                GsonHelper.getAsInt(json, "priority", 0),
                cost(infusion, "material_cost_multiplier", 6, 64, 1),
                cost(infusion, "spirit_cost_multiplier", 8, 64, 1),
                cost(focusing, "spirit_cost_multiplier", 2, 64, 1),
                cost(focusing, "duration_multiplier", 900, 72000, 1),
                cost(focusing, "durability_cost_multiplier", 2, 800, 1),
                cost(focusing, "output_count", 1, 64, 3),
                cost(repair, "spirit_cost_multiplier", 16, 64, 1));
    }

    static void check(JsonObject json, String... keys) {
        var allowed = Set.of(keys);
        for (var key : json.keySet())
            if (!allowed.contains(key)) throw new JsonSyntaxException("Unknown impetus field " + key);
    }

    static int cost(JsonObject json, String key, int base, int max, int fallback) {
        double value = Math.ceil(base * GsonHelper.getAsDouble(json, key, fallback));
        if (!(value > 0 && value <= max)) throw new JsonSyntaxException("Invalid impetus cost " + key);
        return (int) value;
    }
}
