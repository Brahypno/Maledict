package org.brahypno.maledict.client.item.weapon.incursus.rift.patterns;

import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.item.weapon.incursus.rift.IncursusRiftGeometry;
import org.brahypno.maledict.client.item.weapon.incursus.rift.RiftOrientation;
import org.brahypno.maledict.client.item.weapon.incursus.rift.RiftStroke;
import org.brahypno.maledict.client.item.weapon.incursus.rift.RiftStrokePattern;
import team.lodestar.lodestone.helpers.RandomHelper;

import java.util.ArrayList;
import java.util.List;

/** 三圈刀光依次外扩，中圈反向倾斜，在腰部交叉。 */
public final class AscensionSpinPattern implements RiftStrokePattern {

    private static final int LAYERS = 3;
    private static final int PER_LAYER = 16;
    private static final float RING_RADIUS = 1.75F;
    private final long seed;
    private final Vec3 direction;
    private final float baseAngle;
    private final boolean mirrored;
    private final float fadeStart;

    public AscensionSpinPattern(
            long seed, Vec3 direction, float baseAngle, boolean mirrored, float fadeStart) {
        this.seed = seed;
        this.direction = RiftOrientation.motionDirection(direction);
        this.baseAngle = baseAngle;
        this.mirrored = mirrored;
        this.fadeStart = fadeStart;
    }

    public static int strokeCount() {
        return LAYERS * PER_LAYER;
    }

    @Override
    public List<RiftStroke> generate() {
        RandomSource random = RandomSource.create(seed);
        double yaw = Math.atan2(direction.x, direction.z);
        Vec3 left = new Vec3(-Math.cos(yaw), 0.0, Math.sin(yaw));
        int count = strokeCount();
        List<RiftStroke> strokes = new ArrayList<>(count);
        for (int i = 0; i < LAYERS; i++) {
            float tilt = i == 1 ? -0.38F : 0.38F;
            for (int j = 0; j < PER_LAYER; j++) {
                int index = strokes.size();
                float spinOffset = baseAngle + tilt + RandomHelper.randomBetween(random, -0.08F, 0.08F)
                                   + (mirrored ? 3.14F : 0.0F);
                float slashAngle = (i * 0.33F + j) / 16.0F * (float) (Math.PI * 2.0);
                // 原版先把左向量与方向按正弦余弦合成再归一化：方向长度不足 1 时环会略微收窄，
                // 这里保持同样的合成顺序，不做提前归一化。
                Vec3 slashDirection = RiftOrientation.normalizedOr(
                        left.scale(Math.sin(slashAngle)).add(direction.scale(Math.cos(slashAngle))), left);
                float size = RandomHelper.randomBetween(random, 1.8F, 2.2F);
                Vec3 velocity = slashDirection.scale(RandomHelper.randomBetween(random, 0.14F, 0.24F))
                                             .add(0.0, 0.08F + i * 0.06F, 0.0);
                strokes.add(new RiftStroke(
                        slashDirection.scale(RING_RADIUS + i * 0.5F).add(0.0, -0.8 + i * 0.32, 0.0),
                        RiftOrientation.axisU(slashDirection),
                        RiftOrientation.axisV(slashDirection, spinOffset),
                        velocity, size,
                        2 * i + j / 4, 5 + i, fadeStart,
                        IncursusRiftGeometry.hash01(seed, index),
                        RiftStroke.variant(index, count)));
            }
        }
        return strokes;
    }
}
