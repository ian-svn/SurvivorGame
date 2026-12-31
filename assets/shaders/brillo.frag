#ifdef GL_ES
precision mediump float;
#endif

varying vec2 v_texCoords;
varying vec4 v_color;
uniform sampler2D u_texture;
uniform float u_brightness;
uniform vec2 u_resolution;
uniform int u_lightCount;
uniform vec3 u_lights[16];      // xy = posición en píxeles, z = radio en píxeles
uniform vec3 u_lightColors[16];

void main() {
    vec4 color = texture2D(u_texture, v_texCoords) * v_color;

    // 0 de día, 1 en plena noche.
    float noche = clamp((1.0 - u_brightness) * 2.0, 0.0, 1.0);
    vec3 tinteNoche = vec3(0.45, 0.62, 1.25);
    vec3 ambiente = mix(vec3(1.0), tinteNoche, noche) * u_brightness;
    float gris = dot(color.rgb, vec3(0.299, 0.587, 0.114));

    vec2 pixel = v_texCoords * u_resolution;
    vec3 luz = vec3(0.0);
    for (int i = 0; i < 16; i++) {
        if (i >= u_lightCount) break;
        vec3 l = u_lights[i];
        float d = distance(pixel, l.xy) / max(l.z, 1.0);
        float caida = clamp(1.0 - d, 0.0, 1.0);
        caida = caida * caida * (3.0 - 2.0 * caida);
        luz += u_lightColors[i] * caida;
    }

    // Las luces se notan sobre todo de noche.
    float peso = mix(0.12, 1.0, noche);
    vec3 total = min(ambiente + luz * peso, vec3(1.25));
    float iluminado = clamp(max(luz.r, max(luz.g, luz.b)), 0.0, 1.0);
    vec3 base = mix(color.rgb, vec3(gris), 0.4 * noche * (1.0 - iluminado));
    color.rgb = base * total + luz * 0.06 * peso;
    gl_FragColor = vec4(color.rgb, 1.0);
}
