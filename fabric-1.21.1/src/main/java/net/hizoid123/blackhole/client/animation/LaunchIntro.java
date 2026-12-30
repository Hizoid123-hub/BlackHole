package net.hizoid123.blackhole.client.animation;

import net.hizoid123.blackhole.client.audio.AmbientHum;

import net.hizoid123.blackhole.client.config.ModSettings;

public final class LaunchIntro {
    private static final long HOLD_NANOS = 700_000_000L;
    private static final long HOLE_NANOS = 3_000_000_000L;
    private static final long OVERLAP_NANOS = 300_000_000L;
    private static final long BUTTON_STAGGER_NANOS = 350_000_000L;
    private static final long BUTTON_ANIM_NANOS = 1_200_000_000L;
    private static final long TITLE_ACTIVE_NANOS = 150_000_000L;

    private static long firstTitle = 0L;
    private static long lastTitle = 0L;
    private static boolean done = false;

    private LaunchIntro() {}

    public static void onTitleFrame() {
        long now = System.nanoTime();
        if (firstTitle == 0L) {
            firstTitle = now;
            if (ModSettings.launchIntro()) {
                AmbientHum.inhale();
            }
        }
        lastTitle = now;
    }

    private static boolean titleActive(long now) {
        return lastTitle != 0L && now - lastTitle < TITLE_ACTIVE_NANOS;
    }

    private static long holeNanos() {
        return ModSettings.launchIntro() ? HOLE_NANOS : 0L;
    }

    private static long buttonsStart() {
        return firstTitle + HOLD_NANOS + holeNanos() - (holeNanos() > 0L ? OVERLAP_NANOS : 0L);
    }

    private static void update(long now) {
        if (!done && firstTitle != 0L
                && now > buttonsStart() + BUTTON_STAGGER_NANOS + BUTTON_ANIM_NANOS + 300_000_000L) {
            done = true;
        }
    }


    public static float holeProgress() {
        long now = System.nanoTime();
        update(now);
        if (done || firstTitle == 0L || !ModSettings.launchIntro()) {
            return 1f;
        }
        float p = (now - (firstTitle + HOLD_NANOS)) / (float) HOLE_NANOS;
        return Math.min(Math.max(p, 0f), 1f);
    }
    public static long claim(float yFrac) {
        long now = System.nanoTime();
        update(now);
        if (done || firstTitle == 0L || !titleActive(now)) {
            return -1L;
        }
        return buttonsStart() + (long) (Math.min(Math.max(yFrac, 0f), 1f) * BUTTON_STAGGER_NANOS);
    }
}
