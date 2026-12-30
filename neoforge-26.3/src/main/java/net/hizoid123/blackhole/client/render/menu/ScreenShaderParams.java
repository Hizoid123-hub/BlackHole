package net.hizoid123.blackhole.client.render.menu;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import net.hizoid123.blackhole.client.render.common.SmoothColor;
import net.hizoid123.blackhole.client.render.common.SmoothValue;
import net.hizoid123.blackhole.client.render.common.Vec4UniformBuffer;
import net.hizoid123.blackhole.client.animation.AnimationClock;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.joml.Vector4f;

public final class ScreenShaderParams {
    public static final float HOT_GAIN = 1.30f;
    static final double GLASS_LOOP_SECONDS = 120.0;

    private static final Vec4UniformBuffer BUFFER = new Vec4UniformBuffer("BlackHole params UBO", 11);
    private static final Vector4f TMP = new Vector4f();

    private static final SmoothColor HOT = new SmoothColor();
    private static final SmoothColor COOL = new SmoothColor();
    private static final SmoothColor TINT = new SmoothColor();
    private static final SmoothValue EXPOSURE = new SmoothValue();
    private static final SmoothValue GLOW = new SmoothValue();
    private static final SmoothValue DISK_BRIGHTNESS = new SmoothValue();
    private static final SmoothValue GLASS_OPACITY = new SmoothValue();
    private static final SmoothValue GLASS_ROUNDNESS = new SmoothValue();
    private static final SmoothValue GLASS_RIM = new SmoothValue();
    private static final SmoothValue LIQUID = new SmoothValue();
    private static final SmoothValue GLASS_MATTE = new SmoothValue();
    private static final SmoothValue GLASS_GLOSS = new SmoothValue();
    private static final SmoothValue GLASS_EDGE = new SmoothValue();
    private static final SmoothValue PIXEL_SIZE = new SmoothValue();
    private static final SmoothValue PIXEL_COLORS = new SmoothValue();
    private static final SmoothValue PIXEL_DITHER = new SmoothValue();
    private static final SmoothValue PIXELATE = new SmoothValue();
    private static final SmoothValue POSTERIZE = new SmoothValue();
    private static final SmoothValue SMOKE_BLEND = new SmoothValue();
    private static final SmoothValue SMOKE_SMOOTHING = new SmoothValue();
    private static final SmoothValue SCENE_SCALE = new SmoothValue();
    private static final SmoothValue PARALLAX_X = new SmoothValue();
    private static final SmoothValue PARALLAX_Y = new SmoothValue();

    private static float lastIntro = 1f;
    private static float sceneCenter = 0f;
    private static float sceneScaleTarget = 1f;
    private static float sceneBoost = 0f;
    private static float sceneCover = 1f;
    private static float sceneStraight = 0f;
    private static float sceneDiskReveal = 1f;
    private static float sceneFadeIn = 1f;
    private static float sceneReveal = 1f;
    private static long lastWrite = 0L;
    private static long lastSmoothNanos = 0L;

    private ScreenShaderParams() {}

    private static Vector4f v(float x, float y, float z, float w) {
        return TMP.set(x, y, z, w);
    }

    public static void update(float fadeProgress, float center, float scale, float boost, float cover, float straight,
                              float diskReveal, float fadeIn, float reveal) {
        lastIntro = fadeProgress;
        sceneCenter = center;
        sceneScaleTarget = scale;
        sceneBoost = boost;
        sceneCover = cover;
        sceneStraight = straight;
        sceneDiskReveal = diskReveal;
        sceneFadeIn = fadeIn;
        sceneReveal = reveal;
        write();
    }

    public static void forceWrite() {
        write();
    }

    public static void ensureGlass() {
        if (BUFFER.slice() != null && System.nanoTime() - lastWrite < 1_000_000L) {
            return;
        }
        write();
    }

    private static void write() {
        long now = System.nanoTime();
        float step = lastSmoothNanos == 0L
                ? 0f
                : (float) AnimationClock.clamp((now - lastSmoothNanos) / 1_000_000_000.0, AnimationClock.MAX_FRAME_DELTA);
        lastSmoothNanos = now;
        lastWrite = now;

        float[] hot = ModSettings.hotRgb();
        float[] cool = ModSettings.coolRgb();
        float[] tint = ModSettings.glassTintRgb();
        float time = (float) ((now / 1_000_000_000.0) % GLASS_LOOP_SECONDS);

        var mc = Minecraft.getInstance();
        var window = mc.getWindow();
        float guiScale = (float) window.getWidth() / Math.max(window.getGuiScaledWidth(), 1);
        float blockPx = Math.max(1f, ModSettings.pixelSize() * guiScale);
        float opacity = GLASS_OPACITY.to(ModSettings.glassOpacity(), step);
        float scale = SCENE_SCALE.to(sceneScaleTarget, step, SmoothValue.SCALE_RATE);

        float px = 0f;
        float py = 0f;
        float parallax = ModSettings.parallax();
        if (parallax > 0.001f) {
            Screen screen = ScreenState.current();
            boolean allowed = screen == null || screen instanceof TitleScreen
                    || (!ScreenState.isDeath(screen) && !ScreenState.isLoadingLike(screen));
            if (allowed) {
                double nx = mc.mouseHandler.getScaledXPos(window) / Math.max(window.getGuiScaledWidth(), 1) * 2.0 - 1.0;
                double ny = mc.mouseHandler.getScaledYPos(window) / Math.max(window.getGuiScaledHeight(), 1) * 2.0 - 1.0;
                nx = Math.max(-1.0, Math.min(1.0, nx));
                ny = Math.max(-1.0, Math.min(1.0, ny));
                px = (float) nx * parallax * 0.055f;
                py = (float) -ny * parallax * 0.04f;
            }
        }
        float ox = PARALLAX_X.to(px, step);
        float oy = PARALLAX_Y.to(py, step);
        float posterize = POSTERIZE.to(ModSettings.posterize() ? 1f : 0f, step);

        BUFFER.write(b -> b
                .putVec4(HOT.to(hot, HOT_GAIN, 1f, step))
                .putVec4(COOL.to(cool, 1f, 1f, step))
                .putVec4(v(
                        EXPOSURE.to(ModSettings.exposure(), step),
                        GLOW.to(ModSettings.glow(), step),
                        DISK_BRIGHTNESS.to(ModSettings.diskBrightness(), step),
                        lastIntro))
                .putVec4(TINT.to(tint, 1f, opacity, step))
                .putVec4(v(
                        GLASS_ROUNDNESS.to(ModSettings.glassRoundness(), step),
                        GLASS_RIM.to(ModSettings.glassRim(), step),
                        LIQUID.to(ModSettings.liquidIntensity(), step),
                        time))
                .putVec4(v(
                        GLASS_MATTE.to(ModSettings.glassMatte(), step),
                        GLASS_GLOSS.to(ModSettings.glassGloss(), step),
                        GLASS_EDGE.to(ModSettings.glassEdgeWidth(), step),
                        1f))
                .putVec4(v(
                        PIXEL_SIZE.to(blockPx, step),
                        PIXEL_COLORS.to((float) ModSettings.pixelColors(), step),
                        PIXEL_DITHER.to(ModSettings.pixelDither(), step),
                        PIXELATE.to(ModSettings.pixelate() ? 1f : 0f, step)))
                .putVec4(v(sceneCenter, scale, sceneBoost, sceneCover))
                .putVec4(v(sceneStraight, sceneDiskReveal, sceneFadeIn, sceneReveal))
                .putVec4(v(
                        SMOKE_BLEND.to(ModSettings.smokeDisk() ? 1f : 0f, step),
                        SMOKE_SMOOTHING.to(ModSettings.smokeSmoothing(), step),
                        0f,
                        0f))
                .putVec4(v(ox, oy, posterize, 0f)));
    }

    public static GpuBufferSlice slice() {
        return BUFFER.slice();
    }
}
