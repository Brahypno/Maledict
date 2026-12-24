package org.brahypno.maledict.common.entity.wither;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.common.block.ether.EtherBlockEntity;
import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.brahypno.changelib.DamageHelper.DamageStage;
import org.brahypno.changelib.HealthHelper.CombatProtection;
import org.brahypno.changelib.protection.ai.AiProtection;
import org.brahypno.maledict.common.entity.wither.*;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.common.realm.reliquary.InvertedReliquaryPiece;
import org.brahypno.maledict.common.realm.reliquary.ReliquaryEvents;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.changelib.HealthHelper.HealthLedgerProbe;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

@GameTestHolder("maledict")
@PrefixGameTestTemplate(false)
public final class WeepingWitherEncounterTest {
    @GameTest(template = "test_empty", batch = "weeping_reliquary", timeoutTicks = 150)
    public static void generatedEncounterReformsWithoutStaleDeathAnimation(GameTestHelper helper) {
        verifyUmbralGlass(helper);
        verifyPlayerSummoning(helper);
        var realm = helper.getLevel().getServer().getLevel(BlightedRealm.LEVEL);
        BlockPos origin = new BlockPos(4096, 180, 4096);
        for (int x = 255; x <= 258; x++)
            for (int z = 255; z <= 258; z++)
                realm.setChunkForced(x, z, true);
        for (BlockPos pos : BlockPos.betweenClosed(origin, origin.offset(34, 19, 34))) {
            realm.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
        }
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-3, 4, 13), origin.offset(2, 10, 21))) {
            realm.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        }
        for (String variant : new String[]{"intact", "fractured", "sunken"}) {
            var template = realm.getStructureManager().get(InvertedReliquaryPiece.templateId(variant)).orElseThrow();
            helper.assertTrue(template.getSize().equals(new Vec3i(35, 20, 35)), "All three generated templates load");
        }
        var template = realm.getStructureManager().get(InvertedReliquaryPiece.templateId("fractured")).orElseThrow();
        helper.assertTrue(template.placeInWorld(realm, origin, origin,
                                                InvertedReliquaryPiece.settings(Rotation.CLOCKWISE_90), realm.random, 2),
                          "The rotated template places inside solid terrain");
        BlockPos core = origin.offset(17, 4, 17);
        helper.assertTrue(realm.getBlockState(core).is(MaledictBlocks.RELIQUARY_ALTAR.get())
                          && realm.getBlockState(core.above(9)).is(Blocks.CRYING_OBSIDIAN),
                          "The hanging seal is centered above the altar");
        var spawn = MaledictEntities.WEEPING_WITHER.get().create(realm);
        spawn.setPos(Vec3.atBottomCenterOf(core.above(2)));
        helper.assertTrue(realm.noCollision(spawn), "The real boss hitbox fits under the coffin");
        helper.assertTrue(realm.getBlockState(origin.offset(0, 6, 17)).isAir()
                          && realm.getBlockState(origin.offset(-1, 6, 17)).isAir(), "The cave connects through the broken wall");
        BlockPos brazier = origin.offset(30, 4, 12);
        var brazierState = realm.getBlockState(brazier);
        helper.assertTrue(brazierState.is(BlockRegistry.TAINTED_ETHER_BRAZIER.get())
                          && brazierState.canSurvive(realm, brazier)
                          && realm.getBlockEntity(brazier) instanceof EtherBlockEntity ether
                          && ether.firstColor != null && (ether.firstColor.getRGB() & 0xFFFFFF) == 0xA581CC,
                          "The floor brazier is supported and loads its flame color from the template");
        // Clockwise rotation around the center sends (x, z) to (34 - z, x).
        helper.assertTrue(realm.getBlockState(origin.offset(27, 16, 2)).isAir()
                          && realm.getBlockState(origin.offset(27, 19, 4)).isAir()
                          && !realm.getBlockState(origin.offset(17, 18, 31)).isAir(),
                          "The northwest collapse cuts the vault while the opposite wall meets it");
        helper.assertTrue(realm.getBlockState(origin.offset(15, 11, 28)).isAir()
                          && realm.getBlockState(origin.offset(15, 15, 20)).isAir()
                          && realm.getBlockState(origin.offset(15, 16, 19)).is(Blocks.CHISELED_NETHER_BRICKS),
                          "The coffin stays sealed above a clear drop, without steps or a landing");
        for (int x : new int[]{14, 20}) {
            BlockPos pocket = origin.offset(x, 16, 17);
            helper.assertTrue(realm.getBlockState(pocket.above()).isAir()
                              && realm.getBlockState(pocket.above(2)).is(Blocks.BLACKSTONE)
                              && realm.getBlockState(pocket.north(2)).is(Blocks.SMOOTH_BASALT)
                              && realm.getBlockState(pocket.south(2)).is(Blocks.SMOOTH_BASALT),
                              "Each chest pocket has lid clearance and is hidden by the casing");
        }
        realm.setBlock(core.above(2), Blocks.STONE.defaultBlockState(), 2);
        AABB arena = new AABB(origin, origin.offset(35, 20, 35));
        var joins = new AtomicInteger();
        var encounter = new AtomicReference<WeepingWitherEntity>();
        var blastTarget = new AtomicReference<Cow>();
        var outsideTarget = new AtomicReference<Cow>();
        var explosions = new AtomicInteger();
        Consumer<ExplosionEvent.Start> observeExplosion = event -> {
            if (event.getLevel() == realm && event.getExplosion().getDirectSourceEntity() instanceof WeepingWitherEntity wither
                && wither == encounter.get()){
                explosions.incrementAndGet();
                helper.assertTrue(!wither.isReforming() && wither.getHealth() == 80,
                                  "The revival explosion occurs after health and the active state are restored");
                helper.assertTrue(event.getExplosion().interactsWithBlocks()
                                  == realm.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING),
                                  "The revival explosion follows the mob-griefing rule");
            }
        };
        Consumer<EntityJoinLevelEvent> observe = event -> {
            if (event.getLevel() == realm && event.getEntity() instanceof WeepingWitherEntity wither
                && arena.contains(wither.position())){
                wither.setNoAi(true);
                wither.setNoGravity(true);
                encounter.set(wither);
                joins.incrementAndGet();
            }
        };
        var player = new FakePlayer(realm, new GameProfile(UUID.randomUUID(), "ReliquaryTest"));
        player.setPos(Vec3.atCenterOf(core.offset(5, 2, 0)));
        realm.players().add(player);
        MinecraftForge.EVENT_BUS.addListener(observe);
        MinecraftForge.EVENT_BUS.addListener(observeExplosion);
        var altar = MaledictBlocks.RELIQUARY_ALTAR.get();
        // A generated/old saved altar has no onPlace callback. Start from that dormant state.
        realm.getBlockTicks().clearArea(new BoundingBox(core));
        helper.assertTrue(!realm.getBlockTicks().hasScheduledTick(core, altar), "The generated altar starts without a queued tick");
        ReliquaryEvents.armAltarOnChunkLoad(new ChunkEvent.Load(realm.getChunkAt(core), true));
        helper.assertTrue(realm.getBlockTicks().hasScheduledTick(core, altar), "The loaded chunk arms its own altar without fetching other chunks");
        player.setGameMode(GameType.SPECTATOR);
        helper.runAtTickTime(10, () -> {
            helper.assertTrue(joins.get() == 0 && realm.getBlockState(core).is(altar), "Spectators leave the altar untriggered");
            player.setGameMode(GameType.CREATIVE);
        });
        helper.runAtTickTime(35, () -> {
            helper.assertTrue(joins.get() == 1 && !realm.getBlockState(core).is(altar),
                              "A creative player triggers one custom entity even when its spawn position contains a solid block");
            realm.setBlock(core.above(2), Blocks.AIR.defaultBlockState(), 2);
            var wither = encounter.get();
            helper.assertTrue(AiProtection.state(wither) != null
                              && CombatProtection.defenseGrade(wither) == DamageStage.D3_STORAGE_WRITE,
                              "The summoned Weeping Wither must bind AI protection and D3 health protection");
            BlockPos combatPos = core.above(24);
            for (BlockPos pos : BlockPos.betweenClosed(combatPos.offset(-8, 0, -8), combatPos.offset(8, 13, 8))) {
                realm.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
            wither.setPos(Vec3.atBottomCenterOf(combatPos));
            // A guaranteed floor for the half-health summon: the reliquary roof may have gaps.
            for (BlockPos pos : BlockPos.betweenClosed(combatPos.offset(-8, -6, -8), combatPos.offset(8, -6, 8))) {
                realm.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
            }
            for (BlockPos pos : BlockPos.betweenClosed(combatPos.offset(-8, -5, -8), combatPos.offset(8, -1, 8))) {
                realm.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
            verifySkullDamageAndLifetime(helper, wither);
            verifyDamageLimit(helper);
            Vec3 blastCenter = new Vec3(wither.getX(), wither.getEyeY(), wither.getZ());
            blastTarget.set(shockTarget(realm, blastCenter.add(10, 0, 0)));
            outsideTarget.set(shockTarget(realm, blastCenter.add(15, 0, 0)));
            // 这一击的目的是「打出致死、被拒绝、进入重铸」，所以要显式补满：
            // 轻打（compensate=false）拿到第一笔真实伤害就收手，停在单次上限上。
            var hit = IncursusBladeItem.dealTieredDamage(bladeAt(7), wither, wither.damageSources().generic(), 500, true);
            helper.assertTrue(hit.instantEffective(),
                              "The final blade can settle a lethal hit through the wither's D3 pool: " + hit.debugText());
        });
        helper.runAtTickTime(37, () -> {
            var wither = encounter.get();
            helper.assertTrue(wither.isReforming() && wither.getHealth() == 1 && wither.deathTime == 0
                              && wither.getPose() == Pose.STANDING && wither.isPowered(),
                              "Refused death remains alive and upright with the half-health shield active"
                              + ": reforming=" + wither.isReforming() + ", health=" + wither.getHealth()
                              + ", deathTime=" + wither.deathTime + ", pose=" + wither.getPose()
                              + ", powered=" + wither.isPowered() + ", removed=" + wither.isRemoved()
                              + ", alive=" + wither.isAlive());
            IncursusBladeItem.dealTieredDamage(bladeAt(11), wither, wither.damageSources().generic(), 500);
            wither.setHealth(0);
            wither.deathTime = 12;
            wither.setPose(Pose.DYING);
            wither.handleEntityEvent((byte) 3);
            helper.assertTrue(wither.getHealth() == 1 && wither.deathTime == 0 && wither.getPose() == Pose.STANDING,
                              "A death-animation event during reformation is cleared rather than entering vanilla death");
        });
        helper.runAtTickTime(40, () -> {
            var wither = encounter.get();
            CompoundTag saved = wither.saveWithoutId(new CompoundTag());
            saved.putShort("DeathTime", (short) 19);
            wither.setPose(Pose.DYING);
            wither.readAdditionalSaveData(saved);
            wither.setRemoved(RemovalReason.KILLED);
            wither.discard();
            helper.assertTrue(!wither.isRemoved() && realm.getEntity(wither.getUUID()) == wither
                    && wither.getHealth() == 1, "Reformation never authorizes forced removal");
            helper.assertTrue(wither.isReforming() && wither.deathTime == 0 && wither.getPose() == Pose.STANDING,
                              "A saved reformation clears stale DeathTime and pose while retaining its remaining duration");
            // Simulate a zero-health animation state arriving before the next normal entity tick.
            wither.setHealth(0);
            wither.deathTime = 19;
            wither.setPose(Pose.DYING);
        });
        helper.runAtTickTime(45, () -> {
            var wither = encounter.get();
            helper.assertTrue(!wither.isRemoved() && wither.getHealth() == 1 && wither.deathTime == 0
                              && wither.getPose() == Pose.STANDING && wither.isPowered() && explosions.get() == 0,
                              "Reformation retains its shield and does not explode before it finishes");
        });
        helper.runAtTickTime(65, () -> {
            helper.assertTrue(joins.get() == 1 && !realm.getBlockState(core).is(altar), "Persisted scheduled ticks cannot trigger the spent altar again");
        });
        helper.runAtTickTime(105, () -> {
            var wither = encounter.get();
            helper.assertTrue(!wither.isReforming() && wither.isAlive() && wither.getHealth() == 80
                              && wither.deathTime == 0 && wither.getPose() == Pose.STANDING,
                              "Reformation ends with restored health and no lingering death animation");
            helper.assertTrue(explosions.get() == 1 && blastTarget.get().getHealth() < blastTarget.get().getMaxHealth(),
                              "Reformation triggers one real strength-seven explosion reaching beyond the old six-block shock");
            helper.assertTrue(outsideTarget.get().getHealth() == outsideTarget.get().getMaxHealth(),
                              "The revival explosion does not reach beyond its fourteen-block damage radius");
            CompoundTag saved = wither.saveWithoutId(new CompoundTag());
            saved.putShort("DeathTime", (short) 12);
            wither.readAdditionalSaveData(saved);
            helper.assertTrue(wither.deathTime == 0, "Old positive-health saves also lose stale death animation time");
        });
        helper.runAtTickTime(108, () -> {
            var wither = encounter.get();
            var summoned = realm.getEntitiesOfClass(WeepingWitherSkeletonEntity.class,
                                                    wither.getBoundingBox().inflate(32.0D), skeleton -> skeleton.isOwnedBy(wither));
            helper.assertTrue(summoned.size() == 3,
                              "The first half-health drop summons exactly three owned skeletons: " + summoned.size());
            for (var skeleton : summoned) {
                helper.assertTrue(skeleton.getMaxHealth() == 26.0F
                                  && skeleton.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() == 5.0D
                                  && skeleton.getAttributeValue(Attributes.ARMOR) == 2.0D
                                  && Math.abs(skeleton.getAttributeValue(Attributes.MOVEMENT_SPEED) - 0.27D) < 1.0E-6D
                                  && skeleton.getMainHandItem().is(Items.STONE_SWORD)
                                  && skeleton.remainingLifetime() == 0,
                                  "Half-health skeletons keep the confirmed stats, stone sword, wither attack and no expiry: hp="
                                  + skeleton.getMaxHealth() + ", attackBase="
                                  + skeleton.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() + ", attack="
                                  + skeleton.getAttributeValue(Attributes.ATTACK_DAMAGE) + ", armor="
                                  + skeleton.getAttributeValue(Attributes.ARMOR) + ", speed="
                                  + skeleton.getAttributeValue(Attributes.MOVEMENT_SPEED) + ", weapon="
                                  + skeleton.getMainHandItem() + ", lifetime=" + skeleton.remainingLifetime());
            }
            // 重铸结束、池回到 80：这一记要的是「真正致死」，所以同样显式补满。
            IncursusBladeItem.dealTieredDamage(bladeAt(7), wither, wither.damageSources().generic(), 100, true);
        });
        helper.runAtTickTime(110, () -> {
            var wither = encounter.get();
            helper.assertTrue(wither.isDeadOrDying() && !wither.isReforming() && wither.getPose() == Pose.DYING,
                              "The next lethal hit still enters real death");
            var drops = realm.getEntitiesOfClass(ItemEntity.class, wither.getBoundingBox().inflate(3));
            helper.assertTrue(drops.stream().filter(drop -> drop.getItem().is(MaledictItems.BLIGHTED_STAR.get()))
                                   .mapToInt(drop -> drop.getItem().getCount()).sum() == 1
                              && drops.stream().noneMatch(drop -> drop.getItem().is(Items.NETHER_STAR)),
                              "A real death drops exactly one Blighted Star and no vanilla Nether Star");
            helper.assertTrue(realm.getEntitiesOfClass(WeepingWitherSkeletonEntity.class,
                                                       wither.getBoundingBox().inflate(64.0D), skeleton -> skeleton.isOwnedBy(wither)).isEmpty(),
                              "The boss's final death cleans up its summoned skeletons");
            drops.forEach(ItemEntity::discard);
        });
        helper.runAtTickTime(120, () -> {
            try {
                helper.assertTrue(explosions.get() == 1, "Saving and the final death do not replay the revival explosion");
                encounter.get().discard();
                // The removed entity alone cannot show whether its world record survived.
                helper.assertTrue(!HealthLedgerProbe.hasStoredRecord(HealthLedgerProbe.ledger(realm),
                        MaledictEntities.WEEPING_WITHER.getId(), encounter.get().getUUID()),
                        "Final wither removal deletes the ledger record");
                blastTarget.get().discard();
                outsideTarget.get().discard();
                helper.succeed();
            }
            finally {
                realm.players().remove(player);
                MinecraftForge.EVENT_BUS.unregister(observe);
                MinecraftForge.EVENT_BUS.unregister(observeExplosion);
                for (int x = 255; x <= 258; x++)
                    for (int z = 255; z <= 258; z++)
                        realm.setChunkForced(x, z, false);
            }
        });
    }

    private static void verifyPlayerSummoning(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos base = helper.absolutePos(new BlockPos(4, 7, 4));
        var skull = MaledictBlocks.BLIGHTED_WITHER_SKULL.get().defaultBlockState();
        helper.assertTrue(!skull.canOcclude() && skull.getOcclusionShape(level, base).isEmpty()
                          && skull.getLightBlock(level, base) == 0,
                          "The recessed skull faces neither occlude nor block their own lighting, like vanilla skulls");
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "WitherSummoner"));
        verifySkullRotations(helper, player, base);
        for (Direction across : new Direction[]{Direction.EAST, Direction.SOUTH}) {
            for (int[] order : new int[][]{{-1, 0, 1}, {-1, 1, 0}, {0, -1, 1}, {0, 1, -1}, {1, -1, 0}, {1, 0, -1}}) {
                clearSummoningArea(level, base);
                placeSummoningStones(level, base, across);
                for (int index = 0; index < 3; index++) {
                    BlockPos support = base.above().relative(across, order[index]);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MaledictItems.BLIGHTED_WITHER_SKULL.get()));
                    player.setYRot((index * 3 + 1) * 22.5F);
                    var hit = new BlockHitResult(Vec3.atCenterOf(support).add(0, 0.5D, 0), Direction.UP, support, false);
                    MaledictItems.BLIGHTED_WITHER_SKULL.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
                    var spawned = level.getEntitiesOfClass(WeepingWitherEntity.class, new AABB(base).inflate(3));
                    helper.assertTrue(spawned.size() == (index == 2 ? 1 : 0),
                                      "Only the final placed skull summons one custom Wither, in either axis and any skull order");
                    if (index == 2){
                        helper.assertTrue(spawned.get(0).getInvulnerableTicks() == 220,
                                          "Player summoning starts the vanilla Wither charge-up");
                        helper.assertTrue(level.getBlockState(base).isAir(), "Summoning consumes the stem");
                        for (int offset = -1; offset <= 1; offset++) {
                            helper.assertTrue(level.getBlockState(base.above().relative(across, offset)).isAir()
                                              && level.getBlockState(base.above(2).relative(across, offset)).isAir(),
                                              "Summoning consumes all three crossbar stones and all three skulls");
                        }
                        releaseFixture(spawned.get(0));
                    }
                }
            }
            for (int invalid = 0; invalid < 4; invalid++) {
                clearSummoningArea(level, base);
                placeSummoningStones(level, base, across);
                for (int offset = -1; offset <= 1; offset++) {
                    level.setBlock(base.above(2).relative(across, offset),
                                   MaledictBlocks.BLIGHTED_WITHER_SKULL.get().defaultBlockState(), 2);
                }
                if (invalid == 0){ // Swapping center and stem must not produce a valid recipe.
                    level.setBlock(base.above(), MaledictBlocks.CRYING_TWISTED_ROCK.get().defaultBlockState(), 2);
                    level.setBlock(base, MaledictBlocks.CRYING_TAINTED_ROCK.get().defaultBlockState(), 2);
                }else if (invalid == 1){
                    level.setBlock(base.above(2), Blocks.WITHER_SKELETON_SKULL.defaultBlockState(), 2);
                }else if (invalid == 2){
                    level.setBlock(base.above().relative(across), Blocks.SOUL_SAND.defaultBlockState(), 2);
                }else {
                    level.setBlock(base.relative(across), Blocks.STONE.defaultBlockState(), 2);
                }
                WeepingWitherSummoning.trySpawn(level, base.above(2));
                helper.assertTrue(level.getEntitiesOfClass(WeepingWitherEntity.class, new AABB(base).inflate(3)).isEmpty()
                                  && !level.getBlockState(base).isAir()
                                  && level.getBlockState(base.above(2).relative(across)).is(MaledictBlocks.BLIGHTED_WITHER_SKULL.get()),
                                  "Wrong stones, vanilla skulls and blocked bottom corners neither summon nor consume materials");
            }
        }
        clearSummoningArea(level, base);
    }

    private static void placeSummoningStones(ServerLevel level, BlockPos base, Direction across) {
        level.setBlock(base, MaledictBlocks.CRYING_TWISTED_ROCK.get().defaultBlockState(), 2);
        level.setBlock(base.above(), MaledictBlocks.CRYING_TAINTED_ROCK.get().defaultBlockState(), 2);
        level.setBlock(base.above().relative(across), MaledictBlocks.CRYING_TWISTED_ROCK.get().defaultBlockState(), 2);
        level.setBlock(base.above().relative(across.getOpposite()), MaledictBlocks.CRYING_TWISTED_ROCK.get().defaultBlockState(), 2);
    }

    private static void verifyUmbralGlass(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos wall = helper.absolutePos(BlockPos.ZERO).atY(level.getMaxBuildHeight() - 12);
        var previous = level.getBlockState(wall);
        var observer = EntityType.ZOMBIE.create(level);
        var target = EntityType.VILLAGER.create(level);
        observer.setPos(wall.getX() - 0.5, wall.getY() + 0.5 - observer.getEyeHeight(), wall.getZ() + 0.5);
        target.setPos(wall.getX() + 1.5, wall.getY() + 0.5 - target.getEyeHeight(), wall.getZ() + 0.5);
        try {
            level.setBlockAndUpdate(wall, Blocks.AIR.defaultBlockState());
            helper.assertTrue(observer.hasLineOfSight(target), "Open sight line from " + observer.getEyePosition() + " to " + target.getEyePosition());
            var glass = MaledictBlocks.UMBRAL_SPIRITED_GLASS.get().defaultBlockState();
            helper.assertTrue(glass.getBlock().getExplosionResistance() == 6.0F, "Umbral glass has stone blast resistance");
            level.setBlockAndUpdate(wall, glass);
            helper.assertTrue(!observer.hasLineOfSight(target), "Umbral glass interrupts an existing sight line");
            var wither = EntityType.WITHER.create(level);
            helper.assertTrue(!glass.canEntityDestroy(level, wall, wither),
                              "The Wither cannot break umbral glass at close range");
            var skull = EntityType.WITHER_SKULL.create(level);
            for (int attack = 0; attack < 3; attack++) {
                skull.setDangerous(attack == 2);
                var source = attack == 0 ? wither : skull;
                float radius = attack == 0 ? 7.0F : 1.0F;
                for (var material : new net.minecraft.world.level.block.state.BlockState[]{Blocks.GLASS.defaultBlockState(), glass}) {
                    level.setBlockAndUpdate(wall, material);
                    level.explode(source, wall.getX() + 0.5, wall.getY() + 0.5, wall.getZ() + 0.5,
                                  radius, false, net.minecraft.world.level.Level.ExplosionInteraction.MOB);
                    helper.assertTrue(level.getBlockState(wall).isAir() == material.is(Blocks.GLASS),
                                      "Only ordinary glass should break for Wither explosion variant " + attack);
                }
            }
        } finally {
            level.setBlockAndUpdate(wall, previous);
        }
    }
    private static void verifySkullRotations(GameTestHelper helper, FakePlayer player, BlockPos support) {
        var level = helper.getLevel();
        var rotation = BlightedWitherSkullBlock.ROTATION;
        clearSummoningArea(level, support);
        level.setBlock(support, Blocks.STONE.defaultBlockState(), 2);
        for (int segment = 0; segment < 16; segment++) {
            for (float adjustment : new float[]{-11.0F, 0.0F, 11.0F}) {
                level.setBlock(support.above(), Blocks.AIR.defaultBlockState(), 2);
                player.setYRot(segment * 22.5F + adjustment);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MaledictItems.BLIGHTED_WITHER_SKULL.get()));
                var hit = new BlockHitResult(Vec3.atCenterOf(support).add(0, 0.5D, 0), Direction.UP, support, false);
                var use = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
                var expected = Blocks.WITHER_SKELETON_SKULL.getStateForPlacement(new BlockPlaceContext(use));
                MaledictItems.BLIGHTED_WITHER_SKULL.get().useOn(use);
                var actual = level.getBlockState(support.above());
                helper.assertTrue(actual.is(MaledictBlocks.BLIGHTED_WITHER_SKULL.get())
                                  && actual.getValue(rotation).equals(expected.getValue(SkullBlock.ROTATION)),
                                  "All 16 placed angles, including near their rounding boundaries, match vanilla skulls");
                for (Rotation turn : Rotation.values()) {
                    helper.assertTrue(actual.rotate(turn).getValue(rotation).equals(expected.rotate(turn).getValue(SkullBlock.ROTATION)),
                                      "Structure rotation matches the vanilla skull's 16-segment rotation");
                }
                for (Mirror mirror : Mirror.values()) {
                    helper.assertTrue(actual.mirror(mirror).getValue(rotation).equals(expected.mirror(mirror).getValue(SkullBlock.ROTATION)),
                                      "Structure mirroring matches vanilla skulls at diagonal angles");
                }
            }
        }
        clearSummoningArea(level, support);
    }

    private static void clearSummoningArea(ServerLevel level, BlockPos base) {
        for (BlockPos pos : BlockPos.betweenClosed(base.offset(-2, 0, -2), base.offset(2, 3, 2))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static Cow shockTarget(ServerLevel level, Vec3 pos) {
        Cow target = EntityType.COW.create(level);
        target.setNoAi(true);
        target.setNoGravity(true);
        target.setPos(pos);
        level.addFreshEntity(target);
        return target;
    }

    private static void releaseFixture(WeepingWitherEntity target) {
        // Live owners reject discard. Unload the fixture before deleting its test-only record.
        target.remove(RemovalReason.UNLOADED_TO_CHUNK);
        HealthLedgerProbe.forget(HealthLedgerProbe.ledger((ServerLevel) target.level()),
                MaledictEntities.WEEPING_WITHER.getId(), target.getUUID());
    }

    private static WeepingWitherEntity damageTarget(GameTestHelper helper) {
        var target = MaledictEntities.WEEPING_WITHER.get().create(helper.getLevel());
        target.setNoAi(true);
        target.setNoGravity(true);
        target.getAttribute(Attributes.ARMOR).setBaseValue(0);
        target.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(1, 10, 1))));
        helper.getLevel().addFreshEntity(target);
        return target;
    }

    private static ServerBossEvent encounterBar(WeepingWitherEntity wither) {
        try {
            var field = WeepingWitherEntity.class.getDeclaredField("encounterBar");
            field.setAccessible(true);
            return (ServerBossEvent) field.get(wither);
        }
        catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("cannot reach the wither encounter bar", failure);
        }
    }

    private static void verifyDamageLimit(GameTestHelper helper) {
        float maxHealth = WeepingWitherDifficulty.maxHealth(helper.getLevel().getDifficulty());
        float cap = maxHealth * 0.05F;
        for (float[] hits : new float[][]{{80, 60}, {60, 80}, {5, 12, 8}, {12, 5, 8}}) {
            var target = damageTarget(helper);
            try {
                helper.assertTrue(target.getMaxHealth() == maxHealth && target.getHealth() == maxHealth,
                                  "A fresh pool follows the difficulty ladder at full health");
                float expected = 0;
                for (float hit : hits) {
                    target.hurt(target.damageSources().generic(), hit);
                    expected = Math.max(expected, Math.min(hit, cap));
                    helper.assertTrue(target.getHealth() == maxHealth - expected,
                                      "Same-tick hits debit only the largest capped loss in either order");
                }
            }
            finally {
                releaseFixture(target);
            }
        }
        var scaled = damageTarget(helper);
        try {
            scaled.getAttribute(Attributes.MAX_HEALTH).setBaseValue(800);
            float before = scaled.getHealth();
            scaled.hurt(scaled.damageSources().generic(), 80);
            helper.assertTrue(scaled.getHealth() == before - 40, "The five-percent cap uses live maximum health");
            // 属性只喂 5% 单击上限：账本里的真实上限与已提交血量都不跟着动。
            helper.assertTrue(scaled.getMaxHealth() == 800 && scaled.getVitalityMaximum() == maxHealth,
                              "The attribute must only feed the per-hit cap, not the captured pool: attribute="
                              + scaled.getMaxHealth() + ", pool=" + scaled.getVitalityMaximum());
        }
        finally {
            releaseFixture(scaled);
        }
        for (int level : new int[]{0, 7, 11}) {
            var target = damageTarget(helper);
            try {
                IncursusBladeItem.dealTieredDamage(bladeAt(level), target,
                                                   target.damageSources().generic(), 80, true);
                helper.assertTrue(target.getHealth() == (level == 0 ? maxHealth - cap : maxHealth - 80.0F),
                                  "Light with compensation stays capped; the final tier may penetrate D3");
                // 这里曾断言 final 的 effectiveStage 是 D4 —— 那是已删除的「自有血池内部等级」
                // （through(D5) 走 StagedDamagePipeline，停在 D4）留下的读数。final 现在走
                // finalDamageMethod，ChangeLib 的 final 管线不记录 attempted/effective 等级
                // （实测都是 null、dealt 仍是 80），所以这里只钉伤害本身。
                target.setHealth(0);
                target.die(target.damageSources().genericKill());
                helper.assertTrue(target.isAlive() && !target.isReforming(),
                                  "An external setter or direct death call cannot turn a positive pool into a kill");
            }
            finally {
                releaseFixture(target);
            }
        }
        var nested = damageTarget(helper);
        Consumer<LivingHurtEvent> extraChannel = event -> {
            if (event.getEntity() == nested && event.getSource().getMsgId().equals("generic")){
                nested.hurt(nested.damageSources().magic(), 12);
            }
        };
        Consumer<LivingDamageEvent> amplify = event -> {
            if (event.getEntity() == nested && event.getSource().getMsgId().equals("generic"))
                event.setAmount(100);
        };
        MinecraftForge.EVENT_BUS.addListener(extraChannel);
        MinecraftForge.EVENT_BUS.addListener(amplify);
        try {
            nested.hurt(nested.damageSources().generic(), 5);
            helper.assertTrue(nested.getHealth() == maxHealth - cap,
                              "Nested channels and post-mitigation event multipliers share the same final cap");
        }
        finally {
            MinecraftForge.EVENT_BUS.unregister(extraChannel);
            MinecraftForge.EVENT_BUS.unregister(amplify);
            releaseFixture(nested);
        }
        var cooldown = damageTarget(helper);
        cooldown.hurt(cooldown.damageSources().generic(), 80);
        cooldown.hurt(cooldown.damageSources().generic(), 5);
        cooldown.hurt(cooldown.damageSources().wither(), 80);
        helper.runAfterDelay(1, () -> {
            cooldown.hurt(cooldown.damageSources().generic(), 80);
            helper.assertTrue(cooldown.getHealth() == maxHealth - cap, "A later tick retains vanilla hurt immunity");
            var bar = encounterBar(cooldown);
            helper.assertTrue(Math.abs(bar.getProgress() - cooldown.getHealth() / cooldown.getVitalityMaximum()) < 1.0E-4F,
                              "The wither bar must draw the committed ratio: progress=" + bar.getProgress()
                              + ", health=" + cooldown.getHealth() + ", pool=" + cooldown.getVitalityMaximum());
        });
        helper.runAfterDelay(21, () -> {
            try {
                cooldown.hurt(cooldown.damageSources().generic(), 80);
                helper.assertTrue(cooldown.getHealth() == maxHealth - 2.0F * cap, "The next accepted tick gets a fresh damage budget");
            }
            finally {
                releaseFixture(cooldown);
            }
        });
    }

    private static ItemStack bladeAt(int level) {
        ItemStack stack = new ItemStack(MaledictItems.INCURSUS_BLADE.get());
        IncursusBladeItem.initializeStats(stack);
        CompoundTag stats = stack.getTagElement(IncursusBladeItem.STATS_TAG);
        for (String key : stats.getAllKeys())
            stats.putDouble(key, level);
        return stack;
    }

    private static void verifySkullDamageAndLifetime(GameTestHelper helper, WeepingWitherEntity owner) {
        ServerLevel level = (ServerLevel) owner.level();
        for (boolean alreadyWithered : new boolean[]{false, true}) {
            Cow target = shockTarget(level, owner.position().add(5, 1, 0));
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0D);
            target.setHealth(40.0F);
            if (alreadyWithered)
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 200));
            WeepingWitherSkull skull = MaledictEntities.WEEPING_WITHER_SKULL.get().create(level);
            skull.setOwner(owner);
            skull.onHitEntity(new EntityHitResult(target));
            float expected = alreadyWithered ? 12.0F + target.getMaxHealth() * 0.01F : 12.0F;
            helper.assertTrue(Math.abs(target.getHealth() - (target.getMaxHealth() - expected)) < 1.0E-3F,
                              "The withered rider is one percent of the victim's own health cap");
            target.discard();
        }
        for (boolean charged : new boolean[]{false, true}) {
            WeepingWitherSkull skull = MaledictEntities.WEEPING_WITHER_SKULL.get().create(level);
            skull.setOwner(owner);
            skull.setDangerous(charged);
            skull.setPos(owner.position().add(charged ? -4 : 4, 10, 0));
            for (int tick = 0; tick < 100; tick++)
                skull.tick();
            CompoundTag saved = skull.saveWithoutId(new CompoundTag());
            skull.discard();
            WeepingWitherSkull loaded = MaledictEntities.WEEPING_WITHER_SKULL.get().create(level);
            loaded.load(saved);
            loaded.setDangerous(charged);
            for (int tick = 0; tick < 499; tick++)
                loaded.tick();
            helper.assertTrue(!loaded.isRemoved(), "Normal and charged skulls survive 599 ticks including before reload");
            BlockPos obstacle = loaded.blockPosition();
            level.setBlock(obstacle, Blocks.GLASS.defaultBlockState(), 2);
            loaded.tick();
            helper.assertTrue(loaded.isRemoved() && level.getBlockState(obstacle).is(Blocks.GLASS),
                              "At tick 600 the skull expires before collision, without a terrain explosion");
            level.setBlock(obstacle, Blocks.AIR.defaultBlockState(), 2);
        }
    }
}
