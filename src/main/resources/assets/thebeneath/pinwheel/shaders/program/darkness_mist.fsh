
#include veil:space_helper

uniform sampler2D DiffuseSampler0;
uniform sampler2D DiffuseDepthSampler;
uniform float VeilRenderTime;


// Nearby Darkness biome map supplied by Java.
uniform vec2 DarknessMaskOrigin;
uniform float DarknessMask[256];
uniform float DarknessLight[256];

const int BIOME_GRID_SIZE = 16;
const float BIOME_CELL_SIZE = 8.0;


in vec2 texCoord;
out vec4 fragColor;

// Darkness has a flat surface at Y = 40.
const float FOG_BOTTOM = 39.0;
const float FOG_MAX_TOP = 44.0;
const float MAX_DISTANCE = 48.0;

// Increase for denser fog.
const float FOG_DENSITY = 3.2;

// Pseudo-random value for smooth noise.
float hash(vec2 p) {
return fract(
sin(dot(p, vec2(127.1, 311.7)))
* 43758.5453
);
}

// Smooth 2D noise.
float noise(vec2 p) {
vec2 i = floor(p);
vec2 f = fract(p);

f = f * f * (3.0 - 2.0 * f);

float a = hash(i);
float b = hash(i + vec2(1.0, 0.0));
float c = hash(i + vec2(0.0, 1.0));
float d = hash(i + vec2(1.0, 1.0));

return mix(
mix(a, b, f.x),
mix(c, d, f.x),
f.y
);
}

// Layered noise produces cloud-like shapes.
float cloudNoise(vec2 p) {
float result = 0.0;

result += noise(p) * 0.55;
result += noise(p * 2.0) * 0.30;
result += noise(p * 4.0) * 0.15;

return result;
}

// Read one biome-map cell.
// Values outside the sampled area contain no fog.
float readDarknessCell(ivec2 cell) {

if (cell.x < 0 || cell.y < 0
|| cell.x >= BIOME_GRID_SIZE
|| cell.y >= BIOME_GRID_SIZE) {
return 0.0;
}

int index =
cell.y * BIOME_GRID_SIZE + cell.x;

return DarknessMask[index];
}

// Calculate the amount of Darkness fog at a
// specific position.

float darknessAt(vec2 worldXZ) {

vec2 gridPos =
(worldXZ - DarknessMaskOrigin)
/ BIOME_CELL_SIZE
- vec2(0.5);

ivec2 baseCell = ivec2(floor(gridPos));

vec2 blend = fract(gridPos);

// Smooth out the transition between cells.
blend = blend * blend * (3.0 - 2.0 * blend);

float a = readDarknessCell(
baseCell
);

float b = readDarknessCell(
baseCell + ivec2(1, 0)
);

float c = readDarknessCell(
baseCell + ivec2(0, 1)
);

float d = readDarknessCell(
baseCell + ivec2(1, 1)
);

return mix(
mix(a, b, blend.x),
mix(c, d, blend.x),
blend.y
);
}

// Read Minecraft block-light data from one cell.
float readLightCell(ivec2 cell) {

if (cell.x < 0 || cell.y < 0
|| cell.x >= BIOME_GRID_SIZE
|| cell.y >= BIOME_GRID_SIZE) {
return 0.0;
}

int index =
cell.y * BIOME_GRID_SIZE + cell.x;

return DarknessLight[index];
}

// Estimate the block-light level at
// a world position using nearby samples.
float lightAt(vec2 worldXZ) {

vec2 gridPos =
(worldXZ - DarknessMaskOrigin)
/ BIOME_CELL_SIZE
- vec2(0.5);

ivec2 baseCell = ivec2(floor(gridPos));

vec2 blend = fract(gridPos);

// Smooth spatial interpolation.
blend = blend * blend *
(3.0 - 2.0 * blend);

float a = readLightCell(
baseCell
);

float b = readLightCell(
baseCell + ivec2(1, 0)
);

float c = readLightCell(
baseCell + ivec2(0, 1)
);

float d = readLightCell(
baseCell + ivec2(1, 1)
);

return mix(
mix(a, b, blend.x),
mix(c, d, blend.x),
blend.y
);
}

void main() {

vec4 scene = texture(DiffuseSampler0, texCoord);

float depth = texture(
DiffuseDepthSampler, texCoord
).r;

vec3 camera = VeilCamera.CameraPosition;
vec3 direction = viewDirFromUv(texCoord);

// Stop raymarching at solid terrain.
float sceneDistance = MAX_DISTANCE;

if (depth < 0.99999) {
sceneDistance = min(
length(screenToLocalSpace(
texCoord, depth
).xyz),
MAX_DISTANCE
);
}

// Find where the camera ray crosses
// the ground-level fog layer.
float startDistance = 0.0;
float endDistance = sceneDistance;

if (abs(direction.y) > 0.0001) {

float a = (FOG_BOTTOM - camera.y)
/ direction.y;
float b = (FOG_MAX_TOP - camera.y)
/ direction.y;

startDistance = max(0.0, min(a, b));
endDistance = min(
sceneDistance, max(a, b)
);

} else if (
camera.y < FOG_BOTTOM ||
camera.y > FOG_MAX_TOP
) {
fragColor = scene;
return;
}

if (endDistance <= startDistance) {
fragColor = scene;
return;
}

float time = VeilRenderTime;

const int STEPS = 16;

float stepLength =
(endDistance - startDistance)
/ float(STEPS);

float accumulatedDensity = 0.0;
float accumulatedBrightness = 0.0;

for (int i = 0; i < STEPS; i++) {

float distanceAlongRay =
startDistance
+ (float(i) + 0.5) * stepLength;

vec3 position =
camera
+ direction * distanceAlongRay;

// Slowly moving cloud patterns.
vec2 drift = vec2(
time * 0.035,
-time * 0.022
);


float broadCloud = cloudNoise(
position.xz * 0.095 + drift
);

// Continuous fog layer with a softly uneven top.
float cloudTop =
43.0 + (broadCloud - 0.5) * 0.9;

// Keep the fog solid all the way down
// to the bedrock surface at Y = 40.
float lowerFade = smoothstep(
39.0,
39.7,
position.y
);

// Only soften the upper boundary.
float upperFade =
1.0 - smoothstep(
cloudTop - 0.4,
cloudTop + 0.35,
position.y
);

// Moving detail for the cloud texture.
float details = cloudNoise(
position.xz * 0.28
+ drift * 1.5
+ vec2(position.y * 0.12)
);


float wisps = 0.85 + details * 0.30;

// Keep the fog restricted to Darkness,
// including when viewed from outside.
float biomeFactor = darknessAt(position.xz);

// Calculate continuous fog density.
// Sample Minecraft's block-light level.
float blockLight = lightAt(position.xz);

// Fog starts disappearing above light level 5,
// becoming fully cleared by light level 11.
float lightClearing = smoothstep(
5.0,
11.0,
blockLight
);

// Reduce the fog around illuminated areas.
float density =
lowerFade
* upperFade
* wisps
* FOG_DENSITY
* biomeFactor
* (1.0 - lightClearing);

accumulatedDensity +=
density * stepLength;

accumulatedBrightness +=
density * details * stepLength;
}

// Convert accumulated density to opacity.
float opacity =
1.0 - exp(-accumulatedDensity * 1.4);

opacity = clamp(opacity, 0.0, 0.98);

float brightness = accumulatedBrightness /
max(accumulatedDensity, 0.0001);

// black fog with visible
// gray highlights on cloud shapes.
vec3 fogColor = mix(
vec3(0.075, 0.080, 0.095),
vec3(0.0, 0.0, 0.0),
clamp(brightness, 0.0, 1.0)
);

fragColor = vec4(
mix(scene.rgb, fogColor, opacity),
scene.a
);
}
