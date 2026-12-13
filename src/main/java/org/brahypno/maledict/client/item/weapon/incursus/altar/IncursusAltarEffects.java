package org.brahypno.maledict.client.item.weapon.incursus.altar;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlock;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.visual_effects.SpiritAltarParticleEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import org.brahypno.maledict.registry.MaledictItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusAltarPresentation;
import org.brahypno.maledict.network.clientbound.IncursusAltarPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class IncursusAltarEffects {
    private static final double VIEW_DISTANCE_SQUARED = 48 * 48;
    private static final float CORRUPTION_START = 0.29F;
    private static final float COLLAPSE_START = 0.85F;
    private static final double ALTAR_TOP = SpiritAltarBlock.RENDER_SHAPE.max(Direction.Axis.Y);
    private static final double CORE_ALTAR_GAP = 0.10;
    private static final int SNAPSHOT_TIMEOUT = 3 * IncursusAltarPresentation.SNAPSHOT_INTERVAL;
    private static final int MATERIAL_TICKS = 15;
    private static final int BIRTH_TICKS = 30;
    private static final Map<BlockPos, Running> RUNNING = new HashMap<>();
    private static final List<Impulse> IMPULSES = new ArrayList<>();
    private static ClientLevel activeLevel;

    private record Running(IncursusAltarPacket packet, long received) {
        float progress(double now) {
            return Mth.clamp(packet.progress() + (float) (now - received) * packet.rate(), 0, 1);
        }

        boolean expired(long now) {
            return now - received >= SNAPSHOT_TIMEOUT;
        }
    }

    private record Impulse(IncursusAltarPacket packet, Vec3 center, long received, int duration) {}

    public static void receive(IncursusAltarPacket packet) {
        useLevel(Minecraft.getInstance().level);
        if (activeLevel == null || !activeLevel.isLoaded(packet.altar())) {
            return;
        }
        long now = activeLevel.getGameTime();
        Running running = RUNNING.get(packet.altar());
        switch (packet.kind()) {
            case RUNNING -> {
                if (running == null || running.packet.session() != packet.session()) {
                    IMPULSES.removeIf(i -> i.packet.altar().equals(packet.altar()) && i.packet.session() != packet.session());
                }
                RUNNING.put(packet.altar(), new Running(packet, now));
            }
            case MATERIAL -> {
                float progress = running == null ? 0.75F : running.progress(now);
                IMPULSES.add(new Impulse(packet, focus(packet, progress), now, MATERIAL_TICKS));
            }
            case COMPLETE -> {
                RUNNING.remove(packet.altar());
                IMPULSES.add(new Impulse(packet, focus(packet, 1), now,
                        packet.lover() ? LoverAltarEffects.REVEAL_TICKS : BIRTH_TICKS));
            }
            case STOP -> {
                if (running != null && running.packet.session() == packet.session()) {
                    RUNNING.remove(packet.altar());
                }
                IMPULSES.removeIf(impulse -> impulse.packet.altar().equals(packet.altar())
                        && impulse.packet.session() == packet.session());
            }
        }
    }

    private static void useLevel(ClientLevel level) {
        if (activeLevel != level) {
            activeLevel = level;
            RUNNING.clear();
            IMPULSES.clear();
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        useLevel(Minecraft.getInstance().level);
        if (activeLevel == null) {
            return;
        }
        long now = activeLevel.getGameTime();
        RUNNING.entrySet().removeIf(entry -> entry.getValue().expired(now) || !altarExists(entry.getKey()));
        IMPULSES.removeIf(impulse -> now - impulse.received >= impulse.duration || !altarExists(impulse.packet.altar()));
    }

    private static boolean altarExists(BlockPos pos) {
        return activeLevel.isLoaded(pos) && activeLevel.getBlockEntity(pos) instanceof SpiritAltarBlockEntity;
    }

    private static Running running(SpiritAltarBlockEntity altar) {
        return altar.getLevel() == activeLevel && !altar.inventory.getStackInSlot(0).isEmpty()
                ? RUNNING.get(altar.getBlockPos()) : null;
    }

    public static boolean renderPassive(SpiritAltarBlockEntity altar) {
        Running running = running(altar);
        if (running == null) {
            return false;
        }
        var spirit = SpiritAltarParticleEffects.getCentralSpiritType(altar);
        if (spirit != null && (!running.packet.lover() || running.progress(activeLevel.getGameTime()) < 0.23F)) {
            for (var accelerator : altar.accelerators) {
                if (accelerator != null && accelerator.canAccelerate()) {
                    accelerator.addParticles(altar, spirit.getSpirit());
                }
            }
        }
        return true;
    }

    public static boolean renderItems(SpiritAltarBlockEntity altar, float partialTick, PoseStack poses,
                                      MultiBufferSource buffers, int light, int overlay) {
        Running running = running(altar);
        if (running == null) {
            return false;
        }
        double now = activeLevel.getGameTime() + (double) partialTick;
        float progress = running.progress(now);
        float collapse = collapse(progress);
        boolean lover = running.packet.lover();
        if (lover) {
            collapse = LoverAltarEffects.conjunction(progress);
        }
        Vec3 origin = Vec3.atLowerCornerOf(altar.getBlockPos());
        Vec3 itemPos = focus(running.packet, progress);
        float rotation = (float) (now * 3 % 360);
        float braking = lover ? 0 : Math.max(0, progress - COLLAPSE_START);
        float yaw = rotation - 1.5F * braking * braking / ((1 - COLLAPSE_START) * running.packet.rate());
        float unabsorbed = 1 - smooth(collapse, 0.55F, 0.90F);
        if (unabsorbed > 0) {
            float scale = (0.45F + 0.24F * smooth(progress, 0.04F, 0.65F)) * unabsorbed;
            float tilt = 0;
            if (lover) {
                float lift = smooth(progress, 0.04F, 0.65F);
                scale = (0.68F + 0.42F * lift) * unabsorbed;
                tilt = LoverAltarEffects.UPRIGHT * lift;
            }
            drawItem(altar.inventory.getStackInSlot(0), itemPos.subtract(origin), yaw, tilt, scale,
                    poses, buffers, light, overlay);
        }

        int count = altar.spiritInventory.getFilledSlotCount();
        if (collapse < 0.97F) {
            int index = 0;
            for (int slot = 0; slot < altar.spiritInventory.getSlots(); slot++) {
                ItemStack stack = altar.spiritInventory.getStackInSlot(slot);
                if (stack.getItem() instanceof SpiritShardItem) {
                    Vec3 position = (lover ? LoverAltarEffects.orbit(itemPos, index, count, now, progress, 0)
                            : orbit(itemPos, index, count, now, progress, 0)).subtract(origin);
                    index++;
                    drawItem(stack, position, rotation, 0, 0.42F * (1 - collapse), poses, buffers,
                            LightTexture.FULL_BRIGHT, overlay);
                }
            }
        }
        return true;
    }

    public static boolean renderResult(ItemEntity item, float partial, PoseStack poses, MultiBufferSource buffers) {
        if (item.level() != activeLevel || IMPULSES.isEmpty() || !item.getItem().is(MaledictItems.LOVER_AXE.get())) {
            return false;
        }
        for (Impulse impulse : IMPULSES) {
            var packet = impulse.packet;
            if (packet.lover() && packet.kind() == IncursusAltarPacket.Kind.COMPLETE && packet.resultId() == item.getId()
                    && item.position().distanceToSqr(impulse.center) < 9) {
                float age = activeLevel.getGameTime() - impulse.received + partial;
                float yaw = 18 + Math.max(0, age - 5) * 5;
                drawItem(item.getItem(), impulse.center.subtract(item.getPosition(partial)), yaw,
                        LoverAltarEffects.UPRIGHT, LoverAltarEffects.SCALE, poses, buffers,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                return true;
            }
        }
        return false;
    }

    private static void drawItem(ItemStack stack, Vec3 position, float angle, float tilt, float scale, PoseStack poses,
                                 MultiBufferSource buffers, int light, int overlay) {
        poses.pushPose();
        poses.translate(position.x, position.y, position.z);
        poses.mulPose(Axis.YP.rotationDegrees(angle));
        if (tilt != 0) {
            poses.mulPose(Axis.ZP.rotationDegrees(tilt));
        }
        poses.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED,
                light, overlay, poses, buffers, activeLevel, 0);
        poses.popPose();
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES
                || activeLevel == null || activeLevel != Minecraft.getInstance().level
                || RUNNING.isEmpty() && IMPULSES.isEmpty()) {
            return;
        }
        double now = activeLevel.getGameTime() + (double) event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        var poses = event.getPoseStack();
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vertices = buffers.getBuffer(IncursusAltarGeometry.TYPE);
        poses.pushPose();
        poses.translate(-camera.x, -camera.y, -camera.z);
        var mesh = new IncursusAltarGeometry(vertices, poses.last().pose(), camera);

        RUNNING.forEach((pos, running) -> {
            if (running.packet.itemPos().distanceToSqr(camera) < VIEW_DISTANCE_SQUARED
                    && activeLevel.getBlockEntity(pos) instanceof SpiritAltarBlockEntity altar
                    && !altar.inventory.getStackInSlot(0).isEmpty()) {
                if (running.packet.lover()) {
                    float progress = running.progress(now);
                    LoverAltarEffects.infusion(mesh, altar, focus(running.packet, progress), running.packet.sources(),
                            now, progress, running.packet.itemPos().distanceToSqr(camera) < 256 ? 136 : 32);
                } else {
                    drawInfusion(mesh, altar, running, now);
                }
            }
        });
        for (Impulse impulse : IMPULSES) {
            float age = (float) (now - impulse.received);
            if (age < 0 || age >= impulse.duration || impulse.center.distanceToSqr(camera) > VIEW_DISTANCE_SQUARED) {
                continue;
            }
            if (impulse.packet.lover()) {
                if (impulse.packet.kind() == IncursusAltarPacket.Kind.COMPLETE) {
                    LoverAltarEffects.birth(mesh, impulse.center, impulse.packet.sources(), now, age,
                            impulse.center.distanceToSqr(camera) < 256 ? 136 : 32);
                } else {
                    for (Vec3 source : impulse.packet.sources()) {
                        LoverAltarEffects.material(mesh, source, impulse.center, age);
                    }
                }
            } else if (impulse.packet.kind() == IncursusAltarPacket.Kind.COMPLETE) {
                mesh.birth(impulse.center, impulse.packet.itemPos(), impulse.packet.sources(), age);
            } else {
                for (Vec3 source : impulse.packet.sources()) {
                    mesh.material(source, impulse.center, age);
                }
            }
        }
        poses.popPose();
        buffers.endBatch(IncursusAltarGeometry.TYPE);
    }

    private static void drawInfusion(IncursusAltarGeometry mesh, SpiritAltarBlockEntity altar, Running running, double now) {
        float progress = running.progress(now);
        float corruption = smooth(progress, CORRUPTION_START, 0.72F);
        float collapse = collapse(progress);
        Vec3 center = focus(running.packet, progress);
        int count = altar.spiritInventory.getFilledSlotCount();
        int index = 0;
        for (int slot = 0; slot < altar.spiritInventory.getSlots(); slot++) {
            if (altar.spiritInventory.getStackInSlot(slot).getItem() instanceof SpiritShardItem shard) {
                int orbitIndex = index++;
                mesh.spirit(shard.getSpirit().getPrimaryColor().getRGB(), corruption, collapse,
                        trail -> orbit(center, orbitIndex, count, now, progress, trail));
            }
        }
        if (progress >= CORRUPTION_START) {
            mesh.core(center, now, corruption, collapse);
        }
    }

    private static Vec3 orbit(Vec3 center, int index, int count, double now, float progress, float trail) {
        float corruption = smooth(progress, CORRUPTION_START, 0.72F);
        float collapse = collapse(progress);
        double angle = now * 0.095 + index * Mth.TWO_PI / Math.max(1, count)
                - trail * (0.36 + 1.16 * corruption) + corruption * Math.sin(now * 0.14 + index * 1.9) * 0.28;
        double radius = (0.72 + 0.35 * smooth(progress, 0, CORRUPTION_START)
                - 0.40 * corruption + corruption * trail * 0.67) * (1 - collapse * 0.94);
        double height = (-0.10 + Math.sin(angle * 2 + index) * (0.05 + 0.27 * corruption)
                - corruption * trail * 0.23) * (1 - collapse);
        return center.add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
    }

    private static Vec3 focus(IncursusAltarPacket packet, float progress) {
        Vec3 itemPos = packet.itemPos();
        if (packet.lover()) {
            return LoverAltarEffects.focus(itemPos, progress);
        }
        BlockPos altar = packet.altar();
        float collapse = collapse(progress);
        double lift = 0.68 * smooth(progress, 0.02F, 0.79F);
        if (progress >= CORRUPTION_START) {
            float corruption = smooth(progress, CORRUPTION_START, 0.72F);
            // Use the full reach of the outer glow so it clears even the tallest corners from any angle.
            double minY = altar.getY() + ALTAR_TOP + CORE_ALTAR_GAP
                    + IncursusAltarGeometry.coreExtent(corruption, collapse);
            lift = Math.max(lift, minY - itemPos.y);
        }
        return itemPos.add(0, lift, 0);
    }

    private static float collapse(float progress) {
        return smooth(progress, COLLAPSE_START, 0.995F);
    }

    static float smooth(float value, float min, float max) {
        float t = Mth.clamp((value - min) / (max - min), 0, 1);
        return t * t * (3 - 2 * t);
    }

    private IncursusAltarEffects() {}
}
