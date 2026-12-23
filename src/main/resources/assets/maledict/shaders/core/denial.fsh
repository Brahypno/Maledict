#version 150
uniform sampler2D Scene;
uniform sampler2D Depth;
uniform sampler2D AfterColor;
uniform sampler2D AfterDepth;
uniform sampler2D CasterDepth;
uniform int Pass;
uniform mat4 InverseViewProjection;
uniform vec4 Sphere;
uniform float Age;
in vec2 uv;
out vec4 fragColor;

void main() {
    float depth = texture(Depth, uv).r;
    // Pass 1 accumulates the nearest caster fragments. Color-only changes include
    // translucent equipment. Later geometry wins if its depth is closer.
    if (Pass == 1) {
        float player = texture(AfterDepth, uv).r;
        if (player == depth && texture(AfterColor, uv).rgb == texture(Scene, uv).rgb) discard;
        gl_FragDepth = player;
        fragColor = vec4(1.0);
        return;
    }
    gl_FragDepth = gl_FragCoord.z;
    if (depth >= 1.0) discard;
    if (Pass == 2 && texture(CasterDepth, uv).r == depth) discard;
    vec4 point = InverseViewProjection * vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec3 local = point.xyz / point.w - Sphere.xyz;
    float r = length(local);
    if (r > Sphere.w) discard;

    vec4 surface = texture(Scene, uv);
    float luma = dot(surface.rgb, vec3(0.2126, 0.7152, 0.0722));
    // Lift midtones while keeping the darkest seams and highlights distinct.
    float chalk = luma + 0.68 * luma * (1.0 - luma);
    vec3 result = vec3(chalk);
    float edge = Sphere.w - r;
    float cut = sin(dot(floor(local * 3.0), vec3(5.2, 13.0, 9.4)));
    float rim = 1.0 - smoothstep(0.0, 0.055 + 0.035 * cut, edge);
    result *= 0.65 + 0.35 * smoothstep(0.0, 0.26, edge);
    result += vec3(1.0, 0.79, 0.40) * rim;
    // The wave is light only. Grayscale starts and ends on the authoritative field ticks.
    float front = abs(r - Age * Sphere.w / 9.0);
    result += vec3(0.75, 0.80, 0.94) * (1.0 - smoothstep(0.0, 0.66, front));
    fragColor = vec4(result, surface.a);
}
