package net.hizoid123.blackhole.client.audio;

import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AmbientHum {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final Identifier HUM_ID = Identifier.fromNamespaceAndPath("blackhole", "ambient");
    private static final float BASE_VOLUME = 0.6f;
    private static AmbientHumSound hum = null;

    private AmbientHum() {}

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null) {
            return;
        }
        if (hum != null && hum.isStopped()) {
            hum = null;
        }
        boolean musicMenu = ModSettings.ambientSound() && ModSettings.ambientVolume() > 0.001f
                && mc.level == null && mc.gui.screen() != null;
        float target = musicMenu ? BASE_VOLUME * ModSettings.ambientVolume() : 0f;

        if (target > 0f) {
            if (hum == null) {
                hum = new AmbientHumSound(HUM_ID);
                hum.setTargetVolume(target);
                mc.getSoundManager().play(hum);
                if (ModSettings.logWidgets()) {
                    LOG.info("[blackhole] ambient hum started");
                }
            } else {
                if (hum.targetVolume() <= 0f && ModSettings.logWidgets()) {
                    LOG.info("[blackhole] ambient hum fading in");
                }
                hum.setTargetVolume(target);
            }
        } else if (hum != null && hum.targetVolume() > 0f) {
            hum.setTargetVolume(0f);
            if (ModSettings.logWidgets()) {
                LOG.info("[blackhole] ambient hum fading out");
            }
        }
    }

    public static void inhale() {
        if (!ModSettings.ambientSound()) {
            return;
        }
        float volume = ModSettings.ambientVolume();
        if (volume <= 0.001f) {
            return;
        }
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Holder.direct(SoundEvents.RESPAWN_ANCHOR_CHARGE), 0.5f, 0.6f * volume));
    }
}
