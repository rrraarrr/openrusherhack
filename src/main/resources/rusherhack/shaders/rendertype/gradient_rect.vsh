#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

layout (location = 0) in vec3 Position;
layout (location = 1) in vec2 LocalCoord;
layout (location = 2) in vec2 GradientVector;
layout (location = 3) in vec4 StartColor;
layout (location = 4) in vec4 EndColor;

out vec2 fragCoord;
flat out vec2 gradientVector;
flat out vec4 startColor;
flat out vec4 endColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    fragCoord = LocalCoord;
    gradientVector = GradientVector;
    startColor = StartColor;
    endColor = EndColor;
}
