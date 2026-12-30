package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.ui.LoadingProgress;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "init()V", at = @At("HEAD"), require = 0)
    private void blackhole$onInit(CallbackInfo ci) {
        ScreenState.onScreenInit((Screen) (Object) this);
    }

    @Inject(method = "renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void blackhole$enterScreen(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        ScreenState.beginScreenRender();
        ScreenState.push((Screen) (Object) this);
    }

    @Inject(method = "renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("RETURN"))
    private void blackhole$exitScreen(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (ModSettings.holeEnabled() && ModSettings.deathEffect() && ScreenState.isDeath(self)) {
            MenuHoleRenderer.drawOverlay(graphics, self.width, self.height,
                    MenuHoleRenderer.deathOverlayAlpha(ScreenState.screenAgeMs()));
        }
        ScreenState.pop();
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/screens/Screen;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"))
    private void blackhole$menuBackground(
            Screen instance, GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
            Operation<Void> original) {
        if (instance instanceof TitleScreen || instance.getClass().getName().equals("com.mojang.realmsclient.gui.screens.RealmsNotificationsScreen")) {
            original.call(instance, graphics, mouseX, mouseY, partialTick);
            return;
        }
        boolean noWorld = net.minecraft.client.Minecraft.getInstance().level == null;

        boolean loadingLike = ScreenState.isLoadingLike(instance);
        boolean loading = ModSettings.holeOnLoadingScreens() && loadingLike;

        boolean death = ModSettings.deathEffect() && ScreenState.isDeath(instance);

        if (ModSettings.holeEnabled() && death) {
            original.call(instance, graphics, mouseX, mouseY, partialTick);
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
