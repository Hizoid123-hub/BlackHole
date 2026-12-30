package net.hizoid123.blackhole.client.render.sky;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.hizoid123.blackhole.client.animation.AnimationClock;
import net.hizoid123.blackhole.client.render.common.SmoothColor;
import net.hizoid123.blackhole.client.render.common.SmoothValue;
import net.hizoid123.blackhole.client.render.common.Vec4UniformBuffer;
import net.hizoid123.blackhole.client.render.menu.ScreenShaderParams;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import org.joml.Vector4f;

public final class SkyHoleParams {
    private static final Vec4UniformBuffer BUFFER = new Vec4UniformBuffer("BlackHole sky params UBO", 14);
    private static final Vector4f TMP = new Vector4f();

    private static final SmoothColor HOT = new SmoothColor();
    private static final SmoothColor COOL = new SmoothColor();
    private static final SmoothValue EXPOSURE = new SmoothValue();
    private static final SmoothValue GLOW = new SmoothValue();
    private static final SmoothValue DISK_BRIGHTNESS = new SmoothValue();
    private static final SmoothValue SIZE = new SmoothValue();
    private static final SmoothValue ALPHA = new SmoothValue();
    private static final SmoothValue BRIGHTNESS = new SmoothValue();
    private static final SmoothValue SATURATION = new SmoothValue();
    private static final SmoothValue STRAIGHT = new SmoothValue();
    private static final SmoothValue SMOKE_BLEND = new SmoothValue();
    private static final SmoothValue SMOKE_SMOOTHING = new SmoothValue();
    private static final SmoothValue PIXEL_SIZE = new SmoothValue();
    private static final SmoothValue PIXEL_COLORS = new SmoothValue();
    private static final SmoothValue PIXEL_DITHER = new SmoothValue();
    private static final SmoothValue PIXELATE = new SmoothValue();
    private static final SmoothValue POSTERIZE = new SmoothValue();
    private static final SmoothValue SUNSET = new SmoothValue();

    private static long lastSmoothNanos = 0L;

    private SkyHoleParams() {}

    private static Vector4f v(float x, float y, float z, float w) {
        return TMP.set(x, y, z, w);
    }

    private static void resetSmoothing() {
        HOT.reset();
        COOL.reset();
        EXPOSURE.reset();
        GLOW.reset();
        DISK_BRIGHTNESS.reset();
        SIZE.reset();
        ALPHA.reset();
        BRIGHTNESS.reset();
        SATURATION.reset();
        STRAIGHT.reset();
        SMOKE_BLEND.reset();
        SMOKE_SMOOTHING.reset();
        PIXEL_SIZE.reset();
        PIXEL_COLORS.reset();
        PIXEL_DITHER.reset();
        PIXELATE.reset();
        POSTERIZE.reset();
        SUNSET.reset();
    }

    public static void write(float dirX, float dirY, float dirZ, float size, float timeSeconds, float alpha, float night,
                             float sunset) {
        long now = System.nanoTime();
        float step;
        if (lastSmoothNanos == 0L || now - lastSmoothNanos > 1_000_000_000L) {
            resetSmoothing();
            step = 0f;
        } else {
            step = (float) AnimationClock.clamp((now - lastSmoothNanos) / 1_000_000_000.0, AnimationClock.MAX_FRAME_DELTA);
        }
        lastSmoothNanos = now;

        float[] hot = ModSettings.skyHotRgb();
        float[] cool = ModSettings.skyCoolRgb();

        var window = Minecraft.getInstance().getWindow();
        float guiScale = (float) window.getWidth() / Math.max(window.getGuiScaledWidth(), 1);
        float blockPx = Math.max(1f, ModSettings.skyPixelSize() * guiScale);

        float brightness = ModSettings.skyDayBrightness()
                + (ModSettings.skyNightBrightness() - ModSettings.skyDayBrightness()) * night;
        float saturation = ModSettings.skyDaySaturation() + (1f - ModSettings.skyDaySaturation()) * night;

        BUFFER.write(b -> b
                .putVec4(HOT.to(hot, ScreenShaderParams.HOT_GAIN, 1f, step))
                .putVec4(COOL.to(cool, 1f, 1f, step))
                .putVec4(v(
                        EXPOSURE.to(ModSettings.skyExposure(), step),
                        GLOW.to(ModSettings.skyGlow(), step),
                        DISK_BRIGHTNESS.to(ModSettings.skyDiskBrightness(), step),
                        1f))
                .putVec4(v(1f, 1f, 1f, 1f))
                .putVec4(v(1f, 1f, 0f, 0f))
                .putVec4(v(0.6f, 1f, 1f, 1f))
                .putVec4(v(
                        PIXEL_SIZE.to(blockPx, step),
                        PIXEL_COLORS.to((float) ModSettings.skyPixelColors(), step),
                        PIXEL_DITHER.to(ModSettings.skyPixelDither(), step),
                        PIXELATE.to(ModSettings.skyPixelate() ? 1f : 0f, step)))
                .putVec4(v(1f, 1f, 0f, 1f))
                .putVec4(v(STRAIGHT.to(ModSettings.skyStraight(), step), 1f, 1f, 1f))
                .putVec4(v(
                        SMOKE_BLEND.to(ModSettings.skySmokeDisk() ? 1f : 0f, step),
                        SMOKE_SMOOTHING.to(ModSettings.skySmokeSmoothing(), step),
                        0f,
                        0f))
                .putVec4(v(0f, 0f, 0f, 0f))
                .putVec4(v(dirX, dirY, dirZ, SIZE.to(size, step)))
                .putVec4(v(
                        timeSeconds,
                        ALPHA.to(alpha, step),
                        POSTERIZE.to(ModSettings.skyPosterize() ? 1f : 0f, step),
                        0f))
                .putVec4(v(
                        BRIGHTNESS.to(brightness, step),
                        SATURATION.to(saturation, step),
                        night,
                        SUNSET.to(sunset, step))));
    }

    public static GpuBufferSlice slice() {
        return BUFFER.slice();
    }
}
