package net.hizoid123.blackhole.client.compat.mixin;

import com.terraformersmc.modmenu.gui.widget.ModListWidget;
import com.terraformersmc.modmenu.gui.widget.entries.ModListEntry;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.glass.GlassSpriteStyler;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.ui.SelectionBounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Objects;

@Mixin(targets = "com.terraformersmc.modmenu.gui.widget.ModListWidget")
public abstract class ModListWidgetMixin {
    @Shadow protected abstract boolean isSelectedItem(int index);

    @Inject(method = "renderList(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"), cancellable = true)
    private void blackhole$glassSelection(GuiGraphics graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!ModSettings.holeEnabled() || !ScreenState.holeDrawnThisFrame()
                || !ModSettings.glassButtons() || ScreenState.inExcludedScreen()) {
            return;
        }
        ModListWidget self = (ModListWidget) (Object) this;
        SelectionBounds bounds = (SelectionBounds) (Object) this;
        List<ModListEntry> entries = self.children();
        int top = bounds.blackhole$y0();
        int bottom = bounds.blackhole$y1();
        int itemHeight = bounds.blackhole$itemHeight();
        int rowLeft = self.getRowLeft();
        int rowWidth = self.getRowWidth();
        boolean mouseInside = self.isMouseOver(mouseX, mouseY);
        ModListEntry hovered = mouseInside ? self.getEntryAtPos(mouseX, mouseY) : null;
        for (int index = 0; index < entries.size(); index++) {
            int rowTop = bounds.blackhole$rowTop(index);
            int entryTop = rowTop + 2;
            int entryBottom = rowTop + itemHeight;
            if (entryBottom < top || entryTop > bottom) {
                continue;
            }
            int entryHeight = itemHeight - 4;
            ModListEntry entry = entries.get(index);
            if (isSelectedItem(index)) {
                int entryLeft = rowLeft - 2 + entry.getXOffset();
                int selectionRight = rowLeft + rowWidth + 2;
                GlassSpriteStyler.handle(graphics, new ResourceLocation("minecraft", "widget/button"),
                        entryLeft, entryTop - 2, selectionRight - entryLeft, entryHeight + 4, 1f);
            }
            entry.render(graphics, index, entryTop, rowLeft, rowWidth, entryHeight, mouseX, mouseY,
                    mouseInside && Objects.equals(hovered, entry), delta);
        }
        ci.cancel();
    }
}
