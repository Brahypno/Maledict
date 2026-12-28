package org.brahypno.maledict.common.realm;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.Tags;
import org.brahypno.maledict.Maledict;

import javax.annotation.Nullable;

/** Only a registry kind and ID are stored. Never serialize the source entity or its inventory. */
public record CrystalPrototype(ResourceLocation id, boolean plant) implements Comparable<CrystalPrototype> {
    // The creative tab is populated from the current client's successfully baked layers.
    private static volatile java.util.List<CrystalPrototype> displayForms = java.util.List.of();

    public static void setDisplayForms(java.util.List<CrystalPrototype> forms) {
        displayForms = forms;
    }

    public static java.util.List<CrystalPrototype> displayForms() {
        return displayForms;
    }

    public static final CrystalPrototype FOX = mob(EntityType.FOX);
    public static final CrystalPrototype SLIME = mob(EntityType.SLIME);
    private static final String KEY = "CrystalPrototype";

    public static CrystalPrototype mob(EntityType<?> type) {
        return new CrystalPrototype(EntityType.getKey(type), false);
    }

    public static CrystalPrototype plant(Block block) {
        return new CrystalPrototype(BuiltInRegistries.BLOCK.getKey(block), true);
    }

    public static boolean eligible(EntityType<?> type) {
        return type.canSummon() && type.getCategory() != MobCategory.MISC && type != EntityType.PLAYER
                && !type.is(Tags.EntityTypes.BOSSES) && type != EntityType.ENDER_DRAGON && type != EntityType.WITHER;
    }

    public static boolean vegetation(Block block) {
        return block instanceof BaseCoralPlantTypeBlock || block instanceof BushBlock || block instanceof IPlantable || block instanceof GrowingPlantBlock
                || block instanceof PumpkinBlock || block == Blocks.MELON || block == Blocks.PINK_PETALS
                || block == Blocks.SPORE_BLOSSOM || block == Blocks.HANGING_ROOTS || block == Blocks.SEA_PICKLE
                || block == Blocks.BAMBOO || block == Blocks.SUGAR_CANE || block == Blocks.CACTUS
                || block == Blocks.VINE || block == Blocks.GLOW_LICHEN || block == Blocks.BIG_DRIPLEAF
                || block == Blocks.MOSS_CARPET || block == Blocks.CHORUS_FLOWER;
    }

    // A tag may redirect an unsupported renderer to a registered template, including one from another mod.
    @Nullable
    static CrystalPrototype mapped(CrystalPrototype source, java.util.stream.Stream<ResourceLocation> tags) {
        String prefix = source.plant ? "crystal_plants/" : "crystal_forms/";
        var names = tags.filter(t -> t.getNamespace().equals(Maledict.MODID) && t.getPath().startsWith(prefix))
                .map(t -> t.getPath().substring(prefix.length())).sorted().toList();
        if (names.contains("excluded")) return null;
        for (String name : names) {
            var target = ResourceLocation.tryParse(name.replaceFirst("/", ":"));
            if (target != null && (source.plant ? BuiltInRegistries.BLOCK.containsKey(target)
                    : BuiltInRegistries.ENTITY_TYPE.containsKey(target))) return new CrystalPrototype(target, source.plant);
        }
        return source;
    }

    public CrystalForm form() {
        if (equals(FOX)) return CrystalForm.FOX;
        if (equals(SLIME)) return CrystalForm.SLIME;
        return CrystalForm.SPECIMEN;
    }

    /** Server-side footprint, independent of client resources and renderer availability. */
    public int width() {
        if (plant) return 1;
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).map(t -> Math.max(1, (int) Math.ceil(t.getWidth()))).orElse(1);
    }

    public int height() {
        if (plant) return BuiltInRegistries.BLOCK.getOptional(id).filter(b -> b.defaultBlockState()
                .hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF)).isPresent() ? 2 : 1;
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).map(t -> Math.max(1, (int) Math.ceil(t.getHeight()))).orElse(1);
    }

    public Component name() {
        if (plant) return BuiltInRegistries.BLOCK.getOptional(id).map(b -> (Component) b.getName()).orElseGet(() -> Component.literal(id.toString()));
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).map(EntityType::getDescription).orElseGet(() -> Component.literal(id.toString()));
    }

    public void save(CompoundTag tag) {
        tag.putString(KEY, (plant ? "plant/" : "mob/") + id);
    }

    @Nullable
    public static CrystalPrototype read(@Nullable CompoundTag tag) {
        if (tag == null) return null;
        String value = tag.getString(KEY);
        boolean plant = value.startsWith("plant/");
        if (!plant && !value.startsWith("mob/")) return null;
        var id = ResourceLocation.tryParse(value.substring(plant ? 6 : 4));
        return id == null ? null : new CrystalPrototype(id, plant);
    }

    public ItemStack item() {
        var stack = new ItemStack(form().block());
        if (form() == CrystalForm.SPECIMEN) save(stack.getOrCreateTag());
        return stack;
    }

    @Override
    public int compareTo(CrystalPrototype other) {
        int order = id.compareTo(other.id);
        return order == 0 ? Boolean.compare(plant, other.plant) : order;
    }
}
