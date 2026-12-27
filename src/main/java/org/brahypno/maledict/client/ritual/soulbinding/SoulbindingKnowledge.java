package org.brahypno.maledict.client.ritual.soulbinding;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;

import java.util.function.Consumer;

/** Login sync can precede JEI startup. Keep the player's state across recipe reloads only. */
@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class SoulbindingKnowledge {
    private static boolean known;
    private static Consumer<Boolean> listener;

    public static void setRecipeListener(Consumer<Boolean> callback) {
        listener = callback;
        refreshRecipes();
    }

    public static void update(boolean value) {
        if (known == value)
            return;
        known = value;
        refreshRecipes();
    }

    public static void refreshRecipes() {
        if (listener != null)
            listener.accept(known);
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        update(false);
    }

    private SoulbindingKnowledge() {}
}
