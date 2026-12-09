package org.brahypno.maledict.client.item.weapon.pitchblacktower;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam.End;
import org.brahypno.maledict.common.item.weapon.pitchblacktower.PitchBlackTowerStaffBeam.Trace;
import org.brahypno.maledict.registry.MaledictSounds;

final class PitchBlackTowerStaffSound {
    private Loop loop;
    private boolean playedRelease;
    private long nextImpact;

    void tick(Player caster, boolean released, boolean freshSample, Trace trace, long tick) {
        Minecraft minecraft = Minecraft.getInstance();
        Vec3 listener = minecraft.gameRenderer.getMainCamera().getPosition();
        if (released) {
            if (loop != null && !playedRelease) {
                loop.releasing = true;
                play(MaledictSounds.TOWER_RELEASE.get(), caster.getEyePosition(), 0.48F, 1.0F);
                playedRelease = true;
            }
            return;
        }
        if (caster.distanceToSqr(listener) < 30 * 30 && loop == null) {
            loop = new Loop(caster);
            minecraft.getSoundManager().play(loop);
            play(MaledictSounds.TOWER_OPEN.get(), caster.getEyePosition(), 0.55F, 1.0F);
        } else if (caster.distanceToSqr(listener) > 34 * 34) {
            stop();
        }
        if (freshSample && tick >= nextImpact && (trace.end() == End.BLOCK || !trace.contacts().isEmpty())) {
            boolean block = trace.contacts().isEmpty();
            Vec3 point = block ? trace.endpoint() : trace.contacts().get(0).point();
            if (listener.distanceToSqr(point) < 24 * 24) {
                play(MaledictSounds.TOWER_CONTACT.get(), point, 0.40F, block ? 1.08F : 0.82F);
                nextImpact = tick + 9;
            }
        }
    }

    private static void play(SoundEvent sound, Vec3 point, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(sound, SoundSource.PLAYERS,
                volume, pitch, RandomSource.create(), point.x, point.y, point.z));
    }

    void stop() {
        if (loop != null) {
            loop.finish();
            loop = null;
        }
    }

    private static final class Loop extends AbstractTickableSoundInstance {
        private final Player caster;
        private boolean releasing;

        private Loop(Player caster) {
            super(MaledictSounds.TOWER_CHANNEL.get(), SoundSource.PLAYERS, RandomSource.create());
            this.caster = caster;
            attenuation = Attenuation.LINEAR;
            looping = true;
            volume = 0.15F;
            follow();
        }

        @Override
        public void tick() {
            if (caster.isRemoved() || !caster.isAlive()) {
                stop();
                return;
            }
            follow();
            if (releasing) {
                volume *= 0.65F;
                pitch *= 0.92F;
            } else {
                volume = Math.min(0.53F, volume + 0.095F);
            }
        }

        private void follow() {
            x = caster.getX();
            y = caster.getEyeY();
            z = caster.getZ();
        }

        private void finish() {
            stop();
        }
    }
}
