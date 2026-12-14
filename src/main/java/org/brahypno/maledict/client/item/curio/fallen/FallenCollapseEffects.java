package org.brahypno.maledict.client.item.curio.fallen;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.joml.Matrix4f;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class FallenCollapseEffects {
    private static final int BREAK = 9;
    private static final int LIFE = 19;
    private static final List<Collapse> COLLAPSES = new ArrayList<>();

    public static void show(int id) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(id) instanceof LivingEntity target) {
            COLLAPSES.add(new Collapse(target, level.getGameTime()));
        }
    }

    // Adjacent strips share the same cross-section at every bend. Only the last point tapers to zero.
    private record Point(float x, float y, float wx, float wy, float time) {}

    private record Shard(List<Point> points, float vx, float vy, float vz, float spin) {}

    private static final class Collapse {
        final LivingEntity target;
        final long start;
        final List<Shard> shards = new ArrayList<>();
        final float depth;
        Vec3 center;
        float yaw;

        Collapse(LivingEntity target, long start) {
            this.target = target;
            this.start = start;
            depth = target.getBbWidth() * 0.57F;
            var random = RandomSource.create(start * 31 + target.getId());
            float w = Mth.clamp(target.getBbWidth() * 0.94F, 0.32F, 1.6F);
            float h = Mth.clamp(target.getBbHeight() * 0.52F, 0.32F, 1.8F);
            float phase = random.nextFloat();
            for (int i = 0; i < 7; i++) {
                float angle = phase + (i + random.nextFloat() * 0.52F) * Mth.TWO_PI / 7;
                float reach = 0.74F + 0.3F * random.nextFloat();
                float dx = w * reach * Mth.cos(angle), dy = h * reach * Mth.sin(angle);
                float delay = random.nextFloat() * 0.75F;
                var trunk = fracture(random, 0, 0, dx, dy, 8, 0.039F, delay);
                float side = random.nextBoolean() ? 1 : -1;
                for (int j : new int[]{2, 5}) {
                    Point root = trunk.get(j);
                    float fork = angle + side * (0.55F + 0.53F * random.nextFloat());
                    float length = 0.24F + 0.18F * random.nextFloat();
                    fracture(random, root.x, root.y, w * length * Mth.cos(fork),
                            h * length * Mth.sin(fork), 4, 0.016F, root.time);
                    side = -side;
                }
            }
        }

        private List<Point> fracture(RandomSource random, float x, float y, float dx, float dy,
                                     int steps, float width, float delay) {
            float length = Mth.sqrt(dx * dx + dy * dy);
            float ux = dx / length, uy = dy / length;
            var points = new ArrayList<Point>(steps + 1);
            for (int i = 0; i <= steps; i++) {
                float t = (float) i / steps;
                float bend = i == 0 ? 0 : (random.nextFloat() - 0.5F) * length * 1.55F / steps;
                float radius = width * (1 - t * t) * (0.7F + random.nextFloat() * 0.46F);
                points.add(new Point(x + dx * t - uy * bend, y + dy * t + ux * bend,
                        -uy * radius, ux * radius, delay + i * 0.59F));
            }
            // Break along a kink, keeping several connected edges on each flying piece.
            int split = steps == 8 ? 3 + random.nextInt(3) : steps;
            scatter(random, points.subList(0, split + 1), ux, uy);
            if (split < steps) scatter(random, points.subList(split, steps + 1), ux, uy);
            return points;
        }

        private void scatter(RandomSource random, List<Point> points, float ux, float uy) {
            float speed = 0.048F + random.nextFloat() * 0.09F;
            shards.add(new Shard(points, ux * speed, uy * speed + 0.04F,
                    random.nextFloat() * 0.14F - 0.06F, (random.nextFloat() - 0.5F) * 0.5F));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || COLLAPSES.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        COLLAPSES.removeIf(c -> level == null || c.target.level() != level || level.getGameTime() - c.start >= LIFE);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || COLLAPSES.isEmpty()) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        var poses = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        var camera = event.getCamera();
        float partial = event.getPartialTick();
        VertexConsumer vertices = null;
        for (Collapse c : COLLAPSES) {
            LivingEntity target = c.target;
            if (target.level() != mc.level || target.isInvisibleTo(mc.player)
                    || (target == camera.getEntity() && !camera.isDetached())) continue;
            float age = mc.level.getGameTime() - c.start + partial;
            if (age < 0 || age >= LIFE) continue;
            if (age < BREAK || c.center == null) {
                c.center = target.getPosition(partial).add(0, target.getBbHeight() * 0.52, 0);
                Vec3 view = camera.getPosition().subtract(c.center);
                c.yaw = (float) Math.atan2(view.x, view.z);
            }
            Vec3 offset = c.center.subtract(camera.getPosition());
            if (offset.lengthSqr() > 64 * 64) continue;
            if (vertices == null) vertices = buffers.getBuffer(FractureRenderState.TYPE);
            poses.pushPose();
            poses.translate(offset.x, offset.y, offset.z);
            poses.mulPose(Axis.YP.rotation(c.yaw));
            poses.translate(0, 0, c.depth);
            float t = Math.max(0, age - BREAK);
            float fade = 1 - t / (LIFE - BREAK);
            float flash = Mth.clamp(1 - Math.abs(age - BREAK) / 2.2F, 0, 1);
            for (Shard shard : c.shards) {
                Point pivot = shard.points.get(shard.points.size() / 2);
                poses.pushPose();
                poses.translate(pivot.x + shard.vx * t, pivot.y + shard.vy * t - 0.009F * t * t, shard.vz * t);
                poses.mulPose(Axis.ZP.rotation(shard.spin * t));
                poses.scale(fade, fade, fade);
                poses.translate(-pivot.x, -pivot.y, 0);
                draw(vertices, poses.last().pose(), shard.points, age, fade, flash);
                poses.popPose();
            }
            poses.popPose();
        }
        if (vertices != null) buffers.endBatch(FractureRenderState.TYPE);
    }

    private static void draw(VertexConsumer out, Matrix4f matrix, List<Point> points,
                             float age, float fade, float flash) {
        int alpha = (int) (255 * fade) << 24;
        int glow = ((int) ((108 + 95 * flash) * fade) << 24) | 0xAC26FF;
        int core = alpha | (flash > 0.5F ? 0xFFEBFF : 0xE4A1FF);
        float spread = 2.4F + flash * 2;
        for (int i = 1; i < points.size(); i++) {
            Point a = points.get(i - 1), b = points.get(i);
            if (age <= a.time) break;
            if (age < b.time) {
                float t = (age - a.time) / (b.time - a.time);
                b = new Point(Mth.lerp(t, a.x, b.x), Mth.lerp(t, a.y, b.y), 0, 0, age);
            }
            strip(out, matrix, a, b, -spread, 0, 0x8620FF, glow);
            strip(out, matrix, a, b, 0, spread, glow, 0x8620FF);
            strip(out, matrix, a, b, -1, 1, alpha | 0x20082E, alpha | 0x360949);
            strip(out, matrix, a, b, -0.66F, 0.66F, alpha | 0x7723BC, alpha | 0xAC42EF);
            float ridge = 0.21F + 0.2F * flash;
            strip(out, matrix, a, b, -ridge, ridge, core, core);
        }
    }

    private static void strip(VertexConsumer out, Matrix4f matrix, Point a, Point b,
                              float left, float right, int leftColor, int rightColor) {
        out.vertex(matrix, a.x + left * a.wx, a.y + left * a.wy, 0).color(leftColor).endVertex();
        out.vertex(matrix, b.x + left * b.wx, b.y + left * b.wy, 0).color(leftColor).endVertex();
        out.vertex(matrix, b.x + right * b.wx, b.y + right * b.wy, 0).color(rightColor).endVertex();
        out.vertex(matrix, a.x + right * a.wx, a.y + right * a.wy, 0).color(rightColor).endVertex();
    }

    private static final class FractureRenderState extends RenderStateShard {
        static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_fallen_collapse", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE));

        private FractureRenderState() {
            super("maledict_fallen_collapse", () -> {}, () -> {});
        }
    }

    private FallenCollapseEffects() {}
}
