package net.hizoid123.blackhole.client.config;

import java.nio.file.Path;

public final class ModPaths {
    private static Path cachedConfigDir;

    private ModPaths() {}

    public static Path configDir() {
        if (cachedConfigDir != null) {
            return cachedConfigDir;
        }
        Path dir = fromFabric();
        if (dir == null) {
            dir = fromNeoForge();
        }
        if (dir == null) {
            dir = Path.of("config");
        }
        cachedConfigDir = dir;
        return dir;
    }

    private static Path fromFabric() {
        try {
            Class<?> loader = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object instance = loader.getMethod("getInstance").invoke(null);
            Object dir = loader.getMethod("getConfigDir").invoke(instance);
            return dir instanceof Path path ? path : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Path fromNeoForge() {
        try {
            Class<?> paths = Class.forName("net.neoforged.fml.loading.FMLPaths");
            Object value = paths.getField("CONFIGDIR").get(null);
            try {
                Object dir = value.getClass().getMethod("get").invoke(value);
                if (dir instanceof Path path) {
                    return path;
                }
            } catch (NoSuchMethodException ignored) {
            }
            if (value instanceof java.util.function.Supplier<?> supplier && supplier.get() instanceof Path path) {
                return path;
            }
            if (value instanceof Path path) {
                return path;
            }
        } catch (Throwable t) {
        }
        return null;
    }
}
