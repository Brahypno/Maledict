package org.brahypno.maledict.common.item.curio;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.network.MaledictNetwork;
import org.brahypno.maledict.registry.MaledictItems;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Comparator;
import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = Maledict.MODID)
public final class PuppetThreads {
    public static final int STRIKE = 12;
    public static final int END = 17;
    private record Cast(int start, int[] targets) {}
    private static final Map<ServerPlayer, Cast> ACTIVE = new WeakHashMap<>();

    private static boolean equipped(Player player) {
        return player.isAlive() && !player.isSpectator() && CuriosApi.getCuriosInventory(player).resolve()
                .flatMap(inv -> inv.findFirstCurio(MaledictItems.CRIMSONTHREAD_FINGERS.get())).isPresent();
    }

    @SubscribeEvent
    public static void air(PlayerInteractEvent.LeftClickEmpty event) {
        if (event.getLevel().isClientSide && equipped(event.getEntity()))
            MaledictNetwork.swingThreads();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player)
            cast(player, event.getTarget());
    }

    private static boolean valid(ServerPlayer player, Mob mob) {
        return mob.isAlive() && mob.isAttackable() && (mob instanceof Enemy || mob.getTarget() == player)
                && !mob.isAlliedTo(player) && !player.isAlliedTo(mob) && !CompanionOwner.belongsTo(mob, player)
                && player.distanceToSqr(mob) <= 256 && player.hasLineOfSight(mob);
    }

    public static void cast(ServerPlayer player, Entity primary) {
        if (ACTIVE.containsKey(player) || player.getAttackStrengthScale(0.5F) <= 0.9F || !equipped(player)) return;
        int[] ids = player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16),
                        mob -> valid(player, mob)).stream()
                .sorted(Comparator.comparingDouble(mob -> mob == primary ? -1 : player.distanceToSqr(mob)))
                .limit(5).mapToInt(Entity::getId).toArray();
        if (ids.length == 0) return;
        ACTIVE.put(player, new Cast(player.tickCount, ids));
        MaledictNetwork.threads(player, ids);
        if (primary == null) player.resetAttackStrengthTicker();
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        Cast cast = ACTIVE.get(player);
        if (cast == null) return;
        int age = player.tickCount - cast.start();
        if (age >= END || !equipped(player)) {
            ACTIVE.remove(player);
            if (age < END) MaledictNetwork.threads(player, new int[0]);
        } else if (age == STRIKE) {
            for (int id : cast.targets()) {
                if (player.level().getEntity(id) instanceof Mob mob && valid(player, mob))
                    mob.hurt(player.damageSources().playerAttack(player), 3);
            }
        }
    }

    private PuppetThreads() {}
}
