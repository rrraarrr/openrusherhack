#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

precision mediump float;

in vec3 Position;

out vec2 texCoord;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = vec2(gl_Position.x + 1, gl_Position.y + 1) * 0.5;
}