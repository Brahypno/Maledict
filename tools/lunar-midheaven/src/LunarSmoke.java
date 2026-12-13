package org.brahypno.maledict.smoke;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.api.items.magic.ITotem;
import com.Polarice3.Goety.common.entities.ModEntityType;
import com.Polarice3.Goety.common.items.ModItems;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.Polarice3.Goety.utils.SEHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import org.brahypno.maledict.registry.MaledictItems;
import top.theillusivec4.curios.api.CuriosApi;

import java.nio.file.Path;

@EventBusSubscriber(modid = "maledict", value = Dist.CLIENT)
public final class LunarSmoke {
    private static boolean started;
    private static int ticks;
    private static Mob target;
    private static final String FACTOR = "maledict:reflection";
    private static boolean veto;
    private static volatile int passed;

    @SubscribeEvent
    public static void tick(ClientTickEvent event) throws Exception {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof AccessibilityOnboardingScreen) mc.setScreen(new TitleScreen());
        mc.options.pauseOnLostFocus = false;
        mc.options.renderDistance().set(6);
        mc.options.simulationDistance().set(6);
        if (!started && mc.screen instanceof TitleScreen && mc.getOverlay() == null) {
            started = true;
            mc.createWorldOpenFlows().createFreshLevel("Veil " + System.currentTimeMillis(),
                    new LevelSettings("Veil", GameType.CREATIVE, false, Difficulty.NORMAL, true,
                            new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(5402L, false, false),
                    access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions());
            return;
        }
        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null || mc.screen != null || mc.getOverlay() != null) return;
        int t = ++ticks;
        var id = mc.player.getUUID();
        if (t == 1 || t >= 60 && (t - 60) % 45 == 0) {
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(id);
                if (t == 1) stage(player);
                else cast(player, (t - 60) / 45);
            });
        }
        if (t >= 70 && (t - 70) % 45 == 0) {
            try (var pixels = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                pixels.writeToFile(Path.of("veil-" + (t - 70) / 45 + ".png"));
            }
            System.out.println("[Veil] client phase=" + mc.level.getMoonPhase() + " shots="
                    + mc.level.getEntitiesOfClass(Projectile.class, mc.player.getBoundingBox().inflate(25)).size());
        }
        if (t == 590) {
            System.out.println("[Veil] passed=" + passed + "/12");
            mc.stop();
        }
    }

    private static void stage(ServerPlayer player) {
        var level = player.serverLevel();
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
        level.setDayTime(6000);
        for (int x = -10; x <= 10; ++x) {
            for (int z = -4; z <= 24; ++z) {
                level.setBlockAndUpdate(new BlockPos(x, 95, z), Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
        player.teleportTo(level, 0.5, 96, 0.5, 0, 1);
        CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("head").orElseThrow()
                .getStacks().setStackInSlot(0, MaledictItems.LUNAR_MIDHEAVEN.get().getDefaultInstance());
        target = EntityType.RAVAGER.create(level);
        target.moveTo(0.5, 96, 19.5);
        target.setNoAi(true);
        level.addFreshEntity(target);
        for (int i : new int[]{-1, 1}) {
            var mob = ModEntityType.ZOMBIE_SERVANT.get().create(level);
            mob.setTrueOwner(player);
            mob.moveTo(0.5 + i * 3, 96, 7);
            mob.setNoAi(true);
            mob.setTarget(target);
            mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.item.Items.IRON_HELMET.getDefaultInstance());
            level.addFreshEntity(mob);
        }
        player.setGameMode(GameType.SURVIVAL);
    }

    @SubscribeEvent
    public static void veto(EntityJoinLevelEvent event) {
        if (veto && !event.getLevel().isClientSide() && event.getEntity() instanceof Projectile shot
                && shot.getPersistentData().contains(FACTOR)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void collision(ProjectileImpactEvent event) {
        if (!event.getProjectile().level().isClientSide()) {
            System.out.println("[Veil] collision " + event.getProjectile().getType()
                    + " " + event.getRayTraceResult().getType() + " " + event.getRayTraceResult().getLocation());
        }
    }

    @SubscribeEvent
    public static void hit(LivingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Projectile shot) {
            System.out.println("[Veil] impact " + shot.getType() + " factor=" + shot.getPersistentData().getFloat(FACTOR)
                    + " damage=" + event.getAmount());
        } else if (event.getEntity() == target) {
            System.out.println("[Veil] other hit " + event.getSource() + " damage=" + event.getAmount());
        }
    }

    private static CompoundTag state(ServerPlayer player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("maledict:lunar_midheaven");
    }

    private static void cast(ServerPlayer player, int step) {
        var level = player.serverLevel();
        int phase = step < 8 ? step : 4;
        level.setDayTime(6000 + 24000L * phase);
        player.connection.send(new ClientboundSetTimePacket(level.getGameTime(), level.getDayTime(), false));
        if (step == 4) {
            // Give the piercing shots a fresh target outside Magic Ground and its damage window.
            target.discard();
            target = EntityType.RAVAGER.create(level);
            target.setNoAi(true);
            target.moveTo(0.5, 96, 12.5);
            level.addFreshEntity(target);
            for (var servant : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(10),
                    mob -> mob.getType() == ModEntityType.ZOMBIE_SERVANT.get())) {
                servant.setTarget(target);
            }
        }
        target.setHealth(target.getMaxHealth());
        target.teleportTo(0.5, 96, step == 4 || step == 1 ? 12.5 : 19.5);
        target.setDeltaMovement(0, 0, 0);
        if (step != 1) state(player).remove("Ready");
        if (step == 0) {
            var dismissed = ModEntityType.SLIME_SERVANT.get().create(level);
            dismissed.setTrueOwner(player);
            dismissed.moveTo(-2, 96, 5);
            level.addFreshEntity(dismissed);
            dismissed.dismiss();
            var fallen = ModEntityType.ZOMBIE_SERVANT.get().create(level);
            fallen.setTrueOwner(player);
            fallen.moveTo(2.5, 96, 5);
            level.addFreshEntity(fallen);
            fallen.hurt(level.damageSources().fall(), 1000);
        }
        if (step == 11) CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("head").orElseThrow()
                .getStacks().setStackInSlot(0, ItemStack.EMPTY);
        for (int i = 0; i < 2; ++i) {
            var slime = ModEntityType.SLIME_SERVANT.get().create(level);
            slime.setTrueOwner(player);
            slime.moveTo(i == 0 ? -1.5 : 2.5, 96, 5);
            level.addFreshEntity(slime);
            slime.setHasLifespan(true);
            slime.setLifespan(2);
            slime.ownedTick();
        }
        Item focus = switch (step) {
            case 1, 4 -> ModItems.ICE_SPIKE_FOCUS.get();
            case 3 -> ModItems.MAGIC_BOLT_FOCUS.get();
            case 5 -> ModItems.FIREBALL_FOCUS.get();
            case 7 -> ModItems.BITING_FOCUS.get();
            case 10 -> ModItems.ROTTING_FOCUS.get();
            default -> ModItems.SOUL_BOLT_FOCUS.get();
        };
        var wand = new ItemStack(switch (step) {
            case 4 -> ModItems.FROST_STAFF.get();
            case 5 -> ModItems.NETHER_STAFF.get();
            default -> ModItems.DARK_WAND.get();
        });
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        SoulUsingItemHandler.get(wand).insertItem(new ItemStack(focus));
        wand.inventoryTick(level, player, 0, true);
        wand.getOrCreateTag().putInt(IWand.SOULCOST, 20);
        SEHelper.setSEActive(player, step != 6);
        if (step == 6) {
            ItemStack totem = ModItems.TOTEM_OF_SOULS.get().getDefaultInstance();
            ITotem.setSoulsAmount(totem, 100);
            player.setItemInHand(InteractionHand.OFF_HAND, totem);
        }
        SEHelper.setSESouls(player, step == 2 ? 27 : step == 9 ? 24 : 100);
        SEHelper.getFocusCoolDown(player).removeCooldown(player, level, focus);
        int before = state(player).getList("Shadows", 10).size();
        veto = step == 8;
        if (focus == ModItems.ICE_SPIKE_FOCUS.get()) {
            wand.use(level, player, InteractionHand.MAIN_HAND);
        } else {
            ((DarkWand) wand.getItem()).finishUsingItem(wand, level, player);
        }
        veto = false;
        var shots = level.getEntitiesOfClass(Projectile.class, player.getBoundingBox().inflate(15), p -> p.tickCount == 0);
        int[] balance = {66, 80, 2, 75, 70, 75, 68, 80, 80, 4, 80, 80};
        int[] living = {2, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0};
        int[] dead = {0, 0, 1, 1, 2, 1, 1, 0, 0, 0, 0, 0};
        int count = step == 5 ? 3 : 1;
        boolean ok = SEHelper.getSoulAmountInt(player) == balance[step]
                && before == (step == 0 ? 3 : 4)
                && state(player).getList("Shadows", 10).size() == before - dead[step]
                && (state(player).getLong("Ready") > level.getGameTime()) == (step < 7)
                && shots.stream().allMatch(s -> s.getOwner() == player)
                && (step == 7 || step == 10 || shots.size() == (1 + living[step] + dead[step]) * count)
                && shots.stream().filter(s -> s.getPersistentData().getFloat(FACTOR) == 0.5F).count() == living[step] * count
                && shots.stream().filter(s -> s.getPersistentData().getFloat(FACTOR) == 0.75F).count() == dead[step] * count;
        if (ok) passed++;
        System.out.println("[Veil] step=" + step + " ok=" + ok + " focus=" + focus + " balance=" + SEHelper.getSoulAmountInt(player)
                + " shadows=" + before + "->" + state(player).getList("Shadows", 10).size()
                + " cooldown=" + (state(player).getLong("Ready") - level.getGameTime())
                + " shots=" + shots.stream().map(s -> s.getType() + "/" + s.getPersistentData().getFloat(FACTOR)
                + "/" + (s.getOwner() == player)).toList());
    }
}
