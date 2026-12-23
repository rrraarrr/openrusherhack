#version 330 core

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:globals.glsl>

in vec3 Position;
in vec4 Color;
in vec3 Normal;
in float LineWidth;

#ifdef REDUCED_LINE_WIDTH_SCALING
const bool scaling = false;
#else
const bool scaling = true;
#endif

out vec4 vertexColor;

const float VIEW_SHRINK = 1.0 - (1.0 / 256);

const mat4 VIEW_SCALE = mat4(
VIEW_SHRINK, 0.0, 0.0, 0.0,
0.0, VIEW_SHRINK, 0.0, 0.0,
0.0, 0.0, VIEW_SHRINK, 0.0,
0.0, 0.0, 0.0, 1.0
);


vec4 calcPos(vec2 lineScreenDirection, float lengthz, vec4 linePosStart, vec3 ndc1, float width) {
	float scaleWidth = 0;
	if (scaling) {
		scaleWidth = max(width / max(1, lengthz), 0.1);
	} else {
		scaleWidth = width;
	}

	vec2 lineOffset = vec2(-lineScreenDirection.y, lineScreenDirection.x) * scaleWidth / ScreenSize;

	if (lineOffset.x < 0.0) {
		lineOffset *= -1.0;
	}

	if (gl_VertexID % 2 == 0) {
		return vec4((ndc1 + vec3(lineOffset, 0.0)) * linePosStart.w, linePosStart.w);
	} else {
		return vec4((ndc1 - vec3(lineOffset, 0.0)) * linePosStart.w, linePosStart.w);
	}
}



void main() {
	vec4 viewPos = ModelViewMat * vec4(Position, 1.0);
	vec4 linePosStart = ProjMat * VIEW_SCALE * viewPos;
	vec4 linePosEnd = ProjMat * VIEW_SCALE * (viewPos + ModelViewMat * vec4(Normal * 10, 0.0));

	vec3 ndc1 = linePosStart.xyz / linePosStart.w;
	vec3 ndc2 = linePosEnd.xyz / linePosEnd.w;

	float lengthz = length(viewPos.xyz) / 4;

	vec2 lineScreenDirection = normalize((ndc2.xy - ndc1.xy) * ScreenSize);

	gl_Position = calcPos(lineScreenDirection, lengthz, linePosStart, ndc1, LineWidth);
	vertexColor = Color;
}