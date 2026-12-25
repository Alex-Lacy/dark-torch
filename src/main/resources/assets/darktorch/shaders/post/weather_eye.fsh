#version 330
#extension GL_ARB_separate_shader_objects : require

// The Weather Eye: the world in the greys of a wet day. What the game marks in a strong, bright red keeps its red, so that a
// fight's warnings can still be told; dull red, such as Gevurah's ground, goes grey with the rest.
uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 c = texture(InSampler, texCoord);
    float grey = dot(c.rgb, vec3(0.3, 0.59, 0.11));
    float red = smoothstep(0.42, 0.6, c.r - max(c.g, c.b));
    fragColor = vec4(mix(vec3(0.97, 1.0, 1.04) * grey, c.rgb, red), 1.0);
}
