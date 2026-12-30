package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.animation.IdleScreensaver;
import net.hizoid123.blackhole.client.animation.LaunchIntro;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Unique private GuiGraphics blackhole$graphics = null;

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void blackhole$begin(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        blackhole$graphics = graphics;
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/PanoramaRenderer;render(FF)V"))
    private void blackhole$replacePanorama(PanoramaRenderer panorama, float delta, float alpha,
                                           Operation<Void> original) {
        if (!ModSettings.holeEnabled()) {
            original.call(panorama, delta, alpha);
            return;
        }
        TitleScreen self = (TitleScreen) (Object) this;
        GuiGraphics graphics = blackhole$graphics;
        if (graphics == null) {
            return;
        }
        LaunchIntro.onTitleFrame();
        IdleScreensaver.update();
        MenuHoleRenderer.extract(graphics, self.width, self.height);
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIFFIIII)V"))
    private void blackhole$skipOverlay(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width,
                                       int height, float u, float v, int uWidth, int vHeight, int texWidth,
                                       int texHeight, Operation<Void> original) {
        if (ModSettings.holeEnabled()) {
            return;
        }
        original.call(graphics, texture, x, y, width, height, u, v, uWidth, vHeight, texWidth, texHeight);
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"), require = 0)
    private void blackhole$idleOverlay(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        blackhole$graphics = null;
        if (!ModSettings.holeEnabled()) {
            return;
        }
        TitleScreen self = (TitleScreen) (Object) this;
        graphics.flush();
        MenuHoleRenderer.drawIdleOverlay(graphics, self.width, self.height);
    }
}
