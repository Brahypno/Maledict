package org.brahypno.maledict.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.compat.maid.MaledictMaidIntegration;

public final class MaledictCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Maledict.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MALEDICT = CREATIVE_TABS.register("maledict", () ->
            CreativeModeTab.builder()
                           .title(Component.translatable("itemGroup.maledict"))
                           .icon(() -> MaledictItems.INCURSUS_BLADE.get().getDefaultInstance())
                           .displayItems((parameters, output) -> {
                               for (String target : org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem.TARGETS) {
                                   output.accept(org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem.create(target));
                               }
                               output.accept(MaledictItems.INCURSUS_BLADE.get());
                               output.accept(MaledictItems.LOVER_AXE.get());
                               output.accept(MaledictItems.MELTFALL_AXE.get());
                               output.accept(MaledictItems.REMEMBRANCE_BOW.get());
                               output.accept(MaledictItems.ELEGY_BOW.get());
                               output.accept(MaledictItems.CANKERBRINGER.get());
                               output.accept(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get());
                               if (ModList.get().isLoaded(MaledictMaidIntegration.MAID_MOD_ID)){
                                   output.accept(MaledictItems.YEARNING_SWORD.get());
                                   output.accept(MaledictItems.FORSAKEN_VOW.get());
                               }
                               output.accept(MaledictItems.MNEMONIC_OBELISK.get());
                               output.accept(MaledictItems.SOULWOOD_OBELISK.get());
                               output.accept(MaledictItems.TAINTED_MALIGNANT_LEAD_ORE.get());
                               output.accept(MaledictItems.TWISTED_MALIGNANT_LEAD_ORE.get());
                               output.accept(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get());
                               output.accept(MaledictItems.LUMENFALL_BISMUTH_ORE.get());
                               output.accept(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get());
                               output.accept(MaledictItems.LUMENFALL_BISMUTH_INGOT.get());
                               output.accept(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get());
                               output.accept(MaledictItems.WITHERED_LEAF_LITTER.get());
                               output.accept(MaledictItems.EXPOSED_SOULWOOD_ROOTS.get());
                               output.accept(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get());
                               output.accept(MaledictItems.WITHERLIGHT_MUSHROOM.get());
                               output.accept(MaledictItems.WITHERLIGHT_LAMP.get());
                               output.accept(MaledictItems.STRANGE_CRYSTAL_SPIKE.get());
                               output.accept(MaledictItems.STRANGE_CRYSTAL_BLOCK.get());
                               output.accept(MaledictItems.CRYING_TAINTED_ROCK.get());
                               output.accept(MaledictItems.CRYING_TWISTED_ROCK.get());
                               output.accept(MaledictItems.BLIGHTED_WITHER_SKULL.get());
                               output.accept(MaledictItems.BLIGHTED_STAR.get());
                               output.accept(MaledictItems.LIGHT_FRAGMENT.get());
                               output.accept(MaledictItems.RAVEN_FEATHER.get());
                               output.accept(MaledictItems.SOULBINDING_SCROLL.get());
                               output.accept(MaledictItems.SOULBINDING_SEAL.get());
                               output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get());
                               output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get());
                               output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get());
                               output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get());
                               output.accept(MaledictItems.BARON_CEREMONIAL_STAFF.get());
                               output.accept(MaledictItems.SACRED_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.WICKED_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.ARCANE_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.ELDRITCH_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.AERIAL_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.AQUEOUS_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.EARTHEN_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.INFERNAL_SPIRIT_ARROW.get());
                               output.accept(MaledictItems.AGE_OF_ENLIGHTENMENT.get());
                               output.accept(MaledictItems.EMPEROR_IN_THE_EGGSHELL.get());
                               for (int stage = 0; stage <= 3; stage++) {
                                   output.accept(org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem.create(stage));
                               }
                               for (int stage = 0; stage <= 3; stage++) {
                                   output.accept(org.brahypno.maledict.common.item.curio.priestess.EidolonOfTheHighPriestessItem.create(stage));
                               }
                               output.accept(MaledictItems.BLEEDING_EYE.get());
                               output.accept(MaledictItems.RUNE_OF_SATIATION.get());
                               output.accept(MaledictItems.RUNE_OF_DECAY.get());
                               output.accept(MaledictItems.RUNE_OF_THE_PACK.get());
                               output.accept(MaledictItems.RUNE_OF_RIPENING.get());
                               output.accept(MaledictItems.RUNE_OF_STAGNANT_EVOLUTION.get());
                               output.accept(MaledictItems.RUNE_OF_ROTTEN_BONE.get());
                               output.accept(MaledictItems.RUNE_OF_MELANCHOLIA.get());
                               output.accept(MaledictItems.RUNE_OF_BLISS.get());
                               output.accept(MaledictItems.RUNE_OF_THE_FALLEN.get());
                               output.accept(MaledictItems.LIGHTFALL_CODEX.get());
                               output.accept(MaledictItems.WEEPING_WITHER_SPAWN_EGG.get());
                               output.accept(MaledictItems.WEEPING_WITHER_SKELETON_SPAWN_EGG.get());
                               output.accept(MaledictItems.DEMIURGE_STATUE_SPAWN_EGG.get());
                               output.accept(MaledictItems.DEMIURGE_STATUE_AWAKENED_SPAWN_EGG.get());
                               output.accept(MaledictItems.FIRST_VICISSITUDE_PHASE_ONE_SPAWN_EGG.get());
                               output.accept(MaledictItems.FIRST_VICISSITUDE_PHASE_TWO_SPAWN_EGG.get());
                               output.accept(MaledictItems.RAVEN_SPAWN_EGG.get());
                           })
                           .build());

    private MaledictCreativeTabs() {
    }
}
