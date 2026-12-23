package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;

import java.util.List;

public final class EightfoldSpell extends AbstractSpell {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("maledict", "eightfold_manifestation");
    static final String CONFIG_KEY = "key.maledict.crown";
    private final DefaultConfig config = new DefaultConfig().setSchoolResource(Transcendence.ID)
            .setMinRarity(SpellRarity.EPIC).setMaxLevel(8).setCooldownSeconds(36).setAllowCrafting(true).build();

    static void register(IEventBus bus) {
        Mirage.register(bus);
        bus.addListener(CrownPackets::register);
        NeoForge.EVENT_BUS.register(Manifestation.class);
        if (FMLEnvironment.dist == Dist.CLIENT) CrownClient.register(bus);
    }

    public EightfoldSpell() {
        castTime = 12;
        baseManaCost = 20;
        manaCostPerLevel = 10;
        baseSpellPower = 1;
        spellPowerPerLevel = 0;
    }

    @Override public ResourceLocation getSpellResource() { return ID; }
    @Override public DefaultConfig getDefaultConfig() { return config; }
    @Override public CastType getCastType() { return CastType.LONG; }

    CrownRules.Power power(int level, LivingEntity caster) {
        return new CrownRules.Power(getSpellPower(level, caster));
    }

    @Override
    public void onCast(Level world, int level, LivingEntity caster, CastSource source, MagicData data) {
        if (caster instanceof ServerPlayer player) Manifestation.begin(player, level, power(level, player));
        super.onCast(world, level, caster, source, data);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        return List.of(Component.translatable("spell.maledict.eightfold_manifestation.stats",
                Math.min(level, 8), power(level, caster).duration() / 20f),
                Component.translatable("spell.maledict.eightfold_manifestation.configure",
                        Component.keybind(CONFIG_KEY).withStyle(net.minecraft.ChatFormatting.GOLD)));
    }
}
