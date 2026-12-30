#version 150

in vec3 Position;
in vec4 Color;

uniform mat4 SkyView;
uniform mat4 SkyProj;

out vec4 vertexColor;
out vec2 screenUv;
out float aspect;
out vec3 skyDir;
out float skyTan;

void main() {
    gl_Position = vec4(Position.xy, 0.000001, 1.0);
    vertexColor = Color;
    screenUv = Position.xy * 0.5 + 0.5;
    aspect = abs(SkyProj[1][1] / SkyProj[0][0]);

    vec3 rowX = vec3(SkyProj[0][0], SkyProj[1][0], SkyProj[2][0]);
    vec3 rowY = vec3(SkyProj[0][1], SkyProj[1][1], SkyProj[2][1]);
    vec3 rowW = vec3(SkyProj[0][3], SkyProj[1][3], SkyProj[2][3]);
    vec3 viewDir = cross(rowX - Position.x * rowW, rowY - Position.y * rowW);
    if (viewDir.z > 0.0) {
        viewDir = -viewDir;
    }
    skyDir = transpose(mat3(SkyView)) * viewDir;
    skyTan = abs(1.0 / SkyProj[1][1]);
}
