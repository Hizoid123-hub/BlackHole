package net.hizoid123.blackhole.client.render.glass;

import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.ui.SpriteContext;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class GlassSpriteStyler {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final float[] DARK = {0.08f, 0.09f, 0.13f};
    private static final float[][] TICK_PTS = {{0.22f, 0.52f}, {0.42f, 0.74f}, {0.80f, 0.26f}};
    private static final float[] LIGHT = {0.87f, 0.89f, 0.93f};
    private static final String HEADER_SEPARATOR_TEXTURE = "textures/gui/header_separator.png";
    private static final String FOOTER_SEPARATOR_TEXTURE = "textures/gui/footer_separator.png";
    private static final String INWORLD_HEADER_SEPARATOR_TEXTURE = "textures/gui/inworld_header_separator.png";
    private static final String INWORLD_FOOTER_SEPARATOR_TEXTURE = "textures/gui/inworld_footer_separator.png";

    public static boolean isSeparator(ResourceLocation location) {
        if (!"minecraft".equals(location.getNamespace())) {
            return false;
        }
        String path = location.getPath();
        return HEADER_SEPARATOR_TEXTURE.equals(path) || FOOTER_SEPARATOR_TEXTURE.equals(path)
                || INWORLD_HEADER_SEPARATOR_TEXTURE.equals(path) || INWORLD_FOOTER_SEPARATOR_TEXTURE.equals(path);
    }

    private static final class State {
        float hover, hoverV;
        float press, pressV;
        float flash;
        boolean wasPressed;
        long last;
    }

    private record Key(int widget, int x, int y, int w, int h) {}

    private static final class Toggle {
        private static final float RATE = 6.0f;
        private float value;
        private boolean primed;
        private long lastNanos;

        float amount(boolean on, long now) {
            float target = on ? 1f : 0f;
            if (!primed) {
                primed = true;
                value = target;
                lastNanos = now;
                return value;
            }
            long d = now - lastNanos;
            if (d > 0L) {
                lastNanos = now;
                if (d > 1_000_000_000L) {
                    value = target;
                    return value;
                }
                float dt = (float) Math.min(d / 1_000_000_000.0, 0.1);
                value += (target - value) * (1f - (float) Math.exp(-dt * RATE));
                if (Math.abs(target - value) < 5e-4f) {
                    value = target;
                }
            }
            return value;
        }
    }

    private static final Toggle BUTTONS = new Toggle();
    private static final Toggle SLIDERS = new Toggle();
    private static final Toggle EXTRA = new Toggle();
    private static final Toggle TOOLTIPS = new Toggle();
    private static final Toggle TOASTS = new Toggle();
    private static final Toggle MODDED = new Toggle();

    private static final Map<Key, State> STATES = new HashMap<>();
    private static final Set<String> SEEN = new HashSet<>();
    private static long lastClean = 0L;
    private static Runnable pending = null;

    private static boolean mouseDown;

    public static void setMouseDown(boolean down) {
        mouseDown = down;
    }

    private GlassSpriteStyler() {}

    private static float clamp01(float v) {
        return Math.min(Math.max(v, 0f), 1f);
    }

    public static Runnable takePending() {
        Runnable r = pending;
        pending = null;
        return r;
    }

    public static float tooltipAmount() {
        if (!ModSettings.glassTooltips()) {
            return 0f;
        }
        return TOOLTIPS.amount(!ScreenState.inExcludedScreen(), System.nanoTime());
    }

    public static void drawTooltip(GuiGraphics g, int x, int y, int width, int height, float amt) {
        GlassPanelRenderer.draw(g, x - 3, y - 3, width + 6, height + 6, 1.25f * amt, 0f, true, DARK);
    }

    public static float handle(GuiGraphics g, ResourceLocation sprite, int x, int y, int z, int w, int h, float alpha) {
        String ns = sprite.getNamespace();
        String path = sprite.getPath();

        if (ModSettings.logWidgets()) {
            logSprite(sprite, path);
        }

        if (!ns.equals("minecraft") && !ns.equals("fzzy_config")) {
            return 0f;
        }

        if (ns.equals("fzzy_config")) {
            path = path.replace("widget/scroll/vanilla/", "widget/")
                    .replace("widget/scroll/creative/", "widget/")
                    .replace("widget/menu/menu", "widget/button")
                    .replace("widget/vertical_slider", "widget/slider")
                    .replace("widget/preset_frame_hovered", "widget/button_highlighted")
                    .replace("widget/preset_frame", "widget/button")
                    .replace("widget/button_disabled_highlighted", "widget/button_disabled")
                    .replace("widget/changes_highlighted", "widget/button_highlighted")
                    .replace("widget/changes", "widget/button");
        }

        boolean modded = SpriteContext.moddedWidget;
        int widget = SpriteContext.widgetId;
        boolean excluded = ScreenState.inExcludedScreen();
        boolean excludedStrict = ScreenState.inExcludedScreenStrict();
        boolean highlighted = path.endsWith("_highlighted");
        boolean disabled = path.endsWith("_disabled");
        long now = System.nanoTime();
        float modAmt = MODDED.amount(ModSettings.styleModdedWidgets(), now);
        float modFactor = modded ? modAmt : 1f;
        float a = alpha;

        switch (path) {
            case "widget/button", "widget/button_highlighted", "widget/button_disabled" -> {
                if (w < 12 || h < 12) {
                    return 0f;
                }
                float amt = BUTTONS.amount(!excluded && ModSettings.glassButtons(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                State s = track(widget, x, y, w, h, !disabled && highlighted);
                if (amt < 0.999f) {
                    pending = () -> GlassButtonRenderer.draw(g, x, y, w, h, !disabled, s.hover, s.press, a * amt, s.flash, squareButtons());
                    return amt;
                }
                GlassButtonRenderer.draw(g, x, y, w, h, !disabled, s.hover, s.press, a * amt, s.flash, squareButtons());
                return amt;
            }
            case "widget/slider", "widget/slider_highlighted" -> {
                if (w < 12 || h < 12) {
                    return 0f;
                }
                float amt = SLIDERS.amount(!excluded && ModSettings.glassSliders(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                State s = track(widget, x, y, w, h, highlighted);
                if (amt < 0.999f) {
                    pending = () -> GlassPanelRenderer.draw(g, x, y, w, h, (0.70f + 0.18f * clamp01(s.hover)) * a * amt, 0.08f * clamp01(s.hover));
                    return amt;
                }
                float h01 = clamp01(s.hover);
                GlassPanelRenderer.draw(g, x, y, w, h, (0.70f + 0.18f * h01) * a * amt, 0.08f * h01);
                return amt;
            }
            case "widget/slider_handle", "widget/slider_handle_highlighted" -> {
                if (h < 12) {
                    return 0f;
                }
                float amt = SLIDERS.amount(!excluded && ModSettings.glassSliders(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                State s = track(widget, x, y, w, h, highlighted);
                Runnable drawHandle = () -> drawSliderHandle(g, x, y, w, h, s, a * amt);
                if (amt < 0.999f) {
                    pending = drawHandle;
                    return amt;
                }
                drawHandle.run();
                return amt;
            }
            case "widget/text_field", "widget/text_field_highlighted" -> {
                if (h < 10) {
                    return 0f;
                }
                float amt = EXTRA.amount(!excluded && ModSettings.glassExtraWidgets(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                State s = track(widget, x, y, w, h, highlighted);
                if (amt < 0.999f) {
                    pending = () -> GlassPanelRenderer.draw(g, x, y, w, h, a * amt, 0.35f * clamp01(s.hover), true, DARK);
                    return amt;
                }
                GlassPanelRenderer.draw(g, x, y, w, h, a * amt, 0.35f * clamp01(s.hover), true, DARK);
                return amt;
            }
            case "widget/checkbox", "widget/checkbox_highlighted",
                 "widget/checkbox_selected", "widget/checkbox_selected_highlighted" -> {
                if (w < 8) {
                    return 0f;
                }
                float amt = EXTRA.amount(!excluded && ModSettings.glassExtraWidgets(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                boolean selected = path.contains("selected");
                State s = track(widget, x, y, w, h, highlighted);
                Runnable drawBox = () -> {
                    GlassPanelRenderer.draw(g, x, y, w, h, a * amt, (selected ? 0.45f : 0f) + 0.25f * clamp01(s.hover), true, DARK);
                    if (selected) {
                        drawTick(g, x, y, w, h, a * amt);
                    }
                };
                if (amt < 0.999f) {
                    pending = drawBox;
                    return amt;
                }
                drawBox.run();
                return amt;
            }
            case "tab/tab_selected", "tab/tab_selected_highlighted",
                 "tab/tab_unselected", "tab/tab_unselected_highlighted",
                 "widget/tab_selected", "widget/tab_selected_highlighted",
                 "widget/tab", "widget/tab_highlighted" -> {
                if (h < 10) {
                    return 0f;
                }
                float amt = EXTRA.amount(!excluded && ModSettings.glassExtraWidgets(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                boolean selected = path.contains("tab_selected");
                State s = track(widget, x, y, w, h, highlighted);
                Runnable drawTab = () -> GlassPanelRenderer.draw(g, x, y, w, h, (selected ? 1f : 0.6f) * a * amt,
                        (selected ? 0.4f : 0f) + 0.2f * clamp01(s.hover), true, null);
                if (amt < 0.999f) {
                    pending = drawTab;
                    return amt;
                }
                drawTab.run();
                return amt;
            }
            case "widget/scroller_background" -> {
                float amt = EXTRA.amount(!excluded && ModSettings.glassExtraWidgets(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                if (amt < 0.999f) {
                    pending = () -> GlassPanelRenderer.draw(g, x, y, w, h, 0.5f * a * amt, 0f, false, DARK);
                    return amt;
                }
                GlassPanelRenderer.draw(g, x, y, w, h, 0.5f * a * amt, 0f, false, DARK);
                return amt;
            }
            case "widget/scroller", "widget/scroller_highlighted" -> {
                float amt = EXTRA.amount(!excluded && ModSettings.glassExtraWidgets(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                State s = track(widget, x, y, w, h, highlighted);
                if (amt < 0.999f) {
                    pending = () -> GlassPanelRenderer.draw(g, x, y, w, h, a * amt, 0.45f + 0.2f * clamp01(s.hover));
                    return amt;
                }
                GlassPanelRenderer.draw(g, x, y, w, h, a * amt, 0.45f + 0.2f * clamp01(s.hover));
                return amt;
            }
            case "toast/advancement", "toast/recipe", "toast/system", "toast/tutorial" -> {
                float amt = TOASTS.amount(!excludedStrict && ModSettings.glassToasts(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                boolean light = path.equals("toast/recipe") || path.equals("toast/tutorial");
                if (amt < 0.999f) {
                    pending = () -> GlassPanelRenderer.draw(g, x, y, w, h, (light ? 1.9f : 1.2f) * a * amt, 0f, true, light ? LIGHT : DARK);
                    return amt;
                }
                GlassPanelRenderer.draw(g, x, y, w, h, (light ? 1.9f : 1.2f) * a * amt, 0f, true, light ? LIGHT : DARK);
                return amt;
            }
            case "widget/popup/background", "widget/popup/background_right_click" -> {
                if (w < 12 || h < 12) {
                    return 0f;
                }
                float amt = EXTRA.amount(!excluded && ModSettings.glassExtraWidgets(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                g.flush();
                GlassPanelRenderer.draw(g, x, y, w, h, 1.05f * a * amt, 0f, true, DARK, true);
                return amt;
            }
            case "widget/popup/divider" -> {
                float amt = EXTRA.amount(!excluded && ModSettings.glassExtraWidgets(), now) * modFactor;
                if (amt <= 0f) {
                    return 0f;
                }
                int lineColor = (Math.round(clamp01(a * amt * 0.45f) * 255f) << 24) | 0xFFFFFF;
                g.flush();
                g.fill(x, y + Math.max(h / 2 - 1, 0), x + w, y + Math.max(h / 2, 1), lineColor);
                return amt;
            }
            default -> {
                return 0f;
            }
        }
    }

    private static void drawSliderHandle(GuiGraphics g, int x, int y, int w, int h, State s, float alpha) {
        float h01 = clamp01(s.hover);
        int handleW = 10;
        int hx = Math.round(x + w * 0.5f - handleW * 0.5f);

        float sx;
        float sy;
        if (ModSettings.liquidIntensity() > 0.001f) {
            sx = 1f + 0.05f * s.hover + 0.05f * s.press;
            sy = 1f + 0.03f * s.hover - 0.08f * s.press;
        } else {
            sx = sy = 1f + 0.06f * s.hover - 0.08f * s.press;
        }
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;

        g.pose().pushPose();
        g.pose().translate(cx, cy, 0f);
        g.pose().scale(sx, sy, 1f);
        g.pose().translate(-cx, -cy, 0f);
        GlassPanelRenderer.draw(g, hx, y, handleW, h, alpha, 0.75f + 0.15f * h01);
        g.pose().popPose();
    }

    private static void logSprite(ResourceLocation sprite, String path) {
        String seg = path.substring(path.lastIndexOf('/') + 1);
        if ((path.startsWith("widget/") || path.startsWith("tab/") || path.startsWith("tooltip/")
                || path.startsWith("toast/") || seg.contains("button") || seg.contains("slider"))
                && SEEN.add(sprite.toString())) {
            LOG.info("[blackhole] sprite {}", sprite);
        }
    }

    private static void drawTick(GuiGraphics g, int x, int y, int w, int h, float alpha) {
        int color = (Math.round(clamp01(alpha) * 255f) << 24) | 0xFFFFFF;
        for (int seg = 0; seg < 2; seg++) {
            float x0 = x + TICK_PTS[seg][0] * w;
            float y0 = y + TICK_PTS[seg][1] * h;
            float x1 = x + TICK_PTS[seg + 1][0] * w;
            float y1 = y + TICK_PTS[seg + 1][1] * h;
            int steps = Math.max(2, (int) Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))));
            for (int i = 0; i <= steps; i++) {
                float t = i / (float) steps;
                int px = Math.round(x0 + (x1 - x0) * t);
                int py = Math.round(y0 + (y1 - y0) * t);
                g.fill(px, py, px + 2, py + 2, color);
            }
        }
    }

    private static boolean squareButtons() {
        return false;
    }

    public static float drawSelectionRow(GuiGraphics g, int x, int y, int w, int h) {
        long now = System.nanoTime();
        boolean excluded = ScreenState.inExcludedScreen();
        float amt = BUTTONS.amount(!excluded && ModSettings.glassButtons(), now);
        if (amt <= 0f) {
            return 0f;
        }
        g.flush();
        GlassButtonRenderer.draw(g, x, y, w, h, true, 0.3f, 0f, amt, 0f, true);
        return amt;
    }

    private static State track(int widget, int x, int y, int w, int h, boolean hovered) {
        long now = System.nanoTime();

        if (now - lastClean > 2_000_000_000L) {
            lastClean = now;
            STATES.values().removeIf(st -> now - st.last > 2_000_000_000L);
        }

        Key key = new Key(widget, x, y, w, h);
        State s = STATES.get(key);
        if (s == null) {
            s = new State();
            STATES.put(key, s);
        }

        float dt = s.last == 0L ? 0f : Math.min((now - s.last) / 1_000_000_000f, 0.05f);
        s.last = now;

        boolean pressedNow = hovered && mouseDown;
        if (!ModSettings.animations()) {
            s.flash = 0f;
        } else {
            if (pressedNow && !s.wasPressed) {
                s.flash = 1f;
            }
            s.flash *= (float) Math.exp(-dt * 6.5);
            if (s.flash < 0.01f) {
                s.flash = 0f;
            }
        }
        s.wasPressed = pressedNow;
        float hoverTarget = hovered ? 1f : 0f;
        float pressTarget = pressedNow ? 1f : 0f;
        float speed = ModSettings.animationSpeed();

        if (!ModSettings.animations() || !ModSettings.buttonHover()) {
            s.hover = hoverTarget;
            s.press = pressTarget;
            s.hoverV = 0f;
            s.pressV = 0f;
        } else if (ModSettings.liquidIntensity() > 0.001f) {
            float k = 260f * speed * speed;
            float c = 34f * speed;
            int steps = Math.max(1, (int) Math.ceil(dt * 120f));
            float step = dt / steps;
            for (int i = 0; i < steps; i++) {
                s.hoverV += (k * (hoverTarget - s.hover) - c * s.hoverV) * step;
                s.hover += s.hoverV * step;
                s.pressV += (k * 1.4f * (pressTarget - s.press) - c * 1.2f * s.pressV) * step;
                s.press += s.pressV * step;
            }
        } else {
            s.hover += (hoverTarget - s.hover) * (1f - (float) Math.exp(-dt * 14f * speed));
            s.press += (pressTarget - s.press) * (1f - (float) Math.exp(-dt * 24f * speed));
        }
        return s;
    }
}
