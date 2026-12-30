package net.hizoid123.blackhole.client.mixin;

import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TooltipRenderUtil.class)
public abstract class TooltipRenderUtilMixin {
    @Inject(method = "renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIII)V", at = @At("HEAD"), cancellable = true)
    private static void blackhole$glassTooltip(GuiGraphics graphics, int x, int y, int width, int height, int z,
                                               CallbackInfo ci) {
        if (GlassSpriteStyler.tooltip(graphics, x - 3, y - 3, width + 6, height + 6)) {
            ci.cancel();
        }
    }
}
