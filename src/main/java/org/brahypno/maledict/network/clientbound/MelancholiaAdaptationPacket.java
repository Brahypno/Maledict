package org.brahypno.maledict.network.clientbound;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.Maledict;

public record MelancholiaAdaptationPacket(int wearerId, Vec3 normal, float multiplier) implements CustomPacketPayload {
    public static final Type<MelancholiaAdaptationPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "melancholia_adaptation"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MelancholiaAdaptationPacket> STREAM_CODEC =
            StreamCodec.of((buffer, packet) -> {
                buffer.writeVarInt(packet.wearerId);
                buffer.writeVector3f(packet.normal.toVector3f());
                buffer.writeFloat(packet.multiplier);
            }, buffer -> new MelancholiaAdaptationPacket(
                    buffer.readVarInt(), new Vec3(buffer.readVector3f()), buffer.readFloat()));

    @Override
    public Type<MelancholiaAdaptationPacket> type() {
        return TYPE;
    }

    public static MelancholiaAdaptationPacket of(ServerPlayer wearer, DamageSource source, float multiplier) {
        return new MelancholiaAdaptationPacket(wearer.getId(), impactNormal(wearer, source), multiplier);
    }

    private static Vec3 impactNormal(ServerPlayer wearer, DamageSource source) {
        Entity direct = source.getDirectEntity();
        // A projectile may already be inside the hitbox. Its velocity still gives the incoming direction.
        if (direct instanceof Projectile projectile) {
            Vec3 incoming = projectile.getDeltaMovement().normalize();
            if (incoming.lengthSqr() > 0.0) {
                return incoming.reverse();
            }
        }
        Vec3 origin = source.sourcePositionRaw();
        if (origin == null && direct != null && direct != wearer) {
            origin = new Vec3(direct.getX(), direct.getY(0.68), direct.getZ());
        }
        Vec3 center = new Vec3(wearer.getX(), wearer.getY(0.68), wearer.getZ());
        return origin == null ? Vec3.ZERO : origin.subtract(center).normalize();
    }
}
