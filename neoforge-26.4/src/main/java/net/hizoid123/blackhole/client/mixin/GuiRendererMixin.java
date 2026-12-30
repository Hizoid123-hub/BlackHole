package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.hizoid123.blackhole.client.render.glass.GlassPipelines;
import net.hizoid123.blackhole.client.render.menu.MenuHolePipelines;
import net.hizoid123.blackhole.client.render.menu.ScreenShaderParams;
import net.minecraft.client.gui.render.GuiRenderer;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {

    @Unique private static boolean blackhole$glassLogged = false;
    @Unique private static RenderPipeline blackhole$lastPipeline = null;

    @WrapOperation(
            method = "executeDraw",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;getCompiledPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout$Subpass;)Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;"))
    private CompiledRenderPipeline blackhole$trackPipeline(RenderPipeline pipeline, RenderPassLayout.Subpass subpass,
                                                           Operation<CompiledRenderPipeline> original) {
        blackhole$lastPipeline = pipeline;
        return original.call(pipeline, subpass);
    }

    @WrapOperation(
            method = "executeDraw",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/renderpearl/api/commands/RenderPass;setPipeline(Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;)V"))
    private void blackhole$bindParams(RenderPass pass, CompiledRenderPipeline compiled, Operation<Void> original) {
        original.call(pass, compiled);

        RenderPipeline pipeline = blackhole$lastPipeline;
        if (pipeline == null) {
            return;
        }
        boolean glass = GlassPipelines.isGlass(pipeline);
        if ((glass || MenuHolePipelines.isBlackHole(pipeline)) && ScreenShaderParams.slice() != null) {
            pass.setUniform(ShaderParams.PARAMS_UNIFORM, ScreenShaderParams.slice());

            if (glass && !blackhole$glassLogged) {
                blackhole$glassLogged = true;
                LoggerFactory.getLogger("blackhole").info("[blackhole] parameter buffer bound to the glass pipeline");
            }
        }
    }
}
