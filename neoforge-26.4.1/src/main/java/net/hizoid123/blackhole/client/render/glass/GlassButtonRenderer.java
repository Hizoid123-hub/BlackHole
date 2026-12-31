package net.hizoid123.blackhole.client.render.glass;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GlassButtonRenderer {
    private GlassButtonRenderer() {}

    private record Key(int x, int y, int w, int h) {}

    private static final class Smoothed {
        float value;
        long last;
    }

    private static final Map<Key, Smoothed> DISABLED = new HashMap<>();
    private static final float SMOOTH_RATE = 11f;
    private static final long RESET_NANOS = 1_000_000_000L;
    private static final long STALE_NANOS = 2_000_000_000L;
    private static long lastCleanup;

    private static float clamp01(float v) {
        return Math.min(Math.max(v, 0f), 1f);
    }

    private static float smoothedDisabled(int x, int y, int width, int height, boolean active, long now) {
        Key key = new Key(x, y, width, height);
        float target = active ? 0f : 1f;
        Smoothed s = DISABLED.get(key);
        if (s == null) {
            s = new Smoothed();
            s.value = target;
            s.last = now;
            DISABLED.put(key, s);
        } else {
            long elapsed = now - s.last;
            if (elapsed < 0 || elapsed > RESET_NANOS) {
                s.value = target;
            } else {
                float dt = Math.min(elapsed / 1e9f, 0.1f);
                float k = 1f - (float) Math.exp(-dt * SMOOTH_RATE);
                s.value += (target - s.value) * k;
                if (Math.abs(target - s.value) < 0.001f) {
                    s.value = target;
                }
            }
            s.last = now;
        }
        if (now - lastCleanup > STALE_NANOS) {
            lastCleanup = now;
            Iterator<Map.Entry<Key, Smoothed>> it = DISABLED.entrySet().iterator();
            while (it.hasNext()) {
                if (now - it.next().getValue().last > STALE_NANOS) {
                    it.remove();
                }
            }
        }
        return s.value;
    }

    public static void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                            boolean active, float hover, float press, float alpha, float flash) {
        draw(graphics, x, y, width, height, active, hover, press, alpha, flash, false);
    }

    public static void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int height,
                            boolean active, float hover, float press, float alpha, float flash, boolean square) {
        float h01 = clamp01(hover);
        float p01 = clamp01(press);
        float f01 = clamp01(flash);
        float dis = smoothedDisabled(x, y, width, height, active, System.nanoTime());

        float strengthActive = (0.78f + 0.22f * h01 - 0.10f * p01) * (1f + 0.6f * f01);
        float strength = strengthActive + (0.31f - strengthActive) * dis;
        float fill = clamp01(0.30f * h01 + 0.55f * f01) * (1f - dis);

        float sx;
        float sy;
        if (ModSettings.liquidIntensity() > 0.001f) {
            sx = 1f + 0.030f * hover + 0.035f * press;
            sy = 1f + 0.030f * hover - 0.060f * press;
        } else {
            sx = sy = 1f + 0.03f * hover - 0.05f * press;
        }

        float cx = x + width * 0.5f;
        float cy = y + height * 0.5f;

        graphics.pose().pushMatrix();
        graphics.pose().translate(cx, cy);
        graphics.pose().scale(sx, sy);
        graphics.pose().translate(-cx, -cy);
        GlassPanelRenderer.draw(graphics, x, y, width, height, strength * alpha, fill, false, null, square);
        graphics.pose().popMatrix();
    }
}