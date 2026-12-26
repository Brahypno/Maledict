package org.brahypno.maledict.client.jei;

import com.sammy.malum.compability.jei.JEIHandler;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.priestess.EidolonOfTheHighPriestessItem;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.function.Function;
import java.util.function.Predicate;

@JeiPlugin
public final class MaledictJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "recipe_visibility");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(MaledictItems.INVOCATION_SIGIL.get(), (stack, context) -> {
            var id = InvocationSigilItem.definitionId(stack);
            return id == null ? "" : id.toString();
        });
        registration.registerSubtypeInterpreter(MaledictItems.HANGMAN_FOOL.get(),
                                                (stack, context) -> "stage_" + HangmanFoolItem.stage(stack));
        registration.registerSubtypeInterpreter(MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get(),
                                                (stack, context) -> "stage_" + EidolonOfTheHighPriestessItem.stage(stack));
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new OfferingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(MaledictItems.OFFERING_PEDESTAL.get().getDefaultInstance(), OfferingCategory.TYPE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level != null)
            registration.addRecipes(OfferingCategory.TYPE, OfferingDisplay.pages(level));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        // Add further recipe categories and output NBT conditions here.
        hideRecipesMatchingOutputs(runtime.getRecipeManager(), JEIHandler.WEEPING_WELL,
                                   recipe -> recipe.output,
                                   stack -> stack.is(MaledictItems.HANGMAN_FOOL.get()) && HangmanFoolItem.stage(stack) == 1);
    }

    /**
     * The output condition can inspect NBT without hiding every recipe for the item's registry ID.
     */
    private static <T> void hideRecipesMatchingOutputs(
            IRecipeManager manager, RecipeType<T> type,
            Function<T, ItemStack> output,
            Predicate<ItemStack> hiddenOutput) {
        var hiddenRecipes = manager.createRecipeLookup(type).includeHidden().get()
                                   .filter(recipe -> hiddenOutput.test(output.apply(recipe)))
                                   .toList();
        manager.hideRecipes(type, hiddenRecipes);
    }
}
