package org.brahypno.maledict.client.item;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.client.item.curio.starwater.StarwaterRoundClient;
import org.brahypno.maledict.common.item.curio.midheaven.LunarMidheavenItem;
import org.brahypno.maledict.common.item.curio.enlightenment.AgeOfEnlightenmentItem;
import org.brahypno.maledict.common.item.curio.hangman.HangmanFoolItem;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterReflectionItem;
import org.brahypno.maledict.common.item.weapon.cankerbringer.CankerbringerItem;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeBlink;
import org.brahypno.maledict.common.item.weapon.incursus.IncursusBladeItem;
import org.brahypno.maledict.common.item.weapon.remembrance.RemembranceBowItem;
import org.brahypno.maledict.common.ritual.invocation.InvocationDefinition;
import org.brahypno.maledict.common.ritual.invocation.InvocationSigilItem;
import org.brahypno.maledict.registry.MaledictItems;
import org.brahypno.maledict.registry.MaledictMobEffects;

@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class MaledictItemProperties {
    @SubscribeEvent
    public static void registerItemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            registerBowProperties(MaledictItems.REMEMBRANCE_BOW.get());
            registerBowProperties(MaledictItems.ELEGY_BOW.get());
            registerEnlightenedProperty(MaledictItems.AGE_OF_ENLIGHTENMENT.get());
            ItemProperties.register(MaledictItems.INVOCATION_SIGIL.get(), InvocationSigilItem.SYMBOL,
                    (stack, level, entity, seed) -> {
                        var definition = InvocationDefinition.find(level != null ? level : Minecraft.getInstance().level, stack);
                        return definition == null ? 0.0F : InvocationSigilItem.symbolValue(definition.entity());
                    });
            ItemProperties.register(MaledictItems.LUNAR_MIDHEAVEN.get(), LunarMidheavenItem.MOONLIGHT,
                    (stack, level, entity, seed) -> {
                        ClientLevel world = level != null ? level : Minecraft.getInstance().level;
                        return world == null ? 0.0F : world.getMoonBrightness();
                    });
            registerBlinkProperty(MaledictItems.INCURSUS_BLADE.get());
            registerCankerbringerStateProperty(MaledictItems.CANKERBRINGER.get());
            ItemProperties.register(MaledictItems.HANGMAN_FOOL.get(), HangmanFoolItem.STAGE_PROPERTY,
                                    (stack, level, entity, seed) -> Math.min(2, HangmanFoolItem.stage(stack)) / 2.0F);
            ItemProperties.register(MaledictItems.STARWATER_REFLECTION.get(), StarwaterReflectionItem.NEXT_TRACKS_PROPERTY,
                                    (stack, level, entity, seed) -> StarwaterRoundClient.modelProperty(entity));
        });
    }

    /**
     * 佩戴者身上有启蒙之年时把谓词置 {@code 1}，模型据此切到第二张贴图。
     * 判断的是本地玩家：渲染者不是玩家时（箱子、展示框）退回本地玩家，那些地方看到的始终是原贴图。
     */
    private static void registerEnlightenedProperty(Item item) {
        ItemProperties.register(item, AgeOfEnlightenmentItem.ENLIGHTENED_PROPERTY,
                                (stack, level, entity, seed) -> {
                                    Player player = entity instanceof Player holder ? holder : Minecraft.getInstance().player;
                                    return player != null && player.hasEffect(MaledictMobEffects.AGE_OF_ENLIGHTENMENT.get())
                                           ? 1.0F : 0.0F;
                                });
    }

    /**
     * 眨眼：置 {@code 1} 的那几帧模型整份换成闭眼贴图；节奏分三档，都在 {@link IncursusBladeBlink} 里。
     */
    private static void registerBlinkProperty(Item item) {
        ItemProperties.register(item, IncursusBladeItem.BLINK_PROPERTY,
                                (stack, level, entity, seed) -> IncursusBladeBlink.blinkValue(
                                        IncursusBladeBlink.seedOf(stack), gazeOf(stack), blinkClock()));
    }

    /**
     * 这一帧这把刃和玩家的关系：悬停（鼠标停在格子上，或鼠标上正拿着它）压过快捷栏选中那一档。
     * 物品栏 GUI 渲染传进来的 {@code entity}/{@code level} 是空的，故只认 {@code Minecraft.getInstance()}；鼠标上那一份不在任何格子里，{@code getSlotUnderMouse()} 看不到。
     */
    private static IncursusBladeBlink.Gaze gazeOf(ItemStack stack) {
        Player player = Minecraft.getInstance().player;
        if (player == null){
            return IncursusBladeBlink.Gaze.IDLE;
        }
        if (Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen){
            Slot hovered = screen.getSlotUnderMouse();
            if (hovered != null && hovered.getItem() == stack){
                return IncursusBladeBlink.Gaze.HOVERED;
            }
        }
        if (player.containerMenu.getCarried() == stack){
            return IncursusBladeBlink.Gaze.HOVERED;
        }
        return player.getMainHandItem() == stack
               ? IncursusBladeBlink.Gaze.SELECTED
               : IncursusBladeBlink.Gaze.IDLE;
    }

    /**
     * 眨眼时钟：世界时间优先，没有世界就退到真实时间的 20 tick/秒；单调，故背包、快捷栏与创造列表里眨的是同一个节奏。
     */
    private static long blinkClock() {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null ? level.getGameTime() : Util.getMillis() / 50L;
    }

    /**
     * 孳疮者的三段图：谓词值就是物品 NBT 里的状态，没有 NBT 时给 {@code -1}，落到收合图。
     * 状态取值见 {@link CankerbringerItem#STATE}：0 收合、1 开锁、2 已装填。
     */
    private static void registerCankerbringerStateProperty(Item item) {
        ItemProperties.register(item, CankerbringerItem.STATE_PROPERTY,
                                (stack, level, entity, seed) -> {
                                    CompoundTag tag = stack.getTag();
                                    return tag == null ? -1.0F : tag.getInt(CankerbringerItem.STATE);
                                });
        ItemProperties.register(item, CankerbringerItem.FOX_PROPERTY,
                                (stack, level, entity, seed) -> CankerbringerItem.isFoxPounce(stack) ? 1.0F : 0.0F);
    }

    private static void registerBowProperties(Item item) {
        ItemProperties.register(item, ResourceLocation.fromNamespaceAndPath("minecraft", "pull"),
                                (stack, level, entity, seed) -> {
                                    if (entity == null || entity.getUseItem() != stack
                                        || !(stack.getItem() instanceof RemembranceBowItem bow)){
                                        return 0.0F;
                                    }
                                    int usedTicks = stack.getUseDuration() - entity.getUseItemRemainingTicks();
                                    return Mth.clamp(
                                            usedTicks * bow.getDrawSpeedMultiplier(stack) / BowItem.MAX_DRAW_DURATION,
                                            0.0F, 1.0F);
                                });
        ItemProperties.register(item, ResourceLocation.fromNamespaceAndPath("minecraft", "pulling"),
                                (stack, level, entity, seed) -> entity != null
                                                                && entity.isUsingItem()
                                                                && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    private MaledictItemProperties() {
    }
}
