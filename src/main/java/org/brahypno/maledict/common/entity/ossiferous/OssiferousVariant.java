package org.brahypno.maledict.common.entity.ossiferous;

import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import org.brahypno.maledict.common.realm.BlightedRealm;

public enum OssiferousVariant {
    COMMON("common"), FROST("frost"), GRIT("grit"), SALT("salt"), MARSH("marsh");

    public final String id;

    OssiferousVariant(String id) {
        this.id = id;
    }

    public static OssiferousVariant byId(String id) {
        for (var variant : values()) if (variant.id.equals(id)) return variant;
        return COMMON;
    }

    public static OssiferousVariant local(Holder<Biome> biome) {
        if (biome.is(BlightedRealm.SNOWFIELDS)) return FROST;
        if (biome.is(BlightedRealm.DESERT)) return GRIT;
        if (biome.is(BlightedRealm.SALT_FLATS)) return SALT;
        if (biome.is(BlightedRealm.SWAMP) || biome.is(BlightedRealm.MANGROVE_SWAMP)) return MARSH;
        return COMMON;
    }
}
