package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.brahypno.maledict.registry.MaledictBlocks;

import java.util.ArrayList;

public final class SwampMushroomPatchFeature extends Feature<NoneFeatureConfiguration> {
    public SwampMushroomPatchFeature() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        var level = context.level();
        var random = context.random();
        var origin = context.origin();
        var mushroom = MaledictBlocks.WITHERLIGHT_MUSHROOM.get().defaultBlockState();
        for (int attempt = 0; attempt < 12; attempt++) {
            var center = RealmFeatureGround.surface(level, origin.getX() + random.nextInt(9) - 4,
                    origin.getZ() + random.nextInt(9) - 4);
            if (!waterline(level, center) || !mushroom.canSurvive(level, center)) continue;
            if (BlockPos.betweenClosedStream(center.offset(-5, -2, -5), center.offset(5, 2, 5))
                    .anyMatch(pos -> level.getBlockState(pos).is(mushroom.getBlock()))) continue;

            var neighbors = new ArrayList<BlockPos>();
            for (var column : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 0, 2))) {
                int distance = column.distManhattan(center);
                if (distance == 0 || distance > 2) continue;
                var pos = RealmFeatureGround.surface(level, column.getX(), column.getZ());
                if (Math.abs(pos.getY() - center.getY()) <= 1 && waterline(level, pos) && mushroom.canSurvive(level, pos)) {
                    neighbors.add(pos);
                }
            }
            if (neighbors.isEmpty()) continue;
            level.setBlock(center, mushroom, Block.UPDATE_CLIENTS);
            int additional = Math.min(neighbors.size(), 1 + random.nextInt(3));
            for (int i = 0; i < additional; i++) {
                level.setBlock(neighbors.remove(random.nextInt(neighbors.size())), mushroom, Block.UPDATE_CLIENTS);
            }
            return true;
        }
        return false;
    }

    private static boolean waterline(WorldGenLevel level, BlockPos pos) {
        return RealmFeatureGround.dryGround(level, pos) && RealmFeatureGround.waterNearby(level, pos, 1);
    }
}
