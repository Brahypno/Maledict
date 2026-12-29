package org.brahypno.maledict.client.jei;

import com.sammy.malum.compability.jei.JEIHandler;
import com.sammy.malum.core.handlers.hiding.HiddenTagHandler;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.impetus.Minerals;
import org.brahypno.maledict.client.ritual.soulbinding.SoulbindingKnowledge;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.priestess.EidolonOfTheHighPriestessItem;
import org.brahypno.maledict.common.ritual.invocation.InvocationRite;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingRite;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

@JeiPlugin
public final class MaledictJeiPlugin implements IModPlugin {
    private UUID hiddenItemListener;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "recipe_visibility");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        Minerals.FORMS.forEach(form -> registration.registerSubtypeInterpreter(form.get(),
                (stack, context) -> java.util.Objects.toString(Minerals.material(stack), "")));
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
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        if (level != null)
            registration.addRecipes(JEIHandler.RITES, OfferingDisplay.pages(level, registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        // Replace only the two spirit-only summaries with their searchable variants.
        if (Minecraft.getInstance().level != null) {
            var manager = runtime.getRecipeManager();
            manager.hideRecipes(JEIHandler.RITES, List.of(InvocationRite.get(), SoulbindingRite.get()));
            // Retain the exact registered pages. Never unhide the original spirit-only summary.
            var rites = manager.createRecipeLookup(JEIHandler.RITES).get()
                    .filter(rite -> rite instanceof OfferingDisplay && SoulbindingRite.IDENTIFIER.equals(rite.identifier))
                    .toList();
            var seals = manager.createRecipeLookup(JEIHandler.SPIRIT_INFUSION).includeHidden().get()
                    .filter(recipe -> recipe.output.is(MaledictItems.SOULBINDING_SEAL.get()))
                    .toList();
            SoulbindingKnowledge.setRecipeListener(known -> {
                if (known) {
                    manager.unhideRecipes(JEIHandler.RITES, rites);
                    // Learning the rite must not reveal ingredients still hidden by Malum (e.g. void salts).
                    var hidden = HiddenTagHandler.tagsToHide();
                    var visible = seals.stream().filter(recipe ->
                            Stream.concat(Stream.of(recipe.input), recipe.extraItems.stream())
                                    .flatMap(input -> input.getStacks().stream())
                                    .noneMatch(stack -> hidden.stream().anyMatch(stack::is))).toList();
                    manager.unhideRecipes(JEIHandler.SPIRIT_INFUSION, visible);
                } else {
                    manager.hideRecipes(JEIHandler.RITES, rites);
                    manager.hideRecipes(JEIHandler.SPIRIT_INFUSION, seals);
                }
            });
            // Malum rebuilds its hidden recipes in an unordered listener. Apply our gate afterwards.
            hiddenItemListener = HiddenTagHandler.registerHiddenItemListener(
                    () -> Minecraft.getInstance().tell(SoulbindingKnowledge::refreshRecipes));
        }
        hideRecipesMatchingOutputs(runtime.getRecipeManager(), JEIHandler.WEEPING_WELL,
                                   recipe -> recipe.output,
                                   stack -> stack.is(MaledictItems.HANGMAN_FOOL.get()) && HangmanFoolItem.stage(stack) == 1);
    }

    @Override
    public void onRuntimeUnavailable() {
        if (hiddenItemListener != null) {
            HiddenTagHandler.removeListener(hiddenItemListener);
            hiddenItemListener = null;
        }
        SoulbindingKnowledge.setRecipeListener(null);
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
