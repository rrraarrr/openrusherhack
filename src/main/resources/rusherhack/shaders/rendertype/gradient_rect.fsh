#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>

in vec2 fragCoord;
flat in vec2 gradientVector;
flat in vec4 startColor;
flat in vec4 endColor;

out vec4 fragColor;

void main() {
    float gradientLengthSquared = dot(gradientVector, gradientVector);
    float t = gradientLengthSquared > 0.000001 ? clamp(dot(fragCoord, gradientVector) / gradientLengthSquared, 0.0, 1.0) : 0.0;

    vec4 color = mix(startColor, endColor, t) * ColorModulator;
    if (color.a <= 0.0) {
        discard;
    }

    fragColor = color;
}
