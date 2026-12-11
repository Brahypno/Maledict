"""Bake the painted sky, flowing sunlight and colored strokes with NumPy and Pillow. Run from the repo root."""

from pathlib import Path
from math import cos, pi, radians, sin

import numpy as np
from PIL import Image, ImageDraw


FACE = 512
GUTTER = 2
RADIUS_SAMPLES = 1536
ANGLE_SAMPLES = 2048
SUN_ELEVATION = radians(11)
OUTPUT = Path('src/main/resources/assets/maledict/textures/environment/yaldabaoth_sky.png')
SUNLIGHT_OUTPUT = OUTPUT.with_name('yaldabaoth_sunlight.png')
STROKES_OUTPUT = OUTPUT.with_name('yaldabaoth_strokes.png')


def polar_paint():
    rng = np.random.default_rng(9497)
    paint = Image.new('RGBA', (RADIUS_SAMPLES, ANGLE_SAMPLES))
    moving_strokes = Image.new('RGBA', paint.size)

    def stroke(layer, path, color, opacity):
        # Rasterize the tapered outline in unwrapped coordinates, then wrap at 360 degrees.
        upper = [(r * RADIUS_SAMPLES / 180, (a + w) * ANGLE_SAMPLES / 360) for r, a, w in path]
        lower = [(r * RADIUS_SAMPLES / 180, (a - w) * ANGLE_SAMPLES / 360) for r, a, w in path]
        polygon = upper + lower[::-1]
        left = int(min(x for x, _ in polygon)) - 1
        top = int(min(y for _, y in polygon)) - 1
        right = int(max(x for x, _ in polygon)) + 2
        bottom = int(max(y for _, y in polygon)) + 2
        patch = Image.new('RGBA', (right - left, bottom - top))
        ImageDraw.Draw(patch).polygon([(x - left, y - top) for x, y in polygon], (*color, opacity))
        for offset in (-ANGLE_SAMPLES, 0, ANGLE_SAMPLES):
            layer.alpha_composite(patch, (left, top + offset))

    pale = [(255, 246, 208), (242, 211, 131), (177, 205, 199), (210, 180, 200), (232, 175, 138)]
    strong = [(241, 203, 95), (205, 88, 67), (65, 94, 158), (99, 147, 144), (245, 230, 175)]
    for layer, count, palette, width, length, opacity in (
        (paint, 210, pale, (0.5, 3.2), (4, 32), (55, 150)),
        (moving_strokes, 340, strong, (0.13, 0.85), (1.2, 12), (122, 245)),
    ):
        for index in range(count):
            angle = rng.uniform(0, 360)
            start = rng.uniform(8, 168)
            extent = min(rng.uniform(*length), 177 - start)
            angular_width = rng.uniform(*width) / max(0.24, sin(radians(start)))
            drift = rng.normal(0, 1.8 if start < 105 else 8.0)
            path = [
                (start + extent * step, angle + drift * step + rng.uniform(-0.35, 0.35),
                 angular_width * taper * rng.uniform(0.72, 1.17))
                for step, taper in zip((0, 0.10, 0.37, 0.69, 0.92, 1), (0.22, 0.85, 1, 0.92, 0.51, 0.08))
            ]
            pigment = palette[index % len(palette)]
            warm = pigment[0] > pigment[2] + 25
            strength = rng.uniform(*opacity)
            if warm and start + extent < 76:
                strength *= 0.38
            stroke(layer, path, pigment, int(strength))

    # Broken corona segments are tangential, so here the outline varies in radius.
    for ring, color in zip((11.5, 16, 22, 29), ((255, 239, 161), (238, 196, 101),
                                               (239, 197, 105), (248, 223, 150))):
        for segment in range(11):
            angle = segment * 360 / 11 + rng.uniform(-12, 12)
            length = rng.uniform(9, 28)
            width = rng.uniform(0.27, 1.15)
            radius = ring + rng.uniform(-1.25, 1.25)
            polygon = []
            for side in (1, -1):
                steps = np.linspace(0, 1, 12)[::side]
                for step in steps:
                    a = angle + length * step
                    r = radius + 0.55 * sin(radians(a * 5 + ring)) + 0.4 * step
                    edge = width * (0.18 + 0.82 * sin(pi * step) ** 0.48) * rng.uniform(0.75, 1.12)
                    polygon.append(((r + side * edge) * RADIUS_SAMPLES / 180, a * ANGLE_SAMPLES / 360))
            for offset in (-ANGLE_SAMPLES, 0, ANGLE_SAMPLES):
                ImageDraw.Draw(paint).polygon([(x, y + offset) for x, y in polygon], (*color, 184))
    layers = np.asarray(paint, dtype=np.float32) / 255
    layers[..., :3] *= layers[..., 3:4]
    return layers, moving_strokes


def bake_strokes(strokes):
    # Radius is stored on U and the full turn around the sun wraps on V.
    strokes = strokes.resize((768, 1536), Image.Resampling.LANCZOS)
    pixels = np.asarray(strokes, dtype=np.float32)
    pixels[..., :3] *= pixels[..., 3:4] / 255
    Image.fromarray(np.rint(pixels).astype(np.uint8)).save(STROKES_OUTPUT, optimize=True)


def bake_sunlight():
    # U is a repeating length of flowing paint. V goes once around the sun.
    width, height = 512, 1024
    u = (np.arange(width, dtype=np.float32)[None, :] + 0.5) * (2 * pi / width)
    angle = (np.arange(height, dtype=np.float32)[:, None] + 0.5) * (2 * pi / height)
    pixels = np.zeros((height, width, 4), dtype=np.float32)
    rng = np.random.default_rng(2907)
    pigments = np.array([(255, 239, 177), (251, 214, 116), (255, 248, 206), (243, 179, 79)], dtype=np.float32) / 255
    for ray in range(25):
        center = (ray + rng.uniform(-0.38, 0.38)) * (2 * pi / 25)
        half_width = rng.uniform(0.021, 0.062)
        along = u + rng.uniform(0, 2 * pi)
        swell = (0.5 + 0.5 * np.sin(along + 0.32 * np.sin(2 * along))) ** 3
        drift = half_width * (0.16 * np.sin(2 * along) + 0.12 * np.sin(5 * along))
        distance = np.abs((angle - center + pi) % (2 * pi) - pi - drift) / half_width

        # A continuous inner strand carries the changing body and bristles of each stroke.
        strand = (1 - soften((distance - 0.17) / 0.37)) * 0.58
        shoulder = 0.66 + 0.60 * swell + 0.10 * np.cos(3 * along)
        body = (1 - soften((distance / shoulder - 0.42) / 0.62)) * (0.22 + 0.60 * swell)
        grain = 0.91 + 0.055 * np.sin(27 * along + 1.8 * np.sin(113 * angle)) + 0.035 * np.cos(227 * angle)
        alpha = np.maximum(strand, body) * grain
        color = mix(pigments[ray % len(pigments)], (1.0, 0.986, 0.915), 0.54 * swell)
        pixels *= 1 - alpha[..., None]
        pixels[..., :3] += color * alpha[..., None]
        pixels[..., 3] += alpha

    Image.fromarray(np.rint(pixels * 255).astype(np.uint8)).save(SUNLIGHT_OUTPUT, optimize=True)


def mix(color, pigment, amount):
    amount = np.asarray(amount)[..., None]
    return color + (np.asarray(pigment, dtype=np.float32) - color) * amount


def soften(value):
    value = np.clip(value, 0, 1)
    return value * value * (3 - 2 * value)


def bake_face(direction, paint):
    x, y, z = direction / np.linalg.norm(direction, axis=0)
    solar = y * sin(SUN_ELEVATION) + z * cos(SUN_ELEVATION)
    distance = np.arccos(np.clip(solar, -1, 1))
    angle = np.arctan2(y * cos(SUN_ELEVATION) - z * sin(SUN_ELEVATION), x)

    # All the paint washes and grain use the same 3D coordinates across cube edges.
    ridges = np.sin(12 * x + 5 * y - 8 * z + np.sin(24 * y + 17 * z))
    wash = np.sin(8 * x - 11 * y + 13 * z + 0.8 * ridges)
    cool = np.sin(21 * x + 15 * y + 7 * z + 1.8 * wash)
    cloud = np.sin(32 * x - 36 * y - 13 * z + 1.9 * ridges)
    base = (199, 214, 203)
    color = mix(base, (134, 181, 193), soften((wash + 0.52 * cloud + 0.2) / 1.75) * 0.79)
    color = mix(color, (206, 168, 196), soften((cool + 0.45 * ridges - 0.07) / 1.25) * 0.66)
    color = mix(color, (247, 227, 167), soften((-cloud + 0.65 * wash - 0.12) / 1.55) * 0.51)
    deck = soften((-y + 0.13) * 1.2)
    color = mix(color, (146, 157, 177), deck * 0.45)
    warmth = np.exp(-((distance + ridges * 0.057) / 0.88) ** 2)
    color = mix(color, (255, 237, 183), warmth * (0.64 + 0.17 * wash))

    radius_index = np.clip(distance * (RADIUS_SAMPLES / pi), 0, RADIUS_SAMPLES - 1.01)
    angle_index = (angle * (ANGLE_SAMPLES / (2 * pi))) % ANGLE_SAMPLES
    rx, ax = radius_index.astype(int), angle_index.astype(int) % ANGLE_SAMPLES
    sample = mix(mix(paint[ax, rx], paint[ax, rx + 1], radius_index - rx),
                 mix(paint[(ax + 1) % ANGLE_SAMPLES, rx], paint[(ax + 1) % ANGLE_SAMPLES, rx + 1], radius_index - rx),
                 angle_index % 1)
    grain = np.sin(435 * x + 360 * y - 155 * z + np.sin(287 * x - 214 * z))
    dry = np.sin(89 * x - 163 * y - 98 * z + 1.2 * cloud)
    paint_strength = soften((pi - distance) / 0.62) * (0.92 + 0.06 * dry)
    color = color * (1 - sample[..., 3] * paint_strength)[..., None]
    color += sample[..., :3] * (255 * paint_strength)[..., None]

    uneven = distance + 0.007 * np.sin(13 * angle) + 0.005 * np.cos(9 * angle + 0.3)
    color = mix(color, (255, 230, 143), soften((0.207 - uneven) / 0.103) * 0.78)
    color = mix(color, (255, 251, 222), soften((0.149 - uneven) / 0.039))
    color = mix(color, (255, 254, 238), soften((0.120 - distance) / 0.085))
    color += (2.0 * grain + 2.6 * dry)[..., None] * (0.85 - 0.66 * soften((0.14 - distance) / 0.11))[..., None]
    return np.clip(color, 0, 255).astype(np.uint8)


def main():
    stride = FACE + 2 * GUTTER
    coordinates = (np.arange(stride, dtype=np.float32) + 0.5 - GUTTER) * (2 / FACE) - 1
    u, v = np.meshgrid(coordinates, coordinates)
    one = np.ones_like(u)
    # Face order and UV orientation match YaldabaothSky. Gutters continue the same spherical paint.
    directions = [(one, -v, -u), (-one, -v, u), (u, one, v), (u, -one, -v), (u, -v, one), (-u, -v, -one)]
    paint, strokes = polar_paint()
    atlas = Image.new('RGB', (stride * 3, stride * 2))
    for face, direction in enumerate(directions):
        atlas.paste(Image.fromarray(bake_face(np.array(direction), paint)), (face % 3 * stride, face // 3 * stride))
    atlas.save(OUTPUT, optimize=True)
    bake_sunlight()
    bake_strokes(strokes)


if __name__ == '__main__':
    main()
