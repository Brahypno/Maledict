package org.brahypno.maledict.common.realm;

import com.mojang.logging.LogUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.MegaPineFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.PineFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.config.MaledictConfig;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** Snapshot after Forge's biome modifiers. Worldgen workers never visit a source level. */
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class CrystalEcology {
    enum Crown { NONE, SPREADING, CONIFER, DRAPED }
    record Palette(Crown crown, List<CrystalPrototype> forms, List<CrystalPrototype> plants) {
        int firstIndex(RandomSource random) {
            return forms.size() < 2 ? 0 : random.nextInt(forms.size());
        }

        int secondIndex(RandomSource random, int first) {
            return (first + 1 + random.nextInt(forms.size() - 1)) % forms.size();
        }

        CrystalPrototype plant(RandomSource random) {
            return plants.get(random.nextInt(plants.size()));
        }
    }
    static Palette fallback(Set<CrystalPrototype> residents) {
        var forms = List.of(CrystalPrototype.FOX, CrystalPrototype.SLIME).stream()
                .filter(form -> !residents.contains(form)).toList();
        return new Palette(Crown.SPREADING, forms, List.of());
    }

    record Spawn(ResourceLocation id, MobCategory category, int weight, int min, int max) {}
    record Habitat(ResourceLocation biome, List<Spawn> spawns, List<ResourceLocation> vegetation,
                   List<Crown> crowns, List<CrystalPrototype> forms, List<CrystalPrototype> plants) {
        Palette choose(RandomSource random) {
            return new Palette(crowns.isEmpty() ? Crown.NONE : crowns.get(random.nextInt(crowns.size())), forms, plants);
        }
    }
    record Source(ResourceLocation dimension, List<Habitat> habitats, List<Habitat> oceans) {}

    private static volatile List<Source> sources = List.of();
    private static volatile Palette local = new Palette(Crown.SPREADING, List.of(), List.of());

    @SubscribeEvent
    public static void start(ServerAboutToStartEvent event) {
        var access = event.getServer().registryAccess();
        var residents = residents(access);
        local = fallback(residents);
        sources = collect(access, MaledictConfig.CRYSTAL_SOURCE_DIMENSIONS.get(), residents);
        for (var source : sources) {
            LogUtils.getLogger().info("Crystal groves: {} source biomes in {}", source.habitats.size(), source.dimension);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        sources = List.of();
        local = new Palette(Crown.SPREADING, List.of(), List.of());
    }

    static Palette choose(RandomSource random) {
        var snapshot = sources;
        if (snapshot.isEmpty()) return local;
        var habitats = snapshot.get(random.nextInt(snapshot.size())).habitats;
        return habitats.get(random.nextInt(habitats.size())).choose(random);
    }

    static Palette ocean(RandomSource random) {
        var snapshot = sources;
        int count = 0;
        Palette selected = null;
        for (var source : snapshot) {
            var oceans = source.oceans;
            if (!oceans.isEmpty() && random.nextInt(++count) == 0) {
                selected = oceans.get(random.nextInt(oceans.size())).choose(random);
            }
        }
        return selected;
    }

    static Set<CrystalPrototype> residents(RegistryAccess access) {
        var residents = new HashSet<CrystalPrototype>();
        var stem = access.registryOrThrow(Registries.LEVEL_STEM).get(BlightedRealm.STEM);
        if (stem == null) return residents;
        var biomes = stem.generator().getBiomeSource().possibleBiomes();
        for (var biome : biomes) {
            for (var category : MobCategory.values()) {
                addResidents(residents, biome.value().getMobSettings().getMobs(category).unwrap());
            }
        }
        for (var structure : access.registryOrThrow(Registries.STRUCTURE)) {
            if (structure.biomes().stream().noneMatch(biomes::contains)) continue;
            for (var override : structure.spawnOverrides().values()) {
                addResidents(residents, override.spawns().unwrap());
            }
        }
        return residents;
    }

    private static void addResidents(Set<CrystalPrototype> residents,
                                     List<net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData> spawns) {
        for (var spawn : spawns) {
            if (spawn.getWeight().asInt() > 0 && spawn.maxCount > 0) residents.add(CrystalPrototype.mob(spawn.type));
        }
    }

    static List<Source> collect(RegistryAccess access, List<? extends String> dimensions, Set<CrystalPrototype> residents) {
        var stems = access.registryOrThrow(Registries.LEVEL_STEM);
        var sources = new ArrayList<Source>();
        var ids = dimensions.stream().map(ResourceLocation::tryParse)
                .filter(java.util.Objects::nonNull).distinct().sorted().toList();
        for (var id : ids) {
            var stem = stems.get(id);
            if (stem == null) {
                LogUtils.getLogger().warn("Unknown crystal grove source dimension {}", id);
                continue;
            }
            var habitats = new TreeMap<ResourceLocation, Habitat>();
            var oceans = new TreeMap<ResourceLocation, Habitat>();
            for (var holder : stem.generator().getBiomeSource().possibleBiomes()) {
                holder.unwrapKey().ifPresent(key -> {
                    var habitat = inspect(holder, residents);
                    if (!habitat.crowns.isEmpty() || !habitat.forms.isEmpty() || !habitat.plants.isEmpty()) {
                        habitats.put(key.location(), habitat);
                        if (oceanBiome(holder)) oceans.put(key.location(), habitat);
                    }
                });
            }
            if (!habitats.isEmpty()) sources.add(new Source(id, List.copyOf(habitats.values()), List.copyOf(oceans.values())));
        }
        return List.copyOf(sources);
    }

    private static boolean oceanBiome(Holder<Biome> holder) {
        return holder.is(BiomeTags.IS_OCEAN) || holder.is(BiomeTags.IS_DEEP_OCEAN);
    }

    private static boolean aquatic(MobCategory category, EntityType<?> type) {
        return category == MobCategory.WATER_AMBIENT || category == MobCategory.WATER_CREATURE
                || category == MobCategory.UNDERGROUND_WATER_CREATURE || category == MobCategory.AXOLOTLS
                || SpawnPlacements.getPlacementType(type) == SpawnPlacements.Type.IN_WATER;
    }

    static Habitat inspect(Holder<Biome> holder, Set<CrystalPrototype> residents) {
        var id = holder.unwrapKey().orElseThrow().location();
        var biome = holder.value();
        boolean ocean = oceanBiome(holder);
        var vegetation = new TreeSet<ResourceLocation>();
        var flora = new CrystalVegetation();
        var crowns = new TreeSet<Crown>();
        var steps = biome.getGenerationSettings().features();
        int plants = GenerationStep.Decoration.VEGETAL_DECORATION.ordinal();
        if (plants < steps.size()) {
            for (var placed : steps.get(plants)) {
                placed.unwrapKey().ifPresent(key -> vegetation.add(key.location()));
                flora.inspect(placed.value());
                // Shared patches and their nested tree selectors can be registered even on the ocean floor.
                if (ocean) continue;
                // Explicit templates also cover opaque mod trees such as Malum runewood.
                if (placed.is(MaledictTags.CRYSTAL_DRAPED)) {
                    crowns.add(Crown.DRAPED);
                    continue;
                }
                if (placed.is(MaledictTags.CRYSTAL_CONIFER)) {
                    crowns.add(Crown.CONIFER);
                    continue;
                }
                if (placed.is(MaledictTags.CRYSTAL_SPREADING)) {
                    crowns.add(Crown.SPREADING);
                    continue;
                }
                // Descend through selectors and patches, without placing a feature or sampling its providers.
                placed.value().getFeatures().forEach(feature -> {
                    if (feature.config() instanceof TreeConfiguration tree) {
                        var foliage = tree.foliagePlacer;
                        crowns.add(foliage instanceof SpruceFoliagePlacer || foliage instanceof PineFoliagePlacer
                                || foliage instanceof MegaPineFoliagePlacer ? Crown.CONIFER : Crown.SPREADING);
                    }
                });
            }
        }
        if (ocean) flora.forms.removeIf(source -> !BuiltInRegistries.BLOCK.get(source.id())
                .defaultBlockState().getFluidState().is(FluidTags.WATER));
        var spawns = new ArrayList<Spawn>();
        var forms = new TreeSet<CrystalPrototype>();
        for (var category : MobCategory.values()) {
            if (category == MobCategory.MISC) continue;
            for (var entry : biome.getMobSettings().getMobs(category).unwrap()) {
                EntityType<?> type = entry.type;
                if (entry.getWeight().asInt() <= 0 || entry.maxCount <= 0 || type == EntityType.PLAYER) continue;
                spawns.add(new Spawn(EntityType.getKey(type), category, entry.getWeight().asInt(), entry.minCount, entry.maxCount));
                if (!CrystalPrototype.eligible(type) || ocean && !aquatic(category, type)) continue;
                var source = CrystalPrototype.mob(type);
                if (residents.contains(source)) continue;
                var form = CrystalPrototype.mapped(source,
                        type.builtInRegistryHolder().tags().map(net.minecraft.tags.TagKey::location));
                if (form != null && !residents.contains(form)) forms.add(form);
            }
        }
        spawns.sort(Comparator.comparing(Spawn::id).thenComparing(Spawn::category));
        return new Habitat(id, List.copyOf(spawns), List.copyOf(vegetation), List.copyOf(crowns),
                List.copyOf(forms), List.copyOf(flora.forms));
    }
}
