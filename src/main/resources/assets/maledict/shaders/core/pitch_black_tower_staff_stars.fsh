#version 150

#moj_import <maledict:pitch_black_tower_starlight.glsl>

uniform sampler2D Sampler0;
uniform float RiftTime;
uniform vec3 RiftCam;

in vec2 texCoord0;
in vec4 vertexColor;
in vec3 viewPosition;

out vec4 fragColor;

void main() {
    vec2 ray = viewPosition.xy / max(-viewPosition.z, 0.05) * 22.0;
    float seed = vertexColor.r;
    vec3 nearby = towerStarlight(ray + RiftCam.xz * (22.0 / 3.5) + seed * vec2(37.0, 61.0),
                                0.61, 0.156, RiftTime);
    vec3 middle = towerStarlight(ray + RiftCam.xz * (22.0 / 12.0) + (seed + 17.0) * vec2(37.0, 61.0),
                                0.67, 0.101, RiftTime);
    vec3 distant = towerStarlight(ray + RiftCam.xz * (22.0 / 40.0) + (seed + 41.0) * vec2(37.0, 61.0),
                                 0.74, 0.069, RiftTime);
    vec3 stars = nearby * 1.14 + middle * 0.78 + distant * 0.46;
    fragColor = vec4(stars, vertexColor.a * texture(Sampler0, texCoord0).a);
}
