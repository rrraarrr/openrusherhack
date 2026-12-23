#version 330 core

in vec2 texCoord;
out vec4 fragColor;

uniform sampler2D image;
#ifndef OUTLINE_VERTICAL
uniform sampler2D fillImage;
#endif

layout(std140) uniform OutlineUniforms {
	vec2 resolution;
	bool filled;
	float fillOpacity;
	int fillMode;
	bool outline;
	int radius;
	bool fade;
	bool gradientRainbow;
	float rainbowSaturation;
	float time;
};

float encodeDistance(float distance, bool original) {
	if (original) {
		return 1.0;
	}

	float radiusValue = max(float(radius), 1.0);
	return 0.01 + (1.0 - clamp(distance / radiusValue, 0.0, 1.0)) * 0.48;
}

float decodeDistance(float encoded) {
	if (encoded > 0.5) {
		return 0.0;
	}

	float radiusValue = max(float(radius), 1.0);
	return (1.0 - clamp((encoded - 0.01) / 0.48, 0.0, 1.0)) * radiusValue;
}

vec3 getRainbowColor(vec2 pos) {
	vec2 uv = 5.5 * pos / resolution;
	uv += time;

	return sin(length(uv) + vec3(0.0, 0.33, 0.66) * 6.28) * 0.35 + (1.0 - rainbowSaturation / 2.0);
}

vec2 getSampleOffset(float offset, vec2 onePixel) {
#ifdef OUTLINE_VERTICAL
	return vec2(0.0, offset) * onePixel;
#else
	return vec2(offset, 0.0) * onePixel;
#endif
}

bool isSourcePixel(vec4 color) {
#ifdef OUTLINE_VERTICAL
	return color.a > 0.0;
#else
	return color.a > 0.5;
#endif
}

float getSampleDistance(vec4 sampled, float offset) {
#ifdef OUTLINE_VERTICAL
	return abs(offset);
#else
	return length(vec2(offset, decodeDistance(sampled.a)));
#endif
}

vec4 getSourceColor(vec4 color) {
#ifdef OUTLINE_VERTICAL
	return vec4(color.rgb, encodeDistance(0.0, true));
#else
	return color;
#endif
}

void main() {
	fragColor = vec4(0.0);

	if (!outline && !filled) {
		return;
	}

	vec2 pos = gl_FragCoord.xy;
	vec2 onePixel = 1.0 / resolution;
	vec4 currentColor = texture(image, texCoord);
#ifndef OUTLINE_VERTICAL
	vec4 currentFillColor = texture(fillImage, texCoord);
	bool fillSourcePixel = currentFillColor.a > 0.0;
#endif
	bool sourcePixel = isSourcePixel(currentColor);

	if (sourcePixel) {
#ifdef OUTLINE_VERTICAL
		fragColor = getSourceColor(currentColor);
		return;
#else
		if (!filled || !fillSourcePixel) {
			return;
		}

		float opacity = fillOpacity;

		if (fillMode != 0) {
			switch (fillMode) {
				case 1://dots
				if (mod(pos.x, 6.0) < 1.0 && mod(pos.y, 6.0) < 1.0) {
					opacity = 0.75;
				}
				break;
				case 2://lines
				if (!(mod(pos.x, 10.0) > 1.0 && mod(pos.y, 10.0) > 1.0) && (mod(pos.x + 6.0, 10.0) > 3.0 && mod(pos.y + 6.0, 10.0) > 3.0)) {
					opacity = 0.75;
				}
				break;
			}
		}

		vec3 fillColor = gradientRainbow ? getRainbowColor(pos) : currentFillColor.rgb;
		fragColor = vec4(fillColor, opacity);
		return;
#endif
	}

	if (!outline) {
		return;
	}

	vec4 nearestColor = vec4(0.0);
	float nearestDistance = float(radius) + 1.0;

	for (int offset = -radius; offset <= radius; offset++) {
		float sampleOffset = float(offset);
		vec4 sampled = texture(image, texCoord + getSampleOffset(sampleOffset, onePixel));

		if (sampled.a > 0.0) {
			float distance = getSampleDistance(sampled, sampleOffset);

			if (distance <= float(radius) && distance < nearestDistance) {
				nearestDistance = distance;
				nearestColor = sampled;
			}
		}
	}

	if (nearestDistance <= float(radius)) {
#ifdef OUTLINE_VERTICAL
		fragColor = vec4(nearestColor.rgb, encodeDistance(nearestDistance, false));
#else
		float alpha = fade ? 1.0 - nearestDistance / max(float(radius), 1.0) : 1.0;
		vec3 outlineColor = gradientRainbow ? getRainbowColor(pos) : nearestColor.rgb;
		fragColor = vec4(outlineColor, alpha);
#endif
	}
}
