package net.hizoid123.blackhole.client.render.common;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class IrisCompatibility {
    private static boolean resolved = false;
    private static Object api = null;
    private static Method isShaderPackInUse = null;
    private static Field bypassField = null;
    private static Object pipelineManager = null;
    private static Method getPipelineNullable = null;
    private static Class<?> irisPipelineClass = null;
    private static Method bindDefault = null;
    private static boolean unknownAllowed = false;

    private IrisCompatibility() {}

    private static void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        try {
            Class<?> cls = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            api = cls.getMethod("getInstance").invoke(null);
            isShaderPackInUse = cls.getMethod("isShaderPackInUse");
        } catch (Throwable t) {
            api = null;
            isShaderPackInUse = null;
        }
        try {
            bypassField = Class.forName("net.irisshaders.iris.vertices.ImmediateState").getField("bypass");
        } catch (Throwable t) {
            bypassField = null;
        }
        try {
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            pipelineManager = iris.getMethod("getPipelineManager").invoke(null);
            getPipelineNullable = pipelineManager.getClass().getMethod("getPipelineNullable");
            irisPipelineClass = Class.forName("net.irisshaders.iris.pipeline.IrisRenderingPipeline");
            bindDefault = irisPipelineClass.getMethod("bindDefault");
        } catch (Throwable t) {
            pipelineManager = null;
            getPipelineNullable = null;
            irisPipelineClass = null;
            bindDefault = null;
        }
    }

    public static boolean shaderPackInUse() {
        resolve();
        if (api == null || isShaderPackInUse == null) {
            return false;
        }
        try {
            boolean inUse = Boolean.TRUE.equals(isShaderPackInUse.invoke(api));
            if (inUse) {
                ensureUnknownShadersAllowed();
            }
            return inUse;
        } catch (Throwable t) {
            api = null;
            isShaderPackInUse = null;
            return false;
        }
    }

    private static void ensureUnknownShadersAllowed() {
        if (unknownAllowed) {
            return;
        }
        unknownAllowed = true;
        try {
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            Object config = iris.getMethod("getIrisConfig").invoke(null);
            Method setUnknown = config.getClass().getMethod("setUnknown", boolean.class);
            setUnknown.invoke(config, true);
        } catch (Throwable t) {
        }
    }

    public static boolean hasBypass() {
        resolve();
        return bypassField != null;
    }

    public static boolean setBypass(boolean on) {
        if (bypassField == null) {
            return false;
        }
        try {
            bypassField.setBoolean(null, on);
            return true;
        } catch (Throwable t) {
            bypassField = null;
            return false;
        }
    }

    public static boolean bindDefaultTarget() {
        if (pipelineManager == null || getPipelineNullable == null || bindDefault == null) {
            return false;
        }
        try {
            Object pipeline = getPipelineNullable.invoke(pipelineManager);
            if (pipeline == null || !irisPipelineClass.isInstance(pipeline)) {
                return false;
            }
            bindDefault.invoke(pipeline);
            return true;
        } catch (Throwable t) {
            bindDefault = null;
            return false;
        }
    }
}
