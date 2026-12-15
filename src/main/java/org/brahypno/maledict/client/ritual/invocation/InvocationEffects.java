package org.brahypno.maledict.client.ritual.invocation;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.InvocationPacket;
import org.joml.Matrix4f;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleRegistry;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class InvocationEffects {
    private static final Map<BlockPos, Scene> SCENES = new HashMap<>();
    private static final int REVEAL = 20;
    private static final int DURATION = 30;
    private static final Color GOLD = new Color(0xFFDF80), JADE = new Color(0x52FFC2);
    private static final Color LILAC = new Color(0xEBAAFF), INDIGO = new Color(0x7850FF);

    private record Scene(ClientLevel level, InvocationPacket packet, long start, long lastPulse) {
        boolean success() {
            return packet.entityId() != InvocationPacket.ASSEMBLING;
        }

        float elapsed(float partial) {
            return level.getGameTime() - lastPulse + partial;
        }

        float age(float partial) {
            return level.getGameTime() - start + partial;
        }

        Color light() {
            return packet.soulwood() ? LILAC : GOLD;
        }

        Color accent() {
            return packet.soulwood() ? INDIGO : JADE;
        }
    }

    public static void receive(InvocationPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        long now = level.getGameTime();
        Scene old = SCENES.get(packet.base());
        long start = old != null && old.level == level && !old.success() ? old.start : now;
        SCENES.put(packet.base(), new Scene(level, packet, start, now));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SCENES.isEmpty()) return;
        Minecraft client = Minecraft.getInstance();
        SCENES.values().removeIf(s -> s.level != client.level || s.elapsed(0) >= (s.success() ? DURATION : 10));
        if (client.isPaused()) return;
        for (Scene scene : SCENES.values()) {
            if (scene.elapsed(0) >= (scene.success() ? REVEAL : 6)) continue;
            emit(scene);
        }
    }

    private static void emit(Scene scene) {
        var packet = scene.packet;
        Vec3 center = packet.center();
        var mob = scene.success() ? scene.level.getEntity(packet.entityId()) : null;
        Vec3 focus = mob == null ? center.add(0, 1.15, 0) : mob.getBoundingBox().getCenter();
        float age = scene.age(0);
        boolean dark = packet.soulwood();
        int count = scene.success() ? 7 : 4;
        for (int i = 0; i < count; i++) {
            double angle = i * Mth.TWO_PI / count + age * (dark ? -.19 : .105);
            double radius = scene.success() ? 2.4 : dark ? 1.72 : 1.05 + .3 * Math.sin(age * .18);
            Vec3 from = center.add(radius * Math.cos(angle), .06, radius * Math.sin(angle));
            // Runewood opens like a flower, soulwood spirals inward. Both converge on the actual mob.
            Vec3 to = scene.success() ? focus : center.add(
                    Math.cos(angle + 1) * (dark ? .12 : 1.55), 1.45 + .4 * Math.sin(age * .27 + i),
                    Math.sin(angle + 1) * (dark ? .12 : 1.55));
            int life = scene.success() ? 10 : 16;
            WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT).setFullBrightLighting()
                    .setColorData(ColorParticleData.create(scene.light(), scene.accent()).build())
                    .setScaleData(GenericParticleData.create(.1F, scene.success() ? .28F : .17F, 0).build())
                    .setTransparencyData(GenericParticleData.create(.4F, .96F, 0).build())
                    .setLifetime(life).setFrictionStrength(1).setMotion(to.subtract(from).scale(1.0 / life))
                    .enableNoClip().spawn(scene.level, from.x, from.y, from.z);
        }
    }

    @SubscribeEvent
    public static void reveal(RenderLivingEvent.Pre<?, ?> event) {
        if (SCENES.isEmpty() || event.getEntity().isInvisible()) return;
        for (Scene scene : SCENES.values()) {
            if (!scene.success() || scene.level != event.getEntity().level()
                    || scene.packet.entityId() != event.getEntity().getId()) continue;
            float progress = smooth(scene.elapsed(event.getPartialTick()) / REVEAL);
            if (progress < 1) {
                event.setCanceled(true);
                renderSpirit(event, scene.light(), progress);
            }
            return;
        }
    }

    // Use the spawned variant's own animated model. Never create a preview entity or change its invisibility.
    @SuppressWarnings("unchecked")
    private static <T extends LivingEntity, M extends EntityModel<T>> void renderSpirit(
            RenderLivingEvent.Pre<T, M> event, Color tint, float progress) {
        T entity = (T) event.getEntity();
        var renderer = event.getRenderer();
        M model = renderer.getModel();
        var pose = event.getPoseStack();
        float partial = event.getPartialTick();
        float yaw = Mth.rotLerp(partial, entity.yBodyRotO, entity.yBodyRot);
        float head = Mth.rotLerp(partial, entity.yHeadRotO, entity.yHeadRot);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501, 0);
        model.young = entity.isBaby();
        model.riding = false;
        model.attackTime = entity.getAttackAnim(partial);
        float stride = entity.walkAnimation.position(partial);
        float speed = entity.walkAnimation.speed(partial);
        model.prepareMobModel(entity, stride, speed, partial);
        model.setupAnim(entity, stride, speed, entity.tickCount + partial, head - yaw, entity.getXRot());
        var buffer = event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(renderer.getTextureLocation(entity)));
        int light = LightTexture.pack(
                Math.round(Mth.lerp(progress, 15F, LightTexture.block(event.getPackedLight()))),
                Math.round(Mth.lerp(progress, 15F, LightTexture.sky(event.getPackedLight()))));
        model.renderToBuffer(pose, buffer, light,
                OverlayTexture.NO_OVERLAY, Mth.lerp(progress, tint.getRed() / 255F, 1F),
                Mth.lerp(progress, tint.getGreen() / 255F, 1F), Mth.lerp(progress, tint.getBlue() / 255F, 1F),
                .14F + .86F * progress);
        pose.popPose();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SCENES.isEmpty()) return;
        var client = Minecraft.getInstance();
        var buffers = client.renderBuffers().bufferSource();
        var poses = event.getPoseStack();
        for (Scene scene : SCENES.values()) {
            Vec3 center = scene.packet.center();
            if (scene.level != client.level || !event.getFrustum().isVisible(new AABB(center, center).inflate(3))) continue;
            Vec3 offset = center.subtract(event.getCamera().getPosition());
            poses.pushPose();
            poses.translate(offset.x, offset.y + .035, offset.z);
            drawSeal(buffers.getBuffer(SealRenderState.TYPE), poses.last().pose(), scene, event.getPartialTick());
            poses.popPose();
        }
        buffers.endBatch(SealRenderState.TYPE);
    }

    private static void drawSeal(VertexConsumer vertices, Matrix4f matrix, Scene scene, float partial) {
        float age = scene.age(partial);
        float elapsed = scene.elapsed(partial);
        float opening = smooth(age / 14);
        float fade = scene.success() ? smooth((DURATION - elapsed) / 12) : smooth((10 - elapsed) / 4);
        float alpha = opening * fade;
        boolean dark = scene.packet.soulwood();
        float turn = age * (dark ? -.022F : .014F);
        float radius = (1.25F + .48F * opening) * (scene.success() ? 1 + .24F * smooth(elapsed / 25) : 1);
        int light = argb(scene.light(), alpha);
        int accent = argb(scene.accent(), alpha * .88F);
        Seal seal = new Seal(vertices, matrix);
        seal.ring(radius, .13F, argb(scene.accent(), alpha * .23F));
        seal.ring(radius, .043F, light);
        seal.ring(radius - .13F, .029F, accent);
        seal.ring(.49F, .031F, light);
        int points = dark ? 6 : 8;
        float step = Mth.TWO_PI / points;
        for (int i = 0; i < points; i++) {
            float a = turn + i * step;
            float tip = radius - .27F;
            seal.stroke(a, tip, a + 2 * step, tip, .031F, accent);
            seal.stroke(a, tip, a + step * .25F, .86F, .033F, light);
            seal.stroke(a, tip, a - step * .25F, .86F, .033F, light);
            for (int j = 0; j < 8; j++) {
                float mark = i * step + j * step / 8 - turn;
                seal.stroke(mark, radius + .04F, mark, radius + (j == 0 ? .24F : .10F),
                        j == 0 ? .06F : .032F, j == 0 ? light : accent);
            }
        }
    }

    private record Seal(VertexConsumer vertices, Matrix4f matrix) {
        void ring(float radius, float width, int color) {
            float step = Mth.TWO_PI / 96;
            for (int i = 0; i < 96; i++)
                stroke(i * step, radius, (i + 1) * step, radius, width, color);
        }

        void stroke(float a, float r, float b, float s, float width, int color) {
            float x = Mth.cos(a) * r, z = Mth.sin(a) * r;
            float u = Mth.cos(b) * s, v = Mth.sin(b) * s;
            float scale = width * .5F / Mth.sqrt((x-u)*(x-u) + (z-v)*(z-v));
            float dx = (z-v) * scale, dz = (u-x) * scale;
            point(x+dx, z+dz, color);
            point(x-dx, z-dz, color);
            point(u-dx, v-dz, color);
            point(x+dx, z+dz, color);
            point(u-dx, v-dz, color);
            point(u+dx, v+dz, color);
        }

        void point(float x, float z, int color) {
            vertices.vertex(matrix, x, 0, z).color(color).endVertex();
        }
    }

    private static float smooth(float value) {
        float t = Mth.clamp(value, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static int argb(Color color, float alpha) {
        return ((int) (alpha * 255) << 24) | (color.getRGB() & 0xFFFFFF);
    }

    private static final class SealRenderState extends RenderStateShard {
        private static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_invocation", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE));

        private SealRenderState() {
            super("maledict_invocation", () -> {}, () -> {});
        }
    }

    private InvocationEffects() {}
}
