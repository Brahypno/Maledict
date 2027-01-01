package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.maledict.Maledict;

import java.util.*;
import java.util.function.Consumer;

import static org.brahypno.maledict.compat.irons.BanquetState.*;

public final class Banquet {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Maledict.MODID);
    public static final RegistryObject<Item> STAFF = ITEMS.register("ephemeral_banquet", () ->
            Transcendence.MODERN ? new BanquetStaffItem() : new Item(new Item.Properties().stacksTo(1)));
    private static final String COOLDOWN = "maledict:banquet_ready";
    private static final UUID BONUS = UUID.fromString("87a74546-4c91-4d47-8c88-5423170b268f");
    private static final UUID QUILL = UUID.fromString("8595364b-2000-43da-857b-e55ac75bd0d8");
    private static final Map<ServerPlayer, Banquet> PLAYERS = new WeakHashMap<>();
    private static final Set<RecastInstance> CUT = Collections.newSetFromMap(new WeakHashMap<>());
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "ephemeral_banquet"), () -> "1", "1"::equals, "1"::equals);

    private static final ForgeConfigSpec.Builder CONFIG = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec.IntValue FIRST = CONFIG.defineInRange("firstDecayTicks", 240, 1, 72000);
    private static final ForgeConfigSpec.IntValue DECAY = CONFIG.defineInRange("decayTicks", 100, 1, 72000);
    private static final ForgeConfigSpec.IntValue DURATION = CONFIG.defineInRange("riteTicks", 400, 1, 72000);
    private static final ForgeConfigSpec.IntValue DELAY = CONFIG.defineInRange("cooldownTicks", 1200, 0, 72000);
    private static final ForgeConfigSpec.DoubleValue WHIM = CONFIG.defineInRange("perStack", .05, 0, .25);
    private static final ForgeConfigSpec.DoubleValue POWER = CONFIG.defineInRange("quillPower", .50, 0, 10);
    private static final ForgeConfigSpec.DoubleValue REGEN = CONFIG.defineInRange("leisurePerTier", .25, 0, 10);

    static void register(IEventBus bus, ModLoadingContext context) {
        ITEMS.register(bus);
        if (!Transcendence.MODERN) return;
        context.registerConfig(ModConfig.Type.SERVER, CONFIG.build(), "maledict-banquet.toml");
        MinecraftForge.EVENT_BUS.register(Banquet.class);
        CHANNEL.messageBuilder(View.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((v,b) -> b.writeInt(v.owner).writeByte(v.stacks).writeByte(v.leisure)
                        .writeByte(v.relic).writeLong(v.expires).writeLong(v.ready))
                .decoder(b -> new View(b.readInt(), b.readByte(), b.readByte(), b.readByte(), b.readLong(), b.readLong()))
                .consumerMainThread((v,c) -> BanquetClient.sync(v)).add();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BanquetClient.register(bus));
    }

    record View(int owner, int stacks, int leisure, int relic, long expires, long ready) {}

    static Timing timing() {
        return new Timing(FIRST.get(), DECAY.get(), DURATION.get(), DELAY.get());
    }

    private final BanquetState state = new BanquetState();
    private View sent;
    private boolean idle;
    private Cast cast;

    private static final class Cast {
        final AbstractSpell spell;
        final CastSource source;
        final Relic relic;
        final int stacks;
        boolean released, failed, resolving;

        Cast(AbstractSpell spell, CastSource source, BanquetState state) {
            this.spell = spell;
            this.source = source;
            relic = state.next;
            stacks = state.stacks;
        }
    }

    private Banquet(ServerPlayer p) {
        state.ready = p.getPersistentData().getLong(COOLDOWN);
    }

    private static boolean held(Player p) {
        return Transcendence.MODERN && p.isAlive() && !p.isSpectator() && p.getMainHandItem().is(STAFF.get());
    }

    private static boolean manual(CastSource source) {
        return source == CastSource.SPELLBOOK || source == CastSource.SWORD || source == CastSource.SCROLL;
    }

    private static void modifier(ServerPlayer p, Attribute attribute, UUID id, double value) {
        var instance = p.getAttribute(attribute);
        if (instance == null) return;
        var old = instance.getModifier(id);
        if (old != null && old.getAmount() == value) return;
        if (old != null) instance.removeModifier(id);
        if (value != 0) instance.addTransientModifier(new AttributeModifier(id, "Ephemeral Banquet",
                value, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    private void update(ServerPlayer p) {
        boolean held = held(p);
        // A channel may have already earned a stack. Its later pulses still use the starting bonus.
        int stacks = cast != null && cast.spell.getCastType() == CastType.CONTINUOUS ? cast.stacks : state.stacks;
        double amount = held ? stacks * WHIM.get() : 0;
        modifier(p, AttributeRegistry.SPELL_POWER.get(), BONUS, amount);
        modifier(p, AttributeRegistry.CAST_TIME_REDUCTION.get(), BONUS, amount);
        modifier(p, AttributeRegistry.MANA_REGEN.get(), BONUS, held ? state.leisure * REGEN.get() : 0);
        var view = new View(p.getId(), held ? state.stacks : 0, state.leisure,
                state.next == null ? -1 : state.next.ordinal(), state.expires, held ? state.ready : 0);
        if (!view.equals(sent)) {
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), view);
            sent = view;
        }
    }

    private static void tick(ServerPlayer p) {
        boolean held = held(p);
        var b = held ? PLAYERS.computeIfAbsent(p, Banquet::new) : PLAYERS.get(p);
        if (b == null || (!held && b.idle)) return;
        b.idle = !held;
        boolean casting = held && MagicData.getPlayerMagicData(p).isCasting();
        if (!held || !casting) b.cast = null;
        b.state.tick(p.level().getGameTime(), held, casting, timing());
        b.update(p);
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p) tick(p);
    }

    @SubscribeEvent
    public static void equip(LivingEquipmentChangeEvent e) {
        if (e.getSlot() == net.minecraft.world.entity.EquipmentSlot.MAINHAND && e.getEntity() instanceof ServerPlayer p)
            tick(p);
    }

    @SubscribeEvent
    public static void tracking(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer target && e.getEntity() instanceof ServerPlayer observer) {
            var b = PLAYERS.get(target);
            if (b != null && b.sent != null) CHANNEL.send(PacketDistributor.PLAYER.with(() -> observer), b.sent);
        }
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && PLAYERS.containsKey(p)) PLAYERS.get(p).sent = null;
    }

    @SubscribeEvent
    public static void clone(PlayerEvent.Clone e) {
        e.getEntity().getPersistentData().putLong(COOLDOWN, e.getOriginal().getPersistentData().getLong(COOLDOWN));
        PLAYERS.remove(e.getOriginal());
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e) {
        PLAYERS.remove(e.getEntity());
    }

    private static void interrupt(Player player) {
        if (!(player instanceof ServerPlayer p)) return;
        var b = PLAYERS.get(p);
        if (b == null) return;
        b.state.interrupt();
        b.update(p);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attack(AttackEntityEvent e) { interrupt(e.getEntity()); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingDamageEvent e) {
        if (e.getAmount() > 0 && e.getEntity() instanceof Player p) interrupt(p);
    }

    public static int checkCost(Player p, CastSource source, int cost) {
        if (!(p instanceof ServerPlayer server) || !held(p) || !manual(source)) return cost;
        var b = PLAYERS.get(server);
        if (b == null) return cost;
        b.state.tick(p.level().getGameTime(), true, false, timing());
        return mana(cost, b.state.stacks, WHIM.get(), b.state.next == Relic.CUP);
    }

    public static int prepare(Player player, AbstractSpell spell, CastSource source, int duration) {
        if (!(player instanceof ServerPlayer p) || !held(p) || !manual(source)) return duration;
        var b = PLAYERS.computeIfAbsent(p, Banquet::new);
        b.state.tick(p.level().getGameTime(), true, true, timing());
        b.cast = new Cast(spell, source, b.state);
        b.update(p);
        return b.state.next == Relic.PLATE && spell.getCastType() == CastType.LONG ? plate(duration) : duration;
    }

    public static int releaseCost(ServerPlayer p, AbstractSpell spell, int cost) {
        var b = PLAYERS.get(p);
        if (b == null || !held(p) || b.cast == null || b.cast.spell != spell || !b.cast.resolving) return cost;
        return mana(cost, b.cast.stacks, WHIM.get(), !b.cast.released && b.cast.relic == Relic.CUP);
    }

    public static int channelCost(ServerPlayer p, int cost) {
        var b = PLAYERS.get(p);
        if (b == null || b.cast == null || !held(p)) return cost;
        int reduced = mana(cost, b.cast.stacks, WHIM.get(), false);
        // Iron checks the cost of two pulses before deciding whether this one must be the last.
        return !b.cast.released && b.cast.relic == Relic.CUP ? (reduced + 1) / 2 : reduced;
    }

    static void failed(ServerPlayer p) {
        var b = PLAYERS.get(p);
        if (b != null && b.cast != null && b.cast.resolving) b.cast.failed = true;
    }

    public static boolean cut(RecastInstance recast) {
        return CUT.remove(recast);
    }

    public static boolean cutChannel(ServerPlayer p, AbstractSpell spell, CastSource source) {
        var b = PLAYERS.get(p);
        Cast c = b == null ? null : b.cast;
        return c != null && c.released && c.relic == Relic.KNIFE && c.spell == spell && c.source == source
                && spell.getCastType() == CastType.CONTINUOUS;
    }

    public static void release(ServerPlayer p, AbstractSpell spell, CastSource source, boolean cooldown, Consumer<Boolean> run) {
        var b = PLAYERS.get(p);
        Cast c = b == null ? null : b.cast;
        if (c == null || c.spell != spell || c.source != source || c.resolving || !held(p)) {
            run.accept(cooldown);
            return;
        }
        long now = p.level().getGameTime();
        if (!c.released && c.relic != null && now >= b.state.expires) {
            b.cast = null;
            run.accept(cooldown);
            return;
        }
        boolean quill = c.relic == Relic.QUILL;
        boolean knife = c.relic == Relic.KNIFE;
        c.resolving = true;
        try {
            if (quill) modifier(p, AttributeRegistry.SPELL_POWER.get(), QUILL, POWER.get());
            run.accept(cooldown && !knife);
        } finally {
            c.resolving = false;
            if (quill) modifier(p, AttributeRegistry.SPELL_POWER.get(), QUILL, 0);
        }
        if (c.released || c.failed || !held(p)) return;
        c.released = true;
        if (knife) {
            var recast = MagicData.getPlayerMagicData(p).getPlayerRecasts().getRecastInstance(spell.getSpellId());
            if (recast != null) CUT.add(recast);
        }
        int old = b.state.stacks;
        b.state.success(spell.getSpellId(), now, timing());
        boolean opened = b.state.next == Relic.CUP;
        if (opened) p.getPersistentData().putLong(COOLDOWN, b.state.ready);
        if (opened || old != b.state.stacks || c.relic != null) {
            p.level().playSound(null, p.blockPosition(), opened ? SoundEvents.AMETHYST_BLOCK_CHIME
                    : SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.PLAYERS, opened ? .8f : .4f,
                    opened ? 1.5f : .9f + .16f * (c.relic == null ? b.state.stacks : c.relic.ordinal()));
        }
        b.update(p);
    }
}
