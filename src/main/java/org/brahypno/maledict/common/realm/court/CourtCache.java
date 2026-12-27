package org.brahypno.maledict.common.realm.court;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;

public enum CourtCache {
    OFFERING("offering", 0, 3, -36),
    GALLERY("gallery", -30, 0, 11),
    VAULT("vault", 16, 7, -36);

    public final ResourceLocation loot;
    final BlockPos offset;

    CourtCache(String name, int x, int y, int z) {
        loot = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "chests/sunken_court/" + name);
        offset = new BlockPos(x, y, z);
    }

    public BlockPos position(BlockPos floor) {
        return floor.offset(offset);
    }
}
