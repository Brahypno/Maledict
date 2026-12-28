package org.brahypno.maledict.compat.irons;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.LazyOptional;
import org.brahypno.maledict.common.MaledictDamageTypes;
import org.brahypno.maledict.common.item.codex.LightfallCodexItem;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;
import java.util.function.Supplier;

/** The 3.4 signatures below no longer exist on the 3.15 compile classpath. */
final class LegacyIrons {
    static SchoolType school(TagKey<Item> focus, Component name, Supplier<Attribute> power, Supplier<Attribute> resist) {
        try {
            return SchoolType.class.getConstructor(ResourceLocation.class, TagKey.class, Component.class,
                    LazyOptional.class, LazyOptional.class, LazyOptional.class, ResourceKey.class)
                    .newInstance(Transcendence.ID, focus, name, LazyOptional.of(power::get), LazyOptional.of(resist::get),
                            LazyOptional.of(() -> SoundEvents.AMETHYST_BLOCK_CHIME), MaledictDamageTypes.TRANSCENDENCE);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot register the Iron 3.4 transcendence school", e);
        }
    }

    static void syncMana(ServerPlayer player, MagicData data) {
        try {
            var packet = Class.forName("io.redspace.ironsspellbooks.network.ClientboundSyncMana")
                    .getConstructor(MagicData.class).newInstance(data);
            Class.forName("io.redspace.ironsspellbooks.setup.Messages")
                    .getMethod("sendToPlayer", Object.class, ServerPlayer.class).invoke(null, packet, player);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot send the Iron 3.4 mana refund", e);
        }
    }

    // The no-arg constructor exists on both versions. 3.4 initializes slots via getMaxSpellSlots().
    static final class Codex extends SpellBook {
        private final Supplier<Attribute> power;

        Codex(Supplier<Attribute> power) {
            this.power = power;
        }

        @Override public int getMaxSpellSlots() { return 5; }
        @Override public Rarity getRarity(ItemStack stack) { return Rarity.EPIC; }
        @Override public boolean canEquipFromUse(SlotContext context, ItemStack stack) { return false; }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            return LightfallCodexItem.open(level, player, hand);
        }

        @Override
        public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID id, ItemStack stack) {
            if (!"spellbook".equals(context.identifier())) return ImmutableMultimap.of();
            return ImmutableMultimap.of(
                    power.get(), new AttributeModifier(id, "Transcendence power", .1, AttributeModifier.Operation.MULTIPLY_BASE),
                    AttributeRegistry.MAX_MANA.get(), new AttributeModifier(id, "Max mana", 200, AttributeModifier.Operation.ADDITION));
        }
    }

    private LegacyIrons() {}
}
