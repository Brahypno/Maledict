package org.brahypno.maledict.compat.irons;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

record CrownChoice(String order, int prime) {
    static final CrownChoice DEFAULT = new CrownChoice("10562347", 1);
    private static final String KEY = "MaledictCrown";

    boolean valid() {
        return order.matches("[0-7]{1,8}") && order.chars().distinct().count() == order.length()
                && prime >= 0 && prime < 8 && order.indexOf('0' + prime) >= 0;
    }

    int mask(int level) {
        int bits = 0;
        for (int i = 0; i < Math.min(level, order.length()); i++) bits |= 1 << (order.charAt(i) - '0');
        return bits;
    }

    static CrownChoice get(ServerPlayer p) {
        var tag = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY);
        var choice = new CrownChoice(tag.getString("order"), tag.getInt("prime"));
        return choice.valid() ? choice : DEFAULT;
    }

    void save(ServerPlayer p) {
        if (!valid()) return;
        var root = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        var tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("order", order);
        tag.putInt("prime", prime);
        root.put(KEY, tag);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, root);
        CrownPackets.sync(p);
    }
}
