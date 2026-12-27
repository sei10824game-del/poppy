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
        for (String i : new String[]{"huggy_wuggy", "mini_huggy"}) MAP.put(i, d -> huggy(d, teal, 0xe8b84a, 0x2b6fae, false, false));
        MAP.put("mini_huggies", d -> { huggy(d, 0xc8323c, 0xe8c84a, 0x2b6fae, false, false); d.coats = new int[]{0xc8323c, 0xd0b234, 0x2f9a46, 0x4a8cc0}; }); // red, yellow, green and blue siblings
        MAP.put("nightmare_huggy", d -> huggy(d, 0x3a7fe4, 0xf0d81e, 0x1f5f9a, false, true)); MAP.put("nightmare_kissy_missy", d -> huggy(d, 0xb8409a, 0xd8c81e, 0x24408a, true, true));
        for (String i : new String[]{"kissy_missy", "mini_kissy", "giant_kissy"}) MAP.put(i, d -> huggy(d, pink, 0xe8d62e, 0x2b57a8, true, false));
    }

    /** Huggy family: wide two-pointed head, red cord lips that part into rows of needle teeth, ribbon bow, noodle limbs, mitten hands. */
    static S huggy(CreatureDef d, int fur, int hand, int bow, boolean kissy, boolean nm) {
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
        if (nm) s.m(S.FELT).spot("socket#", "head", 0x040305, 20, 27, 13, 15).cord("socketRim#", "head", Canon.shade(fur, 0.55f), 0.5f, 7, 27, 11, 38, 20, 42, 29, 38, 33, 27, 29, 16, 20, 12, 11, 16, 7, 27);
        else s.m(S.PLASTIC).ball("eyeW#", "head", 0, 0, 0, 2.02f, 2.02f, 1.1f, 0xc8c0b4).on(24, 24, -0.1f).ball("iris#", "eyeW#", 0, 0, -0.3f, 1.9f, 1.9f, 1f, 0x2a1a12).ball("pupil#", "iris#", 0, 0, -0.4f, 1.35f, 1.35f, 0.72f, BLK).ball("glint#", "iris#", 0.5f, 0.75f, -0.9f, 0.42f, 0.42f, 0.25f, 0xffffff);
        if (kissy) s.m(0).cord("lash#", "head", BLK, 0.22f, 30, 38, 33, 46, S.N, S.N, 35, 35, 41, 42, S.N, S.N, 38, 29, 46, 34);
        if (nm) s.m(0).skin("maw", "head", 0x12040a, -58, 26, 24, -46, 18, -8, -32, 8, -38, -16, 1, -60, 0, 4, -68, 16, 1, -60, 32, 8, -38, 46, 18, -8, 58, 26, 24).skin("gullet", "head", 0x7a1c2a, -20, -44, -54, -8, -40, -64, 0, -38, -66, 8, -40, -64, 20, -44, -54)
            .m(S.PLASTIC).cord("lips", "head", 0xd8241c, 1.15f, -60, 27, -46, 20, -32, 10, -16, 2.5f, 0, 5.5f, 16, 2.5f, 32, 10, 46, 20, 60, 27, 49, -8, 34, -40, 17, -63, 0, -71, -17, -63, -34, -40, -49, -8, -60, 27)
            .teeth("teeth", "head", WHT, 0.42f, 0.8f, -50, 20, 2.6f, -43, 16, 3.6f, -36, 11, 4.4f, -29, 7, 5, -22, 3, 5.6f, -14.5f, 0, 6, -7, 1.5f, 6.4f, 0, 3, 6.4f, 7, 1.5f, 6.4f, 14.5f, 0, 6, 22, 3, 5.6f, 29, 7, 5, 36, 11, 4.4f, 43, 16, 3.6f, 50, 20, 2.6f)
            .teeth("teethD", "head", WHT, 0.42f, -0.8f, -42, -14, 2.6f, -36, -28, 3, -29, -41, 3.4f, -22, -51, 3.6f, -14, -59, 3.8f, -5, -65, 3.8f, 5, -65, 3.8f, 14, -59, 3.8f, 22, -51, 3.6f, 29, -41, 3.4f, 36, -28, 3, 42, -14, 2.6f);
        // calm: closed red lips in a wide smile
        if (!nm) s.m(0).cord("lip", "head", 0xc8261e, 1.05f, -58, 14, -48, 2, -32, -9, -14, -15, 0, -17, 14, -15, 32, -9, 48, 2, 58, 14).when(1)
         .cordUp("lipLine", "head", 0x7d120e, 0.34f, 0.75f, -55, 13, -47, 3.5f, -32, -7, -14, -12.8f, 0, -14.6f, 14, -12.8f, 32, -7, 47, 3.5f, 55, 13).when(1);
        // hunting: gaping mouth, needle teeth in both jaws
        if (!nm) s.skin("maw", "head", 0x1a0507, -58, 14.5f, 13.5f, -48, 10, -10, -30, 4, -30, -14, 1, -42, 0, 0, -45, 14, 1, -42, 30, 4, -30, 48, 10, -10, 58, 14.5f, 13.5f).when(2)
         .cord("lips", "head", 0xc8261e, 1.05f, -59, 14, -48, 11, -30, 5, -14, 2, 0, 1, 14, 2, 30, 5, 48, 11, 59, 14, 49, -10, 31, -31, 15, -43, 0, -46, -15, -43, -31, -31, -49, -10, -59, 14).when(2)
         .teeth("teeth", "head", WHT, 0.5f, 0.85f, -46, 9, 2.6f, -37, 6, 3.2f, -28, 4, 3.6f, -19, 2, 3.8f, -10, 1, 3.8f, 0, 0, 3.8f, 10, 1, 3.8f, 19, 2, 3.8f, 28, 4, 3.6f, 37, 6, 3.2f, 46, 9, 2.6f).when(2)
         .teeth("teethD", "head", WHT, 0.5f, -0.85f, -42, -16, 2.4f, -33, -26, 2.8f, -23, -34, 3f, -12, -40, 3f, 0, -42, 3f, 12, -40, 3f, 23, -34, 3f, 33, -26, 2.8f, 42, -16, 2.4f).when(2);
        // ribbon
        s.m(S.FELT).tube("bow", "body", 0, 29.5f, -4.4f, bow, 0, 0, 0, 0.8f, 2.6f, 1.6f, -0.3f, 0.7f, 4f, 0.2f, 0, 0.6f, 2.2f, -0.6f, -0.2f, 0.5f, 0, 0, 0, 0.6f, -2.6f, 1.6f, -0.3f, 0.7f, -4f, 0.2f, 0, 0.6f, -2.2f, -0.6f, -0.2f, 0.5f, 0, 0, 0, 0.6f)
         .tube("bowTail", "bow", 0, 0, 0, bow, 0, 0, 0, 0.5f, 1.4f, -2.6f, -0.6f, 0.5f, 1.8f, -5.4f, -0.6f, 0.4f, S.N, S.N, S.N, S.N, 0, 0, 0, 0.5f, -1.2f, -2.8f, -0.6f, 0.5f, -1.5f, -5.8f, -0.6f, 0.4f)
         .tube("collar", "body", 0, 29.5f, 0, bow, 4.4f, 0, 0, 0.6f, 3.1f, 0, 3.1f, 0.6f, 0, 0, 4.4f, 0.6f, -3.1f, 0, 3.1f, 0.6f, -4.4f, 0, 0, 0.6f, -3.1f, 0, -3.1f, 0.6f, 0, 0, -4.4f, 0.6f, 3.1f, 0, -3.1f, 0.6f, 4.4f, 0, 0, 0.6f);
        return s;
    }
    private Sculpt() {}
}
