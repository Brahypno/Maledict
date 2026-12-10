package org.brahypno.maledict.common.item.weapon.incursus;

import com.mojang.logging.LogUtils;
import com.sammy.malum.common.block.storage.jar.SpiritJarBlockEntity;
import com.sammy.malum.common.data.component.SpiritJarContentsComponent;
import com.sammy.malum.common.data.component.pouch.SoulwovenPouchContentsComponent;
import com.sammy.malum.common.item.curiosities.pouch.SoulwovenPouchItem;
import com.sammy.malum.common.item.spirit.SpiritJarItem;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.core.systems.spirit.type.SpiritArcanaType;
import com.sammy.malum.registry.common.MalumSoundEvents;
import com.sammy.malum.registry.common.item.MalumDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.MaledictTags;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

@EventBusSubscriber(modid = Maledict.MODID)
public final class IncursusSpiritInfusion {
    private static final Logger LOGGER = LogUtils.getLogger();
    // A compressed slot may expose millions of items but release only one ordinary stack per call.
    private static final int MAX_EXTRACTIONS = 16_384;

    private IncursusSpiritInfusion() {}

    @Nullable
    private static String statKey(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof SpiritShardItem shard) {
            return IncursusBladeItem.getSpiritStatKey(shard.getName());
        }
        return null;
    }

    public static boolean isSpirit(ItemStack stack) {
        return statKey(stack) != null;
    }

    @Nullable
    private static IItemHandler contents(ItemStack stack) {
        if (stack.getCount() != 1 || !stack.is(MaledictTags.INCURSUS_SPIRIT_CONTAINERS)) {
            return null;
        }
        if (stack.getItem() instanceof SoulwovenPouchItem pouch) {
            var contents = pouch.getContents(stack).getItemsCopy();
            var handler = new ItemStackHandler(contents.size());
            for (int slot = 0; slot < contents.size(); slot++) {
                handler.setStackInSlot(slot, contents.get(slot));
            }
            return handler;
        }
        return stack.getCapability(Capabilities.ItemHandler.ITEM);
    }

    /** Checks whether a secondary click should take precedence over the normal menu action. */
    public static boolean canInfuse(ItemStack source, boolean carryingBlade) {
        if (isSpirit(source)) {
            return true;
        }
        if (source.getItem() instanceof SpiritJarItem) {
            return carryingBlade && jarContents(source) != null;
        }
        try {
            IItemHandler handler = contents(source);
            if (handler != null) {
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    if (isSpirit(handler.getStackInSlot(slot)) && isSpirit(handler.extractItem(slot, 1, true))) {
                        return true;
                    }
                }
            }
        } catch (RuntimeException e) {
            LOGGER.warn("Could not inspect portable spirit storage {}", source.getItem(), e);
        }
        return false;
    }

    /** The caller checks menu identity, slot permissions and click mode before dispatching. */
    public static boolean infuse(ServerPlayer player, Slot target, boolean matching) {
        ItemStack carried = player.containerMenu.getCarried();
        ItemStack clicked = target.getItem();
        boolean carryingBlade = carried.getItem() instanceof IncursusBladeItem;
        ItemStack blade = carryingBlade ? carried : clicked;
        ItemStack source = carryingBlade ? clicked : carried;
        if (!(blade.getItem() instanceof IncursusBladeItem) || blade.getCount() != 1 || source == blade) {
            return false;
        }
        String key = statKey(source);
        if (matching) {
            if (key == null || !carryingBlade || player.containerMenu != player.inventoryMenu
                    || target.container != player.getInventory() || target.getContainerSlot() < 0
                    || target.getContainerSlot() >= Inventory.INVENTORY_SIZE) {
                return false;
            }
            List<ItemStack> stacks = player.getInventory().items.stream().limit(Inventory.INVENTORY_SIZE)
                    .filter(stack -> key.equals(statKey(stack))).toList();
            return infuseLoose(player, blade, key, stacks);
        }
        if (key != null) {
            return infuseLoose(player, blade, key, List.of(source));
        }
        if (carryingBlade && source.getItem() instanceof SpiritJarItem) {
            return infuseJarItem(player, blade, target, IncursusBladeItem::configuredUpgradeCurve);
        }
        return infuseContainer(player, blade, source, target, carryingBlade, IncursusBladeItem::configuredUpgradeCurve);
    }

    /** Creative's item picker owns its cursor locally and synchronizes slots through vanilla. */
    public static boolean infuseCreativeStorage(Player player, Slot target, Function<String, IncursusUpgradeCurve> curves) {
        if (!player.level().isClientSide() || !player.isCreative()
                || target.container != player.getInventory() || !target.isActive() || !target.mayPickup(player)) {
            return false;
        }
        ItemStack cursor = player.containerMenu.getCarried();
        ItemStack clicked = target.getItem();
        boolean carryingBlade = cursor.getItem() instanceof IncursusBladeItem;
        ItemStack blade = carryingBlade ? cursor : clicked;
        ItemStack source = carryingBlade ? clicked : cursor;
        if (!(blade.getItem() instanceof IncursusBladeItem) || blade.getCount() != 1) {
            return false;
        }
        if (carryingBlade && source.getItem() instanceof SpiritJarItem) {
            return infuseJarItem(player, blade, target, curves);
        }
        return source.getItem() instanceof SoulwovenPouchItem
                && infuseContainer(player, blade, source, target, carryingBlade, curves);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onSpiritJarClick(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack blade = event.getItemStack();
        if (event.getHand() != InteractionHand.MAIN_HAND || player.isSpectator()
                || !(blade.getItem() instanceof IncursusBladeItem) || blade.getCount() != 1
                || event.getUseBlock() == TriState.FALSE || event.getUseItem() == TriState.FALSE
                || !event.getLevel().mayInteract(player, event.getPos())
                || !(event.getLevel().getBlockEntity(event.getPos()) instanceof SpiritJarBlockEntity jar)
                || jar.contents == null || jar.contents.count() <= 0
                || IncursusBladeItem.getSpiritStatKey(jar.contents.spirit().getSpiritShard().getName()) == null) {
            return;
        }
        if (event.getLevel().isClientSide()
                || player instanceof ServerPlayer serverPlayer && infusePlacedJar(serverPlayer, blade, jar)) {
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
            event.setCanceled(true);
        }
    }

    private static boolean infusePlacedJar(ServerPlayer player, ItemStack blade, SpiritJarBlockEntity jar) {
        IItemHandler contents = jar.getInventory(null);
        if (contents == null) {
            return false;
        }
        // Malum exposes the stored spirit through slot 0. Its handler accepts a bulk extraction.
        SpiritArcanaType type = jar.contents.spirit();
        JarInfusion infusion = prepareJarInfusion(blade, type, jar.contents.count(), IncursusBladeItem::configuredUpgradeCurve);
        if (infusion == null) {
            return false;
        }
        ItemStack extracted = contents.extractItem(0, infusion.amount(), false);
        if (extracted.isEmpty()) {
            return false;
        }
        if (extracted.getCount() != infusion.amount()) {
            infusion = prepareJarInfusion(blade, type, extracted.getCount(),
                                          IncursusBladeItem::configuredUpgradeCurve);
        }
        jar.setChanged();
        infusion.finish(player, blade);
        return true;
    }

    private static boolean infuseJarItem(Player player, ItemStack blade, Slot target,
                                         Function<String, IncursusUpgradeCurve> curves) {
        ItemStack jar = target.getItem();
        SpiritJarContentsComponent contents = jarContents(jar);
        if (contents == null) {
            return false;
        }
        JarInfusion infusion = prepareJarInfusion(blade, contents.spirit(), contents.count(), curves);
        if (infusion == null) {
            return false;
        }
        ItemStack updatedJar = jar.copy();
        if (contents.count() == infusion.amount()) {
            updatedJar.remove(MalumDataComponents.SPIRIT_JAR_CONTENTS);
        } else {
            updatedJar.set(MalumDataComponents.SPIRIT_JAR_CONTENTS, contents.remove(infusion.amount()));
        }
        target.set(updatedJar);
        infusion.finish(player, blade);
        return true;
    }

    @Nullable
    private static SpiritJarContentsComponent jarContents(ItemStack stack) {
        if (stack.getCount() != 1 || !stack.is(MaledictTags.INCURSUS_SPIRIT_CONTAINERS)) return null;
        var contents = stack.get(MalumDataComponents.SPIRIT_JAR_CONTENTS);
        if (contents == null || contents.count() <= 0
                || IncursusBladeItem.getSpiritStatKey(contents.spirit().getSpiritShard().getName()) == null) return null;
        return contents;
    }

    @Nullable
    private static JarInfusion prepareJarInfusion(ItemStack blade, SpiritArcanaType type, int count,
                                                  Function<String, IncursusUpgradeCurve> curves) {
        String key = IncursusBladeItem.getSpiritStatKey(type.getSpiritShard().getName());
        IncursusUpgradeCurve curve = curves.apply(key);
        int amount = (int) IncursusBladeItem.acceptedUpgradeAmount(blade, key, count, curve);
        if (amount == 0) {
            return null;
        }
        ItemStack upgraded = blade.copy();
        int levels = IncursusBladeItem.addUpgradeProgress(upgraded, key, amount, curve);
        return new JarInfusion(upgraded, amount, levels, type.getSpiritShard());
    }

    private static boolean infuseLoose(ServerPlayer player, ItemStack blade, String key, List<ItemStack> stacks) {
        long total = stacks.stream().mapToLong(ItemStack::getCount).sum();
        long accepted = IncursusBladeItem.acceptedUpgradeAmount(blade, key, total);
        if (accepted == 0) {
            return false;
        }
        Item spirit = stacks.get(0).getItem();
        ItemStack upgraded = blade.copy();
        int levels = IncursusBladeItem.addUpgradeProgress(upgraded, key, accepted);
        long remaining = accepted;
        for (ItemStack stack : stacks) {
            int count = (int) Math.min(stack.getCount(), remaining);
            stack.shrink(count);
            remaining -= count;
            if (remaining == 0) {
                break;
            }
        }
        blade.set(DataComponents.CUSTOM_DATA, upgraded.get(DataComponents.CUSTOM_DATA));
        feedback(player, accepted, levels, spirit);
        return true;
    }

    private static boolean infuseContainer(Player player, ItemStack blade, ItemStack source, Slot target,
                                           boolean carryingBlade, Function<String, IncursusUpgradeCurve> curves) {
        boolean nativePouch = source.getItem() instanceof SoulwovenPouchItem;
        ItemStack storage = nativePouch ? source.copy() : source;
        Map<String, SpiritCount> counts = new HashMap<>();
        List<Withdrawal> withdrawals = new ArrayList<>();
        IItemHandler handler = null;
        long total = 0;
        int levels = 0;
        Item single = null;
        try {
            handler = contents(storage);
            if (handler == null) {
                return false;
            }
            extract(handler, blade, counts, withdrawals, curves);
            ItemStack upgraded = blade.copy();
            int types = 0;
            for (Map.Entry<String, SpiritCount> entry : counts.entrySet()) {
                SpiritCount spirit = entry.getValue();
                if (spirit.taken > 0) {
                    levels += IncursusBladeItem.addUpgradeProgress(upgraded, entry.getKey(), spirit.taken, spirit.curve);
                    total += spirit.taken;
                    single = ++types == 1 ? spirit.item : null;
                }
            }
            if (total == 0) {
                return false;
            }
            if (storage.getItem() instanceof SoulwovenPouchItem pouch) {
                List<ItemStack> remaining = new ArrayList<>();
                for (int slot = 0; slot < handler.getSlots(); slot++) {
                    ItemStack stack = handler.getStackInSlot(slot);
                    if (!stack.isEmpty()) remaining.add(stack.copy());
                }
                pouch.setContents(storage, new SoulwovenPouchContentsComponent(remaining));
                if (carryingBlade) {
                    target.set(storage);
                } else {
                    player.containerMenu.setCarried(storage);
                }
            }
            blade.set(DataComponents.CUSTOM_DATA, upgraded.get(DataComponents.CUSTOM_DATA));
        } catch (RuntimeException e) {
            LOGGER.warn("Could not infuse spirits from {}", source.getItem(), e);
            if (!nativePouch && handler != null) {
                returnWithdrawals(player, handler, withdrawals);
            }
            return false;
        }
        feedback(player, total, levels, single);
        return true;
    }

    private static void extract(IItemHandler handler, ItemStack blade, Map<String, SpiritCount> counts,
                                List<Withdrawal> withdrawals, Function<String, IncursusUpgradeCurve> curves) {
        for (int slot = 0; slot < handler.getSlots() && withdrawals.size() < MAX_EXTRACTIONS; slot++) {
            ItemStack visible = handler.getStackInSlot(slot);
            String key = statKey(visible);
            if (key == null) {
                continue;
            }
            SpiritCount spirit = counts.computeIfAbsent(key, k -> {
                IncursusUpgradeCurve curve = curves.apply(k);
                return new SpiritCount(visible.getItem(), curve,
                        IncursusBladeItem.acceptedUpgradeAmount(blade, k, Long.MAX_VALUE, curve));
            });
            int remaining = (int) Math.min(visible.getCount(), spirit.limit - spirit.taken);
            while (remaining > 0 && withdrawals.size() < MAX_EXTRACTIONS) {
                ItemStack simulated = handler.extractItem(slot, remaining, true);
                if (!key.equals(statKey(simulated))) {
                    break;
                }
                int request = Math.min(remaining, simulated.getCount());
                ItemStack actual = handler.extractItem(slot, request, false);
                if (actual.isEmpty()) {
                    break;
                }
                withdrawals.add(new Withdrawal(slot, actual));
                if (actual.getCount() > request || !ItemStack.isSameItemSameComponents(simulated, actual)) {
                    throw new IllegalStateException("Portable storage returned a different extraction");
                }
                remaining -= actual.getCount();
                spirit.taken += actual.getCount();
                if (actual.getCount() < request) {
                    break;
                }
            }
        }
    }

    private static void returnWithdrawals(Player player, IItemHandler handler, List<Withdrawal> withdrawals) {
        for (int i = withdrawals.size() - 1; i >= 0; i--) {
            Withdrawal withdrawal = withdrawals.get(i);
            ItemStack remainder = withdrawal.stack;
            try {
                remainder = handler.insertItem(withdrawal.slot, remainder, false);
            } catch (RuntimeException e) {
                LOGGER.warn("Could not return spirits to portable storage", e);
            }
            if (!remainder.isEmpty()) {
                player.getInventory().placeItemBackInInventory(remainder);
            }
        }
    }

    private static void feedback(Player player, long total, int levels, @Nullable Item single) {
        String number = String.format(Locale.ROOT, "%,d", total);
        Component message = single == null
                ? Component.translatable("message.maledict.incursus_blade.infused_many", number, levels)
                : Component.translatable("message.maledict.incursus_blade.infused_single", number,
                        single.getDescription(), levels);
        player.displayClientMessage(message, true);
        player.playNotifySound(MalumSoundEvents.RITUAL_ABSORBS_SPIRIT.get(), SoundSource.PLAYERS, 0.8f, 1.0f);
    }

    private static final class SpiritCount {
        final Item item;
        final IncursusUpgradeCurve curve;
        final long limit;
        long taken;

        SpiritCount(Item item, IncursusUpgradeCurve curve, long limit) {
            this.item = item;
            this.curve = curve;
            this.limit = limit;
        }
    }

    private record Withdrawal(int slot, ItemStack stack) {}

    private record JarInfusion(ItemStack upgraded, int amount, int levels, Item spirit) {
        void finish(Player player, ItemStack blade) {
            blade.set(DataComponents.CUSTOM_DATA, upgraded.get(DataComponents.CUSTOM_DATA));
            player.getInventory().setChanged();
            feedback(player, amount, levels, spirit);
        }
    }
}
