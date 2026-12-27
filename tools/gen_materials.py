#!/usr/bin/env python3
"""Generates textures/entity/skin_atlas.png (all surface materials + fur shells), halo.png and the gas puffs textures/particle/mist_*.png. Needs numpy + Pillow.

Atlas: 8 x 4 tiles of 256 texels; one tile spans 32 model px. Texture v grows with model height, so image row 0 = bottom.
Row 0: base materials, index = CreatureDef.Part.mat (0 plain 1 fur 2 cloth 3 plastic 4 metal 5 shaggy fur 6 yarn).
Rows 1-3: SHELLS fur layers each for fur, shaggy, yarn (layer 0 = nearest the skin); alpha = strand coverage.
"""
import os
import numpy as np
from PIL import Image

N, SHELLS, K = 256, 6, 2  # K = texels per 1/4 model px
rng = np.random.default_rng(7)
OUT = os.path.join(os.path.dirname(__file__), "../src/main/resources/assets/poppyplaytime/textures/entity")


def blur(a, sx, sy):
    """Wrap-around gaussian blur (tiles stay seamless)."""
    fy, fx = np.fft.fftfreq(N)[:, None], np.fft.fftfreq(N)[None, :]
    return np.fft.ifft2(np.fft.fft2(a) * np.exp(-2 * np.pi ** 2 * ((fx * sx) ** 2 + (fy * sy) ** 2))).real


def noise(sx, sy):
    a = blur(rng.standard_normal((N, N)), sx * K, sy * K)
    return (a - a.mean()) / a.std()


def band(a, lo, hi):
    return np.clip(a, lo, hi)


yy, xx = np.mgrid[0:N, 0:N]


def plain():
    return band(0.965 + 0.012 * noise(3, 3), 0, 1)


def fur(strand, clump, amp):
    return band(0.86 + amp * noise(0.7, strand) + amp * 0.8 * noise(clump, clump * 2.2), 0.55, 1)


def cloth():
    weave = 0.5 + 0.5 * np.sin(xx * np.pi / 2) * np.sin(yy * np.pi / 2)
    return band(0.88 + 0.07 * weave + 0.02 * noise(0.6, 0.6) + 0.025 * noise(9, 9), 0, 1)


def plastic():
    a = 0.955 + 0.012 * noise(12, 12)
    for _ in range(40):  # hairline scuffs
        x, y, t, n = rng.uniform(0, N), rng.uniform(0, N), rng.uniform(0, np.pi), rng.integers(12, 44)
        for i in range(n):
            a[int(y + i * np.sin(t)) % N, int(x + i * np.cos(t)) % N] -= 0.045
    return band(a, 0, 1)


def metal():
    a = 0.86 + 0.035 * noise(14, 0.6) + 0.05 * noise(10, 10)
    pits = noise(1.6, 1.6) + 0.8 * noise(9, 9)
    return band(np.where(pits > 2.5, a - 0.2, a), 0.4, 1)


def yarn():
    """Knit: rows of V-shaped stitches."""
    w, h = 8 * K, 8 * K
    u, v = (xx % w) / w - 0.5, ((yy - np.abs((xx % w) - w / 2 + 0.5) * 1.2) % h) / h - 0.5
    st = np.sqrt(np.clip(1 - (2 * v) ** 2, 0, 1)) * (1 - 0.55 * np.exp(-(u / 0.07) ** 2)) * (1 - 0.35 * np.exp(-((np.abs(u) - 0.5) / 0.08) ** 2))
    return band(0.6 + 0.38 * st + 0.02 * noise(0.6, 0.6), 0.45, 1)


def shells(count, radius, droop, curl, root):
    """Strands seeded at random points; each layer keeps thinner strands, shifted down (gravity) and brighter towards the tip."""
    px, py = rng.uniform(0, N, count), rng.uniform(0, N, count)
    length, tint, ph = rng.uniform(0.45, 1.0, count), rng.uniform(0.86, 1.0, count), rng.uniform(0, 6.28, count)
    lean = noise(14, 14)[py.astype(int) % N, px.astype(int) % N]
    out = []
    for k in range(SHELLS):
        t = (k + 0.5) / SHELLS
        a, c = np.zeros((N, N)), np.full((N, N), 0.8)
        for i in range(count):
            r = radius * (1 - t / length[i]) ** 0.6 if t < length[i] else 0
            if r < 0.42:
                continue
            x = px[i] + lean[i] * 2.2 * K * t * t + curl * np.sin(ph[i] + t * 5)
            y = py[i] - droop * t ** 1.6 + curl * np.cos(ph[i] + t * 5)
            R = int(np.ceil(r))
            for oy in range(-R, R + 1):
                for ox in range(-R, R + 1):
                    ix, iy = int(np.floor(x)) + ox, int(np.floor(y)) + oy
                    if (ix + .5 - x) ** 2 + (iy + .5 - y) ** 2 <= r * r + 0.15:
                        a[iy % N, ix % N] = 1
                        c[iy % N, ix % N] = tint[i] * (root + (1 - root) * t ** 0.8)
        out.append((c, a))
    return out


atlas = np.zeros((4 * N, 8 * N, 4))


def put(i, c, a=None):
    r, q = i // 8 * N, i % 8 * N
    atlas[r:r + N, q:q + N, :3] = c[..., None]
    atlas[r:r + N, q:q + N, 3] = 1 if a is None else a


for i, t in enumerate([plain(), fur(5, 5, 0.035), cloth(), plastic(), metal(), fur(9, 7, 0.05), yarn()]):
    put(i, t)
for row, args in ((1, (7600, 1.75, 10, 0, 0.74)), (2, (4600, 2.15, 20, 0, 0.62)), (3, (3400, 1.3, 2, 4.4, 0.84))):
    for k, (c, a) in enumerate(shells(*args)):
        put(row * 8 + k, c, a)
Image.fromarray((atlas * 255).round().astype("uint8"), "RGBA").save(os.path.join(OUT, "skin_atlas.png"), optimize=True)

g = np.mgrid[0:32, 0:32] / 15.5 - 1
h = np.clip(1 - np.hypot(*g), 0, 1) ** 2.2
Image.fromarray(np.dstack([(h * 255).astype("uint8")] * 3 + [np.full((32, 32), 255, "uint8")]), "RGBA").save(os.path.join(OUT, "halo.png"))
q = np.hypot(*(np.mgrid[0:64, 0:64] / 31.5 - 1))
for i in range(4):  # gas puffs: billows = the brighter of several soft lumps, fading out towards the edge
    lump = np.zeros((64, 64))
    for _ in range(14):
        a, r, w = rng.uniform(0, 6.28), rng.uniform(0, 17), rng.uniform(7, 14)
        lump = np.maximum(lump, np.clip(1 - np.hypot(np.mgrid[0:64, 0:64][0] - 32 - r * np.sin(a), np.mgrid[0:64, 0:64][1] - 32 - r * np.cos(a)) / w, 0, 1) * rng.uniform(0.6, 1))
    alpha = np.clip(lump ** 0.7 * (1.15 - q), 0, 1)
    Image.fromarray(np.dstack([(200 + 55 * lump).astype("uint8")] * 3 + [(alpha * 255).astype("uint8")]), "RGBA").save(os.path.join(OUT, f"../particle/mist_{i}.png"))
print("coverage per layer:", [[round(float(atlas[r * N:(r + 1) * N, k * N:(k + 1) * N, 3].mean()), 2) for k in range(SHELLS)] for r in (1, 2, 3)])
