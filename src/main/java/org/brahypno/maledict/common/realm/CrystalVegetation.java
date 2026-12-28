package org.brahypno.maledict.common.realm;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockColumnConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.MultifaceGrowthConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NetherForestVegetationConfig;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RootSystemConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/** Inspect providers without rolling them. A single noise provider can contain an entire meadow. */
final class CrystalVegetation {
    private final Set<PlacedFeature> visited = new HashSet<>();
    final Set<CrystalPrototype> forms = new java.util.TreeSet<>();

    void inspect(PlacedFeature placed) {
        if (visited.add(placed)) placed.getFeatures().forEach(this::inspect);
    }

    private void inspect(ConfiguredFeature<?, ?> configured) {
        // Vanilla selectors expose their children through getFeatures(), patches and columns do not.
        var config = configured.config();
        if (config instanceof RandomPatchConfiguration patch) inspect(patch.feature().value());
        else if (config instanceof VegetationPatchConfiguration patch) inspect(patch.vegetationFeature.value());
        else if (config instanceof SimpleBlockConfiguration simple) collect(simple.toPlace());
        else if (config instanceof BlockColumnConfiguration column) column.layers().forEach(layer -> collect(layer.state()));
        else if (config instanceof NetherForestVegetationConfig nether) collect(nether.stateProvider);
        else if (config instanceof RootSystemConfiguration roots) collect(roots.hangingRootStateProvider);
        else if (config instanceof MultifaceGrowthConfiguration growth) add(growth.placeBlock);

        var feature = configured.feature();
        if (feature == Feature.SEAGRASS && config instanceof ProbabilityFeatureConfiguration grass) {
            if (grass.probability < 1) add(Blocks.SEAGRASS);
            if (grass.probability > 0) add(Blocks.TALL_SEAGRASS);
        } else if (feature == Feature.KELP) add(Blocks.KELP);
        else if (feature == Feature.SEA_PICKLE) add(Blocks.SEA_PICKLE);
        else if (feature == Feature.BAMBOO) add(Blocks.BAMBOO);
        else if (feature == Feature.VINES) add(Blocks.VINE);
        else if (feature == Feature.TWISTING_VINES) add(Blocks.TWISTING_VINES);
        else if (feature == Feature.WEEPING_VINES) add(Blocks.WEEPING_VINES);
        else if (feature == Feature.CHORUS_PLANT) add(Blocks.CHORUS_FLOWER);
        else if (feature == Feature.CORAL_TREE || feature == Feature.CORAL_MUSHROOM || feature == Feature.CORAL_CLAW) {
            BuiltInRegistries.BLOCK.getTagOrEmpty(net.minecraft.tags.BlockTags.CORALS).forEach(h -> add(h.value()));
        }
    }

    private void candidate(Block block) {
        if (CrystalPrototype.vegetation(block) || block.builtInRegistryHolder().tags()
                .anyMatch(t -> t.location().getNamespace().equals("maledict") && t.location().getPath().startsWith("crystal_plants/"))) {
            add(block);
        }
    }

    private void add(Block block) {
        var form = CrystalPrototype.mapped(CrystalPrototype.plant(block), block.builtInRegistryHolder().tags().map(TagKey::location));
        if (form != null) forms.add(form);
    }

    private void collect(BlockStateProvider provider) {
        BlockStateProvider.CODEC.encodeStart(JsonOps.INSTANCE, provider).result().ifPresent(this::collect);
    }

    private void collect(JsonElement value) {
        if (value.isJsonArray()) value.getAsJsonArray().forEach(this::collect);
        if (!value.isJsonObject()) return;
        var object = value.getAsJsonObject();
        if (object.has("Name") && object.get("Name").isJsonPrimitive()) {
            var id = ResourceLocation.tryParse(object.get("Name").getAsString());
            if (id != null) BuiltInRegistries.BLOCK.getOptional(id).ifPresent(this::candidate);
        }
        object.entrySet().forEach(entry -> collect(entry.getValue()));
    }
}
