#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;
uniform int FogShape;

out vec2 atlasUV;
out vec4 vertexColor;
out float vertexDistance;
flat out vec4 spriteBounds;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    atlasUV = UV0;
    vertexColor = Color;
    vertexDistance = fog_distance(ModelViewMat, IViewRotMat * Position, FogShape);
    spriteBounds = vec4(UV1, UV2) / 32767.0;
}
