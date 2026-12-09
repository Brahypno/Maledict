package org.brahypno.maledict.common.item.weapon.pitchblacktower;

import com.sammy.malum.common.capability.MalumPlayerDataCapability;
import com.sammy.malum.common.item.curiosities.weapons.staff.AbstractStaffItem;
import com.sammy.malum.registry.common.item.ItemTiers.ItemTierEnum;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.starwater.StarwaterReflectionItem;
import org.brahypno.maledict.network.MaledictNetwork;
import org.brahypno.maledict.network.PitchBlackTowerStaffBeamPacket;
import org.brahypno.maledict.registry.MaledictItems;
import top.theillusivec4.curios.api.event.CurioChangeEvent;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = Maledict.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PitchBlackTowerStaffItem extends AbstractStaffItem {
    private static final int TICKS_PER_CHARGE = 80;
    private final Map<ServerPlayer, Cast> casts = new WeakHashMap<>();

    public PitchBlackTowerStaffItem() {
        super(ItemTierEnum.HEX_STAFF, 0, 5.0F, new Properties());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isUsingItem() || player.isSpectator() || player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        if (player instanceof ServerPlayer caster) {
            if (caster.getUseItem() != stack) {
                return InteractionResultHolder.fail(stack);
            }
            Cast cast = new Cast(StarwaterReflectionItem.isEquipped(caster));
            startSegment(caster, cast);
            casts.put(caster, cast);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (!(entity instanceof ServerPlayer caster)) {
            return;
        }
        Cast cast = casts.get(caster);
        if (cast == null || !caster.isAlive() || caster.isSpectator()) {
            caster.stopUsingItem();
            return;
        }
        long tick = level.getGameTime();
        if (cast.lastTick == tick) {
            return;
        }
        if (cast.ticksLeft == 0) {
            if (cast.cooldownAfterSegment) {
                caster.stopUsingItem();
                return;
            }
            startSegment(caster, cast);
        }
        cast.lastTick = tick;
        cast.ticksLeft--;

        var trace = PitchBlackTowerStaffBeam.fire(caster, cast.piercing);
        if (casts.get(caster) == cast) {
            MaledictNetwork.sendPitchBlackTowerStaffBeam(caster, new PitchBlackTowerStaffBeamPacket(caster.getId(),
                    trace, cast.piercing, caster.getUsedItemHand(), cast.segmentStart, cast.segment));
        }
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int remainingUseDuration) {
        if (entity instanceof ServerPlayer caster) {
            Cast cast = casts.remove(caster);
            if (cast != null) {
                if (cast.cooldownAfterSegment) {
                    caster.getCooldowns().addCooldown(this, getCooldownDuration(caster.level(), caster));
                }
                MaledictNetwork.sendPitchBlackTowerStaffBeam(caster, PitchBlackTowerStaffBeamPacket.stop(caster.getId()));
            }
        }
    }

    @Override
    public void hurtEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (event.getSource().getDirectEntity() == attacker) {
            super.hurtEvent(event, attacker, target, stack);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity caster, int timeLeft) {
        // The channel ends in onStopUsing, including when an interruption skips releaseUsing.
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getCooldownDuration(Level level, LivingEntity caster) {
        return TICKS_PER_CHARGE;
    }

    @Override
    public void spawnChargeParticles(Level level, LivingEntity caster, Vec3 position, ItemStack stack, float charge) {
        // This staff starts channeling immediately and renders the beam while it is active.
    }

    @Override
    public int getProjectileCount(Level level, LivingEntity caster, float charge) {
        return 0;
    }

    @Override
    public void fireProjectile(LivingEntity caster, ItemStack stack, Level level, InteractionHand hand,
                               float charge, int projectileIndex) {
        // The channel resolves its ray in onUseTick.
    }

    @SubscribeEvent
    public static void onCurioChange(CurioChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer caster)
                || !StarwaterReflectionItem.SLOT.equals(event.getIdentifier())
                || (!event.getFrom().is(MaledictItems.STARWATER_REFLECTION.get())
                    && !event.getTo().is(MaledictItems.STARWATER_REFLECTION.get()))) {
            return;
        }
        Cast cast = MaledictItems.PITCH_BLACK_TOWER.get().casts.get(caster);
        if (cast != null) {
            cast.piercing = StarwaterReflectionItem.isEquipped(caster);
        }
    }

    private static void startSegment(ServerPlayer player, Cast cast) {
        cast.ticksLeft = TICKS_PER_CHARGE;
        cast.segmentStart = player.level().getGameTime();
        if (player.getAbilities().instabuild) {
            cast.segment = PitchBlackTowerStaffBeamPacket.Segment.CREATIVE;
            return;
        }
        var charges = MalumPlayerDataCapability.getCapability(player).reserveStaffChargeHandler;
        if (charges.chargeCount > 0) {
            cast.segment = PitchBlackTowerStaffBeamPacket.Segment.RESERVE;
            charges.chargeCount--;
            MalumPlayerDataCapability.syncTrackingAndSelf(player);
        } else {
            cast.segment = PitchBlackTowerStaffBeamPacket.Segment.BASE;
            cast.cooldownAfterSegment = true;
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return Integer.MAX_VALUE;
    }

    private static final class Cast {
        private int ticksLeft;
        private long lastTick = Long.MIN_VALUE;
        private long segmentStart;
        private PitchBlackTowerStaffBeamPacket.Segment segment;
        private boolean piercing;
        private boolean cooldownAfterSegment;

        private Cast(boolean piercing) {
            this.piercing = piercing;
        }
    }
}
