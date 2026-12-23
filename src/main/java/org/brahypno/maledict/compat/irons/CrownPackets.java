package org.brahypno.maledict.compat.irons;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

final class CrownPackets {

    record Domain(int owner, Vec3 center, int radius, int left) implements CustomPacketPayload {
        static final Type<Domain> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "crown_domain"));
        @Override public Type<Domain> type() { return TYPE; }
    }

    record Freeze(int id, boolean stopped, Vec3 pos, Vec3 velocity) implements CustomPacketPayload {
        static final Type<Freeze> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "crown_freeze"));
        @Override public Type<Freeze> type() { return TYPE; }

        Freeze(net.minecraft.world.entity.Entity e, boolean stopped) {
            this(e.getId(), stopped, e.position(), e.getDeltaMovement());
        }
    }

    static void domain(ServerPlayer p, Vec3 center, int radius, int left) {
        PacketDistributor.sendToPlayersNear(p.serverLevel(), null, center.x, center.y, center.z, 80, new Domain(p.getId(), center, radius, left));
    }

    static void freeze(net.minecraft.world.entity.Entity e, boolean stopped) {
        PacketDistributor.sendToPlayersTrackingEntity(e, new Freeze(e, stopped));
    }

    static void freeze(ServerPlayer player, net.minecraft.world.entity.Entity e) {
        PacketDistributor.sendToPlayer(player, new Freeze(e, true));
    }

    record Edit(CrownChoice value) implements CustomPacketPayload {
        static final Type<Edit> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "crown_edit"));
        @Override public Type<Edit> type() { return TYPE; }
    }

    record Sync(CrownChoice value) implements CustomPacketPayload {
        static final Type<Sync> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "crown_sync"));
        @Override public Type<Sync> type() { return TYPE; }
    }

    record Hover(boolean held) implements CustomPacketPayload {
        static final Type<Hover> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "crown_hover"));
        @Override public Type<Hover> type() { return TYPE; }
    }

    record Visual(int owner, int mask, int live, int prime, int ticks, int kind, Vec3 from, Vec3 to) implements CustomPacketPayload {
        static final Type<Visual> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "crown_visual"));
        @Override public Type<Visual> type() { return TYPE; }

        void send(ServerPlayer player) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, this);
        }
    }

    private static void write(CrownChoice c, FriendlyByteBuf b) {
        b.writeUtf(c.order(), 8).writeByte(c.prime());
    }

    private static CrownChoice read(FriendlyByteBuf b) {
        return new CrownChoice(b.readUtf(8), b.readByte());
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("3").optional();
        registrar.playToClient(Domain.TYPE,
                StreamCodec.<FriendlyByteBuf, Domain>ofMember((m, b) -> b.writeInt(m.owner).writeDouble(m.center.x).writeDouble(m.center.y)
                        .writeDouble(m.center.z).writeInt(m.radius).writeInt(m.left),
                        b -> new Domain(b.readInt(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readInt(), b.readInt())),
                (m, c) -> CrownClient.domain(m));
        registrar.playToClient(Freeze.TYPE,
                StreamCodec.<FriendlyByteBuf, Freeze>ofMember((m, b) -> {
                    b.writeInt(m.id).writeBoolean(m.stopped);
                    for (Vec3 v : new Vec3[]{m.pos, m.velocity}) b.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
                },
                        b -> new Freeze(b.readInt(), b.readBoolean(),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble()))),
                (m, c) -> CrownClient.freeze(m));
        registrar.playToServer(Edit.TYPE,
                StreamCodec.<FriendlyByteBuf, Edit>ofMember((m, b) -> write(m.value, b),
                        b -> new Edit(read(b))),
                (m, c) -> m.value.save((ServerPlayer) c.player()));
        registrar.playToClient(Sync.TYPE,
                StreamCodec.<FriendlyByteBuf, Sync>ofMember((m, b) -> write(m.value, b),
                        b -> new Sync(read(b))),
                (m, c) -> CrownClient.choice = m.value);
        registrar.playToServer(Hover.TYPE,
                StreamCodec.<FriendlyByteBuf, Hover>ofMember((m, b) -> b.writeBoolean(m.held),
                        b -> new Hover(b.readBoolean())),
                (m, c) -> Manifestation.hover((ServerPlayer) c.player(), m.held));
        registrar.playToClient(Visual.TYPE,
                StreamCodec.<FriendlyByteBuf, Visual>ofMember((m, b) -> {
                    b.writeInt(m.owner).writeInt(m.mask).writeInt(m.live).writeInt(m.prime).writeInt(m.ticks).writeInt(m.kind);
                    for (Vec3 v : new Vec3[]{m.from, m.to}) b.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
                },
                        b -> new Visual(b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt(),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble()))),
                (m, c) -> CrownClient.visual(m));
    }

    static void sync(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p, new Sync(CrownChoice.get(p)));
    }

    static void save(CrownChoice c) { PacketDistributor.sendToServer(new Edit(c)); }
    static void hover(boolean held) { PacketDistributor.sendToServer(new Hover(held)); }
}
