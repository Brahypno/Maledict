package org.brahypno.maledict.data.tags;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BiomeTags;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.Tags;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.realm.BlightedRealm;

import java.util.concurrent.CompletableFuture;

public final class MaledictBiomeTags extends TagsProvider<Biome> {
    public MaledictBiomeTags(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                             ExistingFileHelper existingFiles) {
        super(output, Registries.BIOME, registries, Maledict.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(org.brahypno.maledict.common.MaledictTags.BLIGHT).add(BlightedRealm.WASTES, BlightedRealm.SWAMP,
                BlightedRealm.MANGROVE_SWAMP, BlightedRealm.DESERT, BlightedRealm.SALT_FLATS, BlightedRealm.SNOWFIELDS);
        tag(Tags.Biomes.IS_COLD).add(BlightedRealm.SNOWFIELDS);
        tag(Tags.Biomes.IS_SNOWY).add(BlightedRealm.SNOWFIELDS);
        tag(BiomeTags.IS_OVERWORLD).add(BlightedRealm.SNOWFIELDS, BlightedRealm.WASTES, BlightedRealm.SCARSTONE_PEAKS, BlightedRealm.SCARSTONE_CAVERNS,
                BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP, BlightedRealm.DESERT, BlightedRealm.SALT_FLATS);
        tag(Tags.Biomes.IS_DESERT).add(BlightedRealm.DESERT, BlightedRealm.SALT_FLATS);
        tag(Tags.Biomes.IS_DRY_OVERWORLD).add(BlightedRealm.DESERT, BlightedRealm.SALT_FLATS);
        tag(Tags.Biomes.IS_HOT_OVERWORLD).add(BlightedRealm.DESERT, BlightedRealm.SALT_FLATS, BlightedRealm.MANGROVE_SWAMP);
        tag(Tags.Biomes.IS_SANDY).add(BlightedRealm.DESERT);
        tag(Tags.Biomes.IS_SWAMP).add(BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP);
        tag(Tags.Biomes.IS_WET_OVERWORLD).add(BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP);
    }
}
