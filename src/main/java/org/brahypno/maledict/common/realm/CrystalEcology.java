package org.brahypno.maledict.common.realm;

import com.mojang.logging.LogUtils;
import net.minecraft.core.RegistryAccess;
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
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

/** Snapshot after Forge's biome modifiers. Worldgen workers never visit a source level. */
@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class CrystalEcology {
    enum Crown { SPREADING, CONIFER, DRAPED }
    enum Form { FOX, SLIME }
    record Palette(Crown crown, List<Form> forms) {
        int firstIndex(RandomSource random) {
            return forms.size() < 2 ? 0 : random.nextInt(forms.size());
        }
    }
    static final Palette LOCAL = new Palette(Crown.SPREADING, List.of(Form.FOX, Form.SLIME));

    record Spawn(ResourceLocation id, MobCategory category, int weight, int min, int max) {}
    record Habitat(ResourceLocation biome, List<Spawn> spawns, List<ResourceLocation> vegetation,
                   List<Crown> crowns, List<Form> forms) {
        Palette choose(RandomSource random) {
            return new Palette(crowns.get(random.nextInt(crowns.size())), forms);
        }
    }
    record Source(ResourceLocation dimension, List<Habitat> habitats) {}

    private static volatile List<Source> sources = List.of();

    @SubscribeEvent
    public static void start(ServerAboutToStartEvent event) {
        sources = collect(event.getServer().registryAccess(), MaledictConfig.CRYSTAL_SOURCE_DIMENSIONS.get());
        for (var source : sources) {
            LogUtils.getLogger().info("Crystal groves: {} tree-bearing biomes in {}", source.habitats.size(), source.dimension);
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        sources = List.of();
    }

    static Palette choose(RandomSource random) {
        var snapshot = sources;
        if (snapshot.isEmpty()) return LOCAL;
        var habitats = snapshot.get(random.nextInt(snapshot.size())).habitats;
        return habitats.get(random.nextInt(habitats.size())).choose(random);
    }

    static List<Source> collect(RegistryAccess access, List<? extends String> dimensions) {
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
            for (var holder : stem.generator().getBiomeSource().possibleBiomes()) {
                holder.unwrapKey().ifPresent(key -> {
                    var habitat = inspect(key.location(), holder.value());
                    if (!habitat.crowns.isEmpty()) habitats.put(key.location(), habitat);
                });
            }
            if (!habitats.isEmpty()) sources.add(new Source(id, List.copyOf(habitats.values())));
        }
        return List.copyOf(sources);
    }

    static Habitat inspect(ResourceLocation id, Biome biome) {
        var vegetation = new TreeSet<ResourceLocation>();
        var crowns = new TreeSet<Crown>();
        var steps = biome.getGenerationSettings().features();
        int plants = GenerationStep.Decoration.VEGETAL_DECORATION.ordinal();
        if (plants < steps.size()) {
            for (var placed : steps.get(plants)) {
                placed.unwrapKey().ifPresent(key -> vegetation.add(key.location()));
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
        var spawns = new ArrayList<Spawn>();
        var forms = new TreeSet<Form>();
        for (var category : MobCategory.values()) {
            if (category == MobCategory.MISC) continue;
            for (var entry : biome.getMobSettings().getMobs(category).unwrap()) {
                EntityType<?> type = entry.type;
                if (entry.getWeight().asInt() <= 0 || entry.maxCount <= 0 || type == EntityType.PLAYER) continue;
                spawns.add(new Spawn(EntityType.getKey(type), category, entry.getWeight().asInt(), entry.minCount, entry.maxCount));
                if (!type.canSummon() || type.getCategory() == MobCategory.MISC) continue;
                if (type.is(MaledictTags.CRYSTAL_FOX)) forms.add(Form.FOX);
                else if (type.is(MaledictTags.CRYSTAL_SLIME)) forms.add(Form.SLIME);
            }
        }
        spawns.sort(Comparator.comparing(Spawn::id).thenComparing(Spawn::category));
        return new Habitat(id, List.copyOf(spawns), List.copyOf(vegetation), List.copyOf(crowns), List.copyOf(forms));
    }
}
