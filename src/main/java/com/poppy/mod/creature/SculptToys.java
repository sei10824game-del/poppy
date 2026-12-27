package com.poppy.mod.creature;

import java.util.function.Consumer;
import static com.poppy.mod.creature.SculptStars.*;

/** Supporting toys: Pianosaurus, Lily, Harley's drone body, Candy Cat, Cat-Bee, Bron, Boogie Bot, Glowby and the Wrongside Outimals. */
final class SculptToys {
    static final float N = Float.NaN;
    static void c(String id, float total, Consumer<S> f) { Sculpt.MAP.put(id, d -> f.accept(new S(d, total))); }

    static S piano(S s) {
        int g = 0x4f9a3a, dk = 0x37742a, ivory = 0xf0ece0; int[] rb = {0xd8402c, 0xe0a02c, 0x3fae5a, 0x2fa89a, 0x2f86c8, 0x5a50c0, 0x8a3fa8};
        s.m(S.PLASTIC).tube("leg#", null, 12, 40, 6, g, 0, 6, 0, 8, 1, 0, -1, 8.4f, 1.6f, -9, -2, 6, 2, -17, 1, 4.6f).tube("shin#", "leg#", 2, -17, 1, g, 0, 1, 0, 4.6f, 0, -7, 3, 4, 0.4f, -14, 2, 4.6f, 0.6f, -19, 0, 6)
         .ball("foot#", "shin#", 0.6f, -20, -1, 7, 3.4f, 8.6f, 0, 0, -1.6f, g).ball("kneecap#", "leg#", 2, -17, -1, 4.6f, 4.6f, 4.6f, dk);
        for (int i = 0; i < 3; i++) s.tube("toe" + i + "#", "foot#", (i - 1) * 4, 0, -7, rb[i + 3], 0, 0.6f, 0, 2.3f, 0, 0.2f, -4, 1.8f, 0, -2.6f, -8, 0.1f);
        s.tube("body", null, 0, 46, 2, g, 0, -3, 22, 8, 0, -1, 14, 14, 0, 0, 2, 17, 0, 3, -10, 15, 0, 8, -18, 10).sq(0.9f, 1)
         .ball("belly", "body", 0, -5, -10, 13, 15, 16, ivory);
        for (int i = 0; i < 5; i++) { float a = -58 + i * 15; s.cord("key" + i, "belly", 0x1a1a1e, 1.1f, -7 - i % 2 * 12, a, 14 - i % 2 * 9, a); s.cord("gap" + i, "belly", 0x9a958a, 0.18f, -62, a + 7, 0, a + 7, 62, a + 7).det(); }
        for (int i = 0; i < 5; i++) s.tube("spike" + i, "body", 0, 15.5f - Math.abs(i - 1.6f) * 1.8f + (i == 0 ? -1 : 0), -11 + i * 7, rb[(i + 3) % 7], 0, -2, 0, 3.4f, 0, 3, 1, 2.2f, 0, 7.6f, 3, 0.1f).sq(0.6f, 1);
        s.tube("neck", "body", 0, 8, -17, g, 0, -2, 3, 9, 0, 6, -3, 6.4f, 0, 16, -7, 5, 0, 26, -9, 4.6f).skin("neckKeys", "neck", ivory, -62, 26, 2, -30, 26, 0, 0, 26, 0, 30, 26, 0, 62, 26, 2);
        for (int i = 0; i < 5; i++) s.cord("nkey" + i, "neck", 0x1a1a1e, 0.6f, -44, 4 + i * 4.6f, 0, 3.4f + i * 4.6f, 44, 4 + i * 4.6f).det();
        s.ball("head", "neck", 0, 27, -9, 13.6f, 9.4f, 12, 0, 5, -5, g).skin("grin", "head", 0x1c0a0c, -80, 26, 16, -54, 8, -32, -26, 0, -56, 0, -3, -62, 26, 0, -56, 54, 8, -32, 80, 26, 16);
        s.skin("keys", "head", ivory, -76, 22, 13, -54, 6, -29, -26, -2, -52, 0, -5, -58, 26, -2, -52, 54, 6, -29, 76, 22, 13); float[] gp = new float[0], bk = new float[0];
        for (int i = -6; i <= 6; i++) { float a = i * 11f, t = Math.abs(a) / 76, top = -5 + t * t * 27, bot = -58 + t * t * 70; float[] q = {a, top, a, bot}; gp = gp.length == 0 ? q : cat(gp, new float[]{N, N}, q); if (Math.floorMod(i, 7) % 3 != 2 && i < 6) { float am = a + 5.5f, tm = Math.abs(am) / 76, up = -5 + tm * tm * 27 - 2, lo = -58 + tm * tm * 70; float[] b = {am, up, am, up + (lo - up) * 0.5f}; bk = bk.length == 0 ? b : cat(bk, new float[]{N, N}, b); } }
        s.cord("keyGap", "head", 0x8a857a, 0.14f, gp).det().cord("keyBlack", "head", 0x141418, 0.72f, bk).cord("lip", "head", dk, 0.7f, -82, 28, -54, 10, -26, 2, 0, -1, 26, 2, 54, 10, 82, 28, 55, -35, 26, -59, 0, -65, -26, -59, -55, -35, -82, 28).tube("jaw", "head", 0, 0, -4, dk, -6, -2, -2, 0.6f, 6, -2, -2, 0.6f);
        for (int i = 2; i < 6; i += i == 3 ? 2 : 1) { float a = i * 11f + 1.6f, b = a + 7.8f, t = a / 76, v = b / 76; s.skin("keyHot" + i, "head", i % 2 == 0 ? 0xff6a1e : 0xe83a14, a, -5.6f + t * t * 27, -56 + t * t * 70, b, -5.6f + v * v * 27, -56 + v * v * 70).when(2).glow(); }
        s.ball("brow#", "head", 5.4f, 13, -8.4f, 4, 3.6f, 4, dk).ball("eye#", "brow#", 0.4f, 0, -2.6f, 2.4f, 2.4f, 1.9f, 0x3f7a2e).ball("pupil#", "eye#", 0, 0, -1.6f, 0.8f, 1.2f, 0.6f, 0x0c0c0e).ball("nostril#", "head", 0, 0, 0, 0.9f, 0.7f, 0.6f, 0x1c3a18).on(9, 16, 0).ball("cheek#", "head", 12.8f, 8.4f, -5, 3, 3, 3, 0xd88a70)
         .tube("horn#", "head", 8, 13, -2.4f, rb[0], 0, -1, 0, 2.6f, 1, 3, 0, 1.8f, 1.6f, 7, 0.6f, 0.1f).tube("hornM", "head", 0, 13.6f, -5, rb[0], 0, -1, 0, 2.8f, 0, 3.6f, 0, 1.9f, 0, 8, 0.6f, 0.1f); s.get("hornL").color = rb[1];
        s.tube("arm#", "body", 11, 0, -14, g, 0, 0, 0, 3.4f, 1, -4, -1, 3.2f, 0.6f, -9, -2, 2.8f).tube("fore#", "arm#", 0.6f, -9, -2, g, 0, 0, 0, 2.8f, -0.4f, -3, -4, 2.6f, -0.6f, -5, -9, 3).tube("claw#", "fore#", -0.6f, -5, -10, rb[1], -2, 0, 0, 1.3f, -2.4f, -2, -4, 1, -2.4f, -5, -6, 0.1f, N, N, N, N, 0, 0, 0, 1.3f, 0, -2, -4.6f, 1, 0, -5, -7, 0.1f, N, N, N, N, 2, 0, 0, 1.3f, 2.4f, -2, -4, 1, 2.4f, -5, -6, 0.1f);
        s.tube("tail", "body", 0, -2, 22, g, 0, 1, -3, 8.6f, 0, -3, 8, 6.4f, 0, -4, 17, 4.8f).tube("tailB", "tail", 0, -4, 17, g, 0, 0, 0, 4.8f, 0, 2, 9, 3.6f, 0, 10, 15, 2.6f, 0, 19, 17, 1.8f).ball("tailTip", "tailB", 0, 21, 17, 2.6f, 2.8f, 2.6f, 0x9ac85a);
        for (int i = 0; i < 3; i++) s.tube("tailSpike" + i, i < 2 ? "tail" : "tailB", 0, i < 2 ? 4.4f - i * 3 : 5, i < 2 ? 3 + i * 9 : 7, rb[5 + i % 2], 0, -1, 0, 1.8f, 0, 2, 0.6f, 1.2f, 0, 4.6f, 2, 0.1f);
        return s.m(S.FELT);
    }

    static S lily(S s) {
        int skin = 0xfcc0a4, hair = 0x4a18a0, dk = 0x241058, pur = 0x8a3fd0, blk = 0x26222c, gold = 0xf0c23a;
        s.m(S.PLASTIC).tube("leg#", null, 3.4f, 33, 0, skin, 0, 1, 0, 2, 0, -5, 0, 2, 0, -13, 0, 1.9f).tube("shin#", "leg#", 0, -13, 0, 0x3a2a48, 0, 0.6f, 0, 2.3f, 0, -6, 0, 2.5f, 0, -13, 0, 2.6f).ball("knee#", "leg#", 0, -12, 0, 2.6f, 1.6f, 2.6f, 0xb8b0c8).prism("legStar#", "shin#", 0, -6, -2.6f, 1f, gold, S.star(1.9f, 0.85f, 5)).ball("foot#", "shin#", 0, -14.6f, 0, 3.2f, 3, 5.4f, 0, -0.8f, -1.8f, pur).cord("shoeStrap#", "foot#", Canon.shade(pur, 0.6f), 0.5f, -80, 24, 0, 40, 80, 24);
        s.m(S.FELT).lathe("body", null, 0, 33, 0, pur, -1, 4, 4, 3.8f, 9, 4.4f, 13, 4.6f, 16, 3, 18, 1.6f).sq(1, 0.8f).lathe("dress", "body", 0, 0, 0, blk, -8.6f, 9, -8, 9.1f, -3, 6.6f, 2, 4.6f, 7, 4.4f, 11, 4.4f, 11.6f, 3).flat().sq(1, 0.85f);
        float[] g = new float[0]; for (int i = 0; i < 14; i++) { double a = Math.PI * 2 * (i + 0.5) / 14; float x = (float) Math.sin(a) * 8.6f, z = (float) Math.cos(a) * 8.6f; float[] q = {x, -7, z, 1.8f, x * 1.05f, -9.6f, z * 1.05f, 1.2f, x * 1.1f, -12f, z * 1.1f, 0.1f}; g = g.length == 0 ? q : join(g, q); }
        s.tube("skirtHem", "dress", 0, 0, 0, blk, g).lathe("petti", "body", 0, 0, 0, 0xa884c8, -9.6f, 7.6f, -9, 7.7f, -4, 5).flat().cord("strap#", "body", blk, 0.7f, 30, 10, 34, 14.4f, 60, 16.4f, 120, 15, 150, 10);
        s.m(S.PLASTIC).prism("star", "body", 0, 7.6f, -4, 1.6f, gold, S.star(2.9f, 1.3f, 5)).rot(0, 0, 0.2f).m(S.FELT).ball("sleeve#", "body", 5, 13.4f, 0, 2.8f, 2.8f, 2.7f, pur);
        s.m(S.PLASTIC).tube("arm#", "body", 5.6f, 13, 0, skin, 0, 0, 0, 1.3f, 1.4f, -4, 0, 1.3f, 2.4f, -8.4f, 0, 1.2f).ball("elbow#", "arm#", 2.4f, -8.4f, 0, 1.3f, 1.3f, 1.3f, Canon.shade(skin, 0.86f)).tube("fore#", "arm#", 2.4f, -8.4f, 0, skin, 0, 0, 0, 1.2f, 0.8f, -4, -1, 1.1f, 1.2f, -8, -2, 1).ball("hand#", "fore#", 1.3f, -9, -2.3f, 1.3f, 1.7f, 0.9f, skin).tube("finger#", "hand#", 0, -1.2f, 0, skin, join(t(-0.9f, 0, 0, 0.4f, -1.2f, -2.2f, -0.6f, 0.35f), t(0, 0, 0, 0.4f, 0, -2.6f, -0.6f, 0.35f), t(0.9f, 0, 0, 0.4f, 1.2f, -2.2f, -0.6f, 0.35f), t(-1.1f, 1, 0, 0.4f, -2.2f, -0.2f, -0.8f, 0.35f)));
        s.ball("head", "body", 0, 17.4f, -0.4f, 7.6f, 8, 7.2f, 0, 7.2f, 0, skin).pear(-0.1f).ball("earS#", "head", 7.5f, 5.4f, 0, 1.3f, 2.1f, 1.5f, skin).rot(0, -0.35f, -0.1f).ball("earIn#", "earS#", 0.5f, 0, -0.9f, 0.7f, 1.3f, 0.7f, Canon.shade(skin, 0.78f)).det();
        s.ball("eyeW#", "head", 0, 0, 0, 2.5f, 2.8f, 0.9f, 0xf8f6f4).on(23, 2, -0.2f).ball("pupil#", "eyeW#", 0, 0, -0.8f, 0.8f, 0.9f, 0.45f, BLK).ball("glint#", "pupil#", 0.25f, 0.3f, -0.35f, 0.25f, 0.25f, 0.15f, 0xffffff).cord("eyeLine#", "head", 0x3a1a4a, 0.26f, 8, 3, 13, 16, 23, 22.5f, 34, 16, 39, 4, 44, 8).cord("brow#", "head", dk, 0.4f, 11, 31, 22, 37, 36, 32);
        s.m(S.FELT).skin("grin", "head", 0x4a1420, -34, -17, -18, -18, -20, -38, 0, -21, -44, 18, -20, -38, 34, -17, -18).bowl(3.4f).skin("teeth", "head", 0xfaf8f4, -29, -18.6f, -21, -16, -20.4f, -29, 0, -21.4f, -31, 16, -20.4f, -29, 29, -18.6f, -21).cord("lip", "head", 0xc06a6a, 0.24f, -35, -16.4f, -18, -19, 0, -20, 18, -19, 35, -16.4f, 19, -39, 0, -45, -19, -39, -35, -16.4f).ball("nose", "head", 0, 0, 0, 0.8f, 0.7f, 0.7f, skin).on(0, -8, 0.1f);
        s.m(S.HAIR).skin("hairCap", "head", hair, -180, 89, -44, -120, 89, -40, -84, 89, -8, -62, 89, 20, -40, 89, 38, -10, 89, 44, 14, 89, 50, 40, 89, 38, 62, 89, 20, 84, 89, -8, 120, 89, -40, 180, 89, -44).locks("fringe", "head", 0x9a3cf0, 1f, 13, 0.4f, S.row(16, 84, 10, 64, 0, 50, -14, 40), S.row(14, 84, -20, 64, -34, 46, -44, 30), S.row(8, 84, -50, 60, -62, 36, -66, 14))
         .locks("fringeB", "head", 0x7a2ad8, 0.9f, 8, 0.35f, S.row(18, 84, 28, 66, 38, 52, 40, 39), S.row(22, 84, 52, 62, 60, 40, 62, 18))
         .locks("comb#", "head", hair, 1f, 9, 0.2f, S.row(20, 88, 84, 66, 86, 30, 80, -8), S.row(60, 88, 130, 50, 124, 10, 112, -30), S.row(170, 88, 176, 50, 172, 10, 168, -36)).locks("combDark#", "head", dk, 0.8f, 5, 0.6f, S.row(20, 86, 70, 66, 76, 34, 72, 4), S.row(60, 88, 110, 60, 106, 24, 98, -14)).locks("sideLock#", "head", hair, 0.7f, 4, 0.5f, S.row(66, 30, 72, 8, 72, -16, 66, -36), S.row(76, 26, 80, 4, 78, -18, 74, -44)).m(S.METAL).cord("pin#", "head", 0x8a8890, 0.22f, 50, 24, 56, 28, 60, 24, 57, 20, 54, 23, 56, 25).det();
        // two braids that sweep up into a heart and hang to the knees, one heavy tail behind down to the floor
        s.m(S.HAIR).tube("hairTop", "head", 0, 14.6f, 2, hair, 0, -2, 0, 4.4f, 0, 2.6f, 2, 4.4f, 0, 2, 7, 4);
        float[] bx = {1, 6, 12, 18, 22, 23.4f, 22.6f, 20.4f, 18}, by = {1, 5, 6.4f, 4, -3, -12, -21, -29, -36};
        for (int side = -1; side <= 1; side += 2) { String q = side < 0 ? "L" : "R"; int n = 33; float[] A = new float[n * 4], B = new float[n * 4];
            for (int i = 0; i < n; i++) { float u = i / 4f; int e = Math.min(7, (int) u); float f = u - e, x = bx[e] + (bx[e + 1] - bx[e]) * f, y = by[e] + (by[e + 1] - by[e]) * f, w = 1.35f - i * 0.012f, z = (float) Math.sin(i * 1.1f) * 1.1f, o = (float) Math.cos(i * 1.1f) * 1.1f, up = Math.max(0, 1 - i / 12f);
                A[i * 4] = side * (x + o * (1 - up)); A[i * 4 + 1] = y + o * up; A[i * 4 + 2] = z; A[i * 4 + 3] = w; B[i * 4] = side * (x - o * (1 - up)); B[i * 4 + 1] = y - o * up; B[i * 4 + 2] = -z; B[i * 4 + 3] = w; }
            s.m(S.HAIR).tube("braid" + q, "head", 0, 14, 2, pur, A).tube("braidB" + q, "braid" + q, 0, 0, 0, dk, B).tube("braidTip" + q, "braid" + q, side * 18, -36, 0, pur, join(t(0, 0, 0, 1.2f, side * -1, -4, -0.4f, 1.5f, side * -3, -8, 0, 0.2f), t(0, 0, 0, 1.2f, side * 2, -4, 0.6f, 1.4f, side * 4, -7, 0.4f, 0.2f), t(0, 0, 0, 1.2f, 0.4f, -5, 0.4f, 1.4f, side, -10, 0.2f, 0.2f))).ball("braidTie" + q, "braid" + q, side * 18, -36, 0, 1.7f, 1.1f, 1.7f, 0xd8a8f0).fur(0); }
        s.m(S.HAIR).tube("hairBack", "head", 0, 14, 8, hair, 0, 0, -1, 4, 0, 2.6f, 4, 5.6f, 0, -4, 8.6f, 6.6f, 0, -16, 9, 6.4f, 0, -28, 7.4f, 5, 1, -38, 8, 3.8f, 5, -45, 11, 2.6f, 11, -47, 13, 1.4f, 15, -47, 13, 0.2f).tube("hairBackB", "hairBack", 0, 0, 0, dk, join(t(2.4f, 1, 3, 3.6f, 4.4f, -6, 8, 4, 4, -18, 8, 3.8f, 3, -30, 7, 2.6f, 5, -40, 9, 1.4f), t(-2.4f, 1, 3, 3.6f, -4.4f, -6, 8, 4, -4, -18, 8, 3.8f, -3, -30, 7, 2.6f, -1, -39, 8, 1.4f))).cord("hairShine", "hairBack", 0x8a3fe0, 0.7f, -160, -2, 170, -14, -170, -26, 175, -36, N, N, 140, -4, 120, -16, 140, -28, N, N, -130, -6, -110, -18, -140, -30).det();
        return s.m(S.FELT);
    }

    /** Harley Sawyer's drone: a monitor eye in a rag hood over a skeletal machine. */
    static S harley(S s) {
        int cloth = 0x8286a0, iron = 0x33343c, lt = 0x5a5c68;
        s.m(S.METAL).tube("leg#", null, 4.6f, 38, 0, iron, 0, 0, 0, 2.4f, 0, -8, 0, 2.2f, 0, -18, 0, 1.7f).tube("rod#", "leg#", 1.4f, 0, 1.6f, lt, 0, -2, 0, 0.7f, 0, -16, 0, 0.7f).det().ball("knee#", "leg#", 0, -18, 0, 2.2f, 2.2f, 2.4f, lt).tube("shin#", "leg#", 0, -18, 0, iron, 0, 0, 0, 1.7f, 0, -8, 0.4f, 1.4f, 0, -15.4f, 0, 1.7f).ball("foot#", "shin#", 0, -16.6f, 0, 2.4f, 1.8f, 2.8f, lt)
         .tube("toe#", "foot#", 0, -0.8f, -1.6f, iron, join(t(-1.6f, 0, 0, 0.7f, -3, 0.4f, -3, 0.6f, -3.6f, -0.8f, -6, 0.4f), t(-0.4f, 0, 0, 0.7f, -0.8f, 0.6f, -4, 0.6f, -1, -0.8f, -7.4f, 0.4f), t(0.8f, 0, 0, 0.7f, 1.2f, 0.6f, -4, 0.6f, 1.4f, -0.8f, -7.4f, 0.4f), t(1.8f, 0, 0, 0.7f, 3.2f, 0.4f, -3, 0.6f, 4, -0.8f, -5.6f, 0.4f)));
        s.box("body", null, 0, 38, 0, 11, 7, 7, 0, 1, 0, iron).tube("spine", "body", 0, 4, 1, lt, 0, 0, 0, 2.2f, 0, 8, 0, 1.8f, 0, 16, 0, 2).box("ribs", "body", 0, 22, 0, 14, 13, 8, 0, 0, 0, iron).box("vent", "ribs", 0, 0, -4.2f, 7, 7, 1, 0, 0, 0, 0x1a1b20).tube("cable", "ribs", 0, -4, -3, 0x24252c, join(t(-3, 0, 0, 0.7f, -4, -8, -1, 0.7f, -2, -14, 0, 0.7f), t(3, 0, 0, 0.7f, 4, -8, -1, 0.7f, 2, -14, 0, 0.7f), t(0, 0, 0, 0.6f, 0.6f, -8, -1.6f, 0.6f, 0, -14, 0, 0.6f)));
        s.tube("arm#", "body", 11.4f, 26, -2.4f, iron, 0, 0, 0, 2, 1.4f, -8, 0, 1.6f, 2, -16, 0, 1.4f).ball("shoulder#", "arm#", 0, 0, 0, 2.8f, 2.8f, 2.8f, lt).ball("elbow#", "arm#", 2, -16, 0, 1.9f, 1.9f, 1.9f, lt).tube("fore#", "arm#", 2, -16, 0, iron, 0, 0, 0, 1.4f, 0.6f, -8, -1, 1.5f, 0.6f, -15, -2, 1.2f).ball("hand#", "fore#", 0.6f, -16, -2.2f, 1.6f, 2.2f, 1.1f, lt)
         .tube("finger#", "hand#", 0, -1.6f, 0, iron, join(t(-1.2f, 0, 0, 0.5f, -1.8f, -3.4f, -0.8f, 0.45f, -1.8f, -6, -1.6f, 0.3f), t(-0.3f, 0, 0, 0.5f, -0.4f, -4, -0.8f, 0.45f, -0.4f, -7, -1.6f, 0.3f), t(0.6f, 0, 0, 0.5f, 0.9f, -4, -0.8f, 0.45f, 0.9f, -6.6f, -1.6f, 0.3f), t(1.4f, 1, 0, 0.5f, 2.6f, -1, -1.2f, 0.45f, 2.8f, -3.4f, -2, 0.3f)));
        // cloak: open at the front, frayed hem
        s.m(S.FELT); float[] g = new float[0]; for (int i = 0; i < 17; i++) { double a = Math.toRadians(30 + i * (300 / 16.0)); float x = (float) Math.sin(a), z = (float) -Math.cos(a), L = 30 + i * 11 % 8; float[] q = {x * 5, 30, z * 4, 2.6f, x * 9.4f, 24, z * 6, 2.5f, x * 9.4f, 6, z * 7, 2.4f, x * 9.8f, -L * 0.3f, z * 8, 2.1f, x * 10.2f, -L * 0.62f, z * 9, 0.3f}; g = g.length == 0 ? q : join(g, q); }
        s.tube("cape", "body", 0, 0, 0, cloth, g).tube("capeCollar", "body", 0, 29.6f, 0, Canon.shade(cloth, 0.9f), join(ring(0.6f, 6.6f, 5.2f, 2.4f), ring(-1.6f, 9.4f, 6.4f, 2.6f), ring(-4.4f, 11.6f, 7, 2.1f), t(11, -4, -3, 2, 12.6f, -8, -3.4f, 1.5f, 12, -11, -3, 0.2f), t(-11, -4, -3, 2, -12.6f, -7, -3.4f, 1.5f, -12.4f, -10, -3, 0.2f), t(0, -3, -6.6f, 2.2f, -0.6f, -7, -7, 1.6f, 0.4f, -11, -6.8f, 0.2f), t(-5, -2, -6.4f, 2, -5.6f, -8, -7, 1.5f, -4.6f, -13, -6.6f, 0.2f), t(4, -2, -6.4f, 2, 5, -7, -7, 1.6f, 6, -11, -6.6f, 0.2f)));
        s.m(S.METAL).tube("neck", "body", 0, 28, 0, iron, 0, 0, 0, 2.4f, 0, 5, -1, 2.2f).box("head", "body", 0, 33, -1, 14, 12, 11, 0, 7, 0, iron).box("bezel", "head", 0, 7, -5.4f, 13, 10.6f, 1.2f, 0, 0, 0, 0x1c1d24);
        s.box("screen", "head", 0, 7, -6, 11, 8.6f, 0.6f, 0, 0, 0, 0x14120a).prism("eyeball", "head", 0, 7.4f, -6.35f, 0.5f, 0xffd82a, -4.4f, 0, -2.6f, 2.6f, 2.6f, 2.6f, 4.4f, 0, 2.4f, -2.2f, -2.4f, -2.2f).glow().ball("pupil", "eyeball", 0, 0.4f, -0.3f, 1.7f, 1.75f, 0.3f, 0x140e02).tube("led", "eyeball", 0, -2.3f, -0.1f, 0xffd82a, join(t(-1.8f, 0, 0, 0.42f, -1.8f, -0.7f, 0, 0.42f), t(-0.6f, 0, 0, 0.42f, -0.6f, -0.9f, 0, 0.42f), t(0.6f, 0, 0, 0.42f, 0.6f, -0.9f, 0, 0.42f), t(1.8f, 0, 0, 0.42f, 1.8f, -0.7f, 0, 0.42f))).glow()
         .tube("ray", "screen", 0, 0, -0.35f, 0xffc81e, join(t(-3, 1.8f, 0, 0.26f, -4, 1.9f, 0, 0.22f, -4.2f, 2.8f, 0, 0.2f, -5.2f, 2.7f, 0, 0.1f), t(3, 1.8f, 0, 0.26f, 3.9f, 1.8f, 0, 0.22f, 4.2f, 2.9f, 0, 0.2f, 5.2f, 3, 0, 0.1f), t(-3, -1.2f, 0, 0.26f, -3.8f, -1.8f, 0, 0.22f, -3.6f, -2.8f, 0, 0.2f, -4.8f, -3.6f, 0, 0.1f), t(3, -1.2f, 0, 0.26f, 3.6f, -1.8f, 0, 0.22f, 3.8f, -2.8f, 0, 0.2f, 4.8f, -3.4f, 0, 0.1f), t(-1.4f, -2.6f, 0, 0.26f, -1.8f, -3.3f, 0, 0.2f, -1.2f, -4, 0, 0.1f), t(1.4f, -2.6f, 0, 0.26f, 2f, -3.3f, 0, 0.2f, 1.6f, -4, 0, 0.1f))).glow();
        for (var p : s.d.parts) if (p.name.matches("eyeball|pupil|led|ray")) p.when = 1;
        s.box("alarm", "screen", 0, 0, -0.2f, 11, 8.6f, 0.3f, 0, 0, 0, 0x5a0808).when(2).glow().tube("alarmRing", "screen", 0, 0.2f, -0.5f, 0xff2a1c, join(rimXY(1.5f, 0.42f), rimXY(2.7f, 0.34f), rimXY(3.8f, 0.24f))).when(2).glow().ball("alarmDot", "screen", 0, 0.2f, -0.5f, 0.75f, 0.75f, 0.3f, 0xffd0b0).when(2).glow();
        s.m(S.FELT).box("hoodTop", "head", 0, 13.4f, 0.4f, 16.4f, 3, 13, 0, 0, 0, cloth).box("hoodBack", "head", 0, 6, 5.8f, 16.4f, 16, 2.6f, 0, 0, 0, cloth).box("hoodSide#", "head", 7.6f, 6.4f, 0.6f, 2, 15.4f, 12, 0, 0, 0, Canon.shade(cloth, 0.94f)).rot(0, 0, 0.06f).box("hoodFlap", "head", 1.4f, 12.6f, -6.7f, 15, 4.4f, 1.4f, 0, 0, 0, Canon.shade(cloth, 1.06f)).rot(0.05f, 0, 0.24f);
        return s;
    }

    /** Four stubby feet shared by Candy Cat and Cat-Bee. */
    static S paws(S s, float x, float zf, float zb, float h, float r, int col, int toe) {
        for (int i = 0; i < 2; i++) { String u = i == 0 ? "legF#" : "legB#", l = i == 0 ? "shinF#" : "shinB#", f = i == 0 ? "footF#" : "footB#"; float z = i == 0 ? zf : zb;
            s.tube(u, null, x, h, z, col, 0, 2, 0, r, 0, -h * 0.25f, 0, r, 0, -h * 0.5f, 0, r * 0.95f).walk(0.6f, i == 0 ? 0 : Canon.PI).tube(l, u, 0, -h * 0.5f, 0, col, 0, 0.6f, 0, r * 0.95f, 0, -h * 0.25f + 0.4f, 0, r).ball(f, l, 0, -h * 0.5f + r * 0.75f, -r * 0.3f, r * 1.12f, r * 0.75f, r * 1.3f, toe); }
        return s;
    }
    static S candy(S s) {
        int b = 0x9cc0dc, l = 0xc4c8e4, sp = 0x6a94c4; paws(s.m(S.PLASTIC), 7.6f, -8, 12, 14, 4.8f, b, l);
        s.ball("body", null, 0, 17, 3, 12, 11, 16, b).spot("sp1#", "body", sp, 70, 30, 14, 12).spot("sp2#", "body", sp, 110, 10, 12, 16).spot("sp3#", "body", l, 90, -8, 16, 10).cord("seam", "body", 0x7a9ab8, 0.2f, 90, -60, 90, 0, 90, 60, 90, 88).det();
        s.ball("head", "body", 0, 5, -13, 13.6f, 12, 11.6f, 0, 3, -5, l).tube("ear#", "head", 8, 12, -3, b, 0, -2, 0, 5, 1.4f, 3, 0, 3.6f, 2.6f, 8, 0, 0.6f).sq(1, 0.6f).tube("earIn#", "ear#", 0, 0, -2.2f, 0xe0a8c4, 0.4f, -1, 0, 2.8f, 1.4f, 2.6f, 0.4f, 2, 2.2f, 6, 0.8f, 0.2f).sq(1, 0.5f)
         .ball("eye#", "head", 0, 0, 0, 1.9f, 1.9f, 1, 0x3f86c8).on(38, 10, -0.1f).ball("glint#", "eye#", 0.5f, 0.6f, -0.8f, 0.4f, 0.4f, 0.2f, 0xffffff).spot("cheek#", "head", 0x86b0d8, 58, -6, 7, 6).spot("mark#", "head", sp, 70, 34, 12, 9)
         .ball("snout#", "head", 2.3f, 2.4f, -15.8f, 3.2f, 2.6f, 2.4f, 0xe8e8f2).prism("nose", "head", 0, 4.6f, -18.2f, 1.2f, 0x3f78b8, -1.7f, 0.9f, 1.7f, 0.9f, 0, -1.3f)
         .m(S.FELT).skin("maw", "head", 0x1a0a12, -22, -14, -20, -12, -11, -44, 0, -10, -50, 12, -11, -44, 22, -14, -20).bowl(5).m(S.PLASTIC).tube("tongue", "head", 0, -1.6f, -14.6f, 0xe86a92, 0, 0, 0, 1.8f, 0, -1.6f, -3, 2.2f, 0, -5.4f, -4, 2.4f, 0, -8, -3.6f, 1.6f).sq(1.2f, 0.7f)
         .tube("tail", "body", 0, 7, 14, b, 0, 0, 0, 3, 0, 5, 2.4f, 4.2f, 0, 11, 3, 4.8f, 0, 17, 2, 3.8f).skin("tailBand", "tail", l, -180, 15, 11, -90, 15, 11, 0, 15, 11, 90, 15, 11, 180, 15, 11);
        return s.m(S.FELT);
    }
    static S catbee(S s) {
        int y = 0xe8a83c, br = 0x6a3a30, w = 0xece4dc, teal = 0x2f8a7c; paws(s.m(S.FELT), 5.6f, -5, 8, 16, 3.9f, y, y);
        for (String q : new String[]{"legF#", "shinF#", "legB#", "shinB#"}) s.skin("ring" + q, q, br, -180, -0.9f, -3.3f, -90, -0.9f, -3.3f, 0, -0.9f, -3.3f, 90, -0.9f, -3.3f, 180, -0.9f, -3.3f);
        s.ball("body", null, 0, 19, 2, 8, 8.4f, 11, y); for (int i = 0; i < 3; i++) { float z = -1.5f + i * 3.8f, q0 = 8.4f * (float) Math.sqrt(1 - (z - 0.9f) * (z - 0.9f) / 121) + 0.16f, q1 = 8.4f * (float) Math.sqrt(1 - (z + 0.9f) * (z + 0.9f) / 121) + 0.16f; s.tube("band" + i, "body", 0, 0, z, br, 0, 0, -0.9f, q0, 0, 0, 0.9f, q1).flat().sq(0.955f, 1); }
        s.tube("tuft", "body", 0, 4, -9, w, 0, 1.4f, 0, 2.4f, 0, -2, -1, 2, 0, -5, -0.6f, 0.2f, N, N, N, N, -2, 1, 0, 1.8f, -2.6f, -2.6f, -0.4f, 0.2f, N, N, N, N, 2, 1, 0, 1.8f, 2.6f, -2.6f, -0.4f, 0.2f);
        s.ball("head", "body", 0, 7, -7, 11, 10, 9.6f, 0, 7, -2, y).tube("ear#", "head", 7, 14.4f, -1, y, 0, -2, 0, 4, 1.6f, 2.6f, 0, 2.8f, 3, 6.6f, 0, 0.5f).sq(1, 0.6f).tube("earIn#", "ear#", 0, 0, -1.8f, w, 0.4f, -1, 0, 2.2f, 1.6f, 2.2f, 0.4f, 1.6f, 2.6f, 5, 0.6f, 0.2f).sq(1, 0.5f)
         .spot("patch#", "head", br, 82, 10, 12, 14).spot("patchT", "head", br, 0, 66, 16, 9).cord("brow#", "head", br, 0.36f, 12, 30, 24, 37, 38, 31)
         .m(S.PLASTIC).ball("eyeW#", "head", 0, 0, 0, 2.7f, 2.4f, 1.2f, 0xe4dcd0).on(27, 9, -0.1f).ball("iris#", "eyeW#", 0, -0.2f, -0.7f, 1.4f, 1.4f, 0.7f, 0x4a3a34).ball("glint#", "iris#", 0.4f, 0.5f, -0.6f, 0.3f, 0.3f, 0.2f, 0xffffff).m(S.FELT).ball("lid#", "head", 0, 0, 0, 2.9f, 1.9f, 1.45f, 0, 1.4f, 0, Canon.shade(y, 0.92f)).on(27, 9, 0).tilt(-0.2f).cord("lash#", "head", 0x2a1a18, 0.24f, 38, 12, 46, 15, N, N, 39, 8, 47, 9)
         .ball("snout", "head", 0, 0, 0, 4, 3.2f, 2.6f, w).on(0, -12, 0.4f).prism("nose", "snout", 0, 1.8f, -2.4f, 1f, 0x7a4038, -1.2f, 0.7f, 1.2f, 0.7f, 0, -0.9f).ball("mouthO", "snout", 0, -0.9f, -2.2f, 1.2f, 1, 0.6f, 0x1c0c0c)
         .tube("anten#", "head", 4, 16.4f, -2, br, 0, 0, 0, 0.7f, 0.8f, 4, -0.4f, 0.6f, 2.6f, 7, -1, 0.6f).ball("antenBall#", "anten#", 3.4f, 8.4f, -1.2f, 2.3f, 2.3f, 2.3f, br).ball("wing#", "body", 5, 8, 2, 5.4f, 0.8f, 3.6f, 5, 0, 0, teal).rot(0, -0.5f, 0.6f)
         .tube("tail", "body", 0, 2, 11, y, 0, 0, 0, 2.2f, 0, 3, 4, 2.6f, 0, 8, 7, 2.6f, 0, 13, 9, 1.8f).skin("tailRingA", "tail", br, -180, 5.6f, 3.4f, -90, 5.6f, 3.4f, 0, 5.6f, 3.4f, 90, 5.6f, 3.4f, 180, 5.6f, 3.4f).skin("tailRingB", "tail", br, -180, 10.4f, 8.2f, -90, 10.4f, 8.2f, 0, 10.4f, 8.2f, 90, 10.4f, 8.2f, 180, 10.4f, 8.2f).ball("tailTip", "tail", 0, 14, 9.4f, 2, 2.2f, 2, br);
        return s;
    }
    /** Ring around the z axis. */
    static float[] bandRing(float rx, float ry, float r) { float[] g = new float[17 * 4]; for (int i = 0; i <= 16; i++) { double a = Math.PI * 2 * i / 16; g[i * 4] = (float) Math.sin(a) * rx; g[i * 4 + 1] = (float) Math.cos(a) * ry; g[i * 4 + 3] = r; } return g; }

    static S bron(S s) {
        int c = 0xe85a48, tan = 0xeebc74, teal = 0x3f9a94; s.m(S.PLASTIC);
        for (int i = 0; i < 2; i++) { String u = i == 0 ? "leg#" : "legB#", l = i == 0 ? "shin#" : "shinB#", f = i == 0 ? "foot#" : "footB#";
            s.tube(u, null, 10, 24, i == 0 ? -10 : 15, c, -2, 3, 0, 6.6f, 1, -4, 0, 6.6f, 2, -11, 0, 5.4f).tube(l, u, 2, -11, 0, c, 0, 1, 0, 5.4f, 0.4f, -5, 0, 5, 0.4f, -8, 0, 5.4f).ball(f, l, 0.4f, -9.4f, -1, 6, 3.8f, 6.6f, c).ball("nail" + (i == 0 ? "F" : "B") + "A#", f, -3.2f, -1.4f, -5.2f, 1.5f, 1.4f, 1.2f, teal).ball("nail" + (i == 0 ? "F" : "B") + "B#", f, 0.2f, -1.4f, -6.2f, 1.6f, 1.5f, 1.2f, teal).ball("nail" + (i == 0 ? "F" : "B") + "C#", f, 3.6f, -1.4f, -5, 1.5f, 1.4f, 1.2f, teal); }
        s.tube("body", null, 0, 27, 2, c, 0, 0, 18, 9, 0, 1, 10, 13, 0, 1, 0, 14, 0, 2, -10, 12, 0, 4, -16, 8.6f).ball("belly", "body", 0, -3.4f, -3, 10.6f, 11.4f, 16, tan);
        for (int i = 0; i < 6; i++) s.ball("dot" + i, "body", (i % 3 - 1) * 5.4f, 13.4f - Math.abs(i % 3 - 1) * 2, -5 + i * 3.6f, 1.6f, 0.9f, 1.6f, teal);
        s.tube("neck", "body", 0, 6, -14, c, 0, -3, 2, 8.6f, 0, 5, -3, 6.2f, 0, 14, -5, 5, 0, 24, -6, 4.8f).skin("throat", "neck", tan, -66, 25, -5, -34, 25, -7, 0, 25, -8, 34, 25, -7, 66, 25, -5)
         .m(S.FELT).tube("collar", "neck", 0, 7.6f, -3.6f, 0x4a3224, ring(0, 6.4f, 6.4f, 1.1f)).m(S.METAL).box("buckle", "neck", 2, 7.4f, -10, 3, 3, 0.8f, 0, 0, 0, 0xa89a78).m(S.PLASTIC);
        s.ball("head", "neck", 0, 24, -6, 9, 8.6f, 9, 0, 6, -1, c).ball("snout", "head", 0, 2.6f, -9, 6.6f, 5.2f, 7, c).ball("chin", "head", 0, 0.4f, -6, 6.4f, 4, 8, tan).ball("nostril#", "snout", 2, 2, -5.8f, 0.7f, 0.6f, 0.5f, 0x7a2a22)
         .ball("eyeW#", "head", 0, 0, 0, 2.4f, 2.3f, 1.2f, 0xf0e8dc).on(38, 22, 0).ball("iris#", "eyeW#", 0, -0.2f, -0.7f, 1.4f, 1.4f, 0.7f, 0x2a1c18).ball("glint#", "iris#", 0.4f, 0.5f, -0.6f, 0.3f, 0.3f, 0.2f, 0xffffff).ball("lid#", "head", 0, 0, 0, 2.6f, 1.8f, 1.4f, 0, 1.35f, 0, Canon.shade(c, 0.92f)).on(38, 22, 0).tilt(-0.12f).skin("jowl#", "head", tan, 46, -14, -26, 58, 6, -52, 76, 16, -70, 96, 14, -76, 118, 0, -72, 134, -24, -60).cord("brow#", "head", 0x5a1e1a, 0.36f, 26, 41, 38, 47, 52, 42).cord("smile", "snout", 0x7a2a22, 0.24f, -80, -4, -50, -14, 0, -20, 50, -14, 80, -4)
         .tube("tail", "body", 0, 0, 18, c, 0, 0, -2, 8.6f, 0, -3, 8, 5.4f, 0, -5, 18, 3.4f).tube("tailB", "tail", 0, -5, 18, c, 0, 0, 0, 3.4f, 1, 0, 10, 2.2f, 3, 3, 20, 1.2f, 5, 5, 27, 0.4f);
        return s.m(S.FELT);
    }

    private static String q0(int side) { return side < 0 ? "L" : "R"; }
    static S boogie(S s, boolean big) {
        int g = 0x2fa83c, dk = 0x1f6a4a, tr = 0x3a332e, m = 0x3c3a3a;
        s.m(S.METAL); for (int side = -1; side <= 1; side += 2) { String q = q0(side); // crawler tracks
            s.tube("leg" + q, null, side * 5, 22, 0, m, 0, 0, 0, 1.8f, side * 3, -4, 0, 1.8f, side * 5, -8, 0, 1.8f).tube("shin" + q, "leg" + q, side * 5.4f, -9, 0, tr, 0, -9.4f, -9, 3.6f, 0, -1, -4, 3.6f, 0, 1.6f, 1, 3.4f, 0, -4, 7, 3.4f, 0, -9.4f, 9, 3.6f, 0, -9.8f, 0, 3.2f, 0, -9.4f, -9, 3.6f).sq(1.15f, 1).ball("hub" + q, "shin" + q, side * 1.6f, -6, 0, 2.6f, 4.4f, 6, 0x24211f);
            float[][] loop = {{-10.6f, -12}, {-3, -7.4f}, {4.4f, -2}, {4.4f, 3}, {-3, 7.8f}, {-10.6f, 12}, {-12.6f, 0}}; // y,z
            for (int i = 0; i < 21; i++) { float[] p = loop[i / 3], e = loop[(i / 3 + 1) % 7]; float u = i % 3 / 3f; s.box("cleat" + i + q0(side), "shin" + q0(side), 0, p[0] + (e[0] - p[0]) * u, p[1] + (e[1] - p[1]) * u, 9.4f, 1.3f, 1.9f, 0, 0, 0, 0x241f1c).rot((float) -Math.atan2(e[0] - p[0], e[1] - p[1]), 0, 0).det(); } }
        s.m(S.PLASTIC).lathe("body", null, 0, 22, 0, g, -5, 3, -1, 6.4f, 5, 8.4f, 11, 7.6f, 14, 4).sq(1, 0.86f).box("panel", "body", 1.6f, 7, -7, 7, 4.4f, 1.4f, 0, 0, 0, dk).m(S.METAL).tube("neck", "body", 0, 13, 0, m, 0, 0, 0, 2.6f, 0, 4, 0, 2.6f).ball("bolt#", "body", 7.4f, 9, 0, 2, 2, 2, m);
        s.tube("arm#", "body", 8, 9.6f, 0, m, 0, 0, 0, 1.2f, 3.6f, 0.4f, 0, 1.1f).m(S.PLASTIC).tube("fore#", "arm#", 4, 0, 0, g, 0, 1.4f, 0, 2.6f, 1.6f, -3, -0.6f, 4.4f, 2.4f, -8, -1.4f, 4.6f, 2.8f, -11.4f, -2, 2.8f).cord("armPanel#", "fore#", dk, 1.1f, -60, -6, 0, -6, 60, -6)
         .m(S.METAL).ball("hand#", "fore#", 2.9f, -12.8f, -2.2f, 2.2f, 1.6f, 2.2f, m).tube("clamp#", "hand#", 0, -1, 0, m, join(t(-1, 0, 0, 1, -2.8f, -2, 0, 0.95f, -1.6f, -5, 0, 0.9f), t(1, 0, 0, 1, 2.8f, -2, 0, 0.95f, 1.6f, -5, 0, 0.9f), t(0, 0, 1, 1, 0, -2, 2.6f, 0.95f, 0, -5, 1.4f, 0.9f)));
        s.m(S.PLASTIC).box("head", "body", 0, 16, 0, 27, 22, 17, 0, 11, 0, g).box("bezel", "head", 0, 10.6f, -8.2f, 24, 18, 2, 0, 0, 0, dk).box("screen", "head", 0, 10.6f, -9, 21.4f, 15.4f, 1.4f, 0, 0, 0, 0x120f0c).box("strip", "head", 0, 22, 0, 8, 1.2f, 14, 0, 0, 0, dk).ball("speaker#", "head", 13.6f, 10, 0, 1.8f, 5, 5, dk)
         .tube("eye#", "head", 4.6f, 11, -9.9f, 0xffe06a, 0, -3.4f, 0, 0.95f, 0, 3.4f, 0, 0.95f).sq(1, 0.4f).glow();
        s.m(S.METAL).tube("anten", "head", big ? 9 : 3, 22, 0, m, 0, 0, 0, 0.45f, 0.4f, 6, 0.4f, 0.4f, 2.6f, 12, 0.6f, 0.35f).m(S.PLASTIC).box("antenTip", "anten", 2.8f, 12.6f, 0.6f, 1.8f, 1.8f, 1.8f, 0, 0, 0, 0x6ad84a);
        return s.m(S.FELT);
    }

    /** Glowby: a chunky star radio with a round LED face; it stands on its two lower points. */
    static S glowby(S s) {
        int y = 0xe8b42c, rim = 0xc4c0b4; s.m(S.PLASTIC);
        // fat five-pointed star with clipped tips; the two lower tips are separate so they can walk
        float[] st = new float[30], tip = {-3.4f, 5, 3.4f, 5, 5.6f, -1, 1.9f, -9, -1.9f, -9, -5.6f, -1};
        for (int i = 0; i < 5; i++) { double t = Math.PI * 0.4 * i; float R = i == 2 || i == 3 ? 12 : 18, w = i == 2 || i == 3 ? 0.4f : 0.09f; for (int k = 0; k < 3; k++) { double q = t + (k == 2 ? Math.PI * 0.2 : k * 2 * w - w); float r = k == 2 ? 11.4f : R; st[i * 6 + k * 2] = (float) Math.sin(q) * r; st[i * 6 + k * 2 + 1] = (float) Math.cos(q) * r; } }
        s.prism("body", null, 0, 21.4f, 0, 7, y, st).flat().prism("leg#", null, 6.4f, 12.4f, 0, 6.6f, y, tip).flat().rot(0, 0, 0.52f)
         .ball("bezel", "body", 0, 0, -3f, 10.4f, 10.4f, 2.4f, rim).ball("screen", "body", 0, 0, -4.4f, 9, 9, 1.9f, 0x141416);
        float[] g = new float[0]; for (int sd = -1; sd <= 1; sd += 2) for (int i = 0; i < 6; i++) for (int j = 0; j < 2; j++) { float[] q = {sd * 3.2f + (j - 0.5f) * 0.7f, 0.6f + i * 0.86f, 0, 0.26f, sd * 3.2f + (j - 0.5f) * 0.7f, 0.6f + i * 0.86f, -0.12f, 0.26f}; g = g.length == 0 ? q : join(g, q); }
        s.tube("eye", "body", 0, 0, -6.2f, 0xffffff, g).glow(); g = new float[0]; for (int i = 0; i < 9; i++) { float x = -3.2f + i * 0.8f, yy = -3.8f - 1.7f * (1 - x * x / 10.3f); float[] q = {x, yy, 0, 0.28f, x, yy, -0.12f, 0.28f}; g = g.length == 0 ? q : join(g, q); }
        return s.tube("mouthLed", "body", 0, 0, -6.1f, 0xffffff, g).glow().tube("anten", "body", -7, 9, 1, y, 0, 0, 0, 1.3f, 1, 7, 0, 1.2f).ball("antenTip", "anten", 1.2f, 8.4f, 0, 1.5f, 1.8f, 1.5f, WHT).ball("btnA", "body", -9.4f, 8, -3.2f, 1.2f, 1.2f, 0.8f, 0x2f9aa8).ball("btnB", "body", -11.8f, 5.6f, -2.9f, 1.4f, 1.4f, 0.8f, 0xd8342c)
            .ball("grilleA", "legR", 0, -3, -3, 2.4f, 2.4f, 0.6f, 0x8a6a1c).m(S.FELT);
    }

    /** Wrongside Outimals: ball head with a big zipper, stitched-cross button eyes, tiny rag body. */
    static S outi(S s, int c, int hand, float R, boolean octo) {
        s.m(S.FELT).tube("leg#", null, 3.4f, 13, 0, c, 0, 1, 0, 2.8f, 0.3f, -4, 0, 2.7f, 0.4f, -7, 0, 2.6f).tube("shin#", "leg#", 0.4f, -7, 0, c, 0, 0.4f, 0, 2.6f, 0, -3, 0, 2.8f).ball("foot#", "shin#", 0, -4, -0.8f, 3.4f, 2.4f, 4, c)
         .lathe("body", null, 0, 12, 0, c, -1, 4.6f, 3, 6.4f, 8, 5.4f, 13, 3.4f, 15, 2.6f).tube("arm#", "body", 4.4f, 11, 0, c, 0, 0, 0, 1.9f, 1.8f, -2.6f, 0, 1.9f, 3, -5, 0, 1.8f).tube("fore#", "arm#", 3, -5, 0, c, 0, 0, 0, 1.8f, 0.6f, -2.4f, -0.4f, 1.8f, 0.8f, -4.4f, -0.8f, 1.9f).ball("hand#", "fore#", 0.8f, -5.4f, -1, 2.3f, 2.3f, 1.8f, hand).ball("thumb#", "hand#", -1.8f, 0.4f, -0.8f, 0.9f, 1.4f, 0.9f, hand)
         .ball("head", "body", 0, 13.6f, 0, R, R * 0.97f, R * 0.95f, 0, R * 0.9f, 0, c);
        return s;
    }
    static S button(S s, float a, float b, float r) { // dark button, pale rim, cross-stitch
        s.m(S.PLASTIC).ball("eye#", "head", 0, 0, 0, r, r, r * 0.3f, 0x2a1f1a).on(a, b, 0).tube("eyeW#", "eye#", 0, 0, -r * 0.12f, 0xe6ddcc, ringZ(r, r * 0.13f)).m(S.FELT).tube("stitch#", "eye#", 0, 0, -r * 0.36f, 0xece4d4, join(t(-r * 0.5f, -r * 0.5f, 0, r * 0.17f, 0, 0, -r * 0.1f, r * 0.17f, r * 0.5f, r * 0.5f, 0, r * 0.17f), t(-r * 0.5f, r * 0.5f, 0, r * 0.17f, 0, 0, -r * 0.1f, r * 0.17f, r * 0.5f, -r * 0.5f, 0, r * 0.17f)));
        return s;
    }
    static float[] ringZ(float R, float r) { float[] g = new float[15 * 4]; for (int i = 0; i <= 14; i++) { double a = Math.PI * 2 * i / 14; g[i * 4] = (float) Math.sin(a) * R; g[i * 4 + 1] = (float) Math.cos(a) * R; g[i * 4 + 3] = r; } return g; }
    /** Zipper round the head at latitude b (dir 0) or front to back over the crown (dir 1), with its pull tab. */
    static S zipper(S s, float b, boolean crown) {
        float[] ab = new float[crown ? 10 : 34]; if (crown) { float[] q = {0, 52, 0, 62, 0, 72, 0, 82, 0, 89}; System.arraycopy(q, 0, ab, 0, 10); } else for (int i = 0; i < 17; i++) { ab[i * 2] = -180 + i * 22.5f; ab[i * 2 + 1] = b; }
        s.m(S.METAL).cord("zip", "head", 0xb4aea2, crown ? 0.55f : 0.75f, ab).cord("zipLine", "head", 0x5a544c, crown ? 0.7f : 0.3f, ab); float[] t = new float[0];
        for (int i = 0; crown && i < 9; i++) { float y = 53 + i * 4; float[] q = {-3 / (float) Math.cos(Math.toRadians(Math.min(y, 84))), y, 3 / (float) Math.cos(Math.toRadians(Math.min(y, 84))), y}; t = t.length == 0 ? q : cat(t, new float[]{N, N}, q); }
        if (crown) s.cordUp("zipTeeth", "head", 0xd8d2c4, 0.26f, 0.5f, t).det(); else { for (int i = 0; i < 44; i++) { float a = -180 + i * 8.2f; float[] q = {a, b - 2.6f, a, b + 2.6f}; t = t.length == 0 ? q : cat(t, new float[]{N, N}, q); } s.cordUp("zipTeeth", "head", 0xd8d2c4, 0.24f, 0.62f, t).det(); }
        return s.box("zipTab", "head", 0, 0, 0, 2.2f, 4.2f, 0.7f, 0, -2.4f, 0, 0xa8a296).on(crown ? 0 : 86, crown ? 50 : b, 0.6f).m(S.FELT);
    }
    static S blanky(S s) { return zipper(button(outi(s, 0xd8ccba, 0xd8ccba, 13, false), 27, 16, 3.6f), -8, false); }
    static S bubby(S s) {
        int c = 0xc82c42; s.m(S.FELT);
        for (int i = 0; i < 6; i++) { double a = Math.PI * 2 * (i + 0.5) / 6; boolean R = Math.sin(a) > 0; String n = (i == 0 || i == 5 ? "leg" : i == 1 || i == 4 ? "legB" : "legC") + (R ? "R" : "L"); float x = (float) Math.sin(a), z = (float) -Math.cos(a);
            s.tube(n, null, x * 7, 7, z * 7, c, 0, 0, 0, 3.4f, x * 5, -0.6f, z * 5, 3.6f, x * 11, -3.2f, z * 11, 3.6f).walk(0.35f, i % 2 * Canon.PI).tube("ring" + i, n, 0, 0, 0, i % 2 == 0 ? 0x3fc0a0 : 0xf0c83a, x * 6.6f, -1.3f, z * 6.6f, 3.75f, x * 7.8f, -1.8f, z * 7.8f, 3.8f).flat(); }
        s.ball("body", null, 0, 7, 0, 7, 4, 7, c).ball("head", "body", 0, 1, 0, 14, 13, 13.4f, 0, 11, 0, c).spot("dotA", "head", 0x3fc0a0, -26, 58, 12, 7).spot("dotB", "head", 0xf0c83a, 14, 64, 16, 6).spot("dotC", "head", 0x3fc0a0, 40, 40, 5, 8).spot("dotD", "head", 0xf0c83a, 120, 48, 12, 8).spot("dotE", "head", 0x3fc0a0, -120, 46, 12, 8);
        return zipper(button(s, 12, 21, 1.5f), 5, false);
    }
    static S doodle(S s) {
        s = outi(s, 0x86c0e4, 0xf09cc4, 13, false).skin("cap", "head", 0x3fa8a8, -180, 89, 52, -90, 89, 54, -40, 89, 44, 0, 89, 40, 40, 89, 44, 90, 89, 54, 180, 89, 52).ball("ear#", "head", 14.6f, 13, 1, 5.4f, 6.8f, 1.6f, 0xe89ac0).ball("noseBig", "head", 0, 9, -14, 3.6f, 5, 4, 0xee9ac0).cord("smile", "head", 0xe0609a, 0.8f, -4, -30, 10, -33, 24, -30, 34, -22, 36, -17).ball("bowT", "body", 0, 12.4f, -3, 1.4f, 1, 0.8f, 0xd84a3a);
        return zipper(button(s, 32, 20, 3), 0, true);
    }
    static S goober(S s) {
        int c = 0xa878d8, b = 0xcc9cf0; outi(s, c, c, 13, false).tube("ear#", "head", 8, 21, 0, c, 0, -2, 0, 6.4f, 1.6f, 4, 0, 5.4f, 3, 10, 0, 2.6f).sq(1, 0.55f).lathe("band", "head", 0, 18.6f, 0, b, -2.8f, 12.4f, -2.2f, 13.1f, 0, 12.8f, 2.4f, 11.6f, 3, 10.6f).flat()
         .tube("bandTie", "head", 11.6f, 18.6f, 4, b, join(t(0, 0, 0, 1.6f, 4, 2.4f, 1, 2.4f, 7, 4.6f, 1.4f, 1), t(0, 0, 0, 1.6f, 4, -1.4f, 1, 2.2f, 7.4f, -2.6f, 1.4f, 0.9f))).cord("lipU", "head", 0xe0609a, 1f, -26, -34, -12, -27, 0, -25.6f, 12, -27, 26, -34).cord("lipD", "head", 0xd04a86, 1f, -26, -35, -12, -35.6f, 0, -35.6f, 12, -35.6f, 26, -35).ball("ruff", "body", 0, 13.6f, -2.6f, 2.6f, 1.2f, 1.2f, Canon.shade(c, 0.7f));
        return zipper(button(s, 28, 4, 3.4f), 0, true);
    }
    static S loopsy(S s) {
        int c = 0xf090cc, h = 0xf058bc; outi(s, c, h, 13, false).tube("ear#", "head", 7, 22, 0, c, 0, -2, 0, 2.4f, 2, 4, 0, 2.6f, 6, 7, 0, 2.8f).tube("earTip#", "ear#", 6, 7, 0, h, 0, 0, 0, 2.85f, 5, 0.4f, 0, 3.2f, 9, -3, 0, 2.6f).m(S.PLASTIC).tube("ringMouth", "head", 0, 0, 0, h, ringZ(2, 1)).on(0, -14, 0.4f).ball("mouthO", "ringMouth", 0, 0, 0.2f, 1.8f, 1.8f, 0.4f, 0x2a1016).m(S.FELT).tube("scarf", "body", 0, 13.6f, 0, 0x4f5ac0, ring(0, 3.6f, 3.4f, 1.3f)).tube("scarfTail", "body", 1.6f, 13, -4, 0x4f5ac0, 0, 0, 0, 1.2f, 1.6f, -2.6f, -0.6f, 1.5f, 2, -5.4f, -0.4f, 0.8f);
        s.get("legL").color = s.get("legR").color = c; s.get("footL").color = s.get("footR").color = h; return zipper(button(s, 32, 8, 3.7f), 0, true);
    }

    static {
        c("pianosaurus", 100, s -> piano(s)); c("lily_lovebraids", 68, s -> lily(s)); c("harley_sawyer", 86, s -> harley(s)); c("candy_cat", 34, s -> candy(s)); c("cat_bee", 46, s -> catbee(s));
        c("bron", 74, s -> bron(s)); c("giant_bron", 74, s -> bron(s)); c("boogie_bot", 64, s -> boogie(s, false)); c("giant_boogie_bot", 64, s -> boogie(s, true)); c("glowby", 46, s -> glowby(s));
        c("blanky_blankz", 50, s -> blanky(s)); c("bubby_chumz", 32, s -> bubby(s)); c("doodle_bones", 52, s -> doodle(s)); c("goober_gutz", 56, s -> goober(s)); c("loopsy_noodle", 56, s -> loopsy(s));
    }
    static void init() {}
    private SculptToys() {}
}
