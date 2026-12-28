package org.brahypno.maledict.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MaledictDataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFiles = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new MaledictItemModels(output, existingFiles));
        generator.addProvider(event.includeClient(), new MaledictBlockStates(output, existingFiles));
        generator.addProvider(event.includeClient(), new MaledictLanguage(output, "en_us"));
        generator.addProvider(event.includeClient(), new MaledictLanguage(output, "zh_cn"));

        generator.addProvider(event.includeServer(), new MaledictRecipes(output));
        MaledictWorldgen worldgen = new MaledictWorldgen(output, event.getLookupProvider());
        generator.addProvider(event.includeServer(), worldgen);
        generator.addProvider(event.includeServer(), new MaledictReliquaryTemplates(output));
        generator.addProvider(event.includeServer(), new MaledictSpiritData(output));
        generator.addProvider(event.includeServer(), new MaledictBiomeTags(output, worldgen.getRegistryProvider(), existingFiles));
        generator.addProvider(event.includeServer(), new MaledictDamageTypeTags(output, worldgen.getRegistryProvider(), existingFiles));
        generator.addProvider(event.includeServer(), new MaledictBiomeModifiers(output));
        generator.addProvider(event.includeServer(), new TagsProvider<PlacedFeature>(
                output, Registries.PLACED_FEATURE, worldgen.getRegistryProvider(), Maledict.MODID, existingFiles) {
            @Override protected void addTags(HolderLookup.Provider lookup) {
                tag(MaledictTags.CRYSTAL_SPREADING);
                tag(MaledictTags.CRYSTAL_CONIFER);
                var draped = tag(MaledictTags.CRYSTAL_DRAPED);
                for (String tree : List.of("runewood_tree", "rare_runewood_tree", "azure_runewood_tree", "rare_azure_runewood_tree")) {
                    draped.add(TagEntry.optionalElement(ResourceLocation.fromNamespaceAndPath("malum", tree)));
                }
            }
        });
        generator.addProvider(event.includeServer(), new LootTableProvider(
                output,
                Set.of(),
                List.of(
                        new LootTableProvider.SubProviderEntry(
                                MaledictBlockLoot::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(
                                MaledictEntityLoot::new, LootContextParamSets.ENTITY),
                        new LootTableProvider.SubProviderEntry(
                                () -> MaledictRealmLoot::generate, LootContextParamSets.CHEST),
                        new LootTableProvider.SubProviderEntry(
                                () -> consumer -> consumer.accept(
                                        ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "rewards/wisdom_sacrifice"),
                                        LootTable.lootTable().withPool(LootPool.lootPool()
                                                .setRolls(ConstantValue.exactly(1))
                                                .add(LootItem.lootTableItem(MaledictItems.BLEEDING_EYE.get())))),
                                LootContextParamSets.ADVANCEMENT_REWARD))));
        generator.addProvider(event.includeServer(), new net.minecraft.data.tags.TagsProvider<net.minecraft.world.effect.MobEffect>(
                output, net.minecraft.core.registries.Registries.MOB_EFFECT, event.getLookupProvider(), Maledict.MODID, existingFiles) {
            @Override protected void addTags(net.minecraft.core.HolderLookup.Provider lookup) {
                tag(org.brahypno.maledict.common.beacon.BeaconPowers.BLACKLIST);
            }
        });
        MaledictBlockTags blockTags = new MaledictBlockTags(output, event.getLookupProvider(), existingFiles);
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(), new MaledictItemTags(
                output, event.getLookupProvider(), blockTags.contentsGetter(), existingFiles));
        generator.addProvider(event.includeServer(), new MaledictEntityTypeTags(
                output, event.getLookupProvider(), existingFiles));
        generator.addProvider(event.includeServer(), new MaledictEnchantmentTags(
                output, event.getLookupProvider(), existingFiles));
    }

    private MaledictDataGenerators() {
    }
}
