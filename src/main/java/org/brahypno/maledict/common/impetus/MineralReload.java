package org.brahypno.maledict.common.impetus;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import com.sammy.malum.common.item.impetus.ImpetusItem;
import com.sammy.malum.common.item.impetus.NodeItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.config.MaledictConfig;
import org.slf4j.Logger;

import java.util.*;

@Mod.EventBusSubscriber(modid = "maledict")
public final class MineralReload {
    private static final Logger LOG = LogUtils.getLogger();
    private static final List<String> KINDS = List.of("ingots", "gems", "ores", "raw_materials", "nuggets", "dusts");
    private final Map<ResourceLocation, Set<Item>> tags = new HashMap<>();
    private final Map<ResourceLocation, Recipe<?>> recipes = new LinkedHashMap<>();
    private final List<MineralProfile> profiles = new ArrayList<>();
    private final Map<ResourceLocation, JsonElement> definitions = new TreeMap<>();

    @SubscribeEvent
    public static void register(AddReloadListenerEvent event) {
        // The registries still expose the previous tags here. Forge's condition context has the new ones.
        event.addListener((ResourceManagerReloadListener) resources -> {
            if (!MaledictConfig.DYNAMIC_IMPETUS_ENABLED.get()) return;
            var manager = event.getServerResources().getRecipeManager();
            var reload = new MineralReload();
            manager.getRecipes().forEach(recipe -> reload.recipes.put(recipe.getId(), recipe));
            event.getConditionContext().getAllTags(Registries.ITEM).forEach((key, holders) -> {
                Set<Item> items = new HashSet<>();
                for (Holder<Item> holder : holders) if (holder.value() != Items.AIR) items.add(holder.value());
                if (!items.isEmpty()) reload.tags.put(key, items);
            });
            reload.load(resources);
            manager.replaceRecipes(reload.recipes.values());
        });
    }

    private void load(ResourceManager resources) {
        var json = new TreeMap<ResourceLocation, JsonElement>();
        SimpleJsonResourceReloadListener.scanDirectory(resources, "impetus_profiles", new Gson(), json);
        json.forEach((id, value) -> profiles.add(MineralProfile.parse(id, value.getAsJsonObject())));
        profiles.sort(Comparator.comparingInt(MineralProfile::priority).reversed().thenComparing(MineralProfile::id));
        SimpleJsonResourceReloadListener.scanDirectory(resources, "impetus_materials", new Gson(), definitions);
        var candidates = new TreeSet<>(definitions.keySet());
        var mapped = new HashSet<String>();
        for (var value : definitions.values()) {
            var config = value.getAsJsonObject();
            if (config.has("source")) mapped.add(GsonHelper.getAsString(config, "source"));
        }
        Set<Item> nativeProducts = new HashSet<>();
        for (var tag : tags.keySet()) {
            String[] path = tag.getPath().split("/", 2);
            if (!tag.getNamespace().equals("forge") || path.length != 2 || !KINDS.contains(path[0])) continue;
            if ((path[0].equals("ingots") || path[0].equals("gems")) && nativeMaterial(path[1]))
                nativeProducts.addAll(tags.get(tag));
            if (!mapped.contains(path[1]))
                candidates.add(ResourceLocation.fromNamespaceAndPath("maledict", path[1]));
        }
        Set<Item> classified = new HashSet<>();
        for (var id : candidates) {
            var config = definitions.getOrDefault(id, new JsonObject()).getAsJsonObject();
            String source = GsonHelper.getAsString(config, "source", id.getPath());
            Map<String, Set<Item>> groups = new HashMap<>();
            Set<Item> members = new HashSet<>();
            for (String kind : KINDS) {
                var group = tag("forge:" + kind + "/" + source);
                groups.put(kind, group);
                members.addAll(group);
            }
            Item representative = config.has("representative") ? item(config.get("representative").getAsString()) : null;
            if (representative != null) members.add(representative);
            var explicit = config.has("product_tag") ? tag(config.get("product_tag").getAsString()) : null;
            if (explicit != null) members.addAll(explicit);
            classified.addAll(members);
            if (config.has("representative") && representative == null) continue;
            if (!Collections.disjoint(members, nativeProducts)) continue;
            boolean included = !Collections.disjoint(members, tag("maledict:impetus/included"));
            boolean ore = !groups.get("ores").isEmpty() || !groups.get("raw_materials").isEmpty();
            Set<Item> products;
            if (explicit != null) products = explicit;
            else if (!groups.get("ingots").isEmpty() && (ore || included || definitions.containsKey(id)))
                products = groups.get("ingots");
            else if (!groups.get("gems").isEmpty()) products = groups.get("gems");
            else if (representative != null) products = Set.of(representative);
            else if (included) products = KINDS.stream().map(groups::get).filter(s -> !s.isEmpty()).findFirst().orElseThrow();
            else continue;
            if (!products.isEmpty()) generate(id, source, config, members, products, groups.get("nuggets"),
                    representative == null ? first(products) : representative);
        }
        for (var item : tag("maledict:impetus/included")) {
            if (classified.contains(item) || nativeProducts.contains(item)) continue;
            var id = ForgeRegistries.ITEMS.getKey(item);
            generate(id, id.getPath(), new JsonObject(), Set.of(item), Set.of(item), Set.of(), item);
        }
        LOG.info("Loaded {} dynamic mineral definitions", recipes.values().stream().filter(MineralDefinition.class::isInstance).count());
    }

    // Check both registry types even when tag_empty conditions removed some or all of the recipes.
    static boolean nativeMaterial(String name) {
        return ForgeRegistries.ITEMS.getValue(ResourceLocation.parse("malum:" + name + "_impetus")) instanceof ImpetusItem
                && ForgeRegistries.ITEMS.getValue(ResourceLocation.parse("malum:" + name + "_node")) instanceof NodeItem;
    }

    private void generate(ResourceLocation id, String source, JsonObject config, Set<Item> members,
                          Set<Item> products, Set<Item> nuggets, Item product) {
        if (nativeMaterial(source) || nativeMaterial(id.getPath())
                || !Collections.disjoint(members, tag("maledict:impetus/excluded"))) return;
        MineralProfile.check(config, "source", "product_tag", "representative", "translation", "palette", "result",
                "count", "stages", "profile");
        var profile = select(id, members, config);
        var stages = GsonHelper.getAsJsonObject(config, "stages", new JsonObject());
        var chain = new MineralRecipes(id, profile, stages, recipes);
        Item output = config.has("result") ? item(config.get("result").getAsString())
                : nuggets.isEmpty() ? product : first(nuggets);
        if (output == null) return;
        int amount = MineralProfile.cost(config, "count", 1, output.getMaxStackSize(), nuggets.contains(output) ? 6 : 1);
        List<Integer> colors = new ArrayList<>();
        if (config.has("palette")) {
            for (var color : config.getAsJsonArray("palette")) {
                if (!color.getAsString().matches("#[0-9a-fA-F]{6}")) throw new JsonSyntaxException("Invalid color for " + id);
                colors.add(Integer.parseInt(color.getAsString().substring(1), 16));
            }
            if (colors.size() != 5) throw new JsonSyntaxException("Expected five colors for " + id);
        }
        var definition = new MineralDefinition(chain.id("definition"), id, product,
                GsonHelper.getAsString(config, "translation", ""), colors);
        chain.generate(definition, Ingredient.of(products.stream().sorted(Comparator.comparing(ForgeRegistries.ITEMS::getKey))
                .map(ItemStack::new)), new ItemStack(output, amount));
    }

    private MineralProfile select(ResourceLocation id, Set<Item> members, JsonObject config) {
        if (config.has("profile")) {
            var requested = ResourceLocation.parse(config.get("profile").getAsString());
            return profiles.stream().filter(p -> p.id().equals(requested)).findFirst()
                    .orElseThrow(() -> new JsonSyntaxException("Unknown profile " + requested));
        }
        var matches = profiles.stream().filter(p -> !Collections.disjoint(members, tags.getOrDefault(p.tag(), Set.of())))
                .limit(2).toList();
        if (matches.size() == 2 && matches.get(0).priority() == matches.get(1).priority())
            LOG.warn("Equal impetus profile priorities for {}, using {}", id, matches.get(0).id());
        return matches.isEmpty() ? MineralProfile.DEFAULT : matches.get(0);
    }

    private Set<Item> tag(String id) {
        return tags.getOrDefault(ResourceLocation.parse(id), Set.of());
    }

    private static Item first(Set<Item> items) {
        return items.stream().min(Comparator.comparing(ForgeRegistries.ITEMS::getKey)).orElseThrow();
    }

    private static Item item(String id) {
        var item = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(id));
        if (item == null || item == Items.AIR) {
            LOG.warn("Skipping mineral with missing item {}", id);
            return null;
        }
        return item;
    }
}
