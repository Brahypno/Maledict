package org.brahypno.maledict.compat.irons;

import com.google.common.collect.ImmutableMultimap;
import io.redspace.ironsspellbooks.api.attribute.MagicRangedAttribute;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.UpgradeOrbItem;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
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
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.erosion.Erosion;
import org.brahypno.maledict.common.item.codex.LightfallCodexItem;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;

public final class Transcendence {
    public static final boolean MODERN = ModList.get().getModContainerById("irons_spellbooks")
            .map(mod -> mod.getModInfo().getVersion().compareTo(new DefaultArtifactVersion("1.20.1-3.15.0")) >= 0)
            .orElse(false);
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "transcendence");

    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, Maledict.MODID);
    private static final RegistryObject<Attribute> POWER = ATTRIBUTES.register("transcendence_spell_power", () ->
            new MagicRangedAttribute("attribute.name.maledict.transcendence_spell_power", 1, 0, 100).setSyncable(true));

    public static void addLightwardModifiers(ImmutableMultimap.Builder<Attribute, AttributeModifier> modifiers, UUID slotId) {
        modifiers.put(AttributeRegistry.COOLDOWN_REDUCTION.get(), new AttributeModifier(
                slotId, "Lightward cooldown reduction", 0.10, AttributeModifier.Operation.MULTIPLY_BASE));
        modifiers.put(POWER.get(), new AttributeModifier(
                slotId, "Lightward transcendence power", 0.10, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    public static final class Upgrades {
        private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Maledict.MODID);
        private static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "transcendence_power");
        public static final RegistryObject<Item> RUNE = ITEMS.register("transcendence_rune", () -> new Item(new Item.Properties()));
        public static final RegistryObject<Item> ORB = ITEMS.register("transcendence_upgrade_orb", () ->
                new UpgradeOrbItem(new Item.Properties().rarity(Rarity.UNCOMMON),
                        ResourceKey.create(UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY, TYPE)));
    }

    public static Item createCodex() {
        if (!MODERN) return new LegacyIrons.Codex(POWER);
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
                new AttributeContainer(POWER, 0.10, AttributeModifier.Operation.MULTIPLY_BASE),
                new AttributeContainer(AttributeRegistry.MAX_MANA, 200, AttributeModifier.Operation.ADDITION));
    }

    public static void register(IEventBus bus) {
        Banquet.register(bus);
        var resist = ATTRIBUTES.register("transcendence_magic_resist", () ->
                new MagicRangedAttribute("attribute.name.maledict.transcendence_magic_resist", 1, 0, 100).setSyncable(true));
        ATTRIBUTES.register(bus);
        if (MODERN) Upgrades.ITEMS.register(bus);
        bus.addListener((EntityAttributeModificationEvent event) -> event.getTypes().forEach(type -> {
            event.add(type, POWER.get());
            event.add(type, resist.get());
        }));

        var schools = DeferredRegister.create(SchoolRegistry.SCHOOL_REGISTRY_KEY, Maledict.MODID);
        schools.register(ID.getPath(), () -> {
            var focus = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ingots/lumenfall_bismuth"));
            var name = Component.translatable("school.maledict.transcendence").withStyle(s -> s.withColor(0xD4EEFF));
            if (!MODERN) return LegacyIrons.school(focus, name, POWER, resist);
            return new SchoolType(ID, focus, name, POWER, resist,
                    () -> SoundEvents.AMETHYST_BLOCK_CHIME, MaledictDamageTypes.TRANSCENDENCE);
        });
        schools.register(bus);
        var spells = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, Maledict.MODID);
        spells.register("disjunction", DisjunctionSpell::new);
        spells.register("abandon_body", AbandonBodySpell::new);
        spells.register("somatic_discord", DissolutionSpell.SomaticDiscord::new);
        spells.register("material_dissolution", DissolutionSpell.MaterialDissolution::new);
        if (MODERN) {
            spells.register("command_flesh", CommandFleshSpell::new);
            FleshSummon.register(bus);
        }
        spells.register("eightfold_manifestation", EightfoldSpell::new);
        spells.register("denial_of_creation", DenialSpell::new);
        spells.register(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(Denial.class);
        EightfoldSpell.register(bus);
        Erosion.register();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (io.redspace.ironsspellbooks.api.events.SpellOnCastEvent event) -> Erosion.action(event.getEntity()));
    }

    private Transcendence() {}
}
