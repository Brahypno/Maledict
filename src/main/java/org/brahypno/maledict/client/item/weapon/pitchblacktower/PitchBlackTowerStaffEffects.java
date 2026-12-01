package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import com.sammy.malum.client.SpiritBasedWorldVFXBuilder;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.PitchBlackTowerStaffBeamPacket;
import org.brahypno.maledict.registry.MaledictItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import team.lodestar.lodestone.handlers.RenderHandler;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import team.lodestar.lodestone.registry.client.LodestoneShaderRegistry;
import team.lodestar.lodestone.systems.rendering.StateShards;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PitchBlackTowerStaffEffects {
    private static final Map<Integer, BeamSample> BEAMS = new HashMap<>();
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Color PIERCING_GLOW = new Color(0x449DF5);
    private static final Color SPIRIT_HIGHLIGHT = new Color(0xF2DFFF);
    private static final Color PIERCING_HIGHLIGHT = new Color(0xD4FAFF);
    private static final Color SPIRIT_PULSE = new Color(0xDC79FF);
    private static final Color PIERCING_PULSE = new Color(0x65E6FF);
    private static ClientLevel currentLevel;
    private static PitchBlackTowerStaffFirstPerson.View firstPersonView;

    public static void accept(PitchBlackTowerStaffBeamPacket packet) {
        ClientLevel level = Minecraft.getInstance().level;
        updateLevel(level);
        if (level == null || packet.endpoint() == null) {
            BEAMS.remove(packet.casterId());
            var player = Minecraft.getInstance().player;
            if (player != null && player.getId() == packet.casterId()) {
                PitchBlackTowerStaffFirstPerson.clearPreview();
            }
            return;
        }
        BeamSample old = BEAMS.get(packet.casterId());
        Vec3 previous = old == null ? packet.endpoint() : old.endpoint();
        BEAMS.put(packet.casterId(), new BeamSample(previous, packet.endpoint(), packet.piercing(), level.getGameTime()));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        updateLevel(level);
        firstPersonView = null;
        if (level == null || BEAMS.isEmpty()) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 camera = event.getCamera().getPosition();
        Matrix4f pose = event.getPoseStack().last().pose();
        var iterator = BEAMS.entrySet().iterator();
        while (iterator.hasNext()) {
            var entry = iterator.next();
            BeamSample sample = entry.getValue();
            if (!(level.getEntity(entry.getKey()) instanceof Player caster) || !caster.isAlive()
                    || level.getGameTime() - sample.tick() > 4) {
                iterator.remove();
                continue;
            }
            if (caster == minecraft.player && !caster.getUseItem().is(MaledictItems.PITCH_BLACK_TOWER.get())) {
                continue;
            }
            if (caster == minecraft.player && event.getCamera().getEntity() == caster
                    && !event.getCamera().isDetached() && !minecraft.options.hideGui) {
                Matrix4f worldProjection = new Matrix4f(event.getProjectionMatrix()).mul(pose);
                firstPersonView = new PitchBlackTowerStaffFirstPerson.View(camera, new Vec3(event.getCamera().getLookVector()),
                        worldProjection, sample.piercing());
                continue;
            }
            Vec3 from = muzzle(caster, partial);
            Vec3 to = sample.previous().lerp(sample.endpoint(), partial);
            to = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, caster)).getLocation();
            if (from.distanceToSqr(to) > 0.001) {
                draw(pose, BeamSegment.between(from.subtract(camera), to.subtract(camera)),
                        level.getGameTime() + (double) partial, sample.piercing(), null);
            }
        }
    }

    @SubscribeEvent
    public static void renderHand(RenderHandEvent event) {
        var caster = Minecraft.getInstance().player;
        if (firstPersonView != null && caster != null && caster.isUsingItem()
                && caster.getUsedItemHand() == event.getHand()
                && event.getItemStack().is(MaledictItems.PITCH_BLACK_TOWER.get())) {
            PitchBlackTowerStaffFirstPerson.render(event, caster, firstPersonView);
        }
    }

    private static Vec3 muzzle(Player caster, float partial) {
        HumanoidArm arm = caster.getUsedItemHand() == InteractionHand.MAIN_HAND
                ? caster.getMainArm() : caster.getMainArm().getOpposite();
        Vec3 side = Vec3.directionFromRotation(0, caster.getViewYRot(partial)).cross(UP);
        return caster.getEyePosition(partial).add(side.scale(arm == HumanoidArm.RIGHT ? 0.23 : -0.23))
                .add(0, -0.24, 0);
    }

    static void draw(Matrix4f pose, BeamSegment segment, double time, boolean piercing,
                     @Nullable MultiBufferSource buffers) {
        MultiBufferSource target = buffers == null ? RenderHandler.DELAYED_RENDER.getTarget() : buffers;
        var spirit = SpiritTypeRegistry.ELDRITCH_SPIRIT;
        var builder = SpiritBasedWorldVFXBuilder.create(spirit).replaceBufferSource(target)
                .setRenderType(GlowRenderState.TYPE);
        var incoming = segment.core().incoming();
        var outgoing = segment.core().outgoing();
        Vec3 from = incoming.tip();
        Vec3 to = outgoing.tip();
        double length = segment.length();
        builder.setColor(piercing ? PIERCING_GLOW : spirit.getPrimaryColor()).setAlpha(0.21F)
                .renderBeam(pose, from, to, 0.19F * segment.widthScale(), Vec3.ZERO,
                        end -> end.setColor(spirit.getSecondaryColor()).setAlpha(0.14F));
        if (length >= 1.4) {
            double spacing = Math.max(2.2, length / 3.5);
            double phase = (time * 0.36) % spacing;
            Color pulse = piercing ? PIERCING_PULSE : SPIRIT_PULSE;
            for (double center = phase; center < length; center += spacing) {
                double tail = Math.max(0, center - 0.8);
                double head = Math.min(length, center + 0.27);
                Vec3 crest = from.lerp(to, center / length);
                if (center - tail >= 0.05) {
                    builder.setColor(pulse).setAlpha(0.0F)
                            .renderBeam(pose, from.lerp(to, tail / length), crest,
                                    0.12F, Vec3.ZERO, peak -> peak.setAlpha(0.44F));
                }
                if (head - center >= 0.05) {
                    builder.setColor(pulse).setAlpha(0.44F)
                            .renderBeam(pose, crest, from.lerp(to, head / length),
                                    0.12F, Vec3.ZERO, front -> front.setAlpha(0.0F));
                }
            }
        }

        // The ring and the bright thread share a cross-section. Paint the camera-side half over the rune.
        Vec3 focus = segment.focus();
        boolean muzzleInFront = focus.dot(to.subtract(from)) >= 0;
        var back = muzzleInFront ? outgoing : incoming;
        var front = muzzleInFront ? incoming : outgoing;
        float highlightWidth = 0.07F * segment.widthScale();
        Color highlight = piercing ? PIERCING_HIGHLIGHT : SPIRIT_HIGHLIGHT;
        builder.setColor(highlight).setAlpha(0.48F).renderBeam(pose, muzzleInFront ? focus : from,
                muzzleInFront ? to : focus, highlightWidth, Vec3.ZERO);
        PitchBlackTowerStaffCore.draw(pose, back, piercing, target);
        PitchBlackTowerStaffCircle.draw(pose, segment, time, piercing, target);
        builder.setColor(highlight).setAlpha(0.48F).renderBeam(pose, muzzleInFront ? from : focus,
                muzzleInFront ? focus : to, highlightWidth, Vec3.ZERO);
        PitchBlackTowerStaffCore.draw(pose, front, piercing, target);
    }

    private static void updateLevel(ClientLevel level) {
        if (currentLevel != level) {
            BEAMS.clear();
            PitchBlackTowerStaffFirstPerson.clearPreview();
            currentLevel = level;
        }
    }

    private record BeamSample(Vec3 previous, Vec3 endpoint, boolean piercing, long tick) {}

    record BeamSegment(double length, float widthScale, Vec3 focus, PitchBlackTowerStaffCore.Shape core) {
        static BeamSegment between(Vec3 from, Vec3 to) {
            double length = from.distanceTo(to);
            float widthScale = (float) Math.max(0.32, Math.min(1.0, length / 1.4));
            double focusFraction = 0.45 / Math.max(1.4, length);
            return new BeamSegment(length, widthScale, from.lerp(to, focusFraction),
                    PitchBlackTowerStaffCore.shape(from, to, length, widthScale, focusFraction));
        }
    }

    private static final class GlowRenderState extends RenderStateShard {
        private static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_pitch_black_tower_staff_glow",
                LodestoneRenderTypeRegistry.builder(MalumRenderTypeTokens.CONCENTRATED_TRAIL,
                                StateShards.ADDITIVE_TRANSPARENCY, LodestoneShaderRegistry.LODESTONE_TEXTURE,
                                CULL, LIGHTMAP)
                        .setWriteMaskState(COLOR_WRITE));

        private GlowRenderState() {
            super("maledict_pitch_black_tower_staff_glow", () -> {}, () -> {});
        }
    }

    private PitchBlackTowerStaffEffects() {}
}
