package org.brahypno.maledict.common.enchantment;

import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictItems;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = "maledict")
public final class Blindsky {
    private Blindsky() {}

    public static boolean active(EnchantmentMenu menu) {
        return menu.getSlot(1).getItem().is(MaledictItems.BLINDSKY.get());
    }

    // Apotheosis stores fuel in the block entity, outside the container that refreshes clues.
    @SubscribeEvent
    public static void watchExternalFuel(PlayerContainerEvent.Open event) {
        if (!(event.getContainer() instanceof EnchantmentMenu menu) || event.getEntity().level().isClientSide()
                || menu.getSlot(0).container == menu.getSlot(1).container) return;
        menu.addSlotListener(new ContainerListener() {
            private boolean blind = active(menu);

            @Override
            public void slotChanged(AbstractContainerMenu container, int index, ItemStack stack) {
                if (index == 1 && blind != active(menu)) {
                    blind = active(menu);
                    menu.slotsChanged(menu.getSlot(0).container);
                }
            }

            @Override
            public void dataChanged(AbstractContainerMenu container, int index, int value) {}
        });
    }

    public static List<EnchantmentInstance> roll(EnchantmentMenu menu, ItemStack stack, int slot, int count,
                                                  Set<Enchantment> excluded, boolean committing) {
        if (!stack.isEnchantable() || stack.isEnchanted() || stack.is(Items.ENCHANTED_BOOK)) return List.of();
        boolean compatible = MaledictConfig.BLINDSKY_COMPATIBLE_ONLY.get();
        List<Enchantment> pool = new ArrayList<>();
        for (Enchantment enchantment : ForgeRegistries.ENCHANTMENTS) {
            if (!enchantment.isDiscoverable() || excluded.contains(enchantment)
                    || enchantment.getMaxLevel() < enchantment.getMinLevel()) continue;
            if (stack.is(Items.BOOK) ? !enchantment.isAllowedOnBooks()
                    : compatible && !enchantment.canEnchant(stack)) continue;
            pool.add(enchantment);
        }
        if (pool.isEmpty()) return List.of();
        List<EnchantmentInstance> result = new ArrayList<>();
        if (!committing) {
            // Both screens require a registered clue to enable the button. Apotheosis removes it.
            result.add(new EnchantmentInstance(Enchantments.UNBREAKING, 1));
            return result;
        }
        long seed = 31L * menu.getEnchantmentSeed() + ForgeRegistries.ITEMS.getKey(stack.getItem()).hashCode();
        RandomSource random = RandomSource.create(31L * seed + slot);
        for (int i = 0; i < Math.max(1, count) && !pool.isEmpty(); i++) {
            Enchantment next = pool.remove(random.nextInt(pool.size()));
            result.add(new EnchantmentInstance(next, random.nextIntBetweenInclusive(next.getMinLevel(), next.getMaxLevel())));
        }
        return result;
    }
}
