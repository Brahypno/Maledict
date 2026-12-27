package org.brahypno.maledict.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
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
        tag(MaledictTags.CRYSTAL_FOX).add(TagEntry.element(EntityType.FOX.builtInRegistryHolder().key().location()));
        tag(MaledictTags.CRYSTAL_SLIME).add(TagEntry.element(EntityType.SLIME.builtInRegistryHolder().key().location()));
        tag(MaledictTags.PROLIFERANT_SOURCES)
                .add(TagEntry.element(EntityType.ZOMBIE.builtInRegistryHolder().key().location()))
                .add(TagEntry.element(EntityType.HUSK.builtInRegistryHolder().key().location()))
                .add(TagEntry.element(EntityType.DROWNED.builtInRegistryHolder().key().location()));
        tag(MaledictTags.OSSIFEROUS_SOURCES)
                .add(TagEntry.element(EntityType.SKELETON.builtInRegistryHolder().key().location()));
        tag(MaledictTags.MANYLIMB_SOURCES)
                .add(TagEntry.element(EntityType.SPIDER.builtInRegistryHolder().key().location()))
                .add(TagEntry.element(EntityType.CAVE_SPIDER.builtInRegistryHolder().key().location()))
                .add(TagEntry.optionalElement(ResourceLocation.fromNamespaceAndPath("goety", "web_spider")))
                .add(TagEntry.optionalElement(ResourceLocation.fromNamespaceAndPath("goety", "icy_spider")));
        tag(EntityTypeTags.ARROWS)
                .add(TagEntry.element(MaledictEntities.PROBE_ARROW.getId()))
                .add(TagEntry.element(MaledictEntities.PROBE_SPECTRAL_ARROW.getId()));
    }
}
