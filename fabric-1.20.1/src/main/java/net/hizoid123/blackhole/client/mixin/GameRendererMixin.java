package net.hizoid123.blackhole.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hizoid123.blackhole.client.render.sky.SkyHoleRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "renderLevel", at = @At("RETURN"), require = 0)
    private void blackhole$skyDeferred(float partialTick, long finishTimeNano, PoseStack poseStack, CallbackInfo ci) {
        SkyHoleRenderer.renderDeferred();
    }
}
