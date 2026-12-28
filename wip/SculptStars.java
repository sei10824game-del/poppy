package com.poppy.mod.creature;

import java.util.function.Consumer;

/** The headline characters: Long Legs family, CatNap, Boxy Boo, Bunzo, PJ, Poppy, Prototype, Miss Delight, Doey, Yarnaby. */
final class SculptStars {
    static final float N = Float.NaN, PI = Canon.PI;
    static final int BLK = Sculpt.BLK, WHT = Sculpt.WHT;
    static void c(String id, float total, Consumer<S> f) { Sculpt.MAP.put(id, d -> f.accept(new S(d, total))); }
    /** Joins several tubes into one part. */
    static float[] join(float[]... t) { int n = 0; for (float[] x : t) n += x.length + 4; float[] o = new float[n - 4]; int at = 0; for (float[] x : t) { if (at > 0) for (int i = 0; i < 4; i++) o[at++] = N; System.arraycopy(x, 0, o, at, x.length); at += x.length; } return o; }
    static float[] t(float... g) { return g; }
    /** Same tubes, stretched k times without getting thicker. */
    static float[] longer(float k, float[]... t) { float[] g = join(t); for (int i = 0; i < g.length; i++) if (i % 4 != 3) g[i] *= k; return g; }
    /** Closed ring in the xz plane at height y. */
    static float[] ring(float y, float rx, float rz, float r) { float[] g = new float[13 * 4]; for (int i = 0; i <= 12; i++) { double a = Math.PI * 2 * i / 12; g[i * 4] = (float) Math.sin(a) * rx; g[i * 4 + 1] = y; g[i * 4 + 2] = (float) -Math.cos(a) * rz; g[i * 4 + 3] = r; } return g; }

    /** Long Legs family: ball abdomen, small chest, rubber-tube limbs that arch high above the body, big four-fingered hands and doll shoes. */
    static S longLegs(S s, int limb, int body, int hand, int shoe, int cuff, int face, int hair, int iris, boolean dad, boolean toy, boolean wild) {
        float up0 = toy ? 44 : 50, fl = wild ? 1.45f : 1; int calm = wild ? 0 : 1, mad = wild ? 0 : 2;
        s.m(S.PLASTIC).ball("body", null, 0, up0, toy ? 1 : 4, 9.2f, 9.2f, 9.2f, body).tube("spine", "body", 0, 6, -3, limb, 0, 0, 0, 1.4f, 0, 5, -2.6f, 1.3f, 0, 10, -4, 1.4f);
        if (dad) s.box("chest", "body", 0, 17, -7, 10, 7.6f, 7, 0, 0, 0, body); else s.ball("chest", "body", 0, 17, -7, 5.2f, 4.6f, 4.6f, body).cord("chestBand", "chest", cuff, 0.5f, -90, -30, -45, -34, 0, -36, 45, -34, 90, -30);
        for (int i = 0; i < 2; i++) { // arms (front) and legs (back) share the arched-tube build
            boolean arm = i == 0; String up = arm ? "arm#" : "leg#", low = arm ? "fore#" : "shin#", end = arm ? "hand#" : "foot#"; float y0 = arm ? 67 : 50, z = arm ? -7 : 8, kx = arm ? 21 : 17, ky = arm ? 11 : 15, kz = arm ? -8 : 9, len = y0 + ky - (arm ? 6 : 7);
            if (toy) { // the shop toy stands upright with its arms free
                kx = arm ? 10 : 4; ky = arm ? -12 : -18; kz = arm ? -0.6f : -1; len = arm ? 20 : 11;
                s.tube(up, arm ? "body" : null, arm ? 4.4f : 3.4f, arm ? 17 : 36, arm ? -7 : 1, limb, arm ? t(-1, 0, 0, 1.4f, 4, 1.4f, 0, 1.35f, 8, -3.4f, -0.2f, 1.35f, kx, ky, kz, 1.4f) : t(0, 2, 0, 1.4f, 2, -5, 0, 1.35f, 4.4f, -12, -0.6f, 1.35f, kx, ky, kz, 1.4f))
                 .tube(low, up, kx, ky, kz, limb, 0, 0, 0, 1.4f, 0.8f, -len * 0.4f, 0.4f, 1.35f, 0.4f, -len * 0.75f, 0.2f, 1.35f, 0, -len, 0, 1.5f);
            } else {
                s.tube(up, arm ? "body" : null, arm ? 4.4f : 6, arm ? 17 : 50, arm ? -7 : 8, limb, -1, 0, 0, 1.4f, kx * 0.28f, ky * 0.75f, kz * 0.3f, 1.35f, kx * 0.62f, ky + 4.6f, kz * 0.62f, 1.35f, kx * 0.88f, ky + 4.2f, kz * 0.88f, 1.35f, kx, ky, kz, 1.4f);
                if (arm) s.walk(0.42f, PI); else s.walk(0.42f, 0);
                s.tube(low, up, kx, ky, kz, limb, 0, 0, 0, 1.4f, 2.4f, -len * 0.14f, 0, 1.35f, 4.4f, -len * 0.4f, 0, 1.35f, 4.4f, -len * 0.72f, 0, 1.35f, 3.4f, -len, 0, 1.5f);
            }
            float ex = toy ? 0 : 3.4f;
            if (arm) s.ball("cuff#", low, ex, -len + 1.4f, 0, 2.7f, 1.1f, 2.7f, cuff).ball(end, low, ex, -len, 0, 3.4f, 2.8f, 3.6f, 0, -2, -1, hand).rot(toy ? -1.2f : 0, 0, 0)
                .tube("finger#", end, 0, -2, -1, hand, longer(fl, t(-2.2f, 0, -1.6f, 1.4f, -5, 2, -5, 1.25f, -7, 0, -8, 1.2f, -7.6f, -3, -10, 1.2f), t(-0.4f, 0, -2.4f, 1.4f, -1.4f, 2.6f, -6.4f, 1.3f, -2, 0.6f, -10.4f, 1.25f, -2.2f, -3, -12.6f, 1.2f), t(1.4f, 0, -2.2f, 1.4f, 3, 2.4f, -6, 1.3f, 4.4f, 0.4f, -9.4f, 1.25f, 5, -3, -11.6f, 1.2f), t(2.6f, 0, 0, 1.4f, 6, 1.4f, -1, 1.25f, 8.4f, -0.8f, -2, 1.2f, 9.6f, -3, -2.6f, 1.2f)));
            else s.ball("sock#", low, ex, -len + 2.6f, 0, 2.6f, 2.4f, 2.6f, cuff).ball("sockB#", low, ex, -len + 0.6f, 0, 3f, 1.2f, 3f, cuff).tube(end, low, ex, -len, 0, shoe, 0, -0.6f, 1.6f, 3f, 0, -2.8f, -1.6f, 3.6f, 0, -3.2f, -6, 3.6f, 0, -3.4f, -8, 3.2f).box("sole#", end, 0, -6.6f, -3, 7, 1.2f, 14, 0, 0, 0, Canon.shade(shoe, 0.55f)).det();
        }
        s.tube("neck", "body", 0, 21, -8, limb, 0, 0, 0, 1.3f, 1.6f, 3.6f, -0.6f, 1.15f, -1.2f, 7.6f, -1, 1.15f, 0, 12, -1.4f, 1.3f);
        s.ball("head", "neck", 0, 12, -1.4f, 8.6f, 8.8f, 8.2f, 0, 7.4f, 0, face);
        float ew = dad ? 3.3f : 2.7f; s.ball("eyeW#", "head", 0, 0, 0, ew, ew * 1.05f, 1.5f, WHT).on(dad ? 25 : 23, dad ? 21 : 12, 0).ball("iris#", "eyeW#", 0, 0, -0.65f, dad ? 2.75f : 2f, dad ? 2.85f : 2.1f, 1.1f, dad ? BLK : iris).ball("pupil#", "iris#", 0, dad ? 0.2f : 0, -0.65f, dad ? 0.9f : wild ? 1.6f : 1f, dad ? 0.9f : wild ? 1.7f : 1.05f, 0.55f, dad ? 0x3a3a42 : wild ? 0x2a2a2e : BLK).ball("glint#", "iris#", 0.7f, dad ? -0.9f : 0.8f, -0.95f, 0.36f, 0.36f, 0.2f, 0xffffff);
        if (dad) {
            s.skin("grin", "head", 0x140a0c, -34, -16, -17, -18, -20, -34, 0, -21, -40, 18, -20, -34, 34, -16, -17).bowl(3).teeth("teeth", "head", 0xe0d4a0, 0.7f, 0.85f, -26, -18, 1.7f, -17, -20, 1.8f, -8, -21, 1.9f, 0, -21, 1.9f, 8, -21, 1.9f, 17, -20, 1.8f, 26, -18, 1.5f)
             .tube("curl#", "head", 0.3f, 6, -8.6f, 0x2b3bc4, 0, 0, 0, 0.9f, 3, -0.7f, 0.2f, 1.2f, 6.6f, -0.8f, 1.2f, 1.15f, 9.8f, 0.2f, 2.2f, 1.05f, 11.4f, 2.6f, 2.4f, 0.95f, 10.4f, 4.8f, 2.2f, 0.85f, 8.4f, 4.4f, 2, 0.75f, 8.4f, 2.6f, 1.8f, 0.55f)
             .m(S.FELT).lathe("hatBrim", "head", 0, 12.2f, 0, 0x454750, 0, 9, 0, 12.6f, 0.9f, 13.4f, 1.2f, 12.8f, 0.8f, 9).flat().rot(0.1f, 0, 0.06f).lathe("hat", "hatBrim", 0, 0.6f, 0, 0x454750, 0, 8.4f, 3, 8.1f, 7, 7.3f, 10, 6.2f, 11.2f, 4.6f, 11.4f, 2).sq(0.88f, 1).lathe("hatBand", "hatBrim", 0, 0.6f, 0, 0x1e1f24, 0, 8.7f, 2.4f, 8.5f).flat().sq(0.88f, 1)
             .m(S.PLASTIC).ball("bow#", "chest", 2.4f, 0, -3.9f, 2, 1.3f, 0.8f, 0xe8c83a).ball("bowKnot", "chest", 0, 0, -4.2f, 0.9f, 0.9f, 0.7f, 0xe8c83a);
        } else {
            s.skin("grin", "head", 0x1a0508, -46, 0, -1, -30, -7, -26, -14, -10, -38, 0, -11, -42, 14, -10, -38, 30, -7, -26, 46, 0, -1).bowl(4.6f).cord("lips", "head", hair, 0.42f, -47, 0, -30, -6, -14, -9, 0, -10, 14, -9, 30, -6, 47, 0, 31, -27, 15, -39, 0, -43, -15, -39, -31, -27, -47, 0)
             .skin("teeth", "head", WHT, -36, -4.5f, -8, -20, -8.6f, -14, 0, -10.8f, -17, 20, -8.6f, -14, 36, -4.5f, -8).cord("brow#", "head", hair, 0.42f, 10, 31, 22, 37, 35, 33).cord("lash#", "head", BLK, 0.24f, 34, 24, 41, 29, N, N, 37, 19, 45, 22)
             .skin("hairline", "head", hair, -180, 89, 12, -120, 89, 6, -75, 89, 24, -45, 89, 47, 0, 89, 56, 45, 89, 47, 75, 89, 24, 120, 89, 6, 180, 89, 12)
             .tube("bun", "head", 0, 15.4f, 0.6f, hair, 0, 0, 3.6f, 1.6f, 3.4f, 0.6f, 1, 2, 2.4f, 1.6f, -2.6f, 2.1f, -1.6f, 2.4f, -3, 2.1f, -3.4f, 3.2f, 0.6f, 2, -0.6f, 4, 2.6f, 1.9f, 1.6f, 4.8f, 0.6f, 1.7f, 0.2f, 5.6f, -0.6f, 1.3f)
             .ball("tie", "head", 7.2f, 11.6f, 2.8f, 2, 2, 2, cuff)
             .tube("hairTail", "tie", 1.6f, 0.4f, 0.4f, hair, join(t(0, 0, 0, 1.3f, 3.6f, 0.6f, 0.4f, 1.4f, 3, -5, 1.8f, 1.4f, 5.6f, -10, 0.4f, 1.3f, 3.2f, -15, 1.6f, 1.2f, 5.6f, -20, 0.6f, 1f, 7.6f, -22, 0, 0.7f), t(0, 0, 0, 1.3f, 2.4f, 0, 1.6f, 1.4f, 5.6f, -5, 0.2f, 1.4f, 3, -10, 1.8f, 1.3f, 5.8f, -15, 0.2f, 1.2f, 3.6f, -20.6f, 1.4f, 1f, 1.8f, -23, 1.4f, 0.7f), t(0, 0, 0, 1.2f, 4.4f, -1.6f, 2.6f, 1.3f, 4, -8, 2.6f, 1.3f, 4.4f, -14, 2.6f, 1.2f, 4.8f, -19, 2.6f, 1f, 4.6f, -24, 2.4f, 0.6f))).when(calm)
             .tube("hairWild", "tie", 0, 0, 0, hair, join(t(0, 0, 0, 1.3f, 5, 2, 0, 1.3f, 8, 7, 0.6f, 1.25f, 12, 7.6f, 0, 1.2f, 13, 12.6f, -0.6f, 1.2f, 17, 13.4f, 0, 1.1f, 17, 18, 0.6f, 0.8f), t(0, 0, 0, 1.3f, 3, 4, 1, 1.3f, 3, 9, 1.4f, 1.25f, 7, 12, 1, 1.2f, 6, 17, 0.6f, 1.2f, 2.6f, 19.6f, 0.4f, 1.1f, -1, 17.6f, 0.4f, 0.8f), t(0, 0, 0, 1.3f, 6, -1, 0.6f, 1.3f, 10, 2, 0, 1.25f, 14, -0.6f, 0, 1.2f, 18, 2.4f, 0.4f, 1.2f, 22, 0, 0.6f, 1.1f, 25, 3, 0.4f, 0.8f), t(0, 0, 0, 1.3f, 4, -4, 1, 1.3f, 9, -4.4f, 1.4f, 1.25f, 11.6f, -9, 1, 1.2f, 16, -9, 0.6f, 1.2f, 18.6f, -13.4f, 0.4f, 1.1f, 22, -12.4f, 0.4f, 0.8f))).when(mad);
        }
        return s;
    }

    /** Six rounded petals round an ankle or wrist, opening upwards. */
    static float[] frill(float R) {
        float[][] t = new float[6][];
        for (int i = 0; i < 6; i++) { float x = (float) Math.cos(i * PI / 3 + 0.3f), z = (float) Math.sin(i * PI / 3 + 0.3f); t[i] = t(x * R * 0.5f, -0.4f, z * R * 0.5f, R * 0.4f, x * R, 0.5f, z * R, R * 0.46f, x * R * 1.4f, R * 0.75f, z * R * 1.4f, R * 0.3f); }
        return join(t);
    }
    /** Baby Long Legs: a head as big as the rest of him, one tooth, one curl, a diaper. */
    static S baby(S s) {
        int y = 0xe8c040, blue = 0x35aed2, white = 0xece8e0; float[] ring = new float[52];
        for (int i = 0; i <= 12; i++) { ring[i * 4] = (float) Math.cos(i * PI / 6) * 5.5f; ring[i * 4 + 1] = (float) Math.sin(i * PI / 6) * 5.5f; ring[i * 4 + 3] = 0.8f; }
        return s.m(S.PLASTIC).ball("body", null, 0, 47, 0, 12, 8.8f, 10.4f, y).skin("diaper", "body", white, -180, 10, -89, -90, 10, -89, 0, 10, -89, 90, 10, -89, 180, 10, -89).cord("waist", "body", 0x6a5434, 0.2f, -180, 10, -120, 10, -60, 10, 0, 10, 60, 10, 120, 10, 180, 10)
            .tube("arm#", "body", 10.4f, 4.6f, 0, y, 0, 0, 0, 1.5f, 2.2f, -4, 0, 1.4f, 3, -14, -0.4f, 1.4f).rot(0, 0, 0.12f)
            .tube("fore#", "arm#", 3, -14, -0.4f, y, 0, 0, 0, 1.4f, 0.3f, -7, -0.3f, 1.35f, 0, -13, -0.4f, 1.5f).tube("cuff#", "fore#", 0, -12.6f, -0.4f, white, frill(2.5f))
            .ball("hand#", "fore#", 0, -13, -0.4f, 2.9f, 3f, 2.3f, 0, -2.4f, -0.2f, blue)
            .tube("finger#", "hand#", 0, -2.4f, -0.2f, blue, join(t(-1.6f, -1, -0.2f, 1.3f, -2.4f, -4.4f, -0.8f, 1.35f, -2.2f, -6.8f, -2, 1.15f), t(0.2f, -1.4f, -0.2f, 1.3f, 0.4f, -5.2f, -0.9f, 1.4f, 0.4f, -7.8f, -2.2f, 1.2f), t(1.8f, -0.8f, -0.2f, 1.3f, 3, -4, -0.8f, 1.35f, 3.2f, -6.2f, -1.9f, 1.15f), t(-1.6f, 0.4f, -0.6f, 1.3f, -4, -0.8f, -1.6f, 1.4f, -5, -2.8f, -2.4f, 1.15f)))
            .tube("leg#", null, 5, 41, 0, y, 0, 1, 0, 2.2f, 0.6f, -8, -0.5f, 2.1f, 0.8f, -17, -0.3f, 2.1f).walk(0.42f, 0)
            .tube("shin#", "leg#", 0.8f, -17, -0.3f, y, 0, 0, 0, 2.1f, 0.2f, -8, 0.3f, 2.1f, 0, -17.4f, 0.4f, 2.3f).tube("sock#", "shin#", 0, -16.4f, 0.4f, white, frill(3.2f))
            .tube("foot#", "shin#", 0, -17.4f, 0.4f, blue, 0, -0.4f, 0.6f, 2.2f, 0, -3.2f, 1.6f, 3f, 0, -3.1f, -2.4f, 3.1f, 0, -2.6f, -6.4f, 3.8f, 0, -3, -8.4f, 3.2f).rot(0, -0.25f, 0).ball("sole#", "foot#", 0, -5.9f, -3.6f, 3.3f, 0.7f, 6.4f, white).det()
            .ball("head", "body", 0, 7.6f, 0, 14.2f, 13.6f, 13.4f, 0, 15, 0, y)
            .ball("eyeW#", "head", 0, 0, 0, 5.5f, 5.5f, 3f, 0xf08c1e).on(27, 9, -0.9f).tube("eyeRing#", "eyeW#", 0, 0, 0, white, ring)
            .skin("grin", "head", 0x120a10, -21, -20, -34, -18, -12, -47, -10, -13.5f, -54, 0, -16, -57, 10, -13.5f, -54, 18, -12, -47, 21, -20, -34).bowl(5).cord("lips", "head", 0x8a6820, 0.24f, -21.5f, -20, -18, -12, -10, -13.2f, 0, -15.6f, 10, -13.2f, 18, -12, 21.5f, -20, 21.5f, -34, 18.5f, -47, 10, -54.5f, 0, -57.4f, -10, -54.5f, -18.5f, -47, -21.5f, -34, -21.5f, -20)
            .box("tooth", "head", 0, 0, 0, 3.1f, 2.7f, 1.4f, 0, -1, 1, 0xffffff).on(0, -16, 0)
            .tube("hairCurl", "head", 0, 27.8f, 0, blue, 0, 0, 0, 1.4f, -0.9f, 2.6f, 0, 1.2f, 1.8f, 4.2f, 0.2f, 1.2f, 4.7f, 6.4f, 0.4f, 1.3f, 6.1f, 9.6f, 0.4f, 1.4f, 4.7f, 12.6f, 0.2f, 1.5f, 1.3f, 14, 0, 1.6f, -2.5f, 13.4f, -0.2f, 1.65f, -4.8f, 10.7f, -0.4f, 1.8f, -4.1f, 7.6f, -0.6f, 2, -1.3f, 7, -0.8f, 2.4f, -0.2f, 8.8f, -0.8f, 2.3f);
    }

    /** CatNap: a starved, towering cat on all fours. */
    static S catnap(S s, int fur) {
        int paw = Canon.shade(fur, 1.12f), claw = 0xcfc6cc;
        s.m(S.FELT).tube("body", null, 0, 62, 4, fur, 0, -2, 22, 7f, 0, 1, 14, 7.6f, 0, 3, 5, 7.2f, 0, 6, -5, 9, 0, 5, -14, 8.6f, 0, 1, -20, 6);
        for (int i = 0; i < 7; i++) s.ball("knob" + i, "body", 0, 7.4f + (i < 3 ? 1.6f : 5.6f) + (i == 3 ? -1.6f : 0), 17 - i * 5.4f, 1.3f, 1.5f, 1.8f, Canon.shade(fur, 1.1f)).det();
        for (int i = 0; i < 4; i++) { float z = -15 + i * 5; s.tube("rib" + i + "#", "body", 0, 5, z, Canon.shade(fur, 0.8f), 1, 8.6f, 0, 0.6f, 6.4f, 5.6f, 0.4f, 0.75f, 8.8f, 0, 0.8f, 0.75f, 7, -6, 0.4f, 0.6f, 3.4f, -8.6f, 0, 0.4f).det(); }
        for (int i = 0; i < 2; i++) {
            boolean arm = i == 0; String up = arm ? "arm#" : "leg#", low = arm ? "fore#" : "shin#", ft = arm ? "hand#" : "foot#"; float y = arm ? 64 : 60, a = arm ? 30 : 28, b = y - a - 5, bend = arm ? 1 : -1;
            s.m(S.FELT).tube(up, arm ? "body" : null, arm ? 6.6f : 6, arm ? 2 : 60, arm ? -13 : 22, fur, 0, 1, 0, 5f, 1.4f, -9, 0.6f * bend, 3.6f, 2.2f, -20, 1.4f * bend, 2.5f, 2.4f, -a, 2 * bend, 2.7f).walk(0.5f, arm ? PI : 0)
             .tube(low, up, 2.4f, -a, 2 * bend, fur, 0, 1, 0, 3.1f, 0.4f, -b * 0.35f, -0.8f * bend, 3.1f, 0.8f, -b * 0.75f, -1.4f * bend, 3.9f, 0.8f, -b, -1.6f * bend, 4.8f);
            s.ball(ft, low, 0.8f, -b, -1.6f * bend, 5, 2.8f, 5, 0, -2, -1.6f, paw)
             .tube(arm ? "digitF#" : "digitB#", ft, 0, -2.6f, -3, paw, join(t(-2.6f, 0, 0, 1.6f, -4.6f, 0.6f, -4, 1.5f, -5.6f, -0.8f, -7, 1.3f), t(-0.9f, 0, 0, 1.6f, -1.6f, 1, -5.4f, 1.55f, -2, -0.8f, -9, 1.35f), t(0.9f, 0, 0, 1.6f, 1.6f, 1, -5.4f, 1.55f, 2, -0.8f, -9, 1.35f), t(2.6f, 0, 0, 1.6f, 4.6f, 0.6f, -4, 1.5f, 5.6f, -0.8f, -7, 1.3f)));
            s.m(S.PLASTIC).tube(arm ? "clawF#" : "clawB#", arm ? "digitF#" : "digitB#", 0, 0, 0, claw, join(t(-5.6f, -0.4f, -7.4f, 0.75f, -6.6f, -0.4f, -9.6f, 0.55f, -7, -1.8f, -11.4f, 0.05f), t(-2, -0.4f, -9.6f, 0.75f, -2.3f, -0.2f, -12, 0.55f, -2.5f, -1.8f, -14, 0.05f), t(2, -0.4f, -9.6f, 0.75f, 2.3f, -0.2f, -12, 0.55f, 2.5f, -1.8f, -14, 0.05f), t(5.6f, -0.4f, -7.4f, 0.75f, 6.6f, -0.4f, -9.6f, 0.55f, 7, -1.8f, -11.4f, 0.05f)));
        }
        s.m(S.FELT).tube("tail", "body", 0, -1, 25, fur, 0, 0, 0, 3.4f, 1, -6, 9, 2.8f, 2, -18, 14, 2.6f, 3, -30, 18, 2.5f).tube("tail2", "tail", 3, -30, 18, fur, 0, 0, 0, 2.5f, 1, -12, 6, 2.5f, 3, -18, 15, 2.6f, 4, -14, 23, 2.4f)
         .tube("neck", "body", 0, 4, -19, fur, 0, 0, 2, 5.6f, 0, 1, -3, 4.8f, 0, 1, -7, 4.6f);
        s.ball("head", "neck", 0, 1, -7, 15, 12.6f, 11.5f, 0, 1, -7, fur);
        SculptCritters.bag(s, Canon.shade(fur, 1.15f), 0.85f, 9);
        float e = 23, up = 36, sk = 18.5f; s.m(S.FELT).spot("socket#", "head", 0x060407, e, up, sk, sk).bowl(3.4f).m(S.PLASTIC).cord("socketRim#", "head", Canon.shade(fur, 1.2f), 0.5f, e - sk, up, e - sk * 0.7f, up + sk * 0.7f, e, up + sk, e + sk * 0.7f, up + sk * 0.7f, e + sk, up, e + sk * 0.7f, up - sk * 0.7f, e, up - sk, e - sk * 0.7f, up - sk * 0.7f, e - sk, up)
         .ball("eye#", "head", 0, 0, 0, 0.95f, 0.95f, 0.45f, 0xf4f4ff).on(e, up, -0.9f).glow().ball("pupil#", "eye#", 0, 0, -0.45f, 0.32f, 0.32f, 0.2f, 0x050507);
        s.m(S.FELT).tube("ear#", "head", 9, 10, -4, fur, 0, -1, 0, 4.2f, 1.4f, 4, 0.4f, 3, 3, 9, 1, 1.3f, 3.6f, 12, 1.2f, 0.1f).sq(1, 0.6f).tube("earIn#", "ear#", 0, 0, -1.5f, 0x140a1a, 0.4f, 0, 0, 2.4f, 1.6f, 4, 0.4f, 1.7f, 3, 8.4f, 0.8f, 0.2f).sq(1, 0.5f);
        return s.m(S.METAL).tube("pendant", "neck", 0, -6.6f * (1), -4, 0xd9a62c, 1.8f, 1, 0, 0.15f, -1.4f, 0, 0, 1f, -2.6f, -3, 0, 1.3f, -1.4f, -6, 0, 1f, 1.8f, -7, 0, 0.15f).m(S.FELT);
    }

    /** CatNap as the Red Smoke shows him: bare grey bone, a hunched rib cage on stilts, goggle eyes and a jaw that tapers to the floor. */
    static S nightCatnap(S s) {
        int bone = 0x6c7068, lt = 0x8a8e84, dk = 0x4a4d48; float[][] sp = {{22, -4, 3.6f}, {17, 1, 4.6f}, {11, 7.4f, 6}, {4, 12, 8}, {-4, 14, 9.4f}, {-11, 12, 9.4f}, {-17, 6.4f, 7.4f}, {-21, 0, 4.4f}};
        float[] g = new float[32]; for (int i = 0; i < 8; i++) { g[i * 4 + 1] = sp[i][1]; g[i * 4 + 2] = sp[i][0]; g[i * 4 + 3] = sp[i][2]; }
        s.m(S.PLASTIC).tube("body", null, 0, 59, 3, bone, g).sq(0.8f, 1); float[] ribs = null, knobs = null;
        for (int i = 0; i < 13; i++) { float u = 0.6f + i * 0.5f; int a = (int) u; float t = u - a, z = sp[a][0] + (sp[a + 1][0] - sp[a][0]) * t, y = sp[a][1] + (sp[a + 1][1] - sp[a][1]) * t, r = sp[a][2] + (sp[a + 1][2] - sp[a][2]) * t + 0.15f, dz = sp[a + 1][0] - sp[a][0], dy = sp[a + 1][1] - sp[a][1], l = (float) Math.sqrt(dz * dz + dy * dy), ny = -dz / l, nz = dy / l;
            float[] q = new float[28]; for (int j = 0; j < 7; j++) { double w = Math.PI * (j - 3) / 3.6; float c = (float) Math.cos(w) * r, x = (float) Math.sin(w) * r * 0.82f; q[j * 4] = x; q[j * 4 + 1] = y + ny * c; q[j * 4 + 2] = z + nz * c - (1 - (float) Math.cos(w)) * 1.4f; q[j * 4 + 3] = 0.72f - 0.1f * Math.abs(j - 3); }
            float[] n = {0, y + ny * r, z + nz * r, 1.1f, 0, y + ny * (r + 1.8f), z + nz * (r + 1.8f) + 0.6f, 0.5f}; ribs = ribs == null ? q : join(ribs, q); knobs = knobs == null ? n : join(knobs, n); }
        s.tube("ribs", "body", 0, 0, 0, lt, ribs).tube("knobs", "body", 0, 0, 0, lt, knobs).det();
        for (int i = 0; i < 2; i++) { boolean arm = i == 0; String up = arm ? "arm#" : "leg#", low = arm ? "fore#" : "shin#", ft = arm ? "hand#" : "foot#"; float y = arm ? 62 : 56, a = arm ? 27 : 24, b = y - a - 3.4f, f = arm ? -1 : 1;
            s.tube(up, arm ? "body" : null, arm ? 5.4f : 3.4f, arm ? 3 : 56, arm ? -15 : 22, bone, -1, 2, 0, 3.6f, 1.6f, -4, 0.4f * f, 2.7f, 4.4f, -14, 2.4f * f, 1.5f, 7, -a, 3.4f * f, 1.9f).walk(0.5f, arm ? PI : 0).ball(arm ? "elbow#" : "knee#", up, 7, -a, 3.4f * f, 2.4f, 2.6f, 2.4f, lt)
             .tube(low, up, 7, -a, 3.4f * f, bone, 0, 0, 0, 1.9f, 1.6f, -b * 0.3f, -1.4f * f, 1.35f, 3, -b * 0.75f, -2 * f, 1.3f, 3, -b, -1.6f * f, 1.7f);
            s.ball(ft, low, 3, -b, -1.6f * f, 2.6f, 2f, 3f, 0, -1, -0.8f, bone); float[] toe = null, nail = null; float[][] tp = {{-8.4f, -5, 0.8f}, {-3.6f, -10.6f, 1}, {2, -11.4f, 1}, {7.4f, -8, 1}, {5, 6, 0.8f}};
            for (float[] p : tp) { float x = p[0], z = p[1]; float[] q = {x * 0.12f, -0.8f, z * 0.12f, 1.2f, x * 0.45f, 0.5f, z * 0.45f, 0.95f, x * 0.72f, -0.4f, z * 0.72f, 1f, x, -2f, z, 0.8f}, n = {x, -1.9f, z, 0.75f, x * 1.22f, -1.5f, z * 1.22f, 0.55f, x * 1.42f, -3.2f, z * 1.42f, 0.05f}; toe = toe == null ? q : join(toe, q); nail = nail == null ? n : join(nail, n); }
            s.tube(arm ? "digitF#" : "digitB#", ft, 0, 0, 0, bone, toe).tube(arm ? "clawF#" : "clawB#", ft, 0, 0, 0, 0x26282a, nail); }
        s.tube("tail", "body", 0, -4, 24, bone, 0, 0, -1, 2.6f, 0, -5, 5, 2f, 0, -14, 9, 1.8f, 0, -23, 11, 1.7f).tube("tail2", "tail", 0, -23, 11, bone, 0, 0, 0, 1.7f, 0, -6, 2.4f, 1.6f, 0, -10, 7, 1.6f, 0, -8, 12.4f, 1.5f, 0, -2.6f, 13.6f, 1.4f, 0, 0, 10, 1.3f, 0, -3, 7.8f, 1.1f, 0, -5, 9.6f, 0.7f)
         .tube("neck", "body", 0, 2, -19, bone, 0, 0, 2, 4.2f, 0, -1, -3, 3f, 0, -2, -7, 2.8f);
        s.ball("head", "neck", 0, -2, -7, 8.4f, 6.4f, 7.6f, 0, 1.4f, -4, bone).tube("jaw", "head", 0, -1, -7.4f, bone, 0, 3, 1, 9.4f, 0, -2, 0.4f, 8.2f, 0, -10, -0.6f, 6.2f, 0, -22, -2, 4.1f, 0, -35, -3.4f, 2.7f, 0, -38, -3.6f, 1.9f).sq(1, 0.56f)
         .skin("maw", "jaw", 0x040405, -86, 4.6f, 3.4f, -74, 2.6f, -24, -56, 0.4f, -34, -30, -1.6f, -37, 0, -2.2f, -37.6f, 30, -1.6f, -37, 56, 0.4f, -34, 74, 2.6f, -24, 86, 4.6f, 3.4f).tube("jawLip#", "jaw", 0, 0, 0, lt, 9.8f, 6.4f, -1, 0.3f, 9, 3.4f, -2.4f, 0.8f, 6.4f, 0.4f, -4.4f, 0.8f, 3, -1.2f, -5.2f, 0.75f, 0, -1.4f, -5.4f, 0.7f);
        s.ball("goggle#", "head", 3.9f, 4.6f, -10.4f, 3.7f, 3.7f, 3.2f, 0x050506).tube("goggleRim#", "goggle#", 0, 0, -1, lt, rimXY(3.7f, 0.55f)).ball("eye#", "goggle#", -0.4f, 0.2f, -3f, 0.95f, 0.95f, 0.4f, 0xf4f4ff).glow().ball("pupil#", "eye#", 0, 0, -0.4f, 0.42f, 0.42f, 0.2f, 0x050507);
        return s.tube("ear#", "head", 5.4f, 6, -4, bone, 0, -1.4f, 0, 2.2f, 1.2f, 3, 0.4f, 1.5f, 2.6f, 7, 1, 0.8f, 3.2f, 10, 1.4f, 0.05f).sq(1, 0.6f).m(S.METAL).tube("pendant", "neck", 0, -4, -3, 0x8a8c84, rimXY(3, 0.6f)).m(S.FELT);
    }
    /** Closed ring facing forward. */
    static float[] rimXY(float R, float r) { float[] g = new float[52]; for (int i = 0; i <= 12; i++) { double a = Math.PI * 2 * i / 12; g[i * 4] = (float) Math.sin(a) * R; g[i * 4 + 1] = (float) Math.cos(a) * R; g[i * 4 + 3] = r; } return g; }

    /** Boxy Boo: jack-in-the-box; crate torso with star and crank, spring limbs, shaggy clawed mitts, a block head that is mostly mouth. */
    static S boxy(S s, int red, int blue, int gold) {
        s.m(S.METAL).tube("leg#", null, 6, 36, 0, red, S.coil(15, 2.3f, 0.55f, 4)).tube("shin#", "leg#", 0, -15, 0, red, S.coil(14.5f, 2.4f, 0.55f, 4));
        s.m(S.SHAG).box("foot#", "shin#", 0, -14, 0, 9, 5.6f, 13, 0, -3.6f, -2.6f, red).fur(0.7f).m(S.PLASTIC).tube("claw#", "foot#", 0, -4.6f, -8.6f, 0xe0a848, join(t(-3, 0, 0, 1.15f, -3.3f, 0.4f, -2.4f, 0.9f, -3.5f, -1.4f, -4.8f, 0.08f), t(0, 0, -0.2f, 1.2f, 0, 0.5f, -2.8f, 0.95f, 0, -1.4f, -5.4f, 0.08f), t(3, 0, 0, 1.15f, 3.3f, 0.4f, -2.4f, 0.9f, 3.5f, -1.4f, -4.8f, 0.08f)));
        s.m(S.PLASTIC).box("body", null, 0, 35, 0, 18, 18, 16, 0, 9, 0, blue).prism("star", "body", 0, 9, -8.4f, 2.4f, gold, S.star(7.8f, 3.9f, 5)).box("trim", "body", 0, 17.6f, 0, 18.8f, 1.6f, 16.8f, 0, 0, 0, Canon.shade(blue, 0.72f)).box("trimB", "body", 0, 0.6f, 0, 18.8f, 1.6f, 16.8f, 0, 0, 0, Canon.shade(blue, 0.72f))
         .box("lid", "body", 0, 18, 8, 17, 14, 1.4f, 0, 7, 0.6f, 0xe8d23c).rot(-0.4f, 0, 0).box("flap#", "body", 9, 18, 0, 1, 6, 14, 0.4f, 2.6f, 0, Canon.shade(blue, 0.85f)).rot(0, 0, -1f);
        s.m(S.METAL).tube("crank", "body", 9.4f, 9, 1, 0x8a8f98, -1, 0, 0, 0.7f, 3, 0, 0, 0.7f, 3.4f, 4, -1, 0.6f, 3.4f, 5.6f, -1.4f, 0.6f).m(S.PLASTIC).tube("crankGrip", "crank", 3.4f, 5.6f, -1.4f, 0xd8301e, 0, 0, 0, 0.9f, 3, 0, 0, 1.15f, 5.4f, 0, 0, 0.9f);
        s.m(S.METAL).tube("arm#", "body", 9, 11, 0, red, S.coil(12, 1.9f, 0.5f, 4)).rot(0, 0, 0.42f).tube("fore#", "arm#", 0, -12, 0, red, S.coil(11, 2, 0.5f, 4)).rot(0.2f, 0, -0.3f);
        s.m(S.SHAG).ball("hand#", "fore#", 0, -11, 0, 4.4f, 4.6f, 3.4f, 0, -3.4f, 0, red).fur(0.8f).tube("finger#", "hand#", 0, -5.4f, 0, red, join(t(-2.6f, 0, 0, 1.6f, -3.6f, -3.6f, -0.6f, 1.4f), t(0, -0.4f, 0, 1.7f, 0, -4.4f, -0.6f, 1.5f), t(2.6f, 0, 0, 1.6f, 3.6f, -3.6f, -0.6f, 1.4f), t(-3, 2.6f, 0, 1.5f, -5.6f, 1, -1, 1.3f))).fur(0.6f)
         .m(S.PLASTIC).tube("clawH#", "finger#", 0, 0, 0, 0xe0a848, join(t(-3.6f, -3.8f, -0.8f, 0.95f, -4.2f, -6, -1.4f, 0.7f, -4, -8, -2.6f, 0.06f), t(0, -4.6f, -0.8f, 1, 0, -7, -1.4f, 0.75f, 0, -9, -2.8f, 0.06f), t(3.6f, -3.8f, -0.8f, 0.95f, 4.2f, -6, -1.4f, 0.7f, 4, -8, -2.6f, 0.06f), t(-5.8f, 0.8f, -1.2f, 0.9f, -7.6f, -0.4f, -2, 0.65f, -8.2f, -2, -3, 0.06f)));
        s.m(S.METAL).tube("neck", "body", 0, 23, 0, 0x9a8a60, S.coil(6, 3, 0.6f, 3));
        s.m(S.SHAG).box("head", "body", 0, 22, 0, 16, 25, 14, 0, 12.4f, -0.6f, red).fur(0.8f);
        s.m(S.PLASTIC).ball("eye#", "head", 4.7f, 20.6f, -7.6f, 1.9f, 2, 1.1f, BLK).ball("glint#", "eye#", 0.6f, 0.7f, -0.95f, 0.36f, 0.36f, 0.2f, 0xffffff);
        s.m(S.FELT).skin("maw", "head", 0x3a0a10, -6.4f, 10.6f, 9.4f, -5.6f, 14.4f, 4, -3, 16, 2.2f, 0, 16.4f, 1.6f, 3, 16, 2.2f, 5.6f, 14.4f, 4, 6.4f, 10.6f, 9.4f).skin("gullet", "head", 0x120306, -4, 11, 8.6f, -2.4f, 13.4f, 6.4f, 0, 14, 5.8f, 2.4f, 13.4f, 6.4f, 4, 11, 8.6f)
         .m(S.PLASTIC).cord("gum", "head", 0x8c1c22, 0.7f, -6.6f, 10, -5.7f, 14.6f, -3, 16.4f, 0, 16.8f, 3, 16.4f, 5.7f, 14.6f, 6.6f, 10, 5.7f, 3.8f, 3, 1.8f, 0, 1.2f, -3, 1.8f, -5.7f, 3.8f, -6.6f, 10)
         .tube("tongue", "head", 0, 3.4f, -7.4f, 0xd86a78, 0, 0, 0, 1.6f, 0, 2.6f, -0.5f, 1.7f, 0, 5, 0, 1.1f).sq(1.4f, 0.6f)
         .teeth("teeth", "head", 0xe6b860, 0.62f, 0.92f, -5.2f, 14.6f, 2.8f, -3.5f, 16, 3.4f, -1.8f, 16.5f, 3.2f, 0, 16.7f, 3.6f, 1.8f, 16.5f, 3.2f, 3.5f, 16, 3.4f, 5.2f, 14.6f, 2.8f)
         .teeth("teethD", "head", 0xe6b860, 0.62f, -0.92f, -5.2f, 3.8f, 2.8f, -3.5f, 2.3f, 3.4f, -1.8f, 1.7f, 3.2f, 0, 1.4f, 3.6f, 1.8f, 1.7f, 3.2f, 3.5f, 2.3f, 3.4f, 5.2f, 3.8f, 2.8f)
         .teeth("teethS#", "head", 0xe6b860, 0.55f, 0, 6, 12.6f, 1.2f, 6.4f, 10.4f, 1.2f, 6.2f, 8, 1.2f, 5.8f, 5.8f, 1.2f);
        return s;
    }

    /** Bunzo: party hat, lop ears, buck tooth, green shorts and two brass cymbals. */
    static S bunzo(S s, int skin, int green) {
        int or = 0xf0a050;
        s.m(S.FELT).tube("leg#", null, 5.6f, 28, 0, skin, 0, 1, 0, 3.6f, 0.4f, -7, 0, 3f, 0.8f, -13, 0, 2.6f).tube("shin#", "leg#", 0.8f, -13, 0, skin, 0, 0.6f, 0, 2.6f, 0.2f, -5, 0, 2.5f, 0.2f, -10, -0.4f, 2.8f).ball("foot#", "shin#", 0.4f, -10, 0, 4.6f, 3.6f, 7.6f, 0, -1.4f, -3, skin)
         .lathe("body", null, 0, 27, 0, skin, -1, 6.5f, 4, 9, 10, 8.6f, 17, 6.6f, 23, 4.4f, 26, 3.4f).sq(1, 0.86f)
         .lathe("shorts", "body", 0, 0, 0, green, -2.4f, 6, 0, 8.6f, 4, 9.7f, 8.6f, 9.4f, 11, 8.6f).sq(1, 0.88f).lathe("short#", "leg#", 0, 0, 0, green, -5.4f, 5.2f, -4.8f, 5.3f, -1, 4.8f, 2, 4).flat();
        s.cord("strap#", "body", green, 1.25f, 34, 10, 36, 16, 40, 21, 60, 24, 100, 24, 140, 18, 150, 10).m(S.PLASTIC).ball("button#", "body", 0, 0, 0, 1.7f, 1.7f, 0.7f, Canon.shade(green, 0.7f)).on(30, 10, 1);
        s.m(S.FELT).tube("arm#", "body", 6, 22, 0, skin, -1, 0.6f, 0, 2.6f, 3, -4, -0.6f, 2.5f, 5, -9.6f, -1, 2.3f).tube("fore#", "arm#", 5, -9.6f, -1, skin, 0, 0.4f, 0, 2.3f, 1, -4, -2.4f, 2.3f, 1.4f, -8, -5, 2.4f).ball("hand#", "fore#", 1.4f, -9, -5.6f, 3, 3.2f, 3, skin);
        s.m(S.PLASTIC).ball("cymbal#", "hand#", 2.8f, -0.6f, -1.4f, 1.2f, 13.6f, 13.6f, 0x7a5a24).rot(0, 0.5f, 0).ball("cymbalCup#", "cymbal#", 0.9f, 0, 0, 1.3f, 4.4f, 4.4f, 0x8a682c).tube("cymbalRim#", "cymbal#", 0.6f, 0, 0, 0x40300f, join(spinX(11.2f, 0.34f), spinX(12.6f, 0.3f)));
        s.m(S.FELT).ball("head", "body", 0, 25, -0.6f, 13.2f, 12.4f, 11.6f, 0, 10.6f, 0, skin)
         .spot("cheek#", "head", or, 60, -6, 15, 16).m(S.PLASTIC).ball("eye#", "head", 0, 0, 0, 2.2f, 2.5f, 1.3f, BLK).on(28, 14, 0).ball("glint#", "eye#", 0.6f, 0.9f, -1, 0.42f, 0.42f, 0.25f, 0xffffff)
         .m(S.FELT).skin("triU#", "head", 0x2f8f3e, 22, 28.5f, 28, 28, 38, 28, 34, 28.5f, 28).skin("triD#", "head", 0x2f8f3e, 22, 0, -0.5f, 28, 0, -9, 34, 0, -0.5f)
         .skin("grin", "head", 0x4a0c10, -44, -6, -12, -34, 0, -38, -18, 3, -54, 0, 4, -59, 18, 3, -54, 34, 0, -38, 44, -6, -12).bowl(6.4f).ball("tongue", "head", 0, 2.7f, -6.2f, 4.4f, 1.2f, 3.4f, 0xd8463c).rot(-0.35f, 0, 0).cord("lip", "head", Canon.shade(skin, 0.86f), 0.55f, -45, -7, -34, 1, -18, 4, 0, 5, 18, 4, 34, 1, 45, -7, 35, -39, 18, -55, 0, -60, -18, -55, -35, -39, -45, -7)
         .m(S.PLASTIC).box("tooth", "head", 0, 11.6f, -11.7f, 6.6f, 5, 1.4f, 0, -2.4f, 0, 0xf6f4ee).teeth("fangs", "head", WHT, 0.62f, 0.9f, -38, -3, 2, -31, 0, 2.4f, -24, 1.4f, 2.2f, 24, 1.4f, 2.2f, 31, 0, 2.4f, 38, -3, 2).teeth("fangsD", "head", WHT, 0.62f, -0.9f, -30, -41, 2.2f, -20, -50, 2.2f, 20, -50, 2.2f, 30, -41, 2.2f).m(S.FELT).ball("nose", "head", 0, 0, 0, 1.3f, 0.9f, 0.7f, or).on(0, 10, 0.2f)
         .tube("ear#", "head", 9.6f, 19, 1, skin, 0, 0, 0, 3f, 4, 3.4f, 1, 4, 8.6f, -1, 2, 5, 10.6f, -10, 2.4f, 5.6f, 11, -20, 2.4f, 5, 10.6f, -26, 2, 2.6f).sq(1, 0.45f).tube("earIn#", "ear#", 0, 0, -2, or, 8.4f, -3, 1, 2.4f, 10.4f, -11, 1.4f, 3.8f, 10.8f, -20, 1.4f, 3.2f, 10.6f, -24, 1, 1.2f).sq(1, 0.3f)
         .ball("tuft", "head", 0, 22.6f, -4, 2.4f, 1.6f, 2, skin).ball("tail", "body", 0, 4, 9, 3.4f, 3.4f, 3, skin);
        s.lathe("hat", "head", 3, 21, 1, green, 0, 5.6f, 0.6f, 5.7f, 5, 3.9f, 10, 2.1f, 14.6f, 0.4f).flat().rot(0, 0, -0.16f).cord("hatStripe", "hat", 0x8fd06a, 0.55f, -180, 2, -90, 3.4f, 0, 4.8f, 90, 6.2f, 180, 7.6f, N, N, -180, 7.6f, -90, 9, 0, 10.4f, 90, 11.4f, 180, 12.4f);
        return s.m(S.SHAG).ball("pom", "hat", 0, 15, 0, 2.2f, 2.2f, 2.2f, 0x7fbf5a).fur(0.8f).m(S.FELT);
    }
    /** Ring in the yz plane. */
    static float[] spinX(float R, float r) { float[] g = new float[17 * 4]; for (int i = 0; i <= 16; i++) { double a = Math.PI * 2 * i / 16; g[i * 4 + 1] = (float) Math.sin(a) * R; g[i * 4 + 2] = (float) Math.cos(a) * R; g[i * 4 + 3] = r; } return g; }

    /** PJ Pug-a-Pillar: pug head on a caterpillar of curly pom-poms, alternating lilac and blue, each with a pair of booted stick legs. */
    static S pj(S s, int lil, int blu, int segs, boolean low) {
        float[] y = low ? new float[]{11, 11, 10.6f} : new float[]{27, 17, 9.5f}; float z = low ? -6 : -14;
        for (int i = 0; i < segs; i++) {
            float h = i < 3 ? y[i] : 9, step = i == 0 ? 0 : low ? 8.4f : i < 3 ? 6.6f : 9.6f; z += step; int c = i % 2 == 0 ? lil : blu, o = i % 2 == 0 ? blu : lil; float r = i < 2 ? 6.6f : 7.4f - Math.max(0, i - 5) * 0.7f; String n = "seg" + i, par = i == 0 ? null : "seg" + (i - 1);
            s.m(S.SHAG).ball(n, par, 0, i == 0 ? h : h - (i - 1 < 3 ? y[i - 1] : 9), i == 0 ? z : step, r, r * 0.95f, r, c).fur(1.1f);
            for (int k = 0; k < 5; k++) { double a = Math.PI * 2 * k / 5 + i; s.m(S.FELT).ball("puff" + i + "_" + k, n, (float) Math.sin(a) * r * 0.62f, (float) Math.cos(a) * r * 0.55f, (k % 3 - 1) * r * 0.5f, r * 0.46f, r * 0.46f, r * 0.46f, Canon.shade(c, k % 2 == 0 ? 1.1f : 0.94f)); s.det(); }
            float gap = h - 2.4f; boolean air = !low && i < 2;
            s.m(S.PLASTIC).tube(air ? "handle" + i + "#" : "stub" + i + "#", n, r * 0.72f, -r * 0.3f, 0, 0xf0a0b8, 0, 0, 0, 0.6f, 2.6f, air ? 0 : -gap * 0.4f, 0, 0.55f, 2.8f, air ? -2.6f : -gap * 0.72f, air ? -1 : 0, 0.55f);
            s.tube(air ? "mitt" + i + "#" : "boot" + i + "#", air ? "handle" + i + "#" : "stub" + i + "#", 2.8f, air ? -2.6f : -gap * 0.72f, air ? -1 : 0, o, 0, 0.8f, 0, 1.3f, 0, -0.6f, -0.4f, 1.4f, 0, -1f, -3, 1.45f, 0, 0.2f, -5, 0.9f, 0, 1.6f, -5.4f, 0.4f);
        }
        s.m(S.SHAG).ball("tail", "seg" + (segs - 1), 0, 2, 5, 2.6f, 2.6f, 2.6f, blu).fur(1);
        s.m(S.SHAG).ball("head", "seg0", 0, low ? -2 : 6, low ? -7 : -1.4f, 10.4f, 9.4f, 9, 0, 6.6f, -0.6f, lil).fur(1.2f).tube("ear#", "head", 7.6f, 13, 0, blu, 0, 0, 0, 2.6f, 4, 1.6f, 0, 3.6f, 7, -3, 0, 4.2f, 8, -9, 0, 3.6f, 7.6f, -12, 0, 1.6f).sq(1, 0.6f).fur(1.2f);
        s.m(S.FELT).skin("mask", "head", 0x74c4ea, -52, 22, -6, -40, 38, -30, -20, 46, -38, 0, 44, -40, 20, 46, -38, 40, 38, -30, 52, 22, -6).ball("muzzle", "head", 0, 3.2f, -8f, 6.8f, 5, 3f, 0xf2a8c0)
         .m(S.PLASTIC).ball("eye#", "head", 0, 0, 0, 2.9f, 3f, 1.9f, BLK).on(24, 18, 0).ball("glint#", "eye#", 0.9f, 1.1f, -1.4f, 0.55f, 0.55f, 0.3f, 0xffffff).ball("nose", "head", 0, 7, -10.4f, 1.7f, 1.1f, 0.9f, 0x3f8fc8)
         .m(S.FELT).skin("grin", "muzzle", 0x5a1420, -70, 24, 22, -46, 6, -30, -20, -2, -52, 0, -4, -58, 20, -2, -52, 46, 6, -30, 70, 24, 22).bowl(2.2f).m(S.PLASTIC).skin("teeth", "muzzle", 0xf6f4ee, -62, 19, 12, -44, 6, -10, -20, -2, -22, 0, -4, -25, 20, -2, -22, 44, 6, -10, 62, 19, 12).cord("toothGap", "muzzle", 0xb8a8a0, 0.13f, -40, 5, -40, -11, N, N, -20, -2, -20, -21, N, N, 0, -4, 0, -24, N, N, 20, -2, 20, -21, N, N, 40, 5, 40, -11).det()
         .cord("lip", "muzzle", 0xe88aac, 0.6f, -72, 25, -46, 8, -20, 0, 0, -2, 20, 0, 46, 8, 72, 25, 47, -31, 20, -53, 0, -59, -20, -53, -47, -31, -72, 25).tube("tongue", "muzzle", 0, -2.2f, -2, 0xe86a90, 0, 0, 0, 1.2f, 0, -1.6f, -0.8f, 1.35f, 0, -4.2f, -0.9f, 1.2f).sq(1.25f, 0.55f);
        return s.m(S.FELT);
    }

    /** Poppy: porcelain doll with two clouds of red curls and a layered blue dress. */
    static S poppy(S s) {
        int skin = 0xf0ddd2, hair = 0xd01a14, dr = 0x3a7cc8, lace = 0xeef0f2;
        s.m(S.FELT).tube("leg#", null, 4, 22, 0, skin, 0, 1, 0, 2.2f, 0, -6, 0, 2.1f, 0, -11, 0, 2).tube("shin#", "leg#", 0, -11, 0, 0xf4f2ee, 0, 0.6f, 0, 2.1f, 0, -4, 0, 2.1f, 0, -7.6f, 0, 2).m(S.PLASTIC).ball("foot#", "shin#", 0, -8, 0, 2.6f, 2.3f, 4, 0, -0.8f, -1.2f, 0x1c1a1e);
        s.m(S.FELT).lathe("body", null, 0, 22, 0, dr, -1, 5, 6, 4.6f, 10, 4.4f, 15, 5, 18, 4, 21, 1.8f).sq(1, 0.85f)
         .lathe("skirt", "body", 0, 9, 0, dr, -21, 17.4f, -20.4f, 17.6f, -14, 14.8f, -7, 10.4f, -2, 6.2f, 0.6f, 4.7f).flat().lathe("skirtLace", "skirt", 0, 0, 0, lace, -23.4f, 18.2f, -22.8f, 18.3f, -20, 17.2f).flat().lathe("overSkirt", "skirt", 0, 0.2f, 0, Canon.shade(dr, 1.14f), -11.6f, 13.8f, -11, 13.9f, -6, 10.4f, -1.4f, 6.2f, 0.6f, 4.9f).flat()
         .cord("frill", "overSkirt", Canon.shade(dr, 0.72f), 0.4f, -180, -9, -140, -6, -100, -9, -60, -6, -20, -9, 20, -9, 60, -6, 100, -9, 140, -6, 180, -9).lathe("waist", "body", 0, 9, 0, lace, -0.8f, 5.6f, -0.2f, 6, 0.8f, 5.2f).flat()
         .ball("bowA#", "body", 2, 16.4f, -4.4f, 2.2f, 1.5f, 0.9f, 0x2c62a8).ball("bowK", "body", 0, 16.4f, -4.8f, 0.9f, 0.9f, 0.7f, 0x2c62a8).ball("bowS#", "overSkirt", 9.6f, -5, -5.6f, 2, 1.2f, 1.4f, 0x2c62a8).ball("sleeve#", "body", 5.6f, 15.6f, 0, 3.4f, 3, 3, dr).cord("sleeveLace#", "sleeve#", lace, 0.5f, -180, -40, -90, -40, 0, -40, 90, -40, 180, -40);
        s.tube("arm#", "body", 6.4f, 15.4f, 0, dr, 0, 0, 0, 1.9f, 2.6f, -3, 0, 1.8f, 4.6f, -6.4f, 0, 1.9f).tube("fore#", "arm#", 4.6f, -6.4f, 0, skin, 0, 0.4f, 0, 1.3f, 1.6f, -2.6f, -0.6f, 1.2f, 2.8f, -5, -1.2f, 1.1f).ball("hand#", "fore#", 3, -6, -1.4f, 1.5f, 1.9f, 1, skin).tube("finger#", "hand#", 0, -1.2f, 0, skin, join(t(-0.8f, 0, 0, 0.45f, -1.2f, -2, -0.4f, 0.35f), t(0, 0, 0, 0.45f, 0, -2.4f, -0.4f, 0.35f), t(0.8f, 0, 0, 0.45f, 1.2f, -2, -0.4f, 0.35f)));
        s.m(S.PLASTIC).ball("head", "body", 0, 20, -0.4f, 13.2f, 12.4f, 12, 0, 11.4f, 0, skin).pear(0.13f);
        s.ball("eyeW#", "head", 0, 0, 0, 3.7f, 3.6f, 1.3f, 0xf4e4de).on(24, -5, -0.6f).ball("iris#", "eyeW#", 0, 0, -1f, 2.7f, 2.75f, 1.1f, 0x5fb0e4).ball("pupil#", "iris#", 0, 0, -0.65f, 1.1f, 1.1f, 0.5f, BLK).ball("glint#", "iris#", 0.8f, 0.9f, -0.9f, 0.4f, 0.4f, 0.22f, 0xffffff)
         .m(S.FELT).ball("lid#", "head", 0, 0, 0, 3.8f, 1.2f, 1.2f, 0, 3.1f, 0.2f, 0xe8b4aa).on(24, -5, -0.5f).tilt(-0.14f).cord("lidLine#", "head", 0x3a2420, 0.32f, 9.6f, -4, 13, 5, 24, 10.4f, 34, 5, 38.6f, -4).cord("lash#", "head", 0x1c1010, 0.1f, 19, 9.6f, 18, 15, N, N, 23, 10.4f, 23.4f, 17, N, N, 27, 9.6f, 29.6f, 17, N, N, 30.6f, 8, 35, 15, N, N, 33.6f, 5.4f, 40, 12, N, N, 36, 2, 43.4f, 7.6f, N, N, 37.8f, -1.4f, 45, 2.6f, N, N, 15, 7.6f, 13, 12).det().spot("blush#", "head", 0xe4807c, 38, -27, 9, 7).cord("freckle#", "head", 0xc08a74, 0.18f, 14, -18, 14.6f, -18, N, N, 18, -21, 18.6f, -21, N, N, 23, -19, 23.6f, -19, N, N, 27, -22, 27.6f, -22).det()
         .ball("nose", "head", 0, 0, 0, 1.2f, 1, 1, skin).on(0, -14, 0.2f).m(S.PLASTIC).cord("lips", "head", 0xc0242c, 0.6f, -8, -32, -3, -30.4f, 0, -31.4f, 3, -30.4f, 8, -32, 4, -34.8f, 0, -35.4f, -4, -34.8f, -8, -32).ball("earS#", "head", 13.4f, 8.6f, 0.6f, 1.5f, 3, 2.2f, skin).rot(0, -0.3f, -0.15f).ball("earIn#", "earS#", 0.6f, 0, -1.3f, 0.9f, 1.9f, 1, Canon.shade(skin, 0.74f)).det();
        int deep = Canon.shade(hair, 0.62f), lit = Canon.shade(hair, 1.16f);
        // parted off-centre: the fringe sweeps down to the brows on both sides, the rest is combed back into the bunches
        s.m(S.HAIR).skin("hairCap", "head", hair, -180, 89, -50, -140, 89, -46, -104, 89, -24, -84, 89, 4, -60, 89, 26, -30, 89, 36, -6, 89, 40, 10, 89, 48, 26, 89, 40, 48, 89, 32, 66, 89, 24, 84, 89, 4, 104, 89, -24, 140, 89, -46, 180, 89, -50)
         .locks("fringeA", "head", hair, 1.5f, 17, 0.25f, S.row(8, 84, 8, 60, 4, 36, -4, 15), S.row(4, 82, -14, 64, -22, 38, -24, 14), S.row(0, 80, -42, 64, -48, 38, -46, 11), S.row(-20, 80, -78, 62, -76, 30, -68, -8))
         .locks("fringeB", "head", lit, 1.1f, 9, 0.8f, S.row(6, 80, 0, 58, -6, 38, -12, 20), S.row(2, 78, -32, 60, -38, 38, -37, 16), S.row(-10, 78, -66, 58, -66, 34, -60, 4))
         .locks("fringeC", "head", hair, 1.4f, 12, 0.3f, S.row(10, 84, 18, 64, 26, 44, 32, 25), S.row(12, 82, 42, 66, 50, 42, 52, 15), S.row(24, 80, 78, 62, 76, 32, 70, -6))
         .locks("fringeD", "head", deep, 1f, 7, 0.15f, S.row(8, 80, 12, 64, 18, 50, 20, 37), S.row(12, 80, 34, 62, 42, 42, 45, 25), S.row(20, 80, 66, 58, 66, 34, 62, 10))
         .locks("sideHair#", "head", hair, 1.5f, 9, 0.2f, S.row(10, 84, 80, 74, 92, 48, 86, 38), S.row(30, 86, 120, 70, 110, 50, 92, 40), S.row(60, 88, 160, 62, 130, 44, 96, 42))
         .locks("backHair#", "head", Canon.shade(hair, 0.8f), 1.6f, 6, 0.2f, S.row(174, 0, 150, 16, 120, 32, 96, 40), S.row(172, -40, 140, -20, 112, 12, 94, 34));
        s.m(S.PLASTIC).tube("ribbon#", "head", 12.4f, 18.8f, 1.6f, 0x3f7fd0, 0, 0, 0, 2.7f, 1.8f, 0.7f, 0, 2.8f).flat().rot(0, 0, 0.25f);
        s.m(S.CURL).tube("hair#", "ribbon#", 1.4f, 0.4f, 0, hair, 0, 0, 0, 2.2f, 4.4f, 3.2f, 0, 5.8f, 9, -2, 0, 8, 11.4f, -11, 0, 8.4f, 11, -20, 0, 6.8f, 9.6f, -28, 0, 3).sq(1, 0.85f).fur(2.6f);
        for (int i = 0; i < 7; i++) { double a = i * 2.4; float yy = 2.6f - i * 4.9f, r = 8 - Math.abs(i - 2.5f) * 1.1f; s.m(S.CURL).ball("curlH" + i + "#", "hair#", 9.4f + (float) Math.sin(a) * r * 0.8f, yy, (float) Math.cos(a) * r * 0.75f, 4.4f, 4.2f, 4.2f, Canon.shade(hair, i % 2 == 0 ? 1.14f : 0.8f)).fur(2.2f).det(); }
        return s.m(S.FELT);
    }

    /** The Prototype: jester skull on a scrap spine, needle-fingered arms, a glowing core and six blade legs, with trophies taken from other toys. */
    static S proto(S s, int light) {
        int iron = 0x3a3b42, rust = 0x9a5a2c, bone = 0xd8ccb4, wire = 0xa03a2a;
        s.m(S.METAL).ball("body", null, 0, 40, 0, 11, 6.4f, 10, iron).box("plate", "body", 0, -3.4f, -8, 9, 4, 3, 0, 0, 0, rust).ball("barrel", "body", 0, 7.4f, 1, 12.4f, 10.4f, 12, 0x241c20).ball("barrelPlate#", "body", 9.8f, 8.4f, -2, 4.4f, 9, 9, 0x7a2620).box("hull#", "body", 8.6f, 1, 4, 5, 7, 10, 0, 0, 0, 0x4a3a34);
        String[] nm3 = {"limb0#", "limb1#", "limb2#"}; float[][] at = {{-6.4f, -15, -12}, {0, 0, 0}, {6.4f, 15, 13}};
        for (int i = 0; i < 3; i++) {
            float zz = at[i][0], out = at[i][1], kz = at[i][2], kx = i == 1 ? 25 : 20; String sh = "shin" + i + "#";
            s.m(S.METAL).tube(nm3[i], null, 10, 40, zz, iron, 0, 0, 0, 3.6f, kx * 0.45f, 8, kz * 0.45f, 3f, kx, 5, kz, 3f).walk(0.32f, i == 1 ? PI : 0).tube("pist" + i + "#", nm3[i], 0, -2.4f, 0, rust, 0, 0, 0, 1.2f, kx * 0.5f, 6.4f, kz * 0.5f, 1, kx * 0.94f, 4.4f, kz * 0.94f, 1).det().tube("wire" + i + "#", nm3[i], 0, 2.4f, 0, wire, 0, 0, 0, 0.45f, kx * 0.3f, 10, kz * 0.3f + 1, 0.45f, kx * 0.8f, 8, kz * 0.8f, 0.45f).det()
             .ball("knee" + i + "#", nm3[i], kx, 5, kz, 4, 4, 4, 0x2a2b30).tube(sh, nm3[i], kx, 5, kz, i == 1 ? rust : iron, 0, -1, 0, 3f, 6, -7, kz * 0.2f, 2.7f, 10, -17, kz * 0.3f, 2.6f).ball("ankle" + i + "#", sh, 10, -17, kz * 0.3f, 3.2f, 3.2f, 3.2f, rust)
             .tube("blade" + i + "#", sh, 10, -17, kz * 0.3f, 0x4c4e56, 0, 0, 0, 2.4f, 1, -5, 0.2f, 4.2f, 3, -14, 0.4f, 2.8f, 5, -27.4f, 0.4f, 0.12f).sq(1, 0.5f);
        }
        s.tube("torso", "body", 0, 14, 0, 0x5a3f34, 0, 0, 0, 5.4f, 0, 5, 0, 3.6f, 0, 12, -1.4f, 3f, 0, 19, -3.4f, 3.4f, 0, 23, -4, 2.4f);
        s.box("coreBox", "torso", 0, 2, -7.4f, 9, 7, 6, 0, 0, 0, 0x55302a).box("coreFrame", "torso", 0, 2, -10.4f, 7, 6.4f, 1.6f, 0, 0, 0, 0x17171a).ball("core", "torso", 0, 2, -11.2f, 2.3f, 2.3f, 0.9f, light).glow();
        float[] rb = null; for (int i = 0; i < 5; i++) { float y = 11.6f - i * 2.9f, r = 11.6f - Math.abs(i - 1.6f) * 0.7f; for (int sd = -1; sd <= 1; sd += 2) { float[] q = {sd * 0.7f, y, -r, 0.9f, sd * r * 0.42f, y + 0.5f, -r * 0.96f, 1.15f, sd * r * 0.8f, y - 0.8f, -r * 0.66f, 1f, sd * r * 0.92f, y - 2.4f, -r * 0.34f, 0.5f}; rb = rb == null ? q : join(rb, q); } }
        s.m(S.PLASTIC).tube("ribs", "body", 0, 0, 0, bone, rb).tube("sternum", "body", 0, 0, 0, Canon.shade(bone, 0.85f), 0, 13, -10.6f, 1.1f, 0, 6, -11.8f, 1.2f, 0, -0.6f, -10.8f, 0.7f);
        s.m(S.FELT).tube("shirt", "torso", 0, 0, 0, 0x3f6a96, 0, 9.4f, -0.8f, 3.2f, 0, 13, -1.8f, 4.2f, 0, 18, -3.2f, 5f, 0, 22, -3.8f, 3.4f).flat().sq(1.1f, 0.9f);
        s.m(S.METAL).tube("cable", "body", 0, 2, -4, wire, join(t(-4, 0, -4, 0.55f, -6.6f, 6, -4, 0.55f, -4, 14, -2, 0.55f), t(4, 0, -4, 0.55f, 7, 5, -3, 0.55f, 4.6f, 13, -1, 0.55f), t(-6, 0, 2, 0.5f, -7, -4, 0, 0.5f, -3, -7, -2, 0.5f, 2, -6.6f, -3, 0.5f))).det();
        // jester collar and sleeves
        s.m(S.FELT).tube("collar", "torso", 0, 19, -3.4f, 0x4a78a8, join(t(0, 0, 0, 3, 5, -2.4f, -3, 1.8f, 7.4f, -5.6f, -4.6f, 0.2f), t(0, 0, 0, 3, -5, -2.4f, -3, 1.8f, -7.4f, -5.6f, -4.6f, 0.2f), t(0, 0, 0, 3, 5.4f, -2.4f, 3, 1.8f, 7.6f, -5.6f, 4.6f, 0.2f), t(0, 0, 0, 3, -5.4f, -2.4f, 3, 1.8f, -7.6f, -5.6f, 4.6f, 0.2f))).tube("collarB", "torso", 0, 19, -3.6f, 0xa8282a, join(t(0, 0, 0, 2.8f, 0, -2.6f, -4.4f, 1.7f, 0, -6.4f, -6.4f, 0.2f), t(0, 0, 0, 2.8f, 6.4f, -1.6f, 0, 1.7f, 9.6f, -4.6f, 0, 0.2f), t(0, 0, 0, 2.8f, -6.4f, -1.6f, 0, 1.7f, -9.6f, -4.6f, 0, 0.2f)));
        s.ball("ruff#", "torso", 5.6f, 18, -3, 3, 3, 3, 0x4a78a8).tube("arm#", "torso", 7, 18, -3, 0xc8a878, 0, 0, 0, 1.6f, 4, -3, 0, 1.5f, 8, -8, 0.4f, 1.4f, 11, -14, 0, 1.4f).rot(0, 0, 0.36f);
        float[][] cuff = new float[3][]; for (int i = 0; i < 6; i++) { float u = i / 5f, x = 1.6f + u * 8.6f, y = -1 - u * 11.4f; float[] q = {x - 0.8f, y + 1.3f, 0, 1.5f, x, y, 0, 2.7f - u * 0.5f, x + 0.8f, y - 1.3f, 0, 1.5f}; cuff[i % 3] = cuff[i % 3] == null ? q : join(cuff[i % 3], q); }
        s.tube("puffA#", "arm#", 0, 0, 0, 0x4a78a8, cuff[0]).tube("puffB#", "arm#", 0, 0, 0, 0xc8a878, cuff[1]).tube("puffC#", "arm#", 0, 0, 0, 0xa8382e, cuff[2]);
        s.m(S.PLASTIC).ball("elbow#", "arm#", 11, -14, 0, 1.9f, 1.9f, 1.9f, 0x6a5a4c).tube("fore#", "arm#", 11, -14, 0, bone, join(t(0, 0, 0.7f, 0.95f, 1.6f, -8, -1, 0.7f, 2.4f, -18, -4, 0.9f), t(0, 0, -0.7f, 0.8f, 0.8f, -8, -2.4f, 0.6f, 2, -18, -4.6f, 0.75f))).rot(0.5f, 0, 0.5f).ball("hand#", "fore#", 2.4f, -19, -4.4f, 2, 2.4f, 1.3f, bone)
         .tube("finger#", "hand#", 0, -1.4f, 0, 0xb8a888, join(t(-1.6f, 0, 0, 0.7f, -6, -5, -1.6f, 0.36f, -11, -11, -3, 0.28f, -15, -18, -5.6f, 0.05f), t(-0.6f, 0, 0, 0.7f, -2.8f, -6.4f, -2, 0.36f, -5.4f, -14, -3.6f, 0.28f, -7, -24, -6.6f, 0.05f), t(0.6f, 0, 0, 0.7f, 1.6f, -6.4f, -2, 0.36f, 2.6f, -14.6f, -3.6f, 0.28f, 3, -25, -6.6f, 0.05f), t(1.6f, 0, 0, 0.7f, 5.4f, -5, -1.6f, 0.36f, 10, -11.6f, -3, 0.28f, 13, -20, -5.6f, 0.05f), t(1.6f, 1.4f, 0, 0.7f, 6.4f, 0.6f, -2.4f, 0.36f, 11.6f, -2.4f, -5, 0.28f, 16, -7, -8, 0.05f)));
        // trophies: Mommy's hand, Huggy's arm, Kissy's arm
        s.m(S.PLASTIC).tube("hangMommy", "body", 5, 1, -8, 0xe8608f, 0, 0, 0, 1, 4, 5, -4, 0.95f, 9, 6, -7, 0.95f, 13, 11, -9, 1).tube("hangMommyHand", "hangMommy", 13, 11, -9, 0xe8608f, join(t(0, 0, 0, 1.5f, 1, 3, 0, 1.4f, -1.4f, 7, -1, 0.7f), t(1, 2.4f, 0, 1.2f, 1.6f, 7.4f, -1, 0.7f), t(1.6f, 2, 0, 1.2f, 4.6f, 6, -1, 0.7f), t(1.6f, 0.6f, 0, 1.1f, 5, 1.6f, -1, 0.7f)))
         .m(S.SHAG).tube("hangHuggy", "body", -7, 1, -6, 0x2a6a94, 0, 0, 0, 2.2f, -5, 4, -4, 2.4f, -11, 7, -6, 2.6f, -16, 13, -8, 2.8f).fur(1).m(S.FELT).tube("hangHuggyHand", "hangHuggy", -16.6f, 14.6f, -8.4f, 0xe0b44a, join(t(0, 0, 0, 2f, -0.6f, 2.4f, -0.4f, 2.1f), t(-1.6f, 3, -0.4f, 1.1f, -2.6f, 6.6f, -1.4f, 1), t(-0.2f, 3.4f, -0.4f, 1.1f, -0.4f, 7.2f, -1.6f, 1), t(1.2f, 3, -0.4f, 1.1f, 1.8f, 6.4f, -1.4f, 1), t(1, 1, -0.4f, 1, 3.6f, 2.4f, -1.4f, 0.9f)))
         .m(S.SHAG).tube("hangKissy", "body", 9, 1, -5, 0xe07ac0, 0, 0, 0, 2.2f, 5, 2, -2, 2.4f, 9, 0.6f, -4, 2.5f, 10.4f, -5, -5, 2.5f, 9.6f, -11, -6, 2.8f).fur(1.1f).m(S.FELT).tube("hangKissyHand", "hangKissy", 9.5f, -13, -6.2f, 0xdcd03a, join(t(0, 0, 0, 2.2f, 0, -2.4f, -0.4f, 2.5f), t(-1.8f, -3.4f, -0.4f, 1.2f, -4, -8, -1.6f, 1.1f), t(0, -4, -0.4f, 1.2f, 0, -9.4f, -1.8f, 1.1f), t(1.8f, -3.4f, -0.4f, 1.2f, 4, -8, -1.6f, 1.1f), t(-1.6f, -0.6f, -0.4f, 1.1f, -5.6f, -2.6f, -1.4f, 1)));
        // skull and jester cap
        s.m(S.PLASTIC).ball("head", "torso", 0, 23, -4.4f, 6.4f, 7.2f, 6.4f, 0, 6, -1, 0xe6dfd0).spot("eyeHole#", "head", 0x0a0809, 24, 8, 15, 17).bowl(2.6f).ball("eye#", "head", 0, 0, 0, 0.5f, 0.5f, 0.35f, 0xf6f2e4).on(24, 7, -0.9f).glow().spot("noseHole", "head", 0x1a1214, 0, -10, 4, 6)
         .skin("grin", "head", 0x140c0e, -62, 9, 6, -52, 4, -11, -42, -3.6f, -23, -28, -11.6f, -33, -14, -15.6f, -39, 0, -17, -41, 14, -15.6f, -39, 28, -11.6f, -33, 42, -3.6f, -23, 52, 4, -11, 62, 9, 6).bowl(2)
         // a full set of human teeth, clenched
         .pegs("teeth", "head", 0xe4dac2, 0.52f, 0.96f, -52, 1, 1.05f, -43, -5.4f, 1.05f, -34, -10, 1.05f, -25, -13.6f, 1.05f, -15, -16, 1.05f, -5, -17.2f, 1.05f, 5, -17.2f, 1.05f, 15, -16, 1.05f, 25, -13.6f, 1.05f, 34, -10, 1.05f, 43, -5.4f, 1.05f, 52, 1, 1.05f).pegs("teethD", "head", 0xd8ccb0, 0.48f, -0.96f, -46, -15.6f, 0.95f, -37, -23, 0.95f, -27.6f, -29.6f, 0.95f, -18, -34.4f, 0.95f, -8.6f, -37.6f, 0.95f, 0, -38.6f, 0.95f, 8.6f, -37.6f, 0.95f, 18, -34.4f, 0.95f, 27.6f, -29.6f, 0.95f, 37, -23, 0.95f, 46, -15.6f, 0.95f);
        s.m(S.FELT).skin("cap", "head", 0x355f8c, -180, 89, -20, -120, 89, -14, -80, 89, 10, -50, 89, 32, 0, 89, 38, 50, 89, 32, 80, 89, 10, 120, 89, -14, 180, 89, -20)
         .tube("hornJ#", "head", 3, 11, -0.6f, 0x355f8c, 0, 0, 0, 3.4f, 4.4f, 1.4f, 0, 2.8f, 8, -2.4f, 0.4f, 2, 9.6f, -7.6f, 0.4f, 1.3f, 9.4f, -11.4f, 0, 0.6f).tube("hornK", "head", 0, 12, 0, 0x8a5a34, 0, 0, 0, 3.2f, 0, 2.4f, 3.6f, 2.8f, 1, 0.4f, 8, 2, 1.4f, -5, 10.4f, 0.9f).m(S.METAL).ball("bell#", "hornJ#", 9.3f, -12.6f, 0, 1.4f, 1.4f, 1.4f, 0xc89a3a).ball("bellK", "hornK", 1.5f, -6.4f, 10.8f, 1.4f, 1.4f, 1.4f, 0xc89a3a);
        s.get("hornJL").color = 0x9a4a30; return s.m(S.FELT);
    }

    /** Miss Delight: cracked teacher doll, wavy blonde hair, apple apron, tattered polka-dot skirt and Barb, the pencil mace. */
    static S delight(S s, boolean nm) {
        int skin = nm ? 0xc8a890 : 0xecc4a4, hair = nm ? 0xb0701c : 0xf8981c, red = nm ? 0x5e1a1c : 0x8c2a2c;
        s.m(S.PLASTIC).tube("leg#", null, 4, 40, 0, skin, 0, 1, 0, 2.4f, 0, -10, 0, 2.2f, 0, -20, 0, 2).ball("knee#", "leg#", 0, -20, 0, 2.2f, 2.2f, 2.2f, Canon.shade(skin, 0.8f)).tube("shin#", "leg#", 0, -20, 0, skin, 0, 0, 0, 2, 0, -8, 0, 1.9f, 0, -15.6f, 0, 1.6f).ball("foot#", "shin#", 0, -16, 0, 2.8f, 2.6f, 5, 0, -1.2f, -1.8f, red).ball("shoeBow#", "foot#", 0, 0.6f, -3.4f, 1.6f, 0.8f, 0.7f, 0xb8383a);
        s.m(S.FELT).lathe("body", null, 0, 40, 0, 0xd8b428, -1, 5.6f, 3, 5, 8, 5.4f, 14, 6.4f, 18, 5.6f, 21, 3, 23, 1.8f).sq(1, 0.8f)
         .lathe("skirt", "body", 0, 5, 0, red, -31, 16.4f, -30.4f, 16.6f, -23, 16, -15, 14.4f, -8, 11.6f, -3, 8.4f, 0, 5.4f).flat();
        float[] rag = new float[0]; for (int i = 0; i < 28; i++) { double a = Math.PI * 2 * i / 28; float x = (float) Math.sin(a) * 15.8f, z = (float) Math.cos(a) * 15.8f, l = 1.6f + (i * 11 % 7) * 1.1f; float[] q = {x * 0.98f, -28, z * 0.98f, 1f, x, -31 - l * 0.4f, z, 1.5f, x * 1.01f, -31 - l, z * 1.01f, 0.15f}; rag = rag.length == 0 ? q : join(rag, q); }
        s.tube("skirtRag", "skirt", 0, 0, 0, Canon.shade(red, 0.72f), rag).det(); float[] dots = new float[0]; for (int r = 0; r < 7; r++) for (int i = 0; i < 14; i++) { float a = i * 25.7f + r * 12.9f - 180, y = -5 - r * 4f; if (r > 1 && a > -22 && a < 30) continue; float[] q = {a, y, a + 0.6f, y}; dots = dots.length == 0 ? q : cat(dots, new float[]{N, N}, q); }
        s.cordUp("dots", "skirt", 0xe4d4c4, 0.62f, -0.35f, dots).det().skin("tear", "skirt", 0x0c0506, -18, -20, -30.8f, -11, -13, -30.8f, -2, -17, -30.8f, 6, -11, -30.8f, 15, -19, -30.8f, 24, -24, -30.8f).lathe("sash", "body", 0, 4.6f, 0, 0x6a1c20, 0, 6, 1.4f, 6.1f, 2.6f, 5.6f).flat().ball("sashBow#", "body", 3, 5.6f, -5, 2.2f, 1.4f, 0.9f, 0x6a1c20);
        s.skin("apron", "body", 0x46b8c4, -48, 9, 7, -40, 16, 6.6f, -20, 17.4f, 6.4f, 0, 17.6f, 6.4f, 20, 17.4f, 6.4f, 40, 16, 6.6f, 48, 9, 7).cord("apronStrap#", "body", 0x3fb4b8, 0.7f, 36, 16, 44, 19.6f, 80, 21).m(S.PLASTIC).ball("apple", "body", 0, 0, 0, 2.3f, 2.2f, 0.9f, 0xc8261e).on(0, 11.6f, 0.2f).ball("appleLeaf", "apple", 0.9f, 2.6f, 0, 1, 0.5f, 0.4f, 0x4a9a3a)
         .m(S.FELT).ball("collar#", "body", 2.2f, 20, -3, 2.4f, 1, 1.6f, WHT).rot(0.4f, 0, -0.3f).tube("tie", "body", 0, 19.4f, -4.2f, 0xb8282a, 0, 0, 0, 1, 0, -1.6f, -0.6f, 0.8f, 0, -4, -0.6f, 1.3f).sq(1, 0.5f).ball("sleeve#", "body", 6.4f, 17.6f, 0, 3.6f, 3.6f, 3.4f, 0xe0c030);
        s.m(S.PLASTIC).tube("arm#", "body", 7.2f, 17, 0, skin, 0, 0, 0, 1.6f, 1.6f, -5, 0, 1.5f, 3, -10, 0, 1.4f).ball("elbow#", "arm#", 3, -10, 0, 1.6f, 1.6f, 1.6f, Canon.shade(skin, 0.78f)).tube("fore#", "arm#", 3, -10, 0, skin, 0, 0, 0, 1.4f, 0.8f, -5, -1.4f, 1.3f, 1, -10, -3, 1.1f).ball("hand#", "fore#", 1, -11, -3.4f, 1.5f, 2, 1.1f, skin).tube("finger#", "hand#", 0, -1.4f, 0, skin, join(t(-1, 0, 0, 0.45f, -1.3f, -2.6f, -0.8f, 0.4f), t(0, 0, 0, 0.45f, 0, -3, -0.8f, 0.4f), t(1, 0, 0, 0.45f, 1.3f, -2.6f, -0.8f, 0.4f), t(-1.3f, 1.4f, 0, 0.45f, -2.6f, 0, -1, 0.4f)));
        s.m(S.FELT).tube("barb", "handR", 0, -2, -0.6f, 0xc89a5a, -2, 3.4f, 1, 1, 0, 0, -0.4f, 1, 6.4f, -9.4f, -3.4f, 1).m(S.PLASTIC).ball("barbHead", "barb", 8, -12, -4.4f, 2.6f, 2.6f, 2.6f, 0x5a4a30);
        int[] pc = {0xd8a42c, 0xc8382c, 0x3a8a4a, 0x3a6ab8}; for (int q = 0; q < 4; q++) { float[] g = new float[0]; for (int i = q; i < 28; i += 4) { double p = Math.acos(1 - 2 * (i + 0.5) / 28), a = i * 2.39996; float x = (float) (Math.sin(p) * Math.cos(a)), y = (float) Math.cos(p), z = (float) (Math.sin(p) * Math.sin(a)); float[] e = {x * 2, y * 2, z * 2, 0.55f, x * 6, y * 6, z * 6, 0.5f, x * 8.4f, y * 8.4f, z * 8.4f, 0.03f}; g = g.length == 0 ? e : join(g, e); } s.tube("pencil" + q, "barbHead", 0, 0, 0, pc[q], g); }
        s.m(S.PLASTIC).ball("head", "body", 0, 23, -0.6f, 7.6f, 8.4f, 7.4f, 0, 7.4f, 0, skin);
        s.ball("eyeW#", "head", 0, 0, 0, 2.2f, 2.3f, 1.1f, 0xe4ddcc).on(23, 8, 0).ball("iris#", "eyeW#", 0, 0, -0.75f, 1.6f, 1.65f, 0.75f, nm ? 0x120e0e : 0x3a2c24).ball("pupil#", "iris#", 0, 0, -0.5f, 0.85f, 0.85f, 0.35f, BLK).ball("glint#", "iris#", 0.5f, 0.6f, -0.7f, 0.32f, 0.32f, 0.2f, 0xffffff).m(S.FELT).cord("eyeBag#", "head", 0x5a2420, 0.4f, 6, 6, 11, -4, 23, -9, 35, -4, 40, 6, 36, 19, 23, 25, 10, 19, 6, 6).cord("crack", "head", 0x7a2a26, 0.3f, 2, 26, 6, 34, 1, 40, 7, 48, 3, 56, N, N, 6, 34, 12, 38, N, N, -50, -4, -58, 6, -56, 14, N, N, 50, -4, 58, 4, 55, 12).det().spot("noseHole", "head", 0x5a1418, 0, 1, 5, 7);
        s.m(S.FELT).skin("tornJaw", "head", 0x8e2a2c, -62, 0, -10, -46, -2, -42, -24, -5, -56, 0, -3, -62, 24, -5, -56, 46, -2, -42, 62, 0, -10).cord("muscle", "head", 0xb84844, 0.5f, -26, -5, -22, -15, N, N, -16, -5, -14, -16, N, N, -6, -4, -5, -17, N, N, 6, -4, 5, -17, N, N, 16, -5, 14, -16, N, N, 26, -5, 22, -15, N, N, 38, -5, 34, -14, N, N, -38, -5, -34, -14).det().cord("tornEdge", "head", 0xc49a80, 0.36f, -63, 1, -46, -1, -24, -4, 0, -2, 24, -4, 46, -1, 63, 1, 47, -43, 25, -57, 0, -63, -25, -57, -47, -43, -63, 1).skin("maw", "head", 0x16060a, -44, -12, -16, -30, -14, -40, 0, -15, -50, 30, -14, -40, 44, -12, -16).bowl(4).ball("tongue", "head", 0, 1.9f, -3.8f, 2.6f, 0.9f, 2.4f, 0x9c3a40).rot(-0.4f, 0, 0).m(S.PLASTIC).pegs("teeth", "head", 0xf0e4c8, 0.6f, 0.95f, -38, -13, 0.8f, -29.4f, -14.6f, 0.9f, -20, -15.6f, 1, -10, -16.4f, 1.1f, 0, -16.6f, 1.1f, 10, -16.4f, 1.1f, 20, -15.6f, 1, 29.4f, -14.6f, 0.9f, 38, -13, 0.8f).cord("gum", "head", 0xb8383c, 0.42f, -42, -10.6f, -30, -12.4f, -15, -13.6f, 0, -14, 15, -13.6f, 30, -12.4f, 42, -10.6f).pegs("teethD", "head", 0xe8dcc0, 0.5f, -0.95f, -32, -32, 0.6f, -24, -38, 0.7f, -14.4f, -42.6f, 0.8f, -4.8f, -44.6f, 0.8f, 4.8f, -44.6f, 0.8f, 14.4f, -42.6f, 0.8f, 24, -38, 0.7f, 32, -32, 0.6f)
         .m(S.FELT).spot("blush#", "head", 0xd86a5c, 46, 2, 8, 7).ball("nose", "head", 0, 0, 0, 0.9f, 0.8f, 0.8f, skin).on(0, -3, 0.1f);
        int gold = Canon.shade(hair, 1.12f), dim = Canon.shade(hair, 0.66f);
        s.m(S.HAIR).skin("hairCap", "head", hair, -180, 89, -50, -120, 89, -46, -80, 89, -20, -56, 89, 18, -30, 89, 34, 0, 89, 46, 30, 89, 34, 56, 89, 18, 80, 89, -20, 120, 89, -46, 180, 89, -50)
         .locks("combR", "head", hair, 1.5f, 13, 0.35f, S.row(-10, 86, 14, 64, 36, 40, 50, 14), S.row(-8, 84, 40, 66, 62, 38, 64, 2), S.row(0, 84, 90, 66, 92, 30, 82, -20))
         .locks("combL", "head", hair, 1.5f, 13, 0.35f, S.row(-12, 86, -24, 62, -40, 38, -52, 14), S.row(-14, 84, -50, 64, -64, 36, -66, 2), S.row(-20, 84, -100, 64, -94, 30, -82, -20))
         .locks("combB", "head", dim, 1.7f, 10, 0.2f, S.row(-180, 86, -130, 60, -120, 20, -110, -30), S.row(-180, 88, -180, 60, -180, 20, -180, -36), S.row(-180, 86, -230, 60, -240, 20, -250, -30))
         .locks("combTop#", "head", gold, 1f, 5, 0.9f, S.row(0, 84, 24, 62, 46, 38, 56, 8), S.row(0, 84, 58, 64, 74, 34, 74, -10));
        s.tube("hair#", "head", 3, 14.6f, 0, hair, join(t(1.4f, -2, -4.6f, 1.6f, 3.6f, -5, -4.8f, 1.9f, 5, -9.6f, -3.4f, 2.1f, 4.2f, -14.4f, -3, 2.2f, 5.6f, -18.4f, -2.4f, 2, 4.2f, -22, -3, 1.2f, 2.8f, -23, -3.6f, 0.2f), t(3, -3, -2.4f, 2, 5.6f, -7, -1.6f, 2.3f, 6, -12, -0.8f, 2.4f, 7, -17, -0.4f, 2.2f, 5.6f, -21.4f, -0.8f, 1.5f, 5, -24, -1, 0.2f), t(3, -2, 1, 2.2f, 5.6f, -7, 2, 2.4f, 5, -13, 2.4f, 2.5f, 6.4f, -18.4f, 2.4f, 2.1f, 5, -23, 2, 0.4f), t(1, -2, 4, 2.4f, 2.6f, -8, 6.2f, 2.6f, 1.6f, -14, 6, 2.6f, 2.4f, -20, 5.6f, 2.1f, 1.4f, -24.4f, 5, 0.3f), t(-1.8f, -2, 5.4f, 2.2f, -1.4f, -9, 7.2f, 2.6f, -2, -16, 6.6f, 2.5f, -1.6f, -23, 5.8f, 0.4f)))
         .tube("hairLit#", "hair#", 0, 0, 0, gold, join(t(2.6f, -3, -5.4f, 0.8f, 5, -6.4f, -5.2f, 1, 6.4f, -11, -3.4f, 1.1f, 5.6f, -15.4f, -3.6f, 1, 7, -19.4f, -2.6f, 0.2f), t(4.6f, -4, -2, 0.9f, 7.6f, -9, -1, 1.1f, 7.6f, -14, -0.4f, 1.1f, 8.8f, -18.4f, 0, 0.9f, 7.4f, -23, 0, 0.2f), t(4.6f, -4, 2.6f, 0.9f, 7.4f, -9.4f, 3.4f, 1.1f, 6.8f, -15, 3.6f, 1.1f, 8, -21, 3.4f, 0.2f))).det();
        float[] ringlet = null; for (float[] c : new float[][]{{9, -8.4f, -1, 4.6f}, {8.4f, -16.4f, -2, 5.2f}, {5, -17, 5, 5}}) { float[] q = new float[52]; for (int i = 0; i < 13; i++) { double t = i * 0.72; float r = c[3] * (1 - i * 0.066f); q[i * 4] = c[0] + (float) Math.cos(t) * r; q[i * 4 + 1] = c[1] + (float) Math.sin(t) * r; q[i * 4 + 2] = c[2] - i * 0.3f; q[i * 4 + 3] = 1.6f - i * 0.06f; } ringlet = ringlet == null ? q : join(ringlet, q); }
        s.tube("hairCurl#", "hair#", -1, 0, 0, Canon.shade(hair, 1.08f), ringlet);
        s.m(S.FELT).tube("hairWisp", "head", 0, 15.4f, 0, hair, 0, 0, 0, 0.3f, -1, 2.6f, 0, 0.25f, 1.4f, 3.6f, -0.4f, 0.2f, 3.4f, 2.6f, -0.4f, 0.15f).det().ball("hairBow#", "head", 0, 0, 0, 0, 0, 0, 0xb0242a); s.d.parts.removeIf(p -> p.name.startsWith("hairBow"));
        return s.tube("hairBow", "head", 7, 12.6f, -4.4f, 0xb0242a, join(t(0, 0, 0, 0.6f, 1.6f, 0.7f, 0.2f, 1.3f, 3.2f, 1.2f, 0.5f, 1.7f, 3.9f, 1.3f, 0.6f, 1.2f), t(0, 0, 0, 0.6f, -1.6f, 0.7f, 0.2f, 1.3f, -3.2f, 1.2f, 0.5f, 1.7f, -3.9f, 1.3f, 0.6f, 1.2f), t(0, 0.5f, -0.3f, 0.8f, 0, -0.5f, -0.3f, 0.8f))).sq(1, 0.55f).rot(0, -0.7f, 0.35f);
    }
    static float[] cat(float[]... t) { int n = 0; for (float[] x : t) n += x.length; float[] o = new float[n]; int at = 0; for (float[] x : t) { System.arraycopy(x, 0, o, at, x.length); at += x.length; } return o; }

    /** Doey: a melted heap of swirled dough with a long neck, tiny bowler hat and an ear-to-ear smile. */
    static S doey(S s, int c1, int yel, int org, int red) {
        s.m(S.PLASTIC).tube("leg#", null, 8, 16, 0, red, 0, 4, 0, 8, 0.6f, -2, 0, 7, 0.8f, -7, 0, 6.6f).tube("shin#", "leg#", 0.8f, -7, 0, red, 0, 1, 0, 6.6f, 0.4f, -4, -0.6f, 6.4f, 0.4f, -6.6f, -1.2f, 5.6f).tube("foot#", "shin#", 0.4f, -4.6f, -1, red, 0, 0, 0, 5, 0, -1.6f, -4.4f, 3.6f);
        s.lathe("body", null, 0, 14, 0, c1, -2, 11, 4, 16, 12, 17, 22, 14.6f, 32, 11, 40, 6.6f, 45, 4).flat().sq(1, 0.8f).ball("hips", "body", 0, 1.6f, 0, 16.4f, 6.6f, 13.4f, red);
        s.skin("melt", "body", red, -180, 9, -1, -140, 5, -1, -100, 11, -1, -60, 6, -1, -20, 12, -1, 20, 7, -1, 60, 13, -1, 100, 6, -1, 140, 10, -1, 180, 9, -1).skin("swA", "body", yel, 6, 30, 22, 18, 36, 12, 34, 33, 9, 52, 34, 18, 66, 28, 22).skin("swB", "body", org, -70, 36, 28, -52, 40, 22, -36, 36, 24, -24, 30, 27).skin("swC", "body", red, -44, 20, 13, -34, 23, 9, -22, 21, 11, -14, 17, 14).skin("swD", "body", yel, 120, 34, 22, 150, 38, 12, 190, 30, 18).skin("swE", "body", org, -150, 26, 18, -125, 30, 12, -100, 24, 16).skin("swF", "body", org, 40, 16, 12, 56, 22, 10, 74, 17, 12).skin("swG", "body", Canon.shade(c1, 1.16f), -24, 20, 17, -8, 24, 13, 4, 20, 16).skin("swH", "body", yel, -84, 20, 15, -70, 24, 14, -56, 19, 16).skin("swI", "body", red, 80, 40, 34, 110, 42, 30, 140, 37, 34);
        for (int i = 0; i < 4; i++) s.skin("drip" + i, "body", yel, 22 + i * 7, 14, 10.6f - i % 2 * 2, 24.5f + i * 7, 14, 9 - i % 2 * 2.4f, 27 + i * 7, 14, 10.6f - i % 2 * 2).det();
        for (int side = -1; side <= 1; side += 2) { String q = side < 0 ? "L" : "R"; int col = side < 0 ? org : yel, two = side < 0 ? red : c1;
            s.tube("arm" + q, "body", side * 10, 34, 0, col, -side * 2, 0, 0, 5.6f, side * 4.4f, -3, 0, 5.4f, side * 8.4f, -10, 0, 4.8f, side * 9.6f, -16, 0, 4.6f).tube("fore" + q, "arm" + q, side * 9.6f, -16, 0, col, 0, 0.6f, 0, 4.6f, side, -7, -1.4f, 4.8f, side * 0.6f, -14, -3, 5.2f).spot("swF" + q, "fore" + q, two, side * 20, -7, 50, 3.4f)
             .ball("hand" + q, "fore" + q, side * 0.6f, -16.4f, -3.4f, 5.2f, 5, 4, col).tube("finger" + q, "hand" + q, 0, -3, 0, col, join(t(-3, 0, 0, 2.2f, -4, -4, -1, 2), t(0, 0, 0, 2.3f, 0, -5, -1, 2), t(3, 0, 0, 2.2f, 4, -4, -1, 2), t(-side * 3.6f, 3, 0, 2, -side * 6.4f, 1, -1.4f, 1.8f))); }
        s.tube("neck", "body", 0, 43, 0, c1, 0, -2, 0, 5, 0.8f, 5, 0, 3.8f, 0, 11, -0.6f, 3.6f);
        s.ball("head", "neck", 0, 11, -0.6f, 12.4f, 12.4f, 11.4f, 0, 9.6f, 0, c1).skin("faceMark", "head", Canon.shade(c1, 1.18f), 40, 60, 40, 60, 66, 20, 84, 50, 10, 100, 30, 14);
        s.m(S.FELT).skin("grin", "head", 0x0a0708, -62, 6, 4, -50, 3, -24, -32, -1, -44, 0, -3, -54, 32, -1, -44, 50, 3, -24, 62, 6, 4).m(S.PLASTIC).cord("lip", "head", Canon.shade(c1, 1.12f), 0.7f, -63, 7, -50, 4, -32, 0, 0, -2, 32, 0, 50, 4, 63, 7, 51, -25, 33, -45, 0, -55, -33, -45, -51, -25, -63, 7);
        s.m(S.FELT).skin("eye#", "head", 0x0a0708, 10, 23, 21, 15, 34, 21.5f, 24, 37, 23, 33, 33, 21, 38, 22, 20.5f).m(S.PLASTIC).cord("eyeRim#", "head", Canon.shade(c1, 1.12f), 0.5f, 9, 22, 14, 35, 24, 38.5f, 34, 34, 39, 21, 24, 21.6f, 9, 22);
        for (var p : s.d.parts) if (p.name.matches("grin|lip|eye(Rim)?[LR]")) p.when = 1;
        s.m(S.FELT).skin("eyeA#", "head", 0x060405, 9, 17, 14, 16, 24.6f, 14.4f, 26, 34, 16.6f, 35, 40, 20, 40, 34, 25).when(2).skin("mawA", "head", 0x060405, -48, -6, -20, -38, -5, -44, -22, -10, -50, -6, -12, -46, 10, -11, -50, 26, -9, -47, 40, -5, -44, 48, -6, -20).when(2)
         .m(S.PLASTIC).cord("lipA", "head", Canon.shade(c1, 1.12f), 0.7f, -49, -5, -38, -3.6f, -22, -8.6f, -6, -10.6f, 10, -9.6f, 26, -7.6f, 40, -3.6f, 49, -5, 49, -21, 41, -46, 26, -49, 10, -52, -6, -48, -22, -52, -39, -46, -49, -21, -49, -5).when(2).cord("eyeRimA#", "head", Canon.shade(c1, 1.12f), 0.5f, 8, 15.4f, 16, 26, 26, 35.6f, 35.6f, 42, 41.6f, 34, 40, 24, 35, 18.8f, 26, 15.2f, 16, 13, 8, 15.4f).when(2)
         .teeth("teethA", "head", 0xc4141c, 0.75f, 0.92f, -40, -7, 3.2f, -31, -8.6f, 4, -22, -11, 3.4f, -13, -12, 4.2f, -4, -13, 3.6f, 5, -12.6f, 4.2f, 14, -12, 3.4f, 23, -10.6f, 4.2f, 32, -8, 3.6f, 41, -7, 3).when(2).teeth("teethB", "head", 0xc4141c, 0.75f, -0.92f, -36, -42, 3, -26, -46, 3.6f, -16, -46, 3, -6, -44, 3.8f, 4, -45, 3.2f, 14, -47, 3.8f, 24, -45, 3.2f, 35, -42, 3.4f).when(2);
        return s.lathe("hatBrim", "head", 0, 21.6f, 0, 0x2f56b0, 0, 6.4f, 0.8f, 6.6f, 1.2f, 6).flat().rot(0, 0, -0.08f).lathe("hat", "hatBrim", 0, 1, 0, 0x2f56b0, 0, 3.7f, 3, 4.1f, 5, 3.6f, 6, 2f).lathe("hatBand", "hatBrim", 0, 1, 0, 0x1c3270, 0, 3.95f, 1.4f, 4.15f).flat();
    }

    /** Frizzy tufts at the end of every other pair of 4-row ropes in a bundle. */
    static float[] fray(float[] g, float len) {
        float[] o = null; for (int i = 0; i + 16 <= g.length; i += 20) { if (i / 20 % 4 > 1) continue; float x = g[i + 12], y = g[i + 13], z = g[i + 14], X = x - g[i + 8], Y = y - g[i + 9], Z = z - g[i + 10], l = len / (float) Math.sqrt(X * X + Y * Y + Z * Z), r = g[i + 15]; float[] q = {x - X * l * 0.3f, y - Y * l * 0.3f, z - Z * l * 0.3f, 0.01f, x + X * l, y + Y * l, z + Z * l, r * 1.2f}; o = o == null ? q : join(o, q); }
        return o;
    }
    /** Yarnaby: a lion made of yarn, rainbow rope mane down to the floor, button-eyed face disc, heavy clawed paws. */
    static S yarnaby(S s) {
        int fur = 0xd8752c, tan = 0xd8a868; int[] col = {0xc8402c, 0xd86a2c, 0x7a9a2c, 0x2f8a4a, 0x2a7a7c, 0x2c4aa0, 0x5a2f9a, 0xa02c8a};
        s.m(S.FUR).ball("body", null, 0, 42, 6, 17, 16, 27, 0x3a5a3a);
        for (int i = 0; i < 2; i++) { String u = i == 0 ? "arm#" : "leg#", l = i == 0 ? "fore#" : "shin#", f = i == 0 ? "hand#" : "foot#"; float z = i == 0 ? -13 : 24;
            s.m(S.SHAG).tube(u, i == 0 ? "body" : null, 11, i == 0 ? -8 : 34, i == 0 ? z - 6 : z, fur, 0, 3, 0, 6, 0.6f, -5, 0, 5.6f, 0.8f, -14, 0, 4.8f).fur(1).walk(0.55f, i == 0 ? PI : 0).tube(l, u, 0.8f, -14, 0, fur, 0, 1, 0, 4.8f, 0, -6, -0.4f, 4.4f, 0, -13, -1, 5).fur(1);
            s.m(S.FELT).ball(f, l, 0, -14, -1.4f, 6.6f, 4.6f, 7.6f, 0, -1.6f, -2, tan).tube("toes#".replace("#", i + "#"), f, 0, -2.6f, -6.6f, tan, join(t(-4.4f, 0, 2, 2.4f, -5, 0, -2.4f, 2.3f), t(-1.6f, 0.4f, 1.4f, 2.4f, -1.8f, 0.2f, -4, 2.4f), t(1.6f, 0.4f, 1.4f, 2.4f, 1.8f, 0.2f, -4, 2.4f), t(4.4f, 0, 2, 2.4f, 5, 0, -2.4f, 2.3f)))
             .m(S.PLASTIC).tube("claw" + i + "#", "toes" + i + "#", 0, 0, 0, 0x4a3a30, join(t(-5, 0.6f, -4, 1.1f, -5.6f, 0.4f, -7, 0.8f, -5.8f, -2, -9.6f, 0.06f), t(-1.8f, 0.8f, -5.6f, 1.1f, -2, 0.6f, -9, 0.8f, -2.1f, -2, -11.6f, 0.06f), t(1.8f, 0.8f, -5.6f, 1.1f, 2, 0.6f, -9, 0.8f, 2.1f, -2, -11.6f, 0.06f), t(5, 0.6f, -4, 1.1f, 5.6f, 0.4f, -7, 0.8f, 5.8f, -2, -9.6f, 0.06f))); }
        // ropes over the back: warm on top, cool towards the hem
        for (int c = 0; c < 6; c++) { float[] g = new float[0]; for (int k = 0; k < 8; k++) for (int sd = -1; sd <= 1; sd += 2) { float ang = 0.16f + c * 0.27f + (k % 2) * 0.09f, z = -15 + k * 6.4f + (c % 2) * 2, w = 1 - Math.max(0, z - 14) / 40, x = (float) Math.sin(ang) * 17.4f * w, y = (float) Math.cos(ang) * 16.4f, L = 11 + (k * 5 + c * 3) % 5;
                float ox = (float) Math.sin(ang + 0.5f), oy = (float) Math.cos(ang + 0.62f); float[] q = {sd * x * 0.9f, y * 0.92f, z, 1.9f, sd * (x + ox * L * 0.4f), y + oy * L * 0.3f + 1, z + 1.4f, 2.2f, sd * (x + ox * L * 0.8f), y + oy * L * 0.4f - 2, z + 3.4f, 2.1f, sd * (x + ox * L * 1.05f), y + oy * L * 0.4f - 6.4f, z + 5, 1.5f}; g = g.length == 0 ? q : join(g, q); }
            s.m(S.ROPE).tube("rope" + c, "body", 0, 0, 0, col[c], g).m(S.SHAG).tube("ropeEnd" + c, "body", 0, 0, 0, Canon.shade(col[c], 1.1f), fray(g, 1.5f)).fur(1.6f).det(); }
        s.m(S.YARN).tube("tail", "body", 0, 2, 26, fur, 0, 0, 0, 2, 0, 4, 8, 1.8f, 0, 2, 16, 1.8f).ball("tailTip", "tail", 0, 1, 19, 3.6f, 3.6f, 4.4f, col[0]);
        s.m(S.FELT).ball("head", "body", 0, 10, -23, 4, 4, 4, 0, 1, 0, 0x5a2a1c).ball("face", "head", 0, 0, 0, 12.6f, 12.6f, 10.4f, 0, 1, -4, 0xe0a860).when(1);
        for (int c = 0; c < 8; c++) { float[] g = new float[0]; for (int k = 0; k < 4; k++) for (int ly = 0; ly < 2; ly++) for (int sd = -1; sd <= 1; sd += 2) { double a = (c + k / 4f + ly * 0.12f) / 8 * Math.PI; float x = sd * (float) Math.sin(a), y = (float) Math.cos(a), R = 9.6f + ly, L = 11 + (k * 3 + c) % 4 - ly * 2, z = ly * 3.4f; float dr = -2.4f - Math.max(0, y) * 1.4f;
                float[] q = {x * R, y * R, z - 1, 1.7f, x * (R + L * 0.4f), y * (R + L * 0.4f), z - 1.6f, 2f, x * (R + L * 0.8f), y * (R + L * 0.8f) + dr * 0.5f, z + 1, 2f, x * (R + L), y * (R + L) + dr * 1.4f, z + 4, 1.4f}; g = g.length == 0 ? q : join(g, q); }
            s.m(S.ROPE).tube("mane" + c, "head", 0, 1, -2, col[c], g).m(S.SHAG).tube("maneEnd" + c, "head", 0, 1, -2, Canon.shade(col[c], 1.1f), fray(g, 1.4f)).fur(1.6f).det(); }
        s.m(S.ROPE).tube("hairTop", "head", 0, 11, -4, col[1], join(t(0, 0, 0, 1.8f, -2, 7, 1, 2, -5, 14, 3, 1.6f), t(1, 0, 0, 1.8f, 3, 6, 1, 2, 7, 11, 3, 1.4f)));
        s.m(S.PLASTIC).ball("eyeW#", "face", 0, 0, 0, 4.5f, 4.7f, 1.5f, 0xece4d4).on(25, 12, -0.2f).ball("eye#", "eyeW#", 0, 0, -0.6f, 3.8f, 4, 1.8f, 0x100c0c).ball("glint#", "eye#", 1.2f, 1.6f, -1.4f, 0.7f, 0.7f, 0.35f, 0xffffff)
         .m(S.FELT).cord("smile", "face", 0x3a2418, 0.24f, -50, -4, -47, -9, -35, -21, -18, -28, 0, -30, 18, -28, 35, -21, 47, -9, 50, -4).cord("seam", "face", 0x9a6a3c, 0.2f, 0, 80, 0, 40, 0, 8, 0, -28, N, N, -88, 0, -60, 2, N, N, 60, 2, 88, 0).det().m(S.PLASTIC).teeth("teeth", "face", 0xe6e0d4, 1.35f, -0.96f, -33, -21, 3.4f, 33, -21, 3.4f).teeth("teethD", "face", 0xe6e0d4, 1.2f, -0.96f, -13, -29, 2.9f, 13, -29, 2.9f);
        // hunting: the face splits down the seam into two cups of teeth around a round throat
        s.m(S.FELT).tube("half#", "head", 10, 1.4f, -6, 0xe0a860, 0, 0, 7, 5, 0, 0, 4.4f, 9, 0, 0, 0, 11.2f, 0, 0, -5, 12, 0, 0, -6, 11.4f).flat().rot(0.08f, -0.32f, 0).when(2).tube("flesh#", "half#", 0, 0, 0, 0xa02228, 0, 0, -6.2f, 11.3f, 0, 0, -4, 10.4f, 0, 0, 0, 9, 0, 0, 3, 6, 0, 0, 4.4f, 0.4f).flat().when(2).ball("fleshD#", "half#", 0, 0, 3, 5, 5, 1.4f, 0x2c0508).when(2).ball("eyeB#", "half#", 10.6f, 4, 1.4f, 2.6f, 4.6f, 4, 0x100c0c).when(2);
        float[] fang = null; for (int i = 0; i < 30; i++) { boolean in = i >= 17; double t = Math.PI * 2 * (in ? (i - 17) / 13.0 : i / 17.0); float x = (float) Math.cos(t), y = (float) Math.sin(t), R = in ? 9.6f : 11.4f, L = in ? 2.6f : 3.6f + i % 3, z = in ? -1.6f : -5.8f; float[] q = {x * R, y * R, z, 1f, x * (R - L * 0.5f), y * (R - L * 0.5f), z - 1.6f, 0.75f, x * (R - L), y * (R - L), z - 1.8f, 0.05f}; fang = fang == null ? q : join(fang, q); }
        s.m(S.PLASTIC).tube("fangB#", "half#", 0, 0, 0, 0xe8dcc0, fang).when(2).m(S.FELT).ball("throat", "head", 0, 0, -6.4f, 4.6f, 5.2f, 3.4f, 0x7a1418).when(2).spot("throatD", "throat", 0x080204, 0, 0, 46, 46).when(2);
        float[] ring = new float[30]; for (int i = 0; i < 10; i++) { double t = Math.PI * 2 * i / 10; ring[i * 3] = 48 * (float) Math.cos(t); ring[i * 3 + 1] = 48 * (float) Math.sin(t); ring[i * 3 + 2] = 1.8f; }
        return s.m(S.PLASTIC).teeth("throatT", "throat", 0xe8dcc0, 0.5f, 0, ring).when(2).m(S.FELT);
    }

    /** Hallucination palette for characters the games never showed as nightmares: grimy, with the white pinpoint eyes both canon nightmares have. */
    static S dark(S s, float f) {
        for (var p : s.d.parts) if (!p.glow) p.color = Canon.shade(p.color, f);
        for (String e : new String[]{"L", "R"}) for (var p : java.util.List.copyOf(s.d.parts)) if (p.name.equals("eye" + e) || p.name.equals("eyeW" + e)) { var q = new CreatureDef.Part("pupilG" + e, p.name, 0, 0, -p.d * 0.48f, p.w * 0.2f, p.w * 0.2f, p.d * 0.16f, 0, 0, 0, 0xf4f4ff); q.shape = Shapes.BALL; q.glow = true; s.d.parts.add(q); }
        return s;
    }

    static {
        c("mommy_long_legs", 103, s -> longLegs(s, 0xf07ba4, 0xdc3a66, 0xe04a6c, 0xd0303f, 0x5cc4cc, 0xea6a96, 0xc8285a, 0x5cc83a, false, false, false));
        c("mini_mommy", 97, s -> longLegs(s, 0xf07ba4, 0xdc3a66, 0xe04a6c, 0xd0303f, 0x5cc4cc, 0xea6a96, 0xc8285a, 0x5cc83a, false, true, false));
        c("baby_long_legs", 100, s -> baby(s));
        c("nightmare_mommy", 103, s -> longLegs(s, 0xd8688f, 0xa82448, 0xa82440, 0xa02434, 0x4aa8b4, 0xc84a78, 0x9c1c44, 0xaeb8a0, false, false, true));
        c("daddy_long_legs", 108, s -> longLegs(s, 0x3a9ad8, 0x2c2fa8, 0xd8c83a, 0x6a5418, 0x2c2f8a, 0x4ab0dc, 0x2b3bc4, 0x2a2a30, true, false, false));
        c("catnap", 88, s -> catnap(s, 0x4c2c7c)); c("nightmare_catnap", 88, s -> nightCatnap(s));
        c("boxy_boo", 82, s -> boxy(s, 0xd0202a, 0x4a92e8, 0xecc02c)); c("mini_boxy_boo", 82, s -> boxy(s, 0xd0202a, 0x4a92e8, 0xecc02c)); c("nightmare_boxy_boo", 82, s -> dark(boxy(s, 0xa8182a, 0x3a6ab0, 0xb88a24), 0.72f));
        c("bunzo_bunny", 90, s -> bunzo(s, 0xeab85c, 0x46a04c)); c("nightmare_bunzo", 90, s -> { dark(bunzo(s, 0xcdb45e, 0x2f8a3c), 0.8f); int m = 0x4a2416; s.spot("stainA", "body", m, -24, 15, 20, 3).spot("stainB", "body", m, 40, 20, 18, 2).spot("stainC#", "ear#", m, 10, -21, 50, 3).spot("stainD", "head", m, 30, 52, 16, 9).spot("stainE", "head", m, -58, -34, 14, 9).spot("stainF#", "foot#", m, -20, 20, 40, 16).spot("stainG", "legL", m, 10, -8, 50, 2).spot("sole#", "foot#", 0xb0642c, 0, -14, 26, 18); });
        c("pj_pug_a_pillar", 51, s -> pj(s, 0xa866d8, 0x5cb0e8, 9, false)); c("mini_pj", 27, s -> pj(s, 0xa866d8, 0x5cb0e8, 4, true)); c("nightmare_pj", 51, s -> dark(pj(s, 0x7a3cb0, 0x3a78b0, 9, false), 0.68f));
        c("poppy", 68, s -> poppy(s));
        c("the_prototype", 98, s -> proto(s, 0xffe070)); c("mini_prototype", 98, s -> proto(s, 0xffe070)); c("nightmare_prototype", 98, s -> dark(proto(s, 0xff3020), 0.8f));
        c("miss_delight", 82, s -> delight(s, false)); c("nightmare_miss_delight", 82, s -> dark(delight(s, true), 0.85f));
        c("doey_the_doughman", 100, s -> doey(s, 0x1ed0ea, 0xf2dc2c, 0xf09a30, 0xc82a34)); c("mini_doey", 100, s -> doey(s, 0x1ed0ea, 0xf2dc2c, 0xf09a30, 0xc82a34)); c("mini_doughman", 100, s -> doey(s, 0xf2dc2c, 0x35c4e0, 0xe86aa8, 0x3f8fe0));
        c("yarnaby", 76, s -> yarnaby(s)); c("mini_yarnaby", 76, s -> yarnaby(s));
    }
    static void init() {}
    private SculptStars() {}
}
