package org.brahypno.maledict.client.jei;

import com.sammy.malum.core.handlers.hiding.HiddenTagHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.common.ritual.invocation.InvocationDefinition;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.common.ritual.invocation.InvocationSpawns;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingData;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingRitual;
import org.brahypno.maledict.registry.MaledictRecipeTypes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

record OfferingDisplay(boolean soulwood, boolean invocation, List<ItemStack> center, Component result) {
    boolean needsSeal() {
        return !invocation && soulwood;
    }

    static List<OfferingDisplay> pages(Level level) {
        var pages = new ArrayList<OfferingDisplay>();
        level.getRecipeManager().getAllRecipesFor(MaledictRecipeTypes.INVOCATION.get()).stream()
                .filter(InvocationSpawns::supports)
                .sorted(Comparator.comparing(InvocationDefinition::id))
                .forEach(definition -> pages.add(invoke(definition)));
        // Malum hides a whole recipe if even one of its rotating examples is gated.
        var hidden = HiddenTagHandler.tagsToHide();
        var tools = ForgeRegistries.ITEMS.getValues().stream()
                .map(item -> item.getDefaultInstance())
                .filter(SoulbindingRitual::isSoulBindable)
                .filter(stack -> hidden.stream().noneMatch(stack::is))
                .toList();
        if (!tools.isEmpty()){
            pages.add(new OfferingDisplay(true, false, tools, Component.translatable("jei.maledict.offering.arm")));
            pages.add(new OfferingDisplay(false, false, tools.stream().map(stack -> {
                ItemStack tool = stack.copy();
                SoulbindingData.arm(tool);
                return tool;
            }).toList(), Component.translatable("jei.maledict.offering.release")));
        }
        return pages;
    }

    private static OfferingDisplay invoke(InvocationDefinition definition) {
        var name = ForgeRegistries.ENTITY_TYPES.getValue(definition.entity()).getDescription().copy();
        if (!definition.variant().equals("default"))
            name.append(" (").append(Component.translatable("invocation.maledict.variant." + definition.variant())).append(")");
        return new OfferingDisplay(definition.soulwood(), true, List.of(InvocationSigilItem.create(definition.id())), name);
    }
}
