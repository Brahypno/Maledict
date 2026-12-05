package org.brahypno.maledict.common.item.weapon.incursus;

import com.mojang.logging.LogUtils;
import com.sammy.malum.common.block.storage.jar.SpiritJarBlockEntity;
import com.sammy.malum.common.item.curiosities.SpiritPouchItem;
import com.sammy.malum.common.item.spirit.SpiritJarItem;
import com.sammy.malum.common.item.spirit.SpiritShardItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SoundRegistry;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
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

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class IncursusSpiritInfusion {
    private static final Logger LOGGER = LogUtils.getLogger();
    // A compressed slot may expose millions of items but release only one ordinary stack per call.
    private static final int MAX_EXTRACTIONS = 16_384;

    private IncursusSpiritInfusion() {}

    @Nullable
    private static String statKey(ItemStack stack) {
        if (!stack.isEmpty() && stack.getItem() instanceof SpiritShardItem shard) {
            return IncursusBladeItem.getSpiritStatKey(shard.type.identifier);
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
        // The pouch's cached capability can predate changes made through its own menu.
        if (stack.getItem() instanceof SpiritPouchItem) {
            return new InvWrapper(SpiritPouchItem.getInventory(stack));
        }
        return stack.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
    }

    /** Checks whether a secondary click should take precedence over the normal menu action. */
    public static boolean canInfuse(ItemStack source, boolean carryingBlade) {
        if (isSpirit(source)) {
            return true;
        }
        if (source.getItem() instanceof SpiritJarItem) {
            return carryingBlade && jarSpirit(source) != null;
        }
        try {
            IItemHandler handler = contents(source.getItem() instanceof SpiritPouchItem ? source.copy() : source);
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
        return source.getItem() instanceof SpiritPouchItem
                && infuseContainer(player, blade, source, target, carryingBlade, curves);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onSpiritJarClick(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack blade = event.getItemStack();
        if (event.getHand() != InteractionHand.MAIN_HAND || player.isSpectator()
                || !(blade.getItem() instanceof IncursusBladeItem) || blade.getCount() != 1
                || event.getUseBlock() == Event.Result.DENY || event.getUseItem() == Event.Result.DENY
                || !event.getLevel().mayInteract(player, event.getPos())
                || !(event.getLevel().getBlockEntity(event.getPos()) instanceof SpiritJarBlockEntity jar)
                || jar.type == null || jar.count <= 0 || IncursusBladeItem.getSpiritStatKey(jar.type.identifier) == null) {
            return;
        }
        if (event.getLevel().isClientSide()
                || player instanceof ServerPlayer serverPlayer && infusePlacedJar(serverPlayer, blade, jar)) {
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
            event.setCanceled(true);
        }
    }

    private static boolean infusePlacedJar(ServerPlayer player, ItemStack blade, SpiritJarBlockEntity jar) {
        IItemHandler contents = jar.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
        if (contents == null) {
            return false;
        }
        // Malum exposes the stored spirit through slot 0. Its handler accepts a bulk extraction.
        MalumSpiritType type = jar.type;
        JarInfusion infusion = prepareJarInfusion(blade, type, jar.count, IncursusBladeItem::configuredUpgradeCurve);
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
        MalumSpiritType type = jarSpirit(jar);
        if (type == null) {
            return false;
        }
        // Malum copies these two fields to the item when the block is broken.
        ItemStack updatedJar = jar.copy();
        CompoundTag tag = updatedJar.getOrCreateTag();
        int count = tag.getInt("count");
        JarInfusion infusion = prepareJarInfusion(blade, type, count, curves);
        if (infusion == null) {
            return false;
        }
        int remaining = count - infusion.amount();
        tag.putInt("count", remaining);
        if (remaining == 0) {
            tag.remove("spirit");
        }
        target.set(updatedJar);
        infusion.finish(player, blade);
        return true;
    }

    @Nullable
    private static MalumSpiritType jarSpirit(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (stack.getCount() != 1 || !stack.is(MaledictTags.INCURSUS_SPIRIT_CONTAINERS)
                || tag == null || tag.getInt("count") <= 0) {
            return null;
        }
        String id = tag.getString("spirit");
        return IncursusBladeItem.getSpiritStatKey(id) == null ? null : SpiritTypeRegistry.SPIRITS.get(id);
    }

    @Nullable
    private static JarInfusion prepareJarInfusion(ItemStack blade, MalumSpiritType type, int count,
                                                  Function<String, IncursusUpgradeCurve> curves) {
        String key = IncursusBladeItem.getSpiritStatKey(type.identifier);
        IncursusUpgradeCurve curve = curves.apply(key);
        int amount = (int) IncursusBladeItem.acceptedUpgradeAmount(blade, key, count, curve);
        if (amount == 0) {
            return null;
        }
        ItemStack upgraded = blade.copy();
        int levels = IncursusBladeItem.addUpgradeProgress(upgraded, key, amount, curve);
        return new JarInfusion(upgraded, amount, levels, type.spiritShard.get());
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
        blade.setTag(upgraded.getTag());
        feedback(player, accepted, levels, spirit);
        return true;
    }

    private static boolean infuseContainer(Player player, ItemStack blade, ItemStack source, Slot target,
                                           boolean carryingBlade, Function<String, IncursusUpgradeCurve> curves) {
        boolean nativePouch = source.getItem() instanceof SpiritPouchItem;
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
            if (nativePouch) {
                if (carryingBlade) {
                    target.set(storage);
                } else {
                    player.containerMenu.setCarried(storage);
                }
            }
            blade.setTag(upgraded.getTag());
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
                if (actual.getCount() > request || !ItemStack.isSameItemSameTags(simulated, actual)) {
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
        player.playNotifySound(SoundRegistry.RITUAL_ABSORBS_SPIRIT.get(), SoundSource.PLAYERS, 0.8f, 1.0f);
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
            blade.setTag(upgraded.getTag());
            player.getInventory().setChanged();
            feedback(player, amount, levels, spirit);
        }
    }
}
