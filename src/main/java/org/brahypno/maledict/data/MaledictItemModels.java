package org.brahypno.maledict.data;

import com.google.gson.JsonObject;
import net.minecraft.client.renderer.block.model.BlockModel.GuiLight;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.loaders.ItemLayerModelBuilder;
import net.minecraftforge.client.model.generators.loaders.ObjModelBuilder;
import net.minecraftforge.client.model.generators.loaders.SeparateTransformsModelBuilder;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.midheaven.LunarMidheavenItem;
import org.brahypno.maledict.common.item.curio.enlightenment.AgeOfEnlightenmentItem;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterReflectionItem;
import org.brahypno.maledict.common.item.weapon.cankerbringer.CankerbringerItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowType;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictFluids;
import net.minecraftforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;

public final class MaledictItemModels extends ItemModelProvider {
    public MaledictItemModels(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, Maledict.MODID, existingFiles);
    }

    @Override
    protected void registerModels() {
        for (var form : org.brahypno.maledict.common.impetus.Minerals.FORMS) {
            String name = form.getId().getPath();
            var model = getBuilder(name).parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")));
            for (int i = 0; i < 5; i++)
                model.texture("layer" + i, modLoc("item/impetus/" + name + "_" + i));
        }
        withExistingParent("mercurial_remnant_bucket", "forge:item/bucket")
                .customLoader(DynamicFluidContainerModelBuilder::begin)
                .fluid(MaledictFluids.MERCURIAL_REMNANT.get());
        var sigil = getBuilder("invocation_sigil")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/invocation_sigil"));
        for (var species : InvocationSigilItem.SYMBOLS) {
            String path = "invocation_sigil/" + species.getPath();
            var symbol = withExistingParent(path, mcLoc("item/generated")).texture("layer0", modLoc("item/" + path));
            sigil.override().predicate(InvocationSigilItem.SYMBOL, InvocationSigilItem.symbolValue(species)).model(symbol).end();
        }
        basicItem(MaledictItems.SALT.get());
        basicItem(MaledictItems.SOULBINDING_SCROLL.get());
        basicItem(MaledictItems.SOULBINDING_SEAL.get());
        for (SpiritArrowType arrowType : SpiritArrowType.values()) {
            getBuilder(arrowType.name().toLowerCase() + "_spirit_arrow")
                    .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                    .texture("layer0", mcLoc("item/arrow"));
        }

        registerBowModel("remembrance_bow");
        registerSeparateBowModel("elegy_bow");

        registerIncursusBladeModels();
        registerAxeModel("lover_axe");
        registerAxeModel("meltfall_axe");
        registerPitchBlackTowerModels();
        withExistingParent("baron_ceremonial_staff", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/baron_ceremonial_staff"))
                .transforms()
                // Match the raised arm pose and align the grip just above the sprite's midpoint with the fist.
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(15, -75, 45).translation(0, -4, 0).scale(1.4F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(15, -75, -45).translation(0, -4, 0).scale(1.4F).end()
                // The sprite runs at 45 degrees. Tilt the raised head outward from the crosshair in either hand.
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-10, -30, 35).translation(-1.5F, 0, -1.75F).scale(0.9F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-10, -30, -55).translation(-1.5F, 0, -1.75F).scale(0.9F).end()
                .end();
        registerYearningSwordModel();
        withExistingParent("forsaken_vow", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/forsaken_vow"));

        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get());
        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get());
        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get());
        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get());
        registerCankerbringerModels();

        registerAgeOfEnlightenmentModel();
        registerLunarMidheavenModel();
        basicItem(MaledictItems.EMPEROR_IN_THE_EGGSHELL.get());
        registerStarwaterReflectionModel();
        registerHangmanFoolModels();
        basicItem(MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get());

        basicItem(MaledictItems.BLEEDING_EYE.get());
        basicItem(MaledictItems.HYLIC_MARROW.get());
        for (String name : java.util.List.of("hollow_scepter", "ephemeral_banquet")) {
            var hand = withExistingParent(name + "_hand", modLoc("item/" + name + "_3d"));
            var transforms = withExistingParent(name, mcLoc("item/handheld"))
                    .texture("particle", modLoc("item/" + name))
                    .customLoader(SeparateTransformsModelBuilder::begin)
                    .base(hand);
            if (name.equals("ephemeral_banquet")) {
                // Show both wings face-on in the slot and in first person.
                var feathers = modLoc("item/" + name + "_front");
                var front = nested().parent(getExistingFile(feathers));
                var gui = withExistingParent(name + "_gui", feathers).guiLight(GuiLight.FRONT);
                gui.transforms().transform(ItemDisplayContext.GUI)
                        .rotation(0, 0, -45).translation(1.5F, 1.5F, 0).scale(0.56F);
                transforms.perspective(ItemDisplayContext.GUI, gui)
                        .perspective(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, front)
                        .perspective(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, front);
            } else {
                var icon = withExistingParent(name + "_gui", mcLoc("item/generated"))
                        .texture("layer0", modLoc("item/" + name));
                transforms.perspective(ItemDisplayContext.GUI, icon);
            }
        }
        basicItem(MaledictItems.VESTIGE_OF_MEANING.get());
        basicItem(MaledictItems.OWNERLESS_CIRCLET.get());
        basicItem(MaledictItems.BLIGHTED_STAR.get());
        registerLightFragmentModel();
        // Match template_skull's scale and placement. The static model includes the renderer's 180-degree turn.
        getBuilder("blighted_wither_skull")
                .parent(new ModelFile.UncheckedModelFile(modLoc("block/blighted_wither_skull")))
                .transforms()
                .transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(0, 3, 0).scale(1).end()
                .transform(ItemDisplayContext.FIXED).rotation(0, 0, 0).translation(0, 4, 0).scale(1).end()
                .transform(ItemDisplayContext.GROUND).rotation(0, 180, 0).translation(0, 3, 0).scale(0.5F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(45, 225, 0).translation(0, 3, 0).scale(0.5F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(45, 225, 0).translation(0, 3, 0).scale(0.5F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 180, 0).scale(1).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0, 180, 0).scale(1).end()
                .end();
        basicItem(MaledictItems.RAW_FLESH_COPPER.get());
        basicItem(MaledictItems.FLESH_COPPER_INGOT.get());
        basicItem(MaledictItems.CRIMSONTHREAD_FINGERS.get());
        basicItem(MaledictItems.CRIMSONTHREAD_BRACELET.get());
        basicItem(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get());
        basicItem(MaledictItems.BONE_SPIKE.get());
        basicItem(MaledictItems.BONE_ARROW.get());
        basicItem(MaledictItems.ASHEN_SULFUR.get());
        withExistingParent("ashen_sulfur_cluster", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/ashen_sulfur_cluster"));
        basicItem(MaledictItems.TERMINAL_CINNABAR.get());
        basicItem(MaledictItems.BLINDSKY.get());
        basicItem(MaledictItems.GLOAM_ANTIMONY.get());
        for (String tool : new String[]{"sword", "pickaxe", "axe", "shovel", "hoe", "knife"}) {
            String name = "gloam_antimony_" + tool;
            withExistingParent(name, mcLoc("item/handheld")).texture("layer0", modLoc("item/" + name));
        }
        basicItem(MaledictItems.GLOAM_ANTIMONY_HELMET.get());
        basicItem(MaledictItems.GLOAM_ANTIMONY_CHESTPLATE.get());
        basicItem(MaledictItems.GLOAM_ANTIMONY_LEGGINGS.get());
        basicItem(MaledictItems.GLOAM_ANTIMONY_BOOTS.get());
        withExistingParent("gloam_antimony_cluster", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/gloam_antimony_cluster"));
        basicItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get());
        for (String name : new String[]{"scroll_transcendence", "affinity_ring_transcendence"})
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name));
        withExistingParent("transcendence_rune", mcLoc("item/generated"))
                .texture("layer0", "irons_spellbooks:item/blank_rune")
                .texture("layer1", modLoc("item/transcendence_rune"));
        withExistingParent("transcendence_upgrade_orb", mcLoc("item/generated"))
                .texture("layer0", "irons_spellbooks:item/upgrade_orb_base")
                .texture("layer1", "irons_spellbooks:item/upgrade_orb_swirl")
                .texture("layer2", modLoc("item/transcendence_upgrade_orb"));
        basicItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get());
        basicItem(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get());

        withExistingParent("raven_feather", mcLoc("item/generated"))
                .texture("layer0", modLoc("entity/raven_feather"));

        getBuilder("curio_return_token")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/curio_return_token"));

        getBuilder("rune_of_satiation")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_satiation"));

        getBuilder("rune_of_decay")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_decay"));

        getBuilder("rune_of_the_pack")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_the_pack"));

        getBuilder("rune_of_ripening")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_ripening"));

        getBuilder("rune_of_stagnant_evolution")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_stagnant_evolution"));

        getBuilder("rune_of_rotten_bone")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_rotten_bone"));

        getBuilder("rune_of_melancholia")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_melancholia"));

        getBuilder("rune_of_bliss")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_bliss"));

        getBuilder("rune_of_the_fallen")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/runes/rune_of_the_fallen"));

        getBuilder("malignant_pewter_tablet")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/malignant_pewter_tablet"));

        getBuilder("mnemonic_obelisk")
                .parent(new ModelFile.UncheckedModelFile(
                        ResourceLocation.fromNamespaceAndPath("malum", "item/runewood_obelisk")))
                .texture("0", modLoc("block/mnemonic_obelisk"));
        getBuilder("soulwood_obelisk")
                .parent(new ModelFile.UncheckedModelFile(
                        ResourceLocation.fromNamespaceAndPath("malum", "item/runewood_obelisk")))
                .texture("0", modLoc("block/runewood_obelisk"));

        withExistingParent("lightfall_codex", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/lightfall_codex"));

        registerSpawnEggModel("first_vicissitude_phase_one_spawn_egg");
        registerSpawnEggModel("raven_spawn_egg");
        registerSpawnEggModel("first_vicissitude_phase_two_spawn_egg");
        registerSpawnEggModel("weeping_wither_spawn_egg");
        registerSpawnEggModel("weeping_wither_skeleton_spawn_egg");
        registerSpawnEggModel("demiurge_statue_spawn_egg");
        registerSpawnEggModel("demiurge_statue_awakened_spawn_egg");
    }

    private void registerYearningSwordModel() {
        ItemModelBuilder sword = getBuilder("yearning_sword_held")
                .guiLight(GuiLight.FRONT)
                .texture("surface", modLoc("item/yearning_sword_3d"))
                .texture("particle", "#surface");
        sword.customLoader(ObjModelBuilder::begin)
             .modelLocation(modLoc("models/item/yearning_sword.obj"))
             .automaticCulling(false)
             .flipV(true)
             .emissiveAmbient(false);

        // The OBJ stands upright about the item center, so the hand poses rotate its local Y axis.
        sword.transforms()
             .transform(ItemDisplayContext.FIXED).rotation(0, 180, 45).translation(-1.9F, -1.5F, 0).scale(0.67F).end()
             .transform(ItemDisplayContext.GROUND).rotation(0, 0, -60).translation(0, 3.6F, 0).scale(0.43F).end()
             .transform(ItemDisplayContext.HEAD).rotation(0, 180, 45).translation(0, 12, 7).scale(0.72F).end()
             .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(0, -52, 10).translation(0, 6.5F, 0.6F).scale(0.92F).end()
             .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(0, 52, -10).translation(0, 6.5F, 0.6F).scale(0.92F).end()
             .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-45, -52, -20).translation(1.5F, 3.65F, -4.38F).scale(0.95F).end()
             .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-45, 52, 20).translation(1.5F, 3.65F, -4.38F).scale(0.95F).end()
             .end();

        ItemModelBuilder icon = withExistingParent("yearning_sword_gui", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/yearning_sword"));
        withExistingParent("yearning_sword", mcLoc("item/handheld"))
                .texture("particle", modLoc("item/yearning_sword"))
                .customLoader(SeparateTransformsModelBuilder::begin)
                .base(sword)
                .perspective(ItemDisplayContext.GUI, icon);
    }

    private void registerLightFragmentModel() {
        getBuilder("light_fragment")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/light_fragment"))
                .texture("layer1", modLoc("item/light_fragment_glow"))
                .customLoader((parent, helper) -> new ItemLayerModelBuilder<ItemModelBuilder>(parent, helper) {
                    @Override
                    public JsonObject toJson(JsonObject json) {
                        JsonObject model = super.toJson(json);
                        // Forge's builder exposes light levels, but no per-layer AO setter.
                        model.getAsJsonObject("forge_data").getAsJsonObject("layers")
                             .getAsJsonObject("1").addProperty("ambient_occlusion", false);
                        return model;
                    }
                })
                .emissive(15, 15, 1);
    }

    /**
     * 孳疮者：三段式状态机三张图。谓词 {@code maledict:cankerbringer_state} 由
     * {@code MaledictItemProperties} 读物品 NBT，模型侧只在 1（开锁）与 2（已装填）挂 override，
     * 0 与无 NBT 都落回收合图；父模型用 {@code item/handheld}，和 Malum 那件同类工具一致。
     */
    private void registerCankerbringerModels() {
        ItemModelBuilder unlocked = withExistingParent("cankerbringer_unlocked", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/cankerbringer_unlocked"));
        ItemModelBuilder loaded = withExistingParent("cankerbringer_loaded", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/cankerbringer_loaded"));
        ItemModelBuilder fox = getBuilder("cankerbringer_fox")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("builtin/entity")))
                .texture("particle", modLoc("item/cankerbringer"))
                .transforms()
                .transform(ItemDisplayContext.GUI).rotation(15, 132, 0).scale(1.42F).end()
                .transform(ItemDisplayContext.FIXED).rotation(0, 110, 0).scale(0.74F).end()
                .transform(ItemDisplayContext.GROUND).translation(0, 2, 0).scale(0.36F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                    .rotation(-CankerbringerItem.LAUNCH_PITCH_OFFSET, 0, 0)
                    .translation(-2.8F, 4.4F, -1.5F).scale(0.50F).end()
                // Undo the third-person hand layer's quarter turn to point downrange in both hands.
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                    .rotation(90.0F - CankerbringerItem.LAUNCH_PITCH_OFFSET, 0, 0)
                    .translation(0.8F, 2, 0.75F).scale(0.64F).end()
                .end();
        withExistingParent("cankerbringer", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/cankerbringer"))
                .override().predicate(CankerbringerItem.STATE_PROPERTY, 1.0F).model(unlocked).end()
                .override().predicate(CankerbringerItem.STATE_PROPERTY, 2.0F).model(loaded).end()
                .override().predicate(CankerbringerItem.FOX_PROPERTY, 1.0F).model(fox).end();
    }

    private void registerHangmanFoolModels() {
        // Each of the first three stages has its own texture.
        ItemModelBuilder second = getBuilder("hangman_fool_stage_1")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/hangman_fool_stage_1"));
        ItemModelBuilder third = getBuilder("hangman_fool_stage_2")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/hangman_fool_stage_2"));
        getBuilder("hangman_fool")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/hangman_fool"))
                .override().predicate(HangmanFoolItem.STAGE_PROPERTY, 0.5F).model(second).end()
                .override().predicate(HangmanFoolItem.STAGE_PROPERTY, 1.0F).model(third).end();
    }

    /**
     * 神侵恶刃的眨眼：只有 GUI 那层换成闭眼贴图，base 与 fixed 与常态相同，所以只在物品栏里看得见。
     */
    private void registerIncursusBladeModels() {
        ItemModelBuilder handheld = getBuilder("incursus_blade_handheld")
                .parent(new ModelFile.UncheckedModelFile(
                        ResourceLocation.fromNamespaceAndPath("malum", "item/handheld_large")))
                .texture("layer0", modLoc("item/incursus_blade_huge"));
        ItemModelBuilder gui = withExistingParent("incursus_blade_gui", "item/handheld")
                .texture("layer0", modLoc("item/incursus_blade"));
        ItemModelBuilder blinkGui = withExistingParent("incursus_blade_gui_blink", "item/handheld")
                .texture("layer0", modLoc("item/incursus_blade_blink"));

        ItemModelBuilder blink = withExistingParent("incursus_blade_blink", mcLoc("item/handheld"));
        blink.customLoader(SeparateTransformsModelBuilder::begin)
             .base(handheld)
             .perspective(ItemDisplayContext.GUI, blinkGui)
             .perspective(ItemDisplayContext.FIXED, gui);

        ItemModelBuilder blade = withExistingParent("incursus_blade", mcLoc("item/handheld"));
        blade.customLoader(SeparateTransformsModelBuilder::begin)
             .base(handheld)
             .perspective(ItemDisplayContext.GUI, gui)
             .perspective(ItemDisplayContext.FIXED, gui);
        blade.override()
             .predicate(IncursusBladeItem.BLINK_PROPERTY, 0.5F)
             .model(blink)
             .end();
    }

    private void registerAxeModel(String name) {
        ItemModelBuilder handheld = getBuilder(name + "_handheld")
                .parent(new ModelFile.UncheckedModelFile(
                        ResourceLocation.fromNamespaceAndPath("malum", "item/handheld_large")))
                .texture("layer0", modLoc("item/" + name + "_huge"));
        ItemModelBuilder inventory = withExistingParent(name + "_gui", "item/handheld")
                .texture("layer0", modLoc("item/" + name));
        ItemModelBuilder model = withExistingParent(name, "item/handheld");
        model.customLoader(SeparateTransformsModelBuilder::begin).base(handheld)
             .perspective(ItemDisplayContext.GUI, inventory)
             .perspective(ItemDisplayContext.FIXED, inventory);
    }

    private void registerPitchBlackTowerModels() {
        ItemModelBuilder handheld = getBuilder("pitch_black_tower_handheld")
                .guiLight(GuiLight.FRONT)
                .texture("surface", modLoc("item/pitch_black_tower_materials"))
                .texture("particle", "#surface");
        handheld.customLoader(ObjModelBuilder::begin)
                .modelLocation(modLoc("models/item/pitch_black_tower.obj"))
                .automaticCulling(false)
                .flipV(true)
                .emissiveAmbient(false);
        handheld.transforms()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-12, -28, -12).scale(0.78F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-12, -28, -12).scale(0.78F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(0, -28, 8).scale(0.69F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(0, -28, 8).scale(0.69F).end()
                .transform(ItemDisplayContext.GROUND).rotation(0, 0, -62).translation(0, 3.5F, 0).scale(0.36F).end()
                .transform(ItemDisplayContext.HEAD).rotation(0, 180, 30).translation(0, 12, 7).scale(0.60F).end()
                .end();
        ItemModelBuilder inventory = withExistingParent("pitch_black_tower_gui", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/pitch_black_tower"));
        withExistingParent("pitch_black_tower", mcLoc("item/handheld"))
                .texture("particle", modLoc("item/pitch_black_tower"))
                .customLoader(SeparateTransformsModelBuilder::begin)
                .base(handheld)
                .perspective(ItemDisplayContext.GUI, inventory)
                .perspective(ItemDisplayContext.FIXED, inventory);
    }

    private void registerSpawnEggModel(String name) {
        getBuilder(name).parent(new ModelFile.UncheckedModelFile(mcLoc("item/template_spawn_egg")));
    }

    private void registerStarwaterReflectionModel() {
        ItemModelBuilder tracking = withExistingParent("starwater_reflection_tracking", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/starwater_reflection_tracking"));
        basicItem(MaledictItems.STARWATER_REFLECTION.get())
                .override().predicate(StarwaterReflectionItem.NEXT_TRACKS_PROPERTY, 1.0F).model(tracking).end();
    }

    private void registerLunarMidheavenModel() {
        String folder = "item/lunar_midheaven/";
        ModelFile veil = getExistingFile(modLoc(folder + "veil"));
        ItemModelBuilder base = lunarMidheavenPhase("lunar_midheaven", folder, "new", veil);
        String[] phases = {"crescent", "quarter", "gibbous", "full"};
        for (int i = 0; i < phases.length; i++) {
            ItemModelBuilder phase = lunarMidheavenPhase(folder + phases[i], folder, phases[i], veil);
            base.override().predicate(LunarMidheavenItem.MOONLIGHT, (i + 1) / 4.0F).model(phase).end();
        }
    }

    private ItemModelBuilder lunarMidheavenPhase(String name, String folder, String phase, ModelFile veil) {
        ResourceLocation icon = modLoc(folder + "icon/" + phase);
        ItemModelBuilder model = getBuilder(name).guiLight(GuiLight.FRONT).texture("particle", icon);
        model.customLoader(SeparateTransformsModelBuilder::begin)
                .base(nested().parent(veil).texture("cloth", modLoc(folder + phase)))
                .perspective(ItemDisplayContext.GUI, nested().parent(getExistingFile(mcLoc("item/generated")))
                        .texture("layer0", icon));
        return model;
    }

    private void registerAgeOfEnlightenmentModel() {
        ItemModelBuilder enlightened = getBuilder("age_of_enlightenment_enlightened")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/age_of_enlightenment_enlightened"));

        getBuilder("age_of_enlightenment")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/age_of_enlightenment"))
                .override()
                .predicate(AgeOfEnlightenmentItem.ENLIGHTENED_PROPERTY, 1.0F)
                .model(enlightened)
                .end();
    }

    private void registerBowModel(String name) {
        ItemModelBuilder pulling0 = withExistingParent(name + "_pulling_0", mcLoc("item/bow"))
                .texture("layer0", modLoc("item/" + name + "_pulling_0"));
        ItemModelBuilder pulling1 = withExistingParent(name + "_pulling_1", mcLoc("item/bow"))
                .texture("layer0", modLoc("item/" + name + "_pulling_1"));
        ItemModelBuilder pulling2 = withExistingParent(name + "_pulling_2", mcLoc("item/bow"))
                .texture("layer0", modLoc("item/" + name + "_pulling_2"));
        withExistingParent(name, mcLoc("item/bow"))
                .texture("layer0", modLoc("item/" + name))
                .override().predicate(mcLoc("pulling"), 1.0F).model(pulling0).end()
                .override().predicate(mcLoc("pulling"), 1.0F).predicate(mcLoc("pull"), 0.65F).model(pulling1).end()
                .override().predicate(mcLoc("pulling"), 1.0F).predicate(mcLoc("pull"), 0.9F).model(pulling2).end();
    }

    private void registerSeparateBowModel(String name) {
        ItemModelBuilder pulling0 = separateBowModel(name + "_pulling_0");
        ItemModelBuilder pulling1 = separateBowModel(name + "_pulling_1");
        ItemModelBuilder pulling2 = separateBowModel(name + "_pulling_2");
        separateBowModel(name)
                .override().predicate(mcLoc("pulling"), 1.0F).model(pulling0).end()
                .override().predicate(mcLoc("pulling"), 1.0F).predicate(mcLoc("pull"), 0.65F).model(pulling1).end()
                .override().predicate(mcLoc("pulling"), 1.0F).predicate(mcLoc("pull"), 0.9F).model(pulling2).end();
    }

    private ItemModelBuilder separateBowModel(String name) {
        ItemModelBuilder inventory = withExistingParent(name + "_inventory", mcLoc("item/bow"))
                .texture("layer0", modLoc("item/" + name));
        ItemModelBuilder handheld = withExistingParent(name + "_handheld", mcLoc("item/bow"))
                .texture("layer0", modLoc("item/" + name + "_huge"));
        ItemModelBuilder model = withExistingParent(name, mcLoc("item/bow"));
        model.customLoader(SeparateTransformsModelBuilder::begin)
             .base(handheld)
             .perspective(ItemDisplayContext.GUI, inventory)
             .perspective(ItemDisplayContext.FIXED, inventory);
        return model;
    }
}
