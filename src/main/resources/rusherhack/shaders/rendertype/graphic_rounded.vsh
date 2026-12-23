#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

layout (location = 0) in vec3 Position;
layout (location = 1) in vec2 UV0;
layout (location = 2) in vec2 LocalCoord;
layout (location = 3) in vec2 Dimensions;
layout (location = 4) in float Radius;
layout (location = 5) in vec4 Color;

out vec2 texCoord;
out vec2 fragCoord;
flat out vec2 dimensions;
out float radius;
out vec4 vertexColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    texCoord = UV0;
    fragCoord = LocalCoord;
    dimensions = Dimensions;
    radius = Radius;
    vertexColor = Color;
}
