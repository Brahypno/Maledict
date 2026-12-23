package org.brahypno.maledict.data.client;

import org.brahypno.maledict.registry.MaledictFluids;
import net.neoforged.neoforge.client.model.generators.loaders.DynamicFluidContainerModelBuilder;
import com.google.gson.JsonObject;
import net.minecraft.data.PackOutput;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.ItemLayerModelBuilder;
import net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder;
import net.neoforged.neoforge.client.model.generators.loaders.SeparateTransformsModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.enlightenment.AgeOfEnlightenmentItem;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.midheaven.LunarMidheavenItem;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterReflectionItem;
import org.brahypno.maledict.common.item.weapon.cankerbringer.CankerbringerItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowType;
import org.brahypno.maledict.registry.MaledictItems;

public final class MaledictItemModels extends ItemModelProvider {
    public MaledictItemModels(PackOutput output, ExistingFileHelper existingFiles) {
        super(output, Maledict.MODID, existingFiles);
    }

    @Override
    protected void registerModels() {
        withExistingParent("mercurial_remnant_bucket", "neoforge:item/bucket")
                .customLoader(DynamicFluidContainerModelBuilder::begin)
                .fluid(MaledictFluids.MERCURIAL_REMNANT.get());
        withExistingParent("ashen_sulfur_cluster", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/ashen_sulfur_cluster"));
        basicItem(MaledictItems.ASHEN_SULFUR.get());

        basicItem(MaledictItems.SALT.get());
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
        getBuilder("invocation_sigil")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/invocation_sigil"));
        for (SpiritArrowType arrowType : SpiritArrowType.values()) {
            getBuilder(arrowType.name().toLowerCase() + "_spirit_arrow")
                    .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                    .texture("layer0", mcLoc("item/arrow"));
        }

        registerBowModel("remembrance_bow");
        registerSeparateBowModel("elegy_bow");

        registerIncursusBladeModels();
        registerPitchBlackTowerModels();
        registerAxeModel("lover_axe");
        registerAxeModel("meltfall_axe");

        registerAgeOfEnlightenmentModel();
        registerLunarMidheavenModel();
        registerHangmanFoolModels();
        basicItem(MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get());

        basicItem(MaledictItems.BLEEDING_EYE.get());
        basicItem(MaledictItems.BLIGHTED_STAR.get());
        registerLightFragmentModel();
        basicItem(MaledictItems.MALIGNANT_LEAD_FRAGMENT.get());
        basicItem(MaledictItems.LIGHTFALL_CODEX.get());
        for (String name : new String[]{"scroll_transcendence", "affinity_ring_transcendence"})
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name));
        basicItem(MaledictItems.GENESIS_OF_MICROCONSCIOUSNESS.get());
        registerCankerbringerModels();
        basicItem(MaledictItems.LUMENFALL_BISMUTH_INGOT.get());
        basicItem(MaledictItems.REFRACTED_LEAD_BISMUTH_EUTECTIC.get());

        var scepterIcon = withExistingParent("hollow_scepter_gui", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/hollow_scepter"));
        var scepter = withExistingParent("hollow_scepter_hand", modLoc("item/hollow_scepter_3d"));
        withExistingParent("hollow_scepter", mcLoc("item/handheld"))
                .texture("particle", modLoc("item/hollow_scepter"))
                .customLoader(SeparateTransformsModelBuilder::begin)
                .base(scepter)
                .perspective(ItemDisplayContext.GUI, scepterIcon);
        basicItem(MaledictItems.VESTIGE_OF_MEANING.get());
        basicItem(MaledictItems.HYLIC_MARROW.get());
        basicItem(MaledictItems.BONE_SPIKE.get());
        basicItem(MaledictItems.BONE_ARROW.get());
        withExistingParent("raven_feather", mcLoc("item/generated"))
                .texture("layer0", modLoc("entity/raven_feather"));

        getBuilder("curio_return_token")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/curio_return_token"));

        getBuilder("soulbinding_scroll")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/soulbinding_scroll"));
        getBuilder("soulbinding_seal")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/soulbinding_seal"));

        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_HELMET.get());
        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_CHESTPLATE.get());
        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_LEGGINGS.get());
        basicItem(MaledictItems.AUFHEBEN_LIGHTWARD_BOOTS.get());

        withExistingParent("baron_ceremonial_staff", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/baron_ceremonial_staff"))
                .transforms()
                // Match the raised arm pose (BaronStaffArmPose) and align the grip just above the
                // sprite's midpoint with the fist.
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(15, -75, 45).translation(0, -4, 0).scale(1.4F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(15, -75, -45).translation(0, -4, 0).scale(1.4F).end()
                // The sprite runs at 45 degrees. Tilt the raised head outward from the crosshair in either hand.
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(-10, -30, 35).translation(-1.5F, 0, -1.75F).scale(0.9F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(-10, -30, -55).translation(-1.5F, 0, -1.75F).scale(0.9F).end()
                .end();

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

        basicItem(MaledictItems.EMPEROR_IN_THE_EGGSHELL.get());
        ItemModelBuilder tracking = withExistingParent("starwater_reflection_tracking", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/starwater_reflection_tracking"));
        basicItem(MaledictItems.STARWATER_REFLECTION.get())
                .override().predicate(StarwaterReflectionItem.NEXT_TRACKS_PROPERTY, 1.0F).model(tracking).end();

        getBuilder("mnemonic_obelisk")
                .parent(new ModelFile.UncheckedModelFile(
                        ResourceLocation.fromNamespaceAndPath("malum", "item/runewood_obelisk")))
                .texture("0", modLoc("block/mnemonic_obelisk"));
        getBuilder("soulwood_obelisk")
                .parent(new ModelFile.UncheckedModelFile(
                        ResourceLocation.fromNamespaceAndPath("malum", "item/runewood_obelisk")))
                .texture("0", modLoc("block/runewood_obelisk"));

        // 方块模型的物品：1.20.1 显式写了七个 ItemDisplayContext 变换，port 丢了，于是手持与展示框里
        // 只是一个未变换的方块。数值逐条照抄参考分支。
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

        registerSpawnEggModel("first_vicissitude_phase_one_spawn_egg");
        registerSpawnEggModel("raven_spawn_egg");
        registerSpawnEggModel("first_vicissitude_phase_two_spawn_egg");
        registerSpawnEggModel("weeping_wither_spawn_egg");
        registerSpawnEggModel("weeping_wither_skeleton_spawn_egg");
        registerSpawnEggModel("demiurge_statue_spawn_egg");
        registerSpawnEggModel("demiurge_statue_awakened_spawn_egg");

        registerMaidBondSwordModels();
    }

    /**
     * 女仆羁绊的两把剑。眷恋之剑沿用 1.20.1 的 3D OBJ（{@code forge:obj} + {@code forge:separate_transforms}），
     * 1.21 的对应物是 {@code neoforge:obj} + {@code neoforge:separate_transforms}，两个 loader 与
     * ObjModelBuilder 的方法都还在，所以模型可以逐项照搬而不是降级成 2D 图标。
     *
     * <p>display 变换也照 1.20.1 生成物抄下来：OBJ 模型没有 parent，不写这几项的话手持姿态是单位矩阵，
     * 剑会插在手里原地不动。
     */
    private void registerMaidBondSwordModels() {
        withExistingParent("forsaken_vow", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/forsaken_vow"));

        ItemModelBuilder held = getBuilder("yearning_sword_held")
                .guiLight(BlockModel.GuiLight.FRONT)
                .texture("surface", modLoc("item/yearning_sword_3d"))
                .texture("particle", "#surface");
        held.customLoader(ObjModelBuilder::begin)
            .modelLocation(modLoc("models/item/yearning_sword.obj"))
            .automaticCulling(false)
            .flipV(true)
            .emissiveAmbient(false);

        ItemModelBuilder.TransformsBuilder transforms = held.transforms();
        transforms.transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                 .rotation(0, -52, 10).translation(0, 6.5F, 0.6F).scale(0.92F).end();
        transforms.transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                 .rotation(0, 52, -10).translation(0, 6.5F, 0.6F).scale(0.92F).end();
        transforms.transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                 .rotation(-45, -52, -20).translation(1.5F, 3.65F, -4.38F).scale(0.95F).end();
        transforms.transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                 .rotation(-45, 52, 20).translation(1.5F, 3.65F, -4.38F).scale(0.95F).end();
        transforms.transform(ItemDisplayContext.HEAD)
                 .rotation(0, 180, 45).translation(0, 12F, 7F).scale(0.72F).end();
        transforms.transform(ItemDisplayContext.GROUND)
                 .rotation(0, 0, -60).translation(0, 3.6F, 0).scale(0.43F).end();
        transforms.transform(ItemDisplayContext.FIXED)
                 .rotation(0, 180, 45).translation(-1.9F, -1.5F, 0).scale(0.67F).end();
        transforms.end();

        // 物品栏里退回 2D 图标：3D 模型在 GUI 那一格里看不清剑身。只有 GUI 一档退回——
        // Fixed（展示框）在 1.20.1 用的是 3D 模型自己的 display 变换，照旧保留。
        ItemModelBuilder gui = withExistingParent("yearning_sword_gui", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/yearning_sword"));
        ItemModelBuilder sword = withExistingParent("yearning_sword", mcLoc("item/handheld"))
                .texture("particle", modLoc("item/yearning_sword"));
        sword.customLoader(SeparateTransformsModelBuilder::begin)
             .base(held)
             .perspective(ItemDisplayContext.GUI, gui);
    }

    private void registerCankerbringerModels() {
        var unlocked = withExistingParent("cankerbringer_unlocked", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/cankerbringer_unlocked"));
        var loaded = withExistingParent("cankerbringer_loaded", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/cankerbringer_loaded"));
        var fox = getBuilder("cankerbringer_fox")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("builtin/entity")))
                .texture("particle", modLoc("item/cankerbringer"))
                .transforms()
                .transform(ItemDisplayContext.GUI).rotation(15, 132, 0).scale(1.42F).end()
                .transform(ItemDisplayContext.FIXED).rotation(0, 110, 0).scale(0.74F).end()
                .transform(ItemDisplayContext.GROUND).translation(0, 2, 0).scale(0.36F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                    .rotation(-CankerbringerItem.LAUNCH_PITCH_OFFSET, 0, 0)
                    .translation(-2.8F, 4.4F, -1.5F).scale(0.50F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                    .rotation(90.0F - CankerbringerItem.LAUNCH_PITCH_OFFSET, 0, 0)
                    .translation(0.8F, 2, 0.75F).scale(0.64F).end()
                .end();
        withExistingParent("cankerbringer", mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/cankerbringer"))
                .override().predicate(CankerbringerItem.STATE_PROPERTY, 0.5F).model(unlocked).end()
                .override().predicate(CankerbringerItem.STATE_PROPERTY, 1.0F).model(loaded).end()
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

    /** 神侵恶刃的眨眼：只有 GUI 那层换成闭眼贴图，base 与 fixed 与常态相同，所以只在物品栏里看得见。 */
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

    /**
     * 发光碎片：底层贴图 + 自发光覆盖层。{@code emissive} 给出 15/15 亮度，但 builder 没有逐层 AO
     * 开关，所以照 1.20.1 的做法在 {@code toJson} 里补一条 {@code ambient_occlusion=false}；
     * NeoForge 的键是 {@code neoforge_data}（1.20.1 时代是 {@code forge_data}）。
     */
    private void registerLightFragmentModel() {
        getBuilder("light_fragment")
                .parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/light_fragment"))
                .texture("layer1", modLoc("item/light_fragment_glow"))
                .customLoader((parent, helper) -> new ItemLayerModelBuilder<ItemModelBuilder>(parent, helper) {
                    @Override
                    public JsonObject toJson(JsonObject json) {
                        JsonObject model = super.toJson(json);
                        model.getAsJsonObject("neoforge_data").getAsJsonObject("layers")
                             .getAsJsonObject("1").addProperty("ambient_occlusion", false);
                        return model;
                    }
                })
                .emissive(15, 15, 1);
    }

    private void registerSpawnEggModel(String name) {
        getBuilder(name).parent(new ModelFile.UncheckedModelFile(mcLoc("item/template_spawn_egg")));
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
        ItemModelBuilder model = getBuilder(name).guiLight(BlockModel.GuiLight.FRONT).texture("particle", icon);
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

    private void registerPitchBlackTowerModels() {
        ItemModelBuilder handheld = getBuilder("pitch_black_tower_handheld")
                .guiLight(BlockModel.GuiLight.FRONT)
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
}
