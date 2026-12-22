package org.brahypno.maledict.registry;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.demiurge.DemiurgePillarEntity;
import org.brahypno.maledict.common.entity.demiurge.DemiurgeStatueEntity;
import org.brahypno.maledict.common.entity.demiurge.DemiurgeTearEntity;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity;
import org.brahypno.maledict.common.entity.congregate.Congregate;
import org.brahypno.maledict.common.entity.remnant.HollowCrowned;
import org.brahypno.maledict.common.entity.remnant.RuinKeeper;
import org.brahypno.maledict.common.entity.remnant.VoicelessPriest;
import org.brahypno.maledict.common.entity.remnant.WitlessSmith;
import org.brahypno.maledict.common.entity.remnant.MindlessRemnant;
import org.brahypno.maledict.common.entity.carnal.Carnal;
import org.brahypno.maledict.common.entity.insatiate.Insatiate;
import org.brahypno.maledict.common.entity.manylimb.Manylimb;
import org.brahypno.maledict.common.entity.ossiferous.Ossiferous;
import org.brahypno.maledict.common.entity.ossiferous.BoneArrow;
import org.brahypno.maledict.common.entity.proliferant.Proliferant;
import org.brahypno.maledict.common.entity.raven.RavenEntity;
import org.brahypno.maledict.common.entity.raven.RavenFeatherEntity;
import org.brahypno.maledict.common.item.weapon.remembrance.ProbeArrowEntity;
import org.brahypno.maledict.common.item.weapon.remembrance.ProbeSpectralArrowEntity;
import org.brahypno.maledict.common.item.weapon.remembrance.SpiritArrowEntity;
import org.brahypno.maledict.common.item.weapon.cankerbringer.CankerbringerShotEntity;
import org.brahypno.maledict.common.item.curio.hangman.HangmanTrapEntity;
import org.brahypno.maledict.common.item.curio.priestess.SoulEchoEntity;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeLightOrbEntity;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeScytheProjectileEntity;
import org.brahypno.maledict.common.entity.vicissitude.VicissitudeSpiritBoltEntity;
import org.brahypno.maledict.common.entity.wither.OssuaryFangs;
import org.brahypno.maledict.common.entity.wither.WeepingWitherEntity;
import org.brahypno.maledict.common.entity.wither.WeepingWitherSkeletonEntity;
import org.brahypno.maledict.common.entity.wither.WeepingWitherSkull;

@EventBusSubscriber(modid = Maledict.MODID)
public final class MaledictEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Maledict.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<DemiurgeStatueEntity>> DEMIURGE_STATUE =
            ENTITY_TYPES.register("demiurge_statue", () -> EntityType.Builder
                    .of(DemiurgeStatueEntity::new, MobCategory.MISC)
                    .sized(5.1F, 4.2F).clientTrackingRange(12).fireImmune()
                    .build("demiurge_statue"));

    public static final DeferredHolder<EntityType<?>, EntityType<DemiurgeTearEntity>> DEMIURGE_TEAR =
            ENTITY_TYPES.register("demiurge_tear", () -> EntityType.Builder
                    .of(DemiurgeTearEntity::new, MobCategory.MISC)
                    .sized(.2F, .6F).clientTrackingRange(10).updateInterval(1).noSave().noSummon().fireImmune()
                    .build("demiurge_tear"));

    public static final DeferredHolder<EntityType<?>, EntityType<DemiurgePillarEntity>> DEMIURGE_PILLAR =
            ENTITY_TYPES.register("demiurge_pillar", () -> EntityType.Builder
                    .of(DemiurgePillarEntity::new, MobCategory.MISC)
                    .sized(1.25F, 3.5F).clientTrackingRange(8).updateInterval(1).noSave().noSummon().fireImmune()
                    .build("demiurge_pillar"));

    public static final DeferredHolder<EntityType<?>, EntityType<SoulEchoEntity>> SOUL_ECHO =
            ENTITY_TYPES.register("soul_echo", () -> EntityType.Builder
                    .of(SoulEchoEntity::new, MobCategory.MISC).sized(0.6F, 1.8F)
                    .clientTrackingRange(8).updateInterval(20).noSave().noSummon().fireImmune()
                    .build("soul_echo"));

    public static final DeferredHolder<EntityType<?>, EntityType<HangmanTrapEntity>> HANGMAN_TRAP =
            ENTITY_TYPES.register("hangman_trap", () -> EntityType.Builder
                    .<HangmanTrapEntity>of(HangmanTrapEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F).clientTrackingRange(4).updateInterval(20)
                    .build("hangman_trap"));

    public static final DeferredHolder<EntityType<?>, EntityType<SpiritArrowEntity>> SPIRIT_ARROW =
            ENTITY_TYPES.register("spirit_arrow", () -> EntityType.Builder
                    .<SpiritArrowEntity>of(SpiritArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .build("spirit_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<ProbeArrowEntity>> PROBE_ARROW =
            ENTITY_TYPES.register("probe_arrow", () -> EntityType.Builder
                    .of(ProbeArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("probe_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<ProbeSpectralArrowEntity>> PROBE_SPECTRAL_ARROW =
            ENTITY_TYPES.register("probe_spectral_arrow", () -> EntityType.Builder
                    .of(ProbeSpectralArrowEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build("probe_spectral_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<FirstVicissitudeBossEntity>> FIRST_VICISSITUDE =
            ENTITY_TYPES.register("first_vicissitude", () -> EntityType.Builder
                    .of(FirstVicissitudeBossEntity::new, MobCategory.MONSTER)
                    .sized(1.6F, 4.375F)
                    .clientTrackingRange(12)
                    .fireImmune()
                    .build("first_vicissitude"));

    public static final DeferredHolder<EntityType<?>, EntityType<HollowCrowned>> HOLLOW_CROWNED =
            ENTITY_TYPES.register("hollow_crowned", () -> EntityType.Builder.of(HollowCrowned::new, MobCategory.MONSTER)
                    .sized(1.69F, 4F).clientTrackingRange(10).updateInterval(2).build("hollow_crowned"));
    public static final DeferredHolder<EntityType<?>, EntityType<RuinKeeper>> KEEPER =
            ENTITY_TYPES.register("ruin_keeper", () -> EntityType.Builder.of(RuinKeeper::new, MobCategory.MONSTER)
                    .sized(1.32F, 2.55F).clientTrackingRange(8).updateInterval(2).build("ruin_keeper"));

    public static final DeferredHolder<EntityType<?>, EntityType<VoicelessPriest>> PRIEST =
            ENTITY_TYPES.register("voiceless_priest", () -> EntityType.Builder.of(VoicelessPriest::new, MobCategory.MONSTER)
                    .sized(0.86F, 2.18F).clientTrackingRange(8).updateInterval(2).build("voiceless_priest"));

    public static final DeferredHolder<EntityType<?>, EntityType<WitlessSmith>> SMITH =
            ENTITY_TYPES.register("witless_smith", () -> EntityType.Builder.of(WitlessSmith::new, MobCategory.MONSTER)
                    .sized(1.18F, 2.18F).clientTrackingRange(8).updateInterval(2).build("witless_smith"));

    public static final DeferredHolder<EntityType<?>, EntityType<MindlessRemnant>> REMNANT =
            ENTITY_TYPES.register("mindless_remnant", () -> EntityType.Builder.of(MindlessRemnant::new, MobCategory.MONSTER)
                    .sized(0.76F, 1.96F).clientTrackingRange(8).updateInterval(2).build("mindless_remnant"));

    public static final DeferredHolder<EntityType<?>, EntityType<Congregate>> CONGREGATE =
            ENTITY_TYPES.register("congregate", () -> EntityType.Builder.<Congregate>of(
                    (type, level) -> new Congregate(type, level, false), MobCategory.MONSTER)
                    .sized(1.38F, 1.24F).clientTrackingRange(8).updateInterval(2).build("congregate"));

    public static final DeferredHolder<EntityType<?>, EntityType<Congregate>> CONGREGATE_FRAGMENT =
            ENTITY_TYPES.register("congregate_fragment", () -> EntityType.Builder.<Congregate>of(
                    (type, level) -> new Congregate(type, level, true), MobCategory.MONSTER)
                    .sized(0.57F, 0.58F).clientTrackingRange(8).updateInterval(2).build("congregate_fragment"));

    public static final DeferredHolder<EntityType<?>, EntityType<Carnal>> CARNAL =
            ENTITY_TYPES.register("carnal", () -> EntityType.Builder.of(Carnal::new, MobCategory.MONSTER)
                    .sized(0.85F, 1.9F).clientTrackingRange(8).updateInterval(2).build("carnal"));

    public static final DeferredHolder<EntityType<?>, EntityType<Insatiate>> INSATIATE =
            ENTITY_TYPES.register("insatiate", () -> EntityType.Builder.of(Insatiate::new, MobCategory.MONSTER)
                    .sized(1.65F, 1.7F).clientTrackingRange(10).updateInterval(2).build("insatiate"));

    public static final DeferredHolder<EntityType<?>, EntityType<Manylimb>> MANYLIMB =
            ENTITY_TYPES.register("manylimb", () -> EntityType.Builder.of(Manylimb::new, MobCategory.MONSTER)
                    .sized(1.35F, 0.9F).clientTrackingRange(8).build("manylimb"));

    public static final DeferredHolder<EntityType<?>, EntityType<Ossiferous>> OSSIFEROUS =
            ENTITY_TYPES.register("ossiferous", () -> EntityType.Builder.of(Ossiferous::new, MobCategory.MONSTER)
                    .sized(1.35F, 1.65F).clientTrackingRange(8).build("ossiferous"));

    public static final DeferredHolder<EntityType<?>, EntityType<BoneArrow>> BONE_ARROW =
            ENTITY_TYPES.register("bone_arrow", () -> EntityType.Builder.<BoneArrow>of(BoneArrow::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(1).build("bone_arrow"));

    public static final DeferredHolder<EntityType<?>, EntityType<Proliferant>> PROLIFERANT =
            ENTITY_TYPES.register("proliferant", () -> EntityType.Builder.of(Proliferant::new, MobCategory.MONSTER)
                    .sized(0.94F, 2.05F).clientTrackingRange(8).build("proliferant"));

    public static final DeferredHolder<EntityType<?>, EntityType<RavenEntity>> RAVEN =
            ENTITY_TYPES.register("raven", () -> EntityType.Builder
                    .of(RavenEntity::new, MobCategory.CREATURE)
                    .sized(1.0F, 1.0F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("raven"));

    public static final DeferredHolder<EntityType<?>, EntityType<RavenFeatherEntity>> RAVEN_FEATHER =
            ENTITY_TYPES.register("raven_feather", () -> EntityType.Builder
                    .<RavenFeatherEntity>of(RavenFeatherEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .build("raven_feather"));

    public static final DeferredHolder<EntityType<?>, EntityType<VicissitudeSpiritBoltEntity>> VICISSITUDE_SPIRIT_BOLT =
            ENTITY_TYPES.register("vicissitude_spirit_bolt", () -> EntityType.Builder
                    .<VicissitudeSpiritBoltEntity>of(VicissitudeSpiritBoltEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .fireImmune()
                    .build("vicissitude_spirit_bolt"));

    public static final DeferredHolder<EntityType<?>, EntityType<VicissitudeScytheProjectileEntity>> VICISSITUDE_SCYTHE =
            ENTITY_TYPES.register("vicissitude_scythe", () -> EntityType.Builder
                    .<VicissitudeScytheProjectileEntity>of(VicissitudeScytheProjectileEntity::new,
                            MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .fireImmune()
                    .build("vicissitude_scythe"));

    public static final DeferredHolder<EntityType<?>, EntityType<VicissitudeLightOrbEntity>> VICISSITUDE_LIGHT_ORB =
            ENTITY_TYPES.register("vicissitude_light_orb", () -> EntityType.Builder
                    .<VicissitudeLightOrbEntity>of(VicissitudeLightOrbEntity::new, MobCategory.MISC)
                    .sized(0.75F, 0.75F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .fireImmune()
                    .build("vicissitude_light_orb"));

    /** Vanilla evoker-fang type dimensions, tracked the same way; it is not a Mob, so no attributes. */
    public static final DeferredHolder<EntityType<?>, EntityType<OssuaryFangs>> OSSUARY_FANGS =
            ENTITY_TYPES.register("ossuary_fangs", () -> EntityType.Builder
                    .<OssuaryFangs>of(OssuaryFangs::new, MobCategory.MISC)
                    .sized(0.5F, 0.8F)
                    .clientTrackingRange(6)
                    .updateInterval(2)
                    .build("ossuary_fangs"));

    public static final DeferredHolder<EntityType<?>, EntityType<WeepingWitherEntity>> WEEPING_WITHER =
            ENTITY_TYPES.register("weeping_wither", () -> EntityType.Builder
                    .of(WeepingWitherEntity::new, MobCategory.MONSTER)
                    .sized(1.08F, 4.2F)
                    .clientTrackingRange(10)
                    .fireImmune()
                    .build("weeping_wither"));

    public static final DeferredHolder<EntityType<?>, EntityType<WeepingWitherSkull>> WEEPING_WITHER_SKULL =
            ENTITY_TYPES.register("weeping_wither_skull", () -> EntityType.Builder
                    .<WeepingWitherSkull>of(WeepingWitherSkull::new, MobCategory.MISC)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .fireImmune()
                    .build("weeping_wither_skull"));

    public static final DeferredHolder<EntityType<?>, EntityType<WeepingWitherSkeletonEntity>>
            WEEPING_WITHER_SKELETON =
            ENTITY_TYPES.register("weeping_wither_skeleton", () -> EntityType.Builder
                    .of(WeepingWitherSkeletonEntity::new, MobCategory.MONSTER)
                    .sized(0.7F, 2.4F)
                    .clientTrackingRange(8)
                    .fireImmune()
                    .build("weeping_wither_skeleton"));

    public static final DeferredHolder<EntityType<?>, EntityType<CankerbringerShotEntity>> CANKERBRINGER_SHOT =
            ENTITY_TYPES.register("cankerbringer_shot", () -> EntityType.Builder
                    .<CankerbringerShotEntity>of(CankerbringerShotEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(10).updateInterval(1).fireImmune().build("cankerbringer_shot"));

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(SOUL_ECHO.get(), SoulEchoEntity.createLivingAttributes().build());
        event.put(FIRST_VICISSITUDE.get(), FirstVicissitudeBossEntity.createAttributes().build());
        event.put(DEMIURGE_STATUE.get(), DemiurgeStatueEntity.createAttributes().build());
        event.put(WEEPING_WITHER.get(), WeepingWitherEntity.createAttributes().build());
        event.put(WEEPING_WITHER_SKELETON.get(), WeepingWitherSkeletonEntity.createAttributes().build());
        event.put(OSSIFEROUS.get(), Ossiferous.attributes().build());
        event.put(HOLLOW_CROWNED.get(), HollowCrowned.attributes().build());
        event.put(KEEPER.get(), RuinKeeper.attributes().build());
        event.put(PRIEST.get(), VoicelessPriest.attributes().build());
        event.put(SMITH.get(), WitlessSmith.attributes().build());
        event.put(REMNANT.get(), MindlessRemnant.attributes().build());
        event.put(CONGREGATE.get(), Congregate.attributes(false).build());
        event.put(CONGREGATE_FRAGMENT.get(), Congregate.attributes(true).build());
        event.put(CARNAL.get(), Carnal.attributes().build());
        event.put(INSATIATE.get(), Insatiate.attributes().build());
        event.put(MANYLIMB.get(), Manylimb.attributes().build());
        event.put(PROLIFERANT.get(), Proliferant.attributes().build());
        event.put(RAVEN.get(), RavenEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        event.register(PRIEST.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VoicelessPriest::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SMITH.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WitlessSmith::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(REMNANT.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, MindlessRemnant::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CONGREGATE.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Congregate::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CARNAL.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Carnal::checkMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(INSATIATE.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Insatiate::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MANYLIMB.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Manylimb::canSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(OSSIFEROUS.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Ossiferous::checkMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(PROLIFERANT.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Proliferant::checkMonsterSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(RAVEN.get(), net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RavenEntity::checkRavenSpawnRules,
                RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private MaledictEntities() {
    }
}
