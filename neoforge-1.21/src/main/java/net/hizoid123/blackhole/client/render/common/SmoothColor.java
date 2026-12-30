package net.hizoid123.blackhole.client.render.common;

import org.joml.Vector4f;

public final class SmoothColor {
    private final SmoothValue r = new SmoothValue();
    private final SmoothValue g = new SmoothValue();
    private final SmoothValue b = new SmoothValue();
    private final Vector4f out = new Vector4f();

    public Vector4f to(float[] target, float gain, float alpha, float dt) {
        return out.set(
                r.to(target[0] * gain, dt),
                g.to(target[1] * gain, dt),
                b.to(target[2] * gain, dt),
                alpha);
    }

    public void reset() {
        r.reset();
        g.reset();
        b.reset();
    }
}
