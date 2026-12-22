#version 150

uniform sampler2D Sampler0;
in vec4 tint;
in vec2 local;
out vec4 fragColor;

void main() {
    float age = tint.a;
    float r = length(local);
    float front = .08 + .79 * (1.0 - pow(1.0 - age, 2.0));
    float d = r - front;
    float fade = (1.0 - smoothstep(.23, 1.0, age)) * (1.0 - smoothstep(.87, 1.0, r));
    float band = exp(-58.0 * d * d);
    float rim = exp(-950.0 * d * d) + .42 * exp(-500.0 * (d+.19) * (d+.19));
    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 slope = vec2(dFdx(r), dFdy(r));
    float scale = max(length(slope), .0001);
    // Displace only the wavefront, reducing the offset as its projected size shrinks.
    vec2 shift = slope / scale * min(6.0, .09 / scale) * sin(d * 21.0) * band;
    vec3 scene = texture(Sampler0, (gl_FragCoord.xy + shift) / size).rgb;
    vec3 color = mix(scene, tint.rgb, clamp(.24 * band + .82 * rim, 0.0, 1.0));
    fragColor = vec4(color, fade * max(smoothstep(.0, .12, band), rim));
}
