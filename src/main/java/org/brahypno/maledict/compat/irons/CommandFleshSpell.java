package org.brahypno.maledict.compat.irons;

import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.*;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.MaledictNetwork;

import java.util.List;

import static org.brahypno.maledict.network.ErosionPacket.Kind.*;

public final class CommandFleshSpell extends AbstractSpell {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "command_flesh");
    private static final int DURATION = 12000;
    private final DefaultConfig config = new DefaultConfig().setSchoolResource(Transcendence.ID)
            .setMinRarity(SpellRarity.UNCOMMON).setMaxLevel(6).setCooldownSeconds(150).setAllowCrafting(true).build();

    CommandFleshSpell() {
        baseSpellPower = FleshFormation.BASE_POWER;
        spellPowerPerLevel = FleshFormation.POWER_PER_LEVEL;
        baseManaCost = 50;
        manaCostPerLevel = 10;
        castTime = 30;
    }

    @Override public ResourceLocation getSpellResource() {return ID;}
    @Override public DefaultConfig getDefaultConfig() {return config;}
    @Override public CastType getCastType() {return CastType.LONG;}
    @Override public int getRecastCount(int level, LivingEntity caster) {return 2;}
    @Override public ICastDataSerializable getEmptyCastData() {return new SummonedEntitiesCastData();}

    @Override public AnimationHolder getCastStartAnimation() {
        return new AnimationHolder(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "raise_seal"), false, false);
    }

    @Override public AnimationHolder getCastFinishAnimation() {
        return new AnimationHolder(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "slam_seal"), true, false);
    }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        int count = FleshFormation.count(level);
        var growth = FleshFormation.growth(getSpellPower(level, caster));
        return List.of(Component.translatable("spell.maledict.command_flesh.stats", (count + 1) / 2, count / 2),
                Component.translatable("spell.maledict.command_flesh.growth",
                        Math.round(growth.health() * 10000) / 100F, Math.round(growth.attack() * 10000) / 100F));
    }

    @Override
    public void onServerPreCast(Level world, int level, LivingEntity caster, MagicData data) {
        super.onServerPreCast(world, level, caster, data);
        MaledictNetwork.erosion(caster, FLESH_RITUAL, caster.position(), data.getCastDuration());
        caster.playSound(SoundEvents.WARDEN_HEARTBEAT, 2, .72F);
    }

    @Override
    public void onServerCastComplete(Level world, int level, LivingEntity caster, MagicData data, boolean cancelled) {
        MaledictNetwork.erosion(caster, CANCEL, caster.position(), 0);
        super.onServerCastComplete(world, level, caster, data, cancelled);
    }

    @Override
    public void onCast(Level world, int level, LivingEntity caster, CastSource source, MagicData data) {
        if (!(world instanceof ServerLevel server)) return;
        var recasts = data.getPlayerRecasts();
        if (!recasts.hasRecastForSpell(this)) {
            var summons = new SummonedEntitiesCastData();
            int count = FleshFormation.count(level);
            var growth = FleshFormation.growth(getSpellPower(level, caster));
            int spawned = 0;
            for (int slot = 0; slot < count; slot++) {
                Monster mob = FleshFormation.ranged(slot) ? FleshSummon.RANGED.get().create(server)
                        : FleshSummon.MELEE.get().create(server);
                if (mob == null) continue;
                FleshSummon.strengthen(mob, growth);
                if (!place(server, caster, mob, slot, count)) continue;
                SummonManager.initSummon(caster, mob, DURATION, summons);
                MaledictNetwork.erosion(caster, FLESH_RISE, mob.position(), mob.getId());
                var ground = server.getBlockState(mob.getOnPos());
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), mob.getX(), mob.getY() + .1,
                        mob.getZ(), 32, .4, .15, .4, .16);
                spawned++;
            }
            if (spawned > 0) {
                recasts.addRecast(new RecastInstance(getSpellId(), level, getRecastCount(level, caster),
                        DURATION, source, summons), data);
                caster.playSound(SoundEvents.WARDEN_EMERGE, 1.3F, 1.45F);
            } else if (caster instanceof ServerPlayer player) {
                Banquet.failed(player);
            }
        } else {
            caster.playSound(SoundEvents.SOUL_ESCAPE, 1, .72F);
        }
        super.onCast(world, level, caster, source, data);
    }

    private static boolean place(ServerLevel world, LivingEntity caster, Monster mob, int slot, int count) {
        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(caster.getYRot()) + Math.PI * 2 * (slot + .5 + i % 4 * .25) / count;
            double radius = 1.5 + .185 * count + (i / 4) * 1.4;
            Vec3 probe = caster.getEyePosition().add(-Math.sin(angle) * radius, 0, Math.cos(angle) * radius);
            Vec3 at = Utils.moveToRelativeGroundLevel(world, probe, 10);
            mob.moveTo(at.x, at.y, at.z, caster.getYRot(), 0);
            var bounds = mob.getBoundingBox();
            if (!world.noCollision(mob, bounds) || world.containsAnyLiquid(bounds)
                    || !world.getEntitiesOfClass(LivingEntity.class, bounds, LivingEntity::isAlive).isEmpty()
                    || !world.getBlockCollisions(mob, bounds.move(0, -.1, 0)).iterator().hasNext()) continue;
            return world.addFreshEntity(mob);
        }
        return false;
    }

    @Override
    public void onRecastFinished(ServerPlayer player, RecastInstance instance, RecastResult result, ICastDataSerializable data) {
        if (SummonManager.recastFinishedHelper(player, instance, result, data))
            super.onRecastFinished(player, instance, result, data);
    }
}
