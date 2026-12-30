package net.hizoid123.blackhole.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.hizoid123.blackhole.client.render.sky.SkyHoleRenderer;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.MoonPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin {

    @Inject(method = "renderSunMoonAndStars", at = @At("RETURN"), require = 0)
    private void blackhole$skyHole(RenderPass pass, PoseStack poseStack, float sunAngle, float moonAngle, float starAngle,
                                   MoonPhase moonPhase, float rainBrightness, float starBrightness, CallbackInfo ci) {
        SkyHoleRenderer.render(pass, sunAngle, starAngle, starBrightness, rainBrightness);
    }
}
