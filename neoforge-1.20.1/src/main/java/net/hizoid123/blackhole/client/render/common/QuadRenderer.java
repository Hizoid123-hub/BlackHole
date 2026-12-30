package net.hizoid123.blackhole.client.render.common;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;

public final class QuadRenderer {
    private QuadRenderer() {}

    public static void guiColor(GuiGraphics graphics, ShaderInstance shader, float x1, float y1, float x2, float y2, int argb) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        Matrix4f matrix = graphics.pose().last().pose();
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        builder.vertex(matrix, x1, y1, 0f).color(r, g, b, a).endVertex();
        builder.vertex(matrix, x1, y2, 0f).color(r, g, b, a).endVertex();
        builder.vertex(matrix, x2, y2, 0f).color(r, g, b, a).endVertex();
        builder.vertex(matrix, x2, y1, 0f).color(r, g, b, a).endVertex();
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.enableDepthTest();
    }

    public static void guiGlass(GuiGraphics graphics, ShaderInstance shader, float x, float y, float w, float h, int argb) {
        RenderSystem.setShader(() -> shader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        Matrix4f matrix = graphics.pose().last().pose();
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        builder.vertex(matrix, x, y, 0f).color(r, g, b, a).uv(0f, 0f).endVertex();
        builder.vertex(matrix, x, y + h, 0f).color(r, g, b, a).uv(0f, 1f).endVertex();
        builder.vertex(matrix, x + w, y + h, 0f).color(r, g, b, a).uv(1f, 1f).endVertex();
        builder.vertex(matrix, x + w, y, 0f).color(r, g, b, a).uv(1f, 0f).endVertex();
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.enableDepthTest();
    }

    public static void sky(ShaderInstance shader) {
        RenderSystem.setShader(() -> shader);
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        Matrix4f matrix = new Matrix4f();
        builder.vertex(matrix, -1f, -1f, 0f).endVertex();
        builder.vertex(matrix, -1f, 1f, 0f).endVertex();
        builder.vertex(matrix, 1f, 1f, 0f).endVertex();
        builder.vertex(matrix, 1f, -1f, 0f).endVertex();
        BufferUploader.drawWithShader(builder.end());
    }
}
