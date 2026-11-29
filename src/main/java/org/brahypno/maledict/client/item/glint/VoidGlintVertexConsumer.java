package org.brahypno.maledict.client.item.glint;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.client.model.pipeline.VertexConsumerWrapper;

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
        // The overlay stores sprite bounds in UV1/UV2 so refraction cannot sample a neighboring atlas entry.
        TextureAtlasSprite sprite = quad.getSprite();
        minU = pack(sprite.getU0());
        minV = pack(sprite.getV0());
        maxU = pack(sprite.getU1());
        maxV = pack(sprite.getV1());
        super.putBulkData(pose, quad, brightness, red, green, blue, alpha, light, packedOverlay, readExistingColor);
    }

    @Override
    public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                       float u, float v, int packedOverlay, int light, float normalX, float normalY, float normalZ) {
        parent.vertex(x, y, z, red, green, blue, alpha, u, v, packedOverlay, light, normalX, normalY, normalZ);
        overlay.vertex(x, y, z).color(red, green, blue, alpha).uv(u, v)
                .overlayCoords(minU, minV).uv2(maxU, maxV).endVertex();
    }

    private static int pack(float uv) {
        return Math.round(uv * Short.MAX_VALUE);
    }
}
