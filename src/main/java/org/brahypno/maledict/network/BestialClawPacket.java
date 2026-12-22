package org.brahypno.maledict.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.item.weapon.antimony.BestialClawEffects;
import org.brahypno.maledict.common.item.weapon.antimony.GloamAntimonyWeapons;

public record BestialClawPacket(int attackerId, int targetId, Vec3 anchor, Vec3 normal, float scale,
                                Shape shape, int step, boolean breakthrough) implements CustomPacketPayload {
    public static final Type<BestialClawPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("maledict", "bestial_claw"));
    public static final StreamCodec<FriendlyByteBuf, BestialClawPacket> CODEC =
            StreamCodec.ofMember(BestialClawPacket::encode, BestialClawPacket::decode);

    @Override public Type<BestialClawPacket> type() { return TYPE; }

    public enum Shape { SWORD, AXE, KNIFE }

    public static BestialClawPacket capture(Player player, Entity part, Entity target, ItemStack weapon,
                                            int step, boolean breakthrough) {
        var box = part.getBoundingBox();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        // Left-click supplies a part but no intersection. Fall back to the near face on a center ray.
        Vec3 center = box.getCenter();
        Vec3 end = eye.add(look.scale(eye.distanceTo(center) + box.getSize() * 2 + 1));
        Vec3 hit = box.clip(eye, end).or(() -> box.clip(eye, center)).orElse(center);
        Vec3 normal = eye.subtract(hit).normalize();
        if (normal.lengthSqr() < .001) normal = look.reverse();
        Shape shape = weapon.getItem() instanceof GloamAntimonyWeapons.Sword ? Shape.SWORD
                : weapon.getItem() instanceof GloamAntimonyWeapons.Axe ? Shape.AXE : Shape.KNIFE;
        float scale = Mth.clamp((float) box.getSize(), .48F, 1.15F);
        return new BestialClawPacket(player.getId(), target.getId(), hit.add(normal.scale(.055)), normal,
                scale, shape, step, breakthrough);
    }

    static void encode(BestialClawPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.attackerId);
        buffer.writeVarInt(packet.targetId);
        buffer.writeDouble(packet.anchor.x).writeDouble(packet.anchor.y).writeDouble(packet.anchor.z);
        buffer.writeFloat((float) packet.normal.x).writeFloat((float) packet.normal.y).writeFloat((float) packet.normal.z);
        buffer.writeFloat(packet.scale);
        buffer.writeEnum(packet.shape);
        buffer.writeByte(packet.step);
        buffer.writeBoolean(packet.breakthrough);
    }

    static BestialClawPacket decode(FriendlyByteBuf buffer) {
        return new BestialClawPacket(buffer.readVarInt(), buffer.readVarInt(),
                new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()),
                new Vec3(buffer.readFloat(), buffer.readFloat(), buffer.readFloat()),
                buffer.readFloat(), buffer.readEnum(Shape.class), buffer.readUnsignedByte(), buffer.readBoolean());
    }

    static void handle(BestialClawPacket packet, IPayloadContext context) {
        BestialClawEffects.spawn(packet);
    }
}
