#version 150

uniform mat4 SkyViewMat;
uniform mat4 SkyProjMat;

in vec3 Position;
in vec4 Color;

out vec4 vertexColor;
out vec2 screenUv;
out float aspect;
out vec3 skyDir;
out float skyTan;

void main() {
    gl_Position = vec4(Position.xy, 0.000001, 1.0);
    vertexColor = Color;
    screenUv = Position.xy * 0.5 + 0.5;
    aspect = abs(SkyProjMat[1][1] / SkyProjMat[0][0]);

    vec3 rowX = vec3(SkyProjMat[0][0], SkyProjMat[1][0], SkyProjMat[2][0]);
    vec3 rowY = vec3(SkyProjMat[0][1], SkyProjMat[1][1], SkyProjMat[2][1]);
    vec3 rowW = vec3(SkyProjMat[0][3], SkyProjMat[1][3], SkyProjMat[2][3]);
    vec3 viewDir = cross(rowX - Position.x * rowW, rowY - Position.y * rowW);
    if (viewDir.z > 0.0) {
        viewDir = -viewDir;
    }
    skyDir = transpose(mat3(SkyViewMat)) * viewDir;
    skyTan = abs(1.0 / SkyProjMat[1][1]);
}
