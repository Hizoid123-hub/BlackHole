package net.hizoid123.blackhole.client.render.common;

import com.mojang.blaze3d.shaders.Uniform;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Vector4f;

import java.util.function.Consumer;

public final class Vec4UniformBuffer {
    private static final String[] BASE_NAMES = {
            "HotColor", "CoolColor", "Params", "GlassTint", "GlassShape", "GlassShape2",
            "Pixel", "Scene", "Scene2", "GlassFx", "Extra"
    };
    private static final String[] SKY_NAMES = {
            "HotColor", "CoolColor", "Params", "GlassTint", "GlassShape", "GlassShape2",
            "Pixel", "Scene", "Scene2", "GlassFx", "Extra", "Sky", "Sky2", "Sky3"
    };

    private final String label;
    private final String[] names;
    private final float[] data;
    private int cursor = 0;
    private boolean ready = false;

    public Vec4UniformBuffer(String label, int vec4Count) {
        this.label = label;
        this.names = vec4Count > BASE_NAMES.length ? SKY_NAMES : BASE_NAMES;
        this.data = new float[vec4Count * 4];
    }

    public void write(Consumer<Vec4UniformBuffer> fill) {
        cursor = 0;
        fill.accept(this);
        ready = true;
    }

    public Vec4UniformBuffer putVec4(Vector4f v) {
        return put(v.x, v.y, v.z, v.w);
    }

    public Vec4UniformBuffer put(float x, float y, float z, float w) {
        if (cursor + 4 <= data.length) {
            data[cursor] = x;
            data[cursor + 1] = y;
            data[cursor + 2] = z;
            data[cursor + 3] = w;
        }
        cursor += 4;
        return this;
    }

    public boolean ready() {
        return ready;
    }

    public String label() {
        return label;
    }

    public void upload(ShaderInstance shader) {
        if (shader == null || !ready) {
            return;
        }
        for (int i = 0; i < names.length && (i + 1) * 4 <= data.length; i++) {
            Uniform uniform = shader.getUniform(names[i]);
            if (uniform != null) {
                int o = i * 4;
                uniform.set(data[o], data[o + 1], data[o + 2], data[o + 3]);
            }
        }
    }
}
