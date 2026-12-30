package net.hizoid123.blackhole.client.render.common;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.system.MemoryStack;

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
            buffer = RenderSystem.getDevice().createBuffer(() -> label, 136, (long) byteSize);
            slice = buffer.slice(0L, (long) byteSize);
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            Std140Builder builder = Std140Builder.onStack(stack, byteSize);
            fill.accept(builder);
            ByteBuffer data = builder.get();
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(buffer.slice(), data);
        }
    }

    public GpuBufferSlice slice() {
        return slice;
    }
}
