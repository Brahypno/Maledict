package org.brahypno.maledict.data;

import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EntityType;
import org.brahypno.maledict.registry.MaledictItems;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.LootingEnchantFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithLootingCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity.BossDifficulty;
import org.brahypno.maledict.registry.MaledictEntities;

import java.util.function.BiConsumer;

/**
 * 无常常规掉落表：四档难度各一张 ID、内容相同；SIMPLE 用的就是实体默认路径
 * {@code maledict:entities/first_vicissitude}，其余三档已被存档、{@code /loot} 与文档引用，不能合并。
 */
public final class MaledictEntityLoot implements LootTableSubProvider {

    /**
     * 深岩珍金块的块数：两块即 18 个珍金锭。
     */
    private static final float CTHONIC_GOLD_BLOCKS = 2.0F;

    private static final float NULL_SLATE = 6.0F;

    private static final float VOID_SALTS = 6.0F;

    @Override
    public void generate(BiConsumer<ResourceLocation, LootTable.Builder> output) {
        var manylimb = MaledictEntities.MANYLIMB.get();
        var congregate = MaledictEntities.CONGREGATE.get();
        output.accept(congregate.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(congregate, Items.ROTTEN_FLESH, 3, 6)));
        output.accept(MaledictEntities.CONGREGATE_FRAGMENT.get().getDefaultLootTable(), LootTable.lootTable());
        var crowned = MaledictEntities.HOLLOW_CROWNED.get();
        output.accept(crowned.getDefaultLootTable(), LootTable.lootTable()
                .withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .when(LootItemKilledByPlayerCondition.killedByPlayer())
                        .when(LootItemRandomChanceWithLootingCondition.randomChanceAndLootingBoost(0.25F, 0.05F))
                        .add(LootItem.lootTableItem(MaledictItems.HOLLOW_SCEPTER.get())))
                .withPool(drop(crowned, MaledictItems.SALT.get(), 2, 5))
                .withPool(drop(crowned, Items.IRON_NUGGET, 3, 8))
                .withPool(drop(crowned, Items.POLISHED_BLACKSTONE_BRICKS, 1, 3)));
        var keeper = MaledictEntities.KEEPER.get();
        output.accept(keeper.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(keeper, MaledictItems.SALT.get(), 1, 3))
                .withPool(drop(keeper, Items.POLISHED_BLACKSTONE_BRICKS, 0, 2)));
        var priest = MaledictEntities.PRIEST.get();
        output.accept(priest.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(priest, MaledictItems.SALT.get(), 1, 2))
                .withPool(drop(priest, Items.DEEPSLATE, 0, 2)));
        var smith = MaledictEntities.SMITH.get();
        output.accept(smith.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(smith, MaledictItems.SALT.get(), 1, 2))
                .withPool(drop(smith, Items.TUFF, 0, 2)));
        var remnant = MaledictEntities.REMNANT.get();
        output.accept(remnant.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(remnant, MaledictItems.SALT.get(), 1, 2))
                .withPool(drop(remnant, Items.BONE, 0, 2)));
        var carnal = MaledictEntities.CARNAL.get();
        output.accept(carnal.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(carnal, Items.ROTTEN_FLESH, 2, 5)));
        var insatiate = MaledictEntities.INSATIATE.get();
        output.accept(insatiate.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(insatiate, Items.ROTTEN_FLESH, 2, 5)));
        output.accept(manylimb.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(manylimb, Items.STRING, 2, 5))
                .withPool(drop(manylimb, Items.SPIDER_EYE, 0, 2)));
        var ossiferous = MaledictEntities.OSSIFEROUS.get();
        output.accept(ossiferous.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(ossiferous, Items.BONE, 4, 8))
                .withPool(drop(ossiferous, MaledictItems.BONE_SPIKE.get(), 1, 2)));
        var proliferant = MaledictEntities.PROLIFERANT.get();
        output.accept(proliferant.getDefaultLootTable(), LootTable.lootTable()
                .withPool(drop(proliferant, ItemRegistry.LIVING_FLESH.get(), 1, 2)));
        output.accept(MaledictEntities.RAVEN.get().getDefaultLootTable(), LootTable.lootTable());
        for (BossDifficulty difficulty : BossDifficulty.values()) {
            output.accept(difficulty.lootTable(), table());
        }
    }

    private static LootPool.Builder drop(EntityType<?> type, Item item, int min, int max) {
        return LootPool.lootPool()
                .when(LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.KILLER,
                        EntityPredicate.Builder.entity().of(type)).invert())
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                        .apply(LootingEnchantFunction.lootingMultiplier(UniformGenerator.between(0, 1))));
    }

    private static LootTable.Builder table() {
        return LootTable.lootTable()
                        .withPool(pool(ItemRegistry.BLOCK_OF_CTHONIC_GOLD.get(), CTHONIC_GOLD_BLOCKS))
                        .withPool(pool(ItemRegistry.NULL_SLATE.get(), NULL_SLATE))
                        .withPool(pool(ItemRegistry.VOID_SALTS.get(), VOID_SALTS));
    }

    private static LootPool.Builder pool(Item item, float count) {
        return LootPool.lootPool()
                       .setRolls(ConstantValue.exactly(1.0F))
                       .add(LootItem.lootTableItem(item)
                                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(count))));
    }
}
