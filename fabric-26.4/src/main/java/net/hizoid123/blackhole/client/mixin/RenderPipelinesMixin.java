package net.hizoid123.blackhole.client.mixin;

import com.mojang.blaze3d.pipeline.PipelineCache;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import net.hizoid123.blackhole.client.render.glass.GlassPipelines;
import net.hizoid123.blackhole.client.render.menu.MenuHolePipelines;
import net.hizoid123.blackhole.client.render.sky.SkyHolePipelines;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Mixin(RenderPipelines.class)
public abstract class RenderPipelinesMixin {

    @Inject(method = "staticPipelinesToPrecompile", at = @At("RETURN"), cancellable = true)
    private static void blackhole$addPipelines(CallbackInfoReturnable<Stream<PipelineCache.Key>> cir) {
        RenderPassLayout.Subpass subpass = RenderPassLayouts.COLOR_ONLY.subpass(0);
        List<PipelineCache.Key> keys = new ArrayList<>();
        keys.add(new PipelineCache.Key(GlassPipelines.PIPELINE, subpass));
        for (RenderPipeline pipeline : MenuHolePipelines.PIPELINES) {
            keys.add(new PipelineCache.Key(pipeline, subpass));
        }
        for (RenderPipeline pipeline : SkyHolePipelines.SKY_HOLE) {
            keys.add(new PipelineCache.Key(pipeline, subpass));
        }
        cir.setReturnValue(Stream.concat(cir.getReturnValue(), keys.stream()));
    }
}
