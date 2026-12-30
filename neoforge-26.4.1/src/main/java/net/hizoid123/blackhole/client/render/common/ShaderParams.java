package net.hizoid123.blackhole.client.render.common;

import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.UniformType;

public final class ShaderParams {
    public static final String PARAMS_UNIFORM = "BlackHoleParams";
    public static final BindGroupLayout PARAMS_LAYOUT = BindGroupLayout.builder()
            .withUniform(PARAMS_UNIFORM, UniformType.UNIFORM_BUFFER)
            .build();

    private ShaderParams() {}
}
