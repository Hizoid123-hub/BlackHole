package net.hizoid123.blackhole.client.audio;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public final class AmbientHumSound extends AbstractSoundInstance implements TickableSoundInstance {
    private static final float FADE_PER_TICK = 0.055f;

    private float targetVolume;
    private boolean stopped;

    public AmbientHumSound(ResourceLocation id) {
        super(id, SoundSource.AMBIENT, RandomSource.create());
        this.looping = true;
        this.relative = true;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.volume = 0f;
        this.pitch = 1f;
    }

    public void setTargetVolume(float target) {
        this.targetVolume = Math.max(0f, target);
    }

    public float targetVolume() {
        return targetVolume;
    }

    @Override
    public boolean isStopped() {
        return stopped;
    }

    @Override
    public void tick() {
        float diff = targetVolume - volume;
        if (Math.abs(diff) <= FADE_PER_TICK) {
            volume = targetVolume;
        } else {
            volume += Math.signum(diff) * FADE_PER_TICK;
        }
        if (volume < 0f) {
            volume = 0f;
        }
        if (targetVolume <= 0f && volume <= 0.0001f) {
            volume = 0f;
            stopped = true;
        }
    }
}
