package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.core.registries.BuiltInRegistries;
import org.brahypno.maledict.common.item.equipment.lightward.LightwardArmorItem;
import io.redspace.ironsspellbooks.api.attribute.MagicRangedAttribute;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.item.SpellBook;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import org.brahypno.maledict.common.MaledictDamageTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.erosion.Erosion;
import org.brahypno.maledict.common.item.codex.LightfallCodexItem;
import top.theillusivec4.curios.api.SlotContext;

public final class Transcendence {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "transcendence");

    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, Maledict.MODID);
    private static final DeferredHolder<Attribute, Attribute> POWER = ATTRIBUTES.register("transcendence_spell_power", () ->
            new MagicRangedAttribute("attribute.name.maledict.transcendence_spell_power", 1, 0, 100).setSyncable(true));

    private static void addLightwardModifiers(ItemAttributeModifierEvent event) {
        if (!(event.getItemStack().getItem() instanceof LightwardArmorItem armor)) return;
        var slot = armor.getEquipmentSlot();
        var id = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "lightward/" + slot.getName());
        for (var attribute : java.util.List.of(AttributeRegistry.COOLDOWN_REDUCTION, POWER)) {
            event.addModifier(attribute, new AttributeModifier(id, 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                    EquipmentSlotGroup.bySlot(slot));
        }
    }

    public static Item createCodex() {
        return new SpellBook(5, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)) {
            @Override
            public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
                return false;
            }

            @Override
            public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                return LightfallCodexItem.open(level, player, hand);
            }
        }.withSpellbookAttributes(
                new AttributeContainer(POWER, 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
                new AttributeContainer(AttributeRegistry.MAX_MANA, 200, AttributeModifier.Operation.ADD_VALUE));
    }

    public static void register(IEventBus bus) {
        NeoForge.EVENT_BUS.addListener(Transcendence::addLightwardModifiers);
        var resist = ATTRIBUTES.register("transcendence_magic_resist", () ->
                new MagicRangedAttribute("attribute.name.maledict.transcendence_magic_resist", 1, 0, 100).setSyncable(true));
        ATTRIBUTES.register(bus);
        bus.addListener((EntityAttributeModificationEvent event) -> event.getTypes().forEach(type -> {
            event.add(type, POWER);
            event.add(type, resist);
        }));

        var schools = DeferredRegister.create(SchoolRegistry.SCHOOL_REGISTRY_KEY, Maledict.MODID);
        schools.register(ID.getPath(), () -> new SchoolType(ID,
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/lumenfall_bismuth")),
                Component.translatable("school.maledict.transcendence").withStyle(s -> s.withColor(0xD4EEFF)),
                POWER, resist, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.AMETHYST_BLOCK_CHIME), MaledictDamageTypes.TRANSCENDENCE));
        schools.register(bus);
        var spells = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, Maledict.MODID);
        spells.register("disjunction", DisjunctionSpell::new);
        spells.register("abandon_body", AbandonBodySpell::new);
        spells.register("somatic_discord", () -> new DissolutionSpell(false));
        spells.register("material_dissolution", () -> new DissolutionSpell(true));
        spells.register("command_flesh", CommandFleshSpell::new);
        spells.register("eightfold_manifestation", EightfoldSpell::new);
        spells.register("denial_of_creation", DenialSpell::new);
        spells.register(bus);
        NeoForge.EVENT_BUS.register(Denial.class);
        EightfoldSpell.register(bus);
        FleshSummon.register(bus);
        Erosion.register();
        NeoForge.EVENT_BUS.addListener(
                (io.redspace.ironsspellbooks.api.events.SpellOnCastEvent event) -> Erosion.action(event.getEntity()));
    }

    private Transcendence() {}
}
