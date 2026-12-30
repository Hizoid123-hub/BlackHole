package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.ui.SelectionBounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSelectionList.class)
public abstract class AbstractSelectionListMixin implements SelectionBounds {
    @Shadow protected int x0;
    @Shadow protected int y0;
    @Shadow protected int x1;
    @Shadow protected int width;
    @Shadow protected int y1;
    @Shadow @Final protected int itemHeight;
    @Shadow protected abstract int getRowTop(int index);
    @Unique private double blackhole$mouseX;
    @Unique private double blackhole$mouseY;
    @Unique private boolean blackhole$thumbStyled;

    @Override
    public int blackhole$x0() {
        return x0;
    }

    @Override
    public int blackhole$y0() {
        return y0;
    }

    @Override
    public int blackhole$x1() {
        return x1;
    }

    @Override
    public int blackhole$y1() {
        return y1;
    }

    @Override
    public int blackhole$rowTop(int index) {
        return getRowTop(index);
    }

    @Override
    public int blackhole$itemHeight() {
        return itemHeight;
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void blackhole$head(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        blackhole$mouseX = mouseX;
        blackhole$mouseY = mouseY;
        blackhole$thumbStyled = false;
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0))
    private void blackhole$track(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                 Operation<Void> original) {
        float amount = GlassSpriteStyler.handle(graphics, new ResourceLocation("minecraft", "widget/scroller_background"),
                x1, y1, x2 - x1, y2 - y1, 1f);
        if (amount <= 0f) {
            original.call(graphics, x1, y1, x2, y2, color);
        }
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 1))
    private void blackhole$thumb(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                 Operation<Void> original) {
        boolean hovered = blackhole$mouseX >= x1 && blackhole$mouseX < x2
                && blackhole$mouseY >= y1 && blackhole$mouseY < y2;
        String path = hovered ? "widget/scroller_highlighted" : "widget/scroller";
        float amount = GlassSpriteStyler.handle(graphics, new ResourceLocation("minecraft", path),
                x1, y1, x2 - x1, y2 - y1, 1f);
        if (amount > 0f) {
            blackhole$thumbStyled = true;
            return;
        }
        blackhole$thumbStyled = false;
        original.call(graphics, x1, y1, x2, y2, color);
    }

    @WrapOperation(
            method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 2))
    private void blackhole$thumbInner(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                      Operation<Void> original) {
        if (blackhole$thumbStyled) {
            return;
        }
        original.call(graphics, x1, y1, x2, y2, color);
    }

    @Inject(method = "renderSelection", at = @At("HEAD"), cancellable = true)
    private void blackhole$glassSelection(GuiGraphics graphics, int y, int entryWidth, int entryHeight, int borderColor, int fillColor, CallbackInfo ci) {
        int sx = x0 + (width - entryWidth) / 2;
        int sw = entryWidth;
        float amount = GlassSpriteStyler.handle(graphics, new ResourceLocation("minecraft", "widget/button"), sx, y - 2, sw, entryHeight + 4, 1f);
        if (amount > 0f) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(Lnet/minecraft/client/renderer/RenderType;IIIIIII)V", ordinal = 0))
    private void blackhole$topStripe(GuiGraphics graphics, RenderType type, int x1, int y1, int x2, int y2, int colorFrom, int colorTo, int z, Operation<Void> original) {
        if (ScreenState.holeDrawnThisFrame()) {
            return;
        }
        original.call(graphics, type, x1, y1, x2, y2, colorFrom, colorTo, z);
    }

    @WrapOperation(method = "render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fillGradient(Lnet/minecraft/client/renderer/RenderType;IIIIIII)V", ordinal = 1))
    private void blackhole$bottomStripe(GuiGraphics graphics, RenderType type, int x1, int y1, int x2, int y2, int colorFrom, int colorTo, int z, Operation<Void> original) {
        if (ScreenState.holeDrawnThisFrame()) {
            return;
        }
        original.call(graphics, type, x1, y1, x2, y2, colorFrom, colorTo, z);
    }
}
