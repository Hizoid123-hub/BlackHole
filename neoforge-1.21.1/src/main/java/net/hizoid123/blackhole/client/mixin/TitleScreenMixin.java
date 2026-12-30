package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.animation.IdleScreensaver;
import net.hizoid123.blackhole.client.animation.LaunchIntro;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Unique private GuiGraphics blackhole$graphics = null;

    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/TitleScreen;renderPanorama(Lnet/minecraft/client/gui/GuiGraphics;F)V"))
    private void blackhole$replacePanorama(TitleScreen instance, GuiGraphics graphics, float partialTick,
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

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"), require = 0)
    private void blackhole$idleOverlay(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        GuiGraphics g = blackhole$graphics;
        blackhole$graphics = null;
        if (g == null || !ModSettings.holeEnabled()) {
            return;
        }
        TitleScreen self = (TitleScreen) (Object) this;
        MenuHoleRenderer.drawIdleOverlay(g, self.width, self.height);
    }
}
