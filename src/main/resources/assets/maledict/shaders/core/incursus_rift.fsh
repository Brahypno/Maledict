#version 150

// Rift Bloom: what sits inside the cut.
//
// The petal is a single flat quad with no thickness. The sense of depth comes from sampling
// the night sky as three backdrops at different distances behind that quad:
//
//   screen = the fragment's view ray, so the sky always fills the tear;
//   coord  = screen * K + cameraWorld * (K / depth) + per layer seed
//
// The (K / depth) term is the parallax. A near backdrop shifts strongly as the camera moves,
// a far one barely shifts, so moving the camera makes the layers slide across each other.
// That is what reads as "a slit cut into a curtain with space behind it" instead of a star
// decal pasted on the surface.
//
// The staff can draw the same stars on top of its overlapping ring faces.
// ASCII only: GLSL is specified as ASCII and some drivers reject non-ASCII in comments.

uniform sampler2D Sampler0;

uniform vec4 RiftArc;
uniform float RiftTime;
uniform float RiftWiden;
uniform float RiftStars;
uniform vec3 RiftCam;
uniform float RiftRimLight;
uniform float RiftStarsOnly;

in vec2 texCoord0;
in vec4 vertexColor;
in vec3 viewPosition;

out vec4 fragColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

// Antialias both edges separately. A tip narrower than one pixel fades away
// instead of leaving a dotted line as it moves between pixel centers.
vec2 bandMask(float offset, float halfWidth, float pixelWidth) {
    float edge = halfWidth - abs(offset);
    float aa = 0.65 * pixelWidth;
    float coverage = smoothstep(-aa, aa, edge)
                   - smoothstep(-aa, aa, edge - 2.0 * halfWidth);
    return vec2(coverage, edge);
}

// A split runs along the cut, kinks once, then tapers to a point.
vec2 splinter(float t, float offset, float thickness, float pixelWidth) {
    float path = 0.78 + 0.90 * t - 0.65 * max(t - 0.32, 0.0);
    float taper = max(0.0, min(6.0 * t, 1.0 - t));
    return bandMask(offset - path * thickness, thickness * 0.22 * taper, pixelWidth);
}

// A short steep cut and a longer trailing lip. Anchor the cuts in the
// petal's own coordinates so they cannot crawl as the camera moves.
float rip(float x) {
    float notch = max(0.0, 1.0 - abs(x) * (x < 0.0 ? 1.0 : 4.0));
    float lip = max(0.0, 1.0 - abs(x - 0.25) * 2.2);
    return 0.16 * lip - 0.42 * notch;
}

vec2 bladeMask(vec2 uv, float widen, float seed, float variant, out float pixelWidth) {
    vec2 p = uv - vec2(0.49, 0.585);
    float radius = length(p) - RiftArc.z;
    // Measure across the arc before folding either edge or splitting the tips.
    pixelWidth = clamp(fwidth(radius), 0.00001, RiftArc.w);
    float angle = atan(p.x, -p.y);
    float t = clamp((angle - RiftArc.x) / RiftArc.y, -1.0, 1.0);
    float thickness = RiftArc.w + widen;
    float profile = (1.0 - abs(t)) * (1.0 + 0.88 * abs(t)) * (1.0 + 0.24 * t);
    // Break up the two shoulders independently, leaving the needle tips intact.
    // Recover the original color bytes before hashing. Interpolation roundoff
    // would otherwise create different notches on adjacent fragments.
    vec2 key = round(vec2(seed, variant) * 255.0);
    float a = hash21(key + 1.7);
    float b = hash21(key.yx + 4.3);
    float outside = rip((t + 0.68 - 0.47 * a) / 0.18)
                  + 0.72 * rip((t - 0.32 - 0.33 * b) / 0.11);
    float inside = rip((t - 0.10 - 0.34 * a) / 0.21)
                 + 0.62 * rip((t + 0.32 + 0.25 * b) / 0.12);
    float halfWidth = thickness * profile;
    float offset = halfWidth * 0.5 * (outside - inside);
    vec2 cut = bandMask(radius - offset, halfWidth * (1.0 + 0.5 * (outside + inside)), pixelWidth);
    vec2 outer = splinter((t + 0.56 - 0.27 * b) / (0.50 + 0.42 * a), radius, thickness, pixelWidth);
    vec2 inner = splinter((t + 0.13 - 0.24 * a) / (0.56 + 0.32 * b), -radius, thickness, pixelWidth);
    return max(cut, max(outer, inner));
}

// Fragment direction in a screen-like space. Independent of the quad's own size, so the sky
// does not stretch when the petal flies outward.
vec2 screenRay(vec3 p) {
    return p.xy / max(-p.z, 0.05);
}

vec2 layerCoord(vec3 p, float cells, float depth, float seed) {
    vec2 ray = screenRay(p) * cells;
    vec2 parallax = RiftCam.xz * (cells / depth);
    return ray + parallax + vec2(seed * 37.0, seed * 61.0);
}

// Keep the radiating tips inside the cell even on the brightest foreground stars.
vec3 starCell(vec2 coordinate, float emptyChance, float size, float pixel) {
    vec2 cell = floor(coordinate);
    float rank = hash21(cell + vec2(0.7, 1.3));
    if (rank < emptyChance) {
        return vec3(0.0);
    }
    float power = smoothstep(emptyChance, 1.0, rank);
    float pick = hash21(cell + 5.3);
    vec3 tint = pick < 0.24 ? vec3(1.0, 0.56, 0.25)
              : pick < 0.54 ? vec3(0.75, 0.43, 1.0) : vec3(0.28, 0.78, 1.0);
    vec2 center = (vec2(hash21(cell + 1.9), hash21(cell + 8.1)) - 0.5) * 0.42;
    vec2 d = abs(fract(coordinate) - 0.5 - center);
    float r = length(d);
    float scale = size * mix(0.48, 1.0, power);
    float twinkle = 0.87 + 0.13 * sin(RiftTime * 2.1 + pick * 31.0);
    float radius = max(0.068 * scale, pixel * 0.8);
    float core = 1.0 - smoothstep(0.0, radius, r);
    // A concave four-point silhouette with a longer vertical pair of rays.
    vec2 q = d * vec2(1.32, 1.0);
    float extent = 0.28 * scale * twinkle;
    float width = max(0.045 * scale, pixel * 0.72);
    float rays = (1.0 - smoothstep(0.0, width, min(q.x, q.y)))
               * (1.0 - smoothstep(0.0, extent, max(q.x, q.y)));
    float halo = max(0.0, 1.0 - r / (0.29 * scale));
    vec3 light = mix(tint, vec3(1.0), 0.70) * core;
    light += tint * (rays * 0.94 + halo * halo * 0.65) * power;
    return light * twinkle * mix(0.48, 1.0, power);
}

float cloudNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash21(i), hash21(i + vec2(1, 0)), f.x),
               mix(hash21(i + vec2(0, 1)), hash21(i + 1.0), f.x), f.y);
}

// Elongated clouds, with finer knots along their bright ridges.
vec3 nebula(vec2 p) {
    p = mat2(0.8, 0.6, -0.6, 0.8) * p;
    float knots = cloudNoise(p * 3.7);
    float dust = cloudNoise(p * 12.0);
    float ridge = cloudNoise(p * vec2(0.7, 2.3) + knots * 0.8);
    float haze = smoothstep(0.43, 0.94, ridge * 0.65 + knots * 0.23 + dust * 0.12);
    vec3 gas = mix(vec3(0.055, 0.25, 0.48), vec3(0.47, 0.135, 0.43), knots);
    return vec3(0.004, 0.006, 0.020) + gas * haze * (0.20 + 0.38 * dust);
}

void main() {
    // Evaluate derivatives before the mask discards neighboring fragments.
    const float CELLS = 20.0;
    float pixel = min(0.10, length(dFdy(screenRay(viewPosition))) * CELLS);
    vec2 uv = texCoord0;
    float seed = vertexColor.r;
    float variant = vertexColor.b;
    float alpha = vertexColor.a;
    if (alpha <= 0.004) {
        discard;
    }

    // Only Incursus supplies an arc. The staff keeps its texture mask.
    float stroke;
    float bodyMask;
    float rim;
    if (RiftArc.y > 0.0) {
        float widen = RiftWiden * (0.8 + 0.4 * variant);
        float pixelWidth;
        vec2 mask = bladeMask(uv, widen, seed, variant, pixelWidth);
        bodyMask = mask.x;
        float edge = mask.y / pixelWidth;
        rim = 1.0 - smoothstep(0.0, 0.95, abs(edge - 0.26));
        stroke = smoothstep(0.0, max(pixelWidth, widen), mask.y);
    } else {
        stroke = texture(Sampler0, uv).a;
        float feather = clamp(0.68 * fwidth(stroke), 0.025, 0.5);
        bodyMask = smoothstep(0.5 - feather, 0.5 + feather, stroke);
        rim = 1.0 - smoothstep(0.0, feather * 1.22, abs(stroke - 0.5));
    }
    if (bodyMask <= 0.01) {
        discard;
    }

    vec3 p = viewPosition;

    // Three backdrops at 3.5, 12 and 40 blocks behind the tear. Same cell count, so the
    // camera shift per block is ordered by depth: near stars stream, far stars hold.
    vec3 stars = vec3(0.0);
    if (RiftStars > 0.0) {
        stars += starCell(layerCoord(p, CELLS, 3.5, seed), 0.54, 1.0, pixel);
        stars += starCell(layerCoord(p, CELLS, 12.0, seed + 17.0), 0.56, 0.68, pixel) * 0.80;
        stars += starCell(layerCoord(p, CELLS, 40.0, seed + 41.0), 0.48, 0.32, pixel) * 0.54;
        stars *= RiftStars;
    }
    float slit = smoothstep(0.40, 0.80, stroke);
    if (RiftStarsOnly > 0.5) {
        if (stars == vec3(0.0)) {
            discard;
        }
        fragColor = vec4(stars * slit, bodyMask * alpha);
        return;
    }

    vec3 sky = nebula(layerCoord(p, 4.5, 12.0, seed + 5.0)) + stars;

    // Keep the dark lip, with a narrow cold reflection on the inside of the cut.
    vec3 color = mix(vec3(0.002, 0.003, 0.010), sky, slit);
    color += vec3(0.32, 0.38, 0.63) * rim;
    color += vec3(0.14, 0.13, 0.18) * (vertexColor.g * RiftRimLight);

    fragColor = vec4(color, bodyMask * alpha);
}
