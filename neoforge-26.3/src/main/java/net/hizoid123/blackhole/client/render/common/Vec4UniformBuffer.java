package net.hizoid123.blackhole.client.render.common;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

import java.nio.ByteBuffer;
import java.util.function.Consumer;

public final class Vec4UniformBuffer {
    private final String label;
    private final int byteSize;
    private GpuBuffer buffer;
    private GpuBufferSlice slice;

    public Vec4UniformBuffer(String label, int vec4Count) {
        this.label = label;
        this.byteSize = vec4Count * 16;
    }

    public void write(Consumer<Std140Builder> fill) {
        if (buffer == null) {
            buffer = RenderSystem.getDevice().createBuffer(() -> label,
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, (long) byteSize);
            slice = buffer.slice(0L, (long) byteSize);
        }
        try (GpuBufferSlice.MappedView view = buffer.map(false, true)) {
            ByteBuffer data = view.data();
            data.clear();
            Std140Builder builder = Std140Builder.intoBuffer(data);
            fill.accept(builder);
        }
    }

    public GpuBufferSlice slice() {
        return slice;
    }
}
