package org.brahypno.maledict.client.item.curio.melancholia;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.MelancholiaAdaptationPacket;
import org.joml.Matrix4f;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;

import java.util.IdentityHashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MelancholiaAdaptationEffects {
    private static final int DURATION = 12;
    private static final int RING_SEGMENTS = 48;
    private static final float MAX_TILT = 22.5F * Mth.DEG_TO_RAD;
    private static final int INK = 0x211F22;
    private static final int EDGE = 0x868286;
    // rune_of_melancholia.png 中 (5, 4) 起的 7×7 花形与原始色值。
    private static final String[] FLOWER = {
            "   7   ",
            " 27762 ",
            "0673650",
            "2640452",
            " 26152 ",
            " 02320 ",
            "   2   "
    };
    private static final int[] FLOWER_COLORS = {
            0x060503, 0x0E0B0F, 0x1A0E16, 0x2F1329, 0x3C1932, 0x4B1235, 0x611358, 0x7A3F73
    };
    private static final Map<Player, Pulse> PULSES = new IdentityHashMap<>();

    private record Pulse(long startTick, Vec3 normal, float closure) {
    }

    public static void show(MelancholiaAdaptationPacket packet) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(level.getEntity(packet.wearerId()) instanceof Player wearer)){
            return;
        }
        // 适应倍率为 e^-n。第一记减伤显示半环，第四记减伤时合拢。
        float depth = -(float) Math.log(packet.multiplier());
        float closure = Mth.clamp((depth - 1.0F) / 3.0F, 0.0F, 1.0F);
        PULSES.put(wearer, new Pulse(level.getGameTime(), packet.normal(), closure));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PULSES.isEmpty()){
            return;
        }
        var level = Minecraft.getInstance().level;
        if (level == null){
            PULSES.clear();
            return;
        }
        PULSES.entrySet().removeIf(entry -> entry.getKey().isRemoved() || entry.getKey().level() != level
                || level.getGameTime() - entry.getValue().startTick() >= DURATION);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PULSES.isEmpty()){
            return;
        }
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        var observer = minecraft.player;
        if (level == null || observer == null){
            return;
        }
        var poses = event.getPoseStack();
        var buffers = minecraft.renderBuffers().bufferSource();
        var camera = event.getCamera().getPosition();
        float partialTick = event.getPartialTick();
        VertexConsumer vertices = null;
        for (var entry : PULSES.entrySet()){
            Player wearer = entry.getKey();
            if (wearer.isRemoved() || wearer.level() != level || wearer.isInvisibleTo(observer)
                || !event.getFrustum().isVisible(wearer.getBoundingBox().inflate(1.25))){
                continue;
            }
            Pulse pulse = entry.getValue();
            float age = level.getGameTime() - pulse.startTick() + partialTick;
            if (age >= DURATION){
                continue;
            }
            float assemble = Mth.clamp(age / 2.0F, 0.0F, 1.0F);
            float fade = 1.0F - Mth.clamp((age - 3.0F) / (DURATION - 3.0F), 0.0F, 1.0F);
            float alpha = Mth.lerp(assemble, 0.38F, 0.92F) * fade * fade;
            float span = Mth.TWO_PI * Mth.lerp(pulse.closure(), 0.5F, 1.0F) * Mth.lerp(assemble, 0.75F, 1.0F);
            float radius = Mth.lerp(assemble, 0.38F, 0.50F);
            Vec3 offset = wearer.getPosition(partialTick).subtract(camera);
            if (vertices == null){
                vertices = buffers.getBuffer(RingRenderState.TYPE);
            }

            poses.pushPose();
            poses.translate(offset.x, offset.y, offset.z);
            orientRing(poses, wearer, pulse.normal());
            Matrix4f matrix = poses.last().pose();
            drawRing(vertices, matrix, Mth.HALF_PI, span, radius, 0.035F, alpha);
            drawRing(vertices, matrix, -Mth.HALF_PI, span, radius * 0.83F, 0.019F, alpha * 0.82F);
            drawFlower(vertices, matrix, radius * 0.16F, alpha);
            poses.popPose();
        }
        if (vertices != null){
            buffers.endBatch(RingRenderState.TYPE);
        }
    }

    private static void orientRing(PoseStack poses, Player wearer, Vec3 normal) {
        if (normal.lengthSqr() == 0.0){
            poses.translate(0, 0.04, 0);
            poses.mulPose(Axis.XP.rotationDegrees(-90));
            return;
        }

        double chest = wearer.getBbHeight() * 0.68;
        double halfWidth = wearer.getBbWidth() * 0.5;
        double side = halfWidth / Math.max(Math.abs(normal.x), Math.abs(normal.z));
        double end = (normal.y > 0.0 ? wearer.getBbHeight() - chest : chest) / Math.abs(normal.y);
        double distance = Math.min(side, end) + 0.22;
        double horizontal = normal.horizontalDistance();
        poses.translate(normal.x * distance, chest + normal.y * distance, normal.z * distance);
        poses.mulPose(Axis.YP.rotation((float) Mth.atan2(normal.x, normal.z)));
        // 仍沿实际入射平面挪开花形，限制倾角只影响绘制朝向。
        double slide = wearer.getBbHeight() * 0.44 * normal.y * horizontal;
        poses.translate(0, -slide * horizontal, slide * normal.y);
        float pitch = (float) Mth.atan2(normal.y, horizontal);
        poses.mulPose(Axis.XP.rotation(-Mth.clamp(pitch, -MAX_TILT, MAX_TILT)));
    }

    private static void drawRing(VertexConsumer vertices, Matrix4f matrix, float center, float span,
                                 float radius, float width, float alpha) {
        int ink = withAlpha(INK, alpha);
        int edge = withAlpha(EDGE, alpha * 0.78F);
        float bevel = radius - width * 0.30F;
        drawArc(vertices, matrix, center, span, radius - width, bevel, ink, ink);
        drawArc(vertices, matrix, center, span, bevel, radius, ink, edge);
    }

    private static void drawArc(VertexConsumer vertices, Matrix4f matrix, float center, float span,
                                float inner, float outer, int innerColor, int outerColor) {
        int segments = Mth.ceil(RING_SEGMENTS * span / Mth.TWO_PI);
        float start = center - span * 0.5F;
        for (int i = 0; i < segments; i++){
            float a = start + span * i / segments;
            float b = start + span * (i + 1) / segments;
            float ax = Mth.cos(a);
            float ay = Mth.sin(a);
            float bx = Mth.cos(b);
            float by = Mth.sin(b);
            vertices.vertex(matrix, inner * ax, inner * ay, 0).color(innerColor).endVertex();
            vertices.vertex(matrix, outer * ax, outer * ay, 0).color(outerColor).endVertex();
            vertices.vertex(matrix, outer * bx, outer * by, 0).color(outerColor).endVertex();
            vertices.vertex(matrix, inner * bx, inner * by, 0).color(innerColor).endVertex();
        }
    }

    private static void drawFlower(VertexConsumer vertices, Matrix4f matrix, float pixel, float alpha) {
        float half = FLOWER.length / 2.0F;
        for (int y = 0; y < FLOWER.length; y++){
            String row = FLOWER[y];
            float top = (half - y) * pixel;
            float bottom = (half - y - 1.0F) * pixel;
            for (int x = 0; x < row.length(); x++){
                char shade = row.charAt(x);
                if (shade == ' '){
                    continue;
                }
                int color = withAlpha(FLOWER_COLORS[shade - '0'], alpha);
                float left = (x - half) * pixel;
                float right = (x - half + 1.0F) * pixel;
                vertices.vertex(matrix, left, bottom, 0).color(color).endVertex();
                vertices.vertex(matrix, right, bottom, 0).color(color).endVertex();
                vertices.vertex(matrix, right, top, 0).color(color).endVertex();
                vertices.vertex(matrix, left, top, 0).color(color).endVertex();
            }
        }
    }

    private static int withAlpha(int rgb, float alpha) {
        return ((int) (alpha * 255) << 24) | rgb;
    }

    private static final class RingRenderState extends RenderStateShard {
        private static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_melancholia_adaptation", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE));

        private RingRenderState() {
            super("maledict_melancholia_adaptation", () -> {}, () -> {});
        }
    }

    private MelancholiaAdaptationEffects() {
    }
}
