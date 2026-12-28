package org.brahypno.maledict.common.realm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Locale;

/** Declaration order gives priority when more than one torch touches a crystal. */
public enum CrystalFire implements StringRepresentable {
    TORCH(Items.TORCH, Blocks.TORCH, Blocks.WALL_TORCH, "_lamp", "_torchlit", "_lamp", "含灯", "Torchlit "),
    SOUL(Items.SOUL_TORCH, Blocks.SOUL_TORCH, Blocks.SOUL_WALL_TORCH, "_soul_lamp", "_lit", "_lit", "含魂灯", "Soul-lit ");

    public final Item item;
    private final Block standing;
    private final Block wall;
    public final String suffix;
    public final String facet;
    public final String cluster;
    public final String zh;
    public final String en;

    CrystalFire(Item item, Block standing, Block wall, String suffix, String facet, String cluster, String zh, String en) {
        this.item = item;
        this.standing = standing;
        this.wall = wall;
        this.suffix = suffix;
        this.facet = facet;
        this.cluster = cluster;
        this.zh = zh;
        this.en = en;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    static CrystalFire nearby(Level level, BlockPos pos) {
        CrystalFire best = null;
        for (var side : Direction.values()) {
            var state = level.getBlockState(pos.relative(side));
            for (var fire : values()) {
                if (fire == best) break;
                if (state.is(fire.standing) || state.is(fire.wall)) {
                    best = fire;
                    if (best.ordinal() == 0) return best;
                    break;
                }
            }
        }
        return best;
    }
}
