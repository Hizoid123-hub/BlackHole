package net.hizoid123.blackhole.client.render.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.hizoid123.blackhole.client.animation.AnimationClock;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.common.SmoothValue;
import net.hizoid123.blackhole.client.render.common.IrisCompatibility;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.OptionalDouble;
import java.util.OptionalInt;

public final class SkyHoleRenderer {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final double MAX_SKY_DELTA = 1.0;
    private static final double TIME_SCALE = 3.0;
    private static final AnimationClock CLOCK = new AnimationClock();
    private static final Vector4f WHITE = new Vector4f(1f, 1f, 1f, 1f);
    private static final Vector3f ZERO_OFFSET = new Vector3f(0f, 0f, 0f);

    private static GpuBuffer quad;
    private static double seconds = 0.0;
    private static boolean failed = false;
    private static long lastDiag = 0L;
    private static final SmoothValue SMOOTH_AZ = new SmoothValue();
    private static final SmoothValue SMOOTH_EL = new SmoothValue();
    private static final SmoothValue SMOOTH_OPACITY = new SmoothValue();
    private static long lastSmoothNanos = 0L;

    private SkyHoleRenderer() {}

    private static void diag(String what, float alpha, float viewCos) {
        if (!ModSettings.logWidgets()) {
            return;
        }
        long now = System.nanoTime();
        if (now - lastDiag < 3_000_000_000L) {
            return;
        }
        lastDiag = now;
        LOG.info("[blackhole] sky: {} (alpha {}, view cos {}, quality {})", what, alpha, viewCos, ModSettings.skyQuality());
    }

    public static void render(RenderTarget target, float sunAngle, float starAngle, float starBrightness, float rainBrightness) {
        if (failed || !ModSettings.skyEnabled()) {
            diag(failed ? "failed earlier" : "turned off in the config", 0f, 0f);
            return;
        }
        long smoothNow = System.nanoTime();
        float smoothDt = lastSmoothNanos == 0L || smoothNow - lastSmoothNanos > 1_000_000_000L
                ? 0f : (float) Math.min((smoothNow - lastSmoothNanos) / 1_000_000_000.0, 0.1);
        lastSmoothNanos = smoothNow;
        float alpha = visibility(starBrightness, rainBrightness, smoothDt);
        if (alpha <= 0.003f) {
            diag("hidden by the time of day or rain", alpha, 0f);
            return;
        }
        try {
            Vector3f sun = sunDirection(sunAngle);
            float sunset = (float) Math.pow(1.0 - Math.min(Math.abs(sun.y), 1.0), 5.0);
            Vector3f dir = ModSettings.skyFollowSun() ? sun : direction(starAngle, smoothDt);

            Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix());
            Vector4f viewDir = new Vector4f(dir.x, dir.y, dir.z, 0f);
            view.transform(viewDir);
            float length = (float) Math.sqrt(viewDir.x * viewDir.x + viewDir.y * viewDir.y + viewDir.z * viewDir.z);
            float viewCos = length < 1e-4f ? -1f : -viewDir.z / length;
            if (viewCos < -0.2f) {
                diag("the hole is behind the camera", alpha, viewCos);
                return;
            }

            double dt = CLOCK.tick(MAX_SKY_DELTA);
            seconds = AnimationClock.wrap(seconds + dt * ModSettings.skySpeed() * TIME_SCALE, AnimationClock.WRAP_SECONDS);
            ensureQuad();

            float night = Math.min(Math.max(starBrightness * 2f, 0f), 1f);
            draw(target, SkyHolePipelines.SKY_HOLE[ModSettings.skyQuality()], view, dir,
                    ModSettings.skySize(), alpha, night, sunset, IrisCompatibility.shaderPackInUse());
            diag("drawn", alpha, viewCos);
        } catch (Throwable t) {
            failed = true;
            LOG.warn("[blackhole] sky black hole disabled: {}", t.toString());
        }
    }

    private static void draw(RenderTarget target, RenderPipeline pipeline, Matrix4f view,
                             Vector3f dir, float size, float alpha, float night, float sunset, boolean iris) {
        SkyHoleParams.write(dir.x, dir.y, dir.z, size, (float) seconds, alpha, night, sunset);
        GpuBufferSlice dynamic = RenderSystem.getDynamicUniforms().writeTransform(view, WHITE, ZERO_OFFSET, new Matrix4f());
        GpuTextureView color = target.getColorTextureView();
        GpuTextureView depth = target.getDepthTextureView();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer indexBuffer = indices.getBuffer(6);

        boolean bypass = iris && IrisCompatibility.setBypass(true);
        try {
            try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                    .createRenderPass(() -> "Sky black hole", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                if (iris) {
                    IrisCompatibility.bindDefaultTarget();
                }
                pass.setPipeline(pipeline);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", dynamic);
                pass.setUniform(ShaderParams.PARAMS_UNIFORM, SkyHoleParams.slice());
                pass.setVertexBuffer(0, quad);
                pass.setIndexBuffer(indexBuffer, indices.type());
                pass.drawIndexed(0, 0, 6, 1);
            }
        } finally {
            if (bypass) {
                IrisCompatibility.setBypass(false);
            }
        }
    }

    private static Vector3f direction(float starAngle, float dt) {
        float az = (float) Math.toRadians(SMOOTH_AZ.to(ModSettings.skyAzimuth(), dt));
        float el = (float) Math.toRadians(SMOOTH_EL.to(ModSettings.skyElevation(), dt));
        float cosEl = (float) Math.cos(el);
        Vector3f d = new Vector3f((float) Math.sin(az) * cosEl, (float) Math.sin(el), -(float) Math.cos(az) * cosEl);
        if (ModSettings.skyRotateWithSky()) {
            new Matrix3f().rotateY(-(float) (Math.PI / 2.0)).rotateX(starAngle).transform(d);
        }
        return d.normalize();
    }

    private static Vector3f sunDirection(float sunAngle) {
        Vector3f d = new Vector3f(0f, 0f, 1f);
        new Matrix3f().rotateY(-(float) (Math.PI / 2.0)).rotateX(sunAngle).transform(d);
        return d.normalize();
    }

    private static float visibility(float starBrightness, float rainBrightness, float dt) {
        float night = Math.min(Math.max(starBrightness * 2f, 0f), 1f);
        float base = switch (ModSettings.skyVisibility()) {
            case 1 -> night;
            case 3 -> 1f - night;
            default -> 1f;
        };
        if (ModSettings.skyHideInRain()) {
            base *= Math.min(Math.max(rainBrightness, 0f), 1f);
        }
        return base * SMOOTH_OPACITY.to(ModSettings.skyOpacity(), dt);
    }

    private static void ensureQuad() {
        if (quad != null) {
            return;
        }
        VertexFormat format = DefaultVertexFormat.POSITION_COLOR;
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(4 * format.getVertexSize())) {
            BufferBuilder builder = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, format);
            builder.addVertex(-1f, -1f, 0f).setColor(-1);
            builder.addVertex(1f, -1f, 0f).setColor(-1);
            builder.addVertex(1f, 1f, 0f).setColor(-1);
            builder.addVertex(-1f, 1f, 0f).setColor(-1);
            try (MeshData mesh = builder.buildOrThrow()) {
                quad = RenderSystem.getDevice().createBuffer(() -> "Sky black hole quad", 32, mesh.vertexBuffer());
            }
        }
    }
}
