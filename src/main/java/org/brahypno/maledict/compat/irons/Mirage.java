package org.brahypno.maledict.compat.irons;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import org.brahypno.changelib.HealthHelper.LedgerHealth;
import org.brahypno.maledict.registry.MaledictEntities;

import java.util.ArrayList;
import java.util.List;

public final class Mirage extends PathfinderMob {
    public static final RegistryObject<EntityType<Mirage>> TYPE = MaledictEntities.ENTITY_TYPES.register("crown_mirage",
            () -> EntityType.Builder.of(Mirage::new, MobCategory.MISC).sized(.6f, 1.8f)
                    .noSave().noSummon().clientTrackingRange(8).build("crown_mirage"));

    static void register(IEventBus bus) {
        bus.addListener((EntityAttributeCreationEvent event) -> event.put(TYPE.get(), Mob.createMobAttributes().build()));
    }

    private final List<Mob> pursuers = new ArrayList<>();
    private ServerPlayer caster;
    private boolean prime;
    private int duration;
    private Mob first;
    private Vec3 direction;

    public Mirage(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        setNoAi(true);
        setNoGravity(true);
        setSilent(true);
        noPhysics = true;
    }

    @Override public void onAddedToWorld() {
        super.onAddedToWorld();
        if (level().isClientSide) CrownClient.MIRAGES.add(this);
    }

    @Override public void onRemovedFromWorld() {
        if (level().isClientSide) CrownClient.MIRAGES.remove(this);
        super.onRemovedFromWorld();
    }

    static Mirage distract(ServerPlayer player, List<Mob> enemies, boolean prime, int duration) {
        var image = new Mirage(TYPE.get(), player.level());
        image.caster = player;
        image.prime = prime;
        image.duration = duration;
        image.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0);
        image.setYHeadRot(player.getYRot());
        if (!player.level().addFreshEntity(image)) return null;
        for (Mob mob : enemies) {
            if (mob.getType().is(Tags.EntityTypes.BOSSES) || mob instanceof LedgerHealth.Owner
                    || mob.isMultipartEntity() || !mob.canAttack(image)) continue;
            mob.setTarget(image);
            if (mob.getTarget() == image) image.pursuers.add(mob);
            if (image.pursuers.size() == 3) break;
        }
        if (!image.pursuers.isEmpty()) return image;
        image.discard();
        return null;
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeHitByProjectile() { return false; }
    @Override public boolean hurt(DamageSource source, float amount) {
        if (first == null && source.getEntity() instanceof Mob mob && pursuers.contains(mob)) first = mob;
        return false;
    }

    void dissolve() {
        for (Mob m : pursuers) if (m.getTarget() == this) m.setTarget(null);
        discard();
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (caster == null || !caster.isAlive() || caster.level() != level() || tickCount >= duration + 40) {
            dissolve();
            return;
        }
        pursuers.removeIf(mob -> !mob.isAlive() || mob.level() != level()
                || (mob.getTarget() != this && mob.getTarget() != caster && mob.getTarget() != null)
                || mob.getLastHurtByMobTimestamp() > mob.tickCount - tickCount && mob.getLastHurtByMob() != null);
        if (tickCount >= duration) {
            if (!prime || first == null || !pursuers.contains(first)) {
                dissolve();
                return;
            }
            if (direction == null) {
                for (Mob m : pursuers) if (m != first && m.getTarget() == this) m.setTarget(null);
                pursuers.removeIf(m -> m != first);
                direction = position().subtract(caster.position()).multiply(1, 0, 1).normalize().scale(.1);
            }
            var box = getBoundingBox().move(direction);
            if (level().noCollision(this, box) && !level().noCollision(this, box.move(0, -.25, 0))
                    && !level().containsAnyLiquid(box) && level().getEntitiesOfClass(ServerPlayer.class,
                    box.inflate(2), p -> p != caster && caster.isAlliedTo(p)).isEmpty())
                setPos(position().add(direction));
        }
        for (Mob mob : pursuers) if (mob.getTarget() != this) mob.setTarget(this);
    }
}
