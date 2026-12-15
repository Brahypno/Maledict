package org.brahypno.maledict.common.item.weapon.incursus;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.brahypno.changelib.DamageHelper.DamageRequestEvent;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.equipment.lightward.LightwardSet;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.registry.MaledictAttributes;
import team.lodestar.lodestone.helpers.EntityHelper;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IncursusBladeEffects {
    @SubscribeEvent
    public static void applyWickedCriticalDamage(CriticalHitEvent event) {
        ItemStack weapon = event.getEntity().getMainHandItem();
        if (!(weapon.getItem() instanceof IncursusBladeItem) || LightwardSet.isBroken(weapon)){
            return;
        }
        float bonus = (float) IncursusBladeItem.getStat(weapon, IncursusBladeItem.WICKED_CRITICAL_DAMAGE) / 100.0f;
        event.setDamageModifier(event.getDamageModifier() + bonus);
    }

    /**
     * 冻结属性请求的基准档由刀自己的精魂档决定；无忧符文在 LOW 上再抬一级。
     *
     * <p>只认主手是神侵恶刃的攻击者。飞镰/幻影返程在结算前会临时把刀放回主手，
     * 所以这里也能读到正确的成长值；无常 Boss 的主手是空的，保持 ChangeLib 默认的 D0。
     */
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void applyFreezeAttributePolicy(DamageRequestEvent event) {
        if (event.attribute() != MaledictAttributes.POWDER_SNOW_DAMAGE.get()){
            return;
        }
        ItemStack weapon = event.attacker().getMainHandItem();
        if (!(weapon.getItem() instanceof IncursusBladeItem) || LightwardSet.isBroken(weapon)){
            return;
        }
        IncursusBladeItem.DamageTier tier = IncursusBladeItem.damageTier(weapon);
        event.setPriority(tier.probeStage());
        event.setStrength(tier.probeStrength());
    }

    @SubscribeEvent
    public static void applyInfernalLooting(LootingLevelEvent event) {
        if (event.getDamageSource() == null
            || !(event.getDamageSource().getEntity() instanceof LivingEntity attacker)){
            return;
        }
        ItemStack weapon = attacker.getMainHandItem();
        if (!(weapon.getItem() instanceof IncursusBladeItem) || LightwardSet.isBroken(weapon)){
            return;
        }
        int bonus = infernalLootingBonus(IncursusBladeItem.getStat(weapon, IncursusBladeItem.INFERNAL_POWER));
        event.setLootingLevel((int) Math.min(Integer.MAX_VALUE, (long) event.getLootingLevel() + bonus));
    }

    public static int infernalLootingBonus(double level) {
        if (level <= 20.0) {
            return Math.max(0, (int) level);
        }
        return (int) (16.0 + 2.0 * Math.sqrt(level - 16.0));
    }

    public static void applyAerialEffect(ServerPlayer player, ItemStack weapon) {
        double progress = Math.max(0.0, IncursusBladeItem.getStat(
                weapon, IncursusBladeItem.AERIAL_PROGRESS));
        EffectScaling scaling = getEffectScaling(player, progress);
        if (scaling == null){
            return;
        }

        removeRandomNegativeEffects(player, scaling.effectCount);
        grantRandomPositiveEffects(
                player, scaling.effectCount, scaling.durationSteps * 200, scaling.amplifier);
    }

    public static void applySacredEffect(ServerPlayer player, LivingEntity target, ItemStack weapon) {
        double progress = Math.max(0.0, IncursusBladeItem.getStat(
                weapon, IncursusBladeItem.SACRED_POWER));
        EffectScaling scaling = getEffectScaling(player, progress);
        if (scaling == null){
            return;
        }

        int duration = scaling.durationSteps * 200;
        shortenRandomEffects(player, target, MobEffectCategory.BENEFICIAL, scaling.effectCount, duration);
        List<MobEffectInstance> harmfulEffects = getActiveEffects(target, MobEffectCategory.HARMFUL);
        if (harmfulEffects.isEmpty()){
            grantRandomNegativeEffects(
                    player, target, scaling.effectCount, duration, scaling.amplifier);
        }else {
            changeRandomEffectDurations(
                    player, target, harmfulEffects, scaling.effectCount, duration, false);
        }
    }

    private static EffectScaling getEffectScaling(ServerPlayer player, double progress) {
        int guaranteed = (int) Math.floor(progress / 100.0);
        double remainder = progress % 100.0;
        if (guaranteed == 0){
            return roll(player, remainder) ? new EffectScaling(1, 1, 0) : null;
        }
        return new EffectScaling(
                guaranteed + (roll(player, remainder) ? 1 : 0),
                guaranteed + (roll(player, remainder) ? 1 : 0),
                guaranteed - 1 + (roll(player, remainder) ? 1 : 0));
    }

    private static boolean roll(ServerPlayer player, double percent) {
        return percent > 0.0 && player.getRandom().nextDouble() * 100.0 < percent;
    }

    private static void removeRandomNegativeEffects(ServerPlayer player, int count) {
        List<MobEffect> negativeEffects = player.getActiveEffects().stream()
                                                .map(MobEffectInstance::getEffect)
                                                .filter(effect -> effect.getCategory() == MobEffectCategory.HARMFUL)
                                                .distinct()
                                                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        for (int i = 0; i < count && !negativeEffects.isEmpty(); i++) {
            MobEffect effect = negativeEffects.remove(player.getRandom().nextInt(negativeEffects.size()));
            player.removeEffect(effect);
        }
    }

    private static void grantRandomPositiveEffects(
            ServerPlayer player,
            int count,
            int duration,
            int amplifier) {
        List<MobEffect> candidates = new ArrayList<>(getPositiveEffectPool());
        for (int i = 0; i < count && !candidates.isEmpty(); i++) {
            MobEffect effect = candidates.remove(player.getRandom().nextInt(candidates.size()));
            player.addEffect(new MobEffectInstance(effect, duration, amplifier));
        }
    }

    private static void shortenRandomEffects(
            ServerPlayer player,
            LivingEntity target,
            MobEffectCategory category,
            int count,
            int duration) {
        changeRandomEffectDurations(
                player, target, getActiveEffects(target, category).stream().filter(effect -> !effect.isInfiniteDuration())
                                                                  .collect(Collectors.toCollection(ArrayList::new)), count, duration, true);
    }

    private static void changeRandomEffectDurations(
            ServerPlayer player,
            LivingEntity target,
            List<MobEffectInstance> effects,
            int count,
            int duration,
            boolean shorten) {
        for (int i = 0; i < count && !effects.isEmpty(); i++) {
            MobEffectInstance effect = effects.remove(player.getRandom().nextInt(effects.size()));
            if (shorten){
                EntityHelper.shortenEffect(effect, target, duration);
            }else {
                EntityHelper.extendEffect(effect, target, duration);
            }
        }
    }

    private static List<MobEffectInstance> getActiveEffects(
            LivingEntity target,
            MobEffectCategory category) {
        return target.getActiveEffects().stream()
                     .filter(effect -> effect.getEffect().getCategory() == category)
                     .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    private static void grantRandomNegativeEffects(
            ServerPlayer player,
            LivingEntity target,
            int count,
            int duration,
            int amplifier) {
        List<MobEffect> candidates = new ArrayList<>();
        ForgeRegistries.POTIONS.getValues().forEach(potion -> potion.getEffects().stream()
                                                                    .map(MobEffectInstance::getEffect)
                                                                    .filter(effect -> effect.getCategory() == MobEffectCategory.HARMFUL)
                                                                    .filter(effect -> !candidates.contains(effect))
                                                                    .forEach(candidates::add));
        for (int i = 0; i < count && !candidates.isEmpty(); i++) {
            MobEffect effect = candidates.remove(player.getRandom().nextInt(candidates.size()));
            target.addEffect(new MobEffectInstance(effect, duration, amplifier), player);
        }
    }

    private static Set<MobEffect> getPositiveEffectPool() {
        Set<MobEffect> effects = new LinkedHashSet<>();
        if (MaledictConfig.AERIAL_POTION_EFFECTS_ONLY.get()){
            ForgeRegistries.POTIONS.getValues().forEach(potion -> potion.getEffects().stream()
                                                                        .map(MobEffectInstance::getEffect)
                                                                        .filter(effect -> effect.getCategory() == MobEffectCategory.BENEFICIAL)
                                                                        .forEach(effects::add));
        }else {
            ForgeRegistries.MOB_EFFECTS.getValues().stream()
                                       .filter(effect -> effect.getCategory() == MobEffectCategory.BENEFICIAL)
                                       .forEach(effects::add);
        }
        return effects;
    }

    private record EffectScaling(int effectCount, int durationSteps, int amplifier) {
    }

    private IncursusBladeEffects() {
    }
}
