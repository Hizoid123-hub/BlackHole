package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractSelectionList.class)
public abstract class AbstractSelectionListMixin {
    @Unique private boolean blackhole$selectionGlass;

    @WrapOperation(method = "renderSelection",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 0))
    private void blackhole$selectionOuter(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                          Operation<Void> original) {
        float amount = GlassSpriteStyler.handle(graphics,
                ResourceLocation.fromNamespaceAndPath("minecraft", "widget/button"), x1, y1, 0, x2 - x1, y2 - y1, 1f);
        blackhole$selectionGlass = amount > 0f;
        if (!blackhole$selectionGlass) {
            original.call(graphics, x1, y1, x2, y2, color);
        }
    }

    @WrapOperation(method = "renderSelection",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V", ordinal = 1))
    private void blackhole$selectionInner(GuiGraphics graphics, int x1, int y1, int x2, int y2, int color,
                                          Operation<Void> original) {
        if (!blackhole$selectionGlass) {
            original.call(graphics, x1, y1, x2, y2, color);
        }
        blackhole$selectionGlass = false;
    }
}
