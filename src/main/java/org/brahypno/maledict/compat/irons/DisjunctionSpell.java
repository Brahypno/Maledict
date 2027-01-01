package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import org.brahypno.maledict.network.MaledictNetwork;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.priestess.SoulDisplacementEvents;
import org.brahypno.maledict.common.item.curio.priestess.DisjunctionTarget;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("removal") // Iron 3.4 scans this annotation for spell configuration.
@AutoSpellConfig
public final class DisjunctionSpell extends AbstractSpell {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "disjunction");
    private final DefaultConfig config = new DefaultConfig().setSchoolResource(Transcendence.ID)
            .setMinRarity(SpellRarity.RARE).setMaxLevel(7).setCooldownSeconds(24).setAllowCrafting(true).build();

    public DisjunctionSpell() {
        castTime = 32;
        baseManaCost = 45;
        manaCostPerLevel = 5;
        baseSpellPower = 60;
        spellPowerPerLevel = 2;
    }

    @Override
    public ResourceLocation getSpellResource() {return ID;}

    @Override
    public DefaultConfig getDefaultConfig() {return config;}

    @Override
    public CastType getCastType() {return CastType.LONG;}

    private float transfer(int level, LivingEntity caster) {
        return Math.min(1, getSpellPower(level, caster) / 100);
    }

    @Override
    public boolean checkPreCastConditions(Level world, int level, LivingEntity caster, MagicData data) {
        return DisjunctionTarget.pick(caster) != null
                && super.checkPreCastConditions(world, level, caster, data);
    }

    @Override
    public void onServerPreCast(Level world, int level, LivingEntity caster, MagicData data) {
        super.onServerPreCast(world, level, caster, data);
        LivingEntity body = DisjunctionTarget.pick(caster);
        if (body != null) {
            data.setAdditionalCastData(new TargetEntityCastData(body));
            MaledictNetwork.disjunction(caster, body, data.getCastDuration());
        }
    }

    private static LivingEntity locked(LivingEntity caster, MagicData data) {
        if (!(caster.level() instanceof ServerLevel server)
                || !(data.getAdditionalCastData() instanceof TargetEntityCastData lock))
            return null;
        LivingEntity body = lock.getTarget(server);
        return DisjunctionTarget.inReach(caster, body) ? body : null;
    }

    @Override
    public void onServerCastTick(Level world, int level, LivingEntity caster, MagicData data) {
        if (!data.isCasting())
            return;
        LivingEntity body = locked(caster, data);
        if (body == null) {
            if (caster instanceof ServerPlayer player)
                Utils.serverSideCancelCast(player, false);
            else
                onServerCastComplete(world, level, caster, data, true);
        } else if (data.getCastDurationRemaining() == Math.max(1, data.getCastDuration() / 4)) {
            body.playSound(SoundEvents.GLASS_BREAK, .9F, 1.4F);
            body.playSound(SoundEvents.BELL_BLOCK, 1.2F, .52F);
        }
    }

    @Override
    public void onServerCastComplete(Level world, int level, LivingEntity caster, MagicData data, boolean cancelled) {
        MaledictNetwork.disjunction(caster, caster, 0);
        super.onServerCastComplete(world, level, caster, data, cancelled);
    }

    @Override
    public void onCast(Level world, int level, LivingEntity caster, CastSource source, MagicData data) {
        LivingEntity body = locked(caster, data);
        if (body == null && caster instanceof net.minecraft.server.level.ServerPlayer player) Banquet.failed(player);
        if (!world.isClientSide && body != null)
            SoulDisplacementEvents.disjoin(body, caster, 20 * (5 + level), transfer(level, caster),
                                           getRarity(level) == SpellRarity.LEGENDARY);
        super.onCast(world, level, caster, source, data);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable("spell.maledict.disjunction.stats", Math.round(100 * transfer(level, caster)), 5 + level));
        if (getRarity(level) == SpellRarity.LEGENDARY)
            lines.add(Component.translatable("spell.maledict.disjunction.pause"));
        return lines;
    }
}
