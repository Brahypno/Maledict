package org.brahypno.maledict.client.item.curio;

import com.sammy.malum.registry.client.ParticleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.network.RottenBoneEscapePacket;
import team.lodestar.lodestone.registry.common.particle.LodestoneParticleRegistry;
import team.lodestar.lodestone.systems.particle.builder.WorldParticleBuilder;
import team.lodestar.lodestone.systems.particle.data.GenericParticleData;
import team.lodestar.lodestone.systems.particle.data.color.ColorParticleData;
import team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType;

import java.awt.Color;

public final class RottenBoneVortex {
    private static final Color SCARLET = new Color(255, 52, 62);
    private static final Color BLOOD = new Color(147, 4, 28);
    private static final Color SHADOW = new Color(46, 1, 17);

    public static void spawn(RottenBoneEscapePacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 travel = packet.landing().subtract(packet.origin());
        boolean moved = travel.lengthSqr() > .001;
        boolean inside = !moved && mc.getCameraEntity() != null
                && mc.getCameraEntity().getId() == packet.wearer() && mc.options.getCameraType().isFirstPerson();
        spiral(mc.level, packet.origin(), travel.normalize(), false, inside);
        if (moved) spiral(mc.level, packet.landing(), Vec3.ZERO, true, true);
    }

    private static void spiral(ClientLevel level, Vec3 center, Vec3 travel, boolean opening, boolean low) {
        double phase = Math.atan2(travel.z, travel.x);
        for (int arm = 0; arm < 3; arm++) {
            for (int i = 0; i < 32; i++) {
                double t = i / 31.0;
                double angle = phase + arm * 2 * Math.PI / 3 + (opening ? -1 : 1) * t * 4.6;
                double radius = opening ? .85 + 1.1 * t : .18 + 1.25 * t;
                double height = low ? .10 + .17 * t : .12 + 1.82 * (1 - t);
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 tangent = new Vec3(-radial.z, 0, radial.x);
                Vec3 offset = radial.scale(radius).add(0, height, 0);
                if (!opening) offset = offset.add(travel.scale((1 - t) * (1 - t) * .85));
                Vec3 motion = radial.scale(opening ? .09 : -.075 * t)
                        .add(tangent.scale(opening ? -.05 : .075))
                        .add(travel.scale(.11 * (1 - t)));
                Vec3 point = center.add(offset);
                float size = (float) (.055 + .10 * Math.sin(t * Math.PI));
                wisp().setScaleData(GenericParticleData.create(size, size * .7F, 0).build())
                        .setLifetime(10 + i % 5).setMotion(motion)
                        .spawn(level, point.x, point.y, point.z);
                if (!low && i % 3 == 0) {
                    WorldParticleBuilder.create(ParticleRegistry.STRANGE_SMOKE)
                            .setRenderType(LodestoneWorldParticleRenderType.LUMITRANSPARENT)
                            .setColorData(ColorParticleData.create(BLOOD, SHADOW).build())
                            .setTransparencyData(GenericParticleData.create(.65F, .5F, 0).build())
                            .setScaleData(GenericParticleData.create(.19F, .32F, .07F).build())
                            .setLifetime(15).setFrictionStrength(.96F)
                            .setMotion(motion.add(travel.scale(.07))).enableNoClip()
                            .spawn(level, point.x, point.y, point.z);
                }
            }
        }
    }

    private static WorldParticleBuilder wisp() {
        return WorldParticleBuilder.create(LodestoneParticleRegistry.WISP_PARTICLE)
                .setFullBrightLighting().enableNoClip()
                .setColorData(ColorParticleData.create(SCARLET, BLOOD).build())
                .setTransparencyData(GenericParticleData.create(.95F, .8F, 0).build())
                .setFrictionStrength(.95F);
    }

    private RottenBoneVortex() {}
}
