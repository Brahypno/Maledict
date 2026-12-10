#version 150

#moj_import <maledict:pitch_black_tower_starlight.glsl>

uniform float RiftTime;
uniform vec3 RiftCam;

in vec2 texCoord0;
in vec4 vertexColor;
in vec3 viewPosition;

out vec4 fragColor;

void main() {
    if (vertexColor.a < 0.01) {
        discard;
    }
    vec2 ray = viewPosition.xy / max(-viewPosition.z, 0.09);
    vec2 sky = ray * 49.0;
    vec3 starlight = towerStarlight(sky + RiftCam.xz * 2.6, 0.74, 0.147, RiftTime) * 0.56
                   + towerStarlight(sky + RiftCam.xz * 0.58 + 23.0, 0.76, 0.096, RiftTime) * 0.36;
    float edge = min(texCoord0.y, 1.0 - texCoord0.y);
    float crease = 1.0 - smoothstep(0.024, 0.115, edge);
    float fold = pow(max(0.0, cos(texCoord0.x * 3.15 + texCoord0.y * 2.4)), 20.0);
    vec3 night = vec3(0.007, 0.008, 0.020) + starlight;
    night += vertexColor.rgb * (0.018 + 0.10 * fold) * (1.0 - crease);
    vec3 color = mix(night, vertexColor.rgb, crease * (0.73 + 0.27 * fold));
    fragColor = vec4(color, vertexColor.a);
}
