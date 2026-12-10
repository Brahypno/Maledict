#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    // Malum's particle stores the black background in RGB, with an opaque alpha channel.
    float mark = texture(Sampler0, texCoord0).r;
    vec3 light = mix(vertexColor.rgb, vec3(1.0), 0.48 * smoothstep(0.35, 0.9, mark));
    fragColor = vec4(light, mark * vertexColor.a) * ColorModulator;
}
