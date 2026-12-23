package org.brahypno.maledict.compat.irons;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.brahypno.maledict.Maledict;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Reconstruct the visible surface in camera-relative coordinates before drawing spectral layers. */
public final class DenialSurface {
    private static ShaderInstance shader;
    private static TextureTarget copy, after, mask;
    private static RenderPlayerEvent.Pre pending;
    private static boolean hasMask;
    private static boolean collecting;
    private static final Map<RenderType, ByteBufferBuilder> stores = new LinkedHashMap<>();
    private static final Map<RenderType, BufferBuilder> spectral = new LinkedHashMap<>();

    static void register(RegisterShadersEvent event) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "denial"), DefaultVertexFormat.POSITION),
                    loaded -> shader = loaded);
        } catch (IOException error) {
            shader = null;
            com.mojang.logging.LogUtils.getLogger().error("Could not load Denial of Creation shader", error);
        }
    }

    // Each type needs its own builder. Switching textures must not flush an earlier layer
    // into the material pass. Reuse the original model vertices, lighting and depth tests.
    public static MultiBufferSource colored(MultiBufferSource original) {
        if (!collecting) return original;
        return type -> spectral.computeIfAbsent(type, key -> new BufferBuilder(
                stores.computeIfAbsent(key, ignored -> new ByteBufferBuilder(1024)), key.mode(), key.format()));
    }

    private static TextureTarget sized(TextureTarget target) {
        var main = Minecraft.getInstance().getMainRenderTarget();
        if (target == null) target = new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
        if (main.isStencilEnabled() && !target.isStencilEnabled()) target.enableStencil();
        if (target.width != main.width || target.height != main.height)
            target.resize(main.width, main.height, Minecraft.ON_OSX);
        return target;
    }

    private static TextureTarget snapshot(TextureTarget target) {
        var main = Minecraft.getInstance().getMainRenderTarget();
        int w = main.width, h = main.height;
        target = sized(target);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h,
                GL30.GL_COLOR_BUFFER_BIT | GL30.GL_DEPTH_BUFFER_BIT, GL30.GL_NEAREST);
        main.bindWrite(false);
        return target;
    }

    // Isolate the normal world draw, including equipment and modded layers. Echoes can
    // also invoke PlayerRenderer, but use a different buffer source and must stay separate.
    static void beforePlayer(RenderPlayerEvent.Pre event) {
        if (!collecting || pending != null) return;
        var field = CrownClient.DOMAINS.get(event.getEntity().getId());
        if (field == null || field.radius() == 0) return;
        var mc = Minecraft.getInstance();
        var buffers = mc.renderBuffers();
        if (event.getMultiBufferSource() != buffers.bufferSource()
                && event.getMultiBufferSource() != buffers.outlineBufferSource()) return;
        buffers.bufferSource().endBatch();
        copy = snapshot(copy);
        pending = event;
    }

    static void afterPlayer(RenderPlayerEvent.Post event) {
        if (pending == null || pending.getEntity() != event.getEntity()
                || pending.getMultiBufferSource() != event.getMultiBufferSource()) return;
        pending = null;
        var mc = Minecraft.getInstance();
        mc.renderBuffers().bufferSource().endBatch();
        after = snapshot(after);
        var previous = RenderSystem.getShader();
        try {
            mask = sized(mask);
            mask.bindWrite(false);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            if (!hasMask) RenderSystem.clear(GL30.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.depthFunc(GL30.GL_LEQUAL);
            shader.setSampler("Scene", copy.getColorTextureId());
            shader.setSampler("Depth", copy.getDepthTextureId());
            shader.setSampler("AfterColor", after.getColorTextureId());
            shader.setSampler("AfterDepth", after.getDepthTextureId());
            shader.setSampler("CasterDepth", copy.getDepthTextureId());
            shader.safeGetUniform("Pass").set(1);
            drawQuad();
            hasMask = true;
        } finally {
            mc.getMainRenderTarget().bindWrite(false);
            RenderSystem.setShader(() -> previous);
        }
    }

    private static void drawQuad() {
        RenderSystem.setShader(() -> shader);
        var out = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        out.addVertex(-1, -1, 0);
        out.addVertex(1, -1, 0);
        out.addVertex(1, 1, 0);
        out.addVertex(-1, 1, 0);
        BufferUploader.drawWithShader(out.buildOrThrow());
    }

    static void release() {
        spectral.clear();
        stores.values().forEach(ByteBufferBuilder::close);
        stores.clear();
        collecting = false;

        if (copy != null) {
            // RenderTarget.destroyBuffers unbinds both framebuffers. This can run in the
            // middle of terrain rendering on the very first frame after stasis.
            int draw = GL30.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
            int read = GL30.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
            copy.destroyBuffers();
            if (after != null) after.destroyBuffers();
            if (mask != null) mask.destroyBuffers();
            copy = after = mask = null;
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
        }
    }

    static void render(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            pending = null;
            hasMask = false;
            collecting = shader != null && CrownClient.DOMAINS.values().stream().anyMatch(d -> d.radius() > 0);
            if (!collecting && copy != null) release();
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS || !collecting) return;
        collecting = false;
        int draw = GL30.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int read = GL30.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        var previous = RenderSystem.getShader();
        int color = RenderSystem.getShaderTexture(0), depth = RenderSystem.getShaderTexture(1);
        try {
            copy = snapshot(copy);
            shader.safeGetUniform("Pass").set(hasMask ? 2 : 0);
            shader.setSampler("CasterDepth", hasMask ? mask.getDepthTextureId() : copy.getDepthTextureId());
            shader.setSampler("AfterColor", copy.getColorTextureId());
            shader.setSampler("AfterDepth", copy.getDepthTextureId());
            shader.setSampler("Scene", copy.getColorTextureId());
            shader.setSampler("Depth", copy.getDepthTextureId());
            var inverse = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix()).invert();
            shader.safeGetUniform("InverseViewProjection").set(inverse);
            RenderSystem.setShader(() -> shader);
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            for (var d : CrownClient.DOMAINS.values()) {
                if (d.radius() == 0) continue;
                var center = d.center().subtract(event.getCamera().getPosition());
                shader.safeGetUniform("Sphere").set((float)center.x, (float)center.y, (float)center.z, (float)d.radius());
                shader.safeGetUniform("Age").set((d.radius() / 2 + 1) * 20 - d.left() + event.getPartialTick().getGameTimeDeltaPartialTick(false));
                drawQuad();
            }
            RenderSystem.enableDepthTest();
            spectral.forEach((type, buffer) -> {
                var mesh = buffer.build();
                if (mesh != null) type.draw(mesh);
            });
            spectral.clear();
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.setShaderTexture(0, color);
            RenderSystem.setShaderTexture(1, depth);
            RenderSystem.setShader(() -> previous);
            GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
            GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
        }
    }

    private DenialSurface() {}
}
