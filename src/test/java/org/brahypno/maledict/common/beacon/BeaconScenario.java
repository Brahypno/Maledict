package org.brahypno.maledict.common.beacon;

import com.mojang.authlib.GameProfile;
import com.sammy.malum.registry.common.block.MalumBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.brahypno.maledict.registry.MaledictBlocks;
import java.util.UUID;
import static org.brahypno.maledict.common.beacon.BlightedBeacon.Power.*;

public final class BeaconScenario {
    private static void verifyPowers(GameTestHelper helper, FakePlayer player, BlightedBeacon beacon) {
        var realm = player.serverLevel();
        var effects = new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 100);
        int clock = player.tickCount;
        float health = player.getHealth();
        player.getPersistentData().putInt(BeaconPowers.AFTERGLOW_RATE, 1);
        player.setHealth(8);
        for (int i = 0; i < 60; i++) {
            player.tickCount = i;
            effects.tick(player, () -> {});
        }
        helper.assertTrue(effects.getDuration() == 70 && player.getHealth() == 10,
                "Half-speed regeneration keeps its original fifty-tick pulse");
        player.tickCount = clock;
        player.getPersistentData().remove(BeaconPowers.AFTERGLOW_RATE);
        var stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE);
        player.getRandom().setSeed(42);
        stack.hurtAndBreak(100, realm, player, item -> {});
        helper.assertTrue(stack.getDamageValue() > 25 && stack.getDamageValue() < 75,
                "A deterministic durability roll must retain roughly half the attempted wear");
        var drop = new net.minecraft.world.entity.item.ItemEntity(realm, player.getX(), player.getY(), player.getZ(),
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.APPLE));
        drop.setNoGravity(true);
        for (int i = 0; i < 20; i++) { drop.tickCount = i; drop.tick(); }
        helper.assertTrue(drop.getAge() == 10, "A loaded item under Stay Decay ages once every two ticks");
        drop.discard();
        var original = java.util.List.copyOf(beacon.selected);
        beacon.selected.clear();
        beacon.selected.addAll(java.util.List.of(ENDURANCE, GRIEF, RESONANCE));
        var event = new LivingDamageEvent.Pre(player, new DamageContainer(realm.damageSources().generic(), 10));
        player.setHealth(player.getMaxHealth()/2);
        BeaconPowers.damage(event);
        helper.assertTrue(Math.abs(event.getNewDamage()-6)<0.001 && beacon.capacity==38,
                "Half-health protection settles before the beacon pays two points for resonance");
        var bypass = new LivingDamageEvent.Pre(player, new DamageContainer(realm.damageSources().genericKill(), 10));
        BeaconPowers.damage(bypass);
        helper.assertTrue(bypass.getNewDamage()==10 && beacon.capacity==38, "Bypass damage consumes no capacity");
        beacon.selected.clear(); beacon.selected.addAll(original);
        player.setHealth(health);
    }

    public static void verify(GameTestHelper helper, ServerLevel realm) {
        FakePlayer player = new FakePlayer(realm, new GameProfile(UUID.randomUUID(), "BeaconTest"));
        int chunkX = 1525, chunkZ = 1500;
        BlockPos pos=new BlockPos(chunkX*16+8,realm.getMaxBuildHeight()-4,chunkZ*16+8);
        boolean forced=realm.setChunkForced(chunkX,chunkZ,true);
        realm.getChunk(chunkX,chunkZ);
        var previous=player.position();
        var snapshots=new java.util.HashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
        try {
            for(int depth=1;depth<=4;depth++) for(int x=-depth;x<=depth;x++) for(int z=-depth;z<=depth;z++) {
                BlockPos cell=pos.offset(x,-depth,z);
                snapshots.put(cell,realm.getBlockState(cell));
                var block=x==0 && z==0 ? MalumBlocks.BLOCK_OF_MALIGNANT_LEAD.get()
                        : Math.max(Math.abs(x),Math.abs(z))==depth ? MaledictBlocks.CRYING_TAINTED_ROCK.get()
                        : MalumBlocks.TWISTED_ROCK.get();
                realm.setBlock(cell,block.defaultBlockState(),2);
            }
            snapshots.put(pos,realm.getBlockState(pos));
            var state=MaledictBlocks.BLIGHTED_BEACON.get().defaultBlockState();
            realm.setBlockAndUpdate(pos,state);
            var beacon=(BlightedBeacon)realm.getBlockEntity(pos);
            beacon.onLoad();
            BlightedBeacon.tick(realm,pos,state,beacon);
            if (!org.brahypno.maledict.common.realm.BlightedRealm.is(realm)) {
                helper.assertTrue(beacon.tier==0, "Skylight keeps an open-air overworld pyramid dormant");
                return;
            }
            helper.assertTrue(beacon.tier==4,"An open-air realm pyramid must reach tier four: got "+beacon.tier+", loaded="+realm.isLoaded(pos)+", material="+realm.getBlockState(pos.below()));
            player.setPos(Vec3.atCenterOf(pos.above()));
            var pig=EntityType.PIG.create(realm);
            pig.setPos(player.position());
            realm.addFreshEntity(pig);
            pig.hurt(realm.damageSources().fall(),100);
            helper.assertTrue(beacon.grief==10,"An overkill hit contributes only ten actual pig health");
            pig.discard();
            beacon.collect(70);
            var menu=new BeaconMenu(7,player.getInventory(),beacon);
            for(var power:new BlightedBeacon.Power[]{AFTERGLOW,GRIEF,DECAY}) menu.clickMenuButton(player,power.ordinal());
            menu.clickMenuButton(player,5);
            menu.clickMenuButton(player,6);
            helper.assertTrue(beacon.target==AFTERGLOW && beacon.active(DECAY),"Menu confirms ordered powers and boost target");
            var corner=pos.offset(2,-2,2);
            realm.setBlock(corner,Blocks.AIR.defaultBlockState(),2);
            beacon.refreshTier();
            helper.assertTrue(beacon.tier==1 && beacon.active(AFTERGLOW) && !beacon.active(DECAY),"Broken second layer suspends later choices");
            realm.setBlock(corner,MaledictBlocks.CRYING_TWISTED_ROCK.get().defaultBlockState(),2);
            beacon.refreshTier();
            verifyPowers(helper, player, beacon);
            var copy=new BlightedBeacon(pos,state);
            copy.loadWithComponents(beacon.saveWithoutMetadata(realm.registryAccess()), realm.registryAccess());
            helper.assertTrue(beacon.active(DECAY) && copy.grief==80 && copy.selected.equals(beacon.selected) && copy.target==AFTERGLOW,
                    "Restored tier and saved choices survive interruption");
        } finally {
            player.setPos(previous);
            snapshots.forEach((cell,state) -> realm.setBlock(cell,state,2));
            if (forced) realm.setChunkForced(chunkX,chunkZ,false);
        }
    }
}
