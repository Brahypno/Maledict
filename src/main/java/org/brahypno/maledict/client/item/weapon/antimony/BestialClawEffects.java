package org.brahypno.maledict.client.item.weapon.antimony;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.BestialClawPacket;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class BestialClawEffects {
    private static final List<Mark> MARKS = new ArrayList<>();
    private static final int MAX_MARKS = 32;

    private record Style(float length, float width, float tilt, int ticks, int chips) {}
    private static final Style SWORD = new Style(1.04F, .040F, -.72F, 12, 5);
    private static final Style AXE = new Style(.96F, .060F, -.42F, 15, 7);
    private static final Style KNIFE = new Style(.67F, .033F, -.91F, 9, 3);

    private static final class Mark {
        final ClientLevel level;
        final BestialClawPacket hit;
        final Style style;
        final long start;
        final Quaternionf rotation;
        final Vec3 initial;
        Vec3 anchor;

        Mark(ClientLevel level, BestialClawPacket hit) {
            this.level = level;
            this.hit = hit;
            this.start = level.getGameTime();
            style = switch (hit.shape()) {
                case SWORD -> SWORD;
                case AXE -> AXE;
                case KNIFE -> KNIFE;
            };
            var victim = level.getEntity(hit.targetId());
            initial = victim == null ? null : victim.position();
            anchor = hit.anchor();
            Vec3 n = hit.normal();
            float yaw = (float) Math.atan2(n.x, n.z);
            float pitch = (float) Math.atan2(-n.y, n.horizontalDistance());
            rotation = new Quaternionf().rotationYXZ(yaw, pitch, style.tilt + ((start % 5) - 2) * .045F);
        }

        boolean expired(ClientLevel current) {
            if (current != level) return true;
            long age = level.getGameTime() - start;
            if (age >= style.ticks || age < 0) return true;
            // Freeze the plane before fragments come loose. Never follow a teleport.
            if (initial != null && age <= style.ticks * .3F) {
                var victim = level.getEntity(hit.targetId());
                if (victim != null && !victim.isRemoved() && victim.position().distanceToSqr(initial) < 1)
                    anchor = hit.anchor().add(victim.position().subtract(initial).scale(.65));
            }
            return false;
        }
    }

    public static void spawn(BestialClawPacket hit) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        MARKS.removeIf(mark -> mark.hit.attackerId() == hit.attackerId() && mark.hit.targetId() == hit.targetId());
        if (MARKS.size() >= MAX_MARKS) MARKS.remove(0);
        MARKS.add(new Mark(level, hit));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || MARKS.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        MARKS.removeIf(mark -> mark.expired(level));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (MARKS.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft client = Minecraft.getInstance();
        var buffers = client.renderBuffers().bufferSource();
        var poses = event.getPoseStack();
        for (Mark mark : MARKS) {
            if (mark.level != client.level) continue;
            Vec3 offset = mark.anchor.subtract(event.getCamera().getPosition());
            float t = (mark.level.getGameTime() - mark.start + event.getPartialTick()) / mark.style.ticks;
            if (t < 0 || t >= 1) continue;
            poses.pushPose();
            poses.translate(offset.x, offset.y, offset.z);
            poses.mulPose(mark.rotation);
            float scale = mark.hit.scale();
            poses.scale(scale, scale, scale);
            draw(new Ink(buffers.getBuffer(ClawState.TYPE), poses.last().pose()), mark, t);
            poses.popPose();
        }
        buffers.endBatch(ClawState.TYPE);
    }

    private static void draw(Ink ink, Mark mark, float t) {
        var style = mark.style;
        int step = mark.hit.step();
        float growth = step / 5F;
        float bite = smooth(t / .12F);
        float tear = smooth((t - .07F) / .23F);
        float pulse = mark.hit.breakthrough() ? .28F * (1 - smooth(Math.abs(t - .30F) / .14F)) : 0;
        float fade = 1 - smooth((t - .33F) / .67F);
        float alpha = (.53F + growth * .43F) * bite * fade;
        float length = style.length * (.66F + .34F * growth) * (.78F + .22F * bite);
        float width = style.width * (.5F + .5F * growth) * (.27F + .73F * tear + pulse);
        float spread = style.length * (.104F + .025F * growth) + width * (.45F + pulse);
        for (int i = -1; i <= 1; i++) {
            float size = length * (i == 0 ? 1 : i < 0 ? .81F : .72F);
            float x = spread * i;
            float y = length * (i < 0 ? -.06F : i > 0 ? .085F : 0);
            ink.scar(i, x, y, size, width, step, alpha);
            if (step >= 3 && (i != 0 || step == 5)) {
                float side = i < 0 ? -1 : 1;
                float fork = smooth((t - .18F) / .17F);
                float reach = size * (.12F + .03F * (step - 3)) * fork;
                float root = y + size * i * .12F;
                ink.shard(x, root, x + side * reach * .37F, root + reach * .49F,
                        x + side * reach * .58F, root + reach, width * .34F, 0x100B11, alpha);
            }
        }
        if (step < 2 || t <= .31F) return;
        int count = Math.max(1, style.chips * (step - 1) / 4);
        float drift = (t - .31F) / .69F;
        for (int i = 0; i < count; i++) {
            int side = i % 2 == 0 ? 1 : -1;
            float x = side * (spread + width + drift * length * (.09F + .041F * (i % 4)));
            float y = length * (((i * 7) % 11 - 5) * .044F + drift * (.1F + i * .014F - .29F * drift));
            float r = width * (.35F + .09F * (i % 3));
            ink.shard(x, y, x + side * r, y + r, x + side * r * .6F, y + r * 2.6F,
                    r * .68F, i % 3 == 0 ? 0x7A6274 : 0x55444F, alpha * .86F);
        }
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    // Shared procedural texture. Each cross-section stores the torn edge, shadow and core
    // as adjacent strips so increasing the width never stacks translucent layers.
    private record Ink(VertexConsumer vertices, Matrix4f matrix) {
        private static final float[] FRAY = {0, .3F, -.6F, .7F, .1F, -.3F, .9F, -.8F, .3F,
                -.2F, 1, -.4F, .5F, -.9F, .6F, -.1F, .4F, -.5F, .2F, -.3F, 0};
        private static final float[] BANDS = {-1, -.82F, -.56F, .64F, .87F, 1};

        void scar(int index, float x, float y, float length, float width, int step, float alpha) {
            float prevX = 0, prevY = 0, prevWidth = 0;
            for (int j = 0; j <= 20; j++) {
                float u = j / 20F;
                float taper = 4 * u * (1 - u);
                float rough = FRAY[(j + 5 * (index + 1)) % FRAY.length] * (step >= 4 ? .47F : .22F);
                float center = x + length * ((u - .5F) * index * .088F - .035F * taper) + width * rough;
                float height = y + length * (u - .5F);
                float half = width * taper * (1 + rough) * (index == 0 ? 1 : .82F);
                if (j > 0 && j != (index == -1 ? 5 : index == 0 ? 17 : 14)) {
                    for (int band = 0; band < BANDS.length - 1; band++) {
                        int color = switch (band) {
                            case 0, 4 -> rough > .08F ? 0x8A6C7C : 0x756476;
                            case 1, 3 -> rough < 0 ? 0x352B39 : 0x534151;
                            default -> index == 0 ? 0x09070B : 0x100B11;
                        };
                        float a = BANDS[band], b = BANDS[band + 1];
                        int argb = color | (int) (255 * alpha) << 24;
                        point(prevX + a * prevWidth, prevY, argb);
                        point(prevX + b * prevWidth, prevY, argb);
                        point(center + b * half, height, argb);
                        point(center + a * half, height, argb);
                    }
                }
                prevX = center;
                prevY = height;
                prevWidth = half;
            }
        }

        void shard(float x0, float y0, float x1, float y1, float x2, float y2,
                   float width, int color, float alpha) {
            int argb = color | (int) (255 * alpha) << 24;
            point(x0, y0, argb);
            point(x1 - width, y1, argb);
            point(x2, y2, argb);
            point(x1 + width, y1, argb);
        }

        private void point(float x, float y, int argb) {
            vertices.vertex(matrix, x, y, 0).color(argb).endVertex();
        }
    }

    private static final class ClawState extends RenderStateShard {
        static final RenderType TYPE = LodestoneRenderTypeRegistry.createGenericRenderType(
                "maledict_bestial_claw", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS,
                LodestoneRenderTypeRegistry.builder()
                        .setShaderState(new ShaderStateShard(GameRenderer::getPositionColorShader))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE));

        private ClawState() {
            super("maledict_bestial_claw", () -> {}, () -> {});
        }
    }

    private BestialClawEffects() {}
}
