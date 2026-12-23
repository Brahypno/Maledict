package org.brahypno.maledict.client.item.curio.priestess;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.item.curio.priestess.SoulEchoEntity;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.DisjunctionPacket;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class DisjunctionEffects {
    private static final Map<Integer, DisjunctionPacket> CASTS = new HashMap<>();

    public static void update(DisjunctionPacket packet) {
        if (packet.duration() <= 0)
            CASTS.remove(packet.caster());
        else
            CASTS.put(packet.caster(), packet);
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide())
            CASTS.clear();
    }

    @SubscribeEvent
    public static void renderCast(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CASTS.isEmpty())
            return;
        var mc = Minecraft.getInstance();
        var world = mc.level;
        if (world == null) return;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var pose = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        CASTS.values().removeIf(cast -> world.getGameTime() >= cast.start() + cast.duration());
        for (var cast : CASTS.values()) {
            if (!(world.getEntity(cast.caster()) instanceof LivingEntity caster) || !caster.isAlive()
                    || !(world.getEntity(cast.target()) instanceof LivingEntity body) || !body.isAlive())
                continue;
            float progress = Mth.clamp((world.getGameTime() - cast.start() + partial) / cast.duration(), 0, 1);
            Vec3 offset = SoulEchoEntity.offset(body, caster.getViewYRot(partial) * Mth.DEG_TO_RAD);
            Vec3 anchor = body.getPosition(partial).add(offset).subtract(event.getCamera().getPosition());
            pose.pushPose();
            pose.translate(anchor.x, anchor.y, anchor.z);
            render(body, partial, pose, buffers, offset.reverse(), anchor.reverse(), progress * 32 - 16);
            pose.popPose();
        }
        buffers.endBatch();
    }

    private static final java.awt.Color ICE = new java.awt.Color(183, 235, 255);
    private static final java.awt.Color ROSE = new java.awt.Color(255, 158, 215);
    private static final RenderType GLOW = LodestoneRenderTypes.ADDITIVE_TEXTURE
            .apply(MalumRenderTypeTokens.CONCENTRATED_TRAIL).getRenderType();
    private static final RenderType PALE = RenderType.entityTranslucentEmissive(
            ResourceLocation.fromNamespaceAndPath("maledict", "textures/misc/soul_light.png"));

    private static void render(LivingEntity body, float partial, PoseStack pose, MultiBufferSource buffers,
                               Vec3 origin, Vec3 camera, float t) {
        float height = body.getBbHeight();
        var glow = VFXBuilders.createWorld().setFormat(GLOW.format()).setLight(0xF000F0)
                .setColor(ICE);
        // Two colours of bismuth light spiral inward, then scatter at the break.
        Vec3 center = origin.add(0, height * .54, 0);
        for (int i = 0; i < 20; i++) {
            double phase = i * 2.4 + t * .13;
            double r = t < 8 ? ((i * .618 + (t + 16) / 14) % 1) : (t - 8) / 8;
            double radius = height * (t < 8 ? .73 - r * .63 : .15 + .76 * r);
            Vec3 point = center.add(Math.cos(phase) * radius, Math.sin(i * 3.7 + t * .08) * radius,
                                    Math.sin(phase) * radius);
            double size = .015 + .035 * Math.pow(Math.sin(phase * 3), 4);
            int alpha = (int) (220 * (t < 8 ? Math.sin(Math.PI * r) : (1 - r)));
            glow.setColor(i % 3 == 0 ? ROSE : ICE);
            thread(glow, pose, buffers, camera, point.add(0, -size, 0), point.add(0, size, 0), .009, alpha);
            thread(glow, pose, buffers, camera, point.add(origin.scale(-size)), point.add(origin.scale(size)), .006, alpha);
        }
        if (t < 0) return;
        glow.setColor(ICE);
        if (t < 8) {
            double jitter = 0.009 * t;
            Vec3 shift = new Vec3(Math.sin(t * 8), Math.cos(t * 5), Math.sin(t * 7)).scale(jitter);
            model(body, partial, pose, buffers, origin.add(shift), 0.26F + t * 0.04F);
            for (int i = 0; i < 14; i++) {
                double phase = (t / 6 + i * 0.618) % 1;
                Vec3 start = origin.add(0, height * 0.5, 0);
                Vec3 ray = new Vec3(Math.sin(i * 2.4), Math.cos(i * 4.3), Math.cos(i * 2.4)).scale(height * (1 - phase));
                thread(glow, pose, buffers, camera, start.add(ray), start.add(ray.scale(0.92)), .009, 165);
            }
            return;
        }
        float u = (t - 8) / 8;
        float pull = 1 - (float) Math.pow(1 - u, 6);
        Vec3 soul = origin.scale(1 - pull).add(0, height * .055 * Math.sin(Math.PI * u), 0);
        for (int i = 1; i <= 4; i++)
            model(body, partial, pose, buffers, soul.lerp(origin, i * .19), (1 - u) * (.24F - i * .04F));
        pose.pushPose();
        pose.translate(soul.x, soul.y, soul.z);
        SoulEchoRenderer.renderBody(body, body.getYRot(), partial, pose, buffers, .65F * pull);
        pose.popPose();
        model(body, partial, pose, buffers, soul, .5F * (1 - u));
        if (u < .35) {
            Vec3 front = new Vec3(Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector())
                    .scale(-body.getBbWidth() * .8);
            Vec3 a = origin.add(front).add(.19, -.18, .07);
            Vec3 b = origin.add(front).add(-.19, height + .25, -.07);
            thread(glow, pose, buffers, camera, a, b, .016, 255);
            thread(glow, pose, buffers, camera, a, b, .095, (int) (100 * (1 - u / .35)));
            model(body, partial, pose, buffers, origin, (float) (.82 * (1 - u / .35)));
        }
        for (int i = 0; i < 6; i++) {
            Vec3 a = origin.add(0, height * (.19 + i * .125), 0);
            Vec3 b = soul.add(0, height * (.25 + i * .112), 0);
            double snap = Mth.clamp((u - .16 - (i * 5 % 6) * .12) * 5, 0, 1);
            if (snap >= 1) continue;
            Vec3 mid = a.lerp(b, .45).add(0, .065 * Math.sin(i * 2 + t) * (1 - u), .07 * Math.cos(i));
            thread(glow, pose, buffers, camera, a, mid.lerp(a, snap), .009, 235);
            thread(glow, pose, buffers, camera, b, mid.lerp(b, snap), .009, 235);
        }
    }

    public static void model(LivingEntity body, float partial, PoseStack pose, MultiBufferSource buffers,
                              Vec3 offset, float alpha) {
        pose.pushPose();
        pose.translate(offset.x, offset.y, offset.z);
        pose.scale(1.008F, 1.008F, 1.008F);
        var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(body);
        renderer.render(body, body.getYRot(), partial, pose, type -> new SoulEchoVertexConsumer(
                buffers.getBuffer(type.format() == DefaultVertexFormat.NEW_ENTITY ? PALE : type), alpha, true), 0xF000F0);
        pose.popPose();
    }

    private static void thread(VFXBuilders.WorldVFXBuilder glow, PoseStack pose, MultiBufferSource buffers,
                               Vec3 camera, Vec3 a, Vec3 b, double width, int alpha) {
        if (a.distanceToSqr(b) < 1E-8)
            return;
        glow.setVertexConsumer(buffers.getBuffer(GLOW)).setAlpha(alpha / 255F)
                .renderBeam(pose.last(), a, b, (float) width * 5, camera, end -> {});
    }

    private DisjunctionEffects() {}
}
