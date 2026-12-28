package org.brahypno.maledict.registry;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.common.realm.CrystalFire;
import org.brahypno.maledict.common.realm.CrystalForm;
import org.brahypno.maledict.common.realm.CrystalSpecimen;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.block.MnemonicObeliskBlockEntity;
import org.brahypno.maledict.common.block.SoulwoodObeliskBlockEntity;
import org.brahypno.maledict.common.ritual.offering.OfferingPedestal;

public final class MaledictBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Maledict.MODID);

    public static final RegistryObject<BlockEntityType<MnemonicObeliskBlockEntity>> MNEMONIC_OBELISK =
            BLOCK_ENTITY_TYPES.register("mnemonic_obelisk", () -> BlockEntityType.Builder.of(
                    MnemonicObeliskBlockEntity::new, MaledictBlocks.MNEMONIC_OBELISK.get()).build(null));

    public static final RegistryObject<BlockEntityType<SoulwoodObeliskBlockEntity>> SOULWOOD_OBELISK =
            BLOCK_ENTITY_TYPES.register("soulwood_obelisk", () -> BlockEntityType.Builder.of(
                    SoulwoodObeliskBlockEntity::new, MaledictBlocks.SOULWOOD_OBELISK.get()).build(null));

    public static final RegistryObject<BlockEntityType<org.brahypno.maledict.common.beacon.BlightedBeacon>> BLIGHTED_BEACON =
            BLOCK_ENTITY_TYPES.register("blighted_beacon", () -> BlockEntityType.Builder.of(
                    org.brahypno.maledict.common.beacon.BlightedBeacon::new, MaledictBlocks.BLIGHTED_BEACON.get()).build(null));

    public static final RegistryObject<BlockEntityType<OfferingPedestal>> OFFERING_PEDESTAL =
            BLOCK_ENTITY_TYPES.register("offering_pedestal", () -> BlockEntityType.Builder.of(
                    OfferingPedestal::new, MaledictBlocks.OFFERING_PEDESTAL.get()).build(null));

    public static final RegistryObject<BlockEntityType<CrystalSpecimen>> CRYSTAL_SPECIMEN =
            BLOCK_ENTITY_TYPES.register("crystal_specimen", () -> {
                var blocks = new java.util.ArrayList<net.minecraft.world.level.block.Block>();
                blocks.add(CrystalForm.SPECIMEN.block());
                for (var fire : CrystalFire.values()) blocks.add(CrystalForm.SPECIMEN.lamp(fire));
                return BlockEntityType.Builder.of(CrystalSpecimen::new,
                        blocks.toArray(net.minecraft.world.level.block.Block[]::new)).build(null);
            });

    private MaledictBlockEntities() {
    }
}
