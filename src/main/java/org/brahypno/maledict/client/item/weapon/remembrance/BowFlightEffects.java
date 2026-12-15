package org.brahypno.maledict.client.item.weapon.remembrance;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.BowFlightPacket;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class BowFlightEffects {
    private static final Map<Integer, Flight> FLIGHTS = new HashMap<>();
    private static final List<Segment> TRAILS = new ArrayList<>();
    private static final List<Wave> WAVES = new ArrayList<>();
    private static final int TRAIL_TICKS = 4;
    private static final int WAVE_TICKS = 11;
    private static ClientLevel world;
    private static TextureTarget snapshot;
    private static ShaderInstance shader;

    private record Segment(Vec3 from, Vec3 to, int color, long tick) {}
    private record Wave(Vec3 center, Direction face, int color, long tick) {}

    private static final class Flight {
        final int color;
        Vec3 last;
        Vec3 outgoing;
        int idle;

        Flight(boolean elegy) {
            color = elegy ? 0x9B78B3 : 0xEDADCE;
        }

        void connect(Vec3 to) {
            if (last != null && last.distanceToSqr(to) > .0001 && last.distanceToSqr(to) < 64)
                TRAILS.add(new Segment(last, to, color, world.getGameTime()));
            last = to;
        }

        boolean finished(int id) {
            if (!(world.getEntity(id) instanceof AbstractArrow arrow) || arrow.isRemoved()) return ++idle > 4;
            Vec3 now = arrow.position();
            // A client may still predict a stuck arrow until the server's movement update arrives.
            if (outgoing != null && now.subtract(last).dot(outgoing) < 0) return ++idle > 10;
            outgoing = null;
            if (last == null) last = arrow.getPosition(0);
            if (now.distanceToSqr(last) < .0001) return ++idle > 10;
            idle = 0;
            connect(now);
            return false;
        }
    }

    static boolean hasBowTrail(AbstractArrow arrow) {
        return arrow.level() == world && FLIGHTS.containsKey(arrow.getId());
    }

    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "bow_passage"),
                DefaultVertexFormat.POSITION_COLOR_TEX), loaded -> shader = loaded);
    }

    private static void updateWorld(ClientLevel current) {
        if (world == current) return;
        FLIGHTS.clear();
        TRAILS.clear();
        WAVES.clear();
        world = current;
    }

    public static void receive(BowFlightPacket packet) {
        updateWorld(Minecraft.getInstance().level);
        if (world == null) return;
        var flight = FLIGHTS.computeIfAbsent(packet.arrowId(), id -> new Flight(packet.elegy()));
        var p = packet.passage();
        if (p == null) {
            if (world.getEntity(packet.arrowId()) instanceof AbstractArrow arrow) flight.last = arrow.position();
            return;
        }
        long tick = world.getGameTime();
        WAVES.add(new Wave(p.entry(), p.front(), flight.color, tick));
        WAVES.add(new Wave(p.surface(), p.back(), flight.color, tick));
        flight.connect(p.entry());
        flight.last = p.surface();
        flight.connect(p.exit());
        flight.outgoing = p.exit().subtract(p.entry());
        flight.idle = 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        updateWorld(client.level);
        if (world == null || client.isPaused()) return;
        long tick = world.getGameTime();
        TRAILS.removeIf(s -> tick - s.tick >= TRAIL_TICKS);
        WAVES.removeIf(w -> tick - w.tick >= WAVE_TICKS);
        FLIGHTS.entrySet().removeIf(e -> e.getValue().finished(e.getKey()));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || world == null
                || world != Minecraft.getInstance().level || (TRAILS.isEmpty() && WAVES.isEmpty())) return;
        var matrix = event.getPoseStack().last().pose();
        Vec3 camera = event.getCamera().getPosition();
        var buffer = Tesselator.getInstance().getBuilder();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        try {
            if (!WAVES.isEmpty() && shader != null) waves(event, matrix, camera, buffer);
            if (!TRAILS.isEmpty()) trails(matrix, camera, buffer, event.getPartialTick());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
        }
    }

    private static void trails(Matrix4f matrix, Vec3 camera, BufferBuilder buffer, float partial) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (Segment s : TRAILS) {
            float age = world.getGameTime() - s.tick + partial;
            Vec3 a = s.from.subtract(camera), b = s.to.subtract(camera);
            Vec3 side = a.cross(b).normalize();
            float head = Math.max(0, 1 - age / TRAIL_TICKS);
            float tail = Math.max(0, head - 1F / TRAIL_TICKS);
            // Follow the same interpolation as the arrow renderer on the newest segment.
            if (age < 1) b = a.lerp(b, partial);
            ribbon(matrix, buffer, a, b, side.scale(.068), s.color, head * .26F, tail * .26F);
            ribbon(matrix, buffer, a, b, side.scale(.024), s.color, head, tail);
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    private static void ribbon(Matrix4f matrix, BufferBuilder buffer, Vec3 a, Vec3 b, Vec3 side,
                               int color, float head, float tail) {
        var left = a.subtract(side.scale(Math.sqrt(tail)));
        var right = a.add(side.scale(Math.sqrt(tail)));
        var tip = b.add(side.scale(Math.sqrt(head)));
        var base = b.subtract(side.scale(Math.sqrt(head)));
        int start = color | (int) (255 * tail) << 24;
        int end = color | (int) (255 * head) << 24;
        buffer.vertex(matrix, (float) left.x, (float) left.y, (float) left.z).color(start).endVertex();
        buffer.vertex(matrix, (float) right.x, (float) right.y, (float) right.z).color(start).endVertex();
        buffer.vertex(matrix, (float) tip.x, (float) tip.y, (float) tip.z).color(end).endVertex();
        buffer.vertex(matrix, (float) base.x, (float) base.y, (float) base.z).color(end).endVertex();
    }

    private static void waves(RenderLevelStageEvent event, Matrix4f matrix, Vec3 camera, BufferBuilder buffer) {
        boolean started = false;
        for (Wave wave : WAVES) {
            Vec3 normal = Vec3.atLowerCornerOf(wave.face.getNormal());
            Vec3 center = wave.center.subtract(camera).add(normal.scale(.012));
            if (center.dot(normal) >= 0 || !event.getFrustum().isVisible(
                    net.minecraft.world.phys.AABB.ofSize(wave.center, 1.4, 1.4, 1.4))) continue;
            if (!started) {
                copyScene();
                RenderSystem.setShader(() -> shader);
                RenderSystem.setShaderTexture(0, snapshot.getColorTextureId());
                buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
                started = true;
            }
            float age = (world.getGameTime() - wave.tick + event.getPartialTick()) / WAVE_TICKS;
            int color = wave.color | (int) (255 * Math.min(age, 1)) << 24;
            Vec3 x = wave.face.getAxis() == Direction.Axis.X ? new Vec3(0, 0, .65) : new Vec3(.65, 0, 0);
            Vec3 y = normal.cross(x);
            corner(matrix, buffer, center.subtract(x).subtract(y), color, -1, -1);
            corner(matrix, buffer, center.add(x).subtract(y), color, 1, -1);
            corner(matrix, buffer, center.add(x).add(y), color, 1, 1);
            corner(matrix, buffer, center.subtract(x).add(y), color, -1, 1);
        }
        if (started) BufferUploader.drawWithShader(buffer.end());
    }

    private static void corner(Matrix4f matrix, BufferBuilder buffer, Vec3 v, int color, float u, float w) {
        buffer.vertex(matrix, (float) v.x, (float) v.y, (float) v.z).color(color).uv(u, w).endVertex();
    }

    // One color copy per visible frame, shared by all arrows. Keep the live depth buffer for occlusion.
    private static void copyScene() {
        var main = Minecraft.getInstance().getMainRenderTarget();
        int w = main.width, h = main.height;
        int read = GL30.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        int draw = GL30.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        try {
            if (snapshot == null) snapshot = new TextureTarget(w, h, false, Minecraft.ON_OSX);
            else if (snapshot.width != w || snapshot.height != h) snapshot.resize(w, h, Minecraft.ON_OSX);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.frameBufferId);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, snapshot.frameBufferId);
            GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        } finally {
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
        }
    }

    private BowFlightEffects() {}
}
