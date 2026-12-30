package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {

    private static boolean blackhole$isSeparator(Identifier texture) {
        if (!"minecraft".equals(texture.getNamespace())) {
            return false;
        }
        String path = texture.getPath();
        return "textures/gui/header_separator.png".equals(path)
                || "textures/gui/footer_separator.png".equals(path)
                || "textures/gui/inworld_header_separator.png".equals(path)
                || "textures/gui/inworld_footer_separator.png".equals(path);
    }

    @WrapMethod(method = "blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V")
    private void blackhole$skipSeparator(RenderPipeline pipeline, Identifier texture, int x, int y, float u, float v,
                                         int width, int height, int uWidth, int vHeight, int texWidth, int texHeight,
                                         int color, Operation<Void> original) {
        if (ScreenState.holeDrawnThisFrame() && blackhole$isSeparator(texture)) {
            return;
        }
        original.call(pipeline, texture, x, y, u, v, width, height, uWidth, vHeight, texWidth, texHeight, color);
    }

    @WrapMethod(method = "blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V")
    private void blackhole$glassSprite(RenderPipeline pipeline, Identifier sprite, int x, int y, int w, int h, int color,
                                       Operation<Void> original) {
        GuiGraphicsExtractor graphics = (GuiGraphicsExtractor) (Object) this;
        float alpha = ((color >>> 24) & 0xFF) / 255f;
        float amount = GlassSpriteStyler.handle(graphics, sprite, x, y, w, h, alpha);
        if (amount <= 0f) {
            original.call(pipeline, sprite, x, y, w, h, color);
            return;
        }
        if (amount < 0.999f) {
            int fadedAlpha = Math.round(alpha * (1f - amount) * 255f);
            original.call(pipeline, sprite, x, y, w, h, (color & 0x00FFFFFF) | (fadedAlpha << 24));
        }
    }
}
