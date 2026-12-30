package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.Tesselator;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.glass.GlassPanelRenderer;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net.neoforged.neoforge.client.gui.widget.ScrollPanel", remap = false)
public abstract class ScrollPanelMixin {
    @Unique
    private static final float[] blackhole$dark = {0.08f, 0.09f, 0.13f};

    @Shadow @Final protected int left;
    @Shadow @Final protected int top;
    @Shadow @Final protected int right;
    @Shadow @Final protected int bottom;

    @WrapMethod(method = "drawBackground", remap = false)
    private void blackhole$panelBackground(GuiGraphics graphics, Tesselator tesselator, float partialTick,
                                           Operation<Void> original) {
        if (!ModSettings.holeEnabled()
                || (!ScreenState.holeDrawnThisFrame() && Minecraft.getInstance().level == null)) {
            original.call(graphics, tesselator, partialTick);
            return;
        }
        graphics.flush();
        GlassPanelRenderer.draw(graphics, left, top, right - left, bottom - top,
                0.60f, 0.0f, true, blackhole$dark, true);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }
}
