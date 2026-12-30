package net.hizoid123.blackhole.client.mixin;

import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void blackhole$onPress(long window, int button, int action, int mods, CallbackInfo ci) {
        if (button == 0) {
            GlassSpriteStyler.setMouseDown(action == 1);
        }
    }
}
