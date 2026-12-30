package net.hizoid123.blackhole.client.mixin;

import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.hizoid123.blackhole.client.ui.LoadingProgress;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelLoadingScreen.class)
public abstract class LevelLoadingScreenMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void blackhole$loading(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!ModSettings.holeEnabled() || !ModSettings.holeOnLoadingScreens()) {
            return;
        }
        Screen self = (Screen) (Object) this;
        MenuHoleRenderer.extractLoading(graphics, self.width, self.height, LoadingProgress.read(self));
        ci.cancel();
    }
}
