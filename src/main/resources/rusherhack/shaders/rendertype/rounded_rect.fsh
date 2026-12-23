#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>

in vec2 fragCoord;
flat in vec2 dimensions;
in float radius;
in float outlineWidth;
in vec4 vertexColor;
in vec4 outlineColor;

out vec4 fragColor;

//https://www.shadertoy.com/view/Nlc3zf
float box(vec2 position, vec2 halfSize, float cornerRadius) {
    position = abs(position) - halfSize + cornerRadius;
    return length(max(position, 0.0)) + min(max(position.x, position.y), 0.0) - cornerRadius;
}

void main() {
    float dist = box(fragCoord - dimensions * 0.5, dimensions * 0.5, radius);
    float fw = fwidth(dist) * outlineColor.x;

    float alpha = 1.0 - smoothstep(0, fw, dist);

    //outline
    float innerDist = abs(dist) - outlineWidth;
    float outlineMask = smoothstep(-fw, 0, innerDist);

    vec4 color = ColorModulator * vertexColor * vec4(1, 1, 1, alpha);
    vec4 ocolor = ColorModulator * outlineColor * vec4(1, 1, 1, alpha);
    color = mix(ocolor, color, outlineMask);

    if (color.a == 0) {
        discard;
    }
    fragColor = color;
}
