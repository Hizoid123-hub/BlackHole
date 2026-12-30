package net.hizoid123.blackhole.client.compat.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.glass.GlassPanelRenderer;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.ui.SelectionBounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.terraformersmc.modmenu.gui.widget.DescriptionListWidget")
public abstract class DescriptionListWidgetMixin {
    @Unique
    private static final ResourceLocation blackhole$blank = new ResourceLocation("blackhole", "textures/gui/transparent.png");
    @Unique
    private static final float[] blackhole$dark = {0.08f, 0.09f, 0.13f};

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void blackhole$panel(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (!ModSettings.holeEnabled() || !ScreenState.holeDrawnThisFrame()) {
            return;
        }
        SelectionBounds bounds = (SelectionBounds) (Object) this;
        graphics.flush();
        GlassPanelRenderer.draw(graphics, bounds.blackhole$x0(), bounds.blackhole$y0(),
                bounds.blackhole$x1() - bounds.blackhole$x0(), bounds.blackhole$y1() - bounds.blackhole$y0(),
                0.60f, 0.0f, true, blackhole$dark);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    @WrapOperation(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V"))
    private void blackhole$blankTexture(int unit, ResourceLocation location, Operation<Void> original) {
        if (ModSettings.holeEnabled() && ScreenState.holeDrawnThisFrame()) {
            original.call(unit, blackhole$blank);
            return;
        }
        original.call(unit, location);
    }

    @WrapOperation(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/Tesselator;end()V", ordinal = 1))
    private void blackhole$hideGradients(com.mojang.blaze3d.vertex.Tesselator tesselator, Operation<Void> original) {
        if (ModSettings.holeEnabled() && ScreenState.holeDrawnThisFrame()) {
            tesselator.getBuilder().end().release();
            return;
        }
        original.call(tesselator);
    }
}
