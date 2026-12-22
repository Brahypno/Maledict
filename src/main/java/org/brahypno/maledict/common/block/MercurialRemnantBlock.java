package org.brahypno.maledict.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.brahypno.maledict.common.MaledictTags;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

public final class MercurialRemnantBlock extends LiquidBlock {
    private static final int INGOT_TICKS = 40;
    private static final int VAPOR_RADIUS = 3;

    private record Immersion(int lastTick, int ticks) {}
    private static final Map<ItemEntity, Immersion> IMMERSIONS = new WeakHashMap<>();

    public MercurialRemnantBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(state, level, pos, oldState, moving);
        if (level instanceof ServerLevel server) {
            server.scheduleTick(pos, this, 20);
            Amalgamation.source(server, pos);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moving) {
        super.neighborChanged(state, level, pos, neighbor, from, moving);
        if (level instanceof ServerLevel server && pos.distManhattan(from) == 1) {
            Amalgamation.changed(server, from);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (level instanceof ServerLevel server && !next.is(this)) Amalgamation.removeSource(server, pos);
        super.onRemove(state, level, pos, next, moving);
    }

    public static void immerse(ItemEntity entity) {
        if (!(entity.level() instanceof ServerLevel server)) return;
        ItemStack stack = entity.getItem();
        if (!stack.is(Tags.Items.INGOTS) || stack.is(MaledictTags.AMALGAMATION_BLACKLIST_ITEMS)
                || stack.is(net.minecraft.world.item.Items.BRICK) || stack.is(net.minecraft.world.item.Items.NETHER_BRICK)) {
            IMMERSIONS.remove(entity);
            return;
        }
        Immersion last = IMMERSIONS.get(entity);
        int ticks = last != null && last.lastTick() == entity.tickCount - 1 ? last.ticks() + 1 : 1;
        if (ticks >= INGOT_TICKS) {
            int slot = AmalgamPalette.id(server, AmalgamPalette.ingot(stack.getItem()));
            entity.setItem(AmalgamBlock.stack(slot, stack.getCount()));
            IMMERSIONS.remove(entity);
        } else {
            IMMERSIONS.put(entity, new Immersion(entity.tickCount, ticks));
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 20);
        // Scheduled ticks survive chunk reloads, unlike transient contact timers.
        Amalgamation.source(level, pos);
        boolean exposed = level.isEmptyBlock(pos.above());
        double surface = pos.getY() + state.getFluidState().getHeight(level, pos);
        AABB liquid = new AABB(pos).setMaxY(surface);
        Vec3 center = Vec3.atBottomCenterOf(pos).with(Direction.Axis.Y, surface);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, exposed ? liquid.inflate(VAPOR_RADIUS) : liquid)) {
            boolean immersed = liquid.intersects(entity.getBoundingBox());
            if (immersed || exposed && entity.getBoundingBox().distanceToSqr(center) <= VAPOR_RADIUS * VAPOR_RADIUS) {
                entity.addEffect(new MobEffectInstance(MobEffects.POISON, 100, immersed ? 1 : 0));
            }
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.isEmptyBlock(pos.above()) && random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + random.nextDouble(), pos.getY() + 0.9,
                    pos.getZ() + random.nextDouble(), 0, 0.035, 0);
        }
    }
}
