package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EditBox.class)
public abstract class EditBoxMixin {
    @WrapOperation(
            method = "renderWidget",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0))
    private void blackhole$border(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                  Operation<Void> original) {
        if (GlassSpriteStyler.fieldActive()) {
            return;
        }
        original.call(graphics, x1, y1, x2, y2, color);
    }

    @WrapOperation(
            method = "renderWidget",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 1))
    private void blackhole$background(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                      Operation<Void> original) {
        EditBox self = (EditBox) (Object) this;
        String path = self.isFocused() ? "widget/text_field_highlighted" : "widget/text_field";
        float amount = GlassSpriteStyler.handle(graphics, new ResourceLocation("minecraft", path),
                x1, y1, x2 - x1, y2 - y1, 1f);
        if (amount > 0f) {
            return;
        }
        original.call(graphics, x1, y1, x2, y2, color);
    }
}
