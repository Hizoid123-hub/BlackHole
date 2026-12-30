package net.hizoid123.blackhole.client.ui;

import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class WidgetSupport {
    public enum Mode { STANDARD, SKIP }

    private static final Logger LOG = LoggerFactory.getLogger("blackhole");

    private static final Map<Class<?>, Boolean> INTERACTIVE = new ConcurrentHashMap<>();
    private static final Set<Class<?>> LOGGED = ConcurrentHashMap.newKeySet();

    private WidgetSupport() {}

    public static boolean isVanilla(Class<?> c) {
        return c.getName().startsWith("net.minecraft.");
    }

    public static boolean isInteractive(AbstractWidget widget) {
        if (widget instanceof AbstractButton || widget instanceof AbstractSliderButton) {
            return true;
        }
        return INTERACTIVE.computeIfAbsent(widget.getClass(), WidgetSupport::nameLooksInteractive);
    }

    private static boolean nameLooksInteractive(Class<?> start) {
        for (Class<?> c = start; c != null && c != Object.class; c = c.getSuperclass()) {
            String n = c.getSimpleName();
            if (n.contains("Button") || n.contains("Slider")) {
                return true;
            }
        }
        return false;
    }

    public static boolean spritesAllowed(AbstractWidget widget) {
        return isVanilla(widget.getClass()) || ModSettings.styleModdedWidgets();
    }

    public static Mode modeOf(AbstractWidget widget) {
        Class<?> c = widget.getClass();
        boolean allowed = spritesAllowed(widget);
        Mode mode = allowed ? Mode.STANDARD : Mode.SKIP;

        if (ModSettings.logWidgets() && LOGGED.add(c)) {
            LOG.info("[blackhole] widget {} -> animations {}, sprite styling {}",
                    c.getName(), mode == Mode.STANDARD ? "ON" : "OFF", allowed ? "ON" : "OFF");
        }
        return mode;
    }
}