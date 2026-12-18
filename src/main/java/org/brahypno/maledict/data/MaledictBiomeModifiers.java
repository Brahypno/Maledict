package org.brahypno.maledict.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictEntities;

import java.util.concurrent.CompletableFuture;

/** Data-driven spawn pools for ravens and blighted mobs. */
public final class MaledictBiomeModifiers implements DataProvider {
    private final PackOutput.PathProvider output;

    public MaledictBiomeModifiers(PackOutput output) {
        this.output = output.createPathProvider(PackOutput.Target.DATA_PACK, "forge/biome_modifier");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        JsonObject modifier = new JsonObject();
        modifier.addProperty("type", "forge:add_spawns");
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
        JsonObject blight = new JsonObject();
        blight.addProperty("type", "forge:add_spawns");
        blight.addProperty("biomes", "#" + MaledictTags.BLIGHT.location());
        JsonArray monsters = new JsonArray();
        monsters.add(monster(MaledictEntities.PROLIFERANT.getId(), 35));
        monsters.add(monster(MaledictEntities.OSSIFEROUS.getId(), 30));
        monsters.add(monster(MaledictEntities.MANYLIMB.getId(), 28));
        monsters.add(monster(MaledictEntities.CONGREGATE.getId(), 18));
        monsters.add(monster(MaledictEntities.CARNAL.getId(), 24));
        var predator = monster(MaledictEntities.INSATIATE.getId(), 5);
        predator.addProperty("maxCount", 1);
        monsters.add(predator);
        blight.add("spawners", monsters);
        return CompletableFuture.allOf(
                DataProvider.saveStable(cache, modifier, output.json(
                        ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "raven_spawns"))),
                DataProvider.saveStable(cache, blight, output.json(
                        ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "blight_spawns"))));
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
