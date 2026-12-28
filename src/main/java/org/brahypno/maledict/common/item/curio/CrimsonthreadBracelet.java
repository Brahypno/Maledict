package org.brahypno.maledict.common.item.curio;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.common.combat.vitals.DelayedVitals;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

public final class CrimsonthreadBracelet extends Item implements ICurioItem {
    private static final int RANGE = 32;

    public CrimsonthreadBracelet() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.maledict.crimsonthread_bracelet").withStyle(ChatFormatting.RED));
    }

    @Override
    public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
        return true;
    }

    @Override
    public void curioTick(SlotContext context, ItemStack stack) {
        if (!(context.entity() instanceof ServerPlayer player) || !player.isAlive() || player.isSpectator()
                || player.tickCount % 10 != 0 || context.cosmetic()) return;
        var first = CuriosApi.getCuriosInventory(player).resolve().flatMap(inv -> inv.findFirstCurio(this));
        if (first.isEmpty() || first.get().stack() != stack) return;

        var members = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(RANGE),
                mob -> !(mob instanceof Player) && mob.isAlive() && mob.distanceToSqr(player) <= RANGE * RANGE
                        && CompanionOwner.belongsTo(mob, player));
        if (members.isEmpty()) return;
        members.add(player);
        balance(members);
    }

    private static void balance(List<LivingEntity> members) {
        double health = 0, capacity = 0;
        for (var member : members) {
            health += member.getHealth();
            capacity += member.getMaxHealth();
        }
        double ratio = health / capacity;
        if (!(ratio > 0 && ratio < 1)) return;

        // Use one rate for the entire group so the last small transfer also conserves health.
        double surplus = 0;
        for (var member : members) {
            surplus += Math.max(0, member.getHealth() - ratio * member.getMaxHealth());
        }
        if (surplus < 1.0e-6) return;
        double rate = surplus <= 0.01 ? 1 : 0.25;
        double restored = 0;
        for (var member : members) {
            float before = member.getHealth();
            double deficit = ratio * member.getMaxHealth() - before;
            if (deficit <= 0 || !member.isAlive()) continue;
            // The Priestess and Melancholia can turn healing into debt cancellation or queued health.
            var vitals = member instanceof Player ? DelayedVitals.get(member) : null;
            float queued = vitals == null ? 0 : vitals.pool().pendingHeal();
            float debt = vitals == null ? 0 : vitals.pool().pendingDamage();
            if (deficit <= queued) continue;
            float amount = (float) ((deficit - queued) * rate);
            member.heal(amount);
            // Healing events may cancel, reduce or amplify a transfer.
            if (member.getHealth() > before + amount) member.setHealth(before + amount);
            float applied = member.getHealth() - before;
            if (vitals != null) {
                applied += (vitals.pool().pendingHeal() - queued) + (debt - vitals.pool().pendingDamage());
            }
            restored += Math.max(0, Math.min(amount, applied));
        }
        if (restored == 0) return;
        double share = Math.min(rate, restored / surplus);
        for (var member : members) {
            float before = member.getHealth();
            double excess = before - ratio * member.getMaxHealth();
            if (excess <= 0 || !member.isAlive()) continue;
            float after = (float) (before - excess * share);
            if (after > 0 && after < before) member.setHealth(after);
        }
    }
}
