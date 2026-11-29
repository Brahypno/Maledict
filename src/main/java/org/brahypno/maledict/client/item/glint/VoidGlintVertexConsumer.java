package org.brahypno.maledict.client.item.glint;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;

final class VoidGlintVertexConsumer extends VertexConsumerWrapper {
    private final VertexConsumer overlay;
    private int minU;
    private int minV;
    private int maxU;
    private int maxV;

    VoidGlintVertexConsumer(VertexConsumer base, VertexConsumer overlay) {
        super(base);
        this.overlay = overlay;
    }

    @Override
    public void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness, float red, float green, float blue,
                            float alpha, int[] light, int packedOverlay, boolean readExistingColor) {
        TextureAtlasSprite sprite = quad.getSprite();
        minU = pack(sprite.getU0());
        minV = pack(sprite.getV0());
        maxU = pack(sprite.getU1());
        maxV = pack(sprite.getV1());
        super.putBulkData(pose, quad, brightness, red, green, blue, alpha, light, packedOverlay, readExistingColor);
    }

    @Override
    public void addVertex(float x, float y, float z, int color, float u, float v,
                          int packedOverlay, int light, float normalX, float normalY, float normalZ) {
        super.addVertex(x, y, z, color, u, v, packedOverlay, light, normalX, normalY, normalZ);
        overlay.addVertex(x, y, z).setColor(color).setUv(u, v).setUv1(minU, minV).setUv2(maxU, maxV);
    }
    private static int pack(float uv) {
        return Math.round(uv * Short.MAX_VALUE);
    }
}
