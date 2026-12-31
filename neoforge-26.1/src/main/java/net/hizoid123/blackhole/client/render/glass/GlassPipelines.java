package net.hizoid123.blackhole.client.render.glass;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public final class GlassPipelines {
    public static RenderPipeline GLASS_PANEL;
    public static RenderPipeline GLASS_PANEL_SQUARE;

    public static void register(Consumer<RenderPipeline> sink) {
        GLASS_PANEL = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/glass"))
                .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                .withUniform(ShaderParams.PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
                .build();
        GLASS_PANEL_SQUARE = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/glass_square"))
                .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                .withUniform(ShaderParams.PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
                .withShaderDefine("GLASS_SQUARE", 1)
                .build();
        sink.accept(GLASS_PANEL_SQUARE);
    }

    public static boolean isGlass(RenderPipeline pipeline) {
        return pipeline == GLASS_PANEL || pipeline == GLASS_PANEL_SQUARE;
    }

    private GlassPipelines() {}
}
