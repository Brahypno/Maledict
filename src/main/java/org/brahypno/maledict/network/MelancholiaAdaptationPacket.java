package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.brahypno.maledict.client.item.curio.melancholia.MelancholiaAdaptationEffects;

import java.util.function.Supplier;

public record MelancholiaAdaptationPacket(int wearerId, Vec3 normal, float multiplier) {
    static MelancholiaAdaptationPacket of(ServerPlayer wearer, DamageSource source, float multiplier) {
        return new MelancholiaAdaptationPacket(wearer.getId(), impactNormal(wearer, source), multiplier);
    }

    private static Vec3 impactNormal(ServerPlayer wearer, DamageSource source) {
        Entity direct = source.getDirectEntity();
        // 弹射物命中时可能已进入碰撞箱，速度仍能给出入射方向。
        if (direct instanceof Projectile projectile){
            Vec3 incoming = projectile.getDeltaMovement().normalize();
            if (incoming.lengthSqr() > 0.0){
                return incoming.reverse();
            }
        }
        Vec3 origin = source.sourcePositionRaw();
        if (origin == null && direct != null && direct != wearer){
            origin = new Vec3(direct.getX(), direct.getY(0.68), direct.getZ());
        }
        Vec3 center = new Vec3(wearer.getX(), wearer.getY(0.68), wearer.getZ());
        return origin == null ? Vec3.ZERO : origin.subtract(center).normalize();
    }

    static void encode(MelancholiaAdaptationPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.wearerId);
        buffer.writeVector3f(packet.normal.toVector3f());
        buffer.writeFloat(packet.multiplier);
    }

    static MelancholiaAdaptationPacket decode(FriendlyByteBuf buffer) {
        return new MelancholiaAdaptationPacket(buffer.readVarInt(), new Vec3(buffer.readVector3f()), buffer.readFloat());
    }

    static void handle(MelancholiaAdaptationPacket packet, Supplier<NetworkEvent.Context> supplier) {
        var context = supplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MelancholiaAdaptationEffects.show(packet)));
        context.setPacketHandled(true);
    }
}
