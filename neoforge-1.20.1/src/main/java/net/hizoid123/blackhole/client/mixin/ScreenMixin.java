package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.hizoid123.blackhole.client.ui.LoadingProgress;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Unique
    private static boolean blackhole$inWorldModded(Screen screen) {
        return ModSettings.holeEnabled() && Minecraft.getInstance().level != null
                && !screen.getClass().getName().startsWith("net.minecraft.");
    }

    @Unique
    private static void blackhole$drawInWorldHole(GuiGraphics graphics, Screen self) {
        if (!ScreenState.holeDrawnThisFrame()) {
            MenuHoleRenderer.extract(graphics, self.width, self.height);
        }
        ScreenState.markHoleBackground();
    }

    @Inject(method = "init(Lnet/minecraft/client/Minecraft;II)V", at = @At("HEAD"), require = 0)
    private void blackhole$onInit(Minecraft minecraft, int width, int height, CallbackInfo ci) {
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
            graphics.flush();
            MenuHoleRenderer.drawOverlay(graphics, self.width, self.height,
                    MenuHoleRenderer.deathOverlayAlpha(ScreenState.screenAgeMs()));
        }
        ScreenState.pop();
    }

    @WrapMethod(method = "renderBackground(Lnet/minecraft/client/gui/GuiGraphics;)V")
    private void blackhole$menuBackground(GuiGraphics graphics, Operation<Void> original) {
        Screen self = (Screen) (Object) this;
        if (ModSettings.holeEnabled() && ModSettings.deathEffect() && ScreenState.isDeath(self)) {
            original.call(graphics);
            graphics.flush();
            MenuHoleRenderer.extractDeath(graphics, self.width, self.height, ScreenState.screenAgeMs());
        } else if (blackhole$inWorldModded(self)) {
            blackhole$drawInWorldHole(graphics, self);
        } else if (!MenuHoleRenderer.drawMenuBackground(graphics, self)) {
            original.call(graphics);
        }
    }

    @WrapMethod(method = "renderDirtBackground(Lnet/minecraft/client/gui/GuiGraphics;)V")
    private void blackhole$dirtBackground(GuiGraphics graphics, Operation<Void> original) {
        Screen self = (Screen) (Object) this;
        if (blackhole$inWorldModded(self)) {
            blackhole$drawInWorldHole(graphics, self);
            return;
        }
        if (!MenuHoleRenderer.drawMenuBackground(graphics, self)) {
            original.call(graphics);
        }
    }
}
