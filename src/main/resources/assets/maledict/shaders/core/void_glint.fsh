#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float GlintAlpha;
uniform float GlintPhase;
uniform float FogStart;
uniform float FogEnd;

in vec2 atlasUV;
in vec4 vertexColor;
in float vertexDistance;
flat in vec4 spriteBounds;

out vec4 fragColor;

float ripple(vec2 uv, float phase) {
    float mainWave = sin(dot(uv, vec2(8.2, -6.1)) - phase * 24.0);
    float crossWave = cos(dot(uv, vec2(4.8, 7.6)) + phase * 17.0);
    return mainWave * 0.72 + crossWave * 0.28;
}

vec4 imageTexel(ivec2 pixel) {
    vec4 color = texelFetch(Sampler0, pixel, 0);
    return vec4(color.rgb * color.a, color.a);
}

// Filter only the shifted copy. The original material and the cutout keep their existing sampling.
vec4 shiftedImage(vec2 pixel, vec2 first, vec2 last) {
    vec2 point = clamp(pixel - 0.5, first, last);
    ivec2 origin = ivec2(floor(point));
    ivec2 next = min(origin + 1, ivec2(last));
    vec2 weight = fract(point);
    return mix(mix(imageTexel(origin), imageTexel(ivec2(next.x, origin.y)), weight.x),
               mix(imageTexel(ivec2(origin.x, next.y)), imageTexel(next), weight.x), weight.y);
}

void main() {
    // Read coverage at the original atlas coordinate, including on coplanar cutout layers.
    vec4 material = texture(Sampler0, atlasUV);
    float coverage = material.a * vertexColor.a;
    if (coverage < 0.1) {
        discard;
    }

    vec2 atlasSize = vec2(textureSize(Sampler0, 0));
    vec2 pixel = atlasUV * atlasSize;
    vec2 first = round(spriteBounds.xy * atlasSize);
    vec2 end = round(spriteBounds.zw * atlasSize);
    vec2 size = end - first;

    // Anchor the waves within the sprite so swapping to another atlas entry does not jump the pattern.
    // One unit still spans 16 texels.
    vec2 uv = (pixel - first) / 16.0;
    float t = GlintPhase;
    vec2 broad = vec2(cos(uv.y * 10.0 + t * 18.0), sin(uv.x * 9.0 - t * 15.0)) * 0.17;
    vec2 fine = vec2(sin((uv.x + uv.y) * 15.0 - t * 26.0), cos((uv.x - uv.y) * 13.0 + t * 22.0)) * 0.055;
    vec2 warped = uv + broad + fine;

    // Softer, offset copies of the same ripple put a violet and a blue fringe along the moving crest.
    float crest = smoothstep(-0.18, 0.84, ripple(warped, t)) * 0.51;
    float purpleEcho = smoothstep(-0.65, 0.91, ripple(warped + vec2(-0.12, 0.04), t)) * 0.20;
    float blueEcho = smoothstep(-0.65, 0.91, ripple(warped + vec2(0.10, -0.08), t)) * 0.21;
    vec3 light = crest * vec3(0.86, 0.28, 1.0)
               + purpleEcho * vec3(0.64, 0.19, 1.0)
               + blueEcho * vec3(0.39, 0.56, 1.0);
    vec3 tint = light / max(crest + purpleEcho + blueEcho, 0.001);

    vec2 sway = vec2(sin(t * 21.0), cos(t * 19.0)) * 0.85;
    vec2 displacement = (sway + (broad + fine) * 5.0) * (size / 16.0);
    vec4 shifted = shiftedImage(pixel + displacement, first, end - 1.0);
    vec3 displacedColor = shifted.rgb + (1.0 - shifted.a) * material.rgb * vec3(0.36, 0.22, 0.57);
    float contrast = length((displacedColor - material.rgb) * vertexColor.rgb);
    float refraction = smoothstep(0.02, 0.51, contrast) * 0.67;

    float fade = linear_fog_fade(vertexDistance, FogStart, FogEnd);
    float glow = 1.0 - (1.0 - crest) * (1.0 - purpleEcho) * (1.0 - blueEcho);
    float refractionWeight = refraction * (1.0 - glow);
    float opacity = glow + refractionWeight;
    vec3 color = (tint * glow + displacedColor * vertexColor.rgb * refractionWeight) / max(opacity, 0.001);
    fragColor = vec4(color, opacity * coverage * GlintAlpha * fade) * ColorModulator;
}
