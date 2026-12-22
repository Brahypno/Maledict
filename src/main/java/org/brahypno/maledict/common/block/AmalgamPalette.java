package org.brahypno.maledict.common.block;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.BuiltInRegistries;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.brahypno.maledict.network.AmalgamPalettePacket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@EventBusSubscriber(modid = Maledict.MODID)
public final class AmalgamPalette extends SavedData {
    private static final String INGOTS = "ingots/";
    private static volatile List<String> displayNames = List.of();
    private final List<String> metals = new ArrayList<>(List.of(""));

    // Zero is the fallback. Keep assigned IDs stable when the installed mod set changes.
    public static AmalgamPalette load(CompoundTag tag) {
        var palette = new AmalgamPalette();
        var entries = tag.getList("Metals", Tag.TAG_STRING);
        for (int i = 0; i < entries.size() && palette.metals.size() < AmalgamBlock.CAPACITY; i++) {
            palette.metals.add(entries.getString(i));
        }
        return palette;
    }

    @Override
    public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        metals.stream().skip(1).map(StringTag::valueOf).forEach(entries::add);
        tag.put("Metals", entries);
        return tag;
    }

    private static AmalgamPalette get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(AmalgamPalette::new, (tag, provider) -> load(tag)), "maledict_amalgam");
    }

    public static int id(ServerLevel level, String metal) {
        return Math.max(0, get(level.getServer()).metals.indexOf(metal));
    }

    public static void setDisplayNames(List<String> names) {
        displayNames = List.copyOf(names);
    }

    public static String name(int id) {
        var names = displayNames;
        return id > 0 && id < names.size() ? names.get(id) : "";
    }

    // Forge includes ceramic bricks in its ingot hierarchy.
    private static boolean hasMetal(String key) {
        return !key.isEmpty() && !key.equals("brick") && !key.equals("nether_brick") && !ingots(key).isEmpty();
    }

    static String metal(Stream<ResourceLocation> tags, String prefix) {
        return tags.filter(key -> key.getNamespace().equals("c") && key.getPath().startsWith(prefix))
                .map(key -> key.getPath().substring(prefix.length()))
                .filter(AmalgamPalette::hasMetal)
                .min(String::compareTo).orElse("");
    }

    static String ingot(Item item) {
        return metal(item.builtInRegistryHolder().tags().map(TagKey::location), INGOTS);
    }

    private static java.util.List<Item> ingots(String metal) {
        return BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath("c", INGOTS + metal))).stream().flatMap(set -> set.stream()).map(net.minecraft.core.Holder::value).toList();
    }

    private static boolean canProduceAmalgam(String metal) {
        if (ingots(metal).stream().anyMatch(item ->
                !item.builtInRegistryHolder().is(MaledictTags.AMALGAMATION_BLACKLIST_ITEMS))) return true;

        // A data pack can blacklist ingots while still allowing the corresponding storage blocks.
        var blocks = TagKey.create(Registries.BLOCK,
                ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/" + metal));
        return BuiltInRegistries.BLOCK.getTag(blocks).stream().flatMap(set -> set.stream()).map(net.minecraft.core.Holder::value)
                .anyMatch(block -> !block.defaultBlockState().is(MaledictTags.AMALGAMATION_BLACKLIST_BLOCKS));
    }

    private void refresh() {
        BuiltInRegistries.ITEM.getTagNames().map(TagKey::location)
                .filter(id -> id.getNamespace().equals("c") && id.getPath().startsWith(INGOTS))
                .map(id -> id.getPath().substring(INGOTS.length()))
                .filter(key -> !metals.contains(key) && hasMetal(key) && canProduceAmalgam(key))
                .sorted().limit(AmalgamBlock.CAPACITY - metals.size()).forEach(key -> {
                    metals.add(key);
                    setDirty();
                });
        setDisplayNames(metals);
    }

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        get(event.getServer()).refresh();
    }

    @SubscribeEvent
    public static void sync(OnDatapackSyncEvent event) {
        var palette = get(event.getPlayerList().getServer());
        palette.refresh();
        var samples = palette.metals.stream().map(key -> key.isEmpty() ? Items.AIR :
                ingots(key).stream().min(Comparator.comparing(Item::getDescriptionId))
                        .orElse(Items.AIR)).toList();
        var packet = new AmalgamPalettePacket(List.copyOf(palette.metals), samples);
        event.getRelevantPlayers().forEach(player -> net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, packet));
    }
}
