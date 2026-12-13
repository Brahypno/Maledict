package org.brahypno.maledict.common.item.weapon.incursus;

import com.sammy.malum.common.block.curiosities.obelisk.runewood.RunewoodObeliskBlockEntity;
import com.sammy.malum.common.block.curiosities.spirit_altar.AltarCraftingHelper;
import com.sammy.malum.common.block.curiosities.spirit_altar.SpiritAltarBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.brahypno.maledict.network.MaledictNetwork;
import org.brahypno.maledict.network.clientbound.IncursusAltarPacket;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class IncursusAltarPresentation {
    public static final int SNAPSHOT_INTERVAL = 5;

    public static boolean matches(SpiritAltarBlockEntity altar) {
        return lover(altar) || altar.recipe != null && altar.recipe.result.is(MaledictItems.INCURSUS_BLADE.get());
    }

    public static boolean lover(SpiritAltarBlockEntity altar) {
        return altar.recipe != null && altar.recipe.result.is(MaledictItems.LOVER_AXE.get());
    }

    public static void snapshot(ServerLevel level, SpiritAltarBlockEntity altar, long session) {
        var requirements = altar.recipe.extraInputs;
        var collected = new ItemStackHandler(altar.extrasInventory.getSlots());
        for (int slot = 0; slot < collected.getSlots(); slot++) {
            collected.setStackInSlot(slot, altar.extrasInventory.getStackInSlot(slot).copy());
        }
        int completed = 0;
        for (var requirement : requirements) {
            int extracted = AltarCraftingHelper.extractIngredient(
                    collected, requirement.ingredient(), requirement.count(), false)
                    .stream().mapToInt(stack -> stack.getCount()).sum();
            if (extracted != requirement.count()) {
                break;
            }
            completed++;
        }

        // Malum retains 80% after each extraction it can store. Its extra inventory rejects
        // spirits, so the stock recipe completes on the Umbral Spirit extraction itself.
        int extraRounds = 0;
        for (var requirement : requirements) {
            var candidates = requirement.ingredient().getItems();
            if (candidates.length > 0 && Arrays.stream(candidates).noneMatch(stack -> altar.extrasInventory.isItemValid(0, stack))) {
                break;
            }
            extraRounds++;
        }
        int cap = Math.max(1, (int) (300 / altar.speed));
        int roundLength = cap - (int) (cap * 0.8F);
        int total = cap + extraRounds * roundLength;
        int work = completed * roundLength + altar.progress;
        send(level, altar, session, IncursusAltarPacket.Kind.RUNNING, altar.getItemPos(),
                Mth.clamp((float) work / total, 0, 1), 1F / total, lover(altar) ? acceleratorOrigins(altar) : List.of(), lover(altar), 0);
    }

    public static void send(ServerLevel level, SpiritAltarBlockEntity altar, long session,
                            IncursusAltarPacket.Kind kind, Vec3 itemPos,
                            float progress, float rate, List<Vec3> sources, boolean lover, int resultId) {
        MaledictNetwork.sendIncursusAltar(level,
                new IncursusAltarPacket(altar.getBlockPos(), session, kind, itemPos, progress, rate, sources,
                        lover, resultId));
    }

    public static List<Vec3> acceleratorOrigins(SpiritAltarBlockEntity altar) {
        List<Vec3> origins = new ArrayList<>();
        for (var accelerator : altar.accelerators) {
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
