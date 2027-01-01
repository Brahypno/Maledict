package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.Maledict;

import java.util.List;

@SuppressWarnings("removal") // Iron 3.4 scans this annotation for spell configuration.
@AutoSpellConfig
public final class DenialSpell extends AbstractSpell {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "denial_of_creation");
    private final DefaultConfig config = new DefaultConfig().setSchoolResource(Transcendence.ID)
            .setMinRarity(SpellRarity.LEGENDARY).setMaxLevel(3).setCooldownSeconds(150).setAllowCrafting(true).build();

    public DenialSpell() {
        castTime = 40;
        baseManaCost = 250;
        manaCostPerLevel = 50;
    }

    @Override public ResourceLocation getSpellResource() { return ID; }
    @Override public DefaultConfig getDefaultConfig() { return config; }
    @Override public CastType getCastType() { return CastType.LONG; }

    @Override
    public void onServerPreCast(Level world, int level, LivingEntity caster, MagicData data) {
        super.onServerPreCast(world, level, caster, data);
        if (caster instanceof ServerPlayer p) {
            CrownPackets.domain(p, p.position(), 0, data.getCastDuration());
            p.playSound(SoundEvents.BEACON_ACTIVATE, 1, .57f);
        }
    }

    @Override
    public void onServerCastComplete(Level world, int level, LivingEntity caster, MagicData data, boolean cancelled) {
        if (cancelled && caster instanceof ServerPlayer p) CrownPackets.domain(p, p.position(), 0, 0);
        super.onServerCastComplete(world, level, caster, data, cancelled);
    }

    @Override
    public void onCast(Level world, int level, LivingEntity caster, CastSource source, MagicData data) {
        if (caster instanceof ServerPlayer p) Denial.open(p, 6 + 2 * level, 20 * (4 + level));
        super.onCast(world, level, caster, source, data);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        return List.of(Component.translatable("spell.maledict.denial_of_creation.stats", 6 + 2 * level, 4 + level),
                Component.translatable("spell.maledict.denial_of_creation.defense"));
    }
}
