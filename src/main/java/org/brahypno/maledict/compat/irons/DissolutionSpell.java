package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import org.jetbrains.annotations.Nullable;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.erosion.Erosion;
import org.brahypno.maledict.common.erosion.ErosionState;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.ArrayList;
import java.util.List;

import static org.brahypno.maledict.network.ErosionPacket.Kind.*;

public abstract class DissolutionSpell extends AbstractSpell {
    // Iron 3.4 discovers each spell's configuration via a public no-argument constructor.
    @SuppressWarnings("removal")
    @AutoSpellConfig
    public static final class SomaticDiscord extends DissolutionSpell {
        public SomaticDiscord() { super(false); }
    }

    @SuppressWarnings("removal")
    @AutoSpellConfig
    public static final class MaterialDissolution extends DissolutionSpell {
        public MaterialDissolution() { super(true); }
    }

    private final boolean area;
    private final ResourceLocation id;
    private final DefaultConfig config;

    private DissolutionSpell(boolean area) {
        this.area = area;
        id = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, area ? "material_dissolution" : "somatic_discord");
        config = new DefaultConfig().setSchoolResource(Transcendence.ID).setMinRarity(SpellRarity.RARE)
                .setMaxLevel(7).setCooldownSeconds(area ? 28 : 14).setAllowCrafting(true).build();
        castTime = area ? 32 : 0;
        baseManaCost = area ? 80 : 40;
        manaCostPerLevel = 0;
        baseSpellPower = area ? 4 : 6;
        spellPowerPerLevel = 1;
    }

    public static void collapse(LivingEntity target, @Nullable LivingEntity owner, boolean area, float amount) {
        var spell = SpellRegistry.getSpell(area ? "maledict:material_dissolution" : "maledict:somatic_discord");
        // Iron needs an entity for registry access. The fracture originates on the target,
        // including when the caster has left the level. It is never a weapon strike.
        var source = new SpellDamageSource(target, owner, target.position(), spell) {
            @Override @Nullable public Entity getDirectEntity() {return null;}
        };
        DamageSources.applyDamage(target, amount, source);
    }

    @Override public ResourceLocation getSpellResource() {return id;}
    @Override public DefaultConfig getDefaultConfig() {return config;}
    @Override public CastType getCastType() {return area ? CastType.LONG : CastType.INSTANT;}
    @SuppressWarnings("removal") // 3.4 only accepts namespaced strings.
    private static AnimationHolder animation(String path, boolean playOnce) {
        var id = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, path);
        return Transcendence.MODERN ? new AnimationHolder(id, playOnce, false) : new AnimationHolder(id.toString(), playOnce, false);
    }

    @Override public AnimationHolder getCastStartAnimation() {
        return animation(area ? "raise_seal" : "clasp", !area);
    }
    @Override public AnimationHolder getCastFinishAnimation() {
        return area ? animation("slam_seal", true) : AnimationHolder.pass();
    }

    private record Seal(Vec3 at) implements ICastData {
        @Override public void reset() {}
    }

    private static LivingEntity target(LivingEntity caster) {
        Vec3 eye = caster.getEyePosition();
        Vec3 end = caster.pick(20, 1, false).getLocation();
        var hit = ProjectileUtil.getEntityHitResult(caster, eye, end,
                caster.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
                e -> e instanceof LivingEntity t && t.isPickable() && Erosion.valid(caster, t)
                        && caster.hasLineOfSight(t), eye.distanceToSqr(end));
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    @Override
    public boolean checkPreCastConditions(Level world, int level, LivingEntity caster, MagicData data) {
        return (area ? caster.pick(20, 1, false).getType() == HitResult.Type.BLOCK : target(caster) != null)
                && super.checkPreCastConditions(world, level, caster, data);
    }

    @Override
    public void onServerPreCast(Level world, int level, LivingEntity caster, MagicData data) {
        super.onServerPreCast(world, level, caster, data);
        if (!area) return;
        var seal = new Seal(caster.pick(20, 1, false).getLocation());
        data.setAdditionalCastData(seal);
        MaledictNetwork.erosion(caster, CHANT, seal.at, data.getCastDuration());
        caster.playSound(SoundEvents.BEACON_ACTIVATE, .8F, .6F);
    }

    @Override
    public void onServerCastComplete(Level world, int level, LivingEntity caster, MagicData data, boolean cancelled) {
        if (area && cancelled) MaledictNetwork.erosion(caster, CANCEL, caster.position(), 0);
        super.onServerCastComplete(world, level, caster, data, cancelled);
    }

    private static int seconds(int level) {return 13 + level * 2;}

    @Override
    public void onCast(Level world, int level, LivingEntity caster, CastSource source, MagicData data) {
        if (!(world instanceof ServerLevel server)) return;
        var cast = new ErosionState.Cast(caster.getUUID(), getSpellPower(level, caster), area,
                getRarity(level) == SpellRarity.LEGENDARY);
        if (area && data.getAdditionalCastData() instanceof Seal seal) {
            Vec3 at = seal.at;
            MaledictNetwork.erosion(caster, SEAL, at, 0);
            server.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_SONIC_BOOM, caster.getSoundSource(), .72F, .72F);
            for (var t : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, 10, 10, 10))) {
                if (t.distanceToSqr(at) <= 25) Erosion.mark(t, caster, cast, seconds(level) * 20);
            }
        } else if (!area) {
            var victim = target(caster);
            if (victim == null && caster instanceof ServerPlayer player) Banquet.failed(player);
            if (victim != null) {
                MaledictNetwork.erosion(caster, CLASP, victim.getBoundingBox().getCenter(), victim.getId());
                victim.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.3F, .58F);
                Erosion.mark(victim, caster, cast, seconds(level) * 20);
            }
        }
        super.onCast(world, level, caster, source, data);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        var lines = new ArrayList<MutableComponent>();
        lines.add(Component.translatable("spell.maledict.erosion.stats", seconds(level), area ? 30 : 60,
                Math.round(getSpellPower(level, caster) * 10) / 10F));
        if (getRarity(level) == SpellRarity.LEGENDARY)
            lines.add(Component.translatable("spell.maledict." + id.getPath() + ".legendary"));
        return lines;
    }
}
