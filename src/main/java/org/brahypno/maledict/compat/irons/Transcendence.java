package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.attribute.MagicRangedAttribute;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.maledict.Maledict;

public final class Transcendence {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "transcendence");

    public static void register(IEventBus bus) {
        var attributes = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, Maledict.MODID);
        var power = attributes.register("transcendence_spell_power", () ->
                new MagicRangedAttribute("attribute.name.maledict.transcendence_spell_power", 1, 0, 100).setSyncable(true));
        var resist = attributes.register("transcendence_magic_resist", () ->
                new MagicRangedAttribute("attribute.name.maledict.transcendence_magic_resist", 1, 0, 100).setSyncable(true));
        attributes.register(bus);
        bus.addListener((EntityAttributeModificationEvent event) -> event.getTypes().forEach(type -> {
            event.add(type, power.get());
            event.add(type, resist.get());
        }));

        var schools = DeferredRegister.create(SchoolRegistry.SCHOOL_REGISTRY_KEY, Maledict.MODID);
        schools.register(ID.getPath(), () -> new SchoolType(ID,
                TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "ingots/lumenfall_bismuth")),
                Component.translatable("school.maledict.transcendence").withStyle(s -> s.withColor(0xD4EEFF)),
                power, resist, () -> SoundEvents.AMETHYST_BLOCK_CHIME, DamageTypes.MAGIC));
        schools.register(bus);
        var spells = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, Maledict.MODID);
        spells.register("disjunction", DisjunctionSpell::new);
        spells.register(bus);
    }

    private Transcendence() {}
}
