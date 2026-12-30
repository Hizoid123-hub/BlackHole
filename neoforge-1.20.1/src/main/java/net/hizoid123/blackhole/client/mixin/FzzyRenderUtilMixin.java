package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.hizoid123.blackhole.client.ui.SpriteContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "me.fzzyhmstrs.fzzy_config.util.RenderUtil", remap = false)
public abstract class FzzyRenderUtilMixin {
    @WrapMethod(method = "drawNineSlice(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V", remap = false)
    private void blackhole$glassNineSlice(GuiGraphics graphics, ResourceLocation id, int x, int y, int w, int h,
                                          int outerWidth, int outerHeight, int texWidth, int texHeight,
                                          Operation<Void> original) {
        float alpha = SpriteContext.widgetActive ? SpriteContext.widgetAlpha : 1f;
        float amount = GlassSpriteStyler.handle(graphics, id, x, y, w, h, alpha);
        if (amount <= 0f) {
            original.call(graphics, id, x, y, w, h, outerWidth, outerHeight, texWidth, texHeight);
            return;
        }
        if (amount >= 0.999f) {
            return;
        }
        float[] c = RenderSystem.getShaderColor();
        float r = c[0];
        float g = c[1];
        float b = c[2];
        float a = c[3];
        RenderSystem.setShaderColor(r, g, b, a * (1f - amount));
        try {
            original.call(graphics, id, x, y, w, h, outerWidth, outerHeight, texWidth, texHeight);
        } finally {
            RenderSystem.setShaderColor(r, g, b, a);
        }
    }
}
