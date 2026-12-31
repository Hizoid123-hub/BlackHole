#version 330
#extension GL_ARB_separate_shader_objects : require

layout(std140) uniform BlackHoleParams {
    vec4 HotColor;
    vec4 CoolColor;
    vec4 Params;
    vec4 GlassTint;
    vec4 GlassShape;
    vec4 GlassShape2;
    vec4 Pixel;
    vec4 Scene;
    vec4 Scene2;
    vec4 GlassFx;
};

layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 screenUv;
layout(location = 2) in vec2 localUv;
layout(location = 3) in vec2 guiPos;
layout(location = 0) out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float sdRoundBox(vec2 p, vec2 halfSize, float r) {
    vec2 q = abs(p) - halfSize + r;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
}

void main() {
    bool haveParams = GlassShape2.w > 0.5;
    float roundness   = haveParams ? GlassShape.x : 1.0;
    float rimStrength = haveParams ? GlassShape.y : 1.0;
    float liquid      = haveParams ? GlassShape.z : 0.0;
    float t           = haveParams ? GlassShape.w : 0.0;
    float matte       = haveParams ? GlassShape2.x : 0.6;
    float gloss       = haveParams ? GlassShape2.y : 1.0;
    float edgeW       = haveParams ? GlassShape2.z : 1.0;

    vec3 c8 = floor(vertexColor.rgb * 255.0 + 0.5);
    vec3 bits = mod(c8, 2.0);
    vec3 tintRgb = floor(c8 * 0.5) / 127.0;
    float fill = (bits.x + 2.0 * bits.y + 4.0 * bits.z) / 7.0;
    float a8 = floor(vertexColor.a * 255.0 + 0.5);
    float boxy = mod(a8, 2.0);
    float strength = floor(a8 * 0.5) / 127.0 * 2.0;

    vec2 size = fwidth(guiPos) / max(fwidth(localUv), vec2(1e-6));
    size = max(size, vec2(2.0));

    vec2 halfSize = size * 0.5;
    float radius = min(size.x, size.y) * 0.5 * clamp(mix(roundness, min(roundness, 0.3), boxy), 0.0, 1.0);
#ifdef GLASS_SQUARE
    radius = 0.0;
#endif
    vec2 p = (localUv - 0.5) * size;

    float ang = atan(p.y, p.x);
    float w = t * 0.05235988;
    float wob = 0.5 + 0.5 * sin(ang * 3.0 + w * 46.0) * sin(ang * 2.0 - w * 32.0);
    float wobAmp = liquid * (0.30 + 1.1 * clamp(fill, 0.0, 1.0));

    float sd = sdRoundBox(p, halfSize, radius) + wob * wobAmp;
    float aa = max(fwidth(sd), 1e-3);
    float mask = 1.0 - smoothstep(-aa, 0.0, sd);
    if (mask <= 0.0) {
        discard;
    }

    vec2 e = vec2(0.5, 0.0);
    vec2 n = vec2(
        sdRoundBox(p + e.xy, halfSize, radius) - sdRoundBox(p - e.xy, halfSize, radius),
        sdRoundBox(p + e.yx, halfSize, radius) - sdRoundBox(p - e.yx, halfSize, radius));
    n = normalize(n + vec2(1e-6));

    float la = atan(-0.8, -0.6) + liquid * 0.55 * sin(w * 13.0);
    vec2 L = vec2(cos(la), sin(la));
    float depth = max(-sd, 0.0);

    float edge = 1.0 - smoothstep(0.0, 1.4 * edgeW, depth);
    float rimLit = pow(max(dot(n, L), 0.0), 1.5);
    float rimBounce = pow(max(dot(n, -L), 0.0), 2.0);
    float rim = edge * (0.22 + 0.90 * rimLit + 0.35 * rimBounce) * rimStrength;
    if (!haveParams) {
        rim = edge * 1.6;
    }

    float v = localUv.y;
    float body = mix(0.26, 0.14, v) * mix(0.45, 1.15, matte);
    float innerGlow = exp(-depth / max(size.y * 0.30, 1.0)) * 0.14 * mix(0.6, 1.1, matte);
    float sheen = (1.0 - smoothstep(0.0, 0.5, v)) * 0.09 * gloss * mix(1.3, 0.5, matte);

    float topLine = exp(-abs(localUv.y * size.y - 2.0) / 1.4)
                  * smoothstep(0.0, 0.12, localUv.x) * (1.0 - smoothstep(0.88, 1.0, localUv.x));
    float specLine = topLine * 0.30 * gloss * mix(1.0, 0.35, matte);

    float grain = (hash(floor(gl_FragCoord.xy)) - 0.5) * 0.07 * matte;

    float band = 1.0 - abs(fract(dot(localUv, vec2(0.65, -0.35)) - t * 0.10) - 0.5) * 2.0;
    band = smoothstep(0.82, 1.0, band);
    float sweep = band * 0.14 * liquid * (0.6 + fill);

    float ringD = clamp(size.y * 0.20, 2.5, 6.0);
    float ring = exp(-pow((depth - ringD) / 1.6, 2.0)) * (0.5 + 0.5 * sin(ang * 2.0 - w * 29.0)) * 0.12 * liquid;

    float caustic = 0.5 + 0.5 * sin(localUv.x * size.x * 0.08 + w * 25.0) * sin(localUv.y * size.y * 0.20 - w * 17.0);
    float caustics = caustic * 0.025 * liquid;

    vec3 iri = 0.5 + 0.5 * cos(vec3(0.0, 2.1, 4.2) + ang + w * 15.0);
    vec3 rimColor = mix(vec3(1.0), iri, 0.18 * min(liquid, 1.5));
    if (!haveParams) {
        rimColor = vec3(1.0, 0.25, 0.85);
    }

    float sat = max(max(tintRgb.r, tintRgb.g), tintRgb.b) - min(min(tintRgb.r, tintRgb.g), tintRgb.b);
    float luma = dot(tintRgb, vec3(0.299, 0.587, 0.114));
    float tintBoost = min(1.0 + 1.1 * sat + 0.6 * (1.0 - luma), 2.2);

    float a = body + innerGlow + sheen + specLine + grain + rim * 0.9 + fill * 0.55 + sweep + ring + caustics;
    a = clamp(max(a, 0.0) * tintBoost * strength, 0.0, 1.0) * mask;

    vec3 baseCol = tintRgb;
    vec3 hiCol = mix(tintRgb, vec3(1.0), 0.45) * rimColor;
    vec3 rgb = mix(baseCol, hiCol, clamp(rim + fill * 0.5 + sweep * 4.0 + ring * 3.0 + specLine, 0.0, 1.0));
    rgb += (hash(gl_FragCoord.xy) - 0.5) * 0.012;

    fragColor = vec4(rgb, a);
}
