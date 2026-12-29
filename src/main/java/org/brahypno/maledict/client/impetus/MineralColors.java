package org.brahypno.maledict.client.impetus;

import com.sammy.malum.registry.common.item.ItemRegistry;
import com.sammy.malum.registry.common.item.tabs.CreativeTabRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.common.impetus.MineralDefinition;
import org.brahypno.maledict.common.impetus.Minerals;
import org.brahypno.maledict.registry.MaledictRecipeTypes;

import java.util.*;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = "maledict", value = Dist.CLIENT)
public final class MineralColors {
    private static final List<Integer> GRAY = List.of(0x241f32, 0x50495e, 0x887f94, 0xbdb7c8, 0xf5f1ff);
    private static final Map<ResourceLocation, List<Integer>> colors = new HashMap<>();
    private static final Set<ResourceLocation> custom = new HashSet<>();
    private static final Set<ResourceLocation> nativeForms = new HashSet<>();
    private static final Map<ResourceLocation, RenderType> layers = new HashMap<>();
    private static final Map<ResourceLocation, Map<ResourceLocation, BakedModel>> variants = new HashMap<>();

    private static void clear() {
        colors.clear();
        layers.clear();
        variants.clear();
    }

    @SubscribeEvent
    public static void recipes(RecipesUpdatedEvent event) {
        Minerals.visible = event.getRecipeManager().getAllRecipesFor(MaledictRecipeTypes.MINERAL.get()).stream()
                .collect(Collectors.toUnmodifiableMap(MineralDefinition::material, d -> d));
        clear();
        // A data-pack reload can change variants while feature flags and registry access remain identical.
        var mc = Minecraft.getInstance();
        if (mc.level != null && mc.player != null) {
            var params = new CreativeModeTab.ItemDisplayParameters(mc.level.enabledFeatures(),
                    mc.player.canUseGameMasterBlocks(), mc.level.registryAccess());
            CreativeTabRegistry.METALLURGY.get().buildContents(params);
            CreativeModeTabs.searchTab().buildContents(params);
        }
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        Minerals.visible = Map.of();
        clear();
    }

    private static ResourceLocation model(ResourceLocation form, ResourceLocation material) {
        return form.withPath("item/impetus/" + material.getNamespace() + "/" + material.getPath() + "/" + form.getPath());
    }

    @Mod.EventBusSubscriber(modid = "maledict", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Models {
        @SubscribeEvent
        public static void shaders(RegisterShadersEvent event) {
            MineralRender.register(event);
        }

        @SubscribeEvent
        public static void extra(ModelEvent.RegisterAdditional event) {
            custom.clear();
            Minecraft.getInstance().getResourceManager().listResources("models/item/impetus",
                    id -> id.getNamespace().equals("maledict") && id.getPath().endsWith(".json")).keySet().forEach(id -> {
                var location = id.withPath(id.getPath().substring(7, id.getPath().length() - 5));
                custom.add(location);
                event.register(location);
            });
        }

        @SubscribeEvent
        public static void bake(ModelEvent.ModifyBakingResult event) {
            clear();
            nativeForms.clear();
            var replacements = new HashMap<ResourceLocation, BakedModel>();
            for (var key : custom) {
                var replacement = event.getModels().get(key);
                if (replacement != null) replacements.put(key, replacement);
            }
            for (var form : Minerals.FORMS) {
                var key = new ModelResourceLocation(form.getId(), "inventory");
                var source = form == Minerals.WHOLE ? ItemRegistry.IRON_IMPETUS.getId()
                        : form == Minerals.CRACKED ? ItemRegistry.CRACKED_IRON_IMPETUS.getId() : ItemRegistry.IRON_NODE.getId();
                var nativeModel = event.getModels().get(new ModelResourceLocation(source, "inventory"));
                if (nativeModel != null && !nativeModel.isCustomRenderer()
                        && !nativeModel.getParticleIcon().contents().name().equals(MissingTextureAtlasSprite.getLocation()))
                    nativeForms.add(form.getId());
                event.getModels().computeIfPresent(key, (k, base) -> new BakedModelWrapper<BakedModel>(base) {
                    private final ItemOverrides overrides = new ItemOverrides() {
                        @Override public BakedModel resolve(BakedModel baked, ItemStack stack, ClientLevel level,
                                                            LivingEntity entity, int seed) {
                            var id = Minerals.material(stack);
                            var definition = id == null ? null : Minerals.visible.get(id);
                            if (definition == null) return base;
                            if (!replacements.isEmpty()) {
                                var replacement = replacements.get(model(form.getId(), id));
                                if (replacement != null) return replacement;
                            }
                            if (!nativeForms.contains(form.getId()) || !MineralRender.available())
                                return base;
                            var byMaterial = variants.computeIfAbsent(form.getId(), f -> new HashMap<>());
                            return byMaterial.computeIfAbsent(id, material -> {
                                var layer = layers.computeIfAbsent(material, m -> MineralRender.layer(palette(definition)));
                                return MineralRender.wrap(nativeModel, layer);
                            });
                        }
                    };
                    @Override public ItemOverrides getOverrides() { return overrides; }
                });
            }
        }

        @SubscribeEvent
        public static void tint(RegisterColorHandlersEvent.Item event) {
            for (var form : Minerals.FORMS) event.register((stack, layer) -> {
                if (layer < 0 || layer >= GRAY.size()) return -1;
                var id = Minerals.material(stack);
                var definition = id == null ? null : Minerals.visible.get(id);
                if (definition == null) return GRAY.get(layer);
                // Generated item models tint layer zero. Leave the vertices white for the palette shader.
                if (MineralRender.available() && nativeForms.contains(form.getId())) return -1;
                if (!custom.isEmpty() && custom.contains(model(form.getId(), id))) return -1;
                return palette(definition).get(layer);
            }, form.get());
        }
    }

    private static List<Integer> samples(ItemStack stack) {
        var mc = Minecraft.getInstance();
        var baked = mc.getItemRenderer().getModel(stack, mc.level, null, 0);
        var sprites = baked.getQuads(null, null, RandomSource.create(1)).stream()
                .map(q -> q.getSprite()).distinct().toList();
        if (sprites.isEmpty()) sprites = List.of(baked.getParticleIcon());
        var pixels = new ArrayList<Integer>();
        for (var sprite : sprites) {
            if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) continue;
            int w = sprite.contents().width(), h = sprite.contents().height();
            int step = Math.max(1, Math.max(w, h) / 64);
            for (int y = 0; y < h; y += step) for (int x = 0; x < w; x += step) {
                int abgr = sprite.getPixelRGBA(0, x, y);
                if ((abgr >>> 24) >= 128) pixels.add(Integer.reverseBytes(abgr) >>> 8);
            }
        }
        pixels.sort(Comparator.comparingInt(MineralColors::luma));
        return pixels;
    }

    private static List<Integer> palette(MineralDefinition definition) {
        if (!definition.palette().isEmpty()) return definition.palette();
        return colors.computeIfAbsent(definition.material(), key -> sample(definition));
    }

    private static List<Integer> sample(MineralDefinition definition) {
        try {
            var pixels = samples(new ItemStack(definition.product()));
            if (pixels.isEmpty()) return GRAY;
            // Average narrow quantile bands, ignoring isolated highlights and transparent edges.
            var shades = new ArrayList<Integer>();
            for (int i = 0; i < 5; i++) {
                int center = (int) ((0.08 + i * 0.21) * pixels.size());
                int radius = pixels.size() / 16;
                var band = pixels.subList(Math.max(0, center - radius), Math.min(pixels.size(), center + radius + 1));
                int color = 0;
                for (int shift : new int[]{16, 8, 0}) {
                    double mean = band.stream().mapToInt(p -> (p >> shift) & 255).average().orElseThrow();
                    // Keep chromatic outlines on dark ores and distinct bevels on very pale ingots.
                    double tone = switch (i) {
                        case 0 -> mean * 0.36 + (shift == 0 ? 34 : 17);
                        case 1 -> mean * 0.59 + (shift == 0 ? 35 : 21);
                        case 2 -> mean * 0.80 + 33;
                        case 3 -> mean * 0.68 + 81;
                        default -> mean * 0.42 + 147;
                    };
                    color |= (int) tone << shift;
                }
                shades.add(color);
            }
            return shades;
        } catch (RuntimeException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Cannot sample mineral {}", definition.material(), e);
            return GRAY;
        }
    }

    private static int luma(int rgb) {
        return 3 * (rgb >> 16) + 6 * ((rgb >> 8) & 255) + (rgb & 255);
    }
}
