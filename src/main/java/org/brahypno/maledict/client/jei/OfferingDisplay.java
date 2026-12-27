package org.brahypno.maledict.client.jei;

import com.sammy.malum.common.spiritrite.TotemicRiteEffect;
import com.sammy.malum.common.spiritrite.TotemicRiteType;
import com.sammy.malum.core.handlers.hiding.HiddenTagHandler;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritRiteRegistry;
import com.sammy.malum.registry.common.item.ItemRegistry;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.common.ritual.invocation.InvocationRite;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.common.ritual.invocation.InvocationSpawns;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingData;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingRite;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingRitual;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictRecipeTypes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Client-only views. Only the original rites participate in world assembly. */
public final class OfferingDisplay extends TotemicRiteType {
    private final boolean soulwood;
    private final List<ItemStack> offerings;

    private OfferingDisplay(TotemicRiteType rite, boolean soulwood, List<ItemStack> offerings) {
        super(rite.identifier, rite.spirits.toArray(MalumSpiritType[]::new));
        this.soulwood = soulwood;
        this.offerings = offerings;
    }

    static List<TotemicRiteType> pages(Level level) {
        var pages = new ArrayList<TotemicRiteType>();
        level.getRecipeManager().getAllRecipesFor(MaledictRecipeTypes.INVOCATION.get()).stream()
                .filter(InvocationSpawns::supports)
                .sorted(Comparator.comparing(definition -> definition.id()))
                .forEach(definition -> pages.add(new OfferingDisplay(InvocationRite.get(), definition.soulwood(),
                        List.of(InvocationSigilItem.create(definition.id())))));
        // Malum hides a whole recipe if even one of its rotating examples is gated.
        var hidden = HiddenTagHandler.tagsToHide();
        var tools = ForgeRegistries.ITEMS.getValues().stream()
                .map(item -> item.getDefaultInstance())
                .filter(SoulbindingRitual::isSoulBindable)
                .filter(stack -> hidden.stream().noneMatch(stack::is))
                .toList();
        if (!tools.isEmpty()){
            pages.add(new OfferingDisplay(SoulbindingRite.get(), true, tools));
            pages.add(new OfferingDisplay(SoulbindingRite.get(), false, tools.stream().map(stack -> {
                ItemStack tool = stack.copy();
                SoulbindingData.arm(tool);
                return tool;
            }).toList()));
        }
        return pages;
    }

    public void addOfferings(IRecipeLayoutBuilder builder) {
        var base = soulwood ? ItemRegistry.SOULWOOD_TOTEM_BASE : ItemRegistry.RUNEWOOD_TOTEM_BASE;
        builder.addSlot(RecipeIngredientRole.CATALYST, 63, 139).addItemStack(base.get().getDefaultInstance());
        addPedestal(builder, 108, offerings);
        if (soulwood && SoulbindingRite.IDENTIFIER.equals(identifier))
            addPedestal(builder, 18, List.of(MaledictItems.SOULBINDING_SEAL.get().getDefaultInstance()));
    }

    private static void addPedestal(IRecipeLayoutBuilder builder, int x, List<ItemStack> items) {
        builder.addSlot(RecipeIngredientRole.INPUT, x, 101).addItemStacks(items);
        builder.addSlot(RecipeIngredientRole.CATALYST, x, 121)
                .addItemStack(MaledictItems.OFFERING_PEDESTAL.get().getDefaultInstance());
    }

    @Override
    public String translationIdentifier(boolean corrupted) {
        if (SoulbindingRite.IDENTIFIER.equals(identifier))
            return soulwood ? "jei.maledict.offering.arm" : "jei.maledict.offering.release";
        return super.translationIdentifier(soulwood);
    }

    // Malum calls these from its constructor, after assigning the original identifier.
    @Override
    protected TotemicRiteEffect getNaturalRiteEffect() {
        return SpiritRiteRegistry.getRite(identifier).getRiteEffect(false);
    }

    @Override
    protected TotemicRiteEffect getCorruptedEffect() {
        return SpiritRiteRegistry.getRite(identifier).getRiteEffect(true);
    }
}
