#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>

in vec3 barycentricCoord;
flat in vec2 dimensions;
in float outlineWidth;
in vec4 vertexColor;
in vec4 outlineColor;

out vec4 fragColor;

void main() {

    vec3 deltas = fwidth(barycentricCoord);
    float maxDelta = max(max(deltas.x, deltas.y), deltas.z);
    vec3 threshold = vec3(maxDelta) * outlineWidth;

    //anti aliasing
    vec3 thickness = smoothstep(threshold - deltas, threshold, barycentricCoord);
    float edgeFactor = min(min(thickness.x, thickness.y), thickness.z);

    vec4 color = mix(outlineColor, vertexColor, edgeFactor);

    if (color.a == 0) {
        discard;
    }
    fragColor = color;
}
