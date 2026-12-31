package org.brahypno.maledict.client;

import org.brahypno.maledict.client.entity.FleshCopperGolemRenderer;
import com.sammy.malum.common.item.IVoidItem;
import com.sammy.malum.registry.common.entity.EntityRegistry;
import com.sammy.malum.visual_effects.ScreenParticleEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.SpectralArrowRenderer;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.ritual.offering.OfferingRenderer;
import org.brahypno.maledict.compat.irons.FleshSummon;
import org.brahypno.maledict.compat.irons.Transcendence;
import org.brahypno.maledict.client.combat.vitals.DelayedVitalsOverlay;
import org.brahypno.maledict.client.config.MaledictConfigScreen;
import org.brahypno.maledict.client.erosion.ErosionLayer;
import org.brahypno.maledict.client.entity.demiurge.DemiurgePillarRenderer;
import org.brahypno.maledict.client.entity.demiurge.DemiurgeStatueRenderer;
import org.brahypno.maledict.client.entity.demiurge.DemiurgeTearRenderer;
import org.brahypno.maledict.client.entity.demiurge.PurpleSoulFireParticle;
import org.brahypno.maledict.client.entity.raven.RavenFeatherRenderer;
import org.brahypno.maledict.client.entity.proliferant.ProliferantRenderer;
import org.brahypno.maledict.client.entity.congregate.CongregateRenderer;
import org.brahypno.maledict.client.entity.remnant.HollowCrownedRenderer;
import org.brahypno.maledict.client.entity.remnant.RuinKeeperRenderer;
import org.brahypno.maledict.client.entity.remnant.VoicelessPriestRenderer;
import org.brahypno.maledict.client.entity.remnant.WitlessSmithRenderer;
import org.brahypno.maledict.client.entity.remnant.MindlessRemnantRenderer;
import org.brahypno.maledict.client.entity.carnal.CarnalRenderer;
import org.brahypno.maledict.client.entity.insatiate.InsatiateRenderer;
import org.brahypno.maledict.client.entity.manylimb.ManylimbRenderer;
import org.brahypno.maledict.client.entity.ossiferous.OssiferousRenderer;
import org.brahypno.maledict.client.entity.raven.RavenModel;
import org.brahypno.maledict.client.entity.raven.RavenRenderer;
import org.brahypno.maledict.client.entity.raven.RavenShoulderLayer;
import org.brahypno.maledict.client.entity.vicissitude.model.FirstVicissitudeBossModel;
import org.brahypno.maledict.client.entity.vicissitude.render.FirstVicissitudeBossRenderer;
import org.brahypno.maledict.client.entity.vicissitude.render.VicissitudeLightOrbRenderer;
import org.brahypno.maledict.client.entity.vicissitude.render.VicissitudeScytheRenderer;
import org.brahypno.maledict.client.entity.vicissitude.render.VicissitudeSpiritBoltRenderer;
import org.brahypno.maledict.client.entity.vicissitude.vfx.VicissitudeSummoningPostProcessor;
import org.brahypno.maledict.client.entity.weepingWither.OssuaryFangsRenderer;
import org.brahypno.maledict.client.entity.weepingWither.WeepingWitherRenderer;
import org.brahypno.maledict.client.entity.weepingWither.WeepingWitherSkeletonRenderer;
import org.brahypno.maledict.client.entity.weepingWither.WeepingWitherSkullRenderer;
import org.brahypno.maledict.client.item.curio.eggshell.EggshellWardClient;
import org.brahypno.maledict.client.item.curio.eggshell.EggshellWardOverlay;
import org.brahypno.maledict.client.item.curio.enlightenment.AgeOfEnlightenmentCurioRenderer;
import org.brahypno.maledict.client.item.curio.midheaven.LunarMidheavenRenderer;
import org.brahypno.maledict.client.item.curio.enlightenment.AgeOfEnlightenmentModel;
import org.brahypno.maledict.client.item.curio.hangman.HangmanTrapRenderer;
import org.brahypno.maledict.client.item.curio.priestess.SoulEchoRenderer;
import org.brahypno.maledict.client.item.equipment.GloamAntimonyArmorModel;
import org.brahypno.maledict.client.item.equipment.lightward.LightwardArmorClientExtensions;
import org.brahypno.maledict.client.item.equipment.lightward.LightwardArmorModel;
import org.brahypno.maledict.client.item.weapon.antimony.BestialObsessionOverlay;
import org.brahypno.maledict.client.item.weapon.cankerbringer.CankerbringerShotRenderer;
import org.brahypno.maledict.client.item.weapon.incursus.rift.IncursusRiftReloadListener;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffCircle;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffCore;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffMirrors;
import org.brahypno.maledict.client.item.weapon.pitchblacktower.PitchBlackTowerStaffModel;
import org.brahypno.maledict.client.item.weapon.remembrance.SpiritArrowRenderer;
import org.brahypno.maledict.client.item.weapon.remembrance.BowFlightEffects;
import org.brahypno.maledict.client.item.weapon.scythe.DiplopiaScytheBoomerangRenderer;
import org.brahypno.maledict.client.realm.BlightedRealmEffects;
import org.brahypno.maledict.client.realm.BlightedFrozenModels;
import org.brahypno.maledict.client.realm.CrystalModels;
import org.brahypno.maledict.client.realm.YaldabaothSky;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowItem;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.common.ritual.invocation.InvocationDefinition;
import org.brahypno.maledict.registry.MaledictBlockEntities;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictParticles;
import team.lodestar.lodestone.handlers.screenparticle.ParticleEmitterHandler;
import team.lodestar.lodestone.systems.particle.screen.ScreenParticleHolder;
import team.lodestar.lodestone.systems.postprocess.PostProcessHandler;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

import java.io.IOException;

/**
 * 客户端 MOD 总线注册入口：实体与图层、饰品、HUD、物品颜色与粒子、后处理器。
 */
@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MaledictClientSetup {

    @SubscribeEvent
    @SuppressWarnings("removal")
    public static void registerConfigScreen(FMLClientSetupEvent event) {
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(MaledictConfigScreen::new));
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        PitchBlackTowerStaffCircle.registerShader(event);
        PitchBlackTowerStaffCore.registerShader(event);
        YaldabaothSky.registerShader(event);
        BowFlightEffects.registerShader(event);
    }

    @SubscribeEvent
    public static void registerStaffModels(ModelEvent.RegisterAdditional event) {
        PitchBlackTowerStaffModel.registerModels(event);
    }

    @SubscribeEvent
    public static void animateStaffModel(ModelEvent.ModifyBakingResult event) {
        PitchBlackTowerStaffModel.wrapModel(event);
    }

    @SubscribeEvent
    public static void bakeCrystals(ModelEvent.ModifyBakingResult event) {
        CrystalModels.bake(event);
    }

    @SubscribeEvent
    public static void colorRealmSnowAndIce(ModelEvent.ModifyBakingResult event) {
        BlightedFrozenModels.wrapModels(event);
    }

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(BlightedRealm.ID, new BlightedRealmEffects());
    }

    private static AgeOfEnlightenmentModel ageOfEnlightenmentModel;
    private static final IVoidItem VOID_PARTICLES = new IVoidItem() {
    };

    private static final ParticleEmitterHandler.ItemParticleSupplier ESOTERICA_PARTICLES =
            new ParticleEmitterHandler.ItemParticleSupplier() {
                @Override
                public void spawnLateParticles(
                        ScreenParticleHolder target, Level level, float partialTick,
                        ItemStack stack, float x, float y) {
                    ScreenParticleEffects.spawnEncyclopediaEsotericaScreenParticles(target, level, partialTick);
                }
            };

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MaledictBlockEntities.OFFERING_PEDESTAL.get(), OfferingRenderer::new);
        event.registerEntityRenderer(MaledictEntities.FLESH_COPPER_GOLEM.get(), FleshCopperGolemRenderer::new);
        event.registerEntityRenderer(MaledictEntities.WEEPING_WITHER.get(),
                                     WeepingWitherRenderer::new);
        event.registerEntityRenderer(MaledictEntities.WEEPING_WITHER_SKULL.get(),
                                     WeepingWitherSkullRenderer::new);
        event.registerEntityRenderer(MaledictEntities.WEEPING_WITHER_SKELETON.get(),
                                     WeepingWitherSkeletonRenderer::new);
        event.registerEntityRenderer(MaledictEntities.OSSUARY_FANGS.get(), OssuaryFangsRenderer::new);
        // Draw bindings with their leads after the target's animated model has been submitted.
        event.registerEntityRenderer(MaledictEntities.THREAD_BINDING.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(MaledictEntities.SOUL_ECHO.get(), SoulEchoRenderer::new);
        event.registerEntityRenderer(MaledictEntities.HANGMAN_TRAP.get(), HangmanTrapRenderer::new);
        event.registerEntityRenderer(MaledictEntities.SPIRIT_ARROW.get(), SpiritArrowRenderer::new);
        event.registerEntityRenderer(MaledictEntities.PROBE_ARROW.get(), TippableArrowRenderer::new);
        event.registerEntityRenderer(MaledictEntities.PROBE_SPECTRAL_ARROW.get(), SpectralArrowRenderer::new);
        event.registerEntityRenderer(MaledictEntities.CONGREGATE.get(), CongregateRenderer::new);
        event.registerEntityRenderer(MaledictEntities.CONGREGATE_FRAGMENT.get(), CongregateRenderer::new);
        event.registerEntityRenderer(MaledictEntities.HOLLOW_CROWNED.get(), HollowCrownedRenderer::new);
        event.registerEntityRenderer(MaledictEntities.KEEPER.get(), RuinKeeperRenderer::new);
        event.registerEntityRenderer(MaledictEntities.PRIEST.get(), VoicelessPriestRenderer::new);
        event.registerEntityRenderer(MaledictEntities.SMITH.get(), WitlessSmithRenderer::new);
        event.registerEntityRenderer(MaledictEntities.REMNANT.get(), MindlessRemnantRenderer::new);
        event.registerEntityRenderer(MaledictEntities.CARNAL.get(), CarnalRenderer::new);
        event.registerEntityRenderer(MaledictEntities.INSATIATE.get(), InsatiateRenderer::new);
        event.registerEntityRenderer(MaledictEntities.MANYLIMB.get(), ManylimbRenderer::new);
        event.registerEntityRenderer(MaledictEntities.OSSIFEROUS.get(), OssiferousRenderer::new);
        event.registerEntityRenderer(MaledictEntities.BONE_ARROW.get(), OssiferousRenderer.Arrow::new);
        event.registerEntityRenderer(MaledictEntities.PROLIFERANT.get(), ProliferantRenderer::new);
        if (ModList.get().isLoaded("irons_spellbooks") && Transcendence.MODERN) {
            event.registerEntityRenderer(FleshSummon.MELEE.get(), ProliferantRenderer::new);
            event.registerEntityRenderer(FleshSummon.RANGED.get(), OssiferousRenderer::new);
        }
        event.registerEntityRenderer(MaledictEntities.RAVEN.get(), RavenRenderer::new);
        event.registerEntityRenderer(MaledictEntities.RAVEN_FEATHER.get(), RavenFeatherRenderer::new);
        event.registerEntityRenderer(MaledictEntities.FIRST_VICISSITUDE.get(), FirstVicissitudeBossRenderer::new);
        event.registerEntityRenderer(MaledictEntities.DEMIURGE_STATUE.get(), DemiurgeStatueRenderer::new);
        event.registerEntityRenderer(MaledictEntities.DEMIURGE_TEAR.get(),
                                     DemiurgeTearRenderer::new);
        event.registerEntityRenderer(MaledictEntities.DEMIURGE_PILLAR.get(), DemiurgePillarRenderer::new);
        event.registerEntityRenderer(MaledictEntities.VICISSITUDE_LIGHT_ORB.get(), VicissitudeLightOrbRenderer::new);
        event.registerEntityRenderer(MaledictEntities.VICISSITUDE_SPIRIT_BOLT.get(), VicissitudeSpiritBoltRenderer::new);
        event.registerEntityRenderer(MaledictEntities.VICISSITUDE_SCYTHE.get(), VicissitudeScytheRenderer::new);
        event.registerEntityRenderer(MaledictEntities.CANKERBRINGER_SHOT.get(),
                                     CankerbringerShotRenderer::new);
    }

    /**
     * Malum registers the scythe boomerang renderer at normal priority. Running last lets the same
     * entity type distinguish Diplopia phantoms and delegate every other scythe back to Malum.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void overrideScytheBoomerangRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegistry.SCYTHE_BOOMERANG.get(),
                                     DiplopiaScytheBoomerangRenderer::new);
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(MaledictParticles.PURPLE_SOUL_FIRE.get(), PurpleSoulFireParticle.Provider::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FirstVicissitudeBossRenderer.LAYER,
                                      FirstVicissitudeBossModel::createBodyLayer);
        event.registerLayerDefinition(AgeOfEnlightenmentModel.LAYER,
                                      AgeOfEnlightenmentModel::createBodyLayer);
        event.registerLayerDefinition(GloamAntimonyArmorModel.HELMET, GloamAntimonyArmorModel::createHelmetLayer);
        event.registerLayerDefinition(GloamAntimonyArmorModel.CHESTPLATE, GloamAntimonyArmorModel::createChestplateLayer);
        event.registerLayerDefinition(RavenModel.LAYER, RavenModel::createBodyLayer);
        event.registerLayerDefinition(LightwardArmorModel.HELMET_LAYER,
                                      () -> LightwardArmorModel.createHelmetLayer(Minecraft.getInstance().getResourceManager()));
        event.registerLayerDefinition(LightwardArmorModel.CHESTPLATE_LAYER,
                                      LightwardArmorModel::createChestplateLayer);
        event.registerLayerDefinition(LightwardArmorModel.CHESTPLATE_DETAILS_LAYER,
                                      () -> LightwardArmorModel.createChestplateDetailsLayer(Minecraft.getInstance().getResourceManager()));
        event.registerLayerDefinition(LightwardArmorModel.LOWER_ARMOR_LAYER, LightwardArmorModel::createLowerArmorLayer);
        event.registerLayerDefinition(LightwardArmorModel.BOOTS_LAYER,
                                      () -> LightwardArmorModel.createBootsLayer(Minecraft.getInstance().getResourceManager()));
    }

    @SubscribeEvent
    public static void bakeLayers(EntityRenderersEvent.AddLayers event) {
        // Tags are loaded after renderer setup and can change on a datapack reload.
        var growth = new ManylimbRenderer.Growth();
        for (var type : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValues()) {
            Object renderer = event.getEntityRenderer(type);
            if (renderer instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> living) {
                ErosionLayer.attach(living);
            }
            if (renderer instanceof net.minecraft.client.renderer.entity.MobRenderer<?, ?> mob) {
                growth.attach(mob);
            }
            if (renderer instanceof net.minecraft.client.renderer.entity.SkeletonRenderer skeleton) {
                skeleton.addLayer(new OssiferousRenderer.Growth(skeleton));
            }
            if (renderer instanceof net.minecraft.client.renderer.entity.AbstractZombieRenderer<?, ?> zombie) {
                ProliferantRenderer.addGrowth(zombie);
            }
        }
        GloamAntimonyArmorModel.bake(event.getEntityModels());
        LightwardArmorClientExtensions.bake(event.getEntityModels());
        ageOfEnlightenmentModel = new AgeOfEnlightenmentModel(
                event.getEntityModels().bakeLayer(AgeOfEnlightenmentModel.LAYER));
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null){
                ErosionLayer.attach(renderer);
                renderer.addLayer(new RavenShoulderLayer(renderer, event.getEntityModels()));
                renderer.addLayer(new org.brahypno.maledict.client.item.curio.ThreadBracelet(renderer));
                renderer.addLayer(new PitchBlackTowerStaffMirrors(renderer));
            }
        }
    }

    /**
     * 面具模型实例，在 {@code AddLayers} 阶段烘焙。
     */
    public static AgeOfEnlightenmentModel ageOfEnlightenmentModel() {
        return ageOfEnlightenmentModel;
    }

    /**
     * 蛋壳皇帝的受击反馈：投递由 ChangeLib 负责，这里只在客户端注册一次表现入口。
     */
    @SubscribeEvent
    public static void registerHitFeedback(FMLClientSetupEvent event) {
        event.enqueueWork(EggshellWardClient::register);
    }

    /**
     * Curios 在 AddLayers 时冻结渲染器表，必须在客户端初始化阶段完成绑定。
     */
    @SubscribeEvent
    public static void registerCurioRenderers(FMLClientSetupEvent event) {
        event.enqueueWork(() -> CuriosRendererRegistry.register(
                MaledictItems.AGE_OF_ENLIGHTENMENT.get(), AgeOfEnlightenmentCurioRenderer::new));
        event.enqueueWork(() -> CuriosRendererRegistry.register(
                MaledictItems.LUNAR_MIDHEAVEN.get(), LunarMidheavenRenderer::new));
    }

    /**
     * 蛋壳纹画在快捷栏之前。两条延迟池显示叠在原版红心之后、护甲之前。
     */
    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelow(VanillaGuiOverlay.HOTBAR.id(), "eggshell_ward", EggshellWardOverlay::render);
        event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "bestial_obsession", BestialObsessionOverlay::render);
        event.registerAbove(VanillaGuiOverlay.PLAYER_HEALTH.id(), "delayed_vitals_heal",
                            DelayedVitalsOverlay.PENDING_HEAL);
        event.registerAbove(VanillaGuiOverlay.PLAYER_HEALTH.id(), "delayed_vitals_damage",
                            DelayedVitalsOverlay.PENDING_DAMAGE);
    }

    /**
     * 资源重载后刀痕贴图可用性与按帧缓存的 RenderType 都要重算。
     */
    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new IncursusRiftReloadListener());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0)
                return 0xFFFFFFFF;
            InvocationDefinition definition = InvocationDefinition.find(Minecraft.getInstance().level, stack);
            return definition == null ? 0xFFFFFFFF : 0xFF000000 | definition.tint();
        }, MaledictItems.INVOCATION_SIGIL.get());
        event.register((stack, tintIndex) -> {
                           if (tintIndex != 0 || !(stack.getItem() instanceof SpiritArrowItem arrowItem)){
                               return 0xFFFFFFFF;
                           }
                           return arrowItem.getDefiningSpiritType().getItemColor().getRGB();
                       },
                       MaledictItems.SACRED_SPIRIT_ARROW.get(),
                       MaledictItems.WICKED_SPIRIT_ARROW.get(),
                       MaledictItems.ARCANE_SPIRIT_ARROW.get(),
                       MaledictItems.ELDRITCH_SPIRIT_ARROW.get(),
                       MaledictItems.AERIAL_SPIRIT_ARROW.get(),
                       MaledictItems.AQUEOUS_SPIRIT_ARROW.get(),
                       MaledictItems.EARTHEN_SPIRIT_ARROW.get(),
                       MaledictItems.INFERNAL_SPIRIT_ARROW.get());
    }

    @SubscribeEvent
    public static void registerItemParticleEmitters(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ParticleEmitterHandler.registerItemParticleEmitter(
                    VOID_PARTICLES,
                    MaledictItems.INCURSUS_BLADE.get(), MaledictItems.AGE_OF_ENLIGHTENMENT.get(), MaledictItems.EMPEROR_IN_THE_EGGSHELL.get());
            ParticleEmitterHandler.registerItemParticleEmitter(
                    ESOTERICA_PARTICLES,
                    MaledictItems.ELEGY_BOW.get(), MaledictItems.BLEEDING_EYE.get(), MaledictItems.HANGMAN_FOOL.get(),
                    MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get(), MaledictItems.LIGHTFALL_CODEX.get(), MaledictItems.LIGHT_FRAGMENT.get(),
                    MaledictItems.LOVER_AXE.get());
        });
    }

    /**
     * 常驻后处理器只登记一次；Lodestone 按 isActive 执行，首次生效时才载入链。
     *
     * <p>这里只剩无常召唤的特效。微光视觉不再自己注册后处理器：它的画面参数以本地 profile
     * 交给 ChangeLib 的统一调度器（见 {@code InfraredClientHandler}），全屏后处理链由那边管理，
     * 否则两套实现会同时提亮。
     */
    @SubscribeEvent
    public static void registerPostProcessor(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PostProcessHandler.addInstance(VicissitudeSummoningPostProcessor.INSTANCE));
    }

    private MaledictClientSetup() {
    }
}
