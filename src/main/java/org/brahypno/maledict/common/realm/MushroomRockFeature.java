package org.brahypno.maledict.common.realm;

import com.sammy.malum.registry.common.block.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

public final class MushroomRockFeature extends Feature<NoneFeatureConfiguration> {
    public MushroomRockFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var random = context.random();
        var origin = context.origin();
        var base = RealmFeatureGround.surface(level, origin.getX(), origin.getZ());
        if (!level.getBiome(base).is(BlightedRealm.DESERT)) return false;
        var formation = new AridRockFormation(level, base, BlightedRealm.DESERT);
        var rock = BlockRegistry.TAINTED_ROCK.get().defaultBlockState();
        var sandstone = MaledictBlocks.BLIGHTED_SANDSTONE.get().defaultBlockState();
        int stemHeight = 7 + random.nextInt(5);
        var longAxis = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        var shortAxis = longAxis.getClockWise();
        double phase = random.nextDouble() * Math.PI * 2;
        double neckLength = 1.8 + random.nextDouble() * 1.7;
        double neckWidth = neckLength * (0.72 + random.nextDouble() * 0.29);
        int leanAlong = random.nextInt(3) - 1;
        int leanAcross = random.nextInt(3) - 1;
        var footprint = formation.layer(base, longAxis, neckLength + 2.2, neckWidth + 1.6, phase, rock);
        if (!formation.anchor(footprint, rock)) return false;

        for (int y = 1; y < stemHeight; y++) {
            double footing = Math.max(0, 1 - y / 5.0);
            double flare = Math.max(0, (y - stemHeight + 4) / 4.0);
            double progress = (double) y / stemHeight;
            var center = base.above(y).relative(longAxis, (int) Math.round(leanAlong * progress))
                    .relative(shortAxis, (int) Math.round(leanAcross * progress));
            formation.layer(center, longAxis, neckLength + 2.2 * footing + 1.8 * flare,
                    neckWidth + 1.6 * footing + 1.4 * flare, phase + y * 0.13, rock);
        }
        double capLength = 8.7 + random.nextDouble() * 2.5;
        double capWidth = capLength * (0.66 + random.nextDouble() * 0.13);
        var capCenter = base.above(stemHeight).relative(longAxis, random.nextInt(5) - 2)
                .relative(shortAxis, random.nextInt(5) - 2);
        addCap(formation, capCenter, longAxis, capLength, capWidth, phase, rock, sandstone);
        return formation.place();
    }

    private static void addCap(AridRockFormation formation, BlockPos center, Direction along, double length,
                               double width, double phase, BlockState rock, BlockState sandstone) {
        var across = along.getClockWise();
        int alongLimit = (int) (length * 1.20);
        int acrossLimit = (int) (width * 1.20);
        for (int u = -alongLimit; u <= alongLimit; u++) {
            for (int v = -acrossLimit; v <= acrossLimit; v++) {
                double x = u / length;
                double z = v / width;
                double angle = Math.atan2(z, x);
                // Broad lobes and shorter notches keep the rim from reading as a stack of concentric shelves.
                double rim = 1 + 0.09 * Math.cos(3 * angle + phase) + 0.07 * Math.sin(5 * angle - phase)
                        + 0.04 * Math.cos(9 * angle + 2 * phase);
                double distance = Math.hypot(x, z) / rim;
                if (distance > 1) continue;

                double rimHeight = Math.sin(0.32 * u + 0.53 * v + phase);
                int bottom = Math.max(0, (int) (distance * distance * (2.7 + rimHeight)));
                int top = 7 - (int) Math.round(distance * distance * (2.5 - rimHeight));
                int seam = 3 + (int) Math.round(Math.sin(0.23 * u - 0.19 * v + phase));
                var column = center.relative(along, u).relative(across, v);
                for (int y = bottom; y <= top; y++) {
                    boolean dark = y == 0 || y == seam && Math.cos(0.29 * u + 0.36 * v - phase) > -0.45;
                    formation.add(column.above(y), dark ? rock : sandstone);
                }
            }
        }
    }
}
