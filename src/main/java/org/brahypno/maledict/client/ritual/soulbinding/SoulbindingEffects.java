package org.brahypno.maledict.client.ritual.soulbinding;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.sammy.malum.registry.common.MalumParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.curio.priestess.SoulEchoRenderer;
import org.brahypno.maledict.common.item.curio.priestess.SoulEchoEntity;
import org.brahypno.maledict.common.ritual.soulbinding.SoulbindingData;
import org.brahypno.maledict.network.clientbound.SoulbindingEffectPacket;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleTypes;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.data.spin.SpinParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;
import team.lodestar.lodestone.systems.particle.world.behaviors.DirectionalParticleBehavior;
import team.lodestar.lodestone.systems.particle.world.type.LodestoneWorldParticleType;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class SoulbindingEffects {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Color SHADOW = new Color(28, 15, 44);
    private static final Color VIOLET = new Color(166, 110, 239);
    private static final Color TEAL = new Color(124, 236, 228);
    private static final Color PALE = new Color(231, 249, 255);
    private static final int APPEARED = 12;
    private static final int COLLAPSED = 23;
    private static final int ARRIVED = 34;
    private static final List<CaptureScene> CAPTURES = new ArrayList<>();
    private static final MultiBufferSource.BufferSource ECHO_BUFFERS = MultiBufferSource.immediate(new ByteBufferBuilder(256));
    @Nullable
    private static WorldView worldView;

    public static void spawn(SoulbindingEffectPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        var capture = packet.capture();
        if (capture == null) {
            rite(level, packet.origin(), packet.soulwood());
            return;
        }
        CAPTURES.add(new CaptureScene(level, packet.origin(), capture, level.getGameTime()));
        sigil(level, capture.feet());
    }

    private static void rite(ClientLevel level, Vec3 crown, boolean soulwood) {
        Color color = soulwood ? VIOLET : TEAL;
        for (int i = 0; i < 20; i++) {
            double angle = i * Mth.TWO_PI / 20;
            Vec3 radial = radial(angle);
            Vec3 tangent = radial(angle + (soulwood ? 1 : -1) * Mth.HALF_PI);
            Vec3 source = crown.add(radial.scale(0.32 + 0.06 * (i % 3)));
            Vec3 motion = tangent.scale(0.042).subtract(radial.scale(0.018)).add(0, 0.13 + 0.02 * (i % 4), 0);
            var spark = light(MalumParticles.SPARK.get(), color, PALE, 0.13F, 14 + i % 5);
            spawn(spark.setMotion(motion).setGravity(0.22F), level, source);
            if (i % 2 == 0) {
                var smoke = light(MalumParticles.STRANGE_SMOKE.get(), SHADOW, color, 0.34F, 24);
                spawn(smoke.setMotion(motion.scale(0.55)), level, source);
            }
        }
        for (int i = 0; i < 3; i++) {
            // Three closing frames echo the three poles and the Well's square particles.
            var frame = WorldParticleBuilder.create(MalumParticles.SQUARE)
                    .setBehavior(DirectionalParticleBehavior.directional(UP))
                    .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                    .setColorData(ColorParticleData.create(color, SHADOW).build())
                    .setScaleData(GenericParticleData.create(0.65F + 0.22F * i, 0.04F).build())
                    .setTransparencyData(GenericParticleData.create(0.85F, 0.5F, 0).build())
                    .setSpinData(SpinParticleData.create(soulwood ? 0.06F : -0.06F).setSpinOffset(i * 0.36F).build())
                    .setLifetime(18 + 3 * i).setMotion(0, 0.045, 0).enableNoClip();
            spawn(frame, level, crown.add(0, 0.27 * i, 0));
        }
    }

    private static void sigil(ClientLevel level, Vec3 feet) {
        Vec3 from = feet.add(0, 0.15, 0);
        var hit = level.clip(new ClipContext(from, feet.subtract(0, 2.5, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        Vec3 center = (hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : feet).add(0, 0.04, 0);
        var circle = WorldParticleBuilder.create(MalumParticles.RADIAL_DISPLAY)
                .setBehavior(DirectionalParticleBehavior.directional(UP))
                .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setColorData(ColorParticleData.create(TEAL, VIOLET).build())
                .setScaleData(GenericParticleData.create(0.35F, 1.35F, 1.1F).build())
                .setTransparencyData(GenericParticleData.create(0.16F, 0.95F, 0).build())
                .setSpinData(SpinParticleData.create(-0.023F).build())
                .setLifetime(42).enableNoClip().enableForcedSpawn();
        spawn(circle, level, center);
        for (int i = 0; i < 8; i++) {
            Vec3 mark = center.add(radial(i * Mth.TWO_PI / 8).scale(0.98));
            var flame = light(LodestoneParticleTypes.WISP_PARTICLE.get(), TEAL, VIOLET, 0.15F, 18 + i % 3);
            spawn(flame.setMotion(0, 0.045, 0), level, mark);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        CAPTURES.removeIf(scene -> scene.level != client.level || scene.tick());
        if (CAPTURES.isEmpty()) worldView = null;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CAPTURES.isEmpty()) {
            return;
        }
        var worldToScreen = new Matrix4f(event.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix())
                .mul(event.getPoseStack().last().pose());
        worldView = new WorldView(event.getCamera().getPosition(), worldToScreen.invert());
        for (CaptureScene scene : CAPTURES) {
            if (scene.level == Minecraft.getInstance().level) {
                if (scene.thirdPersonSample != null) {
                    scene.toolAnchor = worldView.worldPosition(scene.thirdPersonSample);
                    scene.firstPersonTool = false;
                    scene.thirdPersonSample = null;
                }
                scene.renderEcho(event);
            }
        }
        ECHO_BUFFERS.endBatch();
    }

    public static void sampleHeldTool(ItemStack stack, ItemDisplayContext display, boolean leftHand, Matrix4fc modelPose) {
        if (CAPTURES.isEmpty() || !(display.firstPerson() || display == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                                  || display == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
            || SoulbindingData.state(stack) != SoulbindingData.State.BOUND) {
            return;
        }
        for (CaptureScene scene : CAPTURES) {
            if (!(scene.level.getEntity(scene.capture.ownerId()) instanceof Player owner)
                || owner.getMainHandItem() != stack
                || leftHand != (owner.getMainArm() == HumanoidArm.LEFT)) {
                continue;
            }
            // Local origin maps to the center of the model after ItemRenderer's half-block translation.
            var modelToScreen = new Matrix4f(RenderSystem.getProjectionMatrix())
                    .mul(RenderSystem.getModelViewMatrix()).mul(modelPose);
            Vector3f point = modelToScreen.transformProject(new Vector3f());
            if (!point.isFinite()) {
                continue;
            }
            if (display.firstPerson()) {
                if (worldView != null) {
                    scene.toolAnchor = worldView.worldPosition(point);
                    scene.firstPersonTool = true;
                }
            } else {
                // The held layer renders before the world stage captures the matching camera matrices.
                scene.thirdPersonSample = point;
            }
        }
    }

    private record WorldView(Vec3 camera, Matrix4f screenToWorld) {
        Vec3 worldPosition(Vector3f point) {
            return camera.add(new Vec3(screenToWorld.transformProject(point, new Vector3f())));
        }
    }

    private static final class CaptureScene {
        private final ClientLevel level;
        @Nullable
        private LivingEntity body;
        @Nullable
        private LivingEntity fallbackBody;
        private final Vec3 origin;
        private final SoulbindingEffectPacket.Capture capture;
        private final long start;
        @Nullable
        private Vector3f thirdPersonSample;
        @Nullable
        private Vec3 toolAnchor;
        private boolean firstPersonTool;

        private CaptureScene(ClientLevel level, Vec3 origin,
                             SoulbindingEffectPacket.Capture capture, long start) {
            this.level = level;
            this.origin = origin;
            this.capture = capture;
            this.start = start;
            if (capture.targetType() != null && capture.targetType() != EntityType.PLAYER
                && !(level.getEntity(capture.targetId()) instanceof LivingEntity)
                && capture.targetType().create(level) instanceof LivingEntity fallback && !(fallback instanceof SoulEchoEntity)) {
                // A quick kill can reach an observer before the victim's spawn packet. The fallback never joins the level.
                fallback.moveTo(origin.x, origin.y, origin.z, capture.yaw(), 0);
                fallback.yBodyRot = fallback.yBodyRotO = capture.yaw();
                fallback.yHeadRot = fallback.yHeadRotO = capture.yaw();
                fallbackBody = fallback;
            }
        }

        private Vec3 center(float age) {
            double rise = Mth.lerp(progress(age, 0, APPEARED), 0.25F, 0.65F);
            return origin.add(0, capture.height() * 0.5 + rise, 0);
        }

        private void renderEcho(RenderLevelStageEvent event) {
            float age = level.getGameTime() - start + event.getPartialTick().getGameTimeDeltaPartialTick(false);
            if (age >= COLLAPSED) {
                return;
            }
            if (body == null && level.getEntity(capture.targetId()) instanceof LivingEntity living
                && !(living instanceof SoulEchoEntity)) {
                body = living;
                fallbackBody = null;
            }
            LivingEntity model = body == null ? fallbackBody : body;
            if (model == null) {
                return;
            }
            float appear = progress(age, 0, 5);
            float collapse = progress(age, APPEARED, COLLAPSED);
            float scale = Mth.lerp(appear, 0.88F, 1) * (1 - collapse * 0.94F);
            Vec3 offset = center(age).subtract(event.getCamera().getPosition());
            var pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(offset.x, offset.y, offset.z);
            pose.scale(scale, scale, scale);
            pose.translate(0, -capture.height() * 0.5, 0);
            int deathTime = model.deathTime;
            int hurtTime = model.hurtTime;
            try {
                // A standing echo has risen out of the falling corpse. Suppress only its render-time death roll and red tint.
                model.deathTime = 0;
                model.hurtTime = 0;
                SoulEchoRenderer.renderBody(model, capture.yaw(), event.getPartialTick().getGameTimeDeltaPartialTick(false), pose, ECHO_BUFFERS,
                        Mth.lerp(appear, 0.10F, 0.32F) * (1 - 0.6F * collapse));
            } finally {
                model.deathTime = deathTime;
                model.hurtTime = hurtTime;
                pose.popPose();
            }
        }

        private boolean tick() {
            long age = level.getGameTime() - start;
            if (age < APPEARED) {
                if (age % 3 == 0) {
                    Vec3 point = center(age).add(radial(age * 0.9).scale(0.37));
                    spawn(light(LodestoneParticleTypes.WISP_PARTICLE.get(), PALE, TEAL, 0.095F, 8), level, point);
                }
                return false;
            }
            if (age < COLLAPSED) {
                float closing = progress(age, APPEARED, COLLAPSED);
                double radius = (1 - closing) * Mth.clamp(capture.height() * 0.43, 0.38, 1.6);
                for (int i = 0; i < 3; i++) {
                    Vec3 point = center(age).add(radial(age * 0.72 + i * Mth.TWO_PI / 3).scale(radius))
                            .add(0, (i - 1) * radius * 0.52, 0);
                    spawn(light(LodestoneParticleTypes.WISP_PARTICLE.get(), TEAL, VIOLET, 0.11F, 6), level, point);
                }
                return false;
            }
            Vec3 hand = toolAnchor == null ? capture.feet().add(0, 0.9, 0) : toolAnchor;
            if (age >= ARRIVED) {
                float size = firstPersonTool ? 0.065F : 0.18F;
                spawn(light(LodestoneParticleTypes.SPARKLE_PARTICLE.get(), PALE, VIOLET, size, 7), level, hand);
                return true;
            }
            float t = Mth.clamp((age - COLLAPSED) / (float) (ARRIVED - COLLAPSED), 0, 1);
            Vec3 point = center(COLLAPSED).lerp(hand, t * t).add(0, 0.67 * Math.sin(Math.PI * t), 0);
            float endScale = firstPersonTool ? 0.035F : 0.08F;
            float size = Mth.lerp(t * t, 0.24F, endScale);
            spawn(light(LodestoneParticleTypes.WISP_PARTICLE.get(), PALE, TEAL, size, 5), level, point);
            spawn(light(LodestoneParticleTypes.WISP_PARTICLE.get(), VIOLET, TEAL, size * 0.4F, 8), level,
                    point.add(radial(age * 1.5).scale(0.10 * (1 - t))));
            return false;
        }
    }

    private static float progress(float age, int start, int end) {
        float t = Mth.clamp((age - start) / (end - start), 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static Vec3 radial(double angle) {
        return new Vec3(Math.cos(angle), 0, Math.sin(angle));
    }

    private static WorldParticleBuilder light(LodestoneWorldParticleType type, Color start, Color end,
                                              float scale, int lifetime) {
        return WorldParticleBuilder.create(type).setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                .setColorData(ColorParticleData.create(start, end).build())
                .setScaleData(GenericParticleData.create(scale, scale * 0.7F, 0).build())
                .setTransparencyData(GenericParticleData.create(0.95F, 0.66F, 0).build())
                .setLifetime(lifetime).setFullBrightLighting().enableNoClip();
    }

    private static void spawn(WorldParticleBuilder builder, ClientLevel level, Vec3 point) {
        builder.spawn(level, point.x, point.y, point.z);
    }

    private SoulbindingEffects() {}
}
