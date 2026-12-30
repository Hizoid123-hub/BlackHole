package net.hizoid123.blackhole.client.mixin;

import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.hizoid123.blackhole.client.ui.SpriteContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AdvancementToast.class)
public abstract class AdvancementToastMixin {
    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/components/toasts/ToastComponent;J)Lnet/minecraft/client/gui/components/toasts/Toast$Visibility;", at = @At("HEAD"))
    private void blackhole$beginToast(GuiGraphics graphics, ToastComponent toastComponent, long timeSinceLastVisible,
                                      CallbackInfoReturnable<Toast.Visibility> cir) {
        GlassSpriteStyler.beginToast(graphics, (Toast) (Object) this, false);
    }

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/components/toasts/ToastComponent;J)Lnet/minecraft/client/gui/components/toasts/Toast$Visibility;", at = @At("RETURN"))
    private void blackhole$endToast(GuiGraphics graphics, ToastComponent toastComponent, long timeSinceLastVisible,
                                    CallbackInfoReturnable<Toast.Visibility> cir) {
        SpriteContext.toastStyled = false;
    }
}
