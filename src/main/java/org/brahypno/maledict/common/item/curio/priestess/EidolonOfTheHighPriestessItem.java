package org.brahypno.maledict.common.item.curio.priestess;

import org.brahypno.maledict.common.item.curio.CurioEffectKeys;
import com.google.common.collect.Multimap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import org.brahypno.maledict.common.item.curio.AbstractVisionCurioItem;
import org.brahypno.maledict.registry.MaledictAttributes;
import org.brahypno.maledict.registry.MaledictItems;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

/**
 * Vision abilities accumulate on top of stage zero's Omen.
 */
public final class EidolonOfTheHighPriestessItem extends AbstractVisionCurioItem {
    public static final String STAGES_TAG = "HighPriestessStages";
    public static final int MAX_STAGE = 4;
    private static final int WOUND_UNLOCK_STAGE = 1;

    public EidolonOfTheHighPriestessItem() {
        super(STAGES_TAG, MAX_STAGE);
    }

    public static int stage(ItemStack stack) {
        return stack.getItem() instanceof EidolonOfTheHighPriestessItem item ? item.getStage(stack) : 0;
    }

    public static boolean advance(ItemStack stack) {
        return stack.getItem() instanceof EidolonOfTheHighPriestessItem item && item.advanceStage(stack);
    }

    public static ItemStack create(int stage) {
        return ((EidolonOfTheHighPriestessItem) MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get()).createAtStage(stage);
    }

    public static boolean hasWoundYetToCome(LivingEntity entity) {
        return equippedStage(entity) >= WOUND_UNLOCK_STAGE;
    }

    public static int equippedStage(LivingEntity entity) {
        return ((EidolonOfTheHighPriestessItem) MaledictItems.EIDOLON_OF_THE_HIGH_PRIESTESS.get()).getEquippedStage(entity);
    }

    @Override
    public void addAttributeModifiers(
            Multimap<Attribute, AttributeModifier> attributes,
            SlotContext context, ItemStack stack) {
        if (!isVisionSlot(context)){
            return;
        }
        addAttributeModifier(attributes, MaledictAttributes.TRANSCEND_OMEN.get(),
                             id -> new AttributeModifier(id, "High Priestess's Transcend Omen", 0.5D,
                                                         AttributeModifier.Operation.ADDITION));
    }

    @Override
    public List<Component> getAttributesTooltip(List<Component> tooltip, ItemStack stack) {
        List<Component> lines = super.getAttributesTooltip(tooltip, stack);
        int stage = stage(stack);
        if (stage >= 1){
            lines.add(positiveEffect(CurioEffectKeys.HIGH_PRIESTESS_LIFE_MANIFESTATION));
        }
        if (stage >= WOUND_UNLOCK_STAGE){
            lines.add(positiveEffect(CurioEffectKeys.HIGH_PRIESTESS_WOUND_YET_TO_COME));
        }
        if (stage >= 3){
            lines.add(positiveEffect(CurioEffectKeys.HIGH_PRIESTESS_SOUL_DISPLACEMENT));
        }
        return lines;
    }
}
