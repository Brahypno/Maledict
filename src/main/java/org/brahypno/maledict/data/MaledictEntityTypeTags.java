package org.brahypno.maledict.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictEntities;

import java.util.concurrent.CompletableFuture;

/**
 * The Soulbinding blacklist is emitted empty so packs and modpacks can extend it.
 */
public final class MaledictEntityTypeTags extends TagsProvider<EntityType<?>> {
    public MaledictEntityTypeTags(PackOutput output,
                                  CompletableFuture<HolderLookup.Provider> lookupProvider,
                                  ExistingFileHelper existingFiles) {
        super(output, Registries.ENTITY_TYPE, lookupProvider, Maledict.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(MaledictTags.SOUL_BINDING_BLACKLIST);
        tag(EntityTypeTags.ARROWS)
                .add(TagEntry.element(MaledictEntities.PROBE_ARROW.getId()))
                .add(TagEntry.element(MaledictEntities.PROBE_SPECTRAL_ARROW.getId()));
    }
}
