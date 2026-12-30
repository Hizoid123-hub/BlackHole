package net.hizoid123.blackhole.client.render.common;

public final class SmoothValue {
    public static final float RATE = 6.0f;
    public static final float SCALE_RATE = 9.0f;

    private float value;
    private boolean primed;

    public float to(float target, float dt) {
        return to(target, dt, RATE);
    }

    public float to(float target, float dt, float rate) {
        if (!primed) {
            primed = true;
            value = target;
            return value;
        }
        if (dt > 0f) {
            value += (target - value) * (1f - (float) Math.exp(-dt * rate));
            if (Math.abs(target - value) < 1e-4f) {
                value = target;
            }
        }
        return value;
    }

    public void reset() {
        primed = false;
    }
}
