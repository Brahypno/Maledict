package org.brahypno.maledict.registry;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.block.MercurialRemnantBlock;

import java.util.function.Consumer;

public final class MaledictFluids {
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Maledict.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Maledict.MODID);

    private static final RegistryObject<FluidType> REMNANT_TYPE = TYPES.register("mercurial_remnant",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.maledict.mercurial_remnant").rarity(Rarity.RARE)
                    .canPushEntity(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)) {
                @Override
                public void setItemMovement(ItemEntity entity) {
                    super.setItemMovement(entity);
                    MercurialRemnantBlock.immerse(entity);
                }

                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        private final ResourceLocation surface = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "block/mercurial_remnant");
                        // The liquid renderer samples only half the sprite width and height on side faces.
                        private final ResourceLocation side = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "block/mercurial_remnant_side");

                        @Override
                        public ResourceLocation getStillTexture() {
                            return surface;
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return side;
                        }
                    });
                }
            });

    public static final RegistryObject<ForgeFlowingFluid.Source> MERCURIAL_REMNANT =
            FLUIDS.register("mercurial_remnant", MercurialRemnant::new);

    private static final class MercurialRemnant extends ForgeFlowingFluid.Source {
        MercurialRemnant() {
            super(new Properties(REMNANT_TYPE, MERCURIAL_REMNANT, MERCURIAL_REMNANT)
                    .block(MaledictBlocks.MERCURIAL_REMNANT).bucket(MaledictItems.MERCURIAL_REMNANT_BUCKET));
        }

        @Override
        public FluidState getFlowing(int amount, boolean falling) {
            // LiquidBlock also asks for partial and falling states when filling its cache.
            return defaultFluidState();
        }

        @Override
        public void tick(Level level, BlockPos pos, FluidState state) {
            // Neighbour updates still schedule fluid ticks, but the remnant never spreads.
        }

        @Override
        public Vec3 getFlow(BlockGetter level, BlockPos pos, FluidState state) {
            return Vec3.ZERO;
        }
    }
}
