package net.hizoid123.blackhole.client.render.sky;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.resources.Identifier;

public final class SkyHolePipelines {
    public static final RenderPipeline[] SKY_HOLE = new RenderPipeline[7];

    static {
        for (int q = 0; q < SKY_HOLE.length; q++) {
            SKY_HOLE[q] = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/sky_hole_q" + q))
                    .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/sky_hole"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/black_hole"))
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withBindGroupLayout(ShaderParams.PARAMS_LAYOUT)
                    .withColorTargetState(GuiRenderPipelineVariant.DEFAULT.colorTargetState())
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withShaderDefine("BLACK_HOLE_QUALITY", q)
                    .withShaderDefine("SKY_MODE", 1)
                    .build();
        }
    }

    private SkyHolePipelines() {}
}
