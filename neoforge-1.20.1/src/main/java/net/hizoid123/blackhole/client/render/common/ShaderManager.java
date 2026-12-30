package net.hizoid123.blackhole.client.render.common;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.hizoid123.blackhole.client.BlackHoleClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public final class ShaderManager {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final ShaderInstance[] BLACK_HOLE = new ShaderInstance[7];
    private static final boolean[] BLACK_HOLE_FAILED = new boolean[7];
    private static final ShaderInstance[] SKY_HOLE = new ShaderInstance[7];
    private static final boolean[] SKY_HOLE_FAILED = new boolean[7];
    private static ShaderInstance glass = null;
    private static boolean glassFailed = false;

    private ShaderManager() {}

    private static final class RedirectedProvider implements ResourceProvider {
        private final ResourceProvider delegate;

        private RedirectedProvider(ResourceProvider delegate) {
            this.delegate = delegate;
        }

        @Override
        public Optional<Resource> getResource(ResourceLocation location) {
            if ("minecraft".equals(location.getNamespace()) && location.getPath().startsWith("shaders/core/")) {
                Optional<Resource> own = delegate.getResource(new ResourceLocation(BlackHoleClient.MOD_ID, location.getPath()));
                if (own.isPresent()) {
                    return own;
                }
            }
            return delegate.getResource(location);
        }
    }

    private static ShaderInstance load(String name, VertexFormat format) {
        try {
            ResourceProvider provider = new RedirectedProvider(Minecraft.getInstance().getResourceManager());
            return new ShaderInstance(provider, name, format);
        } catch (Throwable t) {
            LOG.warn("[blackhole] could not load shader {}: {}", name, t.toString());
            return null;
        }
    }

    public static ShaderInstance blackHole(int quality) {
        int q = Math.min(Math.max(quality, 0), BLACK_HOLE.length - 1);
        if (BLACK_HOLE_FAILED[q]) {
            return null;
        }
        ShaderInstance shader = BLACK_HOLE[q];
        if (shader == null) {
            shader = load("black_hole_q" + q, DefaultVertexFormat.POSITION_COLOR);
            if (shader == null) {
                BLACK_HOLE_FAILED[q] = true;
                return null;
            }
            BLACK_HOLE[q] = shader;
        }
        return shader;
    }

    public static ShaderInstance skyHole(int quality) {
        int q = Math.min(Math.max(quality, 0), SKY_HOLE.length - 1);
        if (SKY_HOLE_FAILED[q]) {
            return null;
        }
        ShaderInstance shader = SKY_HOLE[q];
        if (shader == null) {
            shader = load("sky_hole_q" + q, DefaultVertexFormat.POSITION);
            if (shader == null) {
                SKY_HOLE_FAILED[q] = true;
                return null;
            }
            SKY_HOLE[q] = shader;
        }
        return shader;
    }

    public static ShaderInstance glass() {
        if (glassFailed) {
            return null;
        }
        if (glass == null) {
            glass = load("glass", DefaultVertexFormat.POSITION_COLOR_TEX);
            if (glass == null) {
                glassFailed = true;
                return null;
            }
        }
        return glass;
    }

    public static void reload() {
        for (int i = 0; i < BLACK_HOLE.length; i++) {
            if (BLACK_HOLE[i] != null) {
                try {
                    BLACK_HOLE[i].close();
                } catch (Throwable ignored) {
                }
                BLACK_HOLE[i] = null;
            }
            BLACK_HOLE_FAILED[i] = false;
            if (SKY_HOLE[i] != null) {
                try {
                    SKY_HOLE[i].close();
                } catch (Throwable ignored) {
                }
                SKY_HOLE[i] = null;
            }
            SKY_HOLE_FAILED[i] = false;
        }
        if (glass != null) {
            try {
                glass.close();
            } catch (Throwable ignored) {
            }
            glass = null;
        }
        glassFailed = false;
    }
}
