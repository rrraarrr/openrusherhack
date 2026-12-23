#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

layout (location = 0) in vec3 Position;
layout (location = 1) in vec2 UV0;
layout (location = 2) in vec2 Dimensions;
layout (location = 3) in float OutlineWidth;
layout (location = 4) in vec4 FillColor;
layout (location = 5) in vec4 OutlineColor;

out vec3 barycentricCoord;
flat out vec2 dimensions;
out float outlineWidth;
out vec4 vertexColor;
out vec4 outlineColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    //texCoord = UV0;
    //UV0 contains barycentric coordinates directly (1,0), (0,1), (0,0)
    barycentricCoord = vec3(UV0, 1.0 - UV0.x - UV0.y);
    dimensions = Dimensions;
    outlineWidth = OutlineWidth;
    vertexColor = FillColor;
    outlineColor = OutlineColor;
}
