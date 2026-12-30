package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.animation.IdleScreensaver;
import net.hizoid123.blackhole.client.animation.LaunchIntro;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Unique private GuiGraphicsExtractor blackhole$graphics = null;

    @WrapOperation(
            method = "extractRenderState",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/TitleScreen;extractPanorama(Lnet/minecraft/client/gui/GuiGraphicsExtractor;F)V"))
    private void blackhole$replacePanorama(TitleScreen instance, GuiGraphicsExtractor graphics, float partialTick,
                                           Operation<Void> original) {
        if (!ModSettings.holeEnabled()) {
            original.call(instance, graphics, partialTick);
            return;
        }
        LaunchIntro.onTitleFrame();
        IdleScreensaver.update();
        blackhole$graphics = graphics;
        MenuHoleRenderer.extract(graphics, instance.width, instance.height);
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"), require = 0)
    private void blackhole$idleOverlay(CallbackInfo ci) {
        GuiGraphicsExtractor graphics = blackhole$graphics;
        blackhole$graphics = null;
        if (graphics == null || !ModSettings.holeEnabled()) {
            return;
        }
        TitleScreen self = (TitleScreen) (Object) this;
        MenuHoleRenderer.drawIdleOverlay(graphics, self.width, self.height);
    }
}