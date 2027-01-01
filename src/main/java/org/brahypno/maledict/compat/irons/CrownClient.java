package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

import java.util.*;

final class CrownClient {
    static CrownChoice choice = CrownChoice.DEFAULT;
    private static final KeyMapping CONFIG = new KeyMapping(EightfoldSpell.CONFIG_KEY, GLFW.GLFW_KEY_K, "key.categories.gameplay");
    static final Map<Integer, CrownPackets.Domain> DOMAINS = new HashMap<>();
    static final Set<Mirage> MIRAGES = new LinkedHashSet<>();
    static final Set<net.minecraft.world.entity.Entity> STOPPED = new HashSet<>();

    static void domain(CrownPackets.Domain m) {
        if (m.left() > 0) DOMAINS.put(m.owner(), m);
        else DOMAINS.remove(m.owner());
    }

    static void freeze(CrownPackets.Freeze m) {
        var world = Minecraft.getInstance().level;
        if (world == null) return;
        var entity = world.getEntity(m.id());
        if (entity == null) return;
        if (m.stopped()) STOPPED.add(entity);
        else STOPPED.remove(entity);
        if (entity instanceof net.minecraft.world.entity.projectile.Projectile) {
            entity.canUpdate(!m.stopped());
            entity.setDeltaMovement(m.velocity());
        }
        entity.setPos(m.pos());
    }

    @SubscribeEvent
    public static void still(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        var entity = event.getEntity();
        if (entity.level().isClientSide && !STOPPED.isEmpty() && STOPPED.contains(entity) && entity.isAlive()) {
            event.setCanceled(true);
            entity.baseTick();
        }
    }

    static final Map<Integer, State> ACTIVE = new HashMap<>();
    static final List<Effect> EFFECTS = new ArrayList<>();
    static final int[] COLORS = {0xce8cff, 0xffe2a0, 0xff427a, 0x9761ff, 0x8effea, 0xdeaa65, 0x479eff, 0xff602f};
    private static final String[] SPIRITS = {"arcane","sacred","wicked","eldritch","aerial","earthen","aqueous","infernal"};
    static final class State {
        CrownPackets.Visual view;
        int age = 56, left; // Mid-cast tracking updates must not replay the opening.
    }
    static final class Effect {
        final CrownPackets.Visual view;
        int age;
        Effect(CrownPackets.Visual view) { this.view = view; }
        int duration() {
            if (view.prime() == view.kind() && view.kind() == 1) return 80;
            if (view.prime() == view.kind() && view.kind() == 5) return 100;
            return view.kind() == 8 ? 34 : view.kind() == 2 ? 14 : 24;
        }
    }
    static void register(IEventBus bus) {
        bus.addListener((RegisterKeyMappingsEvent e) -> e.register(CONFIG));
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(Mirage.TYPE.get(), NoopRenderer::new));
        bus.addListener(DenialSurface::register);
        MinecraftForge.EVENT_BUS.addListener(DenialSurface::render);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DenialSurface::beforePlayer);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, DenialSurface::afterPlayer);
        MinecraftForge.EVENT_BUS.register(CrownClient.class);
        MinecraftForge.EVENT_BUS.addListener(CrownRender::render);
    }

    static void visual(CrownPackets.Visual v) {
        if (v.ticks() > 0) {
            var state = ACTIVE.computeIfAbsent(v.owner(), id -> new State());
            state.view = v;
            state.left = v.ticks();
            if (v.kind() == 8) state.age = 0;
        } else ACTIVE.remove(v.owner());
        if (v.kind() >= 0) EFFECTS.add(new Effect(v));
    }

    @SubscribeEvent public static void unload(net.minecraftforge.event.level.LevelEvent.Unload e) {
        if (e.getLevel().isClientSide()) {
            ACTIVE.clear();
            DOMAINS.clear();
            DenialSurface.release();
            STOPPED.clear();
            MIRAGES.clear();
            EFFECTS.clear();
            held = false;
        }
    }

    private static boolean held;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) return;
        STOPPED.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        DOMAINS.replaceAll((id, d) -> new CrownPackets.Domain(id, d.center(), d.radius(), d.left() - 1));
        DOMAINS.values().removeIf(d -> d.left() <= 0);
        ACTIVE.values().removeIf(s -> { s.age++; return --s.left <= 0; });
        EFFECTS.removeIf(f -> ++f.age >= f.duration());
        if (CONFIG.consumeClick() && mc.screen == null) mc.setScreen(new Wheel());
        State s = ACTIVE.get(mc.player.getId());
        boolean now = s != null && s.view.prime() == Manifestation.AERIAL && mc.options.keyJump.isDown();
        if (now != held || now && s.age == 1) CrownPackets.hover(held = now);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void move(MovementInputUpdateEvent e) {
        var s = ACTIVE.get(e.getEntity().getId());
        if (s == null || (s.view.live() & 1 << Manifestation.AERIAL) == 0 || !ClientMagicData.isCasting()) return;
        // 3.4 redirects vanilla's use-item slowdown (fixed 0.2), without a speed attribute.
        if (!Transcendence.MODERN && (e.getEntity().isUsingItem() || e.getEntity().isPassenger())) return;
        float speed = Transcendence.MODERN
                ? (float)e.getEntity().getAttributeValue(AttributeRegistry.CASTING_MOVESPEED.get()) : 1F;
        var input = e.getInput();
        input.forwardImpulse = CrownRules.restoreInput(input.forwardImpulse, speed);
        input.leftImpulse = CrownRules.restoreInput(input.leftImpulse, speed);
    }

    @SubscribeEvent public static void hud(RenderGuiEvent.Post e) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        var s = ACTIVE.get(mc.player.getId());
        if (s == null) return;
        GuiGraphics g = e.getGuiGraphics();
        int x = g.guiWidth() / 2, y = g.guiHeight() - 65;
        for (int i = 0; i < 8; i++) {
            int u = x - 28 + i * 7;
            int c = (s.view.live() & 1 << i) != 0 ? 0xff000000 | COLORS[i] : 0x90545267;
            g.fill(u, y, u + 5, y + 3, c);
            if (i == s.view.prime()) g.fill(u + 1, y - 3, u + 4, y - 1, -1);
        }
        g.drawString(mc.font, (s.left + 19) / 20 + "s", x + 32, y - 3, 0xffebdb);
    }

    static final class Wheel extends Screen {
        String order = choice.order();
        int prime = choice.prime(), level = 8, mana = 90;
        CrownRules.Power power;
        int radius, cx, cy;
        final ItemStack[] icons = new ItemStack[8];
        Wheel() { super(Component.translatable("spell.maledict.eightfold_manifestation")); }
        @Override public boolean isPauseScreen() { return false; }
        @Override protected void init() {
            cx = width / 2;
            cy = height / 2 - 20;
            radius = Math.min(82, (height - 140) / 2);
            var spell = (EightfoldSpell)io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(EightfoldSpell.ID.toString());
            var manager = ClientMagicData.getSpellSelectionManager();
            if (manager != null) {
                var available = manager.getAllSpells().stream().map(slot -> slot.spellData)
                        .filter(d -> d.getSpell() instanceof EightfoldSpell)
                        .max(Comparator.comparingInt(d -> d.getLevel()));
                if (available.isPresent())
                    level = Math.min(8, spell.getLevelFor(available.get().getLevel(), minecraft.player));
            }
            power = spell.power(level, minecraft.player);
            mana = spell.getManaCost(level);
            for (int i = 0; i < 8; i++) icons[i] = new ItemStack(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(
                    ResourceLocation.fromNamespaceAndPath("malum", SPIRITS[i] + "_spirit"))));
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> {
                CrownPackets.save(new CrownChoice(order, prime));
                onClose();
            }).bounds(cx - 55, height - 24, 110, 20).build());
        }

        private static String number(float value) {
            return java.math.BigDecimal.valueOf(Math.round(value * 1000) / 1000.0).stripTrailingZeros().toPlainString();
        }

        private Component description(int i) {
            float amount = switch (i) {
                case Manifestation.ARCANE -> power.arcane() * 100;
                case Manifestation.SACRED -> power.sacred();
                case Manifestation.WICKED -> power.shard();
                case Manifestation.ELDRITCH -> power.decoyTicks() / 20f;
                case Manifestation.AERIAL -> power.fall();
                case Manifestation.EARTHEN -> power.counter();
                case Manifestation.AQUEOUS -> power.adaptation();
                default -> power.flare(false);
            };
            return Component.translatable("crown.maledict.tip." + i, number(amount));
        }

        private void centered(GuiGraphics g, Component text, int y, int color) {
            float scale = Math.min(1, (width - 12f) / Math.max(1, font.width(text)));
            g.pose().pushPose();
            g.pose().translate(cx, y, 0);
            g.pose().scale(scale, scale, 1);
            g.drawCenteredString(font, text, 0, 0, color);
            g.pose().popPose();
        }

        int x(int i) { return cx + (int)Math.round(radius * Math.sin(Math.PI * i / 4)); }
        int y(int i) { return cy - (int)Math.round(radius * Math.cos(Math.PI * i / 4)); }
        int index(double x, double y) {
            for (int i = 0; i < 8; i++) if (Math.hypot(x - x(i), y - y(i)) <= 16) return i;
            return -1;
        }

        @Override public boolean mouseClicked(double x, double y, int button) {
            int i = index(x, y);
            if (i < 0) return super.mouseClicked(x, y, button);
            if (button == 1) {
                if (!order.contains("" + i)) order += i;
                prime = i;
            } else if (!order.contains("" + i)) order += i;
            else if (order.length() > 1) {
                order = order.replace("" + i, "");
                if (prime == i) prime = order.charAt(0) - '0';
            }
            return true;
        }

        @Override public void render(GuiGraphics g, int mx, int my, float delta) {
            g.fillGradient(0, 0, width, height, 0xe00b1021, 0xf0161024);
            int hover = index(mx, my);
            g.drawCenteredString(font, title, cx, 7, 0xffe5ac);
            g.drawCenteredString(font, Component.translatable("crown.maledict.help"), cx, 21, 0xc5c0d4);
            for (int j = 0; j < 144; j++) {
                int x = cx + (int)(radius * Math.cos(j * Math.PI / 72));
                int y = cy + (int)(radius * Math.sin(j * Math.PI / 72));
                g.fill(x,y,x+1,y+1,0xffa58c65);
            }
            for (int i = 0; i < 8; i++) {
                int x = x(i), y = y(i), n = order.indexOf('0' + i);
                int c = hover == i ? -1 : n < 0 || n >= level ? 0xff544f67 : COLORS[i] | 0xff000000;
                g.fill(x-13,y-13,x+13,y+13,c);
                g.fill(x-12,y-12,x+12,y+12,0xff181328);
                g.renderItem(icons[i], x-8, y-8);
                if (n >= 0) g.drawString(font, "" + (n+1), x+8, y+6, c);
            }
            int i = hover >= 0 ? hover : prime;
            g.renderItem(icons[prime], cx-8, cy-20);
            g.drawCenteredString(font, Component.translatable("crown.maledict." + i), cx, cy, COLORS[i]);
            g.drawCenteredString(font, Component.translatable("crown.maledict.cost", Math.min(level, order.length()), level, mana), cx, cy+12, 0xe0d6bc);
            boolean infernal = i == Manifestation.INFERNAL;
            centered(g, description(i), height - (infernal ? 65 : 52), 0xf7e8cc);
            if (infernal)
                centered(g, Component.translatable("crown.maledict.fuel", number(power.flare(true))), height - 52, 0xf7e8cc);
            centered(g, Component.translatable("crown.maledict.exalted." + i, Component.keybind("key.jump")),
                    height - 39, 0xe9be76);
            super.render(g, mx, my, delta);
        }
    }
}
