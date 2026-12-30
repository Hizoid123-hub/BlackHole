package net.hizoid123.blackhole.client.render.glass;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public final class GlassPipelines {
    public static RenderPipeline GLASS_PANEL;

    public static void register(Consumer<RenderPipeline> sink) {
        GLASS_PANEL = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/glass"))
                .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                .withUniform(ShaderParams.PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
                .build();
        sink.accept(GLASS_PANEL);
    }

    public static boolean isGlass(RenderPipeline pipeline) {
        return pipeline == GLASS_PANEL;
    }

    private GlassPipelines() {}
}
