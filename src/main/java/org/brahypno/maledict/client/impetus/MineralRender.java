package org.brahypno.maledict.client.impetus;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.model.BakedModelWrapper;

import java.io.IOException;
import java.util.List;

final class MineralRender extends RenderStateShard {
    private static ShaderInstance shader;

    private MineralRender() {
        super("maledict_mineral", () -> {}, () -> {});
    }

    static void register(RegisterShadersEvent event) {
        shader = null;
        try {
            var program = new ShaderInstance(event.getResourceProvider(), ResourceLocation.parse("maledict:mineral"),
                    DefaultVertexFormat.NEW_ENTITY);
            event.registerShader(program, loaded -> shader = loaded);
        } catch (IOException | RuntimeException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Mineral shader unavailable, using tint layers", e);
        }
    }

    static boolean available() { return shader != null; }

    static RenderType layer(List<Integer> colors) {
        // Set uniforms at batch submission, so adjacent stacks cannot share the last palette.
        var state = RenderType.CompositeState.builder()
                .setShaderState(new ShaderStateShard(() -> {
                    for (int i = 0; i < colors.size(); i++) {
                        int rgb = colors.get(i);
                        shader.safeGetUniform("Shade" + i).set((rgb >> 16) / 255f,
                                (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
                    }
                    return shader;
                }))
                .setTextureState(BLOCK_SHEET)
                .setLightmapState(LIGHTMAP)
                .setOverlayState(OVERLAY)
                .setCullState(NO_CULL)
                .createCompositeState(false);
        return RenderType.create("maledict_mineral", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                256, true, false, state);
    }

    static BakedModel wrap(BakedModel nativeModel, RenderType layer) {
        return new BakedModelWrapper<BakedModel>(nativeModel) {
            @Override public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean left) {
                originalModel.applyTransform(context, pose, left);
                return this;
            }

            @Override public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
                return List.of(this);
            }

            @Override public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
                return List.of(layer);
            }
        };
    }
}
