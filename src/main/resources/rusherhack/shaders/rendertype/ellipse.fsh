#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>

in vec2 fragCoord;
flat in vec2 dimensions;
in float outlineWidth;
in vec4 vertexColor;
in vec4 outlineColor;

out vec4 fragColor;

void main() {
    vec2 center = dimensions * 0.5;
    vec2 normalized = (fragCoord - center) / center;
    float dist = length(normalized) - 1.0;
    float fw = fwidth(dist);

    float alpha = 1.0 - smoothstep(0, fw, dist);

    //outline
    float innerDist = abs(dist) - outlineWidth / min(center.x, center.y);
    float outlineMask = smoothstep(-fw, 0, innerDist);

    vec4 color = ColorModulator * vertexColor * vec4(1, 1, 1, alpha);
    vec4 ocolor = ColorModulator * outlineColor * vec4(1, 1, 1, alpha);
    color = mix(ocolor, color, outlineMask);

    if (color.a == 0) {
        discard;
    }
    fragColor = color;
}
