package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    @WrapMethod(method = "blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V")
    private void blackhole$skipSeparator(ResourceLocation location, int x, int y, float u, float v, int w, int h,
                                         int texW, int texH, Operation<Void> original) {
        if (ScreenState.holeDrawnThisFrame() && GlassSpriteStyler.isSeparator(location)) {
            return;
        }
        original.call(location, x, y, u, v, w, h, texW, texH);
    }

    @WrapMethod(method = "blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIII)V")
    private void blackhole$glassSprite(ResourceLocation sprite, int x, int y, int z, int w, int h,
                                       Operation<Void> original) {
        GuiGraphics graphics = (GuiGraphics) (Object) this;
        float[] mod = RenderSystem.getShaderColor();
        float alpha = mod != null && mod.length > 3 ? mod[3] : 1f;
        float amount = GlassSpriteStyler.handle(graphics, sprite, x, y, z, w, h, alpha);
        Runnable pending = GlassSpriteStyler.takePending();
        if (amount <= 0f) {
            original.call(sprite, x, y, z, w, h);
            return;
        }
        if (pending != null) {
            original.call(sprite, x, y, z, w, h);
            graphics.flush();
            pending.run();
            graphics.flush();
        }
    }
}
