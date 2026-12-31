package net.hizoid123.blackhole.client.render.glass;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.resources.Identifier;

public final class GlassPipelines {
    public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/glass"))
            .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(ShaderParams.PARAMS_LAYOUT)
            .withColorTargetState(GuiRenderPipelineVariant.DEFAULT.colorTargetState())
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .build();

    public static final RenderPipeline PIPELINE_SQUARE = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/glass_square"))
            .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/glass"))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(ShaderParams.PARAMS_LAYOUT)
            .withColorTargetState(GuiRenderPipelineVariant.DEFAULT.colorTargetState())
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withShaderDefine("GLASS_SQUARE", 1)
            .build();

    public static final GuiPipeline GLASS_PANEL = GuiPipeline.of(() -> PIPELINE);
    public static final GuiPipeline GLASS_PANEL_SQUARE = GuiPipeline.of(() -> PIPELINE_SQUARE);

    public static boolean isGlass(RenderPipeline pipeline) {
        return pipeline == PIPELINE || pipeline == PIPELINE_SQUARE;
    }

    private GlassPipelines() {}
}
