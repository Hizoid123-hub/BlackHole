package net.hizoid123.blackhole.client.mixin;

import net.hizoid123.blackhole.client.render.sky.SkyHoleRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    @Inject(
            method = "renderSky(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/client/Camera;ZLjava/lang/Runnable;)V",
            at = @At("RETURN"),
            require = 0)
    private void blackhole$skyHole(Matrix4f pose, Matrix4f projection, float partialTick, Camera camera,
                                   boolean isFoggy, Runnable skyFogSetup, CallbackInfo ci) {
        if (isFoggy) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        FogType fogType = camera.getFluidInCamera();
        if (fogType == FogType.POWDER_SNOW || fogType == FogType.LAVA) {
            return;
        }
        if (mc.player != null && (mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS))) {
            return;
        }
        if (mc.level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) {
            return;
        }
        float timeOfDay = mc.level.getTimeOfDay(partialTick);
        float angle = (float) Math.toRadians(timeOfDay * 360.0f);
        float starBrightness = mc.level.getStarBrightness(partialTick);
        float rainBrightness = 1.0f - mc.level.getRainLevel(partialTick);
        SkyHoleRenderer.render(pose, projection, angle, angle, starBrightness, rainBrightness);
    }
}
