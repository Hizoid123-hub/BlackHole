package net.hizoid123.blackhole.client.render.glass;

import com.mojang.blaze3d.shaders.Uniform;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.common.SmoothColor;
import net.hizoid123.blackhole.client.render.common.SmoothValue;
import org.joml.Vector4f;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.hizoid123.blackhole.client.render.menu.ScreenShaderParams;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;

public final class GlassPanelRenderer {

    private static final SmoothValue DENSITY = new SmoothValue();
    private static final SmoothColor TINT = new SmoothColor();
    private static long lastNanos = 0L;

    private GlassPanelRenderer() {}

    private static float clamp01(float v) {
        return Math.min(Math.max(v, 0f), 1f);
    }

    public static void draw(GuiGraphics graphics, int x, int y, int width, int height,
                            float strength, float fill) {
        draw(graphics, x, y, width, height, strength, fill, false, null);
    }

    public static void draw(GuiGraphics graphics, int x, int y, int width, int height,
                            float strength, float fill, boolean boxy, float[] tintOverride) {
        draw(graphics, x, y, width, height, strength, fill, boxy, tintOverride, false);
    }

    public static void draw(GuiGraphics graphics, int x, int y, int width, int height,
                            float strength, float fill, boolean boxy, float[] tintOverride, boolean square) {
        ScreenShaderParams.ensureGlass();
        ShaderInstance shader = ShaderParams.glass();
        if (shader != null) {
            Uniform extra = shader.getUniform("GlassExtra");
            if (extra != null) {
                extra.set(square ? 0f : 1f, 1f, 1f, 1f);
            }
        }

        long now = System.nanoTime();
        float dt = lastNanos == 0L || now - lastNanos > 1_000_000_000L
                ? 0f : (float) Math.min((now - lastNanos) / 1_000_000_000.0, 0.1);
        lastNanos = now;
        float[] tintTarget = tintOverride != null ? tintOverride : ModSettings.glassTintRgb();
        Vector4f tint = TINT.to(tintTarget, 1f, 1f, dt);
        float density = DENSITY.to(ModSettings.glassOpacity(), dt);

        int r7 = Math.round(clamp01(tint.x) * 127f);
        int g7 = Math.round(clamp01(tint.y) * 127f);
        int b7 = Math.round(clamp01(tint.z) * 127f);
        int f3 = Math.round(clamp01(fill) * 7f);

        int r = (r7 << 1) | (f3 & 1);
        int g = (g7 << 1) | ((f3 >> 1) & 1);
        int b = (b7 << 1) | ((f3 >> 2) & 1);
        int s7 = Math.round(clamp01(strength * density * 0.5f) * 127f);
        int a = (s7 << 1) | (boxy ? 1 : 0);

        int color = (a << 24) | (r << 16) | (g << 8) | b;
        ShaderParams.drawGuiQuad(graphics, ShaderParams.glass(), ScreenShaderParams.buffer(),
                x, y, x + width, y + height, 0f, color);
    }
}
