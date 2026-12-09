package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.sammy.malum.client.SpiritBasedWorldVFXBuilder;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.PitchBlackTowerStaffBeamPacket;
import org.brahypno.maledict.network.PitchBlackTowerStaffBeamPacket.Segment;
import org.brahypno.maledict.registry.MaledictItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import team.lodestar.lodestone.registry.client.LodestoneShaderRegistry;
import team.lodestar.lodestone.systems.rendering.StateShards;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PitchBlackTowerStaffEffects {
    private static final Map<Integer, Cast> CASTS = new HashMap<>();
    private static final MultiBufferSource.BufferSource WORLD_BUFFERS = MultiBufferSource.immediate(new BufferBuilder(8192));
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 EAST = new Vec3(1, 0, 0);
    private static final int FADE_TICKS = 5;
    private static ClientLevel currentLevel;
    private static PitchBlackTowerStaffFirstPerson.View firstPersonView;

    public static void accept(PitchBlackTowerStaffBeamPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        updateLevel(level);
        if (level == null) {
            return;
        }
        long tick = level.getGameTime();
        Cast cast = CASTS.get(packet.casterId());
        if (packet.trace() == null) {
            if (cast != null) {
                cast.release(tick);
            }
            return;
        }
        if (!(level.getEntity(packet.casterId()) instanceof Player caster) || !caster.isAlive()) {
            return;
        }
        if (cast == null || cast.released()) {
            if (cast != null) {
                cast.sound.stop();
            }
            cast = new Cast(packet, tick);
            CASTS.put(packet.casterId(), cast);
            if (caster == minecraft.player) {
                PitchBlackTowerStaffFirstPerson.clearPreview();
            }
        } else {
            cast.previous = cast.sample;
            cast.sample = packet;
            cast.lastTick = tick;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        updateLevel(level);
        if (level == null || minecraft.isPaused()) {
            return;
        }
        long tick = level.getGameTime();
        var iterator = CASTS.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            Cast cast = entry.getValue();
            if (!(level.getEntity(entry.getKey()) instanceof Player caster) || !caster.isAlive()) {
                cast.sound.stop();
                iterator.remove();
                continue;
            }
            if (!cast.released() && tick - cast.lastTick > 5) {
                cast.release(tick);
            }
            if (cast.released() && tick - cast.stopped >= FADE_TICKS) {
                cast.sound.stop();
                iterator.remove();
                continue;
            }
            cast.oldWater = cast.water;
            cast.water = Mth.clamp(cast.water + (cast.sample.piercing() ? 0.22F : -0.22F), 0, 1);
            cast.sound.tick(caster, cast.released(), tick == cast.lastTick, cast.sample.trace(), tick);
            if (!cast.released()) {
                cast.impacts.tick(level, cast.sample.trace(), cast.sample.piercing(), cast.water,
                        caster.getEyePosition(), cast.lastPath, tick, entry.getKey());
            }
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            PitchBlackTowerStaffMirrors.beginWorldFrame(event.getPoseStack().last().pose(), event.getCamera().getPosition());
            for (Cast cast : CASTS.values()) {
                cast.modelMuzzle = null;
                cast.mirrorPose = null;
            }
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        updateLevel(level);
        firstPersonView = null;
        if (level == null || CASTS.isEmpty()) {
            return;
        }
        float partial = event.getPartialTick();
        double time = level.getGameTime() + (double) partial;
        Vec3 camera = event.getCamera().getPosition();
        Matrix4f pose = event.getPoseStack().last().pose();
        for (var entry : CASTS.entrySet()) {
            if (!(level.getEntity(entry.getKey()) instanceof Player caster) || !caster.isAlive()) {
                continue;
            }
            Cast cast = entry.getValue();
            Style style = cast.style(time, partial);
            boolean firstPerson = caster == minecraft.player && event.getCamera().getEntity() == caster
                    && !event.getCamera().isDetached() && !minecraft.options.hideGui
                    && caster.getItemInHand(cast.sample.hand()).is(MaledictItems.PITCH_BLACK_TOWER.get());
            WorldPath path = cast.lastPath;
            if (!cast.released()) {
                if (!firstPerson) {
                    Vec3 endpoint = cast.previous.trace().endpoint().lerp(cast.sample.trace().endpoint(), partial);
                    Vec3 from = cast.modelMuzzle == null ? muzzle(caster, cast.sample.hand(), partial) : cast.modelMuzzle;
                    path = new WorldPath(from, clip(caster, from, endpoint));
                    cast.lastPath = path;
                }
                cast.impacts.draw(pose, WORLD_BUFFERS, level, camera, caster.getEyePosition(partial), path,
                        cast.previous.trace(), cast.sample.trace(), cast.sample.piercing(), style, time, partial);
            }
            if (firstPerson) {
                Matrix4f worldProjection = new Matrix4f(event.getProjectionMatrix()).mul(pose);
                firstPersonView = new PitchBlackTowerStaffFirstPerson.View(camera,
                        new Vec3(event.getCamera().getLookVector()), worldProjection, cast, style);
                continue;
            }
            if (cast.mirrorPose != null) {
                PitchBlackTowerStaffMirrors.draw(cast.mirrorPose, WORLD_BUFFERS, style);
            }
            if (path != null && path.from().distanceToSqr(path.to()) > 0.001) {
                draw(pose, BeamSegment.between(path.from().subtract(camera), path.to().subtract(camera)),
                        time, style, WORLD_BUFFERS);
            }
        }
        WORLD_BUFFERS.endBatch();
    }

    @SubscribeEvent
    public static void renderHand(RenderHandEvent event) {
        var caster = Minecraft.getInstance().player;
        if (firstPersonView != null && caster != null
                && firstPersonView.cast().sample.hand() == event.getHand()
                && event.getItemStack().is(MaledictItems.PITCH_BLACK_TOWER.get())) {
            PitchBlackTowerStaffFirstPerson.render(event, caster, firstPersonView);
        }
    }

    @Nullable
    static Cast cast(Player player) {
        return CASTS.get(player.getId());
    }

    private static Vec3 muzzle(Player caster, InteractionHand hand, float partial) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? caster.getMainArm() : caster.getMainArm().getOpposite();
        Vec3 side = Vec3.directionFromRotation(0, caster.getViewYRot(partial)).cross(UP);
        return caster.getEyePosition(partial).add(side.scale(arm == HumanoidArm.RIGHT ? 0.23 : -0.23))
                .add(0, -0.24, 0);
    }

    static Vec3 clip(Player caster, Vec3 from, Vec3 to) {
        return caster.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, caster)).getLocation();
    }

    static void draw(Matrix4f pose, BeamSegment segment, double time, Style style, MultiBufferSource buffers) {
        segment = segment.scaled(style.width());
        var builder = SpiritBasedWorldVFXBuilder.create(SpiritTypeRegistry.ELDRITCH_SPIRIT).replaceBufferSource(buffers)
                .setRenderType(GlowRenderState.TYPE);
        builder.setColor(new Color(color(0x8C5DCA, 0x529EBA, style.water()))).setAlpha(0.16F * style.opacity())
                .renderBeam(pose, segment.from(), segment.to(), 0.21F * segment.widthScale(), Vec3.ZERO,
                        end -> end.setAlpha(0.07F * style.opacity()));

        double head = style.chargeDistance();
        double length = segment.length();
        if (head > 0.05 && head < length + 1.1) {
            double start = Math.max(0, head - 1.1);
            double crest = Math.min(head, length);
            double end = Math.min(head + 0.20, length);
            float intensity = style.chargeStrength() * style.opacity();
            builder.setColor(new Color(style.accent())).setAlpha(0)
                    .renderBeam(pose, segment.point(start), segment.point(crest), 0.15F * segment.widthScale(),
                            Vec3.ZERO, peak -> peak.setAlpha(intensity));
            if (end - crest > 0.01) {
                builder.setAlpha(intensity).renderBeam(pose, segment.point(crest), segment.point(end),
                        0.15F * segment.widthScale(), Vec3.ZERO, tip -> tip.setAlpha(0));
            }
        }
        PitchBlackTowerStaffCore.draw(pose, segment, time, style.rim(), style.opacity(), buffers);
        PitchBlackTowerStaffCircle.draw(pose, segment, time, style.opening(), style.accent(), buffers);
    }

    static int color(int first, int second, float fraction) {
        return Mth.lerpInt(fraction, first >> 16, second >> 16) << 16
                | Mth.lerpInt(fraction, first >> 8 & 255, second >> 8 & 255) << 8
                | Mth.lerpInt(fraction, first & 255, second & 255);
    }

    private static void updateLevel(ClientLevel level) {
        if (currentLevel != level) {
            CASTS.values().forEach(cast -> cast.sound.stop());
            CASTS.clear();
            firstPersonView = null;
            PitchBlackTowerStaffFirstPerson.clearPreview();
            currentLevel = level;
        }
    }

    static final class Cast {
        PitchBlackTowerStaffBeamPacket previous, sample;
        WorldPath lastPath;
        Vec3 modelMuzzle;
        Matrix4f mirrorPose;
        private final PitchBlackTowerStaffImpacts impacts = new PitchBlackTowerStaffImpacts();
        private final PitchBlackTowerStaffSound sound = new PitchBlackTowerStaffSound();
        private final long started;
        private long lastTick;
        private long stopped = Long.MIN_VALUE;
        private float water, oldWater;

        private Cast(PitchBlackTowerStaffBeamPacket packet, long tick) {
            previous = sample = packet;
            // A newly tracked, already-running cast starts in its steady visual state.
            started = Math.min(tick, packet.segmentStart());
            lastTick = tick;
            water = oldWater = packet.piercing() ? 1 : 0;
        }

        boolean released() {
            return stopped != Long.MIN_VALUE;
        }

        double ribbonAngle(double time) {
            double activeTime = Math.max(0, (released() ? stopped : time) - started);
            double angle = Math.IEEEremainder(activeTime * 0.18, Math.PI * 2);
            if (!released()) {
                return angle;
            }
            float finish = Mth.clamp((float) (time - stopped) / FADE_TICKS, 0, 1);
            return angle * (1 - finish * finish * (3 - 2 * finish));
        }

        private void release(long tick) {
            if (!released()) {
                stopped = tick;
            }
        }

        Style style(double time, float partial) {
            float waterBlend = Mth.lerp(partial, oldWater, water);
            float age = (float) Math.max(0, time - started);
            float fade = released() ? Mth.clamp((float) (time - stopped) / FADE_TICKS, 0, 1) : 0;
            float deployed = Mth.clamp(age / 4, 0, 1);
            float opening = (0.32F + 0.68F * deployed) * (1 - fade);
            float opacity = 1 - fade;
            float width = (0.42F + 0.58F * deployed) * opacity;
            float segmentAge = (float) (time - sample.segmentStart());
            float charge = sample.segment() == Segment.RESERVE ? 0.58F : 0.23F;
            return new Style(waterBlend, opening, opacity, width, age, fade, segmentAge,
                    released() ? -1 : (segmentAge - 2) * 0.92, charge);
        }
    }

    record Style(float water, float opening, float opacity, float width, float age, float fade, float segmentAge,
                 double chargeDistance, float chargeStrength) {
        int rim() {
            return color(0xF3E5FF, 0xDAFBFF, water);
        }

        int accent() {
            return color(0xC496FF, 0x78DEF7, water);
        }
    }

    record WorldPath(Vec3 from, Vec3 to) {
        @Nullable
        Vec3 alignContact(Vec3 contact) {
            Vec3 axis = to.subtract(from);
            double lengthSquared = axis.lengthSqr();
            if (lengthSquared < 0.001) {
                return null;
            }
            double fraction = contact.subtract(from).dot(axis) / lengthSquared;
            return fraction >= 0 && fraction <= 1 ? from.add(axis.scale(fraction)) : null;
        }
    }

    record BeamSegment(Vec3 from, Vec3 to, double length, float widthScale, Vec3 axis, Vec3 right, Vec3 up) {
        static BeamSegment between(Vec3 from, Vec3 to) {
            Vec3 delta = to.subtract(from);
            double length = delta.length();
            Vec3 axis = delta.scale(1 / length);
            Vec3 right = axis.cross(Math.abs(axis.y) > 0.9 ? EAST : UP).normalize();
            return new BeamSegment(from, to, length, (float) Mth.clamp(length / 1.4, 0.32, 1),
                    axis, right, axis.cross(right));
        }

        BeamSegment scaled(float width) {
            return new BeamSegment(from, to, length, widthScale * width, axis, right, up);
        }

        Vec3 point(double distance) {
            return from.add(axis.scale(distance));
        }
    }

    private static final class GlowRenderState extends RenderStateShard {
        private static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_pitch_black_tower_staff_glow",
                LodestoneRenderTypeRegistry.builder(MalumRenderTypeTokens.CONCENTRATED_TRAIL,
                                StateShards.ADDITIVE_TRANSPARENCY, LodestoneShaderRegistry.LODESTONE_TEXTURE,
                                NO_CULL, LIGHTMAP)
                        .setWriteMaskState(COLOR_WRITE));

        private GlowRenderState() {
            super("maledict_pitch_black_tower_staff_glow", () -> {}, () -> {});
        }
    }

    private PitchBlackTowerStaffEffects() {}
}
