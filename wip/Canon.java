package com.poppy.mod.creature;

import java.util.Map;

/** Finishes every definition: canon size and stats, sculpted model (Sculpt), idle sway, attacks retargeted onto the new limbs. */
final class Canon {
    static final float PI = (float) Math.PI;

    /** Target heights (blocks) so the roster keeps canon-like proportions: toys small, bigger bodies tall. */
    static final Map<String, Float> SIZE = new java.util.HashMap<>();
    static {
        Object[] t = {"bubba_bubbaphant", 1.8f, "dogday", 1.5f, "hoppy_hopscotch", 1.6f, "kickin_chicken", 1.3f, "craftycorn", 1.5f, "pickypiggy", 1.3f, "bobby_bearhug", 1.6f,
            "nightmare_bubba", 2.1f, "nightmare_dogday", 1.8f, "nightmare_hoppy", 1.9f, "nightmare_kickin", 1.6f, "nightmare_craftycorn", 1.8f, "nightmare_pickypiggy", 1.6f, "nightmare_bobby", 1.9f,
            "maggie_mako", 1.2f, "allister_gator", 1.3f, "poe", 1.2f, "rabie_baby", 1.3f, "simon_smoke", 1.3f, "icky_licky", 1.2f, "baba_chops", 1.3f, "touille", 1.2f,
            "blanky_blankz", 1.1f, "bubby_chumz", 1.0f, "doodle_bones", 1.2f, "goober_gutz", 1.2f, "loopsy_noodle", 1.4f,
            "glowby", 1.0f, "boogie_bot", 1.4f, "giant_boogie_bot", 3.0f, "cat_bee", 1.2f, "candy_cat", 1.0f, "lily_lovebraids", 1.8f, "poppy", 1.8f,
            "doey_the_doughman", 2.6f, "mini_doey", 1.2f, "mini_doughman", 1.2f, "yarnaby", 1.8f, "mini_yarnaby", 0.9f, "mini_huggy", 1.1f, "mini_huggies", 1.1f, "mini_kissy", 1.1f, "mini_plush", 0.9f,
            "mini_mommy", 1.4f, "mini_pj", 0.8f, "mini_boxy_boo", 0.9f, "mini_prototype", 1.6f, "mini_bubba", 0.9f, "boxy_boo", 1.8f, "nightmare_boxy_boo", 2.1f, "bunzo_bunny", 2.4f, "nightmare_bunzo", 2.8f, "miss_delight", 2.4f, "nightmare_miss_delight", 2.8f, "nightmare_mommy", 5.2f,
            "huggy_wuggy", 4.9f, "kissy_missy", 5.0f, "nightmare_huggy", 5.4f, "nightmare_kissy_missy", 5.2f, "giant_kissy", 6.6f, "mommy_long_legs", 5.2f, "daddy_long_legs", 4.6f, "baby_long_legs", 1.0f,
            "the_prototype", 7.0f, "nightmare_prototype", 7.6f, "catnap", 4.0f, "nightmare_catnap", 4.6f, "giant_bron", 6.0f, "bron", 3.4f, "pianosaurus", 4.6f, "giant_boogie_bot", 3.6f};
        for (int i = 0; i < t.length; i += 2) SIZE.put((String) t[i], (Float) t[i + 1]);
    }

    /** HP/damage by size tier, nightmare x1.4/x1.25, minis lighter; named bosses override. */
    static final Map<String, double[]> BOSS = Map.of("the_prototype", new double[]{1200, 16}, "nightmare_prototype", new double[]{1000, 15},
        "mommy_long_legs", new double[]{500, 12}, "nightmare_mommy", new double[]{650, 13}, "giant_bron", new double[]{420, 12}, "giant_kissy", new double[]{380, 11}, "pianosaurus", new double[]{300, 11}, "huggy_wuggy", new double[]{260, 10}, "catnap", new double[]{280, 10});
    static void balance(CreatureDef d) {
        double h = d.h; boolean nm = d.id.startsWith("nightmare_"), mini = d.id.startsWith("mini_");
        double hp = Math.max(12, 18 * Math.pow(h, 1.5)), dmg = Math.min(16, 2.2 + 1.2 * h);
        if (nm) { hp *= 1.4; dmg *= 1.25; } if (mini) { hp *= 0.7; dmg *= 0.8; }
        double[] b = BOSS.get(d.id);
        if (b != null) { hp = b[0]; dmg = b[1]; }
        d.hp(Math.round(hp)).dmg(Math.round(dmg * 2) / 2.0);
        if (d.id.equals("the_prototype") || d.id.equals("nightmare_prototype") || d.id.equals("mommy_long_legs")) d.boss();
        // gait character
        switch (d.id) {
            case "huggy_wuggy", "kissy_missy", "nightmare_huggy", "nightmare_kissy_missy", "giant_kissy" -> { d.gaitSpeed = 0.7f; d.gaitAmp = 1.35f; d.carry = 0.45f; d.waddle = 1.4f; d.hunch = 0.32f; }
            case "mommy_long_legs", "nightmare_mommy", "daddy_long_legs" -> { d.gaitSpeed = 1.25f; d.gaitAmp = 1.3f; d.crouch = 1; d.hunch = 1.1f; } // abdomen high at the back, chest level, head hanging in front
            case "baby_long_legs" -> { d.waddle = 2.6f; d.spread = 0.6f; d.carry = 0.2f; } // toddles with its arms held out
            case "mini_mommy" -> { d.waddle = 1.8f; d.spread = 0.4f; }
            case "boxy_boo", "mini_boxy_boo", "nightmare_boxy_boo" -> { d.waddle = 2.2f; d.spread = 0.85f; d.carry = 0.6f; } // bounds along on springs, arms flung wide
            case "doey_the_doughman", "mini_doey", "mini_doughman" -> { d.gaitSpeed = 0.75f; d.waddle = 2.8f; d.spread = 0.35f; d.carry = 0.3f; } // heavy sideways waddle
            case "lily_lovebraids" -> { d.spread = 0.55f; d.sweep = 0.9f; d.carry = 0; d.hunch = 0.3f; } // arms out at a walk, swept back at a run
            case "miss_delight", "nightmare_miss_delight" -> { d.gaitSpeed = 0.8f; d.carry = 0.35f; d.waddle = 1.5f; } // slow stride, Barb held low
            case "the_prototype", "nightmare_prototype", "mini_prototype" -> { d.gaitSpeed = 1.5f; d.gaitAmp = 0.8f; }
            case "catnap", "nightmare_catnap" -> { d.gaitSpeed = 0.8f; d.gaitAmp = 1.2f; }
            case "bron", "giant_bron", "pianosaurus" -> { d.gaitSpeed = 0.65f; d.gaitAmp = 1.2f; }
            default -> { }
        }
    }

    static void apply(CreatureDef d) {
        Float hs = SIZE.get(d.id);
        if (hs != null) { float r = hs / d.h; d.size(net.minecraft.util.Mth.clamp(d.w * r, 0.45f, hs * (d.id.matches(".*(pj|yarnaby).*|bubby_chumz|candy_cat") ? 1.2f : 0.6f)), hs); } // a hitbox wider than the body cannot walk through anything
        balance(d);
        d.parts.clear(); Sculpt.MAP.get(d.id).accept(d); Faces.apply(d);
        alive(d); retarget(d); Canon3.apply(d); check(d);
    }
    private static void check(CreatureDef d) {
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (var pt : d.parts) {
            if (pt.parent != null && !seen.contains(pt.parent)) throw new IllegalStateException(d.id + ": part " + pt.name + " has undefined parent " + pt.parent);
            if (!seen.add(pt.name)) throw new IllegalStateException(d.id + ": duplicate part " + pt.name);
            if (pt.art != null) Faces.rect(pt.art); // throws if the painting has no place in the atlas
        }
    }

    /** Wrap every attack choreography so it drives the NEW rig: missing nodes (armL2, legR_upper, wing...) fold into the nearest existing limb. */
    static void retarget(CreatureDef d) {
        java.util.Set<String> names = new java.util.HashSet<>();
        for (var pt : d.parts) names.add(pt.name);
        for (int i = 0; i < d.attacks.size(); i++) {
            AttackSpec a = d.attacks.get(i);
            if (a.anim() == null) continue;
            AnimHook h = a.anim();
            AnimHook w = (p, e, wi, st, re, age) -> {
                com.poppy.mod.client.Pose t = new com.poppy.mod.client.Pose();
                java.util.Map<String, float[]> seed = new java.util.HashMap<>();
                for (String n : names) if (p.has(n)) { float[] c = p.m.get(n).clone(); t.m.put(n, c); seed.put(n, c.clone()); }
                h.apply(t, e, wi, st, re, age);
                java.util.Set<String> touched = new java.util.HashSet<>();
                for (var en : t.m.entrySet()) if (!seed.containsKey(en.getKey()) || !java.util.Arrays.equals(seed.get(en.getKey()), en.getValue())) touched.add(en.getKey());
                for (var en : t.m.entrySet()) {
                    String n = en.getKey();
                    if (names.contains(n)) { p.m.put(n, en.getValue()); continue; }
                    String tg = target(n, names);
                    if (tg == null && touched.contains(n) && System.getenv("POPPY_AUDIT") != null) System.out.println("AUDIT " + d.id + " " + n);
                    if (tg != null && !touched.contains(tg)) {
                        float[] cur = p.g(tg), v = en.getValue();
                        if (touched.contains(n)) for (int k = 0; k < 9; k++) cur[k] = v[k];
                    }
                }
            };
            d.attacks.set(i, new AttackSpec(a.kind(), a.dmg(), a.reach(), a.minRange(), a.cd(), a.n(), a.s(), a.custom(), a.t(), w));
        }
    }

    /** Idle life for every canon rig: breathing, weight shift, loose arms/ears/hair/tails/wings. Never overrides hand-set sway. */
    static void alive(CreatureDef d) {
        int i = 0;
        for (var q : d.parts) {
            i++;
            if (q.swayAmp != 0) continue;
            String n = q.name; float ph = (i * 1.7f) % 6.28f;
            boolean L = n.endsWith("L"), R = n.endsWith("R");
            // limbs hang loose: forearms, shins, hands, feet and legs drift gently and out of phase (idle weight shift)
            if (n.matches("^(fore|hand|arm\\d?|limb\\d|claw\\d?)[LR]?\\d*$") && !n.equals("armL") && !n.equals("armR") || n.matches("^(shin\\d?|leg[A-Z]?|legB[LR]?|foot|paw)[LR]\\d?$") || n.matches("^(fore|forearm|shin|hand|elbow|knee|pawB)[LR]$")) {
                boolean leg = n.startsWith("shin") || n.startsWith("leg") || n.startsWith("foot") || n.startsWith("paw") || n.startsWith("knee");
                q.swayAmp = leg ? 0.05f : 0.13f; q.swayAxis = leg ? 2 : (n.startsWith("fore") ? 0 : 2); q.swaySpeed = leg ? 0.07f : 0.11f; q.swayPhase = ph + (R ? PI : 0); continue;
            }
            if (n.equals("body")) q.swayAmp = 0.03f;
            else if (n.equals("head")) { q.swayAmp = 0.05f; q.swayAxis = 2; ph = 1.1f; }
            else if (n.startsWith("arm") && !n.contains("2")) { q.swayAmp = 0.1f; q.swayAxis = 2; ph = R ? PI : 0; }
            else if (n.startsWith("tail") || n.startsWith("ponytail") || n.startsWith("braid")) { q.swayAmp = 0.16f; q.swayAxis = 1; q.swaySpeed = 0.12f; q.swayPhase = ph; continue; }
            else if (n.startsWith("ear") || n.startsWith("wing") || n.startsWith("anten") || n.startsWith("hair") || n.startsWith("mane") || n.startsWith("crown") || n.startsWith("tongue") || n.startsWith("fringe")) { q.swayAmp = 0.1f; q.swayAxis = 2; q.swaySpeed = 0.2f; q.swayPhase = ph; continue; }
            else continue;
            q.swaySpeed = 0.1f; q.swayPhase = ph;
        }
    }

    static int shade(int c, float f) { int r = Math.min(255, (int) (((c >> 16) & 255) * f)), g = Math.min(255, (int) (((c >> 8) & 255) * f)), b = Math.min(255, (int) ((c & 255) * f)); return (r << 16) | (g << 8) | b; }

    static final Map<String, String> ALIAS = Map.ofEntries(
        Map.entry("fistR", "forearmR"), Map.entry("fistL", "forearmL"), Map.entry("crankArm", "crank"), Map.entry("box", "body"), Map.entry("lipU", "head"),
        Map.entry("armL", "limb0L"), Map.entry("armR", "limb0R"), Map.entry("mandibleL", "limb1L"), Map.entry("mandibleR", "limb1R"),
        Map.entry("neck", "head"), Map.entry("throat", "jaw"), Map.entry("hornWax", "horn0"), Map.entry("screen", "head"), Map.entry("coreDot", "dot"),
        Map.entry("tuskL", "snout"), Map.entry("puff", "wool"), Map.entry("lantern", "pendant"), Map.entry("smoke", "head"), Map.entry("hump", "torso"), Map.entry("core", "torso"));

    /** Heuristic: armL2/armR_upper/handR... -> armL/armR, leg*, tail*, else none. */
    static String target(String n, java.util.Set<String> names) {
        for (String pre : new String[]{"arm", "leg", "hand", "foot"}) if (n.startsWith(pre)) {
            for (char c : n.substring(pre.length()).toCharArray()) if (c == 'L' || c == 'R') {
                String g = pre + c;
                if (names.contains(g)) return g;
                if (pre.equals("hand") || pre.equals("foot")) { g = (pre.equals("hand") ? "arm" : "leg") + c; if (names.contains(g)) return g; }
            }
        }
        if (n.startsWith("tail") && names.contains("tail")) return "tail";
        String al = ALIAS.get(n);
        if (al != null) { if (names.contains(al)) return al; if (al.contains("#")) { for (char c : new char[]{'L', 'R'}) { String g = al.replace('#', c); if (names.contains(g)) return g; } } }
        return null;
    }

}
