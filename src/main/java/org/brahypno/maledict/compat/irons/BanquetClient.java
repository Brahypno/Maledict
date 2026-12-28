package org.brahypno.maledict.compat.irons;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

import static org.brahypno.maledict.compat.irons.Banquet.View;

final class BanquetClient {
    // Reserve layer 0 for flat sprites. The four inlays use indices 1–4.
    private static final int CRYSTAL_TINT = 5;
    private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("maledict", "textures/gui/banquet.png");
    private static final Map<Integer, Display> ACTIVE = new HashMap<>();
    private static final DustParticleOptions WARM = new DustParticleOptions(new Vector3f(1, .65f, .62f), .52f);
    private record Display(View view, long changed, long opened) {}

    static void register(IEventBus bus) {
        bus.addListener((RegisterColorHandlersEvent.Item e) -> e.register(BanquetClient::tint, Banquet.STAFF.get()));
        MinecraftForge.EVENT_BUS.register(BanquetClient.class);
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload e) {
        if (e.getLevel().isClientSide()) ACTIVE.clear();
    }

    @SubscribeEvent
    public static void leave(EntityLeaveLevelEvent e) {
        if (e.getLevel().isClientSide() && e.getEntity() instanceof Player) ACTIVE.remove(e.getEntity().getId());
    }

    static void sync(View v) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        long now = level.getGameTime();
        Display last = ACTIVE.get(v.owner());
        boolean active = last != null && last.view.relic() >= 0;
        ACTIVE.put(v.owner(), new Display(v, now, active ? last.opened : now));
        if (active && last.view.relic() != v.relic() && level.getEntity(v.owner()) instanceof Player p && !p.isInvisible()) {
            int index = last.view.relic();
            double angle = angle(now, index);
            double x = p.getX() + Math.cos(angle) * .94, z = p.getZ() + Math.sin(angle) * .94;
            boolean spent = v.relic() > index || index == 3 && now < last.view.expires() && p.getMainHandItem().is(Banquet.STAFF.get());
            for (int k = 0; k < (spent ? 12 : 3); k++) {
                double t = k / 11.0;
                double dx = index == 3 ? .32 * Math.cos(t * 6.28) : (t - .5) * .6;
                double dy = switch (index) {
                    case 0 -> -.5 * t * t;
                    case 1 -> .22 * Math.sin(t * Math.PI);
                    case 2 -> .6 * t - .3;
                    default -> 0;
                };
                double dz = index == 3 ? .32 * Math.sin(t * 6.28) : .1 * t;
                level.addParticle(WARM, x + dx, p.getY() + 1.3 + dy, z + dz, 0, .015, 0);
                if (spent && index == 3) level.addParticle(WARM, p.getX(), p.getY() + 2, p.getZ(), 0, 0, 0);
            }
        }
    }

    private static int tint(ItemStack stack, int index) {
        if (index == 0) return -1;
        var level = Minecraft.getInstance().level;
        if (level == null) return -1;
        for (var p : level.players()) {
            if (p.getMainHandItem() != stack) continue;
            var d = ACTIVE.get(p.getId());
            if (d == null) break;
            var v = d.view;
            if (index != CRYSTAL_TINT) {
                if (v.relic() >= 0 || index <= v.stacks())
                    return level.getGameTime() - d.changed < 9 ? 0xffffff : 0xffbd92;
                return 0x682957;
            }
            if (v.stacks() == 4 || v.relic() >= 0) return 0xffffff;
            double breath = v.leisure() == 0 ? 0 : .5 + .5 * Math.sin(level.getGameTime() * .105);
            return 0xff0000 | (int)(145 + 95 * breath) << 8 | (int)(175 + 54 * breath);
        }
        return index == CRYSTAL_TINT ? 0xffb9c6 : 0x682957;
    }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null || !mc.player.getMainHandItem().is(Banquet.STAFF.get())) return;
        Display d = ACTIVE.get(mc.player.getId());
        if (d == null) return;
        var v = d.view;
        long now = mc.player.level().getGameTime();
        var g = event.getGuiGraphics();
        int x = g.guiWidth() / 2, y = g.guiHeight() - 82;
        if (v.relic() >= 0 && v.expires() > now) {
            for (int i = v.relic(); i < 4; i++) {
                int u = x - (4 - v.relic()) * 9 + (i - v.relic()) * 18;
                boolean current = i == v.relic();
                int top = current ? y - 10 : y - 8;
                g.blit(ICONS, u + 1, top, 0, 16 * i, 16, 16, 16, 64);
                if (current) g.fill(u + 4, top + 16, u + 14, top + 17, 0xffffcd99);
            }
            timer(g, x, y + 9, v.expires() - now, Banquet.timing().duration(), 0xffffa5bc);
        } else if (v.stacks() == 4 && v.ready() <= now) {
            g.blit(ICONS, x - 8, y - 8, 0, 0, 16, 16, 16, 64);
            for (int side : new int[]{-1, 1}) {
                star(g, x + side * 13, y, 0xffffcd99);
                star(g, x + side * 21, y, 0xffffa5bc);
            }
        } else if (v.stacks() > 0 || v.ready() > now) {
            for (int i = 0; i < 4; i++) {
                int c = i < v.stacks() ? (now - d.changed < 8 ? 0xffffffff : 0xffffa5bc) : 0xb2422a5b;
                star(g, x + i * 10 - 15, y, c);
            }
            if (v.ready() > now) timer(g, x, y + 5, v.ready() - now, Banquet.timing().cooldown(), 0xffb49ac9);
        }
    }

    private static void star(GuiGraphics g, int x, int y, int color) {
        g.fill(x - 1, y - 3, x + 1, y + 3, color);
        g.fill(x - 3, y - 1, x + 3, y + 1, color);
    }

    private static void timer(GuiGraphics g, int x, int y, long left, int ticks, int color) {
        int width = (int) Math.ceil(40.0 * Math.min(1, (double) left / Math.max(1, ticks)));
        g.fill(x - 20, y, x + 20, y + 1, 0xb21a142b);
        g.fill(x - 20, y, x - 20 + width, y + 1, color);
    }

    private static double angle(double now, int i) {
        return now * .036 + i * Math.PI / 2;
    }

    @SubscribeEvent
    public static void orbit(RenderPlayerEvent.Post event) {
        var p = event.getEntity();
        var d = ACTIVE.get(p.getId());
        if (d == null || d.view.relic() < 0 || p.isInvisible() || !p.getMainHandItem().is(Banquet.STAFF.get())) return;
        double now = p.level().getGameTime() + event.getPartialTick();
        if (now >= d.view.expires()) return;
        var pose = event.getPoseStack();
        var out = event.getMultiBufferSource().getBuffer(RenderType.entityTranslucent(ICONS));
        for (int i = d.view.relic(); i < 4; i++) {
            float appear = (float)Math.min(1, (now - d.opened - i * 2) / 6);
            if (appear <= 0) continue;
            boolean current = i == d.view.relic();
            double a = angle(now, i);
            pose.pushPose();
            pose.translate(.94 * Math.cos(a), p.getBbHeight() * .76 + .08 * Math.sin(a * 2), .94 * Math.sin(a));
            pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
            float size = current ? .29f : .22f;
            pose.scale(size, size, size);
            int alpha = (int)((current ? 248 : 145) * appear);
            corner(out, pose.last(), -1, 1, 0, i, alpha);
            corner(out, pose.last(), -1, -1, 0, i + 1, alpha);
            corner(out, pose.last(), 1, -1, 1, i + 1, alpha);
            corner(out, pose.last(), 1, 1, 1, i, alpha);
            pose.popPose();
        }
    }

    private static void corner(VertexConsumer out, PoseStack.Pose pose, int x, int y, int u, int v, int alpha) {
        out.vertex(pose.pose(), x, y, 0).color(255, 255, 255, alpha).uv(u, v / 4f)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 0, 1).endVertex();
    }
}
