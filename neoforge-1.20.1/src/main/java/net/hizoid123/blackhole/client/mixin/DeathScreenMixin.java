package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin {
    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(IIIIII)V", ordinal = 0))
    private void blackhole$deathBackground(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color1, int color2,
                                           Operation<Void> original) {
        original.call(graphics, x1, y1, x2, y2, color1, color2);
        if (ModSettings.holeEnabled() && ModSettings.deathEffect()) {
            DeathScreen self = (DeathScreen) (Object) this;
            graphics.flush();
            MenuHoleRenderer.extractDeath(graphics, self.width, self.height, ScreenState.screenAgeMs());
        }
    }
}
