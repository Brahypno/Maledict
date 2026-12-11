package org.brahypno.maledict.preview;

import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import com.sammy.malum.common.block.storage.IMalumSpecialItemAccessPoint;
import com.sammy.malum.common.recipe.SpiritInfusionRecipe;
import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.registry.MaledictItems;
import org.lwjgl.glfw.GLFWNativeWin32;
import team.lodestar.lodestone.helpers.BlockHelper;
import team.lodestar.lodestone.systems.multiblock.MultiBlockComponentEntity;

import java.io.IOException;
import java.util.List;

@Mod.EventBusSubscriber(modid = "maledict", value = Dist.CLIENT)
public final class AltarPreview {
    private static final String FFMPEG = System.getProperty("maledict.altarPreview.ffmpeg");
    private static final int OBELISKS = Integer.getInteger("maledict.altarPreview.obelisks", 2);
    private static final BlockPos ALTAR = new BlockPos(8, 86, 8);
    private static final int[][] PEDESTALS = {{-2, 1}, {2, 1}, {-2, -1}, {2, -1}, {-2, 3}, {2, 3}, {-2, -3}, {2, -3}};
    private static final int[][] TOWERS = {{-3, -3}, {3, -3}, {-3, 3}, {3, 3}};
    private static volatile boolean sceneReady;
    private static volatile boolean recording;
    private static volatile boolean recorded;
    private static volatile boolean finished;
    private static Process recorder;
    private static boolean opened;
    private static int warmup;
    private static int elapsed;
    private static int finishAt = -1;
    private static SpiritInfusionRecipe recipe;
    private static ItemStack expected;
    private static int deadline;
    private static int recordingSeconds;

    @SubscribeEvent
    public static void client(TickEvent.ClientTickEvent event) throws IOException {
        if (FFMPEG == null || event.phase != TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        if (!opened && client.screen instanceof TitleScreen) {
            opened = true;
            openWorld(client);
        }
        if (client.player == null || client.level == null) return;
        if (client.screen instanceof PauseScreen) client.setScreen(null);
        if (sceneReady && !recording && client.screen == null) {
            startRecording(client);
            recording = true;
        }
        if (recording && !recorded && !recorder.isAlive()) {
            if (recorder.exitValue() != 0) throw new IllegalStateException("FFmpeg failed; see capture.log");
            recorded = true;
        }
        if (finished) client.stop();
    }

    private static void openWorld(Minecraft client) {
        var rules = new GameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
        var settings = new LevelSettings("Spirit Altar Preview", GameType.SPECTATOR, false,
                Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT);
        client.options.pauseOnLostFocus = false;
        client.options.hideGui = true;
        client.options.fov().set(48);
        client.options.renderDistance().set(6);
        client.options.simulationDistance().set(6);
        client.options.framerateLimit().set(60);
        client.createWorldOpenFlows().createFreshLevel("AltarPreview", settings, new WorldOptions(871, false, false),
                registries -> registries.registryOrThrow(Registries.WORLD_PRESET)
                        .getOrThrow(WorldPresets.FLAT).createWorldDimensions());
    }

    private static void startRecording(Minecraft client) throws IOException {
        long handle = GLFWNativeWin32.glfwGetWin32Window(client.getWindow().getWindow());
        var directory = client.gameDirectory.toPath();
        recorder = new ProcessBuilder(FFMPEG, "-y", "-nostats", "-f", "lavfi", "-i",
                "gfxcapture=hwnd=" + handle + ":capture_cursor=0:max_framerate=30,hwdownload,format=bgra",
                "-t", Integer.toString(recordingSeconds), "-vf", "fps=30,scale=trunc(iw/2)*2:trunc(ih/2)*2", "-an", "-c:v", "libx264",
                "-preset", "fast", "-crf", "17", "-pix_fmt", "yuv420p", "-movflags", "+faststart",
                directory.resolve("altar-preview.mp4").toString())
                .redirectErrorStream(true).redirectOutput(directory.resolve("capture.log").toFile()).start();
    }

    @SubscribeEvent
    public static void server(TickEvent.ServerTickEvent event) {
        if (FFMPEG == null || event.phase != TickEvent.Phase.END || finished) return;
        var players = event.getServer().getPlayerList().getPlayers();
        if (players.isEmpty()) return;
        ServerPlayer player = players.get(0);
        ServerLevel level = player.serverLevel();
        if (++warmup == 40) buildScene(player);
        if (warmup == 100) sceneReady = true;
        if (!recording) return;
        if (++elapsed == 22) fillAltar(level);
        if (expected == null) return;

        var altar = (SpiritAltarBlockEntity) level.getBlockEntity(ALTAR);
        if (finishAt < 0 && outputCount(level, altar) > 0) {
            verifyInfusion(level, altar);
            finishAt = elapsed + 64;
            System.out.println("ALTAR_PREVIEW_COMPLETE " + recipe.getId());
        }
        if (finishAt >= 0 && elapsed >= finishAt && recorded) {
            verifyInfusion(level, altar);
            if (expected.is(MaledictItems.INCURSUS_BLADE.get())) {
                player.setGameMode(GameType.SURVIVAL);
                resultDrops(level).get(0).playerTouch(player);
                if (!resultDrops(level).isEmpty() || !player.getInventory().contains(expected)) {
                    throw new IllegalStateException("The centered result could not be picked up");
                }
            }
            finished = true;
        }
        if (finishAt < 0 && elapsed > deadline) {
            throw new IllegalStateException("No result appeared for " + recipe.getId());
        }
    }

    private static int outputCount(ServerLevel level, SpiritAltarBlockEntity altar) {
        ItemStack center = altar.inventory.getStackInSlot(0);
        int count = ItemStack.isSameItemSameTags(center, expected) ? center.getCount() : 0;
        return count + resultDrops(level).stream().mapToInt(item -> item.getItem().getCount()).sum();
    }

    private static List<ItemEntity> resultDrops(ServerLevel level) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(ALTAR).inflate(6),
                item -> ItemStack.isSameItemSameTags(item.getItem(), expected));
    }

    private static void verifyInfusion(ServerLevel level, SpiritAltarBlockEntity altar) {
        if (outputCount(level, altar) != expected.getCount() || !altar.spiritInventory.isEmpty()
                || !altar.extrasInventory.isEmpty()) {
            throw new IllegalStateException("Unexpected result or remaining spirits for " + recipe.getId());
        }
        if (expected.is(MaledictItems.INCURSUS_BLADE.get())) {
            List<ItemEntity> drops = resultDrops(level);
            if (drops.size() != 1 || drops.get(0).position().distanceToSqr(altar.getItemPos()) > 1.0E-6) {
                throw new IllegalStateException("The blade moved away from the center of the altar");
            }
        }
        for (int i = 0; i < recipe.extraItems.size(); i++) {
            if (!pedestal(level, i).getSuppliedInventory().isEmpty()) {
                throw new IllegalStateException("Unspent pedestal at " + pedestalPos(i));
            }
        }
    }

    private static void buildScene(ServerPlayer player) {
        var level = player.serverLevel();
        var recipeId = ResourceLocation.parse(System.getProperty("maledict.altarPreview.recipe"));
        recipe = SpiritInfusionRecipe.getRecipes(level).stream()
                .filter(candidate -> candidate.getId().equals(recipeId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown spirit infusion recipe: " + recipeId));
        if (recipe.extraItems.size() > PEDESTALS.length) {
            throw new IllegalArgumentException("The preview stage holds up to " + PEDESTALS.length + " pedestals");
        }
        for (int x = -20; x <= 20; x++) {
            for (int z = -9; z <= 12; z++) {
                var floor = Math.abs(x) == 6 || Math.abs(z) == 6 ? Blocks.POLISHED_BLACKSTONE
                        : (x + 2 * z) % 5 == 0 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE;
                level.setBlockAndUpdate(ALTAR.offset(x, -1, z), floor.defaultBlockState());
                if (z == -8 && x % 4 == 0) {
                    for (int y = 0; y <= 4; y++) {
                        level.setBlockAndUpdate(ALTAR.offset(x, y, z), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
                    }
                    level.setBlockAndUpdate(ALTAR.offset(x, 3, z + 1), Blocks.SOUL_LANTERN.defaultBlockState());
                }
                if (z == -9) {
                    for (int y = 0; y <= 11; y++) {
                        level.setBlockAndUpdate(ALTAR.offset(x, y, z), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
                    }
                }
            }
        }
        for (int x : new int[]{-4, 4}) {
            for (int z : new int[]{-4, 0, 4}) {
                level.setBlockAndUpdate(ALTAR.offset(x, 0, z), Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
        for (int z : new int[]{-4, 4}) {
            for (int x : new int[]{-2, 0, 2}) {
                level.setBlockAndUpdate(ALTAR.offset(x, 0, z), Blocks.PURPLE_CANDLE.defaultBlockState()
                        .setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
            }
        }

        level.setBlockAndUpdate(ALTAR, BlockRegistry.SPIRIT_ALTAR.get().defaultBlockState());
        for (int i = 0; i < recipe.extraItems.size(); i++) {
            level.setBlockAndUpdate(pedestalPos(i), BlockRegistry.TAINTED_ROCK_ITEM_PEDESTAL.get().defaultBlockState());
        }
        for (int i = 0; i < OBELISKS; i++) {
            BlockPos base = ALTAR.offset(TOWERS[i][0], 0, TOWERS[i][1]);
            level.setBlockAndUpdate(base, BlockRegistry.RUNEWOOD_OBELISK.get().defaultBlockState());
            level.setBlockAndUpdate(base.above(), BlockRegistry.RUNEWOOD_OBELISK_COMPONENT.get().defaultBlockState());
            ((MultiBlockComponentEntity) level.getBlockEntity(base.above())).corePos = base;
        }
        var altar = (SpiritAltarBlockEntity) level.getBlockEntity(ALTAR);
        altar.recalibrateAccelerators();
        int cap = (int) (300 / altar.speed);
        int duration = cap + recipe.extraItems.size() * (cap - (int) (cap * 0.8F));
        recordingSeconds = (duration + 19) / 20 + 8;
        level.setDayTime(14140);
        player.teleportTo(level, ALTAR.getX() + 3.1, ALTAR.getY() + 3.50, ALTAR.getZ() + 8.6, 162, 24);
    }

    private static void fillAltar(ServerLevel level) {
        var altar = (SpiritAltarBlockEntity) level.getBlockEntity(ALTAR);
        ItemStack input = recipe.input.getStack();
        altar.inventory.setStackInSlot(0, input);
        for (int i = 0; i < recipe.spirits.size(); i++) {
            altar.spiritInventory.setStackInSlot(i, recipe.spirits.get(i).getStack());
        }
        for (int i = 0; i < recipe.extraItems.size(); i++) {
            pedestal(level, i).getSuppliedInventory().setStackInSlot(0, recipe.extraItems.get(i).getStack());
            BlockHelper.updateAndNotifyState(level, pedestalPos(i));
        }
        altar.recalibrateAccelerators();
        altar.init();
        if (altar.accelerators.size() != OBELISKS || altar.recipe != recipe) {
            throw new IllegalStateException("The stage did not match " + recipe.getId() + " with " + OBELISKS + " obelisks");
        }
        expected = recipe.output.copy();
        if (recipe.useNbtFromInput && input.hasTag()) expected.setTag(input.getTag().copy());
        deadline = elapsed + (1 + recipe.extraItems.size()) * 300;
        BlockHelper.updateAndNotifyState(level, ALTAR);
    }

    private static IMalumSpecialItemAccessPoint pedestal(ServerLevel level, int index) {
        return (IMalumSpecialItemAccessPoint) level.getBlockEntity(pedestalPos(index));
    }

    private static BlockPos pedestalPos(int index) {
        return ALTAR.offset(PEDESTALS[index][0], 0, PEDESTALS[index][1]);
    }
}
