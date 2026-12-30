package net.hizoid123.blackhole.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hizoid123.blackhole.client.render.sky.SkyHoleRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class SkyRendererMixin {
    @Inject(
            method = "renderSky(Lcom/mojang/blaze3d/vertex/PoseStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/Camera;ZLjava/lang/Runnable;)V",
            at = @At("RETURN"))
    private void blackhole$skyHole(PoseStack poseStack, Matrix4f projectionMatrix, float partialTick, Camera camera,
                                   boolean foggy, Runnable skyFogSetup, CallbackInfo ci) {
        if (!foggy) {
            SkyHoleRenderer.render(poseStack, projectionMatrix, partialTick, camera);
        }
    }
}
