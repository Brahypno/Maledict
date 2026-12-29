#version 150
#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform vec3 Shade0, Shade1, Shade2, Shade3, Shade4;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;
out vec4 fragColor;

vec3 shade(float light) {
    float t = clamp((light - 0.15) * 5.0, 0.0, 4.0);
    if (t < 1.0) return mix(Shade0, Shade1, t);
    if (t < 2.0) return mix(Shade1, Shade2, t - 1.0);
    if (t < 3.0) return mix(Shade2, Shade3, t - 2.0);
    return mix(Shade3, Shade4, t - 3.0);
}

void main() {
    vec4 source = texture(Sampler0, texCoord0);
    if (source.a < 0.1) discard;
    float light = dot(source.rgb, vec3(0.21, 0.72, 0.07));
    vec4 color = vec4(shade(light), source.a) * vertexColor * ColorModulator;
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);
    fragColor = linear_fog(color * lightMapColor, vertexDistance, FogStart, FogEnd, FogColor);
}
