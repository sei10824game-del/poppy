#!/usr/bin/env python3
"""Generates textures/entity/skin_atlas.png (all surface materials + fur shells), halo.png and the gas puffs textures/particle/mist_*.png. Needs numpy + Pillow.

Atlas: 8 x 4 tiles of 256 texels; one tile spans 32 model px. Texture v grows with model height, so image row 0 = bottom.
Row 0: base materials, index = CreatureDef.Part.mat (0 plain 1 fur 2 cloth 3 plastic 4 metal 5 shaggy fur 6 yarn 7 combed hair); 8 curls and 9 rope sit in tiles 14 and 15.
Below these 4 rows tools/paint.sh adds the face paintings: run it after this script.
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
    """Strands seeded at random points; each layer holds the stretch of every strand between two heights, combed down, so the stack reads as long hairs."""
    px, py = rng.uniform(0, N, count), rng.uniform(0, N, count)
    clump = 0.93 + 0.07 * np.clip(noise(5, 13), -2, 2)
    length, ph = rng.uniform(0.45, 1.0, count), rng.uniform(0, 6.28, count)
    tint = rng.uniform(0.9, 1.0, count) * clump[py.astype(int) % N, px.astype(int) % N]
    lean = noise(14, 14)[py.astype(int) % N, px.astype(int) % N]
    out = []
    for k in range(SHELLS):
        a, c, top = np.zeros((N, N)), np.full((N, N), 0.8), np.zeros((N, N))
        for t in np.linspace(k / SHELLS, (k + 1) / SHELLS, 9 if droop > 5 else 3):
            r = np.where(t < length, radius * np.clip(1 - t / length, 0, 1) ** 0.6, 0)
            on = r > 0.4
            x = px + lean * 2.6 * K * t * t + curl * np.sin(ph + t * 5)
            y = py - droop * t ** 1.5 + curl * np.cos(ph + t * 5)
            R = int(np.ceil(radius))
            for oy in range(-R, R + 1):
                for ox in range(-R, R + 1):
                    ix, iy = np.floor(x).astype(int) + ox, np.floor(y).astype(int) + oy
                    hit = on & ((ix + .5 - x) ** 2 + (iy + .5 - y) ** 2 <= r * r + 0.15)
                    a[iy[hit] % N, ix[hit] % N] = 1
                    c[iy[hit] % N, ix[hit] % N] = tint[hit] * (root + (1 - root) * t ** 0.8)
        out.append((np.clip(c, 0, 1), a))
    return out


atlas = np.zeros((4 * N, 8 * N, 4))


def put(i, c, a=None):
    r, q = i // 8 * N, i % 8 * N
    atlas[r:r + N, q:q + N, :3] = c[..., None]
    atlas[r:r + N, q:q + N, 3] = 1 if a is None else a


for i, t in enumerate([plain(), fur(5, 5, 0.035), cloth(), plastic(), metal(), fur(16, 4, 0.07), yarn()]):
    put(i, t)
for row, args in ((1, (4600, 1.4, 26, 0, 0.66)), (2, (3000, 1.5, 54, 0, 0.56)), (3, (3400, 1.3, 2, 4.4, 0.84))):
    for k, (c, a) in enumerate(shells(*args)):
        put(row * 8 + k, c, a)


def hair():
    """Combed strands along v: bundles, single hairs, dark gaps between them."""
    warp = (2.2 * K * noise(30, 40)).astype(int)
    a = 0.12 * noise(0.45, 60) + 0.13 * noise(1.6, 70) + 0.10 * noise(5, 60)
    a = a[yy, (xx + warp) % N]
    return band(0.80 + a - 0.16 * (noise(0.6, 45) > 1.7), 0.34, 1)


def curls():
    """Frizz: thousands of small arcs, later ones brighter (on top)."""
    a = np.full((N, N), 0.42)
    for i in range(2600):
        x, y, r, t, n = rng.uniform(0, N), rng.uniform(0, N), rng.uniform(3, 9), rng.uniform(0, 6.28), rng.uniform(2, 5)
        s = np.linspace(t, t + n, int(r * n * 1.6))
        a[(y + r * np.sin(s)).astype(int) % N, (x + r * np.cos(s)).astype(int) % N] = 0.5 + 0.5 * (i / 2600) * rng.uniform(0.6, 1)
    return band(a, 0, 1)



def rope():
    """Laid rope: a strand every 16 texels round, slanting; Mesh.tube wraps exactly three of them round a rope."""
    p = (xx / 16 + yy * 9 / N) % 1
    fibre = noise(0.5, 3)
    return band(0.42 + 0.5 * np.sqrt(np.clip(1 - (2 * p - 1) ** 2, 0, 1)) + 0.07 * fibre - 0.1 * (fibre < -1.6), 0.25, 1)


_state = rng.bit_generator.state  # keeps everything drawn after this unchanged
put(7, hair())
put(14, curls())
put(15, rope())
rng.bit_generator.state = _state
path = os.path.join(OUT, "skin_atlas.png")
sheet = Image.open(path).convert("RGBA") if os.path.exists(path) else Image.new("RGBA", (8 * N, 4 * N))  # keeps the paintings below
sheet.paste(Image.fromarray((atlas * 255).round().astype("uint8"), "RGBA"), (0, 0))
sheet.save(path, optimize=True)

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
