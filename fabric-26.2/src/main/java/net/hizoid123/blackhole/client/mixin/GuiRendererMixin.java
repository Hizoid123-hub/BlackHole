package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.hizoid123.blackhole.client.render.menu.ScreenShaderParams;
import net.hizoid123.blackhole.client.render.menu.MenuHolePipelines;
import net.hizoid123.blackhole.client.render.glass.GlassPipelines;
import net.minecraft.client.gui.render.GuiRenderer;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiRenderer.class)
public abstract class GuiRendererMixin {

    @Unique private static boolean blackhole$glassLogged = false;

    @WrapOperation(
            method = "executeDraw",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"))
    private void blackhole$bindParams(RenderPass pass, RenderPipeline pipeline, Operation<Void> original) {
        original.call(pass, pipeline);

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