package org.brahypno.maledict.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictEnchantments;

import java.util.concurrent.CompletableFuture;

public final class MaledictEnchantmentTags extends TagsProvider<Enchantment> {
    public MaledictEnchantmentTags(PackOutput output,
                                   CompletableFuture<HolderLookup.Provider> lookupProvider,
                                   ExistingFileHelper existingFiles) {
        super(output, Registries.ENCHANTMENT, lookupProvider, Maledict.MODID, existingFiles);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(MaledictTags.VOID_GLINT).add(MaledictEnchantments.DIPLOPIA);
    }
}
