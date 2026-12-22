#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform float FlowPhase;

in vec2 texCoord0;
in vec3 skyDirection;

out vec4 fragColor;

// The painted sun sits eleven degrees above the southern horizon.
const vec3 SUN = vec3(0.0, 0.190809, 0.981627);
const vec3 SUN_UP = vec3(0.0, 0.981627, -0.190809);
const float PI = 3.14159265;
const float TWO_PI = 6.28318531;
const float INNER_EDGE = 0.095;
const float OUTER_EDGE = 1.28;

vec3 blendStrokes(vec3 sky, float radius, float angle) {
    float phase = fract(FlowPhase + 0.19 * sin(3.0 * angle) + 0.10 * sin(7.0 * angle));
    float travel = (0.15 + 0.14 * radius) * (1.0 - 0.84 * smoothstep(1.10, 2.72, radius));
    vec2 sourceRadius = max(vec2(0.0), (radius - travel * vec2(phase, fract(phase + 0.5))) / PI);
    float turn = angle / TWO_PI;
    vec4 first = texture(Sampler2, vec2(sourceRadius.x, turn));
    vec4 next = texture(Sampler2, vec2(sourceRadius.y, turn));

    // Each copy moves outward and reaches zero opacity at the point where its phase wraps.
    float weight = smoothstep(0.0, 1.0, 1.0 - abs(2.0 * phase - 1.0));
    vec4 strokes = mix(next, first, weight);
    float spread = smoothstep(0.125, 0.17, radius) * (1.0 - smoothstep(PI - 0.62, PI, radius));
    return sky * (1.0 - strokes.a * spread) + strokes.rgb * spread;
}

void main() {
    vec3 color = texture(Sampler0, texCoord0).rgb;
    vec3 ray = normalize(skyDirection);
    float radius = acos(clamp(dot(ray, SUN), -1.0, 1.0));
    float angle = atan(dot(ray, SUN_UP), ray.x + 0.000001);
    color = blendStrokes(color, radius, angle);

    if (radius > INNER_EDGE && radius < OUTER_EDGE) {
        float run = radius - INNER_EDGE;
        float along = run / (0.46 + 0.16 * run);
        float bend = angle + radius * (0.04 + 0.08 * sin(3.0 * angle + 2.8 * radius));
        vec4 paint = texture(Sampler1, vec2(along - FlowPhase, bend / TWO_PI));

        float reach = 0.5 + 0.5 * sin(5.0 * angle + 0.8 * sin(3.0 * angle));
        float end = mix(0.68, OUTER_EDGE, reach * reach);
        float spread = smoothstep(INNER_EDGE, 0.145, radius) * (1.0 - smoothstep(0.19 + 0.47 * end, end, radius));
        // The stroke takes on its pigment as it leaves the near-white rim.
        paint.rgb = mix(paint.a * vec3(1.0, 0.981, 0.898), paint.rgb, smoothstep(0.12, 0.25, radius));
        color = color * (1.0 - paint.a * spread) + paint.rgb * spread;
    }

    fragColor = vec4(color, 1.0);
}
