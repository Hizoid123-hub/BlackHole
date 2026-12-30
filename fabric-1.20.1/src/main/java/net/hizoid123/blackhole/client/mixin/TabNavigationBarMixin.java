package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TabNavigationBar.class)
public abstract class TabNavigationBarMixin {
    @WrapOperation(
            method = "render",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"))
    private void blackhole$skipBarFill(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                       Operation<Void> original) {
        if (ModSettings.holeEnabled() && ScreenState.holeDrawnThisFrame()) {
            return;
        }
        original.call(graphics, x1, y1, x2, y2, color);
    }
}
