package com.poppy.mod.creature;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Creature models sculpted against the reference renders on the Poppy Playtime wiki. */
final class Sculpt {
    static final Map<String, Consumer<CreatureDef>> MAP = new HashMap<>();
    static final int BLK = 0x0c0b0d, WHT = 0xf2ede2;

    static {
        SculptCritters.init(); SculptStars.init(); SculptToys.init();
        int teal = 0x3a94bc, pink = 0xf06cd0;
        for (String i : new String[]{"huggy_wuggy", "mini_huggy"}) MAP.put(i, d -> huggy(d, teal, 0xe8b84a, 0x2b6fae, false));
        MAP.put("mini_huggies", d -> { huggy(d, 0xc8323c, 0xe8c84a, 0x2b6fae, false); d.coats = new int[]{0xc8323c, 0xd0b234, 0x2f9a46, 0x4a8cc0}; }); // red, yellow, green and blue siblings
        MAP.put("nightmare_huggy", d -> nightHuggy(d, 0x1f2f8c, 0xe2a040, 0x4fb4e4, false)); MAP.put("nightmare_kissy_missy", d -> nightHuggy(d, 0x8c2478, 0xd8c23a, 0x3a5fc0, true));
        for (String i : new String[]{"kissy_missy", "mini_kissy", "giant_kissy"}) MAP.put(i, d -> huggy(d, pink, 0xe8d62e, 0x2b57a8, true));
    }

    /** Huggy family: wide two-pointed head, red cord lips that part into rows of needle teeth, ribbon bow, noodle limbs, mitten hands. */
    static S huggy(CreatureDef d, int fur, int hand, int bow, boolean kissy) {
        S s = new S(d, 91).m(S.SHAG);
        s.tube("leg#", null, 5.2f, 40, 0, fur, 0, 1, 0, 3.3f, 0, -8, 0, 2.9f, 0, -19, 0, 2.6f).fur(1.5f)
         .tube("shin#", "leg#", 0, -19, 0, fur, 0, 0.5f, 0, 2.6f, 0, -9, 0, 2.7f, 0, -17, 0, 3.2f).fur(1.5f);
        s.m(S.FELT).tube("foot#", "shin#", 0, -17, 0, hand, 0, -0.6f, 0.8f, 2.6f, 0, -1.8f, -2.4f, 2.4f, 0, -2.3f, -4.6f, 1.8f)
         .tube("toe#", "foot#", 0, 0, 0, hand, -1.6f, -2.2f, -4.2f, 1.3f, -2f, -2.9f, -6.6f, 1.1f, S.N, S.N, S.N, S.N, 0, -2.2f, -4.6f, 1.3f, 0, -2.9f, -7.2f, 1.1f, S.N, S.N, S.N, S.N, 1.6f, -2.2f, -4.2f, 1.3f, 2f, -2.9f, -6.6f, 1.1f);
        s.m(S.SHAG).lathe("body", null, 0, 38, 0, fur, -1, 5.2f, 3, 7.6f, 9, 8.4f, 16, 7.8f, 23, 6.4f, 28, 4.6f, 31, 3.4f).sq(1, 0.8f).fur(1.7f);
        s.tube("arm#", "body", 6.2f, 24.5f, 0, fur, -1.5f, 0.6f, 0, 2.4f, 2.2f, -3, 0, 2.5f, 4.6f, -12, 0, 2.3f, 5.6f, -20, 0, 2.3f).fur(1.4f)
         .tube("fore#", "arm#", 5.6f, -20, 0, fur, 0, 0.5f, 0, 2.3f, 0.4f, -10, -0.6f, 2.6f, 0.4f, -21, -1.6f, 3.1f).fur(1.5f);
        s.m(S.FELT).ball("hand#", "fore#", 0.4f, -22.5f, -1.8f, 3f, 3.4f, 1.7f, 0, -1.6f, 0, hand)
         .tube("finger#", "hand#", 0, 0, 0, hand, -1.9f, -3.6f, 0, 1.25f, -2.3f, -6.6f, -0.4f, 1.15f, -2.2f, -8.6f, -1f, 1f, S.N, S.N, S.N, S.N, 0, -4, 0, 1.3f, 0, -7.4f, -0.4f, 1.2f, 0, -9.6f, -1f, 1f, S.N, S.N, S.N, S.N, 1.9f, -3.6f, 0, 1.25f, 2.3f, -6.6f, -0.4f, 1.15f, 2.2f, -8.6f, -1f, 1f, S.N, S.N, S.N, S.N, -2.2f, -0.6f, -0.4f, 1.2f, -4.2f, -2.4f, -1.2f, 1.1f, -4.6f, -4.2f, -1.6f, 0.9f);
        // head: a cushion wider at the top, drawn out into two points
        s.m(S.SHAG).ball("head", "body", 0, 30, -0.6f, 10.2f, 9.2f, 7.4f, 0, 7.6f, 0, fur).fur(1.5f)
         .tube("horn#", "head", 0, 0, 0, fur, 3.5f, 10, 0.6f, 6.2f, 8.4f, 14.5f, 0.8f, 4.2f, 12.4f, 18.6f, 0.8f, 2f, 14.8f, 21.6f, 0.6f, 0.25f).sq(1, 0.8f).fur(1.5f);
        s.m(S.PLASTIC).ball("eyeW#", "head", 0, 0, 0, 2.02f, 2.02f, 1.1f, 0xc8c0b4).on(24, 24, -0.1f).ball("iris#", "eyeW#", 0, 0, -0.3f, 1.9f, 1.9f, 1f, 0x2a1a12).ball("pupil#", "iris#", 0, 0, -0.4f, 1.35f, 1.35f, 0.72f, BLK).ball("glint#", "iris#", 0.5f, 0.75f, -0.9f, 0.42f, 0.42f, 0.25f, 0xffffff);
        if (kissy) s.m(0).cord("lash#", "head", BLK, 0.22f, 30, 38, 33, 46, S.N, S.N, 35, 35, 41, 42, S.N, S.N, 38, 29, 46, 34);
        // calm: closed red lips in a wide smile
        s.m(0).cordUp("lip", "head", 0xd02a20, 0.86f, 0.45f, -58, 13, -47, 5, -32, -5.6f, -14, -11.6f, 0, -13.6f, 14, -11.6f, 32, -5.6f, 47, 5, 58, 13, 59, 9, 49, -2, 33, -13, 14, -19, 0, -21, -14, -19, -33, -13, -49, -2, -59, 9, -58, 13).when(1)
         .cordUp("lipLine", "head", 0x7d120e, 0.62f, 0.3f, -56, 10, -48, 1.5f, -32, -9.4f, -14, -15.4f, 0, -17.4f, 14, -15.4f, 32, -9.4f, 48, 1.5f, 56, 10).when(1);
        // hunting: gaping mouth, needle teeth in both jaws
        s.skin("maw", "head", 0x1a0507, -58, 14.5f, 13.5f, -48, 10, -10, -30, 4, -30, -14, 1, -42, 0, 0, -45, 14, 1, -42, 30, 4, -30, 48, 10, -10, 58, 14.5f, 13.5f).when(2)
         .cord("lips", "head", 0xc8261e, 1.05f, -59, 14, -48, 11, -30, 5, -14, 2, 0, 1, 14, 2, 30, 5, 48, 11, 59, 14, 49, -10, 31, -31, 15, -43, 0, -46, -15, -43, -31, -31, -49, -10, -59, 14).when(2)
         .teeth("teeth", "head", WHT, 0.5f, 0.85f, -46, 9, 2.6f, -37, 6, 3.2f, -28, 4, 3.6f, -19, 2, 3.8f, -10, 1, 3.8f, 0, 0, 3.8f, 10, 1, 3.8f, 19, 2, 3.8f, 28, 4, 3.6f, 37, 6, 3.2f, 46, 9, 2.6f).when(2)
         .teeth("teethD", "head", WHT, 0.5f, -0.85f, -42, -16, 2.4f, -33, -26, 2.8f, -23, -34, 3f, -12, -40, 3f, 0, -42, 3f, 12, -40, 3f, 23, -34, 3f, 33, -26, 2.8f, 42, -16, 2.4f).when(2);
        // ribbon
        s.m(S.FELT).tube("bow", "body", 0, 29.5f, -4.4f, bow, 0, 0, 0, 0.8f, 2.6f, 1.6f, -0.3f, 0.7f, 4f, 0.2f, 0, 0.6f, 2.2f, -0.6f, -0.2f, 0.5f, 0, 0, 0, 0.6f, -2.6f, 1.6f, -0.3f, 0.7f, -4f, 0.2f, 0, 0.6f, -2.2f, -0.6f, -0.2f, 0.5f, 0, 0, 0, 0.6f)
         .tube("bowTail", "bow", 0, 0, 0, bow, 0, 0, 0, 0.5f, 1.4f, -2.6f, -0.6f, 0.5f, 1.8f, -5.4f, -0.6f, 0.4f, S.N, S.N, S.N, S.N, 0, 0, 0, 0.5f, -1.2f, -2.8f, -0.6f, 0.5f, -1.5f, -5.8f, -0.6f, 0.4f)
         .tube("collar", "body", 0, 29.5f, 0, bow, 4.4f, 0, 0, 0.6f, 3.1f, 0, 3.1f, 0.6f, 0, 0, 4.4f, 0.6f, -3.1f, 0, 3.1f, 0.6f, -4.4f, 0, 0, 0.6f, -3.1f, 0, -3.1f, 0.6f, 0, 0, -4.4f, 0.6f, 3.1f, 0, -3.1f, 0.6f, 4.4f, 0, 0, 0.6f);
        return s;
    }
    /** Hands of the nightmare: a palm with four long hooked fingers and a thumb; flat = splayed on the ground as a foot. */
    private static S claw(S s, String n, String par, float x, float y, float z, int col, boolean flat) {
        float[][] f = {{-3.4f, -7.6f, -9.4f}, {-1.2f, -2.8f, -3.4f}, {1.2f, 2.8f, 3.6f}, {3.4f, 7.8f, 9.8f}}; float[] g = null;
        for (int i = 0; i < 4; i++) { float a = f[i][0], b = f[i][1], c = f[i][2], L = i == 1 || i == 2 ? 1.12f : 0.94f;
            float[] q = flat ? new float[]{a, -1.4f, -1.6f, 1.7f, b * 0.7f, 0.2f, -6.4f * L, 1.55f, b, -1.6f, -11 * L, 1.45f, c, -4f, -15.4f * L, 1.05f} : new float[]{a, -2.4f, -0.6f, 1.7f, b * 0.7f, -7 * L, -2.8f, 1.55f, b, -12.6f * L, -2.6f, 1.45f, c * 0.9f, -18.4f * L, 0.4f, 1.05f};
            g = g == null ? q : SculptStars.join(g, q); }
        g = SculptStars.join(g, flat ? new float[]{-3.4f, -1, 1.4f, 1.7f, -7.8f, 0, 1.6f, 1.55f, -12, -3.8f, 2, 1.05f} : new float[]{-3, 0, -1, 1.7f, -6.4f, -3, -4, 1.55f, -7, -8.4f, -5, 1.05f});
        return s.m(S.FELT).ball(n, par, x, y, z, 4.4f, flat ? 2.6f : 4.6f, flat ? 4.6f : 2.6f, 0, flat ? -1.2f : -1.8f, 0, col).tube((flat ? "toe#" : "finger#"), n, 0, 0, 0, col, g);
    }

    /** The hallucination from Home Sweet Home: a short trunk on four snaking limbs, every one ending in a huge hand, and a V-shaped maw full of thin teeth. */
    static S nightHuggy(CreatureDef d, int fur, int hand, int bow, boolean kissy) {
        S s = new S(d, 102).m(S.SHAG);
        s.tube("leg#", null, 3.2f, 45, 0, fur, -1, 1.6f, 0, 3f, 2.6f, -2.4f, 0, 2.7f, 8, -3.4f, -1, 2.4f, 14, -4.6f, -2.4f, 2.3f, 17.6f, -10, -3, 2.3f).fur(0.95f)
         .tube("shin#", "leg#", 17.6f, -10, -3, fur, 0, 0.6f, 0, 2.3f, 1.4f, -6, 0, 2.3f, 0, -14, 1, 2.4f, -4, -22, 2.2f, 2.6f, -4.6f, -29, 1.6f, 2.8f).fur(0.95f);
        claw(s, "foot#", "shin#", -4.6f, -30.4f, 1, hand, true);
        s.m(S.SHAG).lathe("body", null, 0, 43, 0, fur, -1, 4.6f, 3, 6.4f, 8, 6.9f, 14, 6.2f, 19, 4.8f, 22, 3.4f, 24, 2.8f).sq(1, 0.82f).fur(1.1f)
         .tube("arm#", "body", 4.4f, 18.6f, 0, fur, -1, -0.4f, 0, 2.4f, 4, 3.4f, 0, 2.3f, 10, 7.4f, -0.6f, 2.2f, 17, 6.6f, -1.6f, 2.2f, 21, 0, -2.4f, 2.2f).fur(0.95f)
         .tube("fore#", "arm#", 21, 0, -2.4f, fur, 0, 0.6f, 0, 2.2f, 1.4f, -6, -0.6f, 2.2f, 0.4f, -14, -2.4f, 2.4f, -3, -20, -4.4f, 2.6f).fur(0.95f);
        claw(s, "hand#", "fore#", -3.4f, -22, -5, hand, false);
        s.m(S.SHAG).ball("head", "body", 0, 21, -0.6f, 10.2f, 13.4f, 8f, 0, 11.4f, 0, fur).fur(0.95f)
         .tube("horn#", "head", 0, 0, 0, fur, 3.4f, 16.6f, 0.4f, 6f, 7, 21, 0.6f, 3.8f, 9.8f, 25.4f, 0.6f, 2f, 11.4f, 30, 0.4f, 0.2f).sq(1, 0.8f).fur(0.95f);
        s.m(S.FELT).spot("socket#", "head", 0x040305, 23, 36, 14, 17);
        if (kissy) s.m(0).cord("lash#", "head", BLK, 0.24f, 31, 45, 35, 52, S.N, S.N, 34, 40, 41, 46, S.N, S.N, 35, 34, 44, 37);
        s.m(0).skin("maw", "head", 0x12040a, -58, 25, 23, -48, 19, -4, -34, 10, -30, -17, 3, -56, 0, 5, -72, 17, 3, -56, 34, 10, -30, 48, 19, -4, 58, 25, 23).skin("gullet", "head", 0x6a1420, -26, -4, -36, -12, -10, -56, 0, -8, -66, 12, -10, -56, 26, -4, -36)
         .m(S.PLASTIC).cord("lips", "head", 0xd8241c, 1.15f, -61, 27, -48, 20.5f, -33, 11.5f, -17, 4, 0, 7, 17, 4, 33, 11.5f, 48, 20.5f, 61, 27, 50, -3, 36, -30, 18, -58, 0, -75, -18, -58, -36, -30, -50, -3, -61, 27);
        float[] up = new float[51], lo = new float[42]; // a dense comb of thin needles
        for (int i = 0; i < 17; i++) { float a = -48 + i * 6, t = Math.abs(a) / 48; up[i * 3] = a; up[i * 3 + 1] = 5 + t * 13; up[i * 3 + 2] = 7.4f - t * 4; }
        for (int i = 0; i < 14; i++) { float a = -42 + i * 6.46f, t = Math.abs(a) / 42; lo[i * 3] = a; lo[i * 3 + 1] = -69 + t * 50; lo[i * 3 + 2] = 5 - t * 2.2f; }
        s.teeth("teeth", "head", WHT, 0.42f, 0.85f, up).teeth("teethD", "head", WHT, 0.42f, -0.85f, lo);
        return s.m(S.FELT).tube("bow", "body", 0, 20.6f, -3.6f, bow, 0, 0, 0, 0.45f, 3.4f, 1.6f, -0.4f, 0.4f, 4.6f, -0.2f, 0, 0.4f, 0, 0, 0, 0.45f, -3.4f, 1.6f, -0.4f, 0.4f, -4.6f, -0.2f, 0, 0.4f, 0, 0, 0, 0.45f)
         .tube("bowTail", "bow", 0, 0, 0, bow, 0, 0, 0, 0.4f, 1.6f, -2.6f, -0.6f, 0.35f, 3, -4.6f, -0.6f, 0.3f, S.N, S.N, S.N, S.N, 0, 0, 0, 0.4f, -1.4f, -2.8f, -0.6f, 0.35f, -2.8f, -5, -0.6f, 0.3f)
         .tube("collar", "body", 0, 20.6f, 0, bow, SculptStars.ring(0, 3.7f, 3.4f, 0.5f));
    }
    private Sculpt() {}
}
