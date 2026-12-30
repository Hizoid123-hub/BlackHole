package net.hizoid123.blackhole.client.animation;

import net.hizoid123.blackhole.client.ui.ScreenState;

import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.gui.screens.TitleScreen;
import org.lwjgl.glfw.GLFW;

public final class IdleScreensaver {
    private static final long KEY_POLL_NANOS = 50_000_000L;
    private static final double[] CX = new double[1];
    private static final double[] CY = new double[1];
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
        long window = GLFW.glfwGetCurrentContext();
        if (!enabled) {
            lastActivity = now;
        } else if (window != 0L) {
            GLFW.glfwGetCursorPos(window, CX, CY);
            boolean active = Double.isNaN(lastX) || Math.abs(CX[0] - lastX) > 0.5 || Math.abs(CY[0] - lastY) > 0.5;
            lastX = CX[0];
            lastY = CY[0];
            if (!active) {
                active = anyMouseButton(window);
            }
            if (!active && now - lastKeyPoll >= KEY_POLL_NANOS) {
                lastKeyPoll = now;
                active = anyKey(window);
            }
            if (active) {
                lastActivity = now;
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

    private static boolean anyMouseButton(long window) {
        for (int b = 0; b <= GLFW.GLFW_MOUSE_BUTTON_LAST; b++) {
            if (GLFW.glfwGetMouseButton(window, b) == GLFW.GLFW_PRESS) {
                return true;
            }
        }
        return false;
    }

    private static boolean anyKey(long window) {
        for (int k = GLFW.GLFW_KEY_SPACE; k <= GLFW.GLFW_KEY_LAST; k++) {
            if (GLFW.glfwGetKey(window, k) == GLFW.GLFW_PRESS) {
                return true;
            }
        }
        return false;
    }
}
