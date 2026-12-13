package org.brahypno.maledict.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.block.AmalgamBlock;
import org.brahypno.maledict.common.block.AmalgamPalette;
import org.brahypno.maledict.network.AmalgamPalettePacket;
import org.brahypno.maledict.registry.MaledictBlocks;
import org.brahypno.maledict.registry.MaledictItems;

@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AmalgamColors {
    private static final int SILVER = 0xB3BCCC;
    private static final int[] DEFAULT = layers(SILVER);
    private static volatile int[][] colors = {};
    private static AmalgamPalettePacket current;

    @SubscribeEvent
    public static void blocks(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> color(state.getValue(AmalgamBlock.MATERIAL), tint),
                MaledictBlocks.AMALGAM.get());
    }

    @SubscribeEvent
    public static void items(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tint) -> color(AmalgamBlock.material(stack), tint), MaledictItems.AMALGAM.get());
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> {
            if (current != null) apply(current);
        });
    }

    public static void apply(AmalgamPalettePacket packet) {
        current = packet;
        AmalgamPalette.setDisplayNames(packet.metals());
        int[][] result = new int[packet.metals().size()][];
        for (int i = 0; i < result.length; i++) {
            int metal = switch (packet.metals().get(i)) {
                case "gold" -> 0xFFD167;
                case "copper" -> 0xF49273;
                case "netherite" -> 0x716381;
                default -> sample(packet.samples().get(i));
            };
            result[i] = layers(metal);
        }
        colors = result;
        var mc = Minecraft.getInstance();
        if (mc.level != null) mc.levelRenderer.allChanged();
    }

    private static int color(int id, int tint) {
        if (tint < 0 || tint >= 3) return -1;
        int[][] palette = colors;
        return (id < palette.length ? palette[id] : DEFAULT)[tint];
    }

    private static int[] layers(int metal) {
        return new int[]{mix(metal, 0x534E73, 0.65F), mix(metal, SILVER, 0.26F), 0xF0F6FD};
    }

    private static int mix(int a, int b, float ratio) {
        return net.minecraft.util.FastColor.ARGB32.lerp(ratio, a, b) | 0xFF000000;
    }

    // Resolve the baked model once per sync/reload. Avoid texture access on chunk render threads.
    private static int sample(Item item) {
        if (item == null || item == Items.AIR) return SILVER;
        var mc = Minecraft.getInstance();
        TextureAtlasSprite sprite = mc.getItemRenderer().getModel(item.getDefaultInstance(), null, null, 0).getParticleIcon();
        if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) return SILVER;
        long red = 0, green = 0, blue = 0, total = 0;
        for (int y = 0; y < sprite.contents().height(); y++) {
            for (int x = 0; x < sprite.contents().width(); x++) {
                int abgr = sprite.getPixelRGBA(0, x, y);
                if ((abgr >>> 24) < 128) continue;
                int r = abgr & 255, g = abgr >> 8 & 255, b = abgr >> 16 & 255;
                int max = Math.max(r, Math.max(g, b));
                int min = Math.min(r, Math.min(g, b));
                if (max < 55 || min > 230) continue;
                int weight = 32 + max - min;
                red += weight * r;
                green += weight * g;
                blue += weight * b;
                total += weight;
            }
        }
        return total == 0 ? SILVER : (int)(red / total << 16 | green / total << 8 | blue / total);
    }
}
