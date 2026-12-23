#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>

in vec2 fragCoord;
flat in vec2 dimensions;
in float outlineWidth;
in vec4 vertexColor;
in vec4 outlineColor;

out vec4 fragColor;

//SDF for rectangle
float box(vec2 position, vec2 halfSize) {
    vec2 d = abs(position) - halfSize;
    return length(max(d, 0.0)) + min(max(d.x, d.y), 0.0);
}

void main() {
    float dist = box(fragCoord - dimensions * 0.5, dimensions * 0.5);
    float fw = fwidth(dist);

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
