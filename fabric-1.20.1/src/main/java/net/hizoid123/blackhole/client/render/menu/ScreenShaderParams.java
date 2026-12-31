package net.hizoid123.blackhole.client.render.menu;

import com.mojang.blaze3d.shaders.Uniform;
import net.hizoid123.blackhole.client.render.common.SmoothColor;
import net.hizoid123.blackhole.client.render.common.SmoothValue;
import net.hizoid123.blackhole.client.animation.AnimationClock;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Vector4f;

public final class ScreenShaderParams {
    public static final float HOT_GAIN = 1.30f;
    static final double GLASS_LOOP_SECONDS = 120.0;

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

    private static final String[] UNIFORMS = {
            "HotColor", "CoolColor", "Params", "GlassTint", "GlassShape", "GlassShape2",
            "Pixel", "Scene", "Scene2", "GlassFx", "Extra"
    };
    private static final float[][] VALUES = new float[11][4];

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
        refresh(true);
    }

    public static void forceWrite() {
        refresh(true);
    }

    public static void ensureGlass() {
        refresh(false);
    }

    private static void store(int index, Vector4f vec) {
        float[] dst = VALUES[index];
        dst[0] = vec.x;
        dst[1] = vec.y;
        dst[2] = vec.z;
        dst[3] = vec.w;
    }

    private static void refresh(boolean force) {
        long now = System.nanoTime();
        if (!force && lastWrite != 0L && now - lastWrite < 1_000_000L) {
            return;
        }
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
                double nx = mc.mouseHandler.xpos() / Math.max(window.getScreenWidth(), 1) * 2.0 - 1.0;
                double ny = mc.mouseHandler.ypos() / Math.max(window.getScreenHeight(), 1) * 2.0 - 1.0;
                nx = Math.max(-1.0, Math.min(1.0, nx));
                ny = Math.max(-1.0, Math.min(1.0, ny));
                px = (float) nx * parallax * 0.055f;
                py = (float) -ny * parallax * 0.04f;
            }
        }
        float ox = PARALLAX_X.to(px, step);
        float oy = PARALLAX_Y.to(py, step);
        float posterize = POSTERIZE.to(ModSettings.posterize() ? 1f : 0f, step);

        store(0, HOT.to(hot, HOT_GAIN, 1f, step));
        store(1, COOL.to(cool, 1f, 1f, step));
        store(2, v(
                EXPOSURE.to(ModSettings.exposure(), step),
                GLOW.to(ModSettings.glow(), step),
                DISK_BRIGHTNESS.to(ModSettings.diskBrightness(), step),
                lastIntro));
        store(3, TINT.to(tint, 1f, opacity, step));
        store(4, v(
                GLASS_ROUNDNESS.to(ModSettings.glassRoundness(), step),
                GLASS_RIM.to(ModSettings.glassRim(), step),
                LIQUID.to(ModSettings.liquidIntensity(), step),
                time));
        store(5, v(
                GLASS_MATTE.to(ModSettings.glassMatte(), step),
                GLASS_GLOSS.to(ModSettings.glassGloss(), step),
                GLASS_EDGE.to(ModSettings.glassEdgeWidth(), step),
                1f));
        store(6, v(
                PIXEL_SIZE.to(blockPx, step),
                PIXEL_COLORS.to((float) ModSettings.pixelColors(), step),
                PIXEL_DITHER.to(ModSettings.pixelDither(), step),
                PIXELATE.to(ModSettings.pixelate() ? 1f : 0f, step)));
        store(7, v(sceneCenter, scale, sceneBoost, sceneCover));
        store(8, v(sceneStraight, sceneDiskReveal, sceneFadeIn, sceneReveal));
        store(9, v(
                SMOKE_BLEND.to(ModSettings.smokeDisk() ? 1f : 0f, step),
                SMOKE_SMOOTHING.to(ModSettings.smokeSmoothing(), step),
                0f,
                0f));
        store(10, v(ox, oy, posterize, 0f));
    }

    private static void setVec4(ShaderInstance shader, int index) {
        Uniform uniform = shader.getUniform(UNIFORMS[index]);
        if (uniform != null) {
            float[] d = VALUES[index];
            uniform.set(d[0], d[1], d[2], d[3]);
        }
    }

    public static void applyScreen(ShaderInstance shader) {
        refresh(true);
        for (int i = 0; i < UNIFORMS.length; i++) {
            setVec4(shader, i);
        }
    }

    public static void applyGlass(ShaderInstance shader) {
        applyGlass(shader, false);
    }

    public static void applyGlass(ShaderInstance shader, boolean square) {
        refresh(false);
        setVec4(shader, 4);
        setVec4(shader, 5);
        if (square) {
            Uniform uniform = shader.getUniform("GlassShape2");
            if (uniform != null) {
                float[] d = VALUES[5];
                uniform.set(d[0], d[1], d[2], 0f);
            }
        }
    }
}
