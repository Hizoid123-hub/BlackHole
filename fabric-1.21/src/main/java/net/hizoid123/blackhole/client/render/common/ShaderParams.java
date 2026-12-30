package net.hizoid123.blackhole.client.render.common;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class ShaderParams {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final int QUALITY_LEVELS = 7;
    private static final String CORE = "shaders/core/";
    private static final Map<String, ShaderInstance> CACHE = new HashMap<>();
    private static final PackResources SYNTH_PACK = new SynthPack();

    private ShaderParams() {}

    public static ShaderInstance glass() {
        return get("glass", "glass", "glass", "glass", "glass", null);
    }

    public static ShaderInstance menu(int quality) {
        int q = Math.min(Math.max(quality, 0), QUALITY_LEVELS - 1);
        return get("blackhole_menu_" + q, "black_hole", "black_hole", "black_hole_q" + q, "black_hole",
                "#define BLACK_HOLE_QUALITY " + q);
    }

    public static ShaderInstance sky(int quality) {
        int q = Math.min(Math.max(quality, 0), QUALITY_LEVELS - 1);
        return get("blackhole_sky_" + q, "sky_hole", "sky_hole", "black_hole_sky_q" + q, "black_hole",
                "#define BLACK_HOLE_QUALITY " + q + "\n#define SKY_MODE 1");
    }

    private static ShaderInstance get(String jsonName, String vertexName, String template, String fragmentName,
                                      String fragmentSource, String defines) {
        if (CACHE.containsKey(jsonName)) {
            return CACHE.get(jsonName);
        }
        try {
            ResourceProvider base = Minecraft.getInstance().getResourceManager();
            Provider provider = new Provider(base, jsonName, vertexName, template, fragmentName, fragmentSource, defines);
            ShaderInstance shader = new ShaderInstance(provider, jsonName, DefaultVertexFormat.POSITION_COLOR);
            CACHE.put(jsonName, shader);
            return shader;
        } catch (Throwable t) {
            CACHE.put(jsonName, null);
            LOG.warn("[blackhole] could not create shader {}: {}", jsonName, t.toString());
            return null;
        }
    }

    public static void drawGuiQuad(GuiGraphics graphics, ShaderInstance shader, Vec4UniformBuffer buffer,
                                   float x0, float y0, float x1, float y1, float z, int color) {
        if (shader == null) {
            return;
        }
        if (buffer != null) {
            buffer.upload(shader);
        }
        graphics.flush();
        RenderSystem.setShader(() -> shader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        builder.addVertex(matrix, x0, y0, z).setColor(color);
        builder.addVertex(matrix, x0, y1, z).setColor(color);
        builder.addVertex(matrix, x1, y1, z).setColor(color);
        builder.addVertex(matrix, x1, y0, z).setColor(color);
        BufferUploader.drawWithShader(builder.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static byte[] load(ResourceProvider base, String id) throws IOException {
        ResourceLocation location = ResourceLocation.parse(id);
        Resource resource = base.getResourceOrThrow(location);
        try (InputStream in = resource.open()) {
            return in.readAllBytes();
        }
    }

    private static Resource synthetic(byte[] bytes) {
        return new Resource(SYNTH_PACK, () -> new ByteArrayInputStream(bytes));
    }

    private static final class Provider implements ResourceProvider {
        private final ResourceProvider base;
        private final String jsonName;
        private final String vertexName;
        private final String template;
        private final String fragmentName;
        private final String fragmentSource;
        private final String defines;

        private Provider(ResourceProvider base, String jsonName, String vertexName, String template,
                         String fragmentName, String fragmentSource, String defines) {
            this.base = base;
            this.jsonName = jsonName;
            this.vertexName = vertexName;
            this.template = template;
            this.fragmentName = fragmentName;
            this.fragmentSource = fragmentSource;
            this.defines = defines;
        }

        @Override
        public Optional<Resource> getResource(ResourceLocation location) {
            if ("minecraft".equals(location.getNamespace()) && location.getPath().startsWith(CORE)) {
                String file = location.getPath().substring(CORE.length());
                try {
                    if (file.equals(jsonName + ".json")) {
                        return Optional.of(synthetic(buildJson()));
                    }
                    if (file.equals(vertexName + ".vsh")) {
                        byte[] source = load(base, "blackhole:" + CORE + vertexName + ".vsh");
                        return Optional.of(synthetic(source));
                    }
                    if (file.equals(fragmentName + ".fsh")) {
                        byte[] source = load(base, "blackhole:" + CORE + fragmentSource + ".fsh");
                        return Optional.of(synthetic(inject(source)));
                    }
                } catch (Throwable t) {
                    throw new IllegalStateException("blackhole shader resource " + file + ": " + t, t);
                }
            }
            return base.getResource(location);
        }

        private byte[] buildJson() throws IOException {
            byte[] source = load(base, "blackhole:" + CORE + template + ".json");
            JsonObject json = JsonParser.parseString(new String(source, StandardCharsets.UTF_8)).getAsJsonObject();
            json.addProperty("vertex", vertexName);
            json.addProperty("fragment", fragmentName);
            return json.toString().getBytes(StandardCharsets.UTF_8);
        }

        private byte[] inject(byte[] source) {
            if (defines == null) {
                return source;
            }
            String text = new String(source, StandardCharsets.UTF_8);
            int index = text.indexOf("#version 150");
            if (index < 0) {
                return (defines + "\n" + text).getBytes(StandardCharsets.UTF_8);
            }
            int insert = index + "#version 150".length();
            String out = text.substring(0, insert) + "\n" + defines + text.substring(insert);
            return out.getBytes(StandardCharsets.UTF_8);
        }
    }

    private static final class SynthPack implements PackResources {
        private static final PackLocationInfo INFO = new PackLocationInfo(
                "blackhole_shaders", Component.literal("BlackHole shaders"), PackSource.BUILT_IN, Optional.empty());

        @Override
        public IoSupplier<InputStream> getRootResource(String... path) {
            return null;
        }

        @Override
        public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
            return null;
        }

        @Override
        public void listResources(PackType type, String namespace, String path, ResourceOutput output) {
        }

        @Override
        public Set<String> getNamespaces(PackType type) {
            return Set.of();
        }

        @Override
        public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) {
            return null;
        }

        @Override
        public PackLocationInfo location() {
            return INFO;
        }

        @Override
        public void close() {
        }
    }
}
