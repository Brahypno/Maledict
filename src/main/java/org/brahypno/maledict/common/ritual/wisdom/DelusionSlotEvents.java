package org.brahypno.maledict.common.ritual.wisdom;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 视界槽存在即免疫黑暗；空槽和关闭渲染开关都保留免疫。
 */
@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class DelusionSlotEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEffectInstance().getEffect() == MobEffects.DARKNESS
            && event.getEntity() instanceof Player player && hasVisionSlot(player)){
            event.setResult(Event.Result.DENY);
        }
    }

    static boolean hasVisionSlot(Player player) {
        return CuriosApi.getCuriosInventory(player)
                        .map(inventory -> inventory.getStacksHandler(WisdomSacrifice.DELUSION_SLOT)
                                                   .map(stacks -> stacks.getSlots() > 0).orElse(false))
                        .orElse(false);
    }

    private DelusionSlotEvents() {
    }
}
