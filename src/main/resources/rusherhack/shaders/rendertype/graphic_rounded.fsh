#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in vec2 texCoord;
in vec2 fragCoord;
flat in vec2 dimensions;
in float radius;
in vec4 vertexColor;

out vec4 fragColor;

float box(vec2 position, vec2 halfSize, float cornerRadius) {
    position = abs(position) - halfSize + cornerRadius;
    return length(max(position, 0.0)) + min(max(position.x, position.y), 0.0) - cornerRadius;
}

void main() {
    vec4 color = texture(Sampler0, texCoord) * vertexColor * ColorModulator;

    float clampedRadius = clamp(radius, 0.0, min(dimensions.x, dimensions.y) * 0.5);
    float dist = box(fragCoord - dimensions * 0.5, dimensions * 0.5, clampedRadius);
    float fw = max(fwidth(dist), 0.0001);
    float mask = 1.0 - smoothstep(0.0, fw, dist);

    color.a *= mask;
    if (color.a <= 0.0) {
        discard;
    }

    fragColor = color;
}
