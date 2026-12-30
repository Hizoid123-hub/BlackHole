package net.hizoid123.blackhole.client.animation;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.hizoid123.blackhole.client.mixin.MouseHandlerAccessor;
import net.hizoid123.blackhole.client.ui.ScreenState;

import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.TitleScreen;

public final class IdleScreensaver {
    private static final long KEY_POLL_NANOS = 50_000_000L;
    private static final int KEY_FIRST = 32;
    private static final int KEY_LAST = 348;
    private static final AnimationClock CLOCK = new AnimationClock();

    private static double lastX = Double.NaN;
    private static double lastY = Double.NaN;
    private static long lastActivity = System.nanoTime();
    private static long lastKeyPoll = 0L;
    private static float amount = 0f;

    private IdleScreensaver() {}

    public static void update() {
        long now = System.nanoTime();
        float dt = (float) CLOCK.tick(now, AnimationClock.MAX_FRAME_DELTA);

        boolean enabled = ModSettings.idleMode();
        if (!enabled) {
            lastActivity = now;
        } else {
            Minecraft mc = Minecraft.getInstance();
            MouseHandler mouse = mc.mouseHandler;
            if (mouse != null) {
                Window window = mc.getWindow();
                double x = mouse.getScaledXPos(window);
                double y = mouse.getScaledYPos(window);
                boolean active = Double.isNaN(lastX) || Math.abs(x - lastX) > 0.5 || Math.abs(y - lastY) > 0.5;
                lastX = x;
                lastY = y;
                if (!active) {
                    active = anyMouseButton(mouse);
                }
                if (!active && now - lastKeyPoll >= KEY_POLL_NANOS) {
                    lastKeyPoll = now;
                    active = anyKey();
                }
                if (active) {
                    lastActivity = now;
                }
            }
        }

        boolean want = enabled && (now - lastActivity) / 1_000_000_000.0 > ModSettings.idleDelaySeconds();
        amount += ((want ? 1f : 0f) - amount) * (1f - (float) Math.exp(-dt * (want ? 2.2f : 5f)));
        if (amount < 0.001f) {
            amount = 0f;
        }
    }

    public static void touch() {
        lastActivity = System.nanoTime();
    }

    public static float amount() {
        if (amount <= 0f || !(ScreenState.current() instanceof TitleScreen)) {
            return 0f;
        }
        return amount;
    }

    private static boolean anyMouseButton(MouseHandler mouse) {
        return ((MouseHandlerAccessor) mouse).blackhole$activeButton() != null;
    }

    private static boolean anyKey() {
        for (int k = KEY_FIRST; k <= KEY_LAST; k++) {
            if (InputConstants.isKeyDown(k)) {
                return true;
            }
        }
        return false;
    }
}
