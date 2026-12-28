package org.brahypno.maledict.smoke;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraftforge.common.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;
import java.nio.file.Path;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.TickEvent.ClientTickEvent;

import org.brahypno.maledict.common.enchantment.Blindsky;

@EventBusSubscriber(modid = "maledict", value = Dist.CLIENT)
public final class BlindskyCheck {
    private static boolean started;
    private static int ticks;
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
            mc.createWorldOpenFlows().createFreshLevel("Blindsky " + System.currentTimeMillis(),
                    new LevelSettings("Blindsky", GameType.SURVIVAL, false, Difficulty.NORMAL, true,
                            new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(5402L, false, false),
                    access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions());
            return;
        }

        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null || mc.getOverlay() != null) return;
        int t = ++ticks;
        var id = mc.player.getUUID();
        if (t % 30 == 20 && t <= 230) server.execute(() -> stage(server.getPlayerList().getPlayer(id), t));
        if (t % 30 == 0 && mc.screen instanceof EnchantmentScreen screen) {
            var win = mc.getWindow();
            boolean result = t == 120 || t == 210 || t == 240;
            org.lwjgl.glfw.GLFW.glfwSetCursorPos(win.getWindow(),
                    (screen.getGuiLeft() + (result ? 21 : 88)) * win.getGuiScale(),
                    (screen.getGuiTop() + (result ? 52 : 23)) * win.getGuiScale());
        }
        if (t >= 35 && t % 30 == 5) {
            try (var pixels = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                pixels.writeToFile(Path.of("blindsky-" + t + ".png"));
            }
        }
        if (t == 260) server.execute(() -> showOres(server.getPlayerList().getPlayer(id)));
        if (t == 315) mc.stop();
    }

    private static void showOres(ServerPlayer p) {
        p.closeContainer();
        var pos = p.blockPosition();
        p.connection.teleport(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(MaledictItems.BLINDSKY.get()));
        for (int x = -3; x <= 3; x++) {
            for (int y = 0; y < 3; y++) {
                boolean vein = y == 1 && Math.abs(x) == 1;
                Block rock = x > 0 ? BlockRegistry.TAINTED_ROCK.get() : BlockRegistry.TWISTED_ROCK.get();
                Block ore = x > 0 ? MaledictBlocks.TAINTED_BLINDSKY_ORE.get() : MaledictBlocks.TWISTED_BLINDSKY_ORE.get();
                p.serverLevel().setBlockAndUpdate(pos.offset(x, y, 4), (vein ? ore : rock).defaultBlockState());
            }
        }
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        System.out.println("[Blindsky] " + label);
    }

    private static void stage(ServerPlayer p, int t) {
        var world = p.serverLevel();
        if (t == 20) {
            var pos = p.blockPosition().north(2);
            world.setBlockAndUpdate(pos, Blocks.ENCHANTING_TABLE.defaultBlockState());
            int i = 0;
            for (var ore : java.util.List.of(MaledictBlocks.TAINTED_BLINDSKY_ORE.get(), MaledictBlocks.TWISTED_BLINDSKY_ORE.get())) {
                var at = pos.east(i++ == 0 ? -1 : 1);
                world.setBlockAndUpdate(at, ore.defaultBlockState());
                check(ore.defaultBlockState().is(Tags.Blocks.ORE_RATES_DENSE)
                        && new ItemStack(ore).is(Tags.Items.ORE_RATES_DENSE), "dense ore tags");
                var pick = new ItemStack(Items.STONE_PICKAXE);
                var drops = Block.getDrops(ore.defaultBlockState(), world, at, null, p, pick);
                check(drops.size() == 1 && drops.get(0).is(MaledictItems.BLINDSKY.get())
                        && drops.get(0).getCount() >= 4 && drops.get(0).getCount() <= 9, "drops " + drops);
                p.getInventory().add(drops.get(0));
                var fortune = pick.copy();
                fortune.enchant(Enchantments.BLOCK_FORTUNE, 3);
                int best = 0;
                for (int trial = 0; trial < 64; trial++) {
                    var bonus = Block.getDrops(ore.defaultBlockState(), world, at, null, p, fortune);
                    best = Math.max(best, bonus.get(0).getCount());
                }
                check(best > 9 && best <= 36, "fortune III max " + best);
                pick.enchant(Enchantments.SILK_TOUCH, 1);
                var silk = Block.getDrops(ore.defaultBlockState(), world, at, null, p, pick);
                check(silk.size() == 1 && silk.get(0).is(ore.asItem()), "silk " + silk);
                p.getInventory().add(silk.get(0));
            }
            p.giveExperienceLevels(45);
            check(!MaledictConfig.BLINDSKY_COMPATIBLE_ONLY.get(), "default off");
            p.openMenu(world.getBlockState(pos).getMenuProvider(world, pos));
            return;
        }
        var m = (EnchantmentMenu) p.containerMenu;
        var target = m.getSlot(0);
        var fuel = m.getSlot(1);
        var stones = new ItemStack(MaledictItems.BLINDSKY.get(), 3);
        var sword = new ItemStack(Items.DIAMOND_SWORD);
        if (t == 50) {
            // Fix the seed so the screenshot exercises a real off-category outcome.
            for (int seed = 0; seed < 10000; seed++) {
                m.setData(3, seed);
                if (Blindsky.roll(m, sword, 0, 1, java.util.Set.of(), true).get(0).enchantment == Enchantments.INFINITY_ARROWS) break;
            }
            check(stones.is(Tags.Items.GEMS) && !stones.is(Tags.Items.GEMS_LAPIS), "distinct gem");
            check(fuel.mayPlace(stones), "fuel " + m.getClass());
            fuel.set(stones);
            target.set(sword);
            var pool = Blindsky.roll(m, sword, 0, 1000, java.util.Set.of(), true);
            check(pool.stream().anyMatch(e -> e.enchantment == Enchantments.INFINITY_ARROWS), "sword allows infinity");
            check(pool.stream().anyMatch(e -> e.enchantment.isCurse()), "curses");
            check(pool.stream().anyMatch(e -> e.enchantment == Enchantments.BLOCK_FORTUNE)
                    && pool.stream().anyMatch(e -> e.enchantment == Enchantments.SILK_TOUCH), "fortune and silk touch");
            check(Blindsky.roll(m, sword.copy(), 0, 1, java.util.Set.of(), true).get(0).enchantment
                    == Enchantments.INFINITY_ARROWS, "stable on reinsert");
            check(pool.stream().allMatch(e -> e.level >= e.enchantment.getMinLevel() && e.level <= e.enchantment.getMaxLevel()), "levels");
            check(m.enchantClue[0] == net.minecraft.core.registries.BuiltInRegistries.ENCHANTMENT.getId(Enchantments.UNBREAKING), "masked");
        } else if (t == 80) {
            fuel.set(new ItemStack(Items.LAPIS_LAZULI, 3));
            m.broadcastChanges();
        } else if (t == 110) {
            fuel.set(stones);
            check(m.clickMenuButton(p, 0) && target.getItem().isEnchanted() && fuel.getItem().getCount() == 2, "roll " + target.getItem().getTag());
            check(target.getItem().getEnchantmentLevel(Enchantments.INFINITY_ARROWS) == 1, "infinity applied");
            check(!m.clickMenuButton(p, 0) && fuel.getItem().getCount() == 2, "no repeat");
        } else if (t == 140) {
            target.set(new ItemStack(Items.POTATO));
            check(!m.clickMenuButton(p, 0) && fuel.getItem().getCount() == 2, "potato rejected");
        } else if (t == 170) {
            target.set(new ItemStack(Items.BOOK));
        } else if (t == 200) {
            check(m.clickMenuButton(p, 0) && target.getItem().is(Items.ENCHANTED_BOOK), "book");
        } else if (t == 230) {
            MaledictConfig.BLINDSKY_COMPATIBLE_ONLY.set(true);
            try {
                target.set(sword);
                var pool = Blindsky.roll(m, sword, 0, 1000, java.util.Set.of(), true);
                check(!pool.isEmpty() && pool.stream().allMatch(e -> e.enchantment.canEnchant(sword)
                        && e.enchantment != Enchantments.INFINITY_ARROWS), "compatible pool");
                check(m.clickMenuButton(p, 0) && target.getItem().isEnchanted() && fuel.getItem().isEmpty(), "compatible " + target.getItem().getTag());
            } finally {
                MaledictConfig.BLINDSKY_COMPATIBLE_ONLY.set(false);
            }
        }
    }
}
