#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

layout (location = 0) in vec3 Position;
layout (location = 1) in vec2 UV0;
layout (location = 2) in vec2 Dimensions;
layout (location = 3) in float Radius;
layout (location = 4) in float OutlineWidth;
layout (location = 5) in vec4 FillColor;
layout (location = 6) in vec4 OutlineColor;


out vec2 fragCoord;
flat out vec2 dimensions;
out float radius;
out float outlineWidth;
out vec4 vertexColor;
out vec4 outlineColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    fragCoord = UV0;
    dimensions = Dimensions;
    radius = Radius;
    outlineWidth = OutlineWidth;
    vertexColor = FillColor;
    outlineColor = OutlineColor;
}
