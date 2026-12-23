package org.brahypno.maledict.compat.irons;

import com.sammy.malum.registry.common.MalumAttachmentTypes;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.effect.AbandonBody;

import java.util.List;

public final class AbandonBodySpell extends AbstractSpell {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "abandon_body");
    private static final int WARD_COST = 2;
    private final DefaultConfig config = new DefaultConfig().setSchoolResource(Transcendence.ID)
            .setMinRarity(SpellRarity.RARE).setMaxLevel(3).setCooldownSeconds(24).setAllowCrafting(true).build();

    public AbandonBodySpell() {
        castTime = 0;
        baseManaCost = 30;
        manaCostPerLevel = 0;
    }

    @Override
    public ResourceLocation getSpellResource() {return ID;}

    @Override
    public DefaultConfig getDefaultConfig() {return config;}

    @Override
    public CastType getCastType() {return CastType.INSTANT;}

    private static int seconds(int level) {
        return 3 + 2 * (level - 1);
    }

    @Override
    public boolean checkPreCastConditions(Level world, int level, LivingEntity caster, MagicData data) {
        if (!(caster instanceof ServerPlayer player) || player.isSpectator()) return false;
        if (player.getData(MalumAttachmentTypes.SOUL_WARD).getSoulWard() < WARD_COST) {
            player.displayClientMessage(Component.translatable("spell.maledict.abandon_body.ward", WARD_COST), true);
            return false;
        }
        return super.checkPreCastConditions(world, level, caster, data);
    }

    @Override
    public void onCast(Level world, int level, LivingEntity caster, CastSource source, MagicData data) {
        if (!(caster instanceof ServerPlayer player)) return;
        var ward = player.getData(MalumAttachmentTypes.SOUL_WARD);
        if (ward.getSoulWard() < WARD_COST || !AbandonBody.begin(player, seconds(level) * 20)) return;
        ward.reduceSoulWard(WARD_COST);
        // A full ward can have zero recharge time left, which would refund a point immediately.
        if (ward.getSoulWardCooldown() <= 0) ward.addCooldown(player, 1.0F);
        player.syncData(MalumAttachmentTypes.SOUL_WARD);
        super.onCast(world, level, caster, source, data);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        return List.of(Component.translatable("spell.maledict.abandon_body.stats", WARD_COST, seconds(level)));
    }
}
