package org.brahypno.maledict.client.entity.weepingWither;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.wither.WeepingWitherEntity;
import org.brahypno.maledict.network.ReliquarySummonPacket;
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

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReliquarySummonEffects {
    private static final int DURATION = 38;
    private static final int REVEAL_TICK = 24;
    private static final Map<Integer, Scene> SCENES = new HashMap<>();
    private static final Vec3 BONE_BASE = new Vec3(-0.055, -0.29, 0.025);
    private static final Vec3 BONE_LEFT = new Vec3(-0.12, 0.035, 0);
    private static final Vec3 BONE_RIGHT = new Vec3(0.075, -0.10, 0);
    private static final Vec3 BONE_TIP = new Vec3(0.04, 0.31, -0.025);
    private static final Vec3 BONE_RIDGE = new Vec3(-0.01, 0.07, 0.085);
    private static final Color SOUL_LIGHT = new Color(0xD2A2FF);
    private static final Color SOUL_VIOLET = new Color(0x7535C4);
    private static final Color EMBER_LIGHT = new Color(0xE9C5FF);

    private record Scene(ClientLevel level, long start, Vec3 seal, Vec3 spawn, float phase) {
        float age(float partialTick) {
            return level.getGameTime() - start + partialTick;
        }

        Vec3 chest(int witherId, float partialTick) {
            if (level.getEntity(witherId) instanceof WeepingWitherEntity wither){
                return wither.getPosition(partialTick).add(0, wither.getBbHeight() * 0.65, 0);
            }
            return spawn.add(0, 2.4, 0);
        }
    }

    public static void start(ReliquarySummonPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null){
            return;
        }
        Vec3 altar = Vec3.atBottomCenterOf(packet.altar());
        double height = packet.hasCoffin() ? 8.94 : 6.25;
        float phase = (packet.altar().hashCode() & 255) * (Mth.TWO_PI / 256.0F);
        SCENES.put(packet.witherId(),
                new Scene(level, level.getGameTime(), altar.add(0, height, 0), altar.add(0, 2, 0), phase));
    }

    static float opacity(WitherBoss wither, float partialTick) {
        Scene scene = SCENES.get(wither.getId());
        return scene == null || scene.level != wither.level()
                ? 1.0F : Mth.lerp(ease(scene.age(partialTick), 5, REVEAL_TICK), 0.22F, 1.0F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SCENES.isEmpty()){
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        SCENES.values().removeIf(scene -> scene.level != minecraft.level || scene.age(0) >= DURATION);
        if (minecraft.isPaused()){
            return;
        }
        SCENES.forEach((witherId, scene) -> {
            emitEmber(scene);
            emitSouls(witherId, scene);
        });
    }

    private static void emitEmber(Scene scene) {
        int age = (int) scene.age(0);
        if (age < 4 || age > 26 || age % 2 != 0){
            return;
        }
        double angle = scene.phase + age * 2.4;
        double x = Math.cos(angle);
        double z = Math.sin(angle);
        Vec3 origin = scene.seal.add(x * 0.43, -0.55 - (age % 3) * 0.18, z * 0.43);
        WorldParticleBuilder.create(LodestoneParticleRegistry.SPARKLE_PARTICLE)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT).setFullBrightLighting()
                .setColorData(ColorParticleData.create(EMBER_LIGHT, SOUL_VIOLET).build())
                .setScaleData(GenericParticleData.create(0.095F, 0.025F, 0).build())
                .setTransparencyData(GenericParticleData.create(0.92F, 0).build())
                .setLifetime(9).setFrictionStrength(0.98F).setMotion(x * 0.035, -0.16, z * 0.035)
                .enableNoClip().spawn(scene.level, origin.x, origin.y, origin.z);
    }

    private static void emitSouls(int witherId, Scene scene) {
        int age = (int) scene.age(0);
        if (age < 8 || age > 26 || age % 2 != 0){
            return;
        }
        Vec3 chest = scene.chest(witherId, 1);
        double angle = scene.phase + age * 0.38;
        Vec3 underSeal = scene.seal.add(Mth.cos((float) angle) * 0.42, -0.85,
                                        Mth.sin((float) angle) * 0.42);
        soul(scene.level, underSeal, chest, 11, 0.30F);
        for (int i = 0; i < 3; i++){
            double orbit = angle + i * Mth.TWO_PI / 3;
            double radius = Mth.lerp(ease(age, 12, 28), 2.5, 0.85);
            Vec3 from = chest.add(Math.cos(orbit) * radius, (i - 1) * 0.48, Math.sin(orbit) * radius);
            soul(scene.level, from, chest, 10, 0.22F);
        }
        if (age == REVEAL_TICK){
            soul(scene.level, chest, chest, 9, 0.86F);
        }
    }

    private static void soul(ClientLevel level, Vec3 from, Vec3 to, int lifetime, float scale) {
        WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT).setFullBrightLighting()
                .setColorData(ColorParticleData.create(SOUL_LIGHT, SOUL_VIOLET).build())
                .setScaleData(GenericParticleData.create(scale * 0.6F, scale, 0).build())
                .setTransparencyData(GenericParticleData.create(0.24F, 0.88F, 0).build())
                .setLifetime(lifetime).setFrictionStrength(1).setMotion(to.subtract(from).scale(1.0 / lifetime))
                .enableNoClip().enableForcedSpawn().spawn(level, from.x, from.y, from.z);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SCENES.isEmpty()){
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        PoseStack poses = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        var buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer vertices = null;
        for (var entry : SCENES.entrySet()){
            Scene scene = entry.getValue();
            float age = scene.age(event.getPartialTick());
            Vec3 chest = scene.chest(entry.getKey(), event.getPartialTick());
            if (scene.level != minecraft.level || age < 0 || age >= DURATION
                || !event.getFrustum().isVisible(new AABB(scene.seal, chest).inflate(3.0))){
                continue;
            }
            if (vertices == null){
                vertices = buffers.getBuffer(EffectRenderState.TYPE);
            }
            poses.pushPose();
            translate(poses, scene.seal.subtract(camera));
            drawFlame(poses, vertices, age);
            poses.popPose();
            poses.pushPose();
            translate(poses, chest.subtract(camera));
            drawBones(poses, vertices, age, scene.phase);
            poses.popPose();
        }
        if (vertices != null){
            buffers.endBatch(EffectRenderState.TYPE);
        }
    }

    private static void drawFlame(PoseStack poses, VertexConsumer vertices, float age) {
        float burn = ease(age, 0, 5) * (1.0F - ease(age, 19, 32));
        if (burn <= 0.0F){
            return;
        }
        for (int plane = 0; plane < 2; plane++){
            poses.pushPose();
            poses.mulPose(Axis.YP.rotation(Mth.PI / 4 + plane * Mth.HALF_PI));
            Matrix4f matrix = poses.last().pose();
            float phase = age + plane * 5.5F;
            // The branches share one root under the seal but flare and shrink out of phase.
            flameTongue(vertices, matrix, phase, -0.28F, -0.36F, 0.91F, 0.24F, burn);
            flameTongue(vertices, matrix, phase + 3.1F, 0.27F, 0.29F, 1.08F, 0.26F, burn);
            flameTongue(vertices, matrix, phase + 6.8F, -0.015F, 0.04F, 1.44F, 0.32F, burn);
            poses.popPose();
        }
    }

    private record FlameRow(Vec3 left, Vec3 right, int color) {
        FlameRow(float x, float y, float halfWidth, int color) {
            this(new Vec3(x - halfWidth, y, 0), new Vec3(x + halfWidth, y, 0), color);
        }
    }

    private static void flameTongue(VertexConsumer vertices, Matrix4f matrix, float phase, float root,
                                    float lean, float length, float width, float burn) {
        float flicker = Mth.sin(phase * 0.92F) * 0.15F + Mth.sin(phase * 1.63F) * 0.10F;
        float height = length * Mth.lerp(burn, 0.54F, 1.0F) * (1 + flicker);
        float kink = Mth.sin(phase * 1.13F) * 0.17F;
        FlameRow base = new FlameRow(root, 0, width * 0.82F, argb(0xB575FF, burn * 0.93F));
        FlameRow core = new FlameRow(root + lean * 0.22F, -height * 0.22F, width,
                                     argb(0xE5C0FF, burn * 0.96F));
        FlameRow shoulder = new FlameRow(root + lean * 0.69F - kink * 0.35F, -height * 0.53F, width * 0.58F,
                                         argb(0x9D49ED, burn * 0.89F));
        FlameRow hook = new FlameRow(root + lean * 0.51F + kink * 0.47F, -height * 0.76F, width * 0.32F,
                                     argb(0x772CD1, burn * 0.72F));
        FlameRow tip = new FlameRow(root + lean + kink, -height, 0, argb(0x532082, burn * 0.24F));
        flameBand(vertices, matrix, base, core);
        flameBand(vertices, matrix, core, shoulder);
        flameBand(vertices, matrix, shoulder, hook);
        flameBand(vertices, matrix, hook, tip);
    }

    private static void flameBand(VertexConsumer vertices, Matrix4f matrix, FlameRow top, FlameRow bottom) {
        vertex(vertices, matrix, top.color, top.left);
        vertex(vertices, matrix, top.color, top.right);
        vertex(vertices, matrix, bottom.color, bottom.right);
        vertex(vertices, matrix, top.color, top.left);
        vertex(vertices, matrix, bottom.color, bottom.right);
        vertex(vertices, matrix, bottom.color, bottom.left);
    }

    private static void drawBones(PoseStack poses, VertexConsumer vertices, float age, float phase) {
        float alpha = ease(age, 2, 8) * (1.0F - ease(age, 24, 36));
        if (alpha <= 0.0F){
            return;
        }
        float collapse = ease(age, 13, 31);
        for (int i = 0; i < 9; i++){
            float angle = phase + i * Mth.TWO_PI / 9 + age * 0.14F + collapse * 1.1F;
            float orbit = Mth.lerp(collapse, 2.25F + (i % 3) * 0.29F, 0.30F);
            float lift = (Mth.sin(angle * 2) * 0.32F + (i % 3 - 1) * 0.56F) * (1 - collapse);
            poses.pushPose();
            poses.translate(Mth.cos(angle) * orbit, lift, Mth.sin(angle) * orbit);
            poses.mulPose(Axis.YP.rotation(-angle + age * 0.19F));
            poses.mulPose(Axis.ZP.rotation(i * 0.91F + age * 0.08F));
            float scale = (0.78F + (i % 4) * 0.13F) * Mth.lerp(collapse, 1, 0.34F);
            poses.scale(scale, scale, scale);
            drawBone(poses.last().pose(), vertices, alpha);
            poses.popPose();
        }
    }

    private static void drawBone(Matrix4f matrix, VertexConsumer vertices, float alpha) {
        int light = argb(0xE3CDCA, alpha * 0.94F);
        int dark = argb(0x8A727E, alpha * 0.94F);
        triangle(vertices, matrix, dark, BONE_BASE, BONE_RIGHT, BONE_TIP);
        triangle(vertices, matrix, dark, BONE_BASE, BONE_TIP, BONE_LEFT);
        triangle(vertices, matrix, light, BONE_BASE, BONE_LEFT, BONE_RIDGE);
        triangle(vertices, matrix, light, BONE_LEFT, BONE_TIP, BONE_RIDGE);
        triangle(vertices, matrix, dark, BONE_TIP, BONE_RIGHT, BONE_RIDGE);
        triangle(vertices, matrix, dark, BONE_RIGHT, BONE_BASE, BONE_RIDGE);
    }

    private static void translate(PoseStack poses, Vec3 offset) {
        poses.translate(offset.x, offset.y, offset.z);
    }

    private static void triangle(VertexConsumer vertices, Matrix4f matrix, int color, Vec3 a, Vec3 b, Vec3 c) {
        vertex(vertices, matrix, color, a);
        vertex(vertices, matrix, color, b);
        vertex(vertices, matrix, color, c);
    }

    private static void vertex(VertexConsumer vertices, Matrix4f matrix, int color, Vec3 point) {
        vertices.vertex(matrix, (float) point.x, (float) point.y, (float) point.z).color(color).endVertex();
    }

    private static float ease(float age, int start, int end) {
        float t = Mth.clamp((age - start) / (end - start), 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static int argb(int color, float alpha) {
        return ((int) (alpha * 255) << 24) | color;
    }

    private static final class EffectRenderState extends RenderStateShard {
        private static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_reliquary_summon", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.TRIANGLES,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE));

        private EffectRenderState() {
            super("maledict_reliquary_summon", () -> {}, () -> {});
        }
    }

    private ReliquarySummonEffects() {}
}
