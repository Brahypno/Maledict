package org.brahypno.maledict.client.item.curio;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.curio.ThreadWeb.Anchor;
import org.brahypno.maledict.common.item.curio.PuppetThreads;
import org.brahypno.maledict.common.item.curio.ThreadBindingEntity;
import org.brahypno.maledict.network.PuppetThreadPacket;
import org.brahypno.maledict.registry.MaledictEntities;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class PuppetThreadEffects {
    private static float reach(float time, int index) {
        return Mth.clamp((time - index * 1.35f) / 3.5f, 0, 1);
    }

    private static final int DARK = 0x500e27;

    private record Cast(int start, ThreadBindingEntity[] bindings) {
        void clear() {
            for (var binding : bindings) if (binding != null) binding.discard();
        }
    }
    private static final Map<Integer, Cast> CASTS = new HashMap<>();
    private static Matrix4f projection;
    private static Anchor[] ends;

    static boolean targeting(int id) {
        for (var cast : CASTS.values())
            for (var binding : cast.bindings)
                if (binding != null && binding.target().getId() == id) return true;
        return false;
    }

    static float castAge(Player player, float partial) {
        Cast cast = CASTS.get(player.getId());
        return cast == null ? -1 : player.tickCount - cast.start + partial;
    }

    public static void start(PuppetThreadPacket packet) {
        var level = Minecraft.getInstance().level;
        var old = CASTS.remove(packet.player());
        if (old != null) old.clear();
        if (packet.targets().length == 0 || level == null || !(level.getEntity(packet.player()) instanceof Player player)) return;
        var bindings = new ThreadBindingEntity[packet.targets().length];
        for (int i = 0; i < bindings.length; i++) {
            if (!(level.getEntity(packet.targets()[i]) instanceof LivingEntity body)) continue;
            var binding = new ThreadBindingEntity(MaledictEntities.THREAD_BINDING.get(), level);
            binding.attach(body);
            int id = -binding.getId();
            while (level.getEntity(id) != null) id--;
            binding.setId(id);
            level.putNonPlayerEntity(id, binding);
            bindings[i] = binding;
        }
        CASTS.put(packet.player(), new Cast(player.tickCount, bindings));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        var world = Minecraft.getInstance().level;
        if (event.phase == TickEvent.Phase.END && world != null)
            CASTS.entrySet().removeIf(entry -> {
                if (world.getEntity(entry.getKey()) instanceof Player player && player.isAlive()
                        && player.tickCount - entry.getValue().start < PuppetThreads.END) return false;
                entry.getValue().clear();
                return true;
            });
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            CASTS.clear();
            ThreadSurface.clear();
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            ThreadSurface.clear();
            ThreadBracelet.clear();
            projection = null;
            ends = null;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CASTS.isEmpty()) return;
        var mc = Minecraft.getInstance();
        var world = mc.level;
        if (world == null) return;
        var camera = event.getCamera();
        Vec3 eye = camera.getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        var thread = new ThreadMesh(buffers.getBuffer(Silk.TYPE), event.getPoseStack().last().pose(),
                new Vec3(camera.getLeftVector()), new Vec3(camera.getUpVector()));
        float partial = event.getPartialTick();
        CASTS.forEach((id, cast) -> {
            if (!(world.getEntity(id) instanceof Player player) || player.isInvisibleTo(mc.player)) return;
            float t = player.tickCount - cast.start() + partial;
            float taut = Mth.clamp((t - 9) / 3, 0, 1);
            float burst = Mth.clamp((t - PuppetThreads.STRIKE - 1) / 4, 0, 1);
            // Include the scheduled targets in the direction of the bundle
            // from the outset, so launching a new thread never jerks the rest.
            Anchor[] anchors = new Anchor[cast.bindings.length];
            for (int i = 0; i < cast.bindings.length; i++) {
                var binding = cast.bindings[i];
                if (binding == null || binding.isRemoved() || !binding.target().isAlive()) continue;
                LivingEntity target = binding.target();
                float reach = reach(t, i);
                Vec3 center = target.getPosition(partial).subtract(eye).add(0, target.getBbHeight() * 0.51, 0);
                Vec3 towardCaster = player.getEyePosition(partial).subtract(eye).subtract(center);
                Vec3 front = binding.direction(towardCaster, partial, reach >= 1);
                var surface = new ThreadSurface(target, thread.matrix(), center, front, partial);
                float landing = i * 1.35f + 3.5f;
                float spread = Mth.clamp((t - landing) / Math.min(4.8f, PuppetThreads.STRIKE - landing), 0, 1);
                anchors[i] = new ThreadWeb(surface, thread, target.getBbWidth(), target.getBbHeight(),
                        spread, taut).draw(burst, i);
            }
            if (camera.getEntity() == player && !camera.isDetached() && !mc.options.hideGui && !player.isInvisible()) {
                projection = new Matrix4f(event.getProjectionMatrix()).mul(thread.matrix());
                ends = anchors;
            } else {
                Vec3 wrist = ThreadBracelet.wrist(player.getId(), thread.matrix());
                if (wrist == null) wrist = player.getRopeHoldPosition(partial).subtract(eye);
                thread.leads(wrist, anchors, taut, burst, t, false);
            }
        });
        buffers.endBatch(Silk.TYPE);
    }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || event.getHand() != InteractionHand.MAIN_HAND
                || player.isInvisible() || projection == null) return;
        float t = castAge(player, event.getPartialTick());
        if (t < 0) return;
        ThreadBracelet.hand(event, player, t, tip -> handLeads(event.getMultiBufferSource(), tip, t));
    }

    private static void handLeads(MultiBufferSource buffers, Vec3 tip, float t) {
        float taut = Mth.clamp((t - 9) / 3, 0, 1);
        // The hand and the world use different FOVs. Reproject the same web knot into the hand pass.
        var matrix = new Matrix4f(RenderSystem.getProjectionMatrix()).invert().mul(projection);
        if (buffers instanceof MultiBufferSource.BufferSource source) source.endBatch();
        float burst = Mth.clamp((t - PuppetThreads.STRIKE - 1) / 4, 0, 1);
        var mesh = new ThreadMesh(buffers.getBuffer(Silk.TYPE), new Matrix4f(),
                new Vec3(1, 0, 0), new Vec3(0, 1, 0));
        Anchor[] projected = new Anchor[ends.length];
        for (int i = 0; i < ends.length; i++) {
            if (ends[i] != null) projected[i] = ends[i].project(matrix);
        }
        mesh.leads(tip, projected, taut, burst, t, true);
        if (buffers instanceof MultiBufferSource.BufferSource source) source.endBatch(Silk.TYPE);
    }

    record ThreadMesh(VertexConsumer out, Matrix4f matrix, Vec3 across, Vec3 up) {
        void leads(Vec3 gem, Anchor[] anchors, float taut, float burst, float time, boolean firstPerson) {
            var bundle = ThreadLead.bundle(gem, anchors, firstPerson, taut);
            for (int i = 0; i < anchors.length; i++) {
                Anchor target = anchors[i];
                float progress = reach(time, i);
                if (target == null || progress <= 0) continue;
                ThreadLead lead = bundle.to(target);
                if (target.split() > 0) fork(lead, target);
                strand(lead, progress, burst, time, i);
            }
        }

        private void strand(ThreadLead lead, float reach, float burst, float time, int index) {
            int count = Mth.clamp((int) (lead.start().distanceTo(lead.end()) * 7), lead.bundled() ? 56 : 32, 112);
            Vec3 prev = lead.start();
            for (int j = 1; j <= count; j++) {
                double u = Math.min(reach, (double) j / count);
                Vec3 next = lead.at(u);
                if (burst == 0) {
                    double root = Math.exp(-u * 12);
                    double glint = Math.max(0, 1 - Math.abs(u * 6 - time + index * 1.35) * 1.5);
                    double gauge = width(next) * (1.80 + 2.40 * root + 0.48 * u * u);
                    band(prev, next, gauge, Math.min(1, 1.6 * root + 0.55 * glint));
                } else if (j % (lead.bundled() ? 7 : 4) == 0 && u > 0.13) {
                    scatter(next, next.subtract(prev), j + index * 11, burst);
                }
                if (u >= reach) break;
                prev = next;
            }
        }

        // Attach the two branches to the inner scallops across the incoming thread.
        private void fork(ThreadLead lead, Anchor target) {
            Vec3 start = lead.at(0.72), end = lead.end();
            Vec3 normal = start.cross(end).normalize();
            Vec3 a = target.riseLeft(), b = target.riseRight();
            Vec3 c = target.fallLeft(), d = target.fallRight();
            if (a == null || b == null || c == null || d == null) return;
            double rise = Math.abs(a.subtract(b).dot(normal));
            double fall = Math.abs(c.subtract(d).dot(normal));
            // Fade between diagonals as the wearer moves past the knot.
            double blend = Mth.clamp(0.5 + 2.5 * (rise - fall) / Math.max(rise + fall, 1e-6), 0, 1);
            forkPair(lead, target.split(), a, b, rise, blend);
            forkPair(lead, target.split(), c, d, fall, 1 - blend);
        }

        private void forkPair(ThreadLead lead, double split, Vec3 a, Vec3 b, double span, double weight) {
            if (weight <= 0 || span < width(lead.end()) * 4) return;
            double minimum = lead.clearance().lengthSqr() > 1e-8 ? 0.24 : 0;
            double portion = Mth.clamp(1.42 * span / lead.start().distanceTo(lead.end()), minimum, 0.36) * split;
            Vec3 root = lead.at(1 - portion);
            Vec3 bend = lead.at(1 - portion * 0.41);
            branch(root, bend, lead.end().lerp(a, split), weight);
            branch(root, bend, lead.end().lerp(b, split), weight);
        }

        private void branch(Vec3 root, Vec3 bend, Vec3 tip, double weight) {
            Vec3 prev = root;
            for (int i = 1; i <= 12; i++) {
                double t = i / 12.0;
                Vec3 next = root.lerp(bend, t).lerp(bend.lerp(tip, t), t);
                filament(prev, next, weight * width(next) * (1.50 - 1.32 * t * (1 - t)), 0xc73551);
                prev = next;
            }
        }

        void filament(Vec3 a, Vec3 b, double width, int color) {
            Vec3 normal = a.cross(b).normalize().scale(width * 0.5);
            quad(a.subtract(normal), b.subtract(normal), b.add(normal), a.add(normal), color);
        }

        // One dark selvedge and one lit edge keep each band readable against bright and dark skins.
        void band(Vec3 a, Vec3 b, double width, double glint) {
            Vec3 n = a.cross(b).normalize().scale(width * 0.5);
            Vec3 overlap = b.subtract(a).normalize().scale(0.08 * width);
            a = a.subtract(overlap);
            b = b.add(overlap);
            Vec3 edge = n.scale(0.46);
            int color = net.minecraft.util.FastColor.ARGB32.lerp((float) glint, 0xaa2441, 0xf4775f);
            quad(a.subtract(n), b.subtract(n), b.subtract(edge), a.subtract(edge), 0x57152d);
            quad(a.subtract(edge), b.subtract(edge), b.add(edge), a.add(edge), color);
            quad(a.add(edge), b.add(edge), b.add(n), a.add(n), 0xe44960);
        }

        void scatter(Vec3 point, Vec3 direction, int seed, float age) {
            double angle = seed * 2.4;
            Vec3 p = point.add(Math.cos(angle) * age * 0.31,
                    age * (0.17 + 0.31 * Math.sin(angle * 3) - age * 0.37), Math.sin(angle) * age * 0.31);
            // Break along the projected thread. Cap both dimensions near the camera.
            Vec3 axis = across.scale(direction.dot(across)).add(up.scale(direction.dot(up))).normalize();
            double length = Math.min(0.115, p.length() * 0.019) * (1 - age);
            Vec3 end = p.add(axis.scale(length));
            ribbon(p, end, seed % 2 == 0 ? 0x941830 : 0xb72636, 0.55 * (1 - age));
        }

        void ribbon(Vec3 a, Vec3 b, int color, double scale) {
            Vec3 normal = a.cross(b).normalize().scale(scale);
            Vec3 l = normal.scale(width(a)), r = normal.scale(width(b));
            quad(a.subtract(l), b.subtract(r), b, a, DARK);
            quad(a, b, b.add(r), a.add(l), color);
        }

        static double width(Vec3 p) {
            return Math.min(p.length() * 0.0038, 0.026);
        }

        void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
            color |= 0xff000000;
            vertex(a, color);
            vertex(b, color);
            vertex(c, color);
            vertex(d, color);
        }

        void vertex(Vec3 point, int color) {
            out.vertex(matrix, (float) point.x, (float) point.y, (float) point.z).color(color).endVertex();
        }
    }

    private static final class Silk extends RenderStateShard {
        static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_puppet_threads", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE));

        private Silk() { super("maledict_puppet_threads", () -> {}, () -> {}); }
    }

    private PuppetThreadEffects() {}
}
