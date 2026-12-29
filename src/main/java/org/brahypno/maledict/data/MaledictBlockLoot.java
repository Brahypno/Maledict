package org.brahypno.maledict.data;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import org.brahypno.maledict.common.block.AmalgamBlock;
import org.brahypno.maledict.common.realm.CrystalFire;
import org.brahypno.maledict.common.realm.CrystalForm;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.Set;
import java.util.List;

public final class MaledictBlockLoot extends BlockLootSubProvider {
    public MaledictBlockLoot() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        var hollow = CrystalForm.HOLLOW.block();
        dropOther(MaledictBlocks.CRYSTALLIZED_LOG.get(), hollow);
        dropOther(MaledictBlocks.CRYSTALLIZED_LEAVES.get(), hollow);
        for (var form : CrystalForm.values()) {
            if (form == CrystalForm.HOLLOW) dropSelf(hollow);
            else add(form.block(), block -> createSingleItemTableWithSilkTouch(block, hollow));
            for (var fire : CrystalFire.values()) {
                add(form.lamp(fire), block -> createSingleItemTableWithSilkTouch(block, hollow)
                        .withPool(applyExplosionCondition(block, LootPool.lootPool().when(HAS_NO_SILK_TOUCH)
                                .add(LootItem.lootTableItem(fire.item)))));
            }
        }
        dropSelf(MaledictBlocks.VENTSTONE.get());
        dropSelf(MaledictBlocks.SULFUROUS_SEDIMENT.get());
        add(MaledictBlocks.ASHEN_SULFUR_CLUSTER.get(), cluster -> createSilkTouchDispatchTable(cluster,
                applyExplosionDecay(cluster, LootItem.lootTableItem(MaledictItems.ASHEN_SULFUR.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))
                                .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(net.minecraft.tags.ItemTags.PICKAXES))))
                        .apply(ApplyBonusCount.addBonusBinomialDistributionCount(Enchantments.BLOCK_FORTUNE, 0.5F, 0)))));
        dropSelf(MaledictBlocks.BLIGHTED_SAND.get());
        dropSelf(MaledictBlocks.BLIGHTED_SANDSTONE.get());
        dropSelf(MaledictBlocks.CRACKED_BLIGHTED_SOIL.get());
        add(MaledictBlocks.PALE_SALT_CRUST.get(), crust -> createSilkTouchDispatchTable(crust,
                applyExplosionDecay(crust, LootItem.lootTableItem(MaledictItems.SALT.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))));
        dropWhenSilkTouch(MaledictBlocks.BLIGHTED_ICE.get());
        add(MaledictBlocks.BLIGHTED_SNOW.get(), this::snowLayers);
        dropSelf(MaledictBlocks.CRYING_TAINTED_ROCK.get());
        dropSelf(MaledictBlocks.CRYING_TWISTED_ROCK.get());
        dropSelf(MaledictBlocks.BLIGHTED_WITHER_SKULL.get());
        dropOther(MaledictBlocks.RELIQUARY_ALTAR.get(), com.sammy.malum.registry.common.block.BlockRegistry.RUNIC_TAINTED_ROCK_BRICKS.get());
        dropSelf(MaledictBlocks.MNEMONIC_OBELISK.get());
        dropSelf(MaledictBlocks.SOULWOOD_OBELISK.get());
        dropSelf(MaledictBlocks.WITHERED_LEAF_LITTER.get());
        dropSelf(MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get());
        dropSelf(MaledictBlocks.SOULWOOD_STILT_ROOTS.get());
        dropSelf(MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get());
        dropSelf(MaledictBlocks.OFFERING_PEDESTAL.get());
        dropSelf(MaledictBlocks.BLIGHTED_BEACON.get());
        dropSelf(MaledictBlocks.UMBRAL_SPIRITED_GLASS.get());
        dropSelf(MaledictBlocks.WITHERLIGHT_MUSHROOM.get());
        dropSelf(MaledictBlocks.WITHERLIGHT_LAMP.get());
        for (Block ore : List.of(MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(), MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get())) {
            add(ore, createSilkTouchDispatchTable(ore, applyExplosionDecay(ore, LootItem.lootTableItem(MaledictItems.TERMINAL_CINNABAR.get())
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 5)))
                    .apply(ApplyBonusCount.addUniformBonusCount(Enchantments.BLOCK_FORTUNE)))));
        }
        for (Block ore : List.of(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get())) {
            add(ore, createSilkTouchDispatchTable(ore, applyExplosionDecay(ore, LootItem.lootTableItem(MaledictItems.BLINDSKY.get())
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(4, 9)))
                    .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE)))));
        }
        add(MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(), ore -> createOreDrop(ore, MaledictItems.GLOAM_ANTIMONY.get()));
        add(MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(), ore -> createOreDrop(ore, MaledictItems.GLOAM_ANTIMONY.get()));
        add(MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get(), ore -> createOreDrop(ore, MaledictItems.GLOAM_ANTIMONY.get()));
        Block amalgam = MaledictBlocks.AMALGAM.get();
        add(amalgam, createSingleItemTable(amalgam).apply(CopyBlockState.copyState(amalgam).copy(AmalgamBlock.MATERIAL)));
        dropSelf(MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get());
        fleshCopperOre(MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get());
        fleshCopperOre(MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get());
        dropSelf(MaledictBlocks.FLESH_COPPER_BLOCK.get());
        dropSelf(MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get());
        dropSelf(MaledictBlocks.CUT_FLESH_COPPER.get());
        add(MaledictBlocks.CUT_FLESH_COPPER_SLAB.get(), this::createSlabItemTable);
        dropSelf(MaledictBlocks.CUT_FLESH_COPPER_STAIRS.get());
        dropSelf(MaledictBlocks.FLESH_COPPER_PILLAR.get());
        dropSelf(MaledictBlocks.FLESH_COPPER_GRATE.get());
        dropSelf(MaledictBlocks.FLESH_COPPER_BULB.get());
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
                    return LootItem.lootTableItem(snow).when(HAS_SILK_TOUCH).apply(count)
                            .otherwise(LootItem.lootTableItem(Items.SNOWBALL).apply(count))
                            .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(snow)
                                    .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SnowLayerBlock.LAYERS, layers)));
                })));
    }

    private void fleshCopperOre(Block block) {
        add(block, ore -> createSilkTouchDispatchTable(ore, applyExplosionDecay(ore,
                LootItem.lootTableItem(MaledictItems.RAW_FLESH_COPPER.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 5)))
                        .apply(ApplyBonusCount.addOreBonusCount(Enchantments.BLOCK_FORTUNE)))));
    }

    /** Malum's Cthonic Gold Ore drops a uniform three or four fragments and has no Fortune bonus. */
    private void malignantLeadOre(Block block) {
        add(block, ore -> createSilkTouchDispatchTable(ore, applyExplosionDecay(block,
                LootItem.lootTableItem(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(3.0F, 4.0F))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        var blocks = new java.util.ArrayList<Block>(List.of(
                MaledictBlocks.BLIGHTED_SAND.get(),
                MaledictBlocks.BLIGHTED_SANDSTONE.get(),
                MaledictBlocks.CRACKED_BLIGHTED_SOIL.get(),
                MaledictBlocks.PALE_SALT_CRUST.get(),
                MaledictBlocks.BLIGHTED_SNOW.get(),
                MaledictBlocks.BLIGHTED_ICE.get(),
                MaledictBlocks.CRYING_TAINTED_ROCK.get(),
                MaledictBlocks.CRYING_TWISTED_ROCK.get(),
                MaledictBlocks.BLIGHTED_WITHER_SKULL.get(),
                MaledictBlocks.RELIQUARY_ALTAR.get(),
                MaledictBlocks.MNEMONIC_OBELISK.get(),
                MaledictBlocks.SOULWOOD_OBELISK.get(),
                MaledictBlocks.WITHERED_LEAF_LITTER.get(),
                MaledictBlocks.EXPOSED_SOULWOOD_ROOTS.get(),
                MaledictBlocks.SOULWOOD_STILT_ROOTS.get(),
                MaledictBlocks.FALLEN_SOULWOOD_BRANCHES.get(),
                MaledictBlocks.OFFERING_PEDESTAL.get(),
                MaledictBlocks.BLIGHTED_BEACON.get(),
                MaledictBlocks.UMBRAL_SPIRITED_GLASS.get(),
                MaledictBlocks.WITHERLIGHT_MUSHROOM.get(),
                MaledictBlocks.WITHERLIGHT_LAMP.get(),
                MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get(),
                MaledictBlocks.TAINTED_BLINDSKY_ORE.get(),
                MaledictBlocks.TAINTED_GLOAM_ANTIMONY_ORE.get(),
                MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get(),
                MaledictBlocks.TWISTED_BLINDSKY_ORE.get(),
                MaledictBlocks.TWISTED_GLOAM_ANTIMONY_ORE.get(),
                MaledictBlocks.AMALGAM.get(),
                MaledictBlocks.GLOAM_ANTIMONY_BLOCK.get(),
                MaledictBlocks.CRYSTALLIZED_LOG.get(),
                MaledictBlocks.CRYSTALLIZED_LEAVES.get(),
                MaledictBlocks.VENTSTONE.get(),
                MaledictBlocks.SULFUROUS_SEDIMENT.get(),
                MaledictBlocks.ASHEN_SULFUR_CLUSTER.get(),
                MaledictBlocks.GLOAM_ANTIMONY_CLUSTER.get(),
                MaledictBlocks.TAINTED_FLESH_COPPER_ORE.get(),
                MaledictBlocks.TWISTED_FLESH_COPPER_ORE.get(),
                MaledictBlocks.FLESH_COPPER_BLOCK.get(),
                MaledictBlocks.RAW_FLESH_COPPER_BLOCK.get(),
                MaledictBlocks.CUT_FLESH_COPPER.get(),
                MaledictBlocks.CUT_FLESH_COPPER_SLAB.get(),
                MaledictBlocks.CUT_FLESH_COPPER_STAIRS.get(),
                MaledictBlocks.FLESH_COPPER_PILLAR.get(),
                MaledictBlocks.FLESH_COPPER_GRATE.get(),
                MaledictBlocks.FLESH_COPPER_BULB.get(),
                MaledictBlocks.TAINTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.TWISTED_MALIGNANT_LEAD_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_ORE.get(),
                MaledictBlocks.LUMENFALL_BISMUTH_BLOCK.get()));
        for (var form : CrystalForm.values()) {
            blocks.add(form.block());
            for (var fire : CrystalFire.values()) blocks.add(form.lamp(fire));
        }
        return blocks;
    }
}
