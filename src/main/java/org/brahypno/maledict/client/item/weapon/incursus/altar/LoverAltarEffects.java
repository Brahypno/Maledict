package org.brahypno.maledict.client.item.weapon.incursus.altar;

import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarEffects.smooth;
import static org.brahypno.maledict.client.item.weapon.incursus.altar.IncursusAltarGeometry.mix;

final class LoverAltarEffects {
    static final int REVEAL_TICKS = 120;
    static final float SCALE = 1.10F;
    // FIXED mirrors the diagonal relative to the GUI sprite.
    static final float UPRIGHT = -45;
    private static final int GOLD = 0xFFCF72;
    private static final int VIOLET = 0xA367FF;
    private static final int LILAC = 0xD999F5;
    private static final int PEARL = 0xFFE7FF;

    static Vec3 focus(Vec3 itemPos, float progress) {
        return itemPos.add(0, 0.86 * smooth(progress, 0, 0.55F), 0);
    }

    static float conjunction(float progress) {
        return smooth(progress, 0.72F, 1);
    }

    private static void snow(IncursusAltarGeometry mesh, Vec3 center, double now, float joined, int flakes) {
        int color = mix(0xCEE9FF, PEARL, joined);
        for (int i = 1; i <= flakes; i++) {
            double t = (i * 0.618034 + now * (0.003 + i % 7 * 0.00056)) % 1;
            double angle = i * 2.4;
            double radius = 0.3 + (i * 37 % 97) * 0.034;
            Vec3 point = center.add(radius * Math.cos(angle) + 0.22 * Math.sin(now * 0.04 + i),
                    2.4 - 4.6 * t, radius * Math.sin(angle));
            mesh.flare(point, 0.027F + 0.007F * (i % 5), color, (float) Math.sin(t * Math.PI) * 0.91F);
        }
    }

    private static Vec3 loop(Vec3 center, int side, double angle, double time, float joined) {
        double radius = 1 - 0.80 * joined;
        double x = side * (0.68 * (1 - joined) + 0.72 * radius * Math.cos(angle));
        double z = radius * 0.59 * Math.sin(angle) * side;
        double y = radius * (0.77 * Math.sin(angle) + 0.27 * Math.cos(angle));
        double turn = 0.29 + 0.46 * Math.sin(time * 0.028);
        return center.add(x * Math.cos(turn) + z * Math.sin(turn), y, z * Math.cos(turn) - x * Math.sin(turn));
    }

    static Vec3 orbit(Vec3 center, int index, int count, double now, float progress, float trail) {
        double angle = now * 0.071 + index * Math.PI * 2 / Math.max(count, 1) - trail * 1.5;
        Vec3 start = center.add(Math.cos(angle) * 0.95, 0.13 * Math.sin(2 * angle), Math.sin(angle) * 0.95);
        double phase = now * 0.061 + (index / 2) * Math.PI + index % 2 * 0.87 - trail * 1.5;
        return start.lerp(loop(center, index % 2 == 0 ? 1 : -1, phase, now, conjunction(progress)),
                smooth(progress, 0.15F, 0.33F));
    }

    static void infusion(IncursusAltarGeometry mesh, SpiritAltarBlockEntity altar, Vec3 center, List<Vec3> sources,
                         double now, float progress, int flakes) {
        float joined = conjunction(progress);
        float dance = smooth(progress, 0.16F, 0.32F);
        snow(mesh, center, now, joined, flakes);
        for (int side = -1; side <= 1; side += 2) {
            int hue = mix(side < 0 ? GOLD : VIOLET, LILAC, smooth(progress, 0.70F, 0.94F));
            int direction = side;
            for (int part = 0; part < 4; part++) {
                double angle = now * 0.055 + part * Math.PI / 2 + side * 0.48;
                IncursusAltarGeometry.Path arc = t -> loop(center, direction, angle + t * Math.PI / 2, now, joined);
                mesh.ribbon(arc, 0, 1, 22, 0.047F, 0.29F * dance, hue);
                mesh.ribbon(arc, 0, 1, 22, 0.012F, 0.97F * dance, hue);
                mesh.flare(arc.at(1), 0.093F, hue, dance);
            }
            for (Vec3 source : sources) {
                var link = IncursusAltarGeometry.flow(source, loop(center, side, Math.PI, now, joined),
                        side * 0.39, 0.52 + side * 0.26);
                float t = (float) ((now * 0.032 + side * 0.24 + 1) % 1);
                mesh.ribbon(link, 0, 1, 32, 0.009F, 0.54F * dance, hue);
                mesh.ribbon(link, Math.max(0, t - 0.42F), t, 14, 0.027F, dance, hue);
                mesh.flare(link.at(t), 0.12F, hue, dance);
            }
        }
        int index = 0;
        int count = altar.spiritInventory.getFilledSlotCount();
        for (int slot = 0; slot < altar.spiritInventory.getSlots(); slot++) {
            if (altar.spiritInventory.getStackInSlot(slot).getItem() instanceof SpiritShardItem shard) {
                int i = index++;
                int hue = mix(shard.getSpirit().getPrimaryColor().getRGB(), i % 2 == 0 ? VIOLET : GOLD, dance);
                hue = mix(hue, LILAC, joined);
                IncursusAltarGeometry.Path path = t -> orbit(center, i, count, now, progress, 1 - t);
                mesh.ribbon(path, 0, 1, 24, 0.049F, 0.78F, hue);
                mesh.flare(path.at(1), 0.23F, hue, 0.87F);
            }
        }
        mesh.flare(center, 0.38F + 0.86F * joined, LILAC, 0.13F + joined * 0.83F);
        mesh.flare(center, 0.59F, PEARL, joined * joined);
    }

    static void birth(IncursusAltarGeometry mesh, Vec3 center, List<Vec3> sources, double now, float age, int flakes) {
        snow(mesh, center, now, 1, flakes);
        mesh.flare(center, 1.4F - age * 0.09F, PEARL, 0.92F);
        mesh.flare(center, 0.87F, LILAC, 0.26F);
        for (Vec3 source : sources) {
            mesh.flare(source, 0.42F, LILAC, 1 - age / 24);
        }
    }

    static void material(IncursusAltarGeometry mesh, Vec3 source, Vec3 center, float age) {
        var path = IncursusAltarGeometry.flow(source, center, 0.18, 0.55);
        float t = Math.min(1, age / 10);
        mesh.ribbon(path, Math.max(0, age / 10 - 0.65F), t, 22, 0.035F, 0.93F, PEARL);
        mesh.flare(path.at(t), 0.19F + 0.06F * Math.max(0, age - 10), PEARL, Math.min(1, (15 - age) / 5));
    }

    private LoverAltarEffects() {}
}
