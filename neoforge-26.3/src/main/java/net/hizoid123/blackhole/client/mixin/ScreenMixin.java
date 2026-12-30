package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.ui.LoadingProgress;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Unique private GuiGraphicsExtractor blackhole$graphics = null;

    @Inject(method = "init", at = @At("HEAD"), require = 0)
    private void blackhole$onInit(CallbackInfo ci) {
        ScreenState.onScreenInit((Screen) (Object) this);
    }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
    private void blackhole$enterScreen(CallbackInfo ci) {
        ScreenState.beginScreenRender();
        ScreenState.push((Screen) (Object) this);
    }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"))
    private void blackhole$exitScreen(CallbackInfo ci) {
        GuiGraphicsExtractor graphics = blackhole$graphics;
        blackhole$graphics = null;
        Screen self = (Screen) (Object) this;
        if (graphics != null && ModSettings.holeEnabled() && ModSettings.deathEffect() && ScreenState.isDeath(self)) {
            MenuHoleRenderer.drawOverlay(graphics, self.width, self.height,
                    MenuHoleRenderer.deathOverlayAlpha(ScreenState.screenAgeMs()));
        }
        ScreenState.pop();
    }

    @WrapOperation(
            method = "extractRenderStateWithTooltipAndSubtitles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void blackhole$menuBackground(
            Screen instance, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick,
            Operation<Void> original) {
        boolean noWorld = Minecraft.getInstance().level == null;

        boolean loadingLike = ScreenState.isLoadingLike(instance);
        boolean loading = ModSettings.holeOnLoadingScreens() && loadingLike;

        boolean death = ModSettings.deathEffect() && ScreenState.isDeath(instance);

        if (ModSettings.holeEnabled() && death) {
            original.call(instance, graphics, mouseX, mouseY, partialTick);
            blackhole$graphics = graphics;
            MenuHoleRenderer.extractDeath(graphics, instance.width, instance.height, ScreenState.screenAgeMs());
            ScreenState.markHoleBackground();
        } else if (ModSettings.holeEnabled()
                && ((noWorld && ModSettings.holeOnAllMenus()) || loading)) {
            if (loadingLike && ModSettings.loadingDisk()) {
                MenuHoleRenderer.extractLoading(graphics, instance.width, instance.height, LoadingProgress.read(instance));
            } else {
                MenuHoleRenderer.extract(graphics, instance.width, instance.height, loadingLike);
            }
            ScreenState.markHoleBackground();
        } else {
            original.call(instance, graphics, mouseX, mouseY, partialTick);
        }
    }
}
