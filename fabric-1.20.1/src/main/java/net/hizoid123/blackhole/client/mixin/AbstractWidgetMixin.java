package net.hizoid123.blackhole.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.hizoid123.blackhole.client.audio.InterfaceSounds;
import net.hizoid123.blackhole.client.animation.IdleScreensaver;
import net.hizoid123.blackhole.client.animation.LaunchIntro;
import net.hizoid123.blackhole.client.ui.ScreenState;
import net.hizoid123.blackhole.client.ui.SpriteContext;
import net.hizoid123.blackhole.client.ui.WidgetSupport;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {
    @Unique private static final float APPEAR_MS = 380f;
    @Unique private static final float STAGGER_MS = 220f;
    @Unique private static final float SLIDE_PX = 10f;

    @Unique private static final float LATE_WIDGET_MS = 1200f;

    @Unique private static final float FLY_MS = 950f;
    @Unique private static final float FLY_STAGGER_MS = 350f;
    @Unique private static final float FLY_SWIRL = 0.18f;
    @Unique private static final float FLY_MIN_SCALE = 0.04f;
    @Unique private static final float LAUNCH_MS = 600f;
    @Unique private static final float LAUNCH_START_SCALE = 0.80f;

    @Unique private static final float TEXT_DELAY_MS = 100f;
    @Unique private static final float TEXT_MS = 700f;

    @Shadow protected float alpha;
    @Shadow public boolean visible;
    @Shadow public boolean active;

    @Shadow public abstract boolean isHoveredOrFocused();

    @Shadow public abstract int getX();
    @Shadow public abstract int getY();
    @Shadow public abstract int getWidth();
    @Shadow public abstract int getHeight();
    @Shadow public abstract Component getMessage();
    @Shadow public abstract void setMessage(Component message);

    @Unique private long blackhole$born = -1L;
    @Unique private float blackhole$savedAlpha = 1f;
    @Unique private boolean blackhole$pushed = false;
    @Unique private boolean blackhole$launch = false;
    @Unique private boolean blackhole$fly = false;
    @Unique private boolean blackhole$wasHovered = false;
    @Unique private Component blackhole$origMessage = null;
    @Unique private boolean blackhole$msgSwapped = false;

    @Unique
    private static float blackhole$threshold(int i, int n) {
        int h = i * 0x9E3779B1;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        float jitter = (h & 0xFFFF) / 65535f;
        return ((i + 0.5f) / n) * 0.65f + jitter * 0.35f;
    }

    @Unique
    private static Component blackhole$scramble(Component original, float p) {
        String full = original.getString();
        final int n = Math.max(full.codePointCount(0, full.length()), 1);
        final MutableComponent out = Component.empty();
        final int[] idx = {0};

        original.<Object>visit((style, text) -> {
            StringBuilder run = new StringBuilder();
            boolean runHidden = false;
            int off = 0;
            while (off < text.length()) {
                int cp = text.codePointAt(off);
                off += Character.charCount(cp);
                int i = idx[0]++;
                boolean hidden = cp != ' ' && p < blackhole$threshold(i, n);
                if (run.length() > 0 && hidden != runHidden) {
                    out.append(Component.literal(run.toString())
                            .withStyle(runHidden ? style.withObfuscated(true) : style));
                    run.setLength(0);
                }
                runHidden = hidden;
                run.appendCodePoint(cp);
            }
            if (run.length() > 0) {
                out.append(Component.literal(run.toString())
                        .withStyle(runHidden ? style.withObfuscated(true) : style));
            }
            return Optional.empty();
        }, Style.EMPTY);

        return out;
    }

    @WrapMethod(method = "render")
    private void blackhole$wrapRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                                      Operation<Void> original) {
        blackhole$begin(graphics, mouseX, mouseY, partialTick);
        boolean blackhole$forcedActive = !active && ModSettings.glassButtons() && !ScreenState.inExcludedScreen()
                && ((Object) this instanceof net.minecraft.client.gui.components.AbstractButton);
        if (blackhole$forcedActive) {
            active = true;
        }
        try {
            if (!blackhole$pushed || alpha > 0f) {
                original.call(graphics, mouseX, mouseY, partialTick);
            }
        } finally {
            if (blackhole$forcedActive) {
                active = false;
            }
            blackhole$end(graphics);
        }
    }

    @Unique
    private void blackhole$begin(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        blackhole$pushed = false;
        blackhole$msgSwapped = false;

        if (ScreenState.inExcludedScreen()) {
            return;
        }

        AbstractWidget self = (AbstractWidget) (Object) this;
        if (!WidgetSupport.isInteractive(self)) {
            return;
        }

        SpriteContext.moddedWidget = !WidgetSupport.isVanilla(self.getClass());
        SpriteContext.widgetId = System.identityHashCode(self);
        SpriteContext.widgetActive = true;

        if (WidgetSupport.modeOf(self) == WidgetSupport.Mode.SKIP) {
            SpriteContext.widgetAlpha = alpha;
            return;
        }

        if (!visible) {
            blackhole$born = -1L;
            return;
        }

        boolean hoveredNow = active && isHoveredOrFocused();
        if (hoveredNow && !blackhole$wasHovered && ScreenState.screenAgeMs() > 450f
                && !((Object) this instanceof AbstractSliderButton)) {
            InterfaceSounds.hover();
        }
        blackhole$wasHovered = hoveredNow;

        Minecraft mc = Minecraft.getInstance();
        boolean anim = ModSettings.animations();
        boolean appear = anim && ModSettings.buttonAppear();
        boolean reveal = anim && ModSettings.textReveal();
        boolean launchOn = anim && ModSettings.launchIntro();
        float speed = ModSettings.animationSpeed();

        long now = System.nanoTime();

        if (blackhole$born < 0L) {
            int screenH = Math.max(mc.getWindow().getGuiScaledHeight(), 1);
            float yFrac = Math.min(Math.max(getY() / (float) screenH, 0f), 1f);
            long launchBorn = launchOn ? LaunchIntro.claim(yFrac) : -1L;
            blackhole$launch = launchBorn >= 0L;
            blackhole$fly = anim && !blackhole$launch && ScreenState.introDelayMs() > 0f
                    && ScreenState.screenAgeMs() <= LATE_WIDGET_MS;
            if (blackhole$launch) {
                blackhole$born = launchBorn;
            } else if (ScreenState.screenAgeMs() > LATE_WIDGET_MS) {
                blackhole$born = now - 10_000_000_000L;
            } else if (blackhole$fly) {
                blackhole$born = now + (long) ((ScreenState.introDelayMs() + yFrac * FLY_STAGGER_MS / ModSettings.deathSpeed()) * 1_000_000f);
            } else {
                blackhole$born = now + (long) ((appear ? yFrac * STAGGER_MS : 0f) * 1_000_000f / speed);
            }
        }

        blackhole$savedAlpha = alpha;
        graphics.pose().pushPose();
        blackhole$pushed = true;

        float elapsedMs = (now - blackhole$born) / 1_000_000f * (blackhole$fly ? ModSettings.deathSpeed() : speed);

        if (blackhole$fly) {
            float t = Math.min(Math.max(elapsedMs / FLY_MS, 0f), 1f);
            float c1 = 1.70158f, c3 = c1 + 1f;
            float u = t - 1f;
            float eb = 1f + c3 * u * u * u + c1 * u * u;
            float fade = Math.min(t / 0.3f, 1f);
            fade = fade * fade * (3f - 2f * fade);

            float cx = getX() + getWidth() * 0.5f;
            float cy = getY() + getHeight() * 0.5f;
            float dx0 = mc.getWindow().getGuiScaledWidth() * 0.5f - cx;
            float dy0 = mc.getWindow().getGuiScaledHeight() * 0.5f - cy;
            float k = 1f - eb;
            float swirl = (float) Math.sin(Math.PI * t) * FLY_SWIRL;
            float sc = FLY_MIN_SCALE + (1f - FLY_MIN_SCALE) * eb;

            graphics.pose().translate(dx0 * k - dy0 * swirl, dy0 * k + dx0 * swirl, 0f);
            graphics.pose().translate(cx, cy, 0f);
            graphics.pose().scale(sc, sc, 1f);
            graphics.pose().translate(-cx, -cy, 0f);
            alpha = blackhole$savedAlpha * fade;
        } else if (blackhole$launch ? launchOn : appear) {
            float duration = blackhole$launch ? LAUNCH_MS : APPEAR_MS;
            float t = Math.min(Math.max(elapsedMs / duration, 0f), 1f);
            float factor;

            if (blackhole$launch) {
                float c1 = 1.70158f, c3 = c1 + 1f;
                float u = t - 1f;
                float eb = 1f + c3 * u * u * u + c1 * u * u;

                float fade = Math.min(t / 0.35f, 1f);
                factor = fade * fade * (3f - 2f * fade);

                float cx = getX() + getWidth() * 0.5f;
                float cy = getY() + getHeight() * 0.5f;
                float s = LAUNCH_START_SCALE + (1f - LAUNCH_START_SCALE) * eb;

                graphics.pose().translate(cx, cy, 0f);
                graphics.pose().scale(s, s, 1f);
                graphics.pose().translate(-cx, -cy, 0f);
            } else {
                factor = 1f - (1f - t) * (1f - t) * (1f - t);
                graphics.pose().translate(0f, (1f - factor) * SLIDE_PX, 0f);
            }

            alpha = blackhole$savedAlpha * factor;
        }

        float idle = IdleScreensaver.amount();
        if (idle > 0.002f) {
            alpha = alpha * (1f - idle);
            graphics.pose().translate(0f, -idle * 8f, 0f);
        }

        SpriteContext.widgetAlpha = alpha;

        if (reveal) {
            float p = (elapsedMs - TEXT_DELAY_MS) / TEXT_MS;
            if (p < 1f) {
                blackhole$origMessage = getMessage();
                setMessage(blackhole$scramble(blackhole$origMessage, Math.max(p, 0f)));
                blackhole$msgSwapped = true;
            }
        }
    }

    @Unique
    private void blackhole$end(GuiGraphics graphics) {
        SpriteContext.moddedWidget = false;
        SpriteContext.widgetId = 0;
        SpriteContext.widgetActive = false;
        SpriteContext.widgetAlpha = 1f;

        if (blackhole$msgSwapped) {
            setMessage(blackhole$origMessage);
            blackhole$msgSwapped = false;
        }
        if (!blackhole$pushed) {
            return;
        }
        graphics.pose().popPose();
        alpha = blackhole$savedAlpha;
        blackhole$pushed = false;
    }

    @Inject(method = "playDownSound", at = @At("HEAD"), cancellable = true, require = 0)
    private void blackhole$glassClick(SoundManager soundManager, CallbackInfo ci) {
        if (ModSettings.glassSound() && !ScreenState.inExcludedScreen()) {
            ci.cancel();
            InterfaceSounds.click();
        }
    }
}
