package org.brahypno.maledict.common.item.weapon.cankerbringer;

import com.sammy.malum.registry.common.recipe.MalumRecipeTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 孳疮者爆炸的余波：爆炸半径内没被这次爆炸炸掉的方块，各自沿 Malum 的嬗变树推进一级。
 *
 * <p>判定口径是「爆炸半径内、本次没被炸掉的方块」：爆炸本身照常按原版结算拆方块，被拆掉的方块
 * 此时已是空气，自然不会进入这里；留下的方块查 {@code malum:spirit_transmutation} 配方，
 * 有配方就换成下一级方块并保留同类属性，没有配方就原样跳过。每次爆炸各结算一次，所以同一片
 * 地形在 4–7 次连爆中可以被连续推进多级，最终烂成污秽土/腐枯物。
 */
public final class CankerScar {

    /**
     * 对以 {@code center} 为中心、{@code radius} 为半径的球内幸存方块各推进一级。
     */
    public static void scar(Level level, BlockPos center, float radius) {
        int reach = Mth.ceil(radius);
        double radiusSqr = (double) radius * radius;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, -reach, -reach),
                                                   center.offset(reach, reach, reach))) {
            if (pos.distSqr(center) > radiusSqr) {
                continue;
            }
            transmute(level, pos.immutable());
        }
    }

    private static void transmute(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.hasBlockEntity() || !state.getFluidState().isEmpty()) {
            return;
        }
        Item input = state.getBlock().asItem();
        if (input == Items.AIR) {
            return;
        }
        var match = level.getRecipeManager().getRecipeFor(MalumRecipeTypes.UNCHAINED_TRANSMUTATION.get(),
                new SingleRecipeInput(new ItemStack(input)), level);
        var recipe = match.map(net.minecraft.world.item.crafting.RecipeHolder::value).orElse(null);
        if (recipe == null || !(recipe.output.getItem() instanceof BlockItem nextBlock)) {
            return;
        }
        BlockState next = nextBlock.getBlock().withPropertiesOf(state);
        level.setBlock(pos, next, Block.UPDATE_ALL);
        level.levelEvent(2001, pos, Block.getId(next));
    }

    private CankerScar() {
    }
}
