package org.brahypno.maledict.data.loot;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import org.brahypno.maledict.common.block.AmalgamBlock;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import com.sammy.malum.registry.common.block.MalumBlocks;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.Set;
import java.util.List;

public final class MaledictBlockLoot extends BlockLootSubProvider {
    public MaledictBlockLoot(net.minecraft.core.HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(MaledictBlocks.VENTSTONE.get());
        dropSelf(MaledictBlocks.SULFUROUS_SEDIMENT.get());
        add(MaledictBlocks.ASHEN_SULFUR_CLUSTER.get(), cluster -> createSilkTouchDispatchTable(cluster,
                applyExplosionDecay(cluster, LootItem.lootTableItem(MaledictItems.ASHEN_SULFUR.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))
                                .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(net.minecraft.tags.ItemTags.PICKAXES))))
                        .apply(ApplyBonusCount.addBonusBinomialDistributionCount(registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), 0.5F, 0)))));
        dropWhenSilkTouch(MaledictBlocks.BLIGHTED_ICE.get());
        add(MaledictBlocks.BLIGHTED_SNOW.get(), this::snowLayers);
        Block amalgam = MaledictBlocks.AMALGAM.get();
        add(amalgam, createSingleItemTable(amalgam).apply(CopyBlockState.copyState(amalgam).copy(AmalgamBlock.MATERIAL)));

        dropSelf(MaledictBlocks.BLIGHTED_SAND.get());
        dropSelf(MaledictBlocks.BLIGHTED_SANDSTONE.get());
        dropSelf(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get());
        add(MaledictBlocks.PALE_SALT_CRUST.get(), crust -> createSilkTouchDispatchTable(crust,
                applyExplosionDecay(crust, LootItem.lootTableItem(MaledictItems.SALT.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))));
        dropSelf(MaledictBlocks.CRYING_TAINTED_ROCK.get());
        dropSelf(MaledictBlocks.UMBRAL_SPIRITED_GLASS.get());
        dropSelf(MaledictBlocks.BLIGHTED_BEACON.get());
        dropSelf(MaledictBlocks.CRYING_TWISTED_ROCK.get());
        dropSelf(MaledictBlocks.BLIGHTED_WITHER_SKULL.get());
        // 祭坛本身没有方块物品：用掉或挖掉之后掉的是 Malum 的符文污秽石砖，与 1.20.1 一致。
        dropOther(MaledictBlocks.RELIQUARY_ALTAR.get(), MalumBlocks.RUNIC_TAINTED_ROCK_BRICKS.get());
        dropSelf(MaledictBlocks.MNEMONIC_OBELISK.get());
        dropSelf(MaledictBlocks.SOULWOOD_OBELISK.get());
        dropSelf(MaledictBlocks.WITHERED_LEAF_LITTER.get());
        dropSelf(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get());
        dropSelf(MaledictBlocks.SOULWOOD_STILT_ROOTS.get());
        dropSelf(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get());
        dropSelf(MaledictBlocks.WITHERLIGHT_MUSHROOM.get());
        dropSelf(MaledictBlocks.WITHERLIGHT_LAMP.get());
        add(MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get(), spike ->
                createSingleItemTableWithSilkTouch(spike, MalumBlocks.STRANGE_CRYSTAL.get()));
        dropSelf(MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get());
        add(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), ore -> createOreDrop(ore, MaledictItems.GLOAM_ANTIMONY.get()));
        add(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(), ore -> createOreDrop(ore, MaledictItems.GLOAM_ANTIMONY.get()));
        add(MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get(), ore -> createOreDrop(ore, MaledictItems.GLOAM_ANTIMONY.get()));
        dropSelf(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get());
        malignantLeadOre(MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get());
        malignantLeadOre(MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get());
        dropSelf(MaledictBlocks.LUMENFALL_BISMUTH_ORE.get());
        dropSelf(MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
    }

    private LootTable.Builder snowLayers(Block snow) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .when(LootItemEntityPropertyCondition.entityPresent(LootContext.EntityTarget.THIS))
                .add(AlternativesEntry.alternatives(SnowLayerBlock.LAYERS.getPossibleValues(), layers -> {
                    var count = SetItemCountFunction.setCount(ConstantValue.exactly(layers));
                    return LootItem.lootTableItem(snow).when(hasSilkTouch()).apply(count)
                            .otherwise(LootItem.lootTableItem(Items.SNOWBALL).apply(count))
                            .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(snow)
                                    .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SnowLayerBlock.LAYERS, layers)));
                })));
    }
    /**
     * 恶念之铅矿沿用 1.20.1 的写法（照抄 Malum 的阴金矿）：精准采集掉方块本身，否则均匀 3~4 个碎片
     * 并按爆炸衰减，<b>不吃时运</b>。原版的 {@code createOreDrop} 是 1 个 + {@code minecraft:ore_drops}
     * 函数，基础产量会从 3~4 掉到 1，碎片合成锭的成本随之翻几倍。
     */
    private void malignantLeadOre(Block block) {
        add(block, ore -> createSilkTouchDispatchTable(ore, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(block,
                LootItem.lootTableItem(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 4.0F))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                MaledictBlocks.BLIGHTED_SAND.get(),
                MaledictBlocks.BLIGHTED_SANDSTONE.get(),
                MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(),
                MaledictBlocks.PALE_SALT_CRUST.get(),
                MaledictBlocks.CRYING_TAINTED_ROCK.get(),
                MaledictBlocks.UMBRAL_SPIRITED_GLASS.get(),
                MaledictBlocks.BLIGHTED_BEACON.get(),
                MaledictBlocks.CRYING_TWISTED_ROCK.get(),
                MaledictBlocks.BLIGHTED_WITHER_SKULL.get(),
                MaledictBlocks.RELIQUARY_ALTAR.get(),
                MaledictBlocks.MNEMONIC_OBELISK.get(),
                MaledictBlocks.SOULWOOD_OBELISK.get(),
                MaledictBlocks.WITHERED_LEAF_LITTER.get(),
                MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(),
                MaledictBlocks.SOULWOOD_STILT_ROOTS.get(),
                MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get(),
                MaledictBlocks.WITHERLIGHT_MUSHROOM.get(),
                MaledictBlocks.WITHERLIGHT_LAMP.get(),
                MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get(),
                MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get(),
                MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(),
                MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(),
                MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get(),
                MaledictBlocks.BLIGHTED_SNOW.get(),
                MaledictBlocks.BLIGHTED_ICE.get(),
                MaledictBlocks.AMALGAM.get(),
                MaledictBlocks.VENTSTONE.get(),
                MaledictBlocks.SULFUROUS_SEDIMENT.get(),
                MaledictBlocks.ASHEN_SULFUR_CLUSTER.get(),
                MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get(),
                MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get());
    }
}
