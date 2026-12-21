package org.brahypno.maledict.compat.irons;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

final class CrownPackets {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            EightfoldSpell.ID, () -> "3", "3"::equals, "3"::equals);

    record Domain(int owner, Vec3 center, int radius, int left) {}
    record Freeze(int id, boolean stopped, Vec3 pos, Vec3 velocity) {
        Freeze(net.minecraft.world.entity.Entity e, boolean stopped) {
            this(e.getId(), stopped, e.position(), e.getDeltaMovement());
        }
    }

    static void domain(ServerPlayer p, Vec3 center, int radius, int left) {
        CHANNEL.send(PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
                center.x, center.y, center.z, 80, p.level().dimension())), new Domain(p.getId(), center, radius, left));
    }

    static void freeze(net.minecraft.world.entity.Entity e, boolean stopped) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> e), new Freeze(e, stopped));
    }

    static void freeze(ServerPlayer player, net.minecraft.world.entity.Entity e) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Freeze(e, true));
    }

    record Edit(CrownChoice value) {}
    record Sync(CrownChoice value) {}
    record Hover(boolean held) {}
    record Visual(int owner, int mask, int live, int prime, int ticks, int kind, Vec3 from, Vec3 to) {
        void send(ServerPlayer player) {
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), this);
        }
    }

    private static void write(CrownChoice c, FriendlyByteBuf b) {
        b.writeUtf(c.order(), 8).writeByte(c.prime());
    }

    private static CrownChoice read(FriendlyByteBuf b) {
        return new CrownChoice(b.readUtf(8), b.readByte());
    }

    static void register() {
        CHANNEL.messageBuilder(Domain.class, 4, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m,b) -> b.writeInt(m.owner).writeDouble(m.center.x).writeDouble(m.center.y)
                        .writeDouble(m.center.z).writeInt(m.radius).writeInt(m.left))
                .decoder(b -> new Domain(b.readInt(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), b.readInt(), b.readInt()))
                .consumerMainThread((m,c) -> CrownClient.domain(m)).add();
        CHANNEL.messageBuilder(Freeze.class, 5, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m,b) -> {
                    b.writeInt(m.id).writeBoolean(m.stopped);
                    for (Vec3 v : new Vec3[]{m.pos, m.velocity}) b.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
                }).decoder(b -> new Freeze(b.readInt(), b.readBoolean(),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble())))
                .consumerMainThread((m,c) -> CrownClient.freeze(m)).add();
        CHANNEL.messageBuilder(Edit.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m,b) -> write(m.value, b)).decoder(b -> new Edit(read(b)))
                .consumerMainThread((m,c) -> m.value.save(c.get().getSender())).add();
        CHANNEL.messageBuilder(Sync.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m,b) -> write(m.value, b)).decoder(b -> new Sync(read(b)))
                .consumerMainThread((m,c) -> CrownClient.choice = m.value).add();
        CHANNEL.messageBuilder(Hover.class, 2, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m,b) -> b.writeBoolean(m.held)).decoder(b -> new Hover(b.readBoolean()))
                .consumerMainThread((m,c) -> Manifestation.hover(c.get().getSender(), m.held)).add();
        CHANNEL.messageBuilder(Visual.class, 3, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((m,b) -> {
                    b.writeInt(m.owner).writeInt(m.mask).writeInt(m.live).writeInt(m.prime).writeInt(m.ticks).writeInt(m.kind);
                    for (Vec3 v : new Vec3[]{m.from, m.to}) b.writeDouble(v.x).writeDouble(v.y).writeDouble(v.z);
                }).decoder(b -> new Visual(b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt(),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble()),
                        new Vec3(b.readDouble(), b.readDouble(), b.readDouble())))
                .consumerMainThread((m,c) -> CrownClient.visual(m)).add();
    }

    static void sync(ServerPlayer p) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new Sync(CrownChoice.get(p)));
    }

    static void save(CrownChoice c) { CHANNEL.sendToServer(new Edit(c)); }
    static void hover(boolean held) { CHANNEL.sendToServer(new Hover(held)); }
}
