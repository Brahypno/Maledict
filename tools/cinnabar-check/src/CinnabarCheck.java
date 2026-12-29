package org.brahypno.maledict.smoke;

import com.sammy.malum.registry.common.block.BlockRegistry;
import org.brahypno.maledict.common.realm.BlightedRealm;
import java.util.List;
import net.minecraftforge.common.Tags;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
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


@EventBusSubscriber(modid = "maledict", value = Dist.CLIENT)
public final class CinnabarCheck {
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
            mc.createWorldOpenFlows().createFreshLevel("Cinnabar " + System.currentTimeMillis(),
                    new LevelSettings("Cinnabar", GameType.SURVIVAL, false, Difficulty.NORMAL, true,
                            new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(5402L, false, false),
                    access -> access.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT)
                            .value().createWorldDimensions());
            return;
        }

        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null || mc.getOverlay() != null) return;
        int t = ++ticks;
        var id = mc.player.getUUID();
        if (t == 25) server.execute(() -> showOres(server.getPlayerList().getPlayer(id)));
        if (t == 95) {
            try (var pixels = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                pixels.writeToFile(Path.of("cinnabar.png"));
            }
        }
        if (t == 110) mc.stop();
    }

    private static void showOres(ServerPlayer p) {
        var biomes = p.serverLevel().registryAccess().registryOrThrow(Registries.BIOME);
        for (var key : List.of(BlightedRealm.WASTES, BlightedRealm.SNOWFIELDS, BlightedRealm.DESERT,
                BlightedRealm.SALT_FLATS, BlightedRealm.SWAMP, BlightedRealm.MANGROVE_SWAMP)) {
            var features = biomes.getOrThrow(key).getGenerationSettings().features().stream()
                    .flatMap(step -> step.stream()).map(holder -> holder.unwrapKey().map(k -> k.location().toString()).orElse("")).toList();
            check(features.contains("maledict:ore_terminal_cinnabar")
                    && features.contains("maledict:ore_terminal_cinnabar_lower")
                    && features.stream().noneMatch(name -> name.startsWith("minecraft:ore_redstone")),
                    key.location().toString());
        }
        var dust = new ItemStack(MaledictItems.TERMINAL_CINNABAR.get());
        check(!dust.is(Tags.Items.DUSTS_REDSTONE) && !(dust.getItem() instanceof net.minecraft.world.item.BlockItem),
                "independent dust");
        int slot = 1;
        var pos = p.blockPosition();
        p.connection.teleport(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, dust);
        for (int x = -3; x <= 3; x++) {
            for (int y = 0; y < 3; y++) {
                boolean vein = y == 1 && Math.abs(x) == 1;
                Block rock = x > 0 ? BlockRegistry.TAINTED_ROCK.get() : BlockRegistry.TWISTED_ROCK.get();
                Block ore = x > 0 ? MaledictBlocks.TAINTED_TERMINAL_CINNABAR_ORE.get() : MaledictBlocks.TWISTED_TERMINAL_CINNABAR_ORE.get();
                var at = pos.offset(x, y, 4);
                var state = (vein ? ore : rock).defaultBlockState();
                p.serverLevel().setBlockAndUpdate(at, state);
                if (!vein) continue;
                check(!state.isSignalSource() && state.requiresCorrectToolForDrops()
                        && !new ItemStack(Items.STONE_PICKAXE).isCorrectToolForDrops(state), "stone pick fails");
                for (int mode = 0; mode < 3; mode++) {
                    var pick = new ItemStack(Items.IRON_PICKAXE);
                    check(pick.isCorrectToolForDrops(state), "iron pick works");
                    if (mode == 1) pick.enchant(Enchantments.BLOCK_FORTUNE, 3);
                    if (mode == 2) pick.enchant(Enchantments.SILK_TOUCH, 1);
                    ItemStack best = ItemStack.EMPTY;
                    for (int i = 0; i < (mode == 1 ? 64 : 1); i++) {
                        var drops = Block.getDrops(state, p.serverLevel(), at, null, p, pick);
                        if (drops.size() != 1) throw new AssertionError(drops);
                        var drop = drops.get(0);
                        int n = drop.getCount();
                        if (mode == 2 ? !drop.is(ore.asItem()) || n != 1
                                : !drop.is(dust.getItem()) || n < 4 || n > (mode == 1 ? 8 : 5))
                            throw new AssertionError(drop);
                        if (n > best.getCount()) best = drop;
                    }
                    check(mode != 1 || best.getCount() > 5, ore + " mode " + mode + " " + best);
                    p.getInventory().setItem(slot++, best);
                }
            }
        }
    }

    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        System.out.println("[Cinnabar] " + label);
    }

}
