package org.brahypno.maledict.preview;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.brahypno.maledict.common.realm.court.SunkenCourtPiece;
import org.brahypno.maledict.common.realm.court.SunkenCourtStructure;
import org.brahypno.maledict.common.realm.court.CourtSpawns;
import org.brahypno.maledict.common.realm.court.CourtCache;
import org.brahypno.maledict.registry.MaledictEntities;
import org.brahypno.maledict.registry.MaledictItems;

import java.io.File;

@Mod.EventBusSubscriber(modid = "maledict", value = Dist.CLIENT)
public class CrownStudy {
    private final ServerLevel level;
    private final BlockPos origin;

    CrownStudy(ServerLevel level) {
        this.level = level;
        var court = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(SunkenCourtStructure.KEY);
        long startTime = System.nanoTime();
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(court),
                new BlockPos(0, 80, 0), 100, false);
        if (found == null) throw new IllegalStateException("No natural sunken court located");
        System.out.println("Court locate ms " + (System.nanoTime()-startTime)/1_000_000);
        var pos = found.getFirst();
        var chunk = level.getChunkAt(pos);
        var start = chunk.getStartForStructure(court.value());
        origin = ((SunkenCourtPiece) start.getPieces().get(0)).floor();
        System.out.println("Natural court origin " + origin + " biome " + level.getBiome(origin).unwrapKey());
    }

    void report() {
        var guards = level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(origin).inflate(60),
                mob -> mob.getPersistentData().contains("maledict:home_court"));
        System.out.println("Court guards " + guards.size());
        for (Mob mob : guards) System.out.println("Court member " + mob + " AI " + !mob.isNoAi());
        probe(MaledictEntities.HOLLOW_CROWNED.get(), origin);
        probe(MaledictEntities.KEEPER.get(), origin.offset(0,2,-20));
        probe(MaledictEntities.PRIEST.get(), origin.offset(6,0,-6));
        probe(MaledictEntities.REMNANT.get(), origin.offset(7,0,4));
        for (var cache : CourtCache.values()) {
            var pos = cache.position(origin);
            System.out.println("Court cache " + pos + " " + level.getBlockState(pos) + " clearance " + level.isEmptyBlock(pos.above()));
        }
    }

    // Open copies so a tour can still visit all three unopened chests. The last shot is a rare-roll fixture.
    private void showLoot(ServerPlayer player, int shot) {
        var cache = CourtCache.values()[Math.min(shot, 2)];
        var pos = cache.position(origin);
        var source = (ChestBlockEntity) level.getBlockEntity(pos);
        var tag = source.saveWithoutMetadata();
        System.out.println("Court loot " + cache + " " + tag);
        var contents = new SimpleContainer(27);
        for (int seed = 1; seed <= 4096; seed++) {
            var copy = new ChestBlockEntity(pos, source.getBlockState());
            copy.setLevel(level);
            copy.load(tag.copy());
            if (shot == 3) copy.setLootTable(cache.loot, seed);
            copy.unpackLootTable(player);
            if (shot == 3 && (copy.countItem(MaledictItems.OWNERLESS_CIRCLET.get()) == 0
                    || copy.countItem(MaledictItems.GLOAM_ANTIMONY_PICKAXE.get())
                    + copy.countItem(MaledictItems.GLOAM_ANTIMONY_AXE.get())
                    + copy.countItem(MaledictItems.GLOAM_ANTIMONY_SHOVEL.get())
                    + copy.countItem(MaledictItems.GLOAM_ANTIMONY_HOE.get()) == 0
                    || copy.countItem(MaledictItems.GLOAM_ANTIMONY_HELMET.get())
                    + copy.countItem(MaledictItems.GLOAM_ANTIMONY_CHESTPLATE.get())
                    + copy.countItem(MaledictItems.GLOAM_ANTIMONY_LEGGINGS.get())
                    + copy.countItem(MaledictItems.GLOAM_ANTIMONY_BOOTS.get()) == 0)) continue;
            for (int slot=0; slot<27; slot++) contents.setItem(slot, copy.getItem(slot).copy());
            System.out.println("Court loot sample " + shot + " roll " + seed + " " + contents);
            break;
        }
        String title = new String[]{"沉冕庭 · 内殿供台", "沉冕庭 · 西廊暗箱", "沉冕庭 · 顶部秘藏", "顶部秘藏 · 稀有掉落示例"}[shot];
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) ->
                ChestMenu.threeRows(id, inventory, contents), Component.literal(title)));
    }

    private void probe(EntityType<? extends Monster> type, BlockPos pos) {
        var random = RandomSource.create(99);
        int eligible = 0;
        for (int i=0; i<256; i++) {
            if (Monster.checkMonsterSpawnRules(type, level, MobSpawnType.NATURAL, pos, random)) eligible++;
        }
        System.out.println("Court probe " + type + " vanilla checks " + eligible
                + "/256, slot available " + CourtSpawns.natural(type, level, pos));
    }

    private static final int[][] VIEWS = {
        {0,13,40,180,10}, {-22,32,47,-155,30}, {0,1,15,180,-10},
        {-8,4,18,144,10}, {-29,1,15,165,20}, {0,3,-29,180,7},
        {16,7,-33,180,20}, {12,4,7,-148,12}, {0,6,-12,0,9},
        {0,11,37,180,9}, {-39,24,42,-139,25}, {21,7,-35,95,6}
    };
    private static volatile CrownStudy study;
    private static int frame, index;
    private static boolean started;
    private static boolean creating;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc=Minecraft.getInstance();
        if(!creating && mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen
                && mc.getOverlay()==null && mc.gameDirectory.getAbsolutePath().contains("crown-run")
                && !new File(mc.gameDirectory,"saves/NaturalCourt/level.dat").exists()) {
            creating=true;
            mc.createWorldOpenFlows().createFreshLevel("NaturalCourt",
                    new net.minecraft.world.level.LevelSettings("NaturalCourt",GameType.CREATIVE,false,
                            net.minecraft.world.Difficulty.NORMAL,true,new net.minecraft.world.level.GameRules(),
                            net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
                    new net.minecraft.world.level.levelgen.WorldOptions(237189L,true,false),
                    net.minecraft.world.level.levelgen.presets.WorldPresets::createNormalWorldDimensions);
            return;
        }
        if(event.phase!=TickEvent.Phase.END || mc.player==null || mc.getSingleplayerServer()==null
                || !mc.gameDirectory.getAbsolutePath().contains("crown-run")) return;
        var server=mc.getSingleplayerServer();
        if(!server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .normalize().endsWith("NaturalCourt")) return;
        if(!started) {
            started=true;
            mc.options.hideGui=true;
            server.execute(() -> {
                ServerLevel level=server.getLevel(BlightedRealm.LEVEL);
                var player=server.getPlayerList().getPlayers().get(0);
                player.setGameMode(GameType.SPECTATOR);
                var scene=new CrownStudy(level);

                study=scene;
            });
            return;
        }
        if(study==null) return;
        if(index>=VIEWS.length) {
            int shot=index-VIEWS.length;
            if (shot==4) {
                if (++frame >= 40) mc.stop();
                return;
            }
            if (++frame == 1) {
                mc.options.hideGui=false;
                server.execute(() -> {
                    if (shot == 0) study.report();
                    study.showLoot(server.getPlayerList().getPlayers().get(0), shot);
                });
            }
            if (frame == 55) {
                Screenshot.grab(new File("."),"court-loot-"+shot+".png",mc.getMainRenderTarget(),System.out::println);
                server.execute(() -> server.getPlayerList().getPlayers().get(0).closeContainer());
            }
            if (frame >= 70) { frame=0; index++; }
            return;
        }
        if(mc.screen!=null) return;
        if(frame++==0) {
            int[] v=VIEWS[index];
            server.execute(() -> {
                BlockPos p=study.origin.offset(v[0],v[1],v[2]);
                server.getPlayerList().getPlayers().get(0).teleportTo(study.level,
                        p.getX()+0.5,p.getY(),p.getZ()+0.5,v[3],v[4]);
            });
        }
        if(frame==(index==0 ? 400 : 65)) {
            String name="natural-"+index+".png";
            mc.execute(() -> Screenshot.grab(new File("."),name,mc.getMainRenderTarget(),System.out::println));
            frame=0;
            index++;
        }
    }
}
