package org.brahypno.maledict.client.item.weapon.lover;

import com.sammy.malum.registry.client.ParticleRegistry;
import com.sammy.malum.registry.common.SoundRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleRegistry;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions.ParticleDiscardFunctionType;
import team.lodestar.lodestone.systems.particle.SimpleParticleOptions.ParticleSpritePicker;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.components.DirectionalBehaviorComponent;

import java.awt.Color;

final class LoverAxeCleaveEffects {
    private static final Color WHITE_GOLD = new Color(0xFFF1C4);
    private static final Color AMBER = new Color(0xFF9A38);
    private static final Color ORCHID = new Color(0xF697FF);
    private static final Color MAGENTA = new Color(0x9C20C6);
    private static final Color SMOKE = new Color(0x2E123D);
    private static final int RETURN_DELAY = 2;

    static void spawn(Minecraft minecraft, ClientLevel level, Vec3 center, float radius, float attackerYaw) {
        Vec3 towardAttacker = Vec3.directionFromRotation(0, attackerYaw + 180);
        // Place the blade faces in front of the hitbox so the target model leaves their cores visible.
        Vec3 impact = center.add(towardAttacker.scale(radius * 0.9));
        cleave(level, impact.add(0, -radius * 0.26, 0),
               Vec3.directionFromRotation(-8, attackerYaw + 167), -0.78F,
               radius * 2.65F, WHITE_GOLD, AMBER, 0);
        cleave(level, impact.add(0, radius * 0.52, 0),
               Vec3.directionFromRotation(10, attackerYaw + 194), 3.92F,
               radius * 2.18F, ORCHID, MAGENTA, RETURN_DELAY);

        WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                            .setColorData(ColorParticleData.create(WHITE_GOLD, AMBER).build())
                            .setTransparencyData(GenericParticleData.create(0.85F, 0).build())
                            .setScaleData(GenericParticleData.create(radius * 0.52F, 0).build())
                            .setLifetime(5)
                            .enableNoClip()
                            .spawn(level, impact.x, impact.y, impact.z);
        Vec3 side = new Vec3(-towardAttacker.z, 0, towardAttacker.x);
        scatter(level, impact, side, radius, WHITE_GOLD, AMBER, -1, 0);
        scatter(level, impact, side, radius, ORCHID, MAGENTA, 1, RETURN_DELAY);
        smoke(level, center, side, radius);

        minecraft.getSoundManager().play(new SimpleSoundInstance(SoundRegistry.SCYTHE_CUT.get(),
                SoundSource.PLAYERS, 0.55F, 0.78F, level.random, center.x, center.y, center.z));
        minecraft.getSoundManager().playDelayed(new SimpleSoundInstance(SoundRegistry.SOUL_SHATTER.get(),
                SoundSource.PLAYERS, 0.28F, 1.18F, level.random, center.x, center.y, center.z), RETURN_DELAY);
    }

    private static void cleave(ClientLevel level, Vec3 point, Vec3 normal, float roll, float size,
                               Color start, Color end, int delay) {
        WorldParticleBuilder.create(ParticleRegistry.HEAVY_SLASH, new DirectionalBehaviorComponent(normal))
                            .setSpritePicker(ParticleSpritePicker.WITH_AGE)
                            .setColorData(ColorParticleData.create(start, end).build())
                            .setTransparencyData(GenericParticleData.create(1, 0.95F, 0).build())
                            .setScaleData(GenericParticleData.create(size * 0.82F, size).build())
                            .setSpinData(SpinParticleData.create(0).setSpinOffset(roll).build())
                            .setLifeDelay(delay)
                            .setLifetime(7)
                            .enableNoClip()
                            .spawn(level, point.x, point.y, point.z);
    }

    private static void scatter(ClientLevel level, Vec3 impact, Vec3 side, float radius,
                                Color start, Color end, int slope, int delay) {
        for (int i = 0; i < 12; i++) {
            double direction = i % 2 == 0 ? 1 : -1;
            double distance = direction * (0.15 + level.random.nextDouble() * 0.65);
            double speed = direction * (0.055 + level.random.nextDouble() * 0.14);
            Vec3 point = impact.add(side.scale(radius * distance)).add(0, radius * distance * slope, 0);
            Vec3 velocity = side.scale(speed).add(0, speed * slope + level.random.nextDouble() * 0.07, 0);
            WorldParticleBuilder.create(ParticleRegistry.SHARP_SPARK)
                                .setColorData(ColorParticleData.create(start, end).build())
                                .setTransparencyData(GenericParticleData.create(0.95F, 0.65F, 0).build())
                                .setScaleData(GenericParticleData.create(0.08F, 0.04F, 0).build())
                                .setSpinData(SpinParticleData.create((float) (direction * 0.1))
                                                             .setSpinOffset(level.random.nextFloat() * 6.28F).build())
                                .setLifeDelay(delay)
                                .setLifetime(10 + level.random.nextInt(7))
                                .setFrictionStrength(0.93F)
                                .setMotion(velocity.x, velocity.y, velocity.z)
                                .enableNoClip()
                                .spawn(level, point.x, point.y, point.z);
        }
    }

    private static void smoke(ClientLevel level, Vec3 center, Vec3 side, float radius) {
        for (int i = -2; i <= 2; i++) {
            Vec3 point = center.add(side.scale(i * radius * 0.44)).add(0, -radius * 0.35, 0);
            WorldParticleBuilder.create(ParticleRegistry.STRANGE_SMOKE)
                                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                                .setSpritePicker(ParticleSpritePicker.WITH_AGE)
                                .setDiscardFunction(ParticleDiscardFunctionType.ENDING_CURVE_INVISIBLE)
                                .setColorData(ColorParticleData.create(MAGENTA, SMOKE).build())
                                .setTransparencyData(GenericParticleData.create(0, 0.5F, 0).build())
                                .setScaleData(GenericParticleData.create(radius * 0.24F, radius * 0.64F).build())
                                .setMotion(side.x * i * 0.022, 0.035, side.z * i * 0.022)
                                .setLifeDelay(RETURN_DELAY + 2)
                                .setLifetime(17)
                                .enableNoClip()
                                .spawn(level, point.x, point.y, point.z);
        }
    }

    private LoverAxeCleaveEffects() {}
}
