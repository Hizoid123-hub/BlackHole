package net.hizoid123.blackhole.client.render.menu;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

public final class MenuHolePipelines {
    public static final RenderPipeline[] BLACK_HOLE = new RenderPipeline[7];

    public static void register(Consumer<RenderPipeline> sink) {
        for (int q = 0; q < BLACK_HOLE.length; q++) {
            BLACK_HOLE[q] = RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("blackhole", "pipeline/black_hole_q" + q))
                    .withVertexShader(Identifier.fromNamespaceAndPath("blackhole", "core/black_hole"))
                    .withFragmentShader(Identifier.fromNamespaceAndPath("blackhole", "core/black_hole"))
                    .withUniform(ShaderParams.PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
                    .withShaderDefine("BLACK_HOLE_QUALITY", q)
                    .build();
            sink.accept(BLACK_HOLE[q]);
        }
    }

    public static boolean isBlackHole(RenderPipeline pipeline) {
        for (RenderPipeline p : BLACK_HOLE) {
            if (p == pipeline) return true;
        }
        return false;
    }

    private MenuHolePipelines() {}
}
