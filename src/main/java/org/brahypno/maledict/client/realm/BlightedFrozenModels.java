package org.brahypno.maledict.client.realm;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.brahypno.maledict.common.realm.BlightedRealm;

public final class BlightedFrozenModels {
    private static final Set<String> MODELS = Set.of("snow", "snow_block", "powder_snow", "ice", "packed_ice", "blue_ice",
            "frosted_ice", "snowball");
    private static final Set<String> TEXTURES = Set.of("block/snow", "block/powder_snow", "block/ice", "block/packed_ice",
            "block/blue_ice", "block/frosted_ice_0", "block/frosted_ice_1", "block/frosted_ice_2", "block/frosted_ice_3", "item/snowball");

    public static void wrapModels(ModelEvent.ModifyBakingResult event) {
        event.getModels().replaceAll((id, model) -> id.id().getNamespace().equals("minecraft") && MODELS.contains(id.id().getPath())
                ? new FrozenModel(model) : model);
    }

    private static final class FrozenModel extends BakedModelWrapper<BakedModel> {
        private final Map<BakedQuad, BakedQuad> redQuads = new ConcurrentHashMap<>();

        private FrozenModel(BakedModel model) {
            super(model);
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
            var model = originalModel.applyTransform(context, poseStack, leftHand);
            return model == originalModel ? this : model;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            return originalModel.getRenderPasses(stack, fabulous).stream()
                    .map(model -> model == originalModel ? this : model).toList();
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
            return recolor(originalModel.getQuads(state, side, random));
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                        ModelData data, @Nullable RenderType renderType) {
            return recolor(originalModel.getQuads(state, side, random, data, renderType));
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            var sprite = originalModel.getParticleIcon();
            return inBlightedRealm() ? redSprite(sprite) : sprite;
        }

        @Override
        public TextureAtlasSprite getParticleIcon(ModelData data) {
            var sprite = originalModel.getParticleIcon(data);
            return inBlightedRealm() ? redSprite(sprite) : sprite;
        }

        private List<BakedQuad> recolor(List<BakedQuad> quads) {
            if (quads.isEmpty() || !inBlightedRealm()) return quads;
            return quads.stream().map(quad -> redQuads.computeIfAbsent(quad, FrozenModel::withRedSprite)).toList();
        }

        private static BakedQuad withRedSprite(BakedQuad quad) {
            var original = quad.getSprite();
            var red = redSprite(original);
            if (red == original) return quad;

            int[] vertices = quad.getVertices().clone();
            for (int uv = IQuadTransformer.UV0; uv < vertices.length; uv += IQuadTransformer.STRIDE) {
                float u = original.getUOffset(Float.intBitsToFloat(vertices[uv]));
                float v = original.getVOffset(Float.intBitsToFloat(vertices[uv + 1]));
                vertices[uv] = Float.floatToRawIntBits(red.getU(u));
                vertices[uv + 1] = Float.floatToRawIntBits(red.getV(v));
            }
            return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), red, quad.isShade(), quad.hasAmbientOcclusion());
        }
    }

    private static boolean inBlightedRealm() {
        var level = Minecraft.getInstance().level;
        return level != null && BlightedRealm.is(level);
    }

    private static TextureAtlasSprite redSprite(TextureAtlasSprite original) {
        var name = original.contents().name();
        if (!name.getNamespace().equals("minecraft") || !TEXTURES.contains(name.getPath())) return original;
        var alias = name.withSuffix("_maledict_blighted");
        var sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(alias);
        return sprite.contents().name().equals(alias) ? sprite : original;
    }

    private BlightedFrozenModels() {
    }
}
