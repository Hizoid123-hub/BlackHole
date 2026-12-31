package net.hizoid123.blackhole.client.render.menu;

import net.hizoid123.blackhole.client.animation.AnimationClock;
import net.hizoid123.blackhole.client.animation.IdleScreensaver;
import net.hizoid123.blackhole.client.animation.LaunchIntro;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.common.QuadRenderer;
import net.hizoid123.blackhole.client.render.common.ShaderManager;
import net.hizoid123.blackhole.client.ui.LoadingProgress;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.ShaderInstance;

public final class MenuHoleRenderer {
    private static final AnimationClock CLOCK = new AnimationClock();

    private static double animSeconds = 0.0;
    private static boolean overlaySeen = false;
    private static float upright = 0f;
    private static long lastUprightNanos = 0L;
    private static float loadShown = 0f;
    private static long lastLoadNanos = 0L;

    private MenuHoleRenderer() {}

    private static float smooth(float a, float b, float x) {
        float t = Math.min(Math.max((x - a) / (b - a), 0f), 1f);
        return t * t * (3f - 2f * t);
    }

    private static int packedTime() {
        return (int) ((long) (animSeconds * 1000.0) & 0xFFFFFFL);
    }

    public static boolean drawMenuBackground(GuiGraphics graphics, Screen screen) {
        boolean noWorld = Minecraft.getInstance().level == null;
        boolean loadingLike = ScreenState.isLoadingLike(screen);
        boolean loading = ModSettings.holeOnLoadingScreens() && loadingLike;
        boolean death = ModSettings.deathEffect() && ScreenState.isDeath(screen);
        if (!ModSettings.holeEnabled() || death || !((noWorld && ModSettings.holeOnAllMenus()) || loading)) {
            return false;
        }
        if (loadingLike && ModSettings.loadingDisk()) {
            extractLoading(graphics, screen.width, screen.height, LoadingProgress.read(screen));
        } else {
            extract(graphics, screen.width, screen.height, loadingLike);
        }
        ScreenState.markHoleBackground();
        return true;
    }

    public static void extract(GuiGraphics graphics, int width, int height) {
        extract(graphics, width, height, false);
    }

    public static void extract(GuiGraphics graphics, int width, int height, boolean uprightTarget) {
        loadShown = 0f;
        lastLoadNanos = 0L;
        menu(graphics, width, height, uprightTarget, 1f);
    }

    public static void extractLoading(GuiGraphics graphics, int width, int height, float progress) {
        long now = System.nanoTime();
        boolean fresh = lastLoadNanos == 0L || now - lastLoadNanos > 500_000_000L;
        if (fresh) {
            loadShown = 0f;
        }
        float dt = (float) AnimationClock.since(now, lastLoadNanos, AnimationClock.MAX_FRAME_DELTA);
        lastLoadNanos = now;
        float target = progress >= 0f ? progress : 0.4f + 0.2f * (float) Math.sin(animSeconds * 1.4);
        target = Math.min(Math.max(target, 0f), 1f);
        if (progress >= 0f && !fresh && target < loadShown) {
            target = loadShown;
        }
        loadShown += (target - loadShown) * (1f - (float) Math.exp(-dt * 5f));
        if (target >= 0.999f) {
            loadShown = 1f;
        }
        menu(graphics, width, height, true, 0.15f + 0.8f * loadShown);
        if (progress >= 0f) {
            var font = net.minecraft.client.Minecraft.getInstance().font;
            String text = Math.round(loadShown * 100f) + "%";
            graphics.flush();
            graphics.drawCenteredString(font, text, width / 2, height / 2 + 58, 0xFFFFFFFF);
        }
    }

    private static void menu(GuiGraphics graphics, int width, int height, boolean uprightTarget, float diskReveal) {
        long now = System.nanoTime();
        float dt = (float) AnimationClock.since(now, lastUprightNanos, AnimationClock.MAX_FRAME_DELTA);
        lastUprightNanos = now;
        upright += ((uprightTarget ? 1f : 0f) - upright) * (1f - (float) Math.exp(-dt * 3f));
        if (upright < 0.001f) {
            upright = 0f;
        }

        float idle = IdleScreensaver.amount();
        boolean skipBackground = overlaySeen && idle > 0.995f;

        draw(graphics, width, height,
                LaunchIntro.holeProgress(),
                Math.max(idle, upright),
                ModSettings.menuScale() * (1f + 0.35f * idle),
                0.45f * idle,
                1f,
                upright,
                diskReveal,
                1f,
                1f,
                1f,
                skipBackground);
    }

    public static void drawIdleOverlay(GuiGraphics graphics, int width, int height) {
        float idle = IdleScreensaver.amount();
        if (idle <= 0.002f) {
            return;
        }
        drawOverlay(graphics, width, height, idle);
        overlaySeen = true;
    }

    public static void drawOverlay(GuiGraphics graphics, int width, int height, float alpha) {
        if (alpha <= 0.002f) {
            return;
        }
        graphics.flush();
        drawHole(graphics, width, height, alpha);
    }

    private static float deathProgress(float ageMs) {
        return ageMs / 1000f * ModSettings.deathSpeed();
    }

    public static void extractDeath(GuiGraphics graphics, int width, int height, float ageMs) {
        float p = deathProgress(ageMs);
        float master = smooth(0f, 0.6f, p);
        float fadeIn = smooth(0.9f, 1.5f, p);
        float reveal = smooth(1.1f, 3.0f, p);

        float ur = Math.min(Math.max((p - 1.0f) / 2.0f, 0f), 1f);
        float radius = 1f - (1f - ur) * (1f - ur) * (1f - ur);

        float us = Math.min(Math.max((p - 1.0f) / 2.4f, 0f), 1f);
        float k = 1f - (1f - us) * (1f - us) * (1f - us);
        float finalScale = ModSettings.deathScale();
        float scale = finalScale * (2.6f - 1.6f * k);

        draw(graphics, width, height, 1f, 1f, scale, 0f, 1f, 1f, reveal, fadeIn, radius, master, false);
    }

    public static float deathOverlayAlpha(float ageMs) {
        float p = deathProgress(ageMs);
        return smooth(0f, 0.6f, p) * (1f - smooth(1.9f, 2.7f, p));
    }

    private static void drawHole(GuiGraphics graphics, int width, int height, float masterAlpha) {
        ShaderInstance shader = ShaderManager.blackHole(ModSettings.quality());
        if (shader == null) {
            return;
        }
        int a = Math.round(Math.min(masterAlpha, 1f) * 255f);
        int color = (a << 24) | packedTime();
        ScreenShaderParams.applyScreen(shader);
        QuadRenderer.guiColor(graphics, shader, 0f, 0f, (float) width, (float) height, color);
    }

    private static void draw(GuiGraphics graphics, int width, int height,
                             float intro, float center, float scale, float boost, float cover, float straight,
                             float diskReveal, float fadeIn, float revealRadius, float masterAlpha,
                             boolean skipBackground) {
        double dt = CLOCK.tick(AnimationClock.MAX_FRAME_DELTA);
        animSeconds = AnimationClock.wrap(animSeconds + dt * ModSettings.speed(), AnimationClock.WRAP_SECONDS);

        ScreenShaderParams.update(intro, center, scale, boost, cover, straight, diskReveal, fadeIn, revealRadius);

        if (!skipBackground && masterAlpha > 0.002f) {
            graphics.flush();
            drawHole(graphics, width, height, masterAlpha);
        }
    }
}
