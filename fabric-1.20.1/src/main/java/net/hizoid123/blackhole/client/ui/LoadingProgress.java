package net.hizoid123.blackhole.client.ui;

import net.hizoid123.blackhole.client.mixin.LevelLoadingScreenAccessor;
import net.hizoid123.blackhole.client.mixin.ProgressScreenAccessor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.progress.StoringChunkProgressListener;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public final class LoadingProgress {
    private record Accessor(Field holder, Method method) {}

    private static final Accessor NONE = new Accessor(null, null);
    private static final Map<Class<?>, Accessor> CACHE = new HashMap<>();

    private LoadingProgress() {}

    public static float read(Screen screen) {
        if (screen instanceof LevelLoadingScreen) {
            StoringChunkProgressListener listener = ((LevelLoadingScreenAccessor) screen).blackhole$progressListener();
            return listener == null ? -1f : normalize(listener.getProgress());
        }
        if (screen instanceof ProgressScreen) {
            return normalize(((ProgressScreenAccessor) screen).blackhole$progress());
        }
        try {
            Accessor accessor = CACHE.computeIfAbsent(screen.getClass(), LoadingProgress::find);
            if (accessor == NONE) {
                return -1f;
            }
            Object target = accessor.holder() == null ? screen : accessor.holder().get(screen);
            if (target == null) {
                return -1f;
            }
            Object value = accessor.method().invoke(target);
            if (!(value instanceof Number number)) {
                return -1f;
            }
            return normalize(number.doubleValue());
        } catch (Throwable t) {
            CACHE.put(screen.getClass(), NONE);
            return -1f;
        }
    }

    private static float normalize(double d) {
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            return -1f;
        }
        if (d > 1.0001) {
            d /= 100.0;
        }
        return (float) Math.min(Math.max(d, 0.0), 1.0);
    }

    private static Accessor find(Class<?> screenClass) {
        Method direct = progressMethod(screenClass);
        if (direct != null) {
            return new Accessor(null, direct);
        }
        for (Class<?> c = screenClass; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field field : c.getDeclaredFields()) {
                Class<?> type = field.getType();
                if (type.isPrimitive() || type == String.class) {
                    continue;
                }
                Method method = progressMethod(type);
                if (method != null) {
                    field.setAccessible(true);
                    return new Accessor(field, method);
                }
            }
        }
        return NONE;
    }

    private static Method progressMethod(Class<?> type) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getParameterCount() != 0) {
                    continue;
                }
                Class<?> r = method.getReturnType();
                boolean numeric = r == float.class || r == double.class || r == int.class;
                if (numeric && method.getName().toLowerCase().contains("progress")) {
                    method.setAccessible(true);
                    return method;
                }
            }
        }
        return null;
    }
}
