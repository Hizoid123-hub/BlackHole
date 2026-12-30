package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TooltipRenderUtil.class)
public abstract class TooltipRenderUtilMixin {

    @WrapMethod(method = "renderTooltipBackground")
    private static void blackhole$glassTooltip(GuiGraphics graphics, int x, int y, int width, int height, int z,
                                               Operation<Void> original) {
        float amount = GlassSpriteStyler.tooltipAmount();
        if (amount <= 0.001f) {
            original.call(graphics, x, y, width, height, z);
            return;
        }
        if (amount < 0.999f) {
            original.call(graphics, x, y, width, height, z);
            graphics.flush();
        }
        GlassSpriteStyler.drawTooltip(graphics, x, y, width, height, amount);
        graphics.flush();
    }
}
