package org.brahypno.maledict.client.ritual;

import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.client.ParticleRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleRegistry;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

import java.awt.Color;
import java.util.SplittableRandom;

public final class SoulwoodObeliskEffects {
    private static final Color INK = new Color(15, 2, 26);
    private static final Color VIOLET = new Color(116, 27, 235);
    private static final Color PINK = new Color(248, 47, 157);

    public static void emit(Level level, BlockPos pos, Vec3 target, MalumSpiritType spirit) {
        Vec3 crown = Vec3.atBottomCenterOf(pos).add(0, 2.12, 0);
        long tick = level.getGameTime() + Math.floorMod(pos.hashCode(), 22);
        spark(level, crown.add(wander(pos.asLong(), tick, 4)), VIOLET, .14f, 7);
        spark(level, crown.add(wander(~pos.asLong(), tick, 3)), PINK, .14f, 7);

        // Reconstruct the same bends throughout a pulse, even when the altar changes spirit.
        var random = new SplittableRandom(pos.asLong() ^ (tick / 22));
        int age = (int) (tick % 22) - random.nextInt(7);
        int duration = random.nextInt(10, 17);
        if (age < 0 || age >= duration) return;
        Vec3 side = target.subtract(crown).cross(new Vec3(0, 1, 0)).normalize();
        int segments = random.nextInt(4, 7);
        int stall = random.nextInt(1, segments);
        Vec3[] path = new Vec3[segments + 1];
        path[0] = crown;
        path[segments] = target;
        for (int j = 1; j < segments; j++) {
            double progress = (j + random.nextDouble(-.45, .45)) / segments;
            path[j] = crown.lerp(target, progress).add(side.scale(random.nextDouble(-.64, .64)))
                    .add(0, random.nextDouble(-.12, .86), 0);
        }
        for (int i = 0; i < 3; i++) {
            double t = (age * 3 + i) / (duration * 3.0 - 1) * (segments + 1);
            double step = t <= stall ? t : Math.max(stall, t - 1);
            int j = Math.min((int) step, segments - 1);
            Vec3 point = path[j].lerp(path[j + 1], step - j);
            spark(level, point, i == 0 ? spirit.getPrimaryColor() : VIOLET, i == 0 ? .13f : .1f, 5);
            if (i == 0) {
                WorldParticleBuilder.create(ParticleRegistry.STRANGE_SMOKE)
                        .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                        .setColorData(ColorParticleData.create(INK, VIOLET).build())
                        .setScaleData(GenericParticleData.create(.18f, .26f, 0).build())
                        .setTransparencyData(GenericParticleData.create(.82f, .55f, 0).build())
                        .setLifetime(8).enableNoClip().spawn(level, point.x, point.y, point.z);
            }
        }
    }

    private static Vec3 wander(long seed, long tick, int interval) {
        long index = tick / interval;
        return offset(seed ^ index).lerp(offset(seed ^ (index + 1)), (tick % interval) / (double) interval);
    }

    private static Vec3 offset(long seed) {
        var random = new SplittableRandom(seed);
        return new Vec3(random.nextDouble(-.4, .4), random.nextDouble(-.08, .32), random.nextDouble(-.4, .4));
    }

    private static void spark(Level level, Vec3 point, Color color, float size, int lifetime) {
        WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                .setColorData(ColorParticleData.create(color, VIOLET).build())
                .setScaleData(GenericParticleData.create(size, size * .65f, 0).build())
                .setTransparencyData(GenericParticleData.create(.95f, .75f, 0).build())
                .setLifetime(lifetime).setFullBrightLighting().enableNoClip()
                .spawn(level, point.x, point.y, point.z);
    }

    private SoulwoodObeliskEffects() {}
}
