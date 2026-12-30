package net.hizoid123.blackhole.client.animation;

public final class AnimationClock {
    public static final double WRAP_SECONDS = 16_740.0;
    public static final double MAX_FRAME_DELTA = 0.1;

    private long lastNanos = 0L;
    private boolean started = false;

    public double tick(double maxDelta) {
        return tick(System.nanoTime(), maxDelta);
    }

    public double tick(long nowNanos, double maxDelta) {
        if (!started) {
            started = true;
            lastNanos = nowNanos;
            return 0.0;
        }
        double dt = clamp((nowNanos - lastNanos) / 1_000_000_000.0, maxDelta);
        lastNanos = nowNanos;
        return dt;
    }

    public static double since(long nowNanos, long previousNanos, double maxDelta) {
        if (previousNanos == 0L) {
            return 0.0;
        }
        return clamp((nowNanos - previousNanos) / 1_000_000_000.0, maxDelta);
    }

    public static double clamp(double dtSeconds, double maxDelta) {
        if (dtSeconds < 0.0 || dtSeconds > maxDelta) {
            return 0.0;
        }
        return dtSeconds;
    }

    public static double wrap(double value, double period) {
        return value % period;
    }
}
