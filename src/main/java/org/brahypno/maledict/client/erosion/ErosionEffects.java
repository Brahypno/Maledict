package org.brahypno.maledict.client.erosion;

import com.mojang.blaze3d.vertex.*;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.curio.priestess.DisjunctionEffects;
import org.brahypno.maledict.network.ErosionPacket;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;

import java.awt.Color;
import java.util.*;

import static org.brahypno.maledict.network.ErosionPacket.Kind.*;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class ErosionEffects {
    private record Cue(ErosionPacket packet, long start, int life) {}
    private static final List<Cue> CUES = new ArrayList<>();
    private static final Map<Integer, Integer> STAGES = new HashMap<>();
    private static final RenderType LIGHT = LodestoneRenderTypeRegistry.ADDITIVE_TEXTURE
            .applyAndCache(MalumRenderTypeTokens.CONCENTRATED_TRAIL);
    private static final Color IVORY = new Color(255, 239, 196), VIOLET = new Color(163, 94, 255),
            ICE = new Color(113, 218, 255), WHITE = new Color(255, 249, 255);
    private static final Color BLOOD = new Color(238, 24, 57), EMBER = new Color(255, 122, 71);
    private static final double TAU = 2 * Math.PI;

    public static void receive(ErosionPacket p) {
        var world = Minecraft.getInstance().level;
        if (world == null) return;
        if (p.kind() == STAGE) {
            STAGES.put(p.id(), p.value());
            return;
        }
        if (p.kind() == REMOVE) {
            STAGES.remove(p.id());
            return;
        }
        if (p.kind() == CANCEL || p.kind() == SEAL || p.kind() == CHANT || p.kind() == FLESH_RITUAL)
            CUES.removeIf(c -> c.packet.id() == p.id() && (c.packet.kind() == CHANT || c.packet.kind() == FLESH_RITUAL));
        if (p.kind() == CANCEL) return;
        if (CUES.size() >= 96) CUES.remove(0);
        CUES.add(new Cue(p, world.getGameTime(), switch (p.kind()) {
            case CHANT, FLESH_RITUAL -> p.value() + 2;
            case SEAL -> 22;
            case LINK -> 9;
            case CLASP -> 15;
            default -> 18;
        }));
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            CUES.clear();
            STAGES.clear();
        }
    }

    private final Minecraft mc = Minecraft.getInstance();
    private final PoseStack pose;
    private final MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
    private final VFXBuilders.WorldVFXBuilder glow = VFXBuilders.createWorld().setFormat(LIGHT.format()).setLight(0xF000F0);
    private final Vec3 eye;
    private final float partial;
    private int beams = 4200, copies = 12;

    private ErosionEffects(RenderLevelStageEvent event) {
        pose = event.getPoseStack();
        eye = event.getCamera().getPosition();
        partial = event.getPartialTick();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CUES.isEmpty() && STAGES.isEmpty()) return;
        var scene = new ErosionEffects(event);
        var world = scene.mc.level;
        if (world == null) return;
        long now = world.getGameTime();
        CUES.removeIf(c -> now - c.start >= c.life);
        for (Cue cue : CUES) {
            if (scene.eye.distanceToSqr(cue.packet.point()) > 64 * 64) continue;
            scene.draw(cue.packet, now - cue.start + scene.partial, cue.life);
        }
        int budget = 40;
        for (var entry : STAGES.entrySet()) {
            if (!(world.getEntity(entry.getKey()) instanceof LivingEntity body) || !body.isAlive()
                    || body.isInvisible() || body.distanceToSqr(scene.eye) > 32 * 32) continue;
            if (--budget < 0) break;
            scene.motes(body, entry.getValue(), (now % 3600) + scene.partial);
        }
        scene.buffers.endBatch();
    }

    private static Vec3 radial(double a) {return new Vec3(Math.cos(a), 0, Math.sin(a));}
    private static double sat(double x) {return Mth.clamp(x, 0, 1);}

    private void line(Vec3 a, Vec3 b, double width, Color tint, double alpha) {
        if (beams <= 0 || width <= .0001 || alpha <= .005 || a.distanceToSqr(b) < 1E-8) return;
        beams--;
        glow.setColor(tint).setVertexConsumer(buffers.getBuffer(LIGHT)).setAlpha((float) sat(alpha))
                .renderBeam(pose.last().pose(), a.subtract(eye), b.subtract(eye), (float) width * 5, Vec3.ZERO, end -> {});
    }

    private void ring(Vec3 o, Vec3 x, Vec3 y, double radius, double spin, int sides, int step,
                      double width, Color color, double opacity) {
        Vec3 prev = o.add(x.scale(radius * Math.cos(spin))).add(y.scale(radius * Math.sin(spin)));
        for (int n = 1; n <= sides; n++) {
            double a = spin + TAU * n * step / sides;
            Vec3 next = o.add(x.scale(radius * Math.cos(a))).add(y.scale(radius * Math.sin(a)));
            line(prev, next, width, color, opacity);
            prev = next;
        }
    }

    private void seal(Vec3 o, double r, double angle, double alpha) {
        Vec3 x = radial(0), z = radial(TAU / 4);
        ring(o, x, z, r, angle, 72, 1, .032, IVORY, alpha);
        ring(o, x, z, r * .98, angle, 72, 1, .095, VIOLET, alpha * .62);
        ring(o, x, z, r * .83, angle, 60, 1, .022, WHITE, alpha);
        ring(o, x, z, r * .82, angle, 12, 5, .023, ICE, alpha);
        ring(o, x, z, r * .65, -angle, 9, 4, .016, IVORY, alpha);
        ring(o, x, z, r * .41, -angle, 36, 1, .045, VIOLET, alpha);
        for (int i = 0; i < 36; i++) {
            Vec3 dir = radial(angle + TAU * i / 36);
            Vec3 tip = o.add(dir.scale(r * .96));
            line(tip, tip.lerp(o, i % 3 == 0 ? .19 : .045), .024, IVORY, alpha);
            if (i % 3 != 0) continue;
            Vec3 cross = new Vec3(-dir.z, 0, dir.x);
            ring(o.add(dir.scale(r * .91)), dir, cross, r * .067, 0, 4, 1, .023, WHITE, alpha);
            line(tip, tip.add(dir.scale(r * .13)), .04, VIOLET, alpha);
        }
    }

    private void draw(ErosionPacket p, float t, int life) {
        var entity = mc.level.getEntity(p.id());
        Vec3 o = p.point();
        Vec3 up = new Vec3(0, 1, 0);
        double u = sat(t / life), fade = 1 - u;
        switch (p.kind()) {
            case FLESH_RITUAL -> {
                if (entity == null) return;
                Vec3 center = entity.getPosition(partial).add(0, .06, 0);
                Vec3 x = radial(0), z = radial(TAU / 4);
                double r = 3.8 * (1 - Math.pow(fade, 4));
                double flash = .65 + .35 * Math.cos(t * .58);
                ring(center, x, z, r, u, 72, 1, .13, BLOOD, .7);
                ring(center, x, z, r * .96, u, 72, 1, .022, IVORY, flash);
                ring(center, x, z, r * .83, -u, 8, 3, .05, EMBER, .8);
                ring(center, x, z, r * .8, u, 8, 3, .035, BLOOD, 1);
                for (int i = 0; i < 16; i++) {
                    double a = i * TAU / 16 - u;
                    Vec3 tip = center.add(radial(a).scale(r * .89));
                    Vec3 tangent = radial(a + TAU / 4);
                    ring(tip, radial(a), tangent, r * .067, 0, 4, 1, .024, IVORY, .95);
                    Vec3 prev = tip;
                    for (int j = 1; j <= 9; j++) {
                        double h = j / 9.;
                        Vec3 next = center.add(radial(a + h * .8).scale(r * (.89 - h * h * .33)))
                                .add(0, h * u * (i % 2 == 0 ? 2.4 : 1.25), 0);
                        line(prev, next, .066 * (1 - h * .85), BLOOD, .95);
                        if (j == 9) line(next, next.add(0, .14, 0), .036, IVORY, flash);
                        prev = next;
                    }
                }
            }
            case FLESH_RISE -> {
                Vec3 center = o.add(0, .06, 0);
                Vec3 x = radial(0), z = radial(TAU / 4);
                ring(center, x, z, .87, t * .1, 28, 1, .11, BLOOD, fade);
                ring(center, x, z, .78, -t * .1, 7, 3, .033, IVORY, fade);
                for (int i = 0; i < 9; i++) {
                    Vec3 q = center.add(radial(i * 2.4).scale(.67));
                    Vec3 tip = q.add(0, (1.2 + i % 4 * .33) * Math.sin(u * Math.PI), 0);
                    line(q, tip, .09 * fade, BLOOD, fade);
                    line(tip, tip.add(0, .13, 0), .033, EMBER, fade);
                }
            }
            case CHANT, SEAL -> {
                boolean charge = p.kind() == CHANT;
                double progress = charge ? sat(t / Math.max(1, p.value())) : 1;
                double radius = 5 * (1 - Math.pow(1 - progress, 3));
                double high = charge ? 1 + 3.6 * progress : 4.6 * Math.pow(1 - sat(t / 5), 2);
                double light = charge ? sat(progress * 4) : sat(1 - (t - 4) / 11);
                Vec3 floor = o.add(0, .075, 0), crown = floor.add(0, high, 0);
                double angle = charge ? 1.5 * progress : 1.5 + u;
                seal(floor, radius, angle, light);
                if (high > .1) seal(crown, radius * .84, -angle, light * .95);
                for (int i = 0; i < 12; i++) {
                    Vec3 dir = radial(i * TAU / 12 + angle);
                    Vec3 base = floor.add(dir.scale(radius * .91));
                    if (charge && progress > .22) {
                        Vec3 sigil = base.add(0, high * .52, 0);
                        Vec3 tangent = new Vec3(-dir.z, 0, dir.x);
                        ring(sigil, tangent, up.scale(1.8), .23 * progress, 0, 4, 1, .023, IVORY, light);
                        ring(sigil, tangent, up, .12 * progress, t * .135, 3, 1, .024, ICE, light);
                    }
                    line(base, base.add(0, high, 0), charge ? .015 : .09, i % 2 == 0 ? ICE : IVORY, light * .7);
                    if (!charge) line(base, base.add(0, 7 * fade * fade, 0), .22 * fade, VIOLET, fade);
                }
                if (charge) {
                    if (entity instanceof LivingEntity caster) {
                        Vec3 forward = caster.getLookAngle();
                        Vec3 right = forward.cross(up).normalize();
                        Vec3 palm = caster.getEyePosition(partial).add(forward.scale(1.45)).add(0, -.32, 0);
                        ring(palm, right, forward.cross(right), .42, angle, 8, 3, .015, IVORY, light);
                        ring(palm, right, forward.cross(right), .46, -angle, 32, 1, .025, VIOLET, light);
                    }
                    for (int i = 0; i < 66; i++) {
                        double h = (u + i * .618) % 1;
                        Vec3 q = floor.add(radial(i * 2.4 + h * .45).scale(radius * (.54 + i % 9 * .052))).add(0, h * high, 0);
                        line(q, q.add(0, .16, 0), .023, i % 2 == 0 ? WHITE : VIOLET, Math.sin(h * Math.PI));
                    }
                } else {
                    line(floor, floor.add(0, 10, 0), 1.35 * fade * fade, IVORY, fade);
                    ring(floor, radial(0), radial(TAU / 4), 5 + u * 2, 0, 64, 1, .13 * fade, ICE, fade);
                    shards(floor, u, 5, 104);
                }
            }
            case CLASP -> {
                if (entity == null) return;
                Vec3 aim = o.subtract(entity.getEyePosition(partial)).normalize();
                Vec3 side = aim.cross(up).normalize();
                Vec3 origin = entity.getEyePosition(partial).add(aim.scale(.9)).add(side.scale(.32)).add(0, -.23, 0);
                Vec3 disc = o.add(aim.scale(.42));
                double r = .15 + 1.65 * Math.pow(1 - sat((t - 3) / 9), 2);
                ring(origin, side, up, .23 * fade, -u * 4, 7, 3, .018, IVORY, fade);
                ring(origin, side, up, .26 * fade, u * 4, 28, 1, .025, VIOLET, fade);
                for (int j = 0; j < 3; j++)
                    ring(disc, side, up, r * (1 - j * .17), (j % 2 == 0 ? t : -t) * .14,
                            j == 1 ? 9 : 36, j == 1 ? 4 : 1, .028, j == 1 ? WHITE : VIOLET, fade);
                for (int i = 0; i < 7; i++) {
                    Vec3 tip = o.add(side.scale(r * Math.sin(i * TAU / 7))).add(up.scale(r * Math.cos(i * TAU / 7)));
                    line(origin, tip, .012, ICE, fade);
                    line(tip, o.scale(2).subtract(tip), .03, IVORY, fade);
                }
                if (mc.level.getEntity(p.value()) instanceof LivingEntity body)
                    ghost(body, side.scale(.45 * fade), .45 * fade);
                shards(o, u, 1.1, 25);
            }
            case LINK -> {
                if (entity == null) return;
                Vec3 end = entity.getBoundingBox().getCenter();
                Vec3 prev = o;
                for (int i = 1; i <= 10; i++) {
                    Vec3 next = o.lerp(end, i / 10.).add(0, i == 10 ? 0 : .15 * Math.sin(i * 13.6 + t), 0);
                    line(prev, next, .04, IVORY, fade);
                    line(prev, next, .13, VIOLET, fade * .6);
                    prev = next;
                }
            }
            case BREAK -> {
                double punch = Math.pow(fade, 4);
                if (entity instanceof LivingEntity body) {
                    Vec3 side = eye.subtract(o).cross(up).normalize().scale(.74 * (1 - punch));
                    ghost(body, side, fade * .65);
                    ghost(body, side.reverse(), fade * .52);
                }
                line(o.add(0, -1, 0), o.add(0, 1.7, 0), .78 * punch, WHITE, fade);
                ring(o, radial(0), radial(TAU / 4), 1.85 * (1 - punch), 0, 36, 1, .054 * fade, IVORY, fade);
                for (int i = 0; i < 14; i++) {
                    Vec3 d = radial(i * 2.4).add(0, .8 * Math.sin(i * 13.9), 0);
                    line(o.add(d.scale(1 - punch)), o.add(d.scale(1.8 - punch)), .041 * fade, ICE, fade * fade);
                }
                shards(o, u, 1.3 + p.value() * .008, 36 + p.value() / 4);
            }
            default -> {}
        }
    }

    public static Vec3 riseOffset(LivingEntity mob, float partial) {
        for (var cue : CUES) {
            if (cue.packet.kind() != FLESH_RISE || cue.packet.value() != mob.getId()) continue;
            double u = sat((mob.level().getGameTime() - cue.start + partial) / 13.);
            return new Vec3(0, -mob.getBbHeight() * (1 - u * u * (3 - 2 * u)), 0);
        }
        return Vec3.ZERO;
    }

    private void ghost(LivingEntity body, Vec3 shift, double alpha) {
        if (copies-- <= 0 || body.isInvisible() || body == mc.player && mc.options.getCameraType().isFirstPerson()) return;
        DisjunctionEffects.model(body, partial, pose, buffers, body.getPosition(partial).subtract(eye).add(shift), (float) alpha);
    }

    private void shards(Vec3 o, double u, double radius, int count) {
        for (int i = 0; i < count; i++) {
            Vec3 dir = radial(i * 2.4);
            Vec3 center = o.add(dir.scale((1 - Math.pow(1 - u, 3)) * radius * (.42 + i % 13 / 17.)))
                    .add(0, u * (i % 11 * .41 + .2) - 3.2 * u * u, 0);
            Vec3 delta = new Vec3(.13 * Math.cos(i + u * 9), .16 * Math.sin(i + u * 9), .09).scale(1 - u);
            Vec3 a = center.add(delta), b = center.subtract(delta), c = center.add(dir.scale(.088 * (1 - u)));
            var matrix = pose.last().pose();
            var out = buffers.getBuffer(Flakes.TYPE);
            Vec3 edge = center.subtract(dir.scale(.05 * (1 - u)));
            int alpha = (int) (245 * (1 - u)) << 24;
            Vec3 local = a.subtract(eye);
            out.vertex(matrix, (float) local.x, (float) local.y, (float) local.z).color(alpha | 0xFFFFFF).endVertex();
            local = c.subtract(eye);
            out.vertex(matrix, (float) local.x, (float) local.y, (float) local.z).color(alpha | 0xA188B8).endVertex();
            local = b.subtract(eye);
            out.vertex(matrix, (float) local.x, (float) local.y, (float) local.z).color(alpha | 0x312643).endVertex();
            local = edge.subtract(eye);
            out.vertex(matrix, (float) local.x, (float) local.y, (float) local.z).color(alpha | 0x80D0ED).endVertex();
            line(a, b, .027, i % 3 == 0 ? VIOLET : WHITE, 1 - u);
            line(a, c, .015, ICE, 1 - u);
            line(b, c, .017, IVORY, 1 - u);
        }
    }

    private static final class Flakes extends RenderStateShard {
        static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_erosion_flakes", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL).setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE));

        private Flakes() {super("maledict_erosion_flakes", () -> {}, () -> {});}
    }

    private void motes(LivingEntity body, int stage, float time) {
        Vec3 base = body.getPosition(partial);
        double h = body.getBbHeight(), r = body.getBbWidth() * .59;
        for (int i = 0; i < 3 + stage * 2; i++) {
            double u = (time * .038 + i * .618) % 1;
            Vec3 q = base.add(radial(i * 2.4).scale(r + u * .25)).add(0, h * (1 - u), 0);
            line(q, q.add(.018, .055, 0), .019, IVORY, Math.sin(u * Math.PI));
        }
    }

    static int stage(LivingEntity body) {
        return STAGES.getOrDefault(body.getId(), 0);
    }
}
