float towerStarHash(vec2 cell) {
    cell = fract(cell * vec2(123.34, 456.21));
    cell += dot(cell, cell + 45.32);
    return fract(cell.x * cell.y);
}

vec3 towerStarlight(vec2 coordinate, float emptyChance, float size, float time) {
    float aa = min(0.085, max(fwidth(coordinate.x), fwidth(coordinate.y)) * 0.85);
    vec2 cell = floor(coordinate);
    if (towerStarHash(cell + vec2(0.7, 1.3)) < emptyChance) {
        return vec3(0.0);
    }

    vec2 offset = (vec2(towerStarHash(cell + 1.9), towerStarHash(cell + 8.1)) - 0.5) * 0.43;
    float kind = towerStarHash(cell + 5.3);
    float angle = towerStarHash(cell + 9.6) * 6.283185;
    float s = sin(angle);
    float c = cos(angle);
    vec2 p = mat2(c, -s, s, c) * (fract(coordinate) - 0.5 - offset);
    float reach = size * mix(0.56, 1.40, towerStarHash(cell + 13.7));
    float blade = abs(p.x) * (p.x > 0.0 ? 0.86 : 1.20) + abs(p.y + 0.18 * p.x) * mix(1.5, 3.2, kind);
    float shape = 1.0 - smoothstep(reach * 0.26, reach + aa, blade);
    if (kind > 0.71) {
        // A few nearer stars have a short, off-center second ray.
        vec2 arm = p - vec2(0.16, -0.16) * reach;
        float distance = abs(arm.y) + abs(arm.x - 0.29 * arm.y) * 3.1;
        shape = max(shape, 0.65 * (1.0 - smoothstep(reach * 0.16, reach * 0.78 + aa, distance)));
    }

    float hue = towerStarHash(cell + 31.9);
    vec3 tint = mix(vec3(0.48, 0.66, 0.95), vec3(0.84, 0.59, 0.92), hue);
    float phase = towerStarHash(cell + 21.7);
    float twinkle = 0.83 + 0.17 * sin(time * mix(0.9, 1.6, phase) + phase * 6.283185);
    return tint * shape * twinkle * mix(0.47, 0.95, phase) * reach / (reach + aa);
}
