package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.hizoid123.blackhole.client.render.menu.MenuHoleRenderer;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.ui.SpriteContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {
    @Unique
    private float blackhole$blitAmount(ResourceLocation location, int x, int y, float u, float v, int w, int h) {
        if (GlassSpriteStyler.isDirtBackground(location)) {
            Screen screen = ScreenState.current();
            if (screen != null && (ScreenState.holeDrawnThisFrame()
                    || MenuHoleRenderer.drawMenuBackground((GuiGraphics) (Object) this, screen))) {
                return 1f;
            }
        }
        if (ScreenState.holeDrawnThisFrame() && GlassSpriteStyler.isSeparator(location)) {
            return 1f;
        }
        if (SpriteContext.toastStyled && GlassSpriteStyler.isToastTexture(location)) {
            return 1f;
        }
        ResourceLocation sprite = GlassSpriteStyler.blitSprite(location, x, y, u, v, w, h);
        if (sprite == null) {
            return 0f;
        }
        GuiGraphics graphics = (GuiGraphics) (Object) this;
        float alpha = SpriteContext.widgetActive ? SpriteContext.widgetAlpha : 1f;
        return GlassSpriteStyler.handle(graphics, sprite, x, y, w, h, alpha);
    }

    @Unique
    private static void blackhole$callFaded(float amount, Runnable call) {
        float[] c = RenderSystem.getShaderColor();
        float r = c[0];
        float g = c[1];
        float b = c[2];
        float a = c[3];
        RenderSystem.setShaderColor(r, g, b, a * (1f - amount));
        try {
            call.run();
        } finally {
            RenderSystem.setShaderColor(r, g, b, a);
        }
    }

    @WrapMethod(method = "blitNineSliced(Lnet/minecraft/resources/ResourceLocation;IIIIIIIIIIII)V")
    private void blackhole$glassNineSliced(ResourceLocation location, int x, int y, int w, int h, int left, int right,
                                           int top, int bottom, int texW, int texH, int u, int v,
                                           Operation<Void> original) {
        ResourceLocation sprite = GlassSpriteStyler.nineSlicedSprite(location, w, h, u, v);
        if (sprite == null) {
            original.call(location, x, y, w, h, left, right, top, bottom, texW, texH, u, v);
            return;
        }
        GuiGraphics graphics = (GuiGraphics) (Object) this;
        float alpha = SpriteContext.widgetActive ? SpriteContext.widgetAlpha : 1f;
        float amount = GlassSpriteStyler.handle(graphics, sprite, x, y, w, h, alpha);
        if (amount <= 0f) {
            original.call(location, x, y, w, h, left, right, top, bottom, texW, texH, u, v);
        } else if (amount < 0.999f) {
            blackhole$callFaded(amount, () -> original.call(location, x, y, w, h, left, right, top, bottom, texW, texH, u, v));
        }
    }

    @WrapMethod(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V")
    private void blackhole$glassBlitZ(ResourceLocation location, int x, int y, int z, float u, float v, int w, int h,
                                      int texW, int texH, Operation<Void> original) {
        float amount = blackhole$blitAmount(location, x, y, u, v, w, h);
        if (amount <= 0f) {
            original.call(location, x, y, z, u, v, w, h, texW, texH);
        } else if (amount < 0.999f) {
            blackhole$callFaded(amount, () -> original.call(location, x, y, z, u, v, w, h, texW, texH));
        }
    }

    @WrapMethod(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V")
    private void blackhole$glassBlit(ResourceLocation location, int x, int y, float u, float v, int w, int h,
                                     int texW, int texH, Operation<Void> original) {
        float amount = blackhole$blitAmount(location, x, y, u, v, w, h);
        if (amount <= 0f) {
            original.call(location, x, y, u, v, w, h, texW, texH);
        } else if (amount < 0.999f) {
            blackhole$callFaded(amount, () -> original.call(location, x, y, u, v, w, h, texW, texH));
        }
    }
}
