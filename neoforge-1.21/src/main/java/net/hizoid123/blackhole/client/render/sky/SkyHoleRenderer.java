package net.hizoid123.blackhole.client.render.sky;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.hizoid123.blackhole.client.animation.AnimationClock;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.common.SmoothValue;
import net.hizoid123.blackhole.client.render.common.IrisCompatibility;
import net.hizoid123.blackhole.client.render.common.ShaderParams;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SkyHoleRenderer {
    private static final Logger LOG = LoggerFactory.getLogger("blackhole");
    private static final double MAX_SKY_DELTA = 1.0;
    private static final double TIME_SCALE = 3.0;
    private static final AnimationClock CLOCK = new AnimationClock();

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

    public static void render(Matrix4f view, Matrix4f projection, float sunAngle, float starAngle,
                              float starBrightness, float rainBrightness) {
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

            Vector4f viewDir = view.transform(new Vector4f(dir.x, dir.y, dir.z, 0f));
            float length = (float) Math.sqrt(viewDir.x * viewDir.x + viewDir.y * viewDir.y + viewDir.z * viewDir.z);
            float viewCos = length < 1e-4f ? -1f : -viewDir.z / length;
            if (viewCos < -0.2f) {
                diag("the hole is behind the camera", alpha, viewCos);
                return;
            }

            double dt = CLOCK.tick(MAX_SKY_DELTA);
            seconds = AnimationClock.wrap(seconds + dt * ModSettings.skySpeed() * TIME_SCALE, AnimationClock.WRAP_SECONDS);

            float night = Math.min(Math.max(starBrightness * 2f, 0f), 1f);
            draw(view, projection, dir, ModSettings.skySize(), alpha, night, sunset, IrisCompatibility.shaderPackInUse());
            diag("drawn", alpha, viewCos);
        } catch (Throwable t) {
            failed = true;
            LOG.warn("[blackhole] sky black hole disabled: {}", t.toString());
        }
    }

    private static void draw(Matrix4f view, Matrix4f projection, Vector3f dir, float size,
                             float alpha, float night, float sunset, boolean iris) {
        ShaderInstance shader = ShaderParams.sky(ModSettings.skyQuality());
        if (shader == null) {
            return;
        }
        SkyHoleParams.write(dir.x, dir.y, dir.z, size, (float) seconds, alpha, night, sunset);
        SkyHoleParams.buffer().upload(shader);
        Uniform viewUniform = shader.getUniform("SkyViewMat");
        if (viewUniform != null) {
            viewUniform.set(view);
        }
        Uniform projUniform = shader.getUniform("SkyProjMat");
        if (projUniform != null) {
            projUniform.set(projection);
        }

        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        builder.addVertex(-1f, -1f, 0f).setColor(-1);
        builder.addVertex(1f, -1f, 0f).setColor(-1);
        builder.addVertex(1f, 1f, 0f).setColor(-1);
        builder.addVertex(-1f, 1f, 0f).setColor(-1);
        MeshData mesh = builder.buildOrThrow();

        boolean bypass = iris && IrisCompatibility.setBypass(true);
        try {
            if (iris) {
                IrisCompatibility.bindDefaultTarget();
            }
            RenderSystem.setShader(() -> shader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            BufferUploader.drawWithShader(mesh);
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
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
}
