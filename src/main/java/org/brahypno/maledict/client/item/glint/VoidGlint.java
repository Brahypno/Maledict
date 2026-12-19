package org.brahypno.maledict.client.item.glint;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ForgeRenderTypes;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.tags.ITag;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class VoidGlint {
    private static final String PREVIEW_TAG = "maledict:void_glint";
    private static final ResourceLocation SHADER_ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "void_glint");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final VertexFormat FORMAT = new VertexFormat(ImmutableMap.of(
            "Position", DefaultVertexFormat.ELEMENT_POSITION,
            "Color", DefaultVertexFormat.ELEMENT_COLOR,
            "UV0", DefaultVertexFormat.ELEMENT_UV0,
            "UV1", DefaultVertexFormat.ELEMENT_UV1,
            "UV2", DefaultVertexFormat.ELEMENT_UV2));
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
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return false;
        }
        if (tag.getBoolean(PREVIEW_TAG)) {
            return true;
        }
        ITag<Enchantment> enchantments = ForgeRegistries.ENCHANTMENTS.tags().getTag(MaledictTags.VOID_GLINT);
        return !enchantments.isEmpty()
                && EnchantmentHelper.getEnchantments(stack).keySet().stream().anyMatch(enchantments::contains);
    }

    public static void addFixedBuffers(Map<RenderType, BufferBuilder> buffers) {
        buffers.put(GlintState.MAIN, new BufferBuilder(GlintState.MAIN.bufferSize()));
        buffers.put(GlintState.ITEM_ENTITY, new BufferBuilder(GlintState.ITEM_ENTITY.bufferSize()));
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

    // Parallel subscriber loading can deadlock if another mod initializes ShaderStateShard first.
    // Defer both the superclass and its shader state until RenderBuffers requests the overlays.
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

    // Forge subscribes this class before registries are populated. Resolve Sheets on first use in the renderer.
    private static final class BlockAtlasTypes {
        private static final Set<RenderType> ITEM_LAYERS = Set.of(
                Sheets.cutoutBlockSheet(), Sheets.translucentCullBlockSheet(), Sheets.translucentItemSheet(),
                ForgeRenderTypes.ITEM_LAYERED_SOLID.get(), ForgeRenderTypes.ITEM_LAYERED_CUTOUT.get(),
                ForgeRenderTypes.ITEM_LAYERED_CUTOUT_MIPPED.get(), ForgeRenderTypes.ITEM_LAYERED_TRANSLUCENT.get(),
                ForgeRenderTypes.ITEM_UNSORTED_TRANSLUCENT.get(), ForgeRenderTypes.ITEM_UNLIT_TRANSLUCENT.get(),
                ForgeRenderTypes.ITEM_UNSORTED_UNLIT_TRANSLUCENT.get());
    }

    private VoidGlint() {
    }
}
