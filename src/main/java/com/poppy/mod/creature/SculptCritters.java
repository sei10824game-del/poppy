package com.poppy.mod.creature;

/** Smiling Critters (clean and ruined) and Nightmare Critters: shared plush body with a grin as wide as the head, then each species' own features. */
final class SculptCritters {
    static final float N = Float.NaN;
    static final int BLK = Sculpt.BLK, WHT = Sculpt.WHT, GOLD = 0xe3b73a, FLESH = 0x6b2b2c;

    static void c(String id, float total, int fur, int paw, int rim, int belly, java.util.function.Consumer<S> own) { Sculpt.MAP.put(id, d -> own.accept(base(new S(d, total), fur, paw, rim, belly))); }

    /** Pear body on stubby legs, round feet with a sole seam, zipper, big bowl head with an open grin (speaker grille inside). */
    static S base(S s, int fur, int paw, int rim, int belly) {
        s.m(S.FELT).tube("leg#", null, 6f, 21, 0, fur, 0, 2, 0, 4.4f, 0.5f, -4, 0, 4.9f, 0.8f, -9.5f, 0, 5.2f)
         .tube("shin#", "leg#", 0.8f, -9.5f, 0, fur, 0, 1, 0, 5.1f, 0.2f, -4, -0.2f, 5.5f, 0.3f, -6.5f, -0.4f, 5.6f)
         .ball("foot#", "shin#", 0.3f, -7, -1.2f, 6.2f, 4.6f, 7.4f, paw).cord("sole#", "foot#", Canon.shade(paw, 0.5f), 0.22f, -100, -8, -60, -4, -30, -2, 0, -2, 30, -2, 60, -4, 100, -8).det()
         .lathe("body", null, 0, 19, 0, fur, -1.5f, 7.5f, 2, 10.4f, 7, 11f, 13, 9.6f, 19, 7.2f, 23.6f, 5.2f, 25, 3).sq(1, 0.85f);
        if (belly != 0) s.skin("belly", "body", belly, -52, 9, 6, -40, 15, 1.5f, -22, 20, 0, 0, 22, -0.5f, 22, 20, 0, 40, 15, 1.5f, 52, 9, 6);
        s.skin("zipBase", "body", 0x1b1a1e, -4, 21, 0.5f, 0, 21.5f, 0, 4, 21, 0.5f).cord("zip", "body", 0x8c8c94, 0.32f, 0, 21, 0, 11, 0, 1).det();
        s.tube("arm#", "body", 7f, 20.5f, 0, fur, -1.5f, 0.8f, 0, 3.6f, 2.2f, -3, 0, 4f, 4.4f, -8, 0, 4.1f)
         .tube("fore#", "arm#", 4.4f, -8, 0, fur, 0, 0.6f, 0, 4.1f, 0.8f, -4, -0.6f, 4.2f, 1f, -6.5f, -1, 4.3f)
         .ball("hand#", "fore#", 1.1f, -8, -1.2f, 4.5f, 4.8f, 4.2f, paw).ball("thumb#", "hand#", -2.6f, 0.4f, -2.4f, 1.9f, 2.6f, 1.8f, paw).det();
        s.ball("head", "body", 0, 25, 0, 21, 17.6f, 15.5f, 0, 15, -1, fur).pear(0.07f);
        if (rim != fur) s.skin("muzzle", "head", rim, -88, 34, 8, -76, 37, -36, -62, 36, -58, -48, 26, -66, -30, 14, -76, 0, 11, -80, 30, 14, -76, 48, 26, -66, 62, 36, -58, 76, 37, -36, 88, 34, 8);
        bag(s, Canon.shade(rim, 1.06f), 1.35f, 10).m(S.PLASTIC).ball("grille", "head", 1.2f, 4.8f, -6.1f, 4.2f, 4.2f, 0.5f, 0x2a282c).rot(-0.32f, 0, 0).det().m(S.FELT);
        s.cord("seam", "head", Canon.shade(fur, 0.62f), 0.16f, 0, 8, 0, 30, 0, 55, 0, 85).det();
        return s;
    }
    /** The Smiling Critters' mouth: the whole front is an open bag whose corners rise in round lobes beside the eyes. */
    static S bag(S s, int rim, float r, float depth) {
        return s.skin("grin", "head", 0x141214, -73, 22, 12, -69, 29, -4, -62, 30, -20, -52, 22, -35, -41, 10, -46, -28, 1, -54, -14, -4, -60, 0, -6, -62, 14, -4, -60, 28, 1, -54, 41, 10, -46, 52, 22, -35, 62, 30, -20, 69, 29, -4, 73, 22, 12).bowl(depth)
            .cord("lip", "head", rim, r, 0, -63, 15, -61, 29, -55, 42, -47, 53, -36, 63, -21, 70, -5, 74, 11, 74, 22, 70, 30, 62, 31.5f, 52, 23.5f, 41, 11.5f, 28, 2.5f, 14, -2.5f, 0, -4.5f, -14, -2.5f, -28, 2.5f, -41, 11.5f, -52, 23.5f, -62, 31.5f, -70, 30, -74, 22, -74, 11, -70, -5, -63, -21, -53, -36, -42, -47, -29, -55, -15, -61, 0, -63);
    }
    /** Bulging black button eyes. */
    static S eyes(S s) { return s.m(S.PLASTIC).ball("eye#", "head", 0, 0, 0, 4.5f, 4.7f, 3.1f, BLK).on(19, 31, 0.3f).ball("glint#", "eye#", 1.2f, 1.7f, -2.3f, 0.7f, 0.7f, 0.4f, 0xe8e8f0).m(S.FELT); }
    /** The same eyes under heavy slanted lids. */
    static S glare(S s, int lid) { return eyes(s).ball("lid#", "head", 0, 0, 0, 5.3f, 4.6f, 4.4f, 0, 3f, 0.4f, lid).on(19, 31, 0.3f).tilt(0.42f); }
    static S nose(S s, int col, float r) { return s.m(S.PLASTIC).ball("nose", "head", 0, 0, 0, r * 1.35f, r, r * 0.8f, col).on(0, 1, 0.5f).m(S.FELT); }
    static S pendant(S s) { return s.m(S.PLASTIC); }
    static float[] pts(float k, float... g) { float[] r = g.clone(); for (int i = 0; i < r.length; i++) r[i] *= k; return r; }
    /** Torn opening with raw stuffing. */
    static S wound(S s, String n, String par, float a, float b, float ra, float rb) {
        float y = rb * 0.9f, x = ra; // ragged slash: dark hole, pale torn edge, strands of flesh across it
        return s.m(S.FELT).skin(n, par, 0x2a0d10, a - x, b + y * 0.2f, b - y * 0.1f, a - x * 0.6f, b + y * 0.9f, b - y * 0.5f, a - x * 0.2f, b + y * 0.5f, b - y, a + x * 0.25f, b + y, b - y * 0.6f, a + x * 0.6f, b + y * 0.4f, b - y * 0.8f, a + x, b + y * 0.1f, b - y * 0.2f)
            .cord(n + "e", par, 0x54241f, 0.3f, a - x, b, a - x * 0.6f, b + y * 0.95f, a - x * 0.2f, b + y * 0.55f, a + x * 0.25f, b + y, a + x * 0.6f, b + y * 0.45f, a + x, b, a + x * 0.6f, b - y * 0.8f, a + x * 0.25f, b - y * 0.6f, a - x * 0.2f, b - y, a - x * 0.6f, b - y * 0.5f, a - x, b).det()
            .cord(n + "f", par, 0x7a3040, 0.3f, a - x * 0.5f, b + y * 0.7f, a - x * 0.4f, b - y * 0.5f, N, N, a, b + y * 0.6f, a + x * 0.05f, b - y * 0.7f, N, N, a + x * 0.45f, b + y * 0.6f, a + x * 0.4f, b - y * 0.6f).det();
    }
    /** Ruined look: empty sockets, one button eye dangling by a thread, rips all over. */
    static S ruin(S s) {
        s.m(S.FELT).spot("socket#", "head", 0x050304, 20, 31, 10.4f, 10).bowl(5).cord("socketRim#", "head", 0x30181a, 0.34f, 9.6f, 31, 12.4f, 38.4f, 20, 41.4f, 27.6f, 38.4f, 30.4f, 31, 27.6f, 23.6f, 20, 20.6f, 12.4f, 23.6f, 9.6f, 31).m(S.PLASTIC);
        s.tube("hangThread", "head", 0, 0, 0, 0x2a2420, 0, 0, 0, 0.22f, 0.4f, -2.5f, -1.4f, 0.22f, 0.2f, -7, -1.6f, 0.22f).on(20, 27, 0.2f).rot(0, 0, 0)
         .ball("hangEye", "hangThread", 0.2f, -8.6f, -2f, 4.6f, 4.7f, 2.4f, 0x201d20).ball("glintHang", "hangEye", 1, 1.4f, -1.8f, 0.6f, 0.6f, 0.4f, 0xb8b8c0).m(S.FELT);
        wound(s, "ripHead", "head", -38, 50, 13, 9); // stuffing bursts out of the brow and the torn rim of the mouth
        s.grown("gutsA", "head", 0x9a6c68, 1.4f, 0, 1.15f, 0.7f, -46, 50, 1, -41, 54, 1.4f, -36, 49, 1.6f, -31, 52, 1.1f, -38, 45, 1.2f, 50, -39, 1.2f, 55, -33, 1.7f, 60, -26, 1.4f, 63, -19, 1.8f, 57, -27, 1, 46, -44, 1.3f).det().grown("gutsB", "head", 0x5a2a30, 1.3f, 0, 1.15f, 0.7f, -44, 46, 1.3f, -34, 54, 1.2f, -40, 49, 1.9f, 52, -35, 2, 58, -30, 1.1f, 62, -22, 1.2f, 66, -13, 1.4f).det(); wound(s, "ripBelly", "body", -22, 9, 27, 4.6f); wound(s, "ripSide", "body", 58, 15, 14, 2.5f);
        wound(s, "ripLeg", "shinR", 12, -2, 30, 2.4f); wound(s, "ripThigh", "legL", -20, -4, 32, 2); return wound(s, "ripArm", "foreL", -10, -2, 36, 2);
    }

    // ---- features
    static S earBub(S s, int fur) { return s.tube("ear#", "head", 14, 25, 1.5f, fur, 0, 0, 0, 3f, 4.5f, 5, 0, 5.5f, 9.5f, 6, 0, 6.6f, 13, 2, 0, 6.8f, 12.5f, -5, 0, 5.6f, 8.5f, -9.5f, 0, 3.4f).sq(1, 0.32f).ball("earIn#", "ear#", 10.2f, 0.4f, -1.4f, 7.2f, 9.4f, 1f, 0x2f7fc8).rot(0, 0, 0.25f); }
    static S bubba(S s) {
        eyes(earBub(s, 0x5cc4d8)).tube("trunk", "head", 0, 14.5f, -13.5f, 0x5cc4d8, 0, 10, 6, 2.6f, 0, 6, 3, 4.2f, 0, 1.4f, -1.2f, 4.5f, 0, -4, -3.8f, 3.7f, 0, -11, -4.8f, 3.2f, 0, -16.5f, -5.6f, 3.3f).sq(1.12f, 1).ball("trunkTip", "trunk", 0, -17.6f, -6.4f, 3.5f, 3f, 3.2f, 0x3a8fd0)
         .cord("trunkRing", "trunk", 0x4aaabf, 0.2f, -60, -3, 0, -3.6f, 60, -3, N, N, -60, -7, 0, -7.6f, 60, -7).det()
         .tube("tail", "body", 0, 4, 8.5f, 0x5cc4d8, 0, 0, 0, 1.2f, 0, 1, 5, 1f, 0, 5, 9, 0.9f).ball("tailTip", "tail", 0, 7, 10, 1.8f, 3.2f, 1.6f, 0x3a8fd0);
        return pendant(s).ball("pendant", "body", 0, 17, -9.6f, 3.5f, 3.6f, 1.3f, 0xf0c832).ball("pendantCap", "pendant", 0, -3.9f, 0, 1.6f, 1.7f, 1.1f, 0x2c6fc0).prism("pendantHeart", "pendant", 0, 0.3f, -1.1f, 0.6f, 0xfff0a0, S.heart(1.6f)).m(S.FELT);
    }
    static S picky(S s) {
        eyes(s).tube("ear#", "head", 11, 28, 0, 0xe77bb0, 0, -2, 0, 4.2f, 3, 4.5f, 0, 5.4f, 7, 9, -1, 4.2f, 10.5f, 10, -2.6f, 1.4f).sq(1, 0.42f).tube("earIn#", "ear#", 0, 0, -1.6f, 0x7a2440, 2, 1, 0, 2.6f, 4.5f, 5, -0.4f, 3.4f, 7.5f, 8.6f, -1, 2.2f, 9.4f, 9.4f, -1.6f, 0.6f).sq(1, 0.3f); s.get("earR").rz = 0.7f; s
         .ball("snout", "head", 0, 0, 0, 5f, 3.4f, 2.4f, 0xe667a4).on(0, 4, 0.6f).ball("nostril#", "snout", 1.7f, 0.1f, -2.1f, 0.7f, 1f, 0.5f, 0x6a1f3e)
         .tube("tail", "body", 0, 5, 9, 0xe0448f, 0, 0, 0, 1f, 0, 1.6f, 2.6f, 0.95f, 2, 2.6f, 3.6f, 0.9f, 0.6f, 4.4f, 4.6f, 0.8f, -1.6f, 3.4f, 5.6f, 0.7f, 0, 1.8f, 6.8f, 0.5f);
        return pendant(s).ball("pendant", "body", 0, 16, -10, 4f, 3.8f, 1.8f, 0xc5141c).tube("pendantStem", "pendant", 0, 3, 0, 0x3f8a2e, 0, 0, 0, 0.4f, 0.4f, 2, 0, 0.4f).ball("pendantLeaf", "pendant", 1.6f, 4.4f, 0, 1.5f, 0.7f, 0.5f, 0x58a83a).m(S.FELT);
    }
    static S crafty(S s) {
        int t = 0x7fd6c6; eyes(s).tube("ear#", "head", 14, 27, 0.5f, 0xe9e6e4, 0, -1, 0, 3.4f, 3.5f, 4.5f, 0, 5f, 5, 9, 0, 4.4f, 5.4f, 12.6f, 0, 2f).sq(1, 0.4f).tube("earIn#", "ear#", 0, 0, -1.5f, 0x3aa694, 2, 1, 0, 2f, 3.8f, 5, 0, 3f, 5, 9, 0, 2.5f, 5.3f, 11.5f, 0, 0.8f).sq(1, 0.3f);
        s.m(S.PLASTIC).tube("horn", "head", 0, 30.5f, -5, 0xd8cfc6, 0, 0, 0, 2.5f, 0, 3.4f, -0.8f, 1.9f, 0, 7, -1.6f, 1.2f, 0, 10.5f, -2.4f, 0.1f).cord("hornRing", "horn", 0xa89a90, 0.25f, -90, 1.6f, 0, 2.4f, 90, 3.2f, N, N, -90, 4.4f, 0, 5.2f, 90, 6).det().m(S.FELT);
        s.ball("hair", "head", 0, 30.5f, -7, 5.4f, 3.4f, 4.6f, t).ball("hairA#", "head", 5.4f, 29, -7, 4.4f, 3.6f, 4.2f, t).ball("hairB#", "head", 8.8f, 26.6f, -6.4f, 3.2f, 3.2f, 3.4f, t).ball("mane1", "head", 0, 30, 5, 4.5f, 4.5f, 4.5f, t).ball("mane2", "head", 0, 23, 11.5f, 4.2f, 5, 4, t).ball("mane3", "head", 0, 14, 14, 4, 5, 3.6f, t).ball("mane4", "head", 0, 5, 12.5f, 3.4f, 4.4f, 3.4f, t)
         .tube("tail", "body", 0, 5, 9, t, 0, 0, 0, 2f, 0, 2, 5, 3.4f, 0, -1, 9, 3.6f, 0, -6, 10.5f, 2.6f, 1, -9, 9, 0.8f).ball("nostril#", "head", 0, 0, 0, 0.6f, 0.9f, 0.4f, 0xb8b0ae).on(5, 6, 0.1f);
        int[] pet = {0xe8672a, 0x58b83a, 0x2f6fd0, 0x8a3fc0, 0xd8302a}; pendant(s).ball("pendant", "body", 0, 16.5f, -10, 2, 2, 1.4f, 0xf0c832);
        for (int i = 0; i < 5; i++) { double a = Math.PI * 2 * i / 5; s.ball("petal" + i, "pendant", (float) Math.sin(a) * 2.9f, (float) Math.cos(a) * 2.9f, 0.4f, 1.8f, 1.8f, 0.9f, pet[i]); }
        return s.m(S.FELT);
    }
    static S dog(S s) {
        nose(eyes(s), 0x2a1a16, 2.3f).tube("ear#", "head", 13, 27, 1, 0xb23a1c, -2, 0, 0, 3f, 3, 4, 0, 4f, 9, 4.5f, 0.6f, 5f, 15, -2, 1, 6f, 17.5f, -11, 1, 6f, 17, -18, 0.6f, 3.6f).sq(1, 0.42f)
         .tube("tail", "body", 0, 4, 9, 0xb23a1c, 0, 0, 0, 2f, 0, 3, 4, 2.2f, 0, 8, 6, 1.4f).skin("brow", "head", 0xc4501f, -10, 84, 40, 0, 86, 20, 10, 84, 40);
        return pendant(s).prism("pendant", "body", 0, 16.5f, -9.8f, 1.8f, 0xf09a20, S.star(4.6f, 3f, 10)).ball("pendantCore", "pendant", 0, 0, -0.5f, 2.6f, 2.6f, 1.2f, 0xf6cf4a).m(S.FELT);
    }
    static S hoppy(S s, boolean torn) {
        nose(eyes(s), 0x2f5a2a, 1.6f);
        for (int q = -1; q <= 1; q += 2) { String c = q < 0 ? "L" : "R"; boolean cut = torn && q > 0; float t = cut ? 0.55f : 1;
            s.tube("ear" + c, "head", q * 7, 29, 1, 0x6cc644, 0, -2, 0, 3.2f, q * 1.5f, 7 * t, 0, 4.6f, q * 4, 17 * t, 0, 5.4f, q * 6, 24 * t, 0, 5f).sq(1, 0.36f).tube("earTip" + c, "ear" + c, 0, 0, 0, 0x2f9e35, q * 6, 24 * t, 0, 5.2f, q * 7, 29 * t, 0.2f, 4.7f, q * 7.6f, 33 * t, 0.4f, cut ? 3.6f : 2f).sq(1, 0.36f)
             .tube("earIn" + c, "ear" + c, 0, 0, -1.5f, 0x3fae3c, q, 3, 0, 2f, q * 3, 12 * t, 0, 3.4f, q * 5.4f, 23 * t, 0, 3.4f, q * 6.4f, 28 * t, 0, 1.4f).sq(1, 0.3f); }
        s.ball("tail", "body", 0, 4, 10.5f, 4, 4, 3.6f, 0x2f9e35);
        return pendant(s).tube("pendant", "body", 0, 17, -9.8f, 0xf0cf3a, 1.6f, 4, 0, 1.1f, -1.2f, 0.4f, -0.2f, 1.25f, 1.2f, 0.2f, -0.2f, 1.1f, -1.4f, -4.6f, 0, 0.15f).m(S.FELT);
    }
    static S cat(S s) {
        nose(eyes(s), 0x3a2468, 1.5f).tube("ear#", "head", 11, 27, 0, 0x6a45ad, 0, -2, 0, 5.4f, 1.4f, 5, 0, 4f, 2.8f, 10.5f, 0, 1.9f, 3.6f, 14, 0, 0.2f).sq(1, 0.5f).tube("earIn#", "ear#", 0, 0, -1.9f, 0x3f2678, 0.6f, 0, 0, 3f, 1.6f, 5, 0.4f, 2.2f, 2.8f, 10, 0.8f, 0.4f).sq(1, 0.4f)
         .tube("tail", "body", 0, 4, 9, 0x6a45ad, 0, 0, 0, 1.8f, 1, -1, 6, 1.9f, 5, 0, 11, 2f, 7, 6, 13, 2f, 6, 11, 13, 1.7f);
        return pendant(s).tube("pendant", "body", 0, 16.5f, -9.8f, 0xe8c42c, 1.6f, 4, 0, 0.2f, -1.8f, 3, 0, 1.2f, -2.9f, 0, 0, 1.6f, -1.8f, -3, 0, 1.2f, 1.6f, -4, 0, 0.2f).m(S.FELT);
    }
    static S bobby(S s) {
        nose(eyes(s).ball("snout", "head", 0, 0, 0, 5.6f, 3.4f, 2.2f, 0xe87f86).on(0, 3, 0.2f), 0x241013, 2.2f).get("nose").pz -= 1.6f * s.k;
        s.ball("ear#", "head", 14.5f, 29, 0, 5.6f, 5.6f, 2.6f, 0xc4202a).ball("earIn#", "ear#", 0.2f, -0.2f, -1.8f, 3.4f, 3.4f, 1.3f, 0xe87f86).ball("tail", "body", 0, 4, 10, 3, 3, 2.6f, 0xc4202a);
        return pendant(s).prism("pendant", "body", 0, 16.5f, -9.8f, 2.6f, 0x7a0c14, S.heart(4.4f)).m(S.FELT);
    }
    static S kickin(S s) {
        eyes(s).m(S.PLASTIC).ball("beak", "head", 0, 0, 0, 4.4f, 2.4f, 3.6f, 0xf08c3a).on(0, 3, 1f).m(S.FELT)
         .tube("crown", "head", 0, 29, -1, 0xf6de34, -2, 0, 2, 4.6f, -5, 5, 1, 5f, N, N, N, N, 0, 0, 0, 5f, 1, 7.5f, 0, 5.4f, N, N, N, N, 3, 0, -1, 5f, 7.5f, 5.4f, -1, 5.2f, N, N, N, N, 8, 3, -1, 4.4f, 14, 3.5f, -1.4f, 4.4f, 19, -1.5f, -1.8f, 3.6f, 21, -6, -2, 2.2f)
         .tube("tail", "body", 0, 5, 9, 0xf6de34, 0, 0, 0, 3f, 0, 3, 3.6f, 3.2f, 0, 7, 5.6f, 1.6f);
        return pendant(s).prism("pendant", "body", 0, 16.5f, -9.9f, 2.2f, 0xd8381c, S.star(5, 2.2f, 5)).m(S.FELT);
    }

    // ---- Nightmare Critters
    static S teethRow(S s, int col, float r, float... up) { return s.m(S.PLASTIC).teeth("tooth", "head", col, r, 0.9f, up).m(S.FELT); }
    /** Flat triangular teeth cut from one sheet: rows a, edge, length (negative = pointing up); w = half width. */
    static S zig(S s, String n, float w, float... abl) {
        float[] g = new float[abl.length * 3];
        for (int i = 0; i < abl.length; i += 3) { float a = abl[i], b = abl[i + 1], l = abl[i + 2], up = Math.max(b, b - l), lo = Math.min(b, b - l), sl = i + 3 < abl.length ? (abl[i + 4] - b) / (abl[i + 3] - a) : (b - abl[i - 2]) / (a - abl[i - 3]);
            System.arraycopy(new float[]{a - w, b - sl * w, b - sl * w, a, up, lo, a + w, b + sl * w, b + sl * w}, 0, g, i * 3, 9); }
        return s.m(S.PLASTIC).skin(n, "head", WHT, g).flat().m(S.FELT);
    }
    static S allister(S s) {
        int g = 0x8cc63a, k = 0x4f7f24; glare(s, g).cord("browPad#", "head", k, 1.6f, 9, 44, 18, 50, 29, 50).ball("snout", "head", 0, 0, 0, 5.4f, 2.8f, 3f, 0xa3d650).on(0, 6, 0.6f).ball("nostril#", "snout", 1.8f, 1, -2.4f, 0.6f, 0.6f, 0.5f, k);
        s.ball("spot1", "head", 0, 31.5f, 1, 5, 1.6f, 4, k).tube("fin", "body", 0, 14, 8, k, 0, 6, 0, 2f, 0, 8, 3, 0.3f, N, N, N, N, 0, 0, 1, 2.2f, 0, 1.6f, 4.4f, 0.3f).tube("ear#", "head", 7.5f, 31, 2, k, 0, -1, 0, 2.2f, 1.6f, 3.6f, 0.4f, 0.5f).tube("tail", "body", 0, 4, 8, g, 0, 0, 0, 4f, 0, -2, 6, 3.2f, 1, -4, 12, 2.2f, 3, -3, 17, 0.6f);
        zig(s, "tooth", 5.5f, -56, 27, 18, -43, 14, 20, -29, 4, 18, -16, -1, 13, 16, -1, 13, 29, 4, 18, 43, 14, 20, 56, 27, 18); s.m(S.PLASTIC).teeth("toothD", "head", WHT, 1.7f, -0.95f, -31, -41, 5, 31, -41, 5, 54, -20, 3.6f, -54, -20, 3.6f).m(S.FELT);
        return pendant(s).tube("pendant", "body", 0, 16, -9.8f, 0xd6d2dc, -3, 3, 0, 1f, 3, -3, 0, 1f, N, N, N, N, 3, 3, 0, 1f, -3, -3, 0, 1f, N, N, N, N, -3.6f, 1.6f, 0, 0.9f, -2.2f, 3.8f, 0, 0.9f, N, N, N, N, 3.6f, 1.6f, 0, 0.9f, 2.2f, 3.8f, 0, 0.9f, N, N, N, N, -3.6f, -1.6f, 0, 0.9f, -2.2f, -3.8f, 0, 0.9f, N, N, N, N, 3.6f, -1.6f, 0, 0.9f, 2.2f, -3.8f, 0, 0.9f).m(S.FELT);
    }
    static S maggie(S s) {
        int g = 0x2fa8b0; glare(s, g).tube("fin", "head", 0, 30, 3, g, 0, -2, 0, 3.8f, 0, 4, 2, 2.6f, 0, 9, 5, 0.4f).sq(0.45f, 1).tube("finB", "body", 0, 14, 8, 0x1c7f84, 0, 2, 0, 3.4f, 0, 5, 5, 0.6f).sq(0.45f, 1)
         .tube("tail", "body", 0, 4, 8, g, 0, 0, 0, 4f, 0, -1, 7, 2.6f, 0, 0, 12, 1.6f).tube("tailFin", "tail", 0, 0, 12, 0x1c7f84, 0, 0, 0, 1.6f, 0, 5, 3.4f, 1.2f, 0, 9, 5, 0.2f, N, N, N, N, 0, 0, 0, 1.6f, 0, -3, 3, 0.9f, 0, -5, 4, 0.2f);
        zig(s, "tooth", 6.5f, -61, 30, 16, -49, 20, 22, -36, 8, 23, -23, 0, 21, -10, -3, 16, 3, -4, 15, 16, -2, 19, 29, 3, 22, 42, 13, 23, 55, 26, 20);
        s.m(S.PLASTIC).teeth("toothD", "head", WHT, 2, -0.95f, -45, -30, 4.4f, -33, -40, 5, -20, -46, 5.6f, -7, -50, 5, 7, -50, 5.6f, 20, -46, 5, 33, -40, 5.6f, 45, -30, 4.4f).m(S.FELT);
        return pendant(s).prism("pendant", "body", 0, 17, -9.8f, 1.8f, 0xcdb48c, -4, 3, 4, 3, 1.6f, -1, 0, -4.4f, -1.6f, -1).m(S.FELT);
    }
    static S rabie(S s) {
        int g = 0xd5a6d8, m = 0x9a2c98; s.spot("mask#", "head", m, 20, 27, 17, 15); glare(s, m).ball("noseBat", "head", 0, 0, 0, 3.6f, 2.4f, 2.6f, 0xe0b8e4).on(0, 6, 0.8f).ball("nostril#", "noseBat", 1.2f, -0.6f, -2, 0.6f, 0.6f, 0.4f, 0x7a3a80)
         .tube("ear#", "head", 11, 27, 0.5f, g, 0, -3, 0, 5f, 2.4f, 4, 0, 8f, 5, 12, 0, 9.4f, 7.4f, 19, 0, 7f, 9, 23, 0, 2.6f).sq(1, 0.32f).tube("earIn#", "ear#", 0, 0, -2.4f, 0x9c5aa6, 0.6f, 0, 0, 3f, 2.6f, 5, 0, 6.2f, 5, 12, 0, 7.4f, 7.2f, 18, 0, 5f, 8.4f, 21.4f, 0, 1.4f).sq(1, 0.24f)
         .ball("tuft#", "head", 21, 17, 0, 2.6f, 1.6f, 1.6f, g).ball("tuftB#", "head", 20, 20.5f, 0, 2, 1.4f, 1.4f, g).ball("tuftC", "head", 0, 32.4f, -3, 2, 1.8f, 1.8f, g);
        teethRow(s, WHT, 1.8f, -22, -2, 7f, 22, -2, 7f); return pendant(s).tube("pendant", "body", 0, 17.5f, -9.9f, 0xb01420, 0, 4.4f, 0, 0.2f, 0, 1, 0, 1.7f, 0, -2.6f, 0, 3.2f, 0, -4.8f, 0, 2.3f).m(S.FELT);
    }
    static S baba(S s) {
        int w = 0x242227; glare(s, 0xe2d6cc).cord("nostrils", "head", 0x8a7a74, 0.3f, -4, 7, -2, 5, N, N, 4, 7, 2, 5);
        float[][] wool = {{0, 33, -6, 6.4f}, {8, 32, -7, 6}, {-8, 32, -7, 6}, {4, 35, -1, 6.6f}, {-5, 35.4f, 0, 6.4f}, {14, 28, -4, 6}, {-14, 28, -4, 6}, {11, 32, 3, 6.6f}, {-11, 32, 3, 6.6f}, {19, 21, 0, 5.6f}, {-19, 21, 0, 5.6f}, {21, 12, 1, 5.6f}, {-21, 12, 1, 5.6f}, {18, 3, 1, 5.6f}, {-18, 3, 1, 5.6f}, {11, -2, 1, 5}, {-11, -2, 1, 5}, {0, 32, 8, 7}, {10, 25, 11, 7}, {-10, 25, 11, 7}, {15, 14, 10, 7}, {-15, 14, 10, 7}, {0, 21, 14, 7.4f}, {8, 8, 13, 7}, {-8, 8, 13, 7}, {0, 2, 11, 6}, {2, 29, -11.5f, 4.6f}, {-6, 28, -11, 4.6f}, {9, 27.6f, -10.6f, 4.6f}};
        for (int i = 0; i < wool.length; i++) s.m(S.CURL).ball("wool" + i, "head", wool[i][0], wool[i][1], wool[i][2], wool[i][3], wool[i][3] * 0.95f, wool[i][3], w).fur(0.5f);
        s.m(S.FELT).tube("ear#", "head", 21, 23, -2, 0xe2d6cc, 0, 0, 0, 2f, 3.5f, 2.4f, -0.6f, 3f, 7.5f, 3.6f, -1.6f, 2.4f, 10.5f, 2.4f, -2.4f, 0.6f).sq(1, 0.5f).ball("tail", "body", 0, 4, 10, 3.6f, 3.6f, 3, w);
        s.m(S.PLASTIC).box("toothB#", "head", 1.75f, 12.4f, -16.6f, 3.4f, 7f, 1.6f, 0, -2.6f, 0, WHT).m(S.FELT);
        return pendant(s).ball("pendant", "body", 0, 17, -10, 3.3f, 3f, 1.7f, 0x3a3a40).box("pendantJaw", "pendant", 0, -2.6f, 0, 3.4f, 2.4f, 2f, 0, -0.6f, 0, 0x3a3a40).ball("pendantEye#", "pendant", 1.3f, 0, -1.5f, 0.9f, 1, 0.5f, 0x08080a).m(S.FELT);
    }
    static S icky(S s) {
        int y = 0xe0b52c, k = 0x2c2830; glare(s, y).skin("stripe", "head", k, -12, 78, 36, 0, 84, 12, 12, 78, 36).skin("stripe#", "head", k, 32, 64, 48, 48, 60, 30, 66, 44, 32);
        s.spot("spotA", "body", y, 48, 14, 24, 4).spot("spotB", "body", y, -56, 6, 22, 4).spot("spotC", "body", y, 160, 12, 30, 6).spot("spotArm#", "arm#", y, 30, -4, 60, 2.4f).spot("spotFore#", "fore#", y, -20, -3, 50, 2).spot("spotHand#", "hand#", y, 10, 30, 30, 24).spot("spotFoot#", "foot#", y, 10, 48, 34, 20).spot("spotLeg#", "leg#", y, 40, -4, 50, 2.4f);
        pendant(s).ball("pendant", "body", 0, 17, -9.4f, 1.4f, 1.4f, 1f, 0x1a0c0c); float[] g = new float[0];
        for (int i = 0; i < 3; i++) { double a = Math.PI * 2 * i / 3; float cx = (float) Math.sin(a) * 2.4f, cy = (float) Math.cos(a) * 2.4f; float[] r = new float[g.length + 40]; System.arraycopy(g, 0, r, 0, g.length); for (int j = 0; j < 9; j++) { double t = Math.PI * 2 * j / 8; r[g.length + j * 4] = cx + (float) Math.sin(t) * 2; r[g.length + j * 4 + 1] = cy + (float) Math.cos(t) * 2; r[g.length + j * 4 + 2] = -0.4f; r[g.length + j * 4 + 3] = 0.62f; } java.util.Arrays.fill(r, g.length + 36, g.length + 40, N); g = r; }
        return s.tube("pendantRing", "pendant", 0, 0, 0, 0xd8261c, g).m(S.FELT);
    }
    static S poe(S s) {
        int g = 0x4a4468; glare(s, g).m(S.PLASTIC).tube("beak", "head", 0, 0, 0, 0x8b80b0, 0, 1, 2, 3.6f, 0, 0, -2, 2.8f, 0, -2.6f, -5, 0.3f).on(0, 5, 0).rot(0, 0, 0).m(S.FELT)
         .tube("plume", "head", 2, 30, -2, g, -1, 0, 0, 3f, 2, 5, 0, 3.4f, 7, 9, -0.6f, 2.2f, 10, 14, -1, 0.3f, N, N, N, N, 1, 0, -1, 2.4f, 6, 4, -1, 2.6f, 12, 5, -1, 0.4f).sq(1, 0.7f)
         .tube("tuft#", "head", 18, 24, 1, g, 0, 0, 0, 2.6f, 4, 3, 0, 1.8f, 6.5f, 6.5f, 0, 0.2f, N, N, N, N, 0, -3, 0, 2.4f, 5.4f, -2, 0, 1.6f, 8.6f, 0, 0, 0.2f).tube("tail", "body", 0, 5, 8, 0x5c5678, 0, 0, 0, 2.6f, 2, -1, 7, 2.4f, 3, -1, 14, 1.4f, N, N, N, N, 0, 0, 0, 2.6f, -2, -1, 7, 2.4f, -3, -1, 14, 1.4f, N, N, N, N, 0, 0, 0, 2.6f, 0, 0, 8, 2.4f, 0, 0, 16, 1.4f)
         .prism("wing#", "body", 9.5f, 12, 6, 1.4f, 0x3d3858, -2, 7, 3, 6, 6, 0, 5, -7, 2, -9, -1, -6).rot(0, -0.7f, 0);
        return pendant(s).ball("pendant", "body", 0, 17.4f, -9.6f, 2.6f, 1.9f, 1.2f, 0xb8b6c8).ball("cloud#", "pendant", 2.4f, -0.5f, 0, 1.8f, 1.4f, 1.1f, 0xb8b6c8).tube("pendantBolt", "pendant", 0, -1.4f, -0.4f, 0xf2dc3a, 0.7f, 0, 0, 0.8f, -0.9f, -2.2f, 0, 0.8f, 0.8f, -2.4f, 0, 0.7f, -0.6f, -5, 0, 0.1f).m(S.FELT);
    }
    static S simon(S s) {
        int g = 0xdc4a42, k = 0xb02c30; glare(s, g).ball("snout", "head", 0, 0, 0, 5f, 3f, 3.6f, 0xe25c50).on(0, 6, 0.8f).ball("nostril#", "snout", 1.8f, 1, -2.8f, 0.7f, 0.7f, 0.5f, 0x6a1518);
        s.m(S.PLASTIC).tube("horn#", "head", 6.5f, 30, 0, 0xb08a26, 0, -1, 0, 3.4f, 1.6f, 3.6f, 0.2f, 3f, 2.6f, 7.4f, 0.6f, 1.6f, 2.8f, 9.6f, 0.8f, 0.4f).m(S.FELT).tube("hair", "head", 0, 30, -2, k, 0, -1, 0, 3f, -1, 5, -1.6f, 3f, 1.6f, 9, -3, 2f, 4, 9.4f, -4.4f, 0.4f, N, N, N, N, -2, 0, 3, 2.8f, -4, 4.6f, 3, 2.4f, -4, 8, 2, 0.4f)
         .tube("ear#", "head", 17, 23, 0, g, 0, 0, 0, 2.8f, 4, 2.6f, 0, 3.4f, 9, 3.6f, 0, 2.2f, 12.4f, 2.6f, 0, 0.3f).sq(1, 0.5f).tube("earIn#", "ear#", 0, 0, -1.3f, 0x7a1a20, 2, 1.4f, 0, 1.6f, 5, 2.8f, 0, 1.8f, 9, 3.4f, 0, 0.6f).sq(1, 0.4f)
         .prism("wing#", "body", 10, 13, 7, 0.9f, 0xb8a48c, -4, 3, 3, 9, 9, 8, 8, 2, 9, -4, 4, -3, 1, -7, -3, -3).rot(0, -0.5f, 0).tube("wingBone#", "wing#", 0, 0, 0, k, -4, 2, 0, 1f, 2, 9, 0, 0.9f, 9.6f, 8.4f, 0, 0.6f, 9.8f, -4.6f, 0, 0.2f, N, N, N, N, 2, 9, 0, 0.7f, 4.4f, -3.6f, 0, 0.3f)
         .tube("tail", "body", 0, 4, 8, g, 0, 0, 0, 3.4f, 0, -2, 6, 2.6f, 2, -3, 12, 1.8f, 5, -1, 16, 1.2f).tube("tailTip", "tail", 5, -1, 16, k, 0, -1, -1, 0.6f, 0.8f, 1, 1.4f, 2.2f, 1.6f, 4, 3, 0.2f).belly(0xe6dcc2);
        teethRow(s, WHT, 1.2f, -24, -1, 5, 24, -1, 5, -38, 3, 3.6f, 38, 3, 3.6f).m(S.PLASTIC).teeth("toothD", "head", WHT, 1.2f, -0.95f, -28, -43, 4.4f, 28, -43, 4.4f).m(S.FELT);
        return s.m(S.METAL).tube("pendant", "body", 0, 16.4f, -10, 0xc8a02a, 2.4f, 2.6f, 0, 0.8f, 0, 3.6f, 0, 0.8f, -2.4f, 2, 0, 0.8f, 0, 0, 0, 0.8f, 2.4f, -2, 0, 0.8f, 0, -3.6f, 0, 0.8f, -2.4f, -2.6f, 0, 0.8f, N, N, N, N, -0.6f, 5.4f, 0, 0.4f, -0.6f, -5.4f, 0, 0.4f, N, N, N, N, 0.7f, 5.4f, 0, 0.4f, 0.7f, -5.4f, 0, 0.4f).m(S.FELT);
    }
    static S touille(S s) {
        int g = 0x4c4f56, p = 0xe07a70; glare(s, g).ball("muzzleB", "head", 0, 0, 0, 4.8f, 3f, 2.8f, 0x5c6068).on(0, 5, 0.4f).prism("nose", "muzzleB", 0, 1.4f, -2.8f, 1.4f, 0xd8564c, -1.8f, 1.2f, 1.8f, 1.2f, 0, -1.6f)
         .ball("ear#", "head", 17.5f, 31, 1, 8.4f, 9.4f, 1.8f, g).rot(0, 0, -0.35f).ball("earIn#", "ear#", 0, -0.4f, -1.3f, 6.2f, 7.2f, 0.9f, p).tube("hair", "head", 0, 31, -4, 0x33353c, 0, 0, 0, 1.8f, 2, 4, -1, 1.4f, 5, 6, -2, 0.2f, N, N, N, N, -1, 0, 0, 1.8f, -1, 4.6f, -1, 1.3f, 1, 8, -2, 0.2f)
         .tube("tuft#", "head", 19, 9, 0, g, 0, 2, 0, 2f, 4, 2.6f, 0, 0.2f, N, N, N, N, 0, -1, 0, 2f, 4, -1.6f, 0, 0.2f).tube("tail", "body", 0, 3, 8, p, 0, 0, 0, 1.4f, 1, -2, 7, 1.3f, 6, -1, 13, 1.1f, 9, 3, 17, 0.9f, 7, 8, 19, 0.4f);
        s.m(S.PLASTIC).box("toothB", "head", 0, 12.6f, -17f, 6.4f, 8f, 1.6f, 0, -3.4f, 0, WHT).cord("toothLine", "toothB", 0xa89c90, 0.14f, 0, 0.4f, 0, -5.2f).det();
        return pendant(s).tube("pendant", "body", 0, 16.6f, -10, 0x3a9ad8, 0, 3.4f, 0, 0.5f, 0, -3.4f, 0, 0.5f, N, N, N, N, -2, 2.2f, 0, 0.45f, 2, 2.2f, 0, 0.45f, N, N, N, N, -2.2f, 0.6f, 0, 0.45f, 2.2f, 0.6f, 0, 0.45f, N, N, N, N, -1.8f, -1, 0, 0.45f, 1.8f, -1, 0, 0.45f).prism("fishTail", "pendant", 0, 4.6f, 0, 1f, 0x3a9ad8, -2, 1.6f, 0, 0.6f, 2, 1.6f, 0, -1.6f).prism("fishHead", "pendant", 0, -4.4f, 0, 1.2f, 0x3a9ad8, -2.2f, 1.2f, 2.2f, 1.2f, 0, -2.4f).m(S.FELT);
    }

    static {
        c("bubba_bubbaphant", 86, 0x5cc4d8, 0x3a8fd0, 0x5cc4d8, 0, s -> bubba(s)); c("mini_plush", 92, 0x6a45ad, 0x5a3aa0, 0x6a45ad, 0, s -> cat(s)); c("mini_bubba", 86, 0x5cc4d8, 0x3a8fd0, 0x5cc4d8, 0, s -> bubba(s));
        c("pickypiggy", 88, 0xe77bb0, 0xe0448f, 0xe77bb0, 0, s -> picky(s)); c("craftycorn", 92, 0xe9e6e4, 0x7fd6c6, 0xe9e6e4, 0, s -> crafty(s));
        c("dogday", 84, 0xe07a22, 0xb8381a, 0xf0c41e, 0xf0c41e, s -> dog(s)); c("hoppy_hopscotch", 100, 0x6cc644, 0x2f9e35, 0x6cc644, 0, s -> hoppy(s, false));
        c("bobby_bearhug", 86, 0xc4202a, 0xe87f86, 0xc4202a, 0xe0707a, s -> bobby(s)); c("kickin_chicken", 86, 0xf6de34, 0xf6de34, 0xf6de34, 0, s -> { kickin(s); feet(s, 0xf08c4a); });
        c("nightmare_bubba", 86, 0x4fc0dc, 0x3a8fd0, 0x4fc0dc, 0, s -> tear(bubba(s))); c("nightmare_pickypiggy", 88, 0xe06aae, 0xd8348c, 0xe06aae, 0, s -> tear(picky(s))); c("nightmare_craftycorn", 92, 0xd9d6d4, 0x6cc8b8, 0xd9d6d4, 0, s -> tear(crafty(s)));
        c("nightmare_dogday", 84, 0xc8641c, 0xa03218, 0xe0b818, 0xd8ae18, s -> { belts(tear(dog(s))); wound(s, "ripEar", "earL", -8, -8, 40, 4); wound(s, "ripEarB", "earR", 10, -13, 40, 3.4f); }); c("nightmare_hoppy", 100, 0x4fb82e, 0x238a2a, 0x4fb82e, 0, s -> tear(hoppy(s, true))); c("nightmare_bobby", 86, 0xb81c26, 0xd8707a, 0xb81c26, 0xc85a66, s -> { tear(bobby(s)); s.d.parts.removeIf(p -> p.name.equals("earInR")); s.get("earR").h *= 0.62f; wound(s, "ripEar", "earR", 0, 40, 60, 40); });
        c("nightmare_kickin", 86, 0xdcbc22, 0xdcbc22, 0xdcbc22, 0, s -> { tear(kickin(s)); feet(s, 0xe07a30); });
        c("allister_gator", 86, 0x8cc63a, 0x4f7f24, 0x9ad048, 0xb8d86a, s -> allister(s)); c("maggie_mako", 88, 0x2fa8b0, 0x1c7f84, 0x3fb8c0, 0xdcdcd4, s -> maggie(s)); c("rabie_baby", 98, 0xdcb0de, 0x9a2c98, 0xdcb0de, 0xeed8ee, s -> rabie(s));
        c("baba_chops", 92, 0xe2d6cc, 0xe2d6cc, 0xe2d6cc, 0, s -> { baba(s); for (String n : new String[]{"body", "legL", "legR", "shinL", "shinR", "armL", "armR", "foreL", "foreR"}) s.get(n).color = 0x2c2a2e; });
        c("icky_licky", 84, 0x2c2830, 0x2c2830, 0xe0b52c, 0, s -> { icky(s); s.get("head").color = 0xe0b52c; }); c("poe", 90, 0x4a4468, 0x4a4468, 0x4a4468, 0, s -> poe(s)); c("simon_smoke", 90, 0xdc4a42, 0xb02c30, 0xdc4a42, 0, s -> simon(s)); c("touille", 92, 0x4c4f56, 0x33353c, 0x5c6068, 0x7a7e86, s -> touille(s));
    }
    private static void feet(S s, int col) { s.get("footL").color = col; s.get("footR").color = col; }
    /** Swap the button eyes for torn sockets. */
    private static S tear(S s) { s.d.parts.removeIf(p -> p.name.matches("(eye|glint)[LR]")); return ruin(s); }
    /** DogDay's restraints. */
    private static S belts(S s) {
        int l = 0x4a2a1c; return s.cord("belt", "body", l, 1.1f, 180, 3, 120, 3, 60, 3, 0, 3, -60, 3, -120, 3, -180, 3).cord("beltB", "body", l, 0.9f, 180, 19, 120, 18, 60, 17, 0, 16.5f, -60, 17, -120, 18, -180, 19).cord("strap#", "fore#", l, 0.9f, 180, -3.5f, 90, -3.5f, 0, -3.5f, -90, -3.5f, -180, -3.5f)
            .m(S.METAL).box("buckle", "body", 0, 3, -10.2f, 3.4f, 3, 0.8f, 0, 0, 0, 0x9a8a5a).m(S.FELT);
    }
    static void init() {}
    private SculptCritters() {}
}
