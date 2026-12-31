package net.hizoid123.blackhole.client.render.glass;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class GlassPipelines {
    public static final RenderPipeline GLASS_PANEL = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/glass"))
                    .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                    .withUniform(ShaderParams.PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
                    .build());

    public static final RenderPipeline GLASS_PANEL_SQUARE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/glass_square"))
                    .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
                    .withUniform(ShaderParams.PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
                    .withShaderDefine("GLASS_SQUARE", 1)
                    .build());

    public static boolean isGlass(RenderPipeline pipeline) {
        return pipeline == GLASS_PANEL || pipeline == GLASS_PANEL_SQUARE;
    }

    private GlassPipelines() {}
}
