package org.brahypno.maledict.common.item.curio.priestess;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.config.MaledictConfig;
import org.brahypno.maledict.common.MaledictTags;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = Maledict.MODID)
public final class SoulDisplacementEvents {
    private static final Map<UUID, SoulEchoEntity> ECHOES = new HashMap<>();
    private static final Map<UUID, SoulEchoEntity> DISJUNCTIONS = new HashMap<>();
    private static final String RESTORE_AI = "maledict:restore_soul_echo_ai";

    // Before the shared delayed-vitals consumer sets the final amount to zero at LOW.
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide() || target instanceof SoulEchoEntity
            || event.getNewDamage() <= 0 || !event.getSource().is(LodestoneDamageTypeTags.IS_MAGIC)
            || !(event.getSource().getEntity() instanceof Player player)
            || player == target || !player.isAlive()
            || EidolonOfTheHighPriestessItem.equippedStage(player) < 3)
            return;

        summonOrRefresh(target, MaledictConfig.SOUL_ECHO_DISABLE_BODY_AI.get(), MaledictTags.SOUL_ECHO_FORWARDED);
    }

    public static void disjoin(LivingEntity target, LivingEntity caster, int duration, float transfer, boolean legendary) {
        if (!(target.level() instanceof ServerLevel level) || target instanceof SoulEchoEntity
            || !target.isAlive() || level.getEntity(target.getUUID()) != target)
            return;
        SoulEchoEntity echo = new SoulEchoEntity(level, target, MaledictTags.SOUL_ECHO_FORWARDED);
        echo.disjoin(caster, duration, transfer, legendary);
        if (level.addFreshEntity(echo) && !echo.isRemoved()) {
            SoulEchoEntity previous = DISJUNCTIONS.put(target.getUUID(), echo);
            if (legendary)
                pauseAi(target);
            if (previous != null) {
                previous.discard();
                if (target instanceof Mob mob)
                    releaseAi(mob);
            }
        }
    }

    static void pauseAi(LivingEntity target) {
        if (target instanceof Mob mob && !mob.isNoAi()) {
            mob.setNoAi(true);
            if (mob.isNoAi()) mob.getPersistentData().putBoolean(RESTORE_AI, true);
        }
    }

    private static boolean holdsAi(SoulEchoEntity echo) {
        return echo != null && echo.pausesAi;
    }

    private static void releaseAi(Mob mob) {
        if (!holdsAi(ECHOES.get(mob.getUUID())) && !holdsAi(DISJUNCTIONS.get(mob.getUUID())))
            restoreAi(mob);
    }

    /** Refreshes keep the original echo's AI policy and damage tag. */
    public static void summonOrRefresh(LivingEntity target, boolean disableBodyAi, TagKey<DamageType> forwardedDamage) {
        if (!(target.level() instanceof ServerLevel level) || target instanceof SoulEchoEntity
            || !target.isAlive() || level.getEntity(target.getUUID()) != target)
            return;
        SoulEchoEntity echo = ECHOES.get(target.getUUID());
        SoulEchoEntity split = DISJUNCTIONS.get(target.getUUID());
        if ((echo != null && echo.isForwarding()) || (split != null && split.isForwarding()))
            return;
        if (echo == null || echo.isRemoved() || echo.level() != level){
            if (echo != null)
                echo.discard();
            echo = new SoulEchoEntity(level, target, forwardedDamage);
            if (level.addFreshEntity(echo) && !echo.isRemoved()){
                ECHOES.put(target.getUUID(), echo);
                echo.pausesAi = disableBodyAi;
                if (disableBodyAi)
                    pauseAi(target);
            }
        }else {
            echo.refresh(target);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!event.getEntity().level().isClientSide()){
            SoulEchoEntity split = DISJUNCTIONS.get(event.getEntity().getUUID());
            if (split != null)
                split.discard();
            SoulEchoEntity echo = ECHOES.get(event.getEntity().getUUID());
            if (echo != null)
                echo.discard();
        }
    }

    static void forget(SoulEchoEntity echo) {
        if ((echo.isDisjunction() ? DISJUNCTIONS : ECHOES).remove(echo.targetUuid(), echo) && echo.level() instanceof ServerLevel level
            && level.getEntity(echo.targetUuid()) instanceof Mob mob)
            releaseAi(mob);
    }

    private static void restoreAi(Mob mob) {
        if (mob.getPersistentData().getBoolean(RESTORE_AI)){
            mob.getPersistentData().remove(RESTORE_AI);
            if (mob.isNoAi())
                mob.setNoAi(false);
        }
    }

    // NoAI survives a save, but the echo itself is never saved.
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && mob.isNoAi())
            restoreAi(mob);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide())
            return;
        if (event.getEntity() instanceof SoulEchoEntity echo)
            forget(echo);
        else if (event.getEntity() instanceof LivingEntity body){
            SoulEchoEntity split = DISJUNCTIONS.get(body.getUUID());
            if (split != null && split.level() == event.getLevel()) {
                split.discard();
                if (body instanceof Mob mob)
                    releaseAi(mob);
            }
            SoulEchoEntity echo = ECHOES.get(body.getUUID());
            if (echo != null && echo.level() == event.getLevel()){
                echo.discard();
                if (body instanceof Mob mob)
                    restoreAi(mob);
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {ECHOES.clear(); DISJUNCTIONS.clear();}

    private SoulDisplacementEvents() {}
}
