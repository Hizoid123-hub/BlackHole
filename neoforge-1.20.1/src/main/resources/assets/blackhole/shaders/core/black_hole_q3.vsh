#version 150

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec4 vertexColor;
out vec2 screenUv;
out float aspect;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vertexColor = Color;

    screenUv = gl_Position.xy / gl_Position.w * 0.5 + 0.5;

    aspect = abs(ProjMat[1][1] / ProjMat[0][0]);
}
