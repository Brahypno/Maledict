package org.brahypno.maledict.common.item.curio.starwater;

import com.sammy.malum.common.item.curiosities.curios.MalumCurioItem;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import static org.brahypno.maledict.common.item.EffectTooltipComponents.negativeEffect;
import static org.brahypno.maledict.common.item.EffectTooltipComponents.positiveEffect;
import org.brahypno.maledict.registry.MaledictItems;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;

import java.util.List;
import java.util.function.Consumer;

public final class StarwaterReflectionItem extends MalumCurioItem {
    public static final String SLOT = "hands";
    public static final ResourceLocation NEXT_TRACKS_PROPERTY =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "next_tracks");

    public StarwaterReflectionItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), MalumTrinketType.VOID);
    }

    public static boolean isEquipped(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(inventory -> inventory.findCurios(MaledictItems.STARWATER_REFLECTION.get()).stream()
                        .anyMatch(slot -> SLOT.equals(slot.slotContext().identifier())))
                .orElse(false);
    }

    public static List<SlotResult> equippedTrackingCurios(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .map(inventory -> inventory.findCurios(stack -> !stack.is(MaledictItems.STARWATER_REFLECTION.get())
                        && stack.is(MaledictTags.TRACKING_CURIOS)))
                .orElseGet(List::of);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return SLOT.equals(context.identifier()) && super.canEquip(context, stack);
    }

    @Override
    public void addExtraTooltipLines(Consumer<Component> tooltip) {
        tooltip.accept(negativeEffect("maledict.starwater_reflection.deflection"));
        tooltip.accept(positiveEffect("maledict.starwater_reflection.tracking"));
    }
}
