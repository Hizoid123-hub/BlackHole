package net.hizoid123.blackhole.client.audio;

import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public final class InterfaceSounds {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final float BASE_VOLUME = 0.35f;
    private static final Map<Identifier, SoundEvent> EVENTS = new HashMap<>();
    private static int logged = 0;

    private InterfaceSounds() {}

    public static void hover() {
        play(ModSettings.glassHoverSoundId(), ModSettings.glassHoverPitch(), ModSettings.glassHoverVolume());
    }

    public static void click() {
        play(ModSettings.glassClickSoundId(), ModSettings.glassClickPitch(), ModSettings.glassClickVolume());
    }

    private static void play(Identifier id, float pitch, float boost) {
        if (!ModSettings.glassSound() || id == null) {
            return;
        }
        float volume = BASE_VOLUME * boost;
        if (volume <= 0.001f) {
            return;
        }
        if (ModSettings.logWidgets() && logged < 30) {
            logged++;
            LOG.info("[blackhole] glass sound {} pitch {} volume {}", id, pitch, volume);
        }
        SoundEvent event = EVENTS.computeIfAbsent(id, SoundEvent::createVariableRangeEvent);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(event), pitch, volume));
    }
}