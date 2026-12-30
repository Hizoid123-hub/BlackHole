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
            bypassField = Class.forName("net.irisshaders.iris.vertices.ImmediateState").getField("bypass");
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
            pipelineManager = iris.getMethod("getPipelineManager").invoke(null);
            getPipelineNullable = pipelineManager.getClass().getMethod("getPipelineNullable");
            irisPipelineClass = Class.forName("net.irisshaders.iris.pipeline.IrisRenderingPipeline");
            bindDefault = irisPipelineClass.getMethod("bindDefault");
        } catch (Throwable t) {
            api = null;
            isShaderPackInUse = null;
            bypassField = null;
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
            return Boolean.TRUE.equals(isShaderPackInUse.invoke(api));
        } catch (Throwable t) {
            api = null;
            isShaderPackInUse = null;
            return false;
        }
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
