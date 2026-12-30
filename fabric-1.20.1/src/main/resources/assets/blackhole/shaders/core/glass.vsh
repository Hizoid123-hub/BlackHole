#version 150

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out vec4 vertexColor;
out vec2 screenUv;
out vec2 localUv;
out vec2 guiPos;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vertexColor = Color;
    screenUv = gl_Position.xy / gl_Position.w * 0.5 + 0.5;
    localUv = UV0;
    guiPos = Position.xy;
}
