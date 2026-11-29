package org.brahypno.maledict.client.tooltip;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictItems;

/** Item-to-artwork registrations on the client MOD bus. */
@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MaledictTooltipBackgrounds {
    public static final TooltipBackground AGE_OF_ENLIGHTENMENT = new TooltipBackground(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                    "textures/gui/tooltip/age_of_enlightenment.png"),
            96, 144,
            // Keep the whole shoulder and primary feathers inside the fixed upper corners.
            new TooltipFrameLayout.Insets(36, 88, 36, 28),
            // Match the artwork's inner rail to the vanilla silhouette; spare transparent pixels
            // lie underneath the vanilla background instead of leaving a visible gap.
            new TooltipFrameLayout.Insets(25, 22, 25, 22),
            TooltipBackground.Mode.DECORATE, TooltipBackground.EdgeMode.STRETCH,
            new TooltipBackground.TopDecoration(
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                            "textures/gui/tooltip/age_of_enlightenment_crest.png"),
                    72, 24, 72, 24, 2));

    public static final TooltipBackground HANGMAN_FOOL = new TooltipBackground(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                    "textures/gui/tooltip/hangman_fool.png"),
            96, 144,
            // Wings remain in the fixed lower corners; only the bare upper rails stretch.
            new TooltipFrameLayout.Insets(32, 20, 32, 104),
            new TooltipFrameLayout.Insets(23, 14, 23, 15),
            TooltipBackground.Mode.DECORATE, TooltipBackground.EdgeMode.STRETCH);

    public static final TooltipBackground EMPEROR_IN_THE_EGGSHELL = new TooltipBackground(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                    "textures/gui/tooltip/emperor_in_the_eggshell.png"),
            132, 134,
            // Keep the overlapping plates whole where they wrap across adjacent rails.
            new TooltipFrameLayout.Insets(55, 64, 55, 49),
            new TooltipFrameLayout.Insets(19, 14, 19, 15),
            TooltipBackground.Mode.REPLACE, TooltipBackground.EdgeMode.STRETCH,
            new TooltipBackground.TopDecoration(
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                            "textures/gui/tooltip/emperor_in_the_eggshell_crest.png"),
                    72, 28, 72, 28, 2));

    public static final TooltipBackground EIDOLON_OF_THE_HIGH_PRIESTESS = new TooltipBackground(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                    "textures/gui/tooltip/eidolon_of_the_high_priestess.png"),
            136, 120,
            new TooltipFrameLayout.Insets(49, 45, 49, 40),
            new TooltipFrameLayout.Insets(20, 15, 20, 18),
            TooltipBackground.Mode.REPLACE, TooltipBackground.EdgeMode.TILE,
            new TooltipBackground.TopDecoration(
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                            "textures/gui/tooltip/eidolon_of_the_high_priestess_crest.png"),
                    100, 42, 100, 42, 2),
            new TooltipBackground.BottomDecoration(
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                            "textures/gui/tooltip/eidolon_of_the_high_priestess_footer.png"),
                    76, 30, 76, 30, 3));

    public static final TooltipBackground AUFHEBEN_LIGHTWARD = new TooltipBackground(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                    "textures/gui/tooltip/aufheben_lightward.png"),
            126, 128,
            new TooltipFrameLayout.Insets(44, 26, 44, 26),
            new TooltipFrameLayout.Insets(18, 14, 18, 21),
            TooltipBackground.Mode.REPLACE, TooltipBackground.EdgeMode.TILE_HORIZONTAL,
            new TooltipBackground.TopDecoration(
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                            "textures/gui/tooltip/aufheben_lightward_crest.png"),
                    104, 42, 104, 42, 2),
            new TooltipBackground.BottomDecoration(
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                            "textures/gui/tooltip/aufheben_lightward_footer.png"),
                    84, 27, 84, 27, 3));

    private MaledictTooltipBackgrounds() {}

    @SubscribeEvent
    public static void register(RegisterTooltipBackgroundsEvent event) {
        event.register(MaledictItems.AGE_OF_ENLIGHTENMENT.get(), AGE_OF_ENLIGHTENMENT);
        event.register(MaledictItems.HANGMAN_FOOL.get(), HANGMAN_FOOL);
        event.register(MaledictItems.EMPEROR_IN_THE_EGGSHELL.get(), EMPEROR_IN_THE_EGGSHELL);
        event.register(MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get(), EIDOLON_OF_THE_HIGH_PRIESTESS);
        event.register(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get(), AUFHEBEN_LIGHTWARD);
        event.register(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get(), AUFHEBEN_LIGHTWARD);
        event.register(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get(), AUFHEBEN_LIGHTWARD);
        event.register(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get(), AUFHEBEN_LIGHTWARD);
    }
}
