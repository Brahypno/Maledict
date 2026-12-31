package org.brahypno.maledict.registry;

import org.brahypno.maledict.common.realm.CrystalForm;
import org.brahypno.maledict.common.realm.CrystalPrototype;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.fml.ModList;
import org.brahypno.maledict.compat.irons.Transcendence;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.priestess.EidolonOfTheHighPriestessItem;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.compat.goety.GoetyIntegration;

public final class MaledictCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Maledict.MODID);

    public static final RegistryObject<CreativeModeTab> MALEDICT = CREATIVE_TABS.register("maledict", () ->
            CreativeModeTab.builder()
                           .title(Component.translatable("itemGroup.maledict"))
                           .icon(() -> MaledictItems.INCURSUS_BLADE.get().getDefaultInstance())
                           .displayItems(MaledictCreativeTabs::displayMainItems)
                           .build());

    public static final RegistryObject<CreativeModeTab> LIGHTFALL_REMAINS = CREATIVE_TABS.register("lightfall_remains", () ->
            CreativeModeTab.builder()
                           .title(Component.translatable("itemGroup.maledict.lightfall_remains"))
                           .icon(() -> MaledictItems.WITHERLIGHT_LAMP.get().getDefaultInstance())
                           .withTabsBefore(MALEDICT.getId())
                           .displayItems(MaledictCreativeTabs::displayLightfallItems)
                           .build());

    private static void displayLightfallItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        output.accept(MaledictItems.WITHERED_LEAF_LITTER.get());
        output.accept(MaledictItems.EXPOSED_SOULWOOD_ROOTS.get());
        output.accept(MaledictItems.BLIGHTED_SAND.get());
        output.accept(MaledictItems.BLIGHTED_SANDSTONE.get());
        output.accept(MaledictItems.CRACKED_BLIGHTED_SOIL.get());
        output.accept(MaledictItems.PALE_SALT_CRUST.get());
        output.accept(MaledictItems.BLIGHTED_SNOW.get());
        output.accept(MaledictItems.BLIGHTED_ICE.get());
        output.accept(MaledictItems.AMALGAM.get());
        output.accept(MaledictItems.MERCURIAL_REMNANT_BUCKET.get());
        output.accept(MaledictItems.SALT.get());
        output.accept(MaledictItems.SOULWOOD_STILT_ROOTS.get());
        output.accept(MaledictItems.FALLEN_SOULWOOD_BRANCHES.get());
        output.accept(MaledictItems.WITHERLIGHT_MUSHROOM.get());
        output.accept(MaledictItems.WITHERLIGHT_LAMP.get());
        output.accept(MaledictItems.OFFERING_PEDESTAL.get());
        output.accept(MaledictItems.BLIGHTED_BEACON.get());
        output.accept(MaledictItems.UMBRAL_SPIRITED_GLASS.get());
        output.accept(MaledictItems.VENTSTONE.get());
        output.accept(MaledictItems.SULFUROUS_SEDIMENT.get());
        output.accept(MaledictItems.ASHEN_SULFUR_CLUSTER.get());
        output.accept(MaledictItems.ASHEN_SULFUR.get());

        output.accept(CrystalForm.HOLLOW.block());
        output.accept(MaledictItems.CRYSTALLIZED_LOG.get());
        output.accept(MaledictItems.CRYSTALLIZED_LEAVES.get());
        var specimens = CrystalPrototype.displayForms();
        for (var source : specimens) {
            if (source.plant()) output.accept(source.item());
        }
        for (var form : CrystalForm.values()) {
            if (form.mob != null) output.accept(form.block());
        }
        for (var source : specimens) {
            if (!source.plant()) output.accept(source.item());
        }
    }

    private static void displayMainItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        output.accept(MaledictItems.LIGHTFALL_CODEX.get());
        if (ModList.get().isLoaded("irons_spellbooks") && Transcendence.MODERN) {
            output.accept(Transcendence.Upgrades.RUNE.get());
            output.accept(Transcendence.Upgrades.ORB.get());
        }
        output.accept(MaledictItems.TERMINAL_CINNABAR.get());
        output.accept(MaledictItems.BLINDSKY.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_BLOCK.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_CLUSTER.get());
        output.accept(MaledictItems.TAINTED_TERMINAL_CINNABAR_ORE.get());
        output.accept(MaledictItems.TAINTED_BLINDSKY_ORE.get());
        output.accept(MaledictItems.TAINTED_GLOAM_ANTIMONY_ORE.get());
        output.accept(MaledictItems.TWISTED_TERMINAL_CINNABAR_ORE.get());
        output.accept(MaledictItems.TWISTED_BLINDSKY_ORE.get());
        output.accept(MaledictItems.TWISTED_GLOAM_ANTIMONY_ORE.get());
        output.accept(MaledictItems.TAINTED_FLESH_COPPER_ORE.get());
        output.accept(MaledictItems.TWISTED_FLESH_COPPER_ORE.get());
        output.accept(MaledictItems.RAW_FLESH_COPPER.get());
        output.accept(MaledictItems.RAW_FLESH_COPPER_BLOCK.get());
        output.accept(MaledictItems.FLESH_COPPER_INGOT.get());
        output.accept(MaledictItems.FLESH_COPPER_BLOCK.get());
        output.accept(MaledictItems.CUT_FLESH_COPPER.get());
        output.accept(MaledictItems.CUT_FLESH_COPPER_SLAB.get());
        output.accept(MaledictItems.CUT_FLESH_COPPER_STAIRS.get());
        output.accept(MaledictItems.FLESH_COPPER_PILLAR.get());
        output.accept(MaledictItems.FLESH_COPPER_GRATE.get());
        output.accept(MaledictItems.FLESH_COPPER_BULB.get());
        output.accept(MaledictItems.TAINTED_MALIGNANT_LEAD_ORE.get());
        output.accept(MaledictItems.TWISTED_MALIGNANT_LEAD_ORE.get());
        output.accept(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get());
        output.accept(MaledictItems.LUMENFALL_BISMUTH_ORE.get());
        output.accept(MaledictItems.LUMENFALL_BISMUTH_BLOCK.get());
        output.accept(MaledictItems.LUMENFALL_BISMUTH_INGOT.get());
        output.accept(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get());
        output.accept(MaledictItems.LIGHT_FRAGMENT.get());
        output.accept(MaledictItems.RAVEN_FEATHER.get());
        output.accept(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get());

        output.accept(MaledictItems.MNEMONIC_OBELISK.get());
        output.accept(MaledictItems.SOULWOOD_OBELISK.get());
        output.accept(MaledictItems.SOULBINDING_SCROLL.get());
        output.accept(MaledictItems.SOULBINDING_SEAL.get());
        for (String target : InvocationSigilItem.TARGETS) {
            output.accept(InvocationSigilItem.create(target));
        }
        output.accept(MaledictItems.CRYING_TAINTED_ROCK.get());
        output.accept(MaledictItems.CRYING_TWISTED_ROCK.get());
        output.accept(MaledictItems.BLIGHTED_WITHER_SKULL.get());
        output.accept(MaledictItems.BLIGHTED_STAR.get());
        output.accept(MaledictItems.BLEEDING_EYE.get());

        output.accept(MaledictItems.INCURSUS_BLADE.get());
        if (ModList.get().isLoaded("touhou_little_maid")){
            output.accept(MaledictItems.YEARNING_SWORD.get());
            output.accept(MaledictItems.FORSAKEN_VOW.get());
        }
        output.accept(MaledictItems.MELTFALL_AXE.get());
        output.accept(MaledictItems.LOVER_AXE.get());
        output.accept(MaledictItems.REMEMBRANCE_BOW.get());
        output.accept(MaledictItems.ELEGY_BOW.get());
        output.accept(MaledictItems.BARON_CEREMONIAL_STAFF.get());
        output.accept(MaledictItems.PITCH_BLACK_TOWER.get());
        output.accept(MaledictItems.CANKERBRINGER.get());
        output.accept(MaledictItems.BONE_SPIKE.get());
        output.accept(MaledictItems.BONE_ARROW.get());
        output.accept(MaledictItems.SACRED_SPIRIT_ARROW.get());
        output.accept(MaledictItems.WICKED_SPIRIT_ARROW.get());
        output.accept(MaledictItems.ARCANE_SPIRIT_ARROW.get());
        output.accept(MaledictItems.ELDRITCH_SPIRIT_ARROW.get());
        output.accept(MaledictItems.AERIAL_SPIRIT_ARROW.get());
        output.accept(MaledictItems.AQUEOUS_SPIRIT_ARROW.get());
        output.accept(MaledictItems.EARTHEN_SPIRIT_ARROW.get());
        output.accept(MaledictItems.INFERNAL_SPIRIT_ARROW.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_SWORD.get());
        output.accept(MaledictItems.HOLLOW_SCEPTER.get());
        if (ModList.get().isLoaded("irons_spellbooks")) {
            output.accept(org.brahypno.maledict.compat.irons.Banquet.STAFF.get());
        }
        output.accept(MaledictItems.OWNERLESS_CIRCLET.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_PICKAXE.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_AXE.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_SHOVEL.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_HOE.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_HELMET.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_CHESTPLATE.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_LEGGINGS.get());
        output.accept(MaledictItems.GLOAM_ANTIMONY_BOOTS.get());
        MaledictItems.GLOAM_ANTIMONY_KNIFE.ifPresent(output::accept);
        output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get());
        output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get());
        output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get());
        output.accept(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get());

        output.accept(MaledictItems.RUNE_OF_SATIATION.get());
        output.accept(MaledictItems.RUNE_OF_DECAY.get());
        output.accept(MaledictItems.RUNE_OF_THE_PACK.get());
        output.accept(MaledictItems.RUNE_OF_RIPENING.get());
        output.accept(MaledictItems.MALIGNANT_PEWTER_TABLET.get());
        output.accept(MaledictItems.RUNE_OF_STAGNANT_EVOLUTION.get());
        output.accept(MaledictItems.RUNE_OF_ROTTEN_BONE.get());
        output.accept(MaledictItems.RUNE_OF_MELANCHOLIA.get());
        output.accept(MaledictItems.RUNE_OF_BLISS.get());
        output.accept(MaledictItems.RUNE_OF_THE_FALLEN.get());
        output.accept(MaledictItems.AGE_OF_ENLIGHTENMENT.get());
        if (GoetyIntegration.isActive()) {
            output.accept(MaledictItems.LUNAR_MIDHEAVEN.get());
        }
        output.accept(MaledictItems.EMPEROR_IN_THE_EGGSHELL.get());
        output.accept(MaledictItems.STARWATER_REFLECTION.get());
        output.accept(MaledictItems.CRIMSONTHREAD_FINGERS.get());
        output.accept(MaledictItems.CRIMSONTHREAD_BRACELET.get());
        for (int stage = 0; stage <= 3; stage++) {
            output.accept(HangmanFoolItem.create(stage));
        }
        for (int stage = 0; stage <= 3; stage++) {
            output.accept(EidolonOfTheHighPriestessItem.create(stage));
        }

        // 先普通生物，再是首领。石像按未激活／激活两枚排列。
        output.accept(MaledictItems.RAVEN_SPAWN_EGG.get());
        output.accept(MaledictItems.WEEPING_WITHER_SKELETON_SPAWN_EGG.get());
        output.accept(MaledictItems.WEEPING_WITHER_SPAWN_EGG.get());
        output.accept(MaledictItems.FIRST_VICISSITUDE_PHASE_ONE_SPAWN_EGG.get());
        output.accept(MaledictItems.FIRST_VICISSITUDE_PHASE_TWO_SPAWN_EGG.get());
        output.accept(MaledictItems.DEMIURGE_STATUE_SPAWN_EGG.get());
        output.accept(MaledictItems.DEMIURGE_STATUE_AWAKENED_SPAWN_EGG.get());
    }

    private MaledictCreativeTabs() {
    }
}
