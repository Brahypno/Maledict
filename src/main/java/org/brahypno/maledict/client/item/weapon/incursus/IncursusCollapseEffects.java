package org.brahypno.maledict.client.item.weapon.incursus;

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
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.demiurge.DemiurgeStatueEntity;
import org.brahypno.maledict.common.entity.vicissitude.FirstVicissitudeBossEntity;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.network.IncursusCollapsePacket;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class IncursusCollapseEffects {
    private static final int HOLD = 4;
    private static final int BREAK = 7;
    private static final int END = 19;
    private static final int SECTORS = 20;
    private static final List<Scene> SCENES = new ArrayList<>();

    private static final Matrix4f WORLD_VIEW = new Matrix4f();

    private record Scene(ClientLevel level, long start, @Nullable LivingEntity victim,
                         Vec3 center, float radius, List<Plate> plates) {
        // LivingEntityRenderer begins rotation at deathTime + partialTick - 1.
        // Negative age draws only the black silhouette before the first death tick.
        float age(float partialTick) {
            float elapsed = level.getGameTime() - start + partialTick;
            if (victim == null) return elapsed - 1;
            int ticks = victim instanceof EnderDragon dragon ? dragon.dragonDeathTime : victim.deathTime;
            if (ticks == 0) return elapsed < 3 ? -1 : elapsed - 3;
            int duration = 20;
            if (victim instanceof FirstVicissitudeBossEntity) duration = FirstVicissitudeBossEntity.DEATH_TICKS;
            else if (victim instanceof DemiurgeStatueEntity) duration = DemiurgeStatueEntity.DEATH_TICKS;
            else if (victim instanceof EnderDragon) duration = 200;
            float age = ticks + partialTick - 1;
            // Keep the opening crisp even for bosses with a long custom death sequence.
            if (age <= BREAK) return age;
            return BREAK + (age - BREAK) * (END - BREAK) / (duration - 1 - BREAK);
        }

        boolean finished() {
            return (victim != null && victim.isRemoved()) || age(0) >= END || level.getGameTime() - start > 205;
        }
    }
    private record Plate(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f pivot,
                         float speed, float spin, float depth) {}

    public static void spawn(IncursusCollapsePacket packet) {
        var level = Minecraft.getInstance().level;
        if (level == null || !MaledictConfig.INCURSUS_BOSS_COLLAPSE.get()) return;
        LivingEntity victim = level.getEntity(packet.victimId()) instanceof LivingEntity living ? living : null;
        SCENES.add(new Scene(level, level.getGameTime(), victim, packet.center(), packet.radius(),
                fracture(RandomSource.create(packet.seed()))));
    }

    // Shared vertices keep the horizon sealed until the cut. Two seams lie on the cut axis.
    private static List<Plate> fracture(RandomSource random) {
        List<Plate> plates = new ArrayList<>();
        Vector3f[] inner = new Vector3f[SECTORS];
        java.util.Arrays.fill(inner, new Vector3f());
        for (int ring = 1; ring <= 3; ring++) {
            Vector3f[] outer = new Vector3f[SECTORS];
            for (int i = 0; i < SECTORS; i++) {
                float angle = i * Mth.TWO_PI / SECTORS;
                if (i % (SECTORS / 2) != 0) angle += (random.nextFloat() - 0.5F) * 0.23F;
                float r = ring == 3 ? 1 : ring / 3F + (random.nextFloat() - 0.5F) * 0.26F;
                outer[i] = new Vector3f(r * Mth.cos(angle), r * Mth.sin(angle), 0);
            }
            for (int i = 0; i < SECTORS; i++) {
                int j = (i + 1) % SECTORS;
                Vector3f pivot = new Vector3f(inner[i]).add(outer[i]).add(outer[j]).add(inner[j]).mul(0.25F);
                plates.add(new Plate(inner[i], outer[i], outer[j], inner[j], pivot,
                        0.55F + random.nextFloat() * 1.45F, random.nextFloat() * 2 - 1, random.nextFloat() - 0.5F));
            }
            inner = outer;
        }
        return plates;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SCENES.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        SCENES.removeIf(scene -> scene.level != level || scene.finished());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(RenderLevelStageEvent event) {
        if (SCENES.isEmpty()) return;
        // Forge 1.20.1 passes the projection stack at AFTER_LEVEL. Keep the world's view
        // transform (including camera roll) so the solid disc can cover late spirit particles.
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            WORLD_VIEW.set(event.getPoseStack().last().pose());
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        var mc = Minecraft.getInstance();
        var camera = event.getCamera();
        var poses = new PoseStack();
        poses.mulPoseMatrix(WORLD_VIEW);
        var buffers = mc.renderBuffers().bufferSource();
        VertexConsumer out = null;
        for (Scene scene : SCENES) {
            if (scene.level != mc.level) continue;
            float age = scene.age(event.getPartialTick());
            if (age >= END || (scene.victim != null && scene.victim.isRemoved())) continue;
            Vec3 offset = scene.center.add(0, scene.radius * 0.24F, 0).subtract(camera.getPosition());
            float distance = (float) offset.length();
            if (distance < 0.15F) continue;
            if (out == null) out = buffers.getBuffer(Horizon.TYPE);
            poses.pushPose();
            // Project toward the viewer along the sightline, keeping the cut over the kill point.
            float radius = Math.min(scene.radius, distance * 0.36F);
            float projection = 1 - Math.min(0.45F, radius * 1.35F / distance);
            poses.translate(offset.x * projection, offset.y * projection, offset.z * projection);
            poses.mulPose(camera.rotation());
            float scale = radius * projection * (1 - 0.10F * progress(age, HOLD, BREAK));
            poses.scale(scale, scale, scale);
            draw(poses, out, scene, age);
            poses.popPose();
        }
        if (out != null) buffers.endBatch(Horizon.TYPE);
    }

    private static void draw(PoseStack poses, VertexConsumer out, Scene scene, float age) {
        float split = progress(age, HOLD, BREAK);
        float burst = progress(age, BREAK, END);
        poses.mulPose(Axis.ZP.rotation(0.37F));
        if (split == 0) {
            // A single seamless silhouette until the cut has crossed the entire disc.
            Matrix4f matrix = poses.last().pose();
            float x = 1, y = 0;
            for (int i = 1; i <= 96; i++) {
                float angle = i * Mth.TWO_PI / 96;
                float nx = Mth.cos(angle), ny = Mth.sin(angle);
                out.vertex(matrix, 0, 0, 0).color(0xFF000000).endVertex();
                out.vertex(matrix, x, y, 0).color(0xFF000000).endVertex();
                out.vertex(matrix, nx, ny, 0).color(0xFF000000).endVertex();
                out.vertex(matrix, 0, 0, 0).color(0xFF000000).endVertex();
                x = nx;
                y = ny;
            }
        } else {
            for (Plate plate : scene.plates) drawPlate(poses, out, plate, split, burst);
        }
        if (age >= 0) {
            float blur = progress(age, HOLD, END);
            blur = blur * blur * (3 - 2 * blur);
            float fade = 1 - blur;
            float width = 0.026F + 0.15F * blur;
            float length = 2.6F - 0.45F * blur;
            streak(out, poses.last().pose(), length, width * 3, color(0xFFFFFF, fade * 0.23F));
            streak(out, poses.last().pose(), length, width, color(0xFFFFFF, fade * 0.58F));
            streak(out, poses.last().pose(), length, width * 0.52F, color(0xFFFFFF, fade * fade));
        }
    }

    private static void drawPlate(PoseStack poses, VertexConsumer out, Plate p, float split, float burst) {
        float side = Math.signum(p.pivot.y);
        float flight = (float) Math.sqrt(burst) * p.speed;
        float shrink = (1 - burst * burst) * (1 - 0.055F * split);
        poses.pushPose();
        poses.translate(p.pivot.x * (1 + flight) + side * split * 0.13F,
                p.pivot.y * (1 + flight) + side * split * 0.045F - burst * burst * 0.7F, p.depth * flight);
        poses.mulPose(Axis.YP.rotation(p.spin * flight * 4));
        poses.mulPose(Axis.ZP.rotation(p.depth * flight * 3));
        poses.scale(shrink, shrink, shrink);
        poses.translate(-p.pivot.x, -p.pivot.y, 0);
        Matrix4f matrix = poses.last().pose();
        float opacity = 1 - burst * burst;
        int ink = color(0x000000, opacity);
        int rim = color(burst > 0 ? 0x242424 : 0x000000, opacity);
        vertex(out, matrix, p.a, ink);
        vertex(out, matrix, p.b, rim);
        vertex(out, matrix, p.c, ink);
        vertex(out, matrix, p.d, ink);
        if (burst > 0) {
            int edge = color(0xCCCCCC, opacity);
            vertex(out, matrix, p.b, edge);
            vertex(out, matrix, p.c, edge);
            out.vertex(matrix, Mth.lerp(0.15F, p.c.x, p.d.x), Mth.lerp(0.15F, p.c.y, p.d.y), 0).color(ink).endVertex();
            out.vertex(matrix, Mth.lerp(0.15F, p.b.x, p.a.x), Mth.lerp(0.15F, p.b.y, p.a.y), 0).color(ink).endVertex();
        }
        poses.popPose();
    }

    private static void vertex(VertexConsumer out, Matrix4f matrix, Vector3f point, int color) {
        out.vertex(matrix, point.x, point.y, point.z).color(color).endVertex();
    }

    private static void streak(VertexConsumer out, Matrix4f matrix, float length, float width, int color) {
        for (int side = -1; side <= 1; side += 2) {
            out.vertex(matrix, -length, 0, 0).color(color).endVertex();
            out.vertex(matrix, 0, side * width, 0).color(color & 0xFFFFFF).endVertex();
            out.vertex(matrix, length, 0, 0).color(color).endVertex();
            out.vertex(matrix, 0, 0, 0).color(color).endVertex();
        }
    }

    private static int color(int rgb, float opacity) {
        return (int) (255 * opacity) << 24 | rgb;
    }

    private static float progress(float age, int start, int end) {
        return Mth.clamp((age - start) / (end - start), 0, 1);
    }

    private static final class Horizon extends RenderStateShard {
        // Keep the cut above both halves of the disc.
        static final RenderType TYPE = RenderType.create(
                "maledict_incursus_collapse", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                32768, false, false, RenderType.CompositeState.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .createCompositeState(false));

        private Horizon() {
            super("maledict_incursus_collapse", () -> {}, () -> {});
        }
    }

    private IncursusCollapseEffects() {}
}
