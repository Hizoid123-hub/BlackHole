#version 330
#extension GL_ARB_separate_shader_objects : require

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    mat4 TextureMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
};

layout(std140) uniform Projection {
    mat4 ProjMat;
};

layout(location = 0) in vec3 Position;
layout(location = 1) in vec4 Color;

layout(location = 0) out vec4 vertexColor;
layout(location = 1) out vec2 screenUv;
layout(location = 2) out float aspect;
layout(location = 3) out vec3 skyDir;
layout(location = 4) out float skyTan;

void main() {
    gl_Position = vec4(Position.xy, 0.000001, 1.0);
    vertexColor = Color;
    screenUv = Position.xy * 0.5 + 0.5;
    aspect = abs(ProjMat[1][1] / ProjMat[0][0]);

    vec3 rowX = vec3(ProjMat[0][0], ProjMat[1][0], ProjMat[2][0]);
    vec3 rowY = vec3(ProjMat[0][1], ProjMat[1][1], ProjMat[2][1]);
    vec3 rowW = vec3(ProjMat[0][3], ProjMat[1][3], ProjMat[2][3]);
    vec3 viewDir = cross(rowX - Position.x * rowW, rowY - Position.y * rowW);
    if (viewDir.z > 0.0) {
        viewDir = -viewDir;
    }
    skyDir = transpose(mat3(ModelViewMat)) * viewDir;
    skyTan = abs(1.0 / ProjMat[1][1]);
}
