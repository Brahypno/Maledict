package org.brahypno.maledict.common.item.weapon.incursus;

import com.sammy.malum.common.block.curiosities.obelisk.runewood.RunewoodObeliskBlockEntity;
import com.sammy.malum.common.block.curiosities.spirit_altar.AltarCraftingHelper;
import com.sammy.malum.common.block.curiosities.spirit_altar.IAltarAccelerator;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemStackHandler;
import org.brahypno.maledict.network.IncursusAltarPacket;
import org.brahypno.maledict.network.MaledictNetwork;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.ArrayList;
import java.util.List;

public final class IncursusAltarPresentation {
    public static final int SNAPSHOT_INTERVAL = 5;
    // Malum retains 80% of the cap after a pedestal round. Each later round takes the last 20%.
    private static final float NEXT_ROUND = 0.2F;

    public static boolean matches(SpiritAltarBlockEntity altar) {
        return lover(altar) || altar.recipe != null && altar.recipe.output.is(MaledictItems.INCURSUS_BLADE.get());
    }

    public static boolean lover(SpiritAltarBlockEntity altar) {
        return altar.recipe != null && altar.recipe.output.is(MaledictItems.LOVER_AXE.get());
    }

    public static void snapshot(ServerLevel level, SpiritAltarBlockEntity altar, long session) {
        var requirements = altar.recipe.extraItems;
        var collected = new ItemStackHandler(altar.extrasInventory.getSlots());
        for (int slot = 0; slot < collected.getSlots(); slot++) {
            collected.setStackInSlot(slot, altar.extrasInventory.getStackInSlot(slot).copy());
        }
        int completed = 0;
        for (var requirement : requirements) {
            int extracted = AltarCraftingHelper.extractIngredient(
                    collected, requirement.ingredient, requirement.count, false)
                    .stream().mapToInt(stack -> stack.getCount()).sum();
            if (extracted != requirement.count) {
                break;
            }
            completed++;
        }

        int cap = Math.max(1, (int) (300 / altar.speed));
        int retained = (int) (cap * (1 - NEXT_ROUND));
        int roundLength = cap - retained;
        // A successful extraction starts another round. Craft runs when consume finds no next ingredient.
        int total = cap + requirements.size() * roundLength;
        int work = completed == 0 ? altar.progress : completed * roundLength + altar.progress;
        send(level, altar, session, IncursusAltarPacket.Kind.RUNNING, altar.getItemPos(),
                Mth.clamp((float) work / total, 0, 1), 1F / total, lover(altar) ? acceleratorOrigins(altar) : List.of(), 0);
    }

    public static void send(ServerLevel level, SpiritAltarBlockEntity altar, long session,
                            IncursusAltarPacket.Kind kind, Vec3 itemPos,
                            float progress, float rate, List<Vec3> sources, int resultId) {
        MaledictNetwork.sendIncursusAltar(level,
                new IncursusAltarPacket(altar.getBlockPos(), session, kind, itemPos, progress, rate, sources,
                        lover(altar), resultId));
    }

    public static List<Vec3> acceleratorOrigins(SpiritAltarBlockEntity altar) {
        List<Vec3> origins = new ArrayList<>();
        for (IAltarAccelerator accelerator : altar.accelerators) {
            if (accelerator instanceof BlockEntity block && !block.isRemoved() && accelerator.canAccelerate()) {
                Vec3 offset = accelerator instanceof RunewoodObeliskBlockEntity obelisk
                        ? obelisk.getParticleOffset() : new Vec3(0.5, 0.9, 0.5);
                origins.add(Vec3.atLowerCornerOf(block.getBlockPos()).add(offset));
            }
        }
        return origins;
    }

    private IncursusAltarPresentation() {}
}
