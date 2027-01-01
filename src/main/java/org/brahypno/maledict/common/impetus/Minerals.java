package org.brahypno.maledict.common.impetus;

import com.sammy.malum.common.item.impetus.*;
import com.sammy.malum.registry.common.item.tabs.CreativeTabRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.List;
import java.util.Map;

public final class Minerals {
    public static final RegistryObject<CrackedImpetusItem> CRACKED = MaledictItems.ITEMS.register("cracked_dynamic_impetus",
            () -> new CrackedImpetusItem(new Item.Properties()) {
                @Override public Component getName(ItemStack stack) { return name(stack); }
            });
    public static final RegistryObject<ImpetusItem> WHOLE = MaledictItems.ITEMS.register("dynamic_impetus",
            () -> new ImpetusItem(new Item.Properties().durability(800).setNoRepair()) {
                @Override public Component getName(ItemStack stack) { return name(stack); }
            }.setCrackedVariant(CRACKED));
    public static final RegistryObject<NodeItem> NODE = MaledictItems.ITEMS.register("dynamic_mineral_node",
            () -> new NodeItem(new Item.Properties()) {
                @Override public Component getName(ItemStack stack) { return name(stack); }
            });

    public static final List<RegistryObject<? extends Item>> FORMS = List.of(CRACKED, WHOLE, NODE);
    public static volatile Map<ResourceLocation, MineralDefinition> visible = Map.of();

    public static ResourceLocation material(ItemStack stack) {
        if (stack.getTag() == null) return null;
        String value = stack.getTag().getString("Material");
        return value.isEmpty() ? null : ResourceLocation.tryParse(value);
    }

    public static ItemStack stack(Item item, ResourceLocation id) {
        ItemStack result = new ItemStack(item);
        result.getOrCreateTag().putString("Material", id.toString());
        return result;
    }

    public static Component name(ItemStack stack) {
        ResourceLocation id = material(stack);
        var mineral = id == null ? null : visible.get(id);
        String key = stack.getDescriptionId();
        if (mineral == null) return Component.translatable(key);
        Component label = mineral.translation().isEmpty()
                ? mineral.product().getDescription() : Component.translatable(mineral.translation());
        return Component.translatable(key + ".named", label);
    }

    public static void register(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, Minerals::populate);
    }

    private static void populate(BuildCreativeModeTabContentsEvent event) {
        var entries = event.getEntries();
        for (var iterator = entries.iterator(); iterator.hasNext();) {
            var stack = iterator.next().getKey();
            if ((stack.is(WHOLE.get()) || stack.is(CRACKED.get())) && material(stack) == null) {
                iterator.remove();
            }
        }
        if (event.getTab() != CreativeTabRegistry.METALLURGY.get()) return;
        // Keep the two alchemical items last, so each nine-slot row holds three complete groups.
        var end = ItemRegistry.CRACKED_ALCHEMICAL_IMPETUS.get().getDefaultInstance();
        boolean hasEnd = entries.contains(end);
        for (var id : visible.keySet().stream().sorted().toList()) {
            for (var form : FORMS) {
                var variant = stack(form.get(), id);
                if (hasEnd) entries.putBefore(end, variant, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                else event.accept(variant);
            }
        }
    }
}
