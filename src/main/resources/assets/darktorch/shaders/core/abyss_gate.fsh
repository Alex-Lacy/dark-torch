#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:globals.glsl>

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

layout(location = 0) in vec4 texProj0;
layout(location = 1) in float sphericalVertexDistance;
layout(location = 2) in float cylindricalVertexDistance;

layout(location = 0) out vec4 fragColor;

float hash(vec2 p, float n) {
    vec3 q = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973) + n * 0.137);
    q += dot(q, q.yzx + 33.33);
    return fract((q.x + q.y) * q.z);
}

/* One sheet of ash and lights, hanging still while the sheets nearer by slide across it. */
vec3 sheet(vec2 at, float layer) {
    float size = 4.0 + layer * 2.6;
    float turn = layer * 2.4;
    vec2 p = mat2(cos(turn), -sin(turn), sin(turn), cos(turn)) * at * size;
    p.y += GameTime * 1200.0 / (3.0 + layer) * 0.35;
    vec2 cell = floor(p), f = fract(p);
    float pick = hash(cell, layer);
    if (pick > 0.34) return vec3(0.0);
    /* Square motes, as everything here is made of squares. */
    vec2 middle = 0.25 + 0.5 * vec2(hash(cell, layer + 11.0), hash(cell, layer + 23.0));
    float wide = 0.05 + 0.09 * hash(cell, layer + 37.0);
    vec2 d = abs(f - middle);
    float core = step(max(d.x, d.y), wide);
    float halo = max(0.0, 1.0 - length(d) / (wide * 4.0));
    float twinkle = 0.7 + 0.3 * sin(GameTime * 9000.0 * (0.4 + pick) + pick * 90.0);
    vec3 colour = pick < 0.05 ? vec3(1.0, 0.78, 0.38) : vec3(0.92, 0.93, 1.0);
    return colour * (core + halo * halo * 0.22) * twinkle / (1.0 + layer * 0.22);
}

void main() {
    vec2 at = texProj0.xy / texProj0.w;
    vec2 sheets = at * vec2(ScreenSize.x / ScreenSize.y, 1.0);
    vec3 colour = vec3(0.012, 0.012, 0.02);
    for (int i = 0; i < 9; i++) colour += sheet(sheets, float(i));
    /* Keeps the shared layout's textures in use, at no visible strength. */
    colour += (texture(Sampler0, at).rgb + texture(Sampler1, at).rgb) * 0.0001;
    fragColor = apply_fog(vec4(colour, 1.0), sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
