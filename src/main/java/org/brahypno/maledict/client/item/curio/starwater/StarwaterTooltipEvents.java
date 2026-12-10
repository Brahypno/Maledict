package org.brahypno.maledict.client.item.curio.starwater;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterReflectionItem;
import org.brahypno.maledict.registry.MaledictItems;

@EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT)
public final class StarwaterTooltipEvents {
    private static final String SYNERGY = "tooltip.maledict.starwater_reflection.synergy";

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(MaledictItems.STARWATER_REFLECTION.get())) {
            return;
        }
        Player player = event.getEntity();
        boolean wearingReflection = player != null && StarwaterReflectionItem.isEquipped(player);
        var tooltip = event.getToolTip();
        if (wearingReflection) {
            var curios = StarwaterReflectionItem.equippedTrackingCurios(player);
            curios.stream().map(slot -> slot.stack().getHoverName()).distinct().forEach(name ->
                    tooltip.add(Component.translatable(SYNERGY, name).withStyle(ChatFormatting.BLUE)));
            if (!curios.isEmpty()) {
                tooltip.add(Component.translatable("tooltip.maledict.starwater_reflection.acceleration")
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        var tower = MaledictItems.PITCH_BLACK_TOWER.get();
        boolean towerActive = wearingReflection && (player.getMainHandItem().is(tower) || player.getOffhandItem().is(tower));
        tooltip.add(Component.translatable(SYNERGY, tower.getDescription())
                .withStyle(towerActive ? ChatFormatting.BLUE : ChatFormatting.GRAY));

    }

    private StarwaterTooltipEvents() {}
}
