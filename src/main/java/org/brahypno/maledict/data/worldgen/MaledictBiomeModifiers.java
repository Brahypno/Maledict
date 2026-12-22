package org.brahypno.maledict.data.worldgen;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.Map;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictEntities;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;

import java.util.concurrent.CompletableFuture;

/** Nether raven spawns and regional Blighted Realm monster pools. */
public final class MaledictBiomeModifiers implements DataProvider {
    private final PackOutput.PathProvider output;

    public MaledictBiomeModifiers(PackOutput output) {
        this.output = output.createPathProvider(PackOutput.Target.DATA_PACK, "neoforge/biome_modifier");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        JsonObject modifier = new JsonObject();
        modifier.addProperty("type", "neoforge:add_spawns");
        JsonArray biomes = new JsonArray();
        biomes.add("minecraft:crimson_forest");
        biomes.add("minecraft:nether_wastes");
        modifier.add("biomes", biomes);
        JsonArray spawns = new JsonArray();
        JsonObject raven = new JsonObject();
        raven.addProperty("type", "maledict:raven");
        raven.addProperty("weight", 80);
        raven.addProperty("minCount", 4);
        raven.addProperty("maxCount", 6);
        spawns.add(raven);
        modifier.add("spawners", spawns);
        var writes = new ArrayList<CompletableFuture<?>>();
        writes.add(save(cache, "raven_spawns", modifier));

        // One pool per biome. The fallback keeps other #blight biomes eligible without double entries.
        var regions = Map.of(
                BlightedRealm.WASTES,         new Pool(50, 20, 16, 14, 35, 5),
                BlightedRealm.DESERT,         new Pool(16, 28, 32, 40, 16, 8),
                BlightedRealm.SNOWFIELDS,     new Pool(34, 54, 12, 10, 26, 4),
                BlightedRealm.SALT_FLATS,     new Pool(20, 62, 14, 18, 22, 4),
                BlightedRealm.SWAMP,          new Pool(25, 22, 52, 14, 23, 4),
                BlightedRealm.MANGROVE_SWAMP, new Pool(18, 18, 34, 46, 20, 4));
        JsonArray covered = new JsonArray();
        regions.keySet().stream().map(key -> key.location().toString()).sorted().forEach(covered::add);
        regions.forEach((biome, pool) -> {
            var id = biome.location();
            JsonArray region = new JsonArray();
            region.add(id.toString());
            writes.add(save(cache, id.getPath() + "_spawns", pool.modifier(region)));
        });
        JsonObject other = new JsonObject();
        other.addProperty("type", "neoforge:not");
        other.add("value", covered);
        writes.add(save(cache, "blight_spawns", new Pool(35, 30, 28, 18, 24, 5).modifier(other)));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private CompletableFuture<?> save(CachedOutput cache, String name, JsonObject json) {
        return DataProvider.saveStable(cache, json, output.json(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, name)));
    }

    private record Pool(int proliferant, int ossiferous, int manylimb,
                        int congregate, int carnal, int insatiate) {
        JsonObject modifier(JsonElement region) {
            JsonArray values = new JsonArray();
            values.add("#" + MaledictTags.BLIGHT.location());
            values.add(region);
            JsonObject filter = new JsonObject();
            filter.addProperty("type", "neoforge:and");
            filter.add("values", values);

            JsonArray monsters = new JsonArray();
            monsters.add(monster(MaledictEntities.PROLIFERANT.getId(), proliferant));
            monsters.add(monster(MaledictEntities.OSSIFEROUS.getId(), ossiferous));
            monsters.add(monster(MaledictEntities.MANYLIMB.getId(), manylimb));
            monsters.add(monster(MaledictEntities.CONGREGATE.getId(), congregate));
            monsters.add(monster(MaledictEntities.CARNAL.getId(), carnal));
            monsters.add(monster(MaledictEntities.REMNANT.getId(), 24));
            var smith = monster(MaledictEntities.SMITH.getId(), 8);
            smith.addProperty("maxCount", 1);
            monsters.add(smith);
            var priest = monster(MaledictEntities.PRIEST.getId(), 10);
            priest.addProperty("maxCount", 1);
            monsters.add(priest);
            var predator = monster(MaledictEntities.INSATIATE.getId(), insatiate);
            predator.addProperty("maxCount", 1);
            monsters.add(predator);
            JsonObject modifier = new JsonObject();
            modifier.addProperty("type", "neoforge:add_spawns");
            modifier.add("biomes", filter);
            modifier.add("spawners", monsters);
            return modifier;
        }
    }

    private static JsonObject monster(ResourceLocation type, int weight) {
        JsonObject spawn = new JsonObject();
        spawn.addProperty("type", type.toString());
        spawn.addProperty("weight", weight);
        spawn.addProperty("minCount", 1);
        spawn.addProperty("maxCount", 2);
        return spawn;
    }

    @Override
    public String getName() {
        return "Maledict biome modifiers";
    }
}
