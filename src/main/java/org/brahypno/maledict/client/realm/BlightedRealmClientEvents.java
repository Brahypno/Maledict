package org.brahypno.maledict.client.realm;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.common.realm.BlightedRealm;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BlightedRealmClientEvents {
    private static final DustParticleOptions DESERT_DUST = new DustParticleOptions(new Vector3f(0.45F, 0.40F, 0.47F), 0.65F);
    private static final DustParticleOptions SALT_DUST = new DustParticleOptions(new Vector3f(0.67F, 0.63F, 0.70F), 0.55F);
    private static ClientLevel ambientLevel;
    private static SimpleSoundInstance ambientSound;
    private static int ambientDelay = 100;
    private static boolean yaldabaothSky;

    public static void setYaldabaothSky(boolean enabled) {
        yaldabaothSky = enabled;
    }

    static boolean showYaldabaothSky() {
        return yaldabaothSky;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        yaldabaothSky = false;
    }

    @SubscribeEvent
    public static void weather(TickEvent.ClientTickEvent event) {
        var level = Minecraft.getInstance().level;
        if (event.phase == TickEvent.Phase.END && level != null && BlightedRealm.is(level)) {
            level.setRainLevel(0);
            level.setThunderLevel(0);
        }
    }

    @SubscribeEvent
    public static void ambience(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        if (level != ambientLevel) {
            if (ambientSound != null) minecraft.getSoundManager().stop(ambientSound);
            ambientSound = null;
            ambientLevel = level;
            ambientDelay = 100;
        }
        if (level == null || !BlightedRealm.is(level) || minecraft.player == null || minecraft.isPaused()) return;
        var random = level.random;
        BlockPos origin = minecraft.player.blockPosition();
        var biome = level.getBiome(origin);
        boolean saltFlats = biome.is(BlightedRealm.SALT_FLATS);
        if (saltFlats || biome.is(BlightedRealm.DESERT)) {
            if (level.getGameTime() % (saltFlats ? 48 : 16) == 0) spawnGroundDust(level, origin, saltFlats);
        } else if (level.getGameTime() % 8 == 0) {
            BlockPos leaf = origin.offset(random.nextInt(17) - 8, random.nextInt(9), random.nextInt(17) - 8);
            if (level.hasChunkAt(leaf) && level.getBlockState(leaf).is(BlockTags.LEAVES) && level.isEmptyBlock(leaf.below())) {
                level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, level.getBlockState(leaf)),
                        leaf.getX() + random.nextDouble(), leaf.getY() - 0.05, leaf.getZ() + random.nextDouble(), 0, 0, 0);
            }
        }
        if (--ambientDelay > 0) return;
        ambientDelay = 180 + random.nextInt(240);
        if (minecraft.player.isUnderWater() || ambientSound != null && minecraft.getSoundManager().isActive(ambientSound)) return;
        // Only actual nearby water, wood and leaves emit positional sounds.
        for (int attempt = 0; attempt < 20; attempt++) {
            BlockPos source = origin.offset(random.nextInt(17) - 8, random.nextInt(7) - 3, random.nextInt(17) - 8);
            if (!level.hasChunkAt(source)) continue;
            var state = level.getBlockState(source);
            var sound = state.getFluidState().is(FluidTags.WATER) ? SoundEvents.WATER_AMBIENT
                    : state.is(BlockTags.LOGS) ? SoundEvents.BAMBOO_WOOD_HIT
                    : state.is(BlockTags.LEAVES) ? SoundEvents.AZALEA_LEAVES_STEP : null;
            if (sound == null) continue;
            ambientSound = new SimpleSoundInstance(sound, SoundSource.AMBIENT, 0.25F, 0.65F + random.nextFloat() * 0.2F,
                    random, source);
            minecraft.getSoundManager().play(ambientSound);
            return;
        }
        if (level.canSeeSky(origin)) {
            // Quiet wind, reusing an existing vanilla recording; silence remains between passages.
            ambientSound = SimpleSoundInstance.forLocalAmbience(SoundEvents.ELYTRA_FLYING, 0.65F, saltFlats ? 0.015F : 0.035F);
            minecraft.getSoundManager().play(ambientSound);
        }
    }

    private static void spawnGroundDust(ClientLevel level, BlockPos origin, boolean saltFlats) {
        var random = level.random;
        BlockPos ground = origin.offset(random.nextInt(11) - 5, -1 + random.nextInt(3), random.nextInt(11) - 5);
        if (!level.hasChunkAt(ground) || !level.getBlockState(ground).is(MaledictTags.BLIGHTED_ARID_GROUND)
                || !level.isEmptyBlock(ground.above()) || !level.canSeeSky(ground.above())) return;
        level.addParticle(saltFlats ? SALT_DUST : DESERT_DUST,
                ground.getX() + random.nextDouble(), ground.getY() + 1.12, ground.getZ() + random.nextDouble(),
                0.05, 0, 0.015);
    }

    private BlightedRealmClientEvents() {
    }
}
