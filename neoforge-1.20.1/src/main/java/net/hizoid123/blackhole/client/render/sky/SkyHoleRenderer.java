package net.hizoid123.blackhole.client.render.sky;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.hizoid123.blackhole.client.animation.AnimationClock;
import net.hizoid123.blackhole.client.config.ModSettings;
import net.hizoid123.blackhole.client.render.common.SmoothValue;
import net.hizoid123.blackhole.client.render.common.IrisCompatibility;
import net.hizoid123.blackhole.client.render.common.QuadRenderer;
import net.hizoid123.blackhole.client.render.common.ShaderManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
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
    private static boolean hasPending = false;
    private static final Matrix4f PENDING_VIEW = new Matrix4f();
    private static final Matrix4f PENDING_PROJECTION = new Matrix4f();
    private static final Vector3f PENDING_DIR = new Vector3f();
    private static float pendingSize = 1f;
    private static float pendingAlpha = 1f;
    private static float pendingNight = 1f;
    private static float pendingSunset = 0f;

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

    public static void render(PoseStack poseStack, Matrix4f projection, float partialTick, Camera camera) {
        if (failed || !ModSettings.skyEnabled()) {
            diag(failed ? "failed earlier" : "turned off in the config", 0f, 0f);
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            return;
        }
        if (level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) {
            diag("not a normal sky dimension", 0f, 0f);
            return;
        }
        FogType fluid = camera.getFluidInCamera();
        if (fluid == FogType.POWDER_SNOW || fluid == FogType.LAVA) {
            diag("hidden by camera fog", 0f, 0f);
            return;
        }
        if (camera.getEntity() instanceof LivingEntity living
                && (living.hasEffect(MobEffects.BLINDNESS) || living.hasEffect(MobEffects.DARKNESS))) {
            diag("hidden by mob effect", 0f, 0f);
            return;
        }
        float rainLevel = level.getRainLevel(partialTick);
        float rainBrightness = 1f - rainLevel;
        float starBrightness = level.getStarBrightness(partialTick);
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
            float sunAngle = level.getTimeOfDay(partialTick) * 360.0f;
            Vector3f sun = sunDirection(sunAngle);
            float sunset = (float) Math.pow(1.0 - Math.min(Math.abs(sun.y), 1.0), 5.0);
            Vector3f dir = ModSettings.skyFollowSun() ? sun : direction(sunAngle, smoothDt);

            Matrix4f view = new Matrix4f(poseStack.last().pose());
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

            ShaderInstance shader = ShaderManager.skyHole(ModSettings.skyQuality());
            if (shader == null) {
                diag("shader unavailable", alpha, viewCos);
                return;
            }
            float night = Math.min(Math.max(starBrightness * 2f, 0f), 1f);
            hasPending = false;
            boolean iris = IrisCompatibility.shaderPackInUse();
            if (iris && !IrisCompatibility.hasBypass()) {
                PENDING_VIEW.set(view);
                PENDING_PROJECTION.set(projection);
                PENDING_DIR.set(dir);
                pendingSize = ModSettings.skySize();
                pendingAlpha = alpha;
                pendingNight = night;
                pendingSunset = sunset;
                hasPending = true;
                diag("deferred", alpha, viewCos);
                return;
            }
            draw(shader, view, projection, dir, ModSettings.skySize(), alpha, night, sunset, iris, false);
            diag("drawn", alpha, viewCos);
        } catch (Throwable t) {
            failed = true;
            LOG.warn("[blackhole] sky black hole disabled: {}", t.toString());
        }
    }

    public static void renderDeferred() {
        if (!hasPending) {
            return;
        }
        hasPending = false;
        try {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.getMainRenderTarget() != null) {
                minecraft.getMainRenderTarget().bindWrite(false);
            }
            ShaderInstance shader = ShaderManager.skyHole(ModSettings.skyQuality());
            if (shader != null) {
                draw(shader, PENDING_VIEW, PENDING_PROJECTION, PENDING_DIR, pendingSize,
                        pendingAlpha, pendingNight, pendingSunset, false, true);
            }
        } catch (Throwable t) {
            LOG.warn("[blackhole] deferred sky black hole failed: {}", t.toString());
        }
    }

    private static void draw(ShaderInstance shader, Matrix4f view, Matrix4f projection,
                             Vector3f dir, float size, float alpha, float night, float sunset, boolean iris, boolean deferred) {
        SkyHoleParams.apply(shader, dir.x, dir.y, dir.z, size, (float) seconds, alpha, night, sunset);
        Uniform skyView = shader.getUniform("SkyView");
        if (skyView != null) {
            skyView.set(view);
        }
        Uniform skyProj = shader.getUniform("SkyProj");
        if (skyProj != null) {
            skyProj.set(projection);
        }

        boolean bypass = iris && !deferred && IrisCompatibility.setBypass(true);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        try {
            if (iris && !deferred) {
                IrisCompatibility.bindDefaultTarget();
            }
            QuadRenderer.sky(shader);
        } finally {
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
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
