package net.hizoid123.blackhole.client.render.sky;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class SkyHolePipelines {
    public static final RenderPipeline[] SKY_HOLE = new RenderPipeline[7];

    static {
        for (int q = 0; q < SKY_HOLE.length; q++) {
            SKY_HOLE[q] = RenderPipelines.register(
                    RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                            .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/sky_hole_q" + q))
                            .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/sky_hole"))
                            .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/black_hole"))
                            .withUniform(ShaderParams.PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
                            .withShaderDefine("BLACK_HOLE_QUALITY", q)
                            .withShaderDefine("SKY_MODE", 1)
                            .build());
        }
    }

    private SkyHolePipelines() {}
}
