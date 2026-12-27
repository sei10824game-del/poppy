package com.poppy.mod.creature;

import com.poppy.mod.creature.CreatureDef.Part;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Face paintings: which parts carry one and where each sits in skin_atlas.png below the material tiles.
 * Keys: head/ID (front half of the skull, by angle), eye/STYLE (eyeball seen straight on), mouth/STYLE and teeth/STYLE (a whole patch).
 * tools/paint.sh draws them; run it after changing this table or the shape of a head.
 */
public final class Faces {
    /** Atlas size and the first row of the paintings (px). */
    public static final int W = 2048, H = 5120, TOP = 1024;
    private static final Map<String, float[]> CELLS = new LinkedHashMap<>();
    /** id -> eye style, mouth style; a leading ! asks for a large head painting, ~ for none (furry or boxy skulls), ID<OTHER shares one. "-" = leave alone. */
    private static final Map<String, String[]> LOOK = new LinkedHashMap<>();
    private static void look(String ids, String eye, String mouth) { for (String i : ids.split(",")) { String id = i.replaceAll("[!~]|<.*", ""); LOOK.put(id, new String[]{eye, mouth, i.contains("<") ? i.replaceAll(".*<", "") : id, i.contains("!") ? "big" : i.contains("~") ? "none" : ""}); } }

    static {
        look("~huggy_wuggy,~kissy_missy,~giant_kissy,~mini_huggy,~mini_huggies,~mini_kissy", "huggy", "flesh");
        look("~nightmare_huggy,~nightmare_kissy_missy", "-", "flesh");
        look("!mommy_long_legs,mini_mommy<mommy_long_legs", "mommy", "void"); look("!mama_long_legs", "mama", "void"); look("!nightmare_mommy", "mad", "void"); look("!daddy_long_legs", "daddy", "void");
        look("!catnap", "-", "void"); look("nightmare_catnap", "goggle", "-");
        look("~boxy_boo,~mini_boxy_boo", "button", "flesh"); look("~nightmare_boxy_boo", "hollow", "flesh");
        look("!bunzo_bunny", "button", "toy"); look("!nightmare_bunzo", "hollow", "toy");
        look("~pj_pug_a_pillar,~mini_pj", "button", "toy"); look("~nightmare_pj", "hollow", "toy");
        look("!poppy", "poppy", "-"); look("!lily_lovebraids", "lily", "toy"); look("!miss_delight", "delight", "flesh"); look("nightmare_miss_delight", "hollow", "flesh");
        look("the_prototype,mini_prototype<the_prototype,nightmare_prototype<the_prototype", "-", "void");
        look("!doey_the_doughman,mini_doey<doey_the_doughman,mini_doughman", "-", "void"); look("!yarnaby,mini_yarnaby<yarnaby", "yarnaby", "-");
        look("!bron,giant_bron<bron", "bron", "-"); look("!pianosaurus", "piano", "-"); look("candy_cat", "candy", "toy"); look("!cat_bee", "catbee", "-");
        look("dogday,bobby_bearhug,hoppy_hopscotch,bubba_bubbaphant,mini_bubba<bubba_bubbaphant,pickypiggy,craftycorn,kickin_chicken,mini_plush,allister_gator,maggie_mako,rabie_baby,baba_chops,icky_licky,poe,simon_smoke,touille", "button", "critter");
        look("nightmare_dogday,nightmare_bobby,nightmare_hoppy,nightmare_bubba,nightmare_pickypiggy,nightmare_craftycorn,nightmare_kickin", "button", "ruin");
        look("blanky_blankz,doodle_bones,goober_gutz,loopsy_noodle", "-", "-");
        // first fit on a 256 px grid, large cells first
        java.util.TreeMap<String, int[]> want = new java.util.TreeMap<>();
        for (String[] l : LOOK.values()) if (!l[3].equals("none")) want.merge("head/" + l[2], l[3].isEmpty() ? new int[]{256, 256} : new int[]{512, 512}, (a, b) -> a[0] > b[0] ? a : b);
        for (String[] l : LOOK.values()) { if (!l[0].equals("-")) want.put("eye/" + l[0], new int[]{256, 256}); if (!l[1].equals("-")) want.put("mouth/" + l[1], new int[]{512, 256}); }
        want.put("eye/grille", new int[]{256, 256}); want.put("eye/worn", new int[]{256, 256});
        for (String t : new String[]{"mommy", "lily", "pj"}) want.put("teeth/" + t, new int[]{512, 256});
        int C = W / 256, R = (H - TOP) / 256; boolean[] used = new boolean[C * R];
        want.entrySet().stream().sorted((a, b) -> b.getValue()[0] * b.getValue()[1] - a.getValue()[0] * a.getValue()[1]).forEach(e -> {
            int w = e.getValue()[0] / 256, h = e.getValue()[1] / 256;
            for (int i = 0; i < C * R; i++) {
                boolean ok = i % C + w <= C && i / C + h <= R; for (int k = 0; ok && k < w * h; k++) ok = !used[i + k % w + k / w * C];
                if (!ok) continue;
                for (int k = 0; k < w * h; k++) used[i + k % w + k / w * C] = true;
                CELLS.put(e.getKey(), new float[]{i % C * 256, TOP + i / C * 256, w * 256, h * 256}); return;
            }
            throw new IllegalStateException("face atlas is full at " + e.getKey());
        });
    }
    /** Pixel rectangles of every painting. */
    public static Map<String, float[]> cells() { return CELLS; }
    /** u, v, width, height of a painting, half a texel inside its cell. */
    public static float[] rect(String key) { float[] c = CELLS.get(key); if (c == null) throw new IllegalStateException("no painting " + key); return new float[]{(c[0] + 0.5f) / W, (c[1] + 0.5f) / H, (c[2] - 1) / W, (c[3] - 1) / H}; }

    /** Flat details that used to be thin geometry on a painted head; the painter draws them instead (by head key). */
    public static final Map<String, java.util.List<Part>> INK = new LinkedHashMap<>();
    private static final String FLAT = "(cheek|blush|freckle|faceMark|mark|patch|tri[UD]|muzzle|seam|crack|muscle|tornJaw|tornEdge|eyeBag|eyeLine|lidLine|stain[A-Z]?)[LRT]?|brow";

    static void apply(CreatureDef d) {
        String[] l = LOOK.get(d.id); if (l == null) return;
        for (Part p : d.parts) {
            String n = p.name;
            if (n.matches("head|face") && p.shape == Shapes.BALL && p.fur <= 0 && p.mat != S.SHAG && p.mat != S.FUR && CELLS.containsKey("head/" + l[2]) && (n.equals("face") || d.parts.stream().noneMatch(q -> q.name.equals("face")))) p.art = "head/" + l[2];
            if (p.shape == Shapes.BALL && !p.glow && !l[0].equals("-") && n.matches(l[0].equals("yarnaby") ? "eyeW[LR]" : "eyeW?[LR]|goggle[LR]")) p.art = "eye/" + (l[0].equals("mommy") && n.startsWith("eyeA") ? "mad" : l[0]);
            if (n.equals("grille")) p.art = "eye/grille";
            if (n.equals("hangEye")) p.art = "eye/worn";
            if (p.shape == Shapes.PATCH && !l[1].equals("-") && n.matches("grin|maw|mawA")) p.art = "mouth/" + l[1];
            if (p.shape == Shapes.PATCH && n.equals("teeth") && d.id.matches(".*(mommy|mama).*|lily.*|.*pj.*")) p.art = "teeth/" + (d.id.contains("lily") ? "lily" : d.id.contains("pj") ? "pj" : "mommy");
        }
        for (Part h : d.parts) if (h.art != null && h.art.startsWith("head")) { var ink = d.parts.stream().filter(p -> h.name.equals(p.parent) && p.name.matches(FLAT) && (p.shape == Shapes.PATCH || p.shape == Shapes.TUBE)).toList(); INK.putIfAbsent(h.art, ink); d.parts.removeAll(ink); break; }
        // the painting already holds iris, pupil, highlight and speaker grille
        d.parts.removeIf(p -> p.art == null && !p.glow && (p.name.matches("(eye|iris|pupil|glint)([LR]|Hang)") && painted(d, p) || p.name.equals("mouthSeam")));
    }
    private static boolean painted(CreatureDef d, Part p) { for (Part q = p; q != null; ) { if (q.art != null && q.art.startsWith("eye")) return true; String up = q.parent; q = up == null ? null : d.parts.stream().filter(e -> e.name.equals(up)).findFirst().orElse(null); } return false; }
    private Faces() {}
}
