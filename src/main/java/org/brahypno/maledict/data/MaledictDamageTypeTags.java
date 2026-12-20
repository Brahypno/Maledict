package org.brahypno.maledict.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class MaledictDamageTypeTags extends TagsProvider<DamageType> {
    public MaledictDamageTypeTags(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
                                  ExistingFileHelper existingFiles) {
        super(output, Registries.DAMAGE_TYPE, registries, Maledict.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var forwarded = tag(MaledictTags.SOUL_ECHO_FORWARDED).addTag(LodestoneDamageTypeTags.IS_MAGIC);
        for (String school : List.of("blood", "eldritch", "ender", "evocation", "fire", "holy", "ice", "lightning", "nature"))
            forwarded.addOptionalTag(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", school + "_magic"));
    }
}
