#version 330
#extension GL_ARB_separate_shader_objects : require

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    mat4 TextureMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
};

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
    vec4 Extra;
#ifdef SKY_MODE
    vec4 Sky;
    vec4 Sky2;
    vec4 Sky3;
#endif
};

layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 screenUv;
layout(location = 2) in float aspect;
#ifdef SKY_MODE
layout(location = 3) in vec3 skyDir;
layout(location = 4) in float skyTan;
#endif
layout(location = 0) out vec4 fragColor;

#ifndef BLACK_HOLE_QUALITY
#define BLACK_HOLE_QUALITY 4
#endif

#if BLACK_HOLE_QUALITY == 0
    #define TRACE_STEPS 120
    #define STEP_CURV 0.1667
    #define NOISE_LEVELS 1
#elif BLACK_HOLE_QUALITY == 1
    #define TRACE_STEPS 170
    #define STEP_CURV 0.125
    #define NOISE_LEVELS 2
#elif BLACK_HOLE_QUALITY == 2
    #define TRACE_STEPS 220
    #define STEP_CURV 0.10
    #define NOISE_LEVELS 2
#elif BLACK_HOLE_QUALITY == 3
    #define TRACE_STEPS 260
    #define STEP_CURV 0.0833
    #define NOISE_LEVELS 3
#elif BLACK_HOLE_QUALITY == 4
    #define TRACE_STEPS 300
    #define STEP_CURV 0.0625
    #define NOISE_LEVELS 3
#elif BLACK_HOLE_QUALITY == 5
    #define TRACE_STEPS 380
    #define STEP_CURV 0.05
    #define NOISE_LEVELS 4
#else
    #define TRACE_STEPS 520
    #define STEP_CURV 0.0375
    #define NOISE_LEVELS 4
#endif

#if BLACK_HOLE_QUALITY >= 6
    #define SAMPLES 2
#else
    #define SAMPLES 1
#endif

#if BLACK_HOLE_QUALITY <= 1
    #define SMOKE_OCTAVES 3
#elif BLACK_HOLE_QUALITY <= 3
    #define SMOKE_OCTAVES 4
#elif BLACK_HOLE_QUALITY == 4
    #define SMOKE_OCTAVES 5
#else
    #define SMOKE_OCTAVES 6
#endif

const float EVENT_HORIZON = 1.0;

const float DISK_INNER  = 2.6;
const float DISK_OUTER  = 12.0;
const float DISK_HEIGHT = 0.23;

const float STEP_SIZE   = 0.10;
const float STEP_MAX    = 2.5;
const float STEP_MARGIN = 0.7;




#define GAS_FLOW_PERIOD 12.0
#define ANIM_RATE 1.0471976
#define SLOW_RATE 0.10471976

#ifdef SKY_MODE
const vec3  CAMERA_POS = vec3(19.96, 7.74, 23.78);
const float FLARE_SCALE = 2.9;
#else
const vec3  CAMERA_POS = vec3(7.2, 0.95, 9.2);
const float FLARE_SCALE = 1.0;
#endif
const float FOV_SCALE  = 0.90;

const float AA_SCALE = 0.6;

float g_pixelAngle = 0.001;

float g_intro = 1.0;

float g_hole = 0.0;
float g_trans = 1.0;

vec4 permute(vec4 x) {
    return mod(((x * 34.0) + 1.0) * x, 289.0);
}

vec4 taylorInvSqrt(vec4 r) {
    return 1.79284291400159 - 0.85373472095314 * r;
}

float snoise(vec3 v) {
    const vec2 C = vec2(1.0 / 6.0, 1.0 / 3.0);
    const vec4 D = vec4(0.0, 0.5, 1.0, 2.0);
    vec3 i = floor(v + dot(v, C.yyy));
    vec3 x0 = v - i + dot(i, C.xxx);
    vec3 g = step(x0.yzx, x0.xyz);
    vec3 l = 1.0 - g;
    vec3 i1 = min(g.xyz, l.zxy);
    vec3 i2 = max(g.xyz, l.zxy);
    vec3 x1 = x0 - i1 + C.xxx;
    vec3 x2 = x0 - i2 + 2.0 * C.xxx;
    vec3 x3 = x0 - 1.0 + 3.0 * C.xxx;
    i = mod(i, 289.0);
    vec4 p = permute(permute(permute(i.z + vec4(0.0, i1.z, i2.z, 1.0)) + i.y + vec4(0.0, i1.y, i2.y, 1.0)) + i.x + vec4(0.0, i1.x, i2.x, 1.0));
    float n_ = 1.0 / 7.0;
    vec3 ns = n_ * D.wyz - D.xzx;
    vec4 j = p - 49.0 * floor(p * ns.z * ns.z);
    vec4 x_ = floor(j * ns.z);
    vec4 y_ = floor(j - 7.0 * x_);
    vec4 x = x_ * ns.x + ns.yyyy;
    vec4 y = y_ * ns.x + ns.yyyy;
    vec4 h = 1.0 - abs(x) - abs(y);
    vec4 b0 = vec4(x.xy, y.xy);
    vec4 b1 = vec4(x.zw, y.zw);
    vec4 s0 = floor(b0) * 2.0 + 1.0;
    vec4 s1 = floor(b1) * 2.0 + 1.0;
    vec4 sh = -step(h, vec4(0.0));
    vec4 a0 = b0.xzyw + s0.xzyw * sh.xxyy;
    vec4 a1 = b1.xzyw + s1.xzyw * sh.zzww;
    vec3 p0 = vec3(a0.xy, h.x);
    vec3 p1 = vec3(a0.zw, h.y);
    vec3 p2 = vec3(a1.xy, h.z);
    vec3 p3 = vec3(a1.zw, h.w);
    vec4 norm = taylorInvSqrt(vec4(dot(p0, p0), dot(p1, p1), dot(p2, p2), dot(p3, p3)));
    p0 *= norm.x;
    p1 *= norm.y;
    p2 *= norm.z;
    p3 *= norm.w;
    vec4 m = max(0.6 - vec4(dot(x0, x0), dot(x1, x1), dot(x2, x2), dot(x3, x3)), 0.0);
    m *= m;
    return 42.0 * dot(m * m, vec4(dot(p0, x0), dot(p1, x1), dot(p2, x2), dot(p3, x3)));
}

float hash31(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.yzx + 33.33);
    return fract((p.x + p.y) * p.z);
}

vec3 galaxy(vec3 direction) {
    direction = normalize(direction);
    vec3 cell = floor(direction * 700.0);
    float randomValue = hash31(cell);
    float star = smoothstep(0.9979, 1.0, randomValue);
#if BLACK_HOLE_QUALITY >= 2
    float dust = max(snoise(direction * 2.4), 0.0);
  #if BLACK_HOLE_QUALITY >= 5
    dust += 0.5 * max(snoise(direction * 6.3 + 3.7), 0.0);
  #endif
#else
    float dust = 0.0;
#endif
    vec3 result = vec3(0.0012, 0.0015, 0.0022);
    result += vec3(dust * 0.010);
    result += vec3(star * 0.72);
#if BLACK_HOLE_QUALITY >= 5
    float star2 = smoothstep(0.9965, 1.0, hash31(floor(direction * 1100.0) + 17.0));
    result += vec3(star2 * 0.22);
#endif
    return result;
}

vec3 acceleration(vec3 p, float r2, float h2, float time) {
    float invR  = inversesqrt(max(r2, 1e-6));
    float invR2 = invR * invR;
    float k = -1.5 * h2 * invR2 * invR2 * invR;

#if BLACK_HOLE_QUALITY >= 2
    if (r2 < 36.0) {
        float radius    = r2 * invR;
        float wave      = sin(time * ANIM_RATE - radius * 5.0);
        float influence = exp(-abs(radius - 2.0) * 1.55);
        k *= 1.0 + wave * influence * 0.028;
    }
#endif

    return k * p;
}

float fbmSmoke(vec3 p, float footprint) {
    float sum = 0.0;
    float norm = 0.0;
    float amp = 0.5;
    float freq = 2.25;
    for (int i = 0; i < SMOKE_OCTAVES; i++) {
        float w = 1.0 - smoothstep(0.35, 0.8, footprint * freq);
        sum += amp * w * snoise(p);
        norm += amp;
        p = p * 2.0 + vec3(3.7, 1.3, 5.1);
        amp *= 0.5;
        freq *= 2.0;
    }
    return 0.5 + 0.5 * sum / norm;
}







float diskPattern(float r3, float radius, float azimuth, float phi, float orbitalSpeed,
                  float localTime, float aaStreams, float aaN3, float aaN4) {
    float spin = localTime * orbitalSpeed;


    float a1 = azimuth + spin * 0.29411765;
    float c1 = 3.4 + phi * 1.6;
    float n1 = 0.5 + 0.5 * snoise(vec3(r3 * 0.65, c1 * cos(a1), c1 * sin(a1)));

#if NOISE_LEVELS >= 2
    float a2 = azimuth - spin * 0.19642857;
    float c2 = 8.4 + phi * 3.4;
    float n2 = 0.5 + 0.5 * snoise(vec3(r3 * 1.9, c2 * cos(a2), c2 * sin(a2)));
#else
    float n2 = 1.0;
#endif

#if NOISE_LEVELS >= 3
    float a3 = azimuth + spin * 0.12777778;
    float c3 = 18.0 + phi * 7.0;
    float n3 = 0.5 + 0.5 * snoise(vec3(r3 * 5.2, c3 * cos(a3), c3 * sin(a3)));
    n3 = mix(0.5, n3, aaN3);
#else
    float n3 = 1.0;
#endif

#if NOISE_LEVELS >= 4
    float a4 = azimuth - spin * 0.09117647;
    float c4 = 34.0 + phi * 13.0;
    float n4 = 0.5 + 0.5 * snoise(vec3(r3 * 11.0, c4 * cos(a4), c4 * sin(a4)));
    n4 = mix(0.5, n4, aaN4);
#else
    float n4 = 1.0;
#endif

    float gas = n1 * mix(0.38, 1.0, n2) * mix(0.62, 1.0, n3);
#if NOISE_LEVELS >= 4
    gas *= mix(0.76, 1.0, n4) * 1.14;
#endif

    float streams = 0.73 + 0.27 * sin(radius * 17.0 + n1 * 8.0 + n2 * 3.0) * aaStreams;
    return gas * streams;
}

vec4 dopplerBeam(vec3 position) {
    vec3 toCam = normalize(CAMERA_POS - position);
    vec3 vel = normalize(vec3(position.z, 0.0, -position.x));
    float d = dot(vel, toCam);
    float boost = clamp(1.0 + 0.34 * d, 0.5, 1.5);
    vec3 tint = mix(vec3(1.0, 0.76, 0.58), vec3(1.0), smoothstep(-0.8, 0.5, d));
    return vec4(tint, boost);
}

vec3 gasLayer(vec3 position, float radius, float density, float time, float rayY) {
    float footprint = length(position - CAMERA_POS) * g_pixelAngle
                    / max(abs(rayY), 0.05) * AA_SCALE;
    float aaStreams = 1.0 - smoothstep(0.09, 0.185, footprint);
    float aaN3      = 1.0 - smoothstep(0.05, 0.10, footprint);
    float aaN4      = 1.0 - smoothstep(0.025, 0.05, footprint);

    float lr = log2(radius);
    float r3 = length(position);
    float azimuth = atan(position.z, position.x);

    float s = position.y / r3;
    float phi = s * (1.0 + s * s * (1.0 / 6.0)) * 4.0;

    float orbitalSpeed = 1.15 * exp2(-0.65 * lr);

    float flowU = fract(time / GAS_FLOW_PERIOD);
    float flowWeight = flowU * flowU * (3.0 - 2.0 * flowU);
    float patternA = diskPattern(r3, radius, azimuth, phi, orbitalSpeed,
                                 flowU * GAS_FLOW_PERIOD, aaStreams, aaN3, aaN4);
    float patternB = diskPattern(r3, radius, azimuth, phi, orbitalSpeed,
                                 (flowU + 1.0) * GAS_FLOW_PERIOD, aaStreams, aaN3, aaN4);
    float pattern = mix(patternB, patternA, flowWeight);

    density *= exp2(-0.85 * lr);
    density *= 10.2;
    density *= pattern;

    float temperature = 1.0 - smoothstep(DISK_INNER, DISK_OUTER, radius);

    vec3 diskColor = mix(CoolColor.rgb, HotColor.rgb, pow(temperature, 0.52));
    vec4 dop = dopplerBeam(position);
    diskColor *= dop.rgb * dop.w;

    vec3 contrib = diskColor * density * 0.083 * Params.z;
#if BLACK_HOLE_QUALITY >= 2
    float emissionBrightness = dot(contrib, vec3(0.2126, 0.7152, 0.0722));
    float glow = smoothstep(0.035, 0.32, emissionBrightness);
    contrib += vec3(0.91, 0.94, 1.0) * glow * 0.035 * Params.y;
#endif
    return contrib;
}

vec4 smokeLayer(vec3 position, float radius, float density, float time, float rayY) {
    float smoothing = clamp(GlassFx.y, 0.0, 1.0);
    float smokeFootprint = length(position - CAMERA_POS) * g_pixelAngle
                         / max(abs(rayY), 0.05) * AA_SCALE * (1.0 + 3.0 * smoothing);
    float x = radius * 0.1;
    float att = 1.0 / (1.0 + 0.1 * x + x * x);
    float att2 = att * att;
    float phase = atan(position.z, position.x) + time * ANIM_RATE;
    vec3 q = vec3(radius * 2.25 + position.y * 5.0 * att2, cos(phase) * 5.0, sin(phase) * 5.0);
    float cloud = smoothstep(0.22 - 0.14 * smoothing, 0.85 + 0.12 * smoothing, fbmSmoke(q, smokeFootprint));
    float a = clamp(att * density * (0.35 + 0.9 * cloud) * 1.3, 0.0, 0.95);
    vec3 smokeColor = mix(CoolColor.rgb, HotColor.rgb, pow(att2, 0.6));
    vec4 dop = dopplerBeam(position);
    smokeColor *= dop.rgb * dop.w;
    vec3 emission = smokeColor * (0.3 + 1.2 * cloud) * 0.8 * Params.z;
    vec3 contrib = a * emission;
#if BLACK_HOLE_QUALITY >= 2
    float eb = dot(a * emission, vec3(0.2126, 0.7152, 0.0722));
    contrib += vec3(0.91, 0.94, 1.0) * smoothstep(0.03, 0.3, eb) * 0.03 * Params.y;
#endif
    return vec4(contrib, 1.0 - a);
}

void accretionDisk(vec3 position, float radius, float time, float rayY, inout vec3 color) {

    float density = 1.0 - length(position / vec3(DISK_OUTER, DISK_HEIGHT, DISK_OUTER));
    density = max(density, 0.0);

    float az = atan(position.z, position.x) + time * SLOW_RATE;
    float puff = 0.5 + 0.5 * snoise(vec3(radius * 0.45, 2.4 * cos(az), 2.4 * sin(az)));
    float warp = 0.5 + 0.5 * snoise(vec3(radius * 0.30 + 11.0, 2.0 * cos(az + 1.3), 2.0 * sin(az + 1.3)));
    float localHeight = DISK_HEIGHT * (0.58 + 0.34 * puff);
    float yRel = position.y - DISK_HEIGHT * 0.16 * (warp - 0.5);
    density *= 1.3 * pow(clamp(1.0 - abs(yRel) / localHeight, 0.0, 1.0), 1.35);
    density *= smoothstep(DISK_INNER, DISK_INNER + 0.42, radius);

    float spread = clamp((min(g_intro, Scene2.y) - 0.15) / 0.75, 0.0, 1.0);
    spread = 1.0 - pow(1.0 - spread, 3.0);
    density *= smoothstep(0.0, 4.0, spread * (DISK_OUTER + 4.0) - radius);

    if (density < 0.001) {
        return;
    }

    float smokeBlend = clamp(GlassFx.x, 0.0, 1.0);
    if (smokeBlend >= 0.999) {
        vec4 smoke = smokeLayer(position, radius, density, time, rayY);
        color += g_trans * smoke.rgb;
        g_trans *= smoke.a;
        return;
    }

    vec3 gas = gasLayer(position, radius, density, time, rayY);
    if (smokeBlend <= 0.001) {
        color += g_trans * gas;
        return;
    }

    vec4 smoke = smokeLayer(position, radius, density, time, rayY);
    color += g_trans * mix(gas, smoke.rgb, smokeBlend);
    g_trans *= mix(1.0, smoke.a, smokeBlend);
}

mat3 lookAt(vec3 origin, vec3 target, float roll) {
    vec3 forward = normalize(target - origin);
    vec3 right = normalize(cross(forward, vec3(0.0, 1.0, 0.0)));
    vec3 up = normalize(cross(right, forward));
    float c = cos(roll);
    float s = sin(roll);
    vec3 rolledRight = right * c + up * s;
    vec3 rolledUp = -right * s + up * c;
    return mat3(rolledRight, rolledUp, forward);
}

vec3 trace(vec3 position, vec3 direction, float time) {

    vec3 color = vec3(0.0);
    g_trans = 1.0;

    vec3 velocity = direction;
    vec3 hv = cross(position, velocity);
    float h2 = dot(hv, hv);
    float curvK = STEP_CURV * inversesqrt(max(h2, 1e-8));

    float r2 = dot(position, position);
    vec3 accel = acceleration(position, r2, h2, time);

    bool swallowed = false;

    for (int i = 0; i < TRACE_STEPS; i++) {

        if (r2 < EVENT_HORIZON * EVENT_HORIZON) {
            swallowed = true;
            break;
        }

        if (r2 > 900.0 && dot(position, velocity) > 0.0) {
            break;
        }

        float rho = length(position.xz);
        float away = max(
            max(abs(position.y) - DISK_HEIGHT, max(rho - DISK_OUTER, DISK_INNER - rho)),
            0.0);

        float dt = max(
            STEP_SIZE,
            min(min(r2 * curvK, STEP_MAX), STEP_MARGIN * away));

        if (away <= 0.0) {
            accretionDisk(position, rho, time, velocity.y, color);
            if (g_trans < 0.02) {
                break;
            }
        }

        position += velocity * dt + (0.5 * dt * dt) * accel;
        r2 = dot(position, position);
        vec3 accelNew = acceleration(position, r2, h2, time);
        velocity += (0.5 * dt) * (accel + accelNew);
        accel = accelNew;
    }

#ifndef SKY_MODE
    if (!swallowed) {
        color += galaxy(normalize(velocity)) * g_trans;
    }
#endif

    g_hole = swallowed ? 1.0 : 0.0;
    return color;
}

vec3 aces(vec3 x) {
    const float a = 2.51;
    const float b = 0.03;
    const float c = 2.43;
    const float d = 0.59;
    const float e = 0.14;
    return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
}

float bayer4(vec2 cell) {
    const float m[16] = float[16](
         0.0,  8.0,  2.0, 10.0,
        12.0,  4.0, 14.0,  6.0,
         3.0, 11.0,  1.0,  9.0,
        15.0,  7.0, 13.0,  5.0);
    ivec2 i = ivec2(mod(cell, 4.0));
    return (m[i.y * 4 + i.x] + 0.5) / 16.0;
}

void main() {
    g_intro = clamp(Params.w, 0.0, 1.0);
    float zoomT = clamp(g_intro / 0.7, 0.0, 1.0);
    zoomT = 1.0 - pow(1.0 - zoomT, 3.0);
    float introZoom = mix(0.12, 1.0, zoomT);
    float sceneScale = max(Scene.y, 0.05);
    float zoom = introZoom * sceneScale;

    bool pixelate = Pixel.w > 0.5 && Pixel.x > 1.0;
    float block = pixelate ? Pixel.x : 1.0;
    vec2 dUv = vec2(dFdx(screenUv.x), dFdy(screenUv.y));
    vec2 sUv = screenUv;

#ifdef SKY_MODE
    float skyShrink = 2.0 / max(Sky.w, 0.05);
    float pixTan = fwidth(screenUv.y) * 2.0 * skyTan;
    g_pixelAngle = pixTan * skyShrink * block;
    vec3 skyDx = dFdx(skyDir);
    vec3 skyDy = dFdy(skyDir);
    vec2 pxOff = vec2(0.0);
    if (pixelate) {
        pxOff = (floor(gl_FragCoord.xy / block) + 0.5) * block - gl_FragCoord.xy;
    }
#else
    if (pixelate) {
        vec2 cell = floor(gl_FragCoord.xy / block);
        sUv = screenUv + ((cell + 0.5) * block - gl_FragCoord.xy) * dUv;
    }
    g_pixelAngle = fwidth(screenUv.y) * FOV_SCALE / zoom * block;
#endif

#ifdef SKY_MODE
    vec3 cameraTarget = vec3(0.0);
#else
    vec3 cameraTarget = vec3(1.8, 0.10, -0.45);
#endif
    float cameraRoll = radians(-30.0) * (1.0 - Scene2.x);
    mat3 view = lookAt(CAMERA_POS, cameraTarget, cameraRoll);
    vec3 toHole = normalize(-CAMERA_POS) * view;
    vec2 holeUv = vec2(-toHole.x, toHole.y) / (toHole.z * FOV_SCALE);
    vec2 zoomCenter = mix(vec2(-0.31, 0.015), holeUv, Scene.x);

#ifdef SKY_MODE
    float time = Sky2.x;
    vec3 sdir = normalize(skyDir + skyDx * pxOff.x + skyDy * pxOff.y);
    vec3 holeDir = normalize(Sky.xyz);
    float cz = dot(sdir, holeDir);
    vec3 upRef = abs(holeDir.y) > 0.98 ? vec3(1.0, 0.0, 0.0) : vec3(0.0, 1.0, 0.0);
    vec3 skyRight = normalize(cross(holeDir, upRef));
    vec3 skyUp = cross(skyRight, holeDir);
    vec2 tang = vec2(dot(sdir, skyRight), dot(sdir, skyUp)) / max(cz, 0.001);
    float tangLen = length(tang) * skyShrink;
    if (cz <= 0.05 || tangLen > 0.8) {
        discard;
    }
#else
    vec3 tb = floor(vertexColor.rgb * 255.0 + 0.5);
    float time = (tb.r * 65536.0 + tb.g * 256.0 + tb.b) * 0.001;
#endif

    vec3 color = vec3(0.0);
    float holeSum = 0.0;
    vec2 uv = vec2(0.0);
    for (int si = 0; si < SAMPLES; si++) {
        vec2 off = SAMPLES > 1 ? (si == 0 ? vec2(-0.25, -0.25) : vec2(0.25, 0.25)) : vec2(0.0);
#ifdef SKY_MODE
        uv = holeUv + (tang + off * pixTan * block) * (skyShrink / FOV_SCALE);
#else
        uv = sUv + off * dUv * block - 0.5;
        uv.x *= aspect;
        uv += holeUv * Scene.x;
        uv = holeUv + (uv - holeUv) / sceneScale;
        uv = zoomCenter + (uv - zoomCenter) / introZoom;
        uv += Extra.xy;
#endif

        vec3 direction = normalize(vec3(-uv.x * FOV_SCALE, uv.y * FOV_SCALE, 1.0));
        direction = view * direction;
        color += trace(CAMERA_POS, direction, time);
        holeSum += g_hole;
    }
    color /= float(SAMPLES);
    g_hole = holeSum / float(SAMPLES);

#if BLACK_HOLE_QUALITY >= 1
#ifdef SKY_MODE
    vec2 bhScreen = holeUv;
#else
    vec2 bhScreen = vec2(-0.31, 0.015);
#endif
    vec2 flareD = (uv - bhScreen) * FLARE_SCALE;
    float bhDistance = length(flareD);

    float hotGlow = exp(-bhDistance * 24.0);
    color += vec3(hotGlow * 0.20 * Params.y);

#endif

#if BLACK_HOLE_QUALITY >= 3
#ifndef SKY_MODE
    vec2 flareAxis = -vec2(-0.31, 0.015);
    vec2 ghostPosition = vec2(-0.31, 0.015) + flareAxis * 1.45;
    float ringDistance = abs(length(uv - ghostPosition) - 0.05);
    float ghost = exp(-ringDistance * 70.0);
    color += vec3(0.72, 0.78, 0.87) * ghost * 0.025 * Params.y;
#endif
#endif

    float appear = smoothstep(0.0, 0.25, g_intro);
    float flash = exp(-pow((g_intro - 0.30) / 0.10, 2.0));
    color += vec3(0.9, 0.95, 1.0) * flash * exp(-length(uv - zoomCenter - Extra.xy) * 6.0) * 0.5;

    color *= Params.x * appear * Scene2.z * (1.0 + Scene.z);
#ifdef SKY_MODE
    color *= Sky3.x;
    color *= mix(vec3(1.0), vec3(1.18, 0.82, 0.60), clamp(Sky3.w, 0.0, 1.0));
#endif

    float revealR = Scene2.w;
    if (revealR < 0.999) {
        vec2 rq = vec2((screenUv.x - 0.5) * aspect, screenUv.y - 0.5);
        float rMax = length(vec2(aspect * 0.5, 0.5));
        float rEdge = revealR * rMax * 1.2;
        color *= 1.0 - smoothstep(rEdge - 0.18 * rMax, rEdge, length(rq));
    }

    color = aces(color);

    color = pow(color, vec3(1.0 / 2.2));
#ifdef SKY_MODE
    float skyLuma = dot(color, vec3(0.299, 0.587, 0.114));
    color = mix(vec3(skyLuma), color, Sky3.y);
#endif

#ifndef SKY_MODE
    float vignette = screenUv.x * screenUv.y * (1.0 - screenUv.x) * (1.0 - screenUv.y);
    vignette = pow(vignette * 16.0, 0.12);
    color *= mix(0.78, 1.0, vignette);
#endif

#ifdef SKY_MODE
    bool quantize = Sky2.z > 0.5;
#else
    bool quantize = Extra.z > 0.5;
#endif
    if (quantize) {
        float levels = max(Pixel.y, 2.0) - 1.0;
        float thr = bayer4(floor(gl_FragCoord.xy / block));
        color = floor(color * levels + mix(vec3(0.5), vec3(thr), Pixel.z)) / levels;
    }

#ifdef SKY_MODE
    float skyFade = Sky2.y;
    color *= skyFade;
    float peak = max(color.r, max(color.g, color.b));
    float skyCover = max(g_hole, clamp(peak * 1.6, 0.0, 1.0));
    float edgeFade = 1.0 - smoothstep(0.55, 0.8, tangLen);
    fragColor = vec4(color / max(skyCover, 0.001), skyCover * skyFade * edgeFade);
#else
    float alphaOut = 1.0;
    float cover = clamp(Scene.w, 0.0, 1.0);
    if (cover < 0.999) {
        vec2 q = vec2((screenUv.x - 0.5) * aspect, screenUv.y - 0.5);
        float maxR = length(vec2(aspect * 0.5, 0.5));
        float rc = cover * maxR * 1.15;
        float swallow = 1.0 - smoothstep(rc - 0.15 * maxR, rc + 0.05 * maxR, length(q));
        float glowA = clamp(dot(color, vec3(0.3, 0.6, 0.1)) * 1.5, 0.0, 0.85) * appear;
        alphaOut = max(max(swallow, g_hole * appear), glowA);
    }

    fragColor = vec4(color, alphaOut * vertexColor.a);
#endif
}
