package org.brahypno.maledict.client.item.glint;

import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.NeoForgeRenderTypes;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Set;

@EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class VoidGlint {
    private static final String PREVIEW_TAG = "maledict:void_glint";
    private static final ResourceLocation SHADER_ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "void_glint");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final VertexFormat FORMAT = VertexFormat.builder()
            .add("Position", VertexFormatElement.POSITION)
            .add("Color", VertexFormatElement.COLOR)
            .add("UV0", VertexFormatElement.UV0)
            .add("UV1", VertexFormatElement.UV1)
            .add("UV2", VertexFormatElement.UV2).build();
    private static ShaderInstance shader;

    @SubscribeEvent
    public static void registerShader(RegisterShadersEvent event) {
        try {
            ShaderInstance loaded = new ShaderInstance(event.getResourceProvider(), SHADER_ID, FORMAT);
            if (loaded.getVertexProgram() == null || loaded.getFragmentProgram() == null) {
                loaded.close();
                shader = null;
                LOGGER.error("Void Glint shader did not compile. Using the standard item glint path.");
                return;
            }
            event.registerShader(loaded, instance -> shader = instance);
        } catch (IOException exception) {
            shader = null;
            LOGGER.error("Void Glint shader failed to load. Using the standard item glint path.", exception);
        }
    }

    @Nullable
    public static VertexConsumer tryBuffer(ItemStack stack, MultiBufferSource buffers, RenderType base) {
        if (!isEnabled(stack) || shader == null || !BlockAtlasTypes.ITEM_LAYERS.contains(base)) {
            return null;
        }

        // These sources have separate builders for the base and overlay, even when the base uses the shared builder.
        RenderBuffers standard = Minecraft.getInstance().renderBuffers();
        if (buffers != standard.bufferSource() && buffers != standard.outlineBufferSource()) {
            return null;
        }
        RenderType glint = base == Sheets.translucentItemSheet() ? GlintState.ITEM_ENTITY : GlintState.MAIN;
        VertexConsumer overlay = buffers.getBuffer(glint);
        return new VoidGlintVertexConsumer(buffers.getBuffer(base), overlay);
    }

    private static boolean isEnabled(ItemStack stack) {
        if (stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean(PREVIEW_TAG))
            return true;
        return EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet().stream()
                .anyMatch(enchantment -> enchantment.is(MaledictTags.VOID_GLINT));
    }

    @SubscribeEvent
    public static void registerBuffers(RegisterRenderBuffersEvent event) {
        event.registerRenderBuffer(GlintState.MAIN);
        event.registerRenderBuffer(GlintState.ITEM_ENTITY);
    }
    public static void endBatch(MultiBufferSource.BufferSource buffers) {
        buffers.endBatch(GlintState.MAIN);
        buffers.endBatch(GlintState.ITEM_ENTITY);
    }

    private static ShaderInstance shaderForDraw() {
        // A real-time phase keeps the preview moving in paused menus and wraps on a full turn.
        float phase = (float) (Util.getMillis() % 60_000L * (Math.PI * 2.0 / 60_000.0));
        shader.safeGetUniform("GlintPhase").set(phase);
        return shader;
    }


    // Forge subscribes this class before registries are populated. Resolve Sheets on first use in the renderer.
    private static final class BlockAtlasTypes {
        private static final Set<RenderType> ITEM_LAYERS = Set.of(
                Sheets.cutoutBlockSheet(), Sheets.translucentCullBlockSheet(), Sheets.translucentItemSheet(),
                NeoForgeRenderTypes.ITEM_LAYERED_SOLID.get(), NeoForgeRenderTypes.ITEM_LAYERED_CUTOUT.get(),
                NeoForgeRenderTypes.ITEM_LAYERED_CUTOUT_MIPPED.get(), NeoForgeRenderTypes.ITEM_LAYERED_TRANSLUCENT.get(),
                NeoForgeRenderTypes.ITEM_UNSORTED_TRANSLUCENT.get(), NeoForgeRenderTypes.ITEM_UNLIT_TRANSLUCENT.get(),
                NeoForgeRenderTypes.ITEM_UNSORTED_UNLIT_TRANSLUCENT.get());
    }

    // Registering the event subscriber must not initialize RenderStateShard during mod loading.
    private static final class GlintState extends RenderStateShard {
        private static final ShaderStateShard SHADER_STATE = new ShaderStateShard(VoidGlint::shaderForDraw);
        private static final RenderType MAIN = overlay("maledict_void_glint", MAIN_TARGET);
        private static final RenderType ITEM_ENTITY = overlay("maledict_void_glint_item_entity", ITEM_ENTITY_TARGET);

        private static RenderType overlay(String name, OutputStateShard target) {
            return RenderType.create(name, FORMAT, VertexFormat.Mode.QUADS, 256, false, false,
                    RenderType.CompositeState.builder()
                            .setShaderState(SHADER_STATE)
                            .setTextureState(BLOCK_SHEET)
                            .setOutputState(target)
                            .setDepthTestState(EQUAL_DEPTH_TEST)
                            .setWriteMaskState(COLOR_WRITE)
                            .setCullState(NO_CULL)
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .createCompositeState(false));
        }

        private GlintState() {
            super("maledict_void_glint", () -> {}, () -> {});
        }
    }

    private VoidGlint() {}
}
