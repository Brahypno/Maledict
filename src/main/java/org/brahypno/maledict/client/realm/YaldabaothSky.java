package org.brahypno.maledict.client.realm;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.brahypno.maledict.Maledict;
import org.joml.Matrix4f;

import java.io.IOException;

/** A camera-centered cube with the sun baked into its south face. */
public final class YaldabaothSky {
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "yaldabaoth_sky");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Maledict.MODID, "textures/environment/yaldabaoth_sky.png");
    private static final ResourceLocation SUNLIGHT = ResourceLocation.fromNamespaceAndPath(
            Maledict.MODID, "textures/environment/yaldabaoth_sunlight.png");
    private static final ResourceLocation STROKES = ResourceLocation.fromNamespaceAndPath(
            Maledict.MODID, "textures/environment/yaldabaoth_strokes.png");
    private static final int FACE_SIZE = 512;
    private static final int GUTTER = 2;
    private static final int TILE_SIZE = FACE_SIZE + 2 * GUTTER;
    // Even the corners must fit inside the far plane at two chunks of render distance.
    private static final float RADIUS = 64;
    private static final int FLOW_LOOP_TICKS = 6 * 20;
    private static VertexBuffer cube;
    private static ShaderInstance flowShader;

    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), SHADER, DefaultVertexFormat.POSITION_TEX),
                loaded -> flowShader = loaded);
    }

    static void render(Matrix4f view, Matrix4f projection, long gameTime, float partialTick) {
        if (cube == null) {
            cube = uploadCube();
        }
        ShaderInstance shader = flowShader;
        int previousSunlight = RenderSystem.getShaderTexture(1);
        int previousStrokes = RenderSystem.getShaderTexture(2);
        if (shader == null) {
            shader = GameRenderer.getPositionTexShader();
        } else {
            float phase = (gameTime % FLOW_LOOP_TICKS + partialTick) / FLOW_LOOP_TICKS;
            shader.safeGetUniform("FlowPhase").set(phase);
            RenderSystem.setShaderTexture(1, SUNLIGHT);
            RenderSystem.setShaderTexture(2, STROKES);
        }
        RenderSystem.setShaderTexture(0, TEXTURE);
        cube.bind();
        try {
            cube.drawWithShader(view, projection, shader);
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture(1, previousSunlight);
            RenderSystem.setShaderTexture(2, previousStrokes);
        }
    }

    private static VertexBuffer uploadCube() {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int face = 0; face < 6; face++) {
            vertex(builder, face, -1, -1);
            vertex(builder, face, 1, -1);
            vertex(builder, face, 1, 1);
            vertex(builder, face, -1, 1);
        }

        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        try {
            buffer.upload(builder.end());
        } finally {
            VertexBuffer.unbind();
        }
        return buffer;
    }

    private static void vertex(BufferBuilder builder, int face, int u, int v) {
        float atlasU = (face % 3 * TILE_SIZE + GUTTER + (u + 1) * FACE_SIZE / 2f) / (TILE_SIZE * 3);
        float atlasV = (face / 3 * TILE_SIZE + GUTTER + (v + 1) * FACE_SIZE / 2f) / (TILE_SIZE * 2);
        // Match the face directions in tools/yaldabaoth-sky/bake.py.
        switch (face) {
            case 0 -> builder.vertex(RADIUS, -v * RADIUS, -u * RADIUS);
            case 1 -> builder.vertex(-RADIUS, -v * RADIUS, u * RADIUS);
            case 2 -> builder.vertex(u * RADIUS, RADIUS, v * RADIUS);
            case 3 -> builder.vertex(u * RADIUS, -RADIUS, -v * RADIUS);
            case 4 -> builder.vertex(u * RADIUS, -v * RADIUS, RADIUS);
            case 5 -> builder.vertex(-u * RADIUS, -v * RADIUS, -RADIUS);
            default -> throw new IllegalArgumentException("Unknown sky cube face " + face);
        }
        builder.uv(atlasU, atlasV).endVertex();
    }

    private YaldabaothSky() {
    }
}
