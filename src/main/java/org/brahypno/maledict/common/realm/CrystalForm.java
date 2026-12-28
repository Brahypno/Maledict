package org.brahypno.maledict.common.realm;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** One collectible per prototype. Preserve the original fox, slime and hollow crystal IDs. */
public enum CrystalForm {
    HOLLOW(null, "空晶", "Hollow Crystal"),
    FOX(EntityType.FOX, "晶华狐狸", "Crystallized Fox"),
    SLIME(EntityType.SLIME, "晶华史莱姆", "Crystallized Slime"),
    SPECIMEN(null, "晶华标本", "Crystallized Specimen");

    public final EntityType<?> mob;
    public final String zh;
    public final String en;
    public final TagKey<EntityType<?>> tag;
    private RegistryObject<CrystalFormBlock> base;
    private final Map<CrystalFire, RegistryObject<CrystalFormBlock>> lamps = new EnumMap<>(CrystalFire.class);

    CrystalForm(EntityType<?> mob, String zh, String en) {
        this.mob = mob;
        this.zh = zh;
        this.en = en;
        tag = mob == null ? null : TagKey.create(Registries.ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "crystal_forms/" + key()));
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static void register() {
        for (var form : values()) {
            String id = form == HOLLOW ? "hollow_crystal" : "crystallized_" + form.key();
            form.base = form.registerBlock(id, null);
            for (var fire : CrystalFire.values()) form.lamps.put(fire, form.registerBlock(id + fire.suffix, fire));
        }
    }

    private RegistryObject<CrystalFormBlock> registerBlock(String id, CrystalFire fire) {
        RegistryObject<CrystalFormBlock> block = MaledictBlocks.BLOCKS.register(id, () -> {
            if (this == SPECIMEN) return fire == null ? new CrystalFormBlock.Specimen() : new CrystalFormBlock.SpecimenLamp(fire);
            return fire == null ? new CrystalFormBlock.Rechargeable(this) : new CrystalFormBlock(this, fire);
        });
        MaledictItems.ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()) {
            @Override
            public Component getName(ItemStack stack) {
                var prototype = CrystalPrototype.read(stack.getTag());
                if (CrystalForm.this != SPECIMEN || prototype == null) return super.getName(stack);
                return Component.translatable(getDescriptionId() + ".named", prototype.name());
            }
        });
        return block;
    }

    public CrystalFormBlock block() {
        return base.get();
    }

    public CrystalFormBlock lamp(CrystalFire fire) {
        return lamps.get(fire).get();
    }

    VoxelShape shape() {
        return switch (this) {
            case HOLLOW -> Block.box(2, 0, 2, 14, 12, 14);
            case FOX -> Block.box(1, 0, 1, 15, 12.5, 15);
            default -> Block.box(1, 0, 1, 15, 14, 15);
        };
    }
}
