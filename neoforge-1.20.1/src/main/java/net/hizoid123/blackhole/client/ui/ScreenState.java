package net.hizoid123.blackhole.client.ui;

import net.hizoid123.blackhole.client.animation.IdleScreensaver;

import net.hizoid123.blackhole.client.config.ModSettings;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.GenericWaitingScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ScreenState {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final ArrayDeque<Screen> STACK = new ArrayDeque<>();
    private static final Set<String> LOGGED = new HashSet<>();

    private static Screen lastInit = null;
    private static Screen tracked = null;
    private static long trackedStart = 0L;
    private static long renderFrame = 0L;
    private static long holeFrame = -1L;

    private static final Map<Class<?>, Boolean> DEATH_CACHE = new HashMap<>();
    private static final Map<Class<?>, Boolean> LOADING_CACHE = new HashMap<>();

    private static final String[] LOADING_HINTS = {
            "Loading", "Receiving", "Progress", "Connect", "Waiting", "Downloading", "Message"
    };

    private ScreenState() {}

    public static void onScreenInit(Screen screen) {
        lastInit = screen;
        IdleScreensaver.touch();
        if (screen != tracked) {
            tracked = screen;
            trackedStart = System.nanoTime();
        }
        log(screen);
    }

    public static void beginScreenRender() {
        renderFrame++;
    }

    public static void markHoleBackground() {
        holeFrame = renderFrame;
    }

    public static boolean holeDrawnThisFrame() {
        return holeFrame == renderFrame;
    }

    public static void push(Screen screen) {
        if (STACK.size() > 8) {
            STACK.clear();
        }

        if (STACK.isEmpty() && screen != tracked) {
            tracked = screen;
            trackedStart = System.nanoTime();
        }
        STACK.push(screen);
        log(screen);
    }

    public static void pop() {
        if (!STACK.isEmpty()) {
            STACK.pop();
        }
    }

    private static void log(Screen screen) {
        if (ModSettings.logWidgets() && LOGGED.add(screen.getClass().getName())) {
            LOG.info("[blackhole] screen {} (container: {}, loading: {})", screen.getClass().getName(),
                    screen instanceof AbstractContainerScreen<?>, isLoadingLike(screen));
        }
    }

    public static Screen current() {
        Screen top = STACK.peek();
        return top != null ? top : lastInit;
    }

    public static float screenAgeMs() {
        return tracked == null ? 0f : (System.nanoTime() - trackedStart) / 1_000_000f;
    }

    public static boolean inExcludedScreen() {
        return isExcluded(current());
    }

    public static boolean inExcludedScreenStrict() {
        return isExcluded(STACK.peek());
    }

    private static boolean isExcluded(Screen screen) {
        return screen instanceof AbstractContainerScreen<?> && !ModSettings.styleContainerScreens();
    }

    public static boolean isDeath(Screen screen) {
        if (screen == null) {
            return false;
        }
        if (screen instanceof DeathScreen) {
            return true;
        }
        if (isVanilla(screen)) {
            return false;
        }
        return DEATH_CACHE.computeIfAbsent(screen.getClass(), c -> c.getSimpleName().contains("Death"));
    }

    public static float introDelayMs() {
        Screen s = current();
        return (s != null && isDeath(s) && ModSettings.deathEffect() && ModSettings.holeEnabled())
                ? 1600f / ModSettings.deathSpeed() : 0f;
    }

    public static boolean isLoadingLike(Screen screen) {
        if (screen == null) {
            return false;
        }
        if (isVanillaLoading(screen)) {
            return true;
        }
        if (isVanilla(screen)) {
            return false;
        }
        return LOADING_CACHE.computeIfAbsent(screen.getClass(), ScreenState::nameLooksLoading);
    }

    private static boolean isVanilla(Screen screen) {
        return screen.getClass().getName().startsWith("net.minecraft.");
    }

    private static boolean isVanillaLoading(Screen screen) {
        return screen instanceof LevelLoadingScreen
                || screen instanceof ProgressScreen
                || screen instanceof GenericWaitingScreen
                || screen instanceof ConnectScreen
                || screen instanceof GenericDirtMessageScreen;
    }

    private static boolean nameLooksLoading(Class<?> screenClass) {
        String name = screenClass.getSimpleName();
        for (String hint : LOADING_HINTS) {
            if (name.contains(hint)) {
                return true;
            }
        }
        return false;
    }
}
