package org.brahypno.maledict.common.realm;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.core.handlers.WeepingWellRejectionHandler;
import com.sammy.malum.registry.common.MalumAttachmentTypes;
import com.sammy.malum.registry.common.MalumMobEffects;
import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.realm.reliquary.InvertedReliquaryPiece;
import org.brahypno.maledict.common.realm.reliquary.InvertedReliquaryStructure;
import org.brahypno.maledict.data.worldgen.MaledictWorldgen;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.brahypno.maledict.common.entity.proliferant.Proliferant;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.brahypno.maledict.common.entity.proliferant.Proliferation;
import org.brahypno.maledict.registry.MaledictEntities;
import com.sammy.malum.core.listeners.ReapingDataReloadListener;
import com.sammy.malum.core.listeners.SpiritDataReloadListener;
import net.minecraft.world.level.gameevent.GameEvent;
import org.brahypno.maledict.common.entity.congregate.Congregate;
import org.brahypno.maledict.common.entity.insatiate.Insatiate;
import org.brahypno.maledict.common.block.AmalgamBlock;
import org.brahypno.maledict.common.block.AmalgamPalette;
import org.brahypno.maledict.registry.MaledictBlocks;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class BlightedRealmTest {

    /**
     * 地表断言写的是「表面规则跑过」，不是「每一列都恰好是腐枯材料」。
     *
     * <p>装饰步骤把矿脉放在表面规则之后（本维度里矿脉寄生在污秽石/扭曲石上，落下来的是原版矿石方块），
     * 所以露头矿脉能在地表掏出一块 {@code minecraft:iron_ore}，单列断言就红在这块矿石上——原版主世界
     * 同样如此，这不是表面规则的失败。改成两半：任何原版地表材料出现在采样列即失败（表面规则整体没跑时
     * 必红），腐枯材料必须占九列里的多数（表面规则大面积失效时必红），单列被矿脉或地衣穿透时不红。
     *
     * <p>地宫另有一条：模板必须真的被 {@code StructureTemplateManager} 读出来。1.21 把数据包里的模板目录
     * 从 {@code structures/} 改成了 {@code structure/}，读不到时管理器不抛异常，只给一份空模板——piece
     * 照样成立、{@code /locate} 照样能定位，可放置阶段（{@code placeInWorld} 见 {@code palettes} 为空即返回）
     * 一块方块都不放，正是「能定位却不生成」。GameTest 服务端本身不生成结构（{@code generateStructures=false}），
     * 所以这里查模板与 piece 的包围盒，而不是等自然生成。
     */
    @GameTest(template = "test_empty", batch = "blighted_realm", timeoutTicks = 300)
    public static void dimensionAndNativeWorldgenLoad(GameTestHelper helper) {
        var realm = helper.getLevel().getServer().getLevel(BlightedRealm.LEVEL);
        check(helper, realm != null, "The generated dimension must load on a dedicated server");
        check(helper, realm.dimensionType().coordinateScale() == 16 && realm.dimensionType().hasFixedTime(),
                "The dimension has 16:1 scale and fixed celestial time");
        check(helper, !realm.dimensionType().respawnAnchorWorks(), "Respawn anchors must not bind a spawn");
        check(helper, realm.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator,
                "Terrain uses the overworld-style noise generator");
        MalignantLeadOreScenario.checkLeadDropsAndCrafting(helper);
        StrangeCrystalScenario.verify(helper);
        BlightedAridScenario.saltCrustLootAndDesertTags(helper);
        BlightedAridScenario.bothDryBiomesExposeSaltAndGenerateTheirOwnLandforms(helper);
        BlightedAridScenario.nativeClimateProducesAllRealmBiomes(helper);
        BlockPos sample = new BlockPos(512, 64, 512);
        realm.getChunk(sample);
        var biome = realm.getBiome(sample);
        RemnantChecks.verify(helper, realm, sample.atY(270));
        checkWildMobs(helper, realm, sample.above(8));
        checkMutations(helper, realm, sample);
        checkAntimonyWorldgen(helper, realm);
        check(helper, biome.is(BiomeTags.IS_OVERWORLD),
                "The realm biomes expose the overworld generation tag");
        check(helper, biome.is(BiomeTags.HAS_STRONGHOLD),
                "Strongholds inherit overworld membership through the vanilla nested tag");
        check(helper, !biome.value().hasPrecipitation() && biome.value().getWaterColor() == 0x30243E,
                "The biome has still weather and purple water");
        // 九列都留在 sample 自己那个区块里（区块占 512..527）；跨区块取样本会连带生成邻区块。
        int blighted = 0;
        String offender = "";
        String other = "";
        for (int dx : new int[]{2, 8, 13}) {
            for (int dz : new int[]{2, 8, 13}) {
                int x = sample.getX() + dx;
                int z = sample.getZ() + dz;
                int height = realm.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                var ground = realm.getBlockState(new BlockPos(x, height - 1, z));
                if (blightedGround(ground)) {
                    blighted++;
                } else if (vanillaSurface(ground)) {
                    offender = ground + " at " + x + "," + (height - 1) + "," + z;
                } else {
                    other = ground + " at " + x + "," + (height - 1) + "," + z;
                }
            }
        }
        check(helper, offender.isEmpty(), "Surface generation must not leave vanilla surface materials; got " + offender);
        check(helper, blighted * 2 > 9,
                "Blighted ground must still dominate the sampled surface; only " + blighted + "/9 columns, last outlier " + other);
        check(helper, realm.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).containsKey(MaledictWorldgen.TREES.location()),
                "The native soulwood configured feature must load");
        checkScarstoneGeneration(helper, realm, sample.offset(40, 210, 40));

        var templates = helper.getLevel().getServer().getStructureManager();
        Vec3i size = new Vec3i(InvertedReliquaryStructure.SIZE, InvertedReliquaryStructure.HEIGHT, InvertedReliquaryStructure.SIZE);
        for (String variant : new String[]{"intact", "fractured", "sunken"}) {
            var template = templates.get(InvertedReliquaryPiece.templateId(variant));
            check(helper, template.isPresent() && template.get().getSize().equals(size),
                    "The " + variant + " reliquary template must load as " + size + " from "
                            + "data/maledict/structure/inverted_reliquary/" + variant + ".nbt (1.21's template folder is singular); got "
                            + template.map(loaded -> loaded.getSize().toString()).orElse("no such template"));
        }
        var turned = new InvertedReliquaryPiece(templates, BlockPos.ZERO, Rotation.CLOCKWISE_90, "intact").getBoundingBox();
        check(helper, turned.maxX() - turned.minX() + 1 == InvertedReliquaryStructure.SIZE
                        && turned.maxZ() - turned.minZ() + 1 == InvertedReliquaryStructure.SIZE
                        && turned.maxY() - turned.minY() + 1 == InvertedReliquaryStructure.HEIGHT,
                "A quarter-turned reliquary must stay inside its own footprint around the pivot; got " + turned);
        helper.succeed();
    }

    private static boolean blightedGround(BlockState state) {
        return state.is(MalumBlocks.BLIGHTED_EARTH.get()) || state.is(MalumBlocks.TAINTED_ROCK.get())
                || state.is(MalumBlocks.TWISTED_ROCK.get()) || state.is(org.brahypno.maledict.common.MaledictTags.BLIGHTED_ARID_GROUND)
                || state.is(Blocks.MUD)
                || state.is(MalumBlocks.SCARSTONE.get()) || state.is(MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get())
                || state.is(MalumBlocks.BLIGHTED_SOULWOOD.get()) || state.is(MalumBlocks.SOULWOOD_LOG.get())
                || state.is(BlockTags.LEAVES);
    }

    private static void checkWildMobs(GameTestHelper helper, ServerLevel realm, BlockPos pos) {
        var carnal = MaledictEntities.CARNAL.get().create(realm);
        var dummy = EntityType.COW.create(realm);
        carnal.moveTo(pos, 0, 0);
        dummy.moveTo(pos, 0, 0);
        check(helper, carnal.getMaxHealth() == 20 && carnal.getMainHandItem().isEmpty()
                        && carnal.doHurtTarget(dummy) && dummy.getHealth() == dummy.getMaxHealth() - 4,
                "Carnal claws should deal four damage unarmed");

        var beast = MaledictEntities.INSATIATE.get().create(realm);
        var prey = EntityType.RABBIT.create(realm);
        beast.moveTo(pos, 0, 0);
        prey.moveTo(pos.east(8), 0, 0);
        var ears = beast.getVibrationUser();
        var step = GameEvent.Context.of(prey);
        check(helper, ears.canReceiveVibration(realm, prey.blockPosition(), GameEvent.STEP, step)
                        && !ears.canReceiveVibration(realm, prey.blockPosition(), GameEvent.PROJECTILE_SHOOT, step),
                "Prey footsteps count, projectile launches do not");
        ears.onReceiveVibration(realm, prey.blockPosition(), GameEvent.STEP, prey, null, 8);
        check(helper, beast.action() == Insatiate.Action.ALERT && beast.getTarget() == null,
                "The first footstep alerts the predator");
        beast.tickCount += 201;
        ears.onReceiveVibration(realm, prey.blockPosition(), GameEvent.STEP, prey, null, 8);
        check(helper, beast.action() == Insatiate.Action.ALERT && beast.getTarget() == null,
                "After 201 ticks the previous footstep has expired");
        beast.tickCount += 200;
        ears.onReceiveVibration(realm, prey.blockPosition(), GameEvent.STEP, prey, null, 8);
        check(helper, beast.action() == Insatiate.Action.HUNT && beast.getTarget() == prey,
                "A second footstep from the same prey starts pursuit");
        beast.killedEntity(realm, prey);
        check(helper, beast.action() == Insatiate.Action.EAT && beast.getTarget() == null,
                "Killing prey starts feeding");
        beast.hurt(realm.damageSources().generic(), 3);
        check(helper, beast.action() == Insatiate.Action.ROAM, "Damage interrupts feeding");

        var buds = new java.util.ArrayList<Congregate>();
        java.util.function.Consumer<EntityJoinLevelEvent> observe = event -> {
            if (event.getLevel() == realm && event.getEntity() instanceof Congregate mob && mob.isFragment()) buds.add(mob);
        };
        NeoForge.EVENT_BUS.addListener(observe);
        try {
            var colony = MaledictEntities.CONGREGATE.get().create(realm);
            colony.moveTo(pos, 0, 0);
            colony.setTarget(dummy);
            var source = realm.damageSources().generic();
            colony.hurt(source, 18);
            check(helper, colony.getHealth() == 6 && colony.shedCount() == 2 && buds.size() == 2
                            && buds.stream().allMatch(bud -> bud.getTarget() == dummy && bud.getHealth() == 4),
                    "A surviving hit across both thresholds detaches two buds carrying the target");
            var restored = MaledictEntities.CONGREGATE.get().create(realm);
            restored.load(colony.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
            restored.heal(18);
            restored.invulnerableTime = 0;
            restored.hurt(source, 16);
            buds.getFirst().hurt(source, 2);
            check(helper, restored.shedCount() == 2 && buds.size() == 2,
                    "Reloading, healing and wounding a bud cannot produce more buds");
        } finally {
            NeoForge.EVENT_BUS.unregister(observe);
            buds.forEach(Congregate::discard);
        }
        var reaping = ReapingDataReloadListener.REAPING_DATA;
        check(helper, reaping.get(MaledictEntities.INSATIATE.getId()).size() == 2
                        && reaping.containsKey(MaledictEntities.CARNAL.getId())
                        && reaping.containsKey(MaledictEntities.CONGREGATE.getId())
                        && !reaping.containsKey(MaledictEntities.CONGREGATE_FRAGMENT.getId()),
                "Only the three full monsters have reaping rewards");
        check(helper, SpiritDataReloadListener.HAS_NO_DATA.contains(MaledictEntities.CONGREGATE.getId())
                        && SpiritDataReloadListener.HAS_NO_DATA.contains(MaledictEntities.CONGREGATE_FRAGMENT.getId()),
                "Neither the colony nor its buds should receive default monster spirits");
    }

    private static void checkMutations(GameTestHelper helper, ServerLevel realm, BlockPos sample) {
        var zombie = EntityType.ZOMBIE.create(realm);
        zombie.moveTo(sample, 0, 0);
        zombie.setHealth(zombie.getMaxHealth() / 2);
        check(helper, Proliferation.mutation(zombie) == MaledictEntities.PROLIFERANT.get()
                && Proliferation.mutation(EntityType.SKELETON.create(realm)) == MaledictEntities.OSSIFEROUS.get()
                && Proliferation.mutation(EntityType.CAVE_SPIDER.create(realm)) == MaledictEntities.MANYLIMB.get(),
                "Source tags must resolve all three mutation families");
        check(helper, MaledictEntities.PROLIFERANT.get().is(EntityTypeTags.UNDEAD)
                && MaledictEntities.OSSIFEROUS.get().is(EntityTypeTags.UNDEAD)
                && MaledictEntities.MANYLIMB.get().is(EntityTypeTags.ARTHROPOD),
                "Mutations retain their original creature tags");
        for (int stage = 1; stage <= 2; stage++) {
            zombie.getPersistentData().putInt("MaledictProliferation", stage * 12000 - 1);
            Proliferation.tick(new EntityTickEvent.Post(zombie));
            check(helper, Proliferation.stage(zombie) == stage && zombie.getMaxHealth() == 20 + stage
                    && zombie.getHealth() == zombie.getMaxHealth() / 2, "Growth must preserve health fraction");
        }
        // The sample chunk is generated but may be outside the server's entity tracking range.
        var results = new java.util.ArrayList<Proliferant>();
        java.util.function.Consumer<EntityJoinLevelEvent> observe = event -> {
            if (event.getLevel() == realm && event.getEntity() instanceof Proliferant mob) results.add(mob);
        };
        NeoForge.EVENT_BUS.addListener(observe);
        try {
            zombie.getPersistentData().putInt("MaledictProliferation", 35999);
            Proliferation.tick(new EntityTickEvent.Post(zombie));
            check(helper, zombie.isRemoved(), "The source zombie must retire after conversion");
            check(helper, results.size() == 1, "Expected one Proliferant, got " + results.size());
            var mob = results.getFirst();
            check(helper, mob.position().equals(zombie.position()), "Conversion must preserve position");
            check(helper, mob.getHealth() == 12, "Expected half health, got " + mob.getHealth());
        } finally {
            NeoForge.EVENT_BUS.unregister(observe);
            results.forEach(Proliferant::discard);
        }
    }

    private static void checkAntimonyWorldgen(GameTestHelper helper, ServerLevel realm) {
        var biomes = realm.registryAccess().registryOrThrow(Registries.BIOME);
        for (var key : List.of(BlightedRealm.WASTES, BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP,
                BlightedRealm.DESERT, BlightedRealm.SALT_FLATS, BlightedRealm.SNOWFIELDS, BlightedRealm.SCARSTONE_PEAKS, BlightedRealm.SCARSTONE_CAVERNS)) {
            var placed = biomes.getOrThrow(key).getGenerationSettings().features().stream()
                    .flatMap(net.minecraft.core.HolderSet::stream).flatMap(holder -> holder.unwrapKey().stream())
                    .map(net.minecraft.resources.ResourceKey::location).toList();
            for (String kind : List.of("small", "medium", "large", "buried")) {
                check(helper, placed.contains(ResourceLocation.fromNamespaceAndPath("maledict", "ore_gloam_antimony_" + kind)),
                        key.location() + " must load the " + kind + " antimony deposit");
            }
            check(helper, placed.stream().noneMatch(id -> id.getNamespace().equals("minecraft") && id.getPath().startsWith("ore_diamond")),
                    key.location() + " must replace every vanilla diamond placement");
            for (String kind : List.of("shallow", "outcrop")) {
                check(helper, placed.contains(ResourceLocation.fromNamespaceAndPath("maledict", "ore_gloam_antimony_" + kind))
                                == key.equals(BlightedRealm.DESERT),
                        "Only the Blighted Desert should have antimony " + kind);
            }
        }
    }

    private static void checkScarstoneGeneration(GameTestHelper helper, ServerLevel realm, BlockPos cave) {
        // GameTest's flat world preset carries its own dimension entries. Read the shipping dimension resource here.
        var generator = RegistryDataLoader.load(realm.getServer().getResourceManager(), realm.registryAccess(),
                        RegistryDataLoader.DIMENSION_REGISTRIES)
                .registryOrThrow(Registries.LEVEL_STEM).getOrThrow(BlightedRealm.STEM).generator();
        check(helper, generator.getBiomeSource() instanceof MultiNoiseBiomeSource,
                "The realm uses three-dimensional climate distribution");
        var source = (MultiNoiseBiomeSource) generator.getBiomeSource();
        var snow = source.getNoiseBiome(Climate.target(-0.8F, 0, 0.5F, -0.7F, 0, 0.65F));
        check(helper, snow.is(BlightedRealm.SNOWFIELDS) && snow.value().hasPrecipitation()
                        && snow.value().getBaseTemperature() == 0.0F,
                "Cold inland ridges must receive snow");
        var weather = realm.getLevelData();
        check(helper, weather instanceof BlightedRealmLevelData, "The realm must persist its own weather");
        var overworld = realm.getServer().overworld().getLevelData();
        boolean rain = overworld.isRaining();
        boolean previous = weather.isRaining();
        try {
            weather.setRaining(!rain);
            check(helper, weather.isRaining() != rain && overworld.isRaining() == rain,
                    "Realm rain must not change overworld weather");
        } finally {
            weather.setRaining(previous);
        }
        int gold = AmalgamPalette.id(realm, "gold");
        check(helper, gold > 0 && AmalgamPalette.id(realm, "iron") == 0,
                "The metal palette must accept gold and exclude iron");
        var amalgam = AmalgamBlock.stack(gold, 1);
        check(helper, AmalgamBlock.material(amalgam.copy()) == gold,
                "The amalgam item must retain its material component");
        var amalgamState = MaledictBlocks.AMALGAM.get().defaultBlockState().setValue(AmalgamBlock.MATERIAL, gold);
        var drops = net.minecraft.world.level.block.Block.getDrops(amalgamState, realm, cave, null);
        check(helper, drops.size() == 1 && AmalgamBlock.material(drops.getFirst()) == gold,
                "Mining a gold amalgam must copy its material into the drop");
        var snowFeatures = snow.value().getGenerationSettings().features().stream()
                .flatMap(group -> group.stream()).map(holder -> holder.unwrapKey().orElseThrow().location().getPath()).toList();
        check(helper, snowFeatures.containsAll(java.util.List.of("silent_vent", "mercurial_pool_frozen", "blighted_snow_cover"))
                        && snowFeatures.indexOf("mercurial_pool_frozen") < snowFeatures.indexOf("blighted_snow_cover"),
                "Frozen pools should generate before snow cover");
        var peaks = source.getNoiseBiome(Climate.target(0, 0, 0.5F, -0.7F, 0, 0.65F));
        var caverns = source.getNoiseBiome(Climate.target(0, 0, 0.85F, 0.2F, 0.6F, 0));
        var wastes = source.getNoiseBiome(Climate.target(0, 0, 0.85F, 0.2F, 0, 0));
        check(helper, peaks.is(BlightedRealm.SCARSTONE_PEAKS) && caverns.is(BlightedRealm.SCARSTONE_CAVERNS)
                        && wastes.is(BlightedRealm.WASTES),
                "A far inland waste column can have caverns at depth independently of any peak");
        check(helper, source.getNoiseBiome(Climate.target(0, 0, 0.5F, -0.7F, 0.6F, 0.65F)).is(BlightedRealm.WASTES)
                        && source.getNoiseBiome(Climate.target(0, 0, 0.85F, -0.7F, 0.6F, -0.65F)).is(BlightedRealm.SCARSTONE_CAVERNS),
                "A ridge is neither required nor sufficient for a cavern");
        var swamp = source.getNoiseBiome(Climate.target(0, 0, 0.85F, 0.75F, 0, 0));
        var mangrove = source.getNoiseBiome(Climate.target(0.5F, 0, 0.85F, 0.75F, 0, 0));
        var swampCavern = source.getNoiseBiome(Climate.target(0, 0, 0.85F, 0.75F, 0.6F, 0));
        check(helper, swamp.is(BlightedRealm.SWAMP) && mangrove.is(BlightedRealm.MANGROVE_SWAMP)
                        && swampCavern.is(BlightedRealm.SCARSTONE_CAVERNS),
                "Mild and warm lowlands select their own swamps while far inland caves keep their depth band");
        var sampler = realm.getChunkSource().randomState().sampler();
        var naturalCaverns = source.findClosestBiome3d(cave.atY(20), 8192, 96, 32,
                holder -> holder.is(BlightedRealm.SCARSTONE_CAVERNS), sampler, realm);
        check(helper, source.findClosestBiome3d(cave.atY(120), 4096, 64, 32,
                        holder -> holder.is(BlightedRealm.SCARSTONE_PEAKS), sampler, realm) != null
                        && naturalCaverns != null,
                "Both new biomes can be located against the realm's real terrain noise");
        check(helper, hasCarvedCavern(realm, (NoiseBasedChunkGenerator) generator, source, naturalCaverns.getFirst()),
                "The shipping noise generator opens a tall room beneath solid rock in the cavern biome");
        var placed = realm.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        var swampStart = cave.atY(63);
        check(helper, source.findClosestBiome3d(swampStart, 6400, 32, 64, holder -> holder.is(BlightedRealm.SWAMP),
                        sampler, realm) != null
                        && source.findClosestBiome3d(swampStart, 6400, 32, 64, holder -> holder.is(BlightedRealm.MANGROVE_SWAMP),
                        sampler, realm) != null
                        && swamp.value().getGenerationSettings().hasFeature(placed.getOrThrow(MaledictWorldgen.PLACED_MARSH_SOULWOOD))
                        && mangrove.value().getGenerationSettings().hasFeature(placed.getOrThrow(MaledictWorldgen.PLACED_SWAMP_SOULWOOD)),
                "Both swamps can be located in the shipping biome source and grow their own shore trees");
        check(helper, peaks.value().getGenerationSettings().hasFeature(placed.getOrThrow(MaledictWorldgen.PLACED_SCARSTONE_OUTCROP))
                        && caverns.value().getGenerationSettings().hasFeature(placed.getOrThrow(MaledictWorldgen.PLACED_SCARSTONE_CAVE_FORMATION))
                        && caverns.value().getGenerationSettings().hasFeature(placed.getOrThrow(MaledictWorldgen.PLACED_SCARSTONE_COLUMNS))
                        && caverns.value().getGenerationSettings().hasFeature(placed.getOrThrow(MaledictWorldgen.PLACED_SCARSTONE_CAVE_FLOOR))
                        && wastes.value().getGenerationSettings().hasFeature(placed.getOrThrow(MaledictWorldgen.PLACED_GROWTH)),
                "Each biome loads its own natural decoration");

        var rock = MalumBlocks.TWISTED_ROCK.get().defaultBlockState();
        for (var pos : BlockPos.betweenClosed(cave.offset(-5, -8, -5), cave.offset(5, 20, 5))) {
            int dy = pos.getY() - cave.getY();
            realm.setBlock(pos, dy == -8 || (dy >= 8 && dy <= 16) ? rock : Blocks.CAVE_AIR.defaultBlockState(),
                    Block.UPDATE_CLIENTS);
        }
        var outcrop = cave.above(17);
        var features = realm.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE);
        check(helper, features.getOrThrow(MaledictWorldgen.SCARSTONE_OUTCROP).place(realm, generator, RandomSource.create(14), outcrop),
                "An exposed rock surface grows a Scarstone outcrop");
        for (var pos : BlockPos.betweenClosed(outcrop.offset(-3, -1, -3), outcrop.offset(3, 3, 3))) {
            var state = realm.getBlockState(pos);
            check(helper, !state.is(MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get())
                            && !state.is(MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get()),
                    "Surface outcrops contain only scarstone and native groundcover");
        }
        check(helper, features.getOrThrow(MaledictWorldgen.SCARSTONE_CAVE_FORMATION).place(realm, generator, RandomSource.create(8), cave),
                "An enclosed rock cavity grows Scarstone formations");

        boolean rising = false;
        boolean hanging = false;
        boolean crystalBase = false;
        for (var pos : BlockPos.betweenClosed(cave.offset(-3, -7, -3), cave.offset(3, 7, 3))) {
            var state = realm.getBlockState(pos);
            if (!state.is(MaledictBlocks.STRANGE_CRYSTAL_SPIKE.get())) continue;
            check(helper, state.canSurvive(realm, pos), "Each generated crystal spike has support at " + pos);
            Direction growth = state.getValue(PointedDripstoneBlock.TIP_DIRECTION);
            rising |= growth == Direction.UP;
            hanging |= growth == Direction.DOWN;
            crystalBase |= realm.getBlockState(pos.relative(growth.getOpposite())).is(MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get());
        }
        check(helper, rising && hanging, "A deep rock cavity grows both stalactites and stalagmites");
        check(helper, crystalBase, "A cavern column grows from the full crystal block");
        check(helper, features.getOrThrow(MaledictWorldgen.SCARSTONE_COLUMNS).place(realm, generator, RandomSource.create(53), cave),
                "A tall chamber grows solid, tapered Scarstone columns");
        var scarstone = MalumBlocks.SCARSTONE.get();
        check(helper, realm.getBlockState(cave.offset(1, -7, 0)).is(scarstone)
                        && realm.getBlockState(cave.offset(-1, 7, 0)).is(scarstone),
                "The floor and ceiling columns extend the Scarstone base sideways into the chamber");
        var recipe = realm.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("maledict", "strange_crystal_block"))
                .orElseThrow().value();
        var crystal = new ItemStack(MalumBlocks.STRANGE_CRYSTAL.get());
        check(helper, recipe.getIngredients().size() == 4
                        && recipe.getIngredients().stream().allMatch(ingredient -> ingredient.test(crystal))
                        && recipe.getResultItem(realm.registryAccess()).is(MaledictBlocks.STRANGE_CRYSTAL_BLOCK.get().asItem()),
                "Four Malum crystals craft the full crystal block");

        var floor = cave.below(80);
        for (var pos : BlockPos.betweenClosed(floor.offset(-7, 0, -7), floor.offset(7, 67, 7))) {
            int height = pos.getY() - floor.getY();
            realm.setBlock(pos, height == 0 || height >= 60 ? rock : Blocks.CAVE_AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        check(helper, features.getOrThrow(MaledictWorldgen.SCARSTONE_CAVE_FLOOR)
                        .place(realm, generator, RandomSource.create(32), floor.above(46)),
                "The floor feature can reach a broad floor more than 36 blocks below the sampled air");
        check(helper, realm.getBlockState(floor.above(3)).is(scarstone)
                        && realm.getBlockState(floor.offset(1, 1, 0)).is(scarstone)
                        && realm.getBlockState(floor.above(59)).isAir(),
                "Wide hall floor clusters rise from a broad base and leave the ceiling untouched");
    }

    private static boolean hasCarvedCavern(ServerLevel realm, NoiseBasedChunkGenerator generator,
                                           MultiNoiseBiomeSource source, BlockPos origin) {
        var noise = realm.getChunkSource().randomState();
        var settings = realm.registryAccess().registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD);
        var vanillaNoise = RandomState.create(realm.registryAccess().asGetterLookup(), NoiseGeneratorSettings.OVERWORLD, realm.getSeed());
        var vanilla = new NoiseBasedChunkGenerator(source, settings);
        for (int dx = -48; dx <= 48; dx += 8) {
            for (int dz = -48; dz <= 48; dz += 8) {
                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int roof = generator.getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, realm, noise);
                var column = generator.getBaseColumn(x, z, realm, noise);
                var original = vanilla.getBaseColumn(x, z, realm, vanillaNoise);
                int carved = 0;
                for (int y = Math.max(-52, roof - 105); y < roof - 12; y++) {
                    boolean cavernAir = column.getBlock(y).isAir() && !original.getBlock(y).isAir()
                            && source.getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z),
                            noise.sampler()).is(BlightedRealm.SCARSTONE_CAVERNS)
                            && noise.sampler().sample(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z))
                            .continentalness() >= Climate.quantizeCoord(0.8F);
                    carved = cavernAir ? carved + 1 : 0;
                    if (carved == 8) return true;
                }
            }
        }
        return false;
    }

    /** 出现即说明表面规则没跑：矿石、地衣、水这些后置装饰步骤放上去的方块都不在此列。 */
    private static boolean vanillaSurface(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE) || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE) || state.is(Blocks.ANDESITE) || state.is(Blocks.TUFF)
                || state.is(Blocks.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY)
                || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.PACKED_ICE);
    }

    @GameTest(template = "test_empty", batch = "blighted_realm", timeoutTicks = 400)
    public static void rejectionHookBuildsAndReturnsThroughPairedWell(GameTestHelper helper) {
        FakePlayer player = player(helper.getLevel());
        BlockPos core = makeSource(helper, player);
        var inventory = CuriosApi.getCuriosInventory(player).orElseThrow(IllegalStateException::new);
        inventory.setCurios(Map.of("delusion", new CurioStacksHandler(inventory, "delusion", 1,
                true, true, true, ICurio.DropRule.DEFAULT)));
        inventory.setEquippedCurio("delusion", 0, HangmanFoolItem.create(0));
        var darkness = player.getData(MalumAttachmentTypes.WEEPING_WELL_INFO);
        darkness.voidRejection = 59;
        darkness.primordialGoopTimer = 2;
        WeepingWellRejectionHandler.entityTick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Pre(player));
        check(helper, BlightedRealm.is(player.serverLevel()), "The real 60th-tick rejection call must traverse through the mixin; dimension="
                + player.level().dimension().location() + ", rejection=" + darkness.voidRejection + ", contact=" + darkness.primordialGoopTimer
                + ", eligible=" + WellAdmission.hasVisionEquipment(player));
        var links = WeepingWellLinks.get(player.serverLevel());
        var link = links.find(GlobalPos.of(Level.OVERWORLD, core));
        check(helper, link != null && player.serverLevel().getBlockState(link.realm().core().pos()).is(MalumBlocks.VOID_CONDUIT.get()),
                "Traversal must place the native well template and remember both ends");
        darkness = player.getData(MalumAttachmentTypes.WEEPING_WELL_INFO);
        check(helper, darkness.isInRejectedState && darkness.voidRejection == 60 && player.getData(MalumAttachmentTypes.TOUCH_OF_DARKNESS).touchOfDarkness == 100
                        && !player.hasEffect(MalumMobEffects.REJECTED)
                        && !player.getData(MalumAttachmentTypes.PROGRESSION_DATA).hasBeenRejected,
                "Emergence reuses native motion and darkness without rejected potion or revelation: rejection=" + darkness.voidRejection
                        + ", rejected=" + darkness.isInRejectedState + ", touch=" + player.getData(MalumAttachmentTypes.TOUCH_OF_DARKNESS).touchOfDarkness
                        + ", potion=" + player.hasEffect(MalumMobEffects.REJECTED)
                        + ", progression=" + player.getData(MalumAttachmentTypes.PROGRESSION_DATA).hasBeenRejected);
        check(helper, player.getPersistentData().contains(WeepingWellTravel.EMERGENCE_UNTIL),
                "The emergence fall has explicit, temporary protection");
        var fall = new LivingFallEvent(player, 16, 1);
        NeoForge.EVENT_BUS.post(fall);
        check(helper, fall.isCanceled(), "The emergence fall must not cause damage");
        var secondFall = new LivingFallEvent(player, 16, 1);
        NeoForge.EVENT_BUS.post(secondFall);
        check(helper, !secondFall.isCanceled(), "The same transit cannot grant permanent fall immunity");
        inventory.setEquippedCurio("delusion", 0, ItemStack.EMPTY);
        player.setPos(Vec3.atBottomCenterOf(link.realm().core().pos()));
        check(helper, WeepingWellTravel.tryTraverse(player) && BlightedRealm.is(player.serverLevel()),
                "A transit cooldown must prevent immediately returning");
        player.getPersistentData().remove("maledict:well_cooldown");
        WeepingWellTravel.clearContact(player);
        WeepingWellRejectionHandler.launchPlayer(player);
        check(helper, player.serverLevel() == helper.getLevel(), "The paired return must work after removing the equipment");
        check(helper, player.position().distanceTo(Vec3.atCenterOf(core)) < 12,
                "Return must emerge at the paired source, rather than the dimension spawn");
        player.discard();
        helper.getLevel().setBlockAndUpdate(core, Blocks.AIR.defaultBlockState());
        var realm = helper.getLevel().getServer().getLevel(BlightedRealm.LEVEL);
        FakePlayer stranded = player(realm);
        stranded.setPos(Vec3.atBottomCenterOf(link.realm().core().pos()));
        WeepingWellRejectionHandler.launchPlayer(stranded);
        var repaired = links.find(link.realm().core());
        check(helper, repaired != null && !repaired.overworld().core().equals(link.overworld().core())
                        && links.find(link.overworld().core()) == null,
                "Returning through X must replace destroyed A with a newly paired A' rather than using spawn");
        check(helper, stranded.serverLevel() == helper.getLevel()
                        && helper.getLevel().getBlockState(repaired.overworld().core().pos()).is(MalumBlocks.VOID_CONDUIT.get())
                        && stranded.position().distanceTo(Vec3.atCenterOf(repaired.overworld().core().pos())) < 12,
                "An unequipped returner must emerge from the actual rebuilt overworld well");
        BlockPos repairedCore = repaired.overworld().core().pos();
        double dx = (double) repairedCore.getX() - core.getX();
        double dz = (double) repairedCore.getZ() - core.getZ();
        check(helper, dx * dx + dz * dz < 100 * 100,
                "The rebuilt source must stay near its former X/Z; Y is selected from safe terrain: " + core + " -> " + repairedCore);
        stranded.discard();
        helper.succeed();
    }

    private static FakePlayer player(ServerLevel level) {
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "BlightTest"));
        // Real dimension transfer queries negotiated payload channels. FakePlayer has no channel.
        player.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(level.getServer(),
                player.connection.getConnection(), player,
                net.minecraft.server.network.CommonListenerCookie.createInitial(player.getGameProfile(), false)) {
            @Override public boolean hasChannel(net.minecraft.resources.ResourceLocation id) { return false; }
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet) {}
            @Override public void send(net.minecraft.network.protocol.Packet<?> packet,
                                       net.minecraft.network.PacketSendListener listener) {}
        };
        return player;
    }

    private static BlockPos makeSource(GameTestHelper helper, FakePlayer player) {
        BlockPos core = helper.absolutePos(new BlockPos(2, 2, 2));
        for (BlockPos ground : BlockPos.betweenClosed(core.offset(-4, -1, -4), core.offset(4, -1, 4))) {
            helper.getLevel().setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState());
        }
        helper.getLevel().setBlockAndUpdate(core, MalumBlocks.VOID_CONDUIT.get().defaultBlockState());
        player.setPos(Vec3.atBottomCenterOf(core));
        return core;
    }

    private static WeepingWellLinks.Endpoint endpoint(net.minecraft.resources.ResourceKey<Level> dimension, int x, int y, int z) {
        return new WeepingWellLinks.Endpoint(dimension, new BlockPos(x, y, z), new Vec3(x + 3.5D, y + 2, z + 0.5D));
    }

    private static void check(GameTestHelper helper, boolean result, String message) {
        helper.assertTrue(result, message);
    }
}
