package net.hizoid123.blackhole.client.render.menu;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
import net.minecraft.resources.Identifier;

public final class MenuHolePipelines {
    public static final RenderPipeline[] PIPELINES = new RenderPipeline[7];
    public static final GuiPipeline[] BLACK_HOLE = new GuiPipeline[7];

    static {
        for (int q = 0; q < PIPELINES.length; q++) {
            final int quality = q;
            PIPELINES[q] = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/black_hole_q" + q))
                    .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/black_hole"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/black_hole"))
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withBindGroupLayout(ShaderParams.PARAMS_LAYOUT)
                    .withColorTargetState(GuiRenderPipelineVariant.DEFAULT.colorTargetState())
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                    .withShaderDefine("BLACK_HOLE_QUALITY", q)
                    .build();
            BLACK_HOLE[q] = GuiPipeline.of(() -> PIPELINES[quality]);
        }
    }

    public static boolean isBlackHole(RenderPipeline pipeline) {
        for (RenderPipeline p : PIPELINES) {
            if (p == pipeline) return true;
        }
        return false;
    }

    private MenuHolePipelines() {}
}
