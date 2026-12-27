package com.poppy.mod.creature;

import com.poppy.mod.entity.Atk;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Batch E – "lab experiment" slot: original creature designs (boss + experiment-style horrors). See DEV_GUIDE.md.
 * Server-side effects for custom attacks live in {@link EFx}.
 */
public final class BatchE {
    static final float P = (float) Math.PI;

    public static List<CreatureDef> all() {
        return new ArrayList<>(List.of(scrapSovereign(), ragStalker(), cogHound(), wireWidow(), furnaceBrute(), jarWraith(),
                stringPuppeteer(), thornBloom(), sporecap(), patchworkHydra(), tinCrawler()));
    }

    /** Final boss: hunched scrap-metal colossus with six mechanical limbs, cable tail and a cluster of red optics. */
    static CreatureDef scrapSovereign() {
        int steel = 0x5b6168, red = 0xff2a1a, cable = 0x1a1a1d;
        return CreatureDef.of("the_prototype", "The Prototype", "ザ・プロトタイプ").size(2.6f, 5.6f).hp(900).dmg(14).speed(0.3).kbRes(1.0).armor(10).egg(steel, red).boss()
                // legs (hydraulic, reverse-knee feel via foot offset)
                // torso
                // head: armoured skull with optic cluster and steel teeth
                // main claws
                // long grabber arms from the back
                // small lower manipulators
                // cable tail
                // claw sweep: shoulder winds back, whole torso twists through
                .atk(Atk.SWIPE, 13, 5f, 0, 30).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.4f, -1.2f, 0.6f, 0.8f, 1.6f, -0.2f, w, s, r); p.rot("armL", 0.3f, 0, -0.8f, 1.4f, 0.6f, -0.2f, w, s, r);
                    p.rot("body", 0.1f, -0.7f, 0.1f, -0.35f, 0.9f, -0.05f, w, s, r); p.rot("head", -0.2f, 0.5f, 0, 0.2f, -0.6f, 0, w, s, r);
                    p.rot("jaw", -0.3f, 0, 0, -0.6f, 0, 0, w, s, r); p.pos("body", 0, -1, 3, 0, -3, -6, w, s, r);
                    p.rot("legR", -0.4f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("armR3", 1.2f, 0, 0, 0.2f, 0, 0, w, s, r);
                })
                // signature: hand-grab pull - grabber arm coils back, then shoots out 3x length and drags the victim in
                .atk(Atk.WHIP, 10, 14f, 4f, 110).anim((p, e, w, s, r, age) -> {
                    p.rot("armR2", 3.0f, 0.6f, 0.4f, 1.6f, 0, 0.05f, w, s, r); p.scl("armR2", 1, 0.6f, 1, 1, 3.4f, 1, w, s, r);
                    p.scl("pincerR", 1, 1, 1, 1.8f, 1.8f, 1.8f, w, s, r);
                    p.rot("body", 0.25f, -0.5f, 0, -0.3f, 0.2f, 0, w, s, r); p.rot("head", 0.3f, 0.3f, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("armR", 0.2f, 0, 0.7f, -0.4f, 0, 0.3f, w, s, r); p.rot("armL", 0.6f, 0, -0.4f, 0.2f, 0, -0.2f, w, s, r);
                    if (r > 0) p.add("armR2", Mth.sin(age * 1.5f) * 0.2f * (1 - r), 0, 0);
                })
                // all six limbs close on a victim and crush
                .atk(Atk.GRAB, 9, 4f, 0, 170, 60, "").anim((p, e, w, s, r, age) -> {
                    for (String a : new String[]{"armL", "armR", "armL2", "armR2", "armL3", "armR3"}) {
                        float sg = a.startsWith("armL") ? -1 : 1;
                        p.rot(a, 1.8f, 0, 1.0f * sg, 1.45f, 0.3f * -sg, -0.25f * sg, w, s, r);
                    }
                    p.rot("body", 0.35f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("head", 0.4f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -0.9f, 0, 0, w, s, r);
                    if (s >= 1 && r <= 0) { float q = Mth.sin(age * 1.1f) * 0.1f; p.add("armL", q, 0, -q); p.add("armR", q, 0, q); p.add("body", q * 0.4f, 0, 0); }
                })
                // electric arcs from the core: crouches & charges, then discharges a lightning line
                .custom(11, 16f, 3f, 130, 18, 8, 12, EFx::arc, (p, e, w, s, r, age) -> {
                    p.rot("body", -0.25f, 0, 0, 0.35f, 0, 0, w, s, r); p.pos("body", 0, -4, 3, 0, 0, -3, w, s, r);
                    p.rot("armL", 0.6f, 0, -1.4f, 1.6f, 0.3f, -0.2f, w, s, r); p.rot("armR", 0.6f, 0, 1.4f, 1.6f, -0.3f, 0.2f, w, s, r);
                    p.rot("armL2", 2.6f, 0, -0.8f, 1.5f, 0, 0, w, s, r); p.rot("armR2", 2.6f, 0, 0.8f, 1.5f, 0, 0, w, s, r);
                    p.rot("head", -0.5f, 0, 0, 0.2f, 0, 0, w, s, r); p.rot("jaw", -0.6f, 0, 0, -0.8f, 0, 0, w, s, r);
                    p.scl("core", 1, 1, 1, 2.2f, 2.2f, 1.4f, w, s, r);
                    if (r <= 0) { float j = Mth.sin(age * 4f) * 0.06f * (w + s); p.add("body", j, j, -j); p.add("head", -j, j, j); }
                })
                // charge: drops low on all limbs and rams
                .atk(Atk.CHARGE, 15, 18f, 6f, 220).anim((p, e, w, s, r, age) -> {
                    p.rot("body", -0.2f, 0, 0, -0.9f, 0, 0, w, s, r); p.pos("body", 0, -2, 2, 0, -8, -4, w, s, r);
                    p.rot("armL", -0.8f, 0, -0.3f, 0.7f, 0, -0.1f, w, s, r); p.rot("armR", -0.8f, 0, 0.3f, 0.7f, 0, 0.1f, w, s, r);
                    p.rot("head", 0.3f, 0, 0, 0.7f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(age * 1.2f) * 0.9f; p.g("legL")[0] = q; p.g("legR")[0] = -q; p.add("armL", -q * 0.6f, 0, 0); p.add("armR", q * 0.6f, 0, 0); }
                })
                // overhead double-claw slam
                .atk(Atk.SLAM, 14, 6f, 0, 160).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 3.1f, 0, -0.4f, 0.3f, 0, 0.1f, w, s, r); p.rot("armR", 3.1f, 0, 0.4f, 0.3f, 0, -0.1f, w, s, r);
                    p.rot("armL2", 2.2f, 0, -0.6f, 0.6f, 0, 0, w, s, r); p.rot("armR2", 2.2f, 0, 0.6f, 0.6f, 0, 0, w, s, r);
                    p.rot("body", 0.5f, 0, 0, -0.8f, 0, 0, w, s, r); p.pos("body", 0, 4, 4, 0, -7, -8, w, s, r);
                    p.rot("head", 0.5f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r);
                })
                // summons scrap crawlers out of its hump
                .atk(Atk.SUMMON, 0, 20f, 0, 420, 3, "mini_prototype").anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.6f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("head", -0.6f, 0, 0, 0.3f, 0, 0, w, s, r);
                    p.rot("armL", 0.2f, 0, -1.2f, 0.5f, 0, -0.6f, w, s, r); p.rot("armR", 0.2f, 0, 1.2f, 0.5f, 0, 0.6f, w, s, r);
                    p.scl("hump", 1, 1, 1, 1.25f, 1.4f, 1.2f, w, s, r); p.rot("tail", 0.6f, 0, 0, -0.3f, 0, 0, w, s, r);
                    if (r <= 0) p.add("hump", 0, Mth.sin(age * 2.5f) * 0.1f, 0);
                })
                // mimicry: tilts its head and imitates a victim's voice, blinding nearby foes, then snaps forward
                .custom(7, 12f, 0, 300, 24, 6, 14, EFx::mimic, (p, e, w, s, r, age) -> {
                    p.rot("head", 0, 0, 0.6f, -0.4f, 0, 0, w, s, r); p.rot("jaw", -0.15f, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.rot("body", 0.15f, 0, 0, -0.45f, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, -2, -5, w, s, r);
                    p.rot("armL", 0.1f, 0, -0.2f, 1.2f, 0, -0.1f, w, s, r); p.rot("armR", 0.1f, 0, 0.2f, 1.2f, 0, 0.1f, w, s, r);
                    if (s <= 0) p.add("head", 0, 0, Mth.sin(age * 0.5f) * 0.15f * w);
                });
    }

    /** Lanky bandage-wrapped stalker with a stitched-shut mouth and long finger blades. */
    static CreatureDef ragStalker() {
        int cloth = 0xbfb39a, dark = 0x2a221c;
        return CreatureDef.of("nightmare_miss_delight", "Nightmare Miss Delight", "ナイトメア・ミスディライト").size(0.9f, 3.4f).hp(90).dmg(7).speed(0.34).kbRes(0.3).egg(cloth, dark).spawn(2)
                // X-slash: both blade hands cross over the head then rake down
                .atk(Atk.SWIPE, 7, 3.6f, 0, 26).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 2.9f, 0.4f, -0.5f, 0.4f, -0.6f, 0.3f, w, s, r); p.rot("armR", 2.9f, -0.4f, 0.5f, 0.4f, 0.6f, -0.3f, w, s, r);
                    p.rot("body", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0.2f, -0.2f, 0, -0.1f, w, s, r);
                    p.pos("body", 0, 1, 2, 0, -2, -5, w, s, r); p.rot("legL", -0.5f, 0, 0, 0.4f, 0, 0, w, s, r);
                })
                .atk(Atk.POUNCE, 8, 9f, 4f, 120).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -8, 0, 0, 2, -8, w, s, r); p.rot("body", 0.2f, 0, 0, -1.3f, 0, 0, w, s, r);
                    p.rot("armL", -1.0f, 0, -0.3f, 3.0f, 0, -0.2f, w, s, r); p.rot("armR", -1.0f, 0, 0.3f, 3.0f, 0, 0.2f, w, s, r);
                    p.rot("legL", 1.2f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("legR", 1.2f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("head", -0.3f, 0, 0, 0.6f, 0, 0, w, s, r);
                })
                // strangle: long arms wrap the throat
                .atk(Atk.GRAB, 5, 3f, 0, 180, 40, "").anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 1.4f, 0, -0.9f, 1.7f, 0.5f, 0.4f, w, s, r); p.rot("armR", 1.4f, 0, 0.9f, 1.7f, -0.5f, -0.4f, w, s, r);
                    p.rot("body", 0.2f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("head", 0, 0, 0.5f, 0.3f, 0, 0.4f, w, s, r);
                    if (s >= 1 && r <= 0) { float q = Mth.sin(age * 1.6f) * 0.06f; p.add("armL", 0, 0, q); p.add("armR", 0, 0, -q); }
                })
                // muffled shriek through the stitches: head shakes, stitches strain
                .atk(Atk.SCREAM, 2, 8f, 2f, 260).anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.5f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("body", 0.4f, 0, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("armL", 0.3f, 0, -0.3f, 0.6f, 0, -1.2f, w, s, r); p.rot("armR", 0.3f, 0, 0.3f, 0.6f, 0, 1.2f, w, s, r);
                    p.scl("jaw", 1, 1, 1, 1.1f, 3f, 1, w, s, r);
                    if (s > 0 && r <= 0) p.add("head", 0, Mth.sin(age * 3.5f) * 0.25f, 0);
                });
    }

    /** Four-legged clockwork hound: brass gears on its flanks, piston jaw, steam tail. */
    static CreatureDef cogHound() {
        int brass = 0xb98b3a, eye = 0x4dffb2, steam = 0xdddddd;
        return CreatureDef.of("baba_chops", "Baba Chops", "ババ・チョップス").size(1.0f, 1.3f).hp(50).dmg(6).speed(0.38).kbRes(0.2).egg(brass, eye).spawn(2)
                // snap: head cocks back, lunges, piston-jaw clamps
                .atk(Atk.BITE, 6, 2.6f, 0, 22).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.5f, 0, 0, 0.4f, 0, 0, w, s, r); p.rot("jaw", -0.9f, 0, 0, 0.05f, 0, 0, w, s, r);
                    p.pos("head", 0, 1, 2, 0, -1, -5, w, s, r); p.pos("body", 0, -1, 3, 0, 0, -5, w, s, r);
                    p.rot("legL", -0.6f, 0, 0, 0.7f, 0, 0, w, s, r); p.rot("legR", -0.6f, 0, 0, 0.7f, 0, 0, w, s, r);
                })
                .atk(Atk.POUNCE, 7, 8f, 3f, 90).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -4, 2, 0, 3, -6, w, s, r); p.rot("body", 0.3f, 0, 0, -0.4f, 0, 0, w, s, r);
                    p.rot("legL", 0.4f, 0, 0, -1.3f, 0, 0, w, s, r); p.rot("legR", 0.4f, 0, 0, -1.3f, 0, 0, w, s, r);
                    p.rot("legL2", -0.6f, 0, 0, 1.2f, 0, 0, w, s, r); p.rot("legR2", -0.6f, 0, 0, 1.2f, 0, 0, w, s, r);
                    p.rot("jaw", 0, 0, 0, -0.9f, 0, 0, w, s, r); p.rot("tail", 0.5f, 0, 0, -0.6f, 0, 0, w, s, r);
                })
                // full-steam dash
                .atk(Atk.CHARGE, 7, 12f, 5f, 160).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -3, 2, 0, -1, -2, w, s, r); p.rot("head", 0.3f, 0, 0, 0.1f, 0, 0, w, s, r);
                    p.scl("puff", 1, 1, 1, 2.5f, 2.5f, 2.5f, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(age * 1.8f) * 1.2f; p.g("legL")[0] = q; p.g("legR")[0] = q; p.g("legL2")[0] = -q; p.g("legR2")[0] = -q; }
                });
    }

    /** Spider made of tangled copper wire: bulb abdomen with glowing filaments, six eyes, pincer fangs, eight legs. */
    static CreatureDef wireWidow() {
        int wire = 0xb5652a, fil = 0xffc24a;
        CreatureDef d = CreatureDef.of("nightmare_mommy", "Nightmare Mommy Long Legs", "ナイトメア・マミー").size(1.6f, 1.0f).hp(60).dmg(6).speed(0.36).kbRes(0.3).egg(wire, fil).spawn(1);
        return d
                .atk(Atk.BITE, 6, 2.4f, 0, 20).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, 2, 2, 0, -1, -4, w, s, r);
                    p.rot("fangL", 0, 0, 0.7f, 0.3f, 0, -0.3f, w, s, r); p.rot("fangR", 0, 0, -0.7f, 0.3f, 0, 0.3f, w, s, r);
                    p.rot("armL", 1.5f, 0, -0.5f, 0.2f, 0, 0.3f, w, s, r); p.rot("armR", 1.5f, 0, 0.5f, 0.2f, 0, -0.3f, w, s, r);
                    p.rot("legL1", 0, 0, -0.8f, 0, 0, 0.2f, w, s, r); p.rot("legR1", 0, 0, 0.8f, 0, 0, -0.2f, w, s, r);
                })
                // spits a sticky wire-web glob from the abdomen: abdomen tips up over the body like a scorpion
                .atk(Atk.SHOOT, 3, 14f, 4f, 80, 0xe8e8e8, "slow").anim((p, e, w, s, r, age) -> {
                    p.rot("abdomen", -1.4f, 0, 0, -0.9f, 0, 0, w, s, r); p.pos("abdomen", 0, 4, -2, 0, 5, -4, w, s, r);
                    p.rot("body", -0.25f, 0, 0, 0.1f, 0, 0, w, s, r); p.scl("abdomen", 1, 1, 1, 0.85f, 1.1f, 0.85f, w, s, r);
                })
                .atk(Atk.POUNCE, 7, 8f, 3f, 100).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -3, 0, 0, 3, -5, w, s, r);
                    p.rot("legL1", 0, 0, 0.5f, -1.0f, 0, -0.6f, w, s, r); p.rot("legR1", 0, 0, -0.5f, -1.0f, 0, 0.6f, w, s, r);
                    p.rot("legL2", 0, 0, 0.5f, -0.6f, 0, -0.5f, w, s, r); p.rot("legR2", 0, 0, -0.5f, -0.6f, 0, 0.5f, w, s, r);
                    p.rot("fangL", 0, 0, 0.6f, 0, 0, 0.6f, w, s, r); p.rot("fangR", 0, 0, -0.6f, 0, 0, -0.6f, w, s, r);
                })
                // live-wire snare: shoots a wire line that hooks and reels the target in
                .atk(Atk.WHIP, 4, 10f, 3f, 140).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.5f, 0, 0.4f, 1.57f, 0, 0, w, s, r); p.scl("armR", 1, 1, 1, 1, 4f, 1, w, s, r);
                    p.rot("body", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("legL1", 0, 0, 0.4f, 0, 0, 0, w, s, r);
                });
    }

    /** Hulking furnace-bellied brute: glowing grate belly, chimney on its back, riveted fists. */
    static CreatureDef furnaceBrute() {
        int iron = 0x45403c, soot = 0x1e1b19, fire = 0xff7a1a;
        return CreatureDef.of("simon_smoke", "Simon Smoke", "サイモン・スモーク").size(1.8f, 3.0f).hp(140).dmg(9).speed(0.25).kbRes(0.8).armor(6).egg(iron, fire).spawn(1).fireImmune()
                // jab-hook combo with the right fist
                .atk(Atk.SWIPE, 9, 3.5f, 0, 28).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 0.9f, -0.6f, 0.8f, 1.6f, 0.8f, -0.1f, w, s, r); p.rot("armL", 1.2f, 0.3f, -0.3f, 0.3f, 0, -0.4f, w, s, r);
                    p.rot("body", 0, -0.5f, 0, -0.15f, 0.6f, 0, w, s, r); p.pos("body", 0, 0, 2, 0, -1, -4, w, s, r); p.rot("legR", -0.3f, 0, 0, 0.4f, 0, 0, w, s, r);
                })
                // double-fist hammer: grate flares on impact
                .atk(Atk.SLAM, 11, 4.5f, 0, 120).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 3.0f, 0, -0.5f, 0.6f, 0, 0.3f, w, s, r); p.rot("armR", 3.0f, 0, 0.5f, 0.6f, 0, -0.3f, w, s, r);
                    p.rot("body", 0.4f, 0, 0, -0.6f, 0, 0, w, s, r); p.pos("body", 0, 2, 3, 0, -4, -4, w, s, r);
                    p.scl("grate", 1, 1, 1, 1.15f, 1.15f, 1.5f, w, s, r); p.rot("head", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r);
                })
                .atk(Atk.STOMP, 7, 4f, 0, 140)
                // belches a fireball from its belly grate
                .atk(Atk.SHOOT, 7, 14f, 4f, 70, 0xff6a10, "fire").anim((p, e, w, s, r, age) -> {
                    p.rot("body", -0.35f, 0, 0, 0.25f, 0, 0, w, s, r); p.scl("grate", 1, 1, 1, 1.4f, 1.4f, 2.5f, w, s, r);
                    p.rot("armL", 0.2f, 0, -1.0f, 0.5f, 0, -0.5f, w, s, r); p.rot("armR", 0.2f, 0, 1.0f, 0.5f, 0, 0.5f, w, s, r);
                    p.rot("jaw", -0.2f, 0, 0, -0.7f, 0, 0, w, s, r);
                })
                // vents choking soot from the chimney
                .atk(Atk.GAS, 2, 6f, 0, 260).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.4f, 0, 0, -0.1f, 0, 0, w, s, r); p.scl("smoke", 1, 1, 1, 3f, 4f, 3f, w, s, r); p.scl("body", 1, 1, 1, 1.08f, 0.96f, 1.08f, w, s, r);
                    if (s > 0 && r <= 0) p.add("body", 0, 0, Mth.sin(age * 2f) * 0.05f);
                });
    }

    /** Walking specimen jar: glass tank on spindly brass legs, a one-eyed goo blob inside with tentacles spilling out the lid. */
    static CreatureDef jarWraith() {
        int glass = 0xa8e6e0, goo = 0x58c23a, lid = 0x7a7a80;
        return CreatureDef.of("harley_sawyer", "Dr. Harley Sawyer", "ハーレー・ソーヤー博士").size(1.2f, 2.4f).hp(70).dmg(6).speed(0.27).kbRes(0.4).egg(glass, goo).spawn(1)
                // tentacles curl back over the lid then whip down
                .atk(Atk.SWIPE, 6, 3.4f, 0, 26).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", -0.9f, 0, -0.4f, -2.6f, 0, 0.2f, w, s, r); p.rot("armR", -0.9f, 0, 0.4f, -2.6f, 0, -0.2f, w, s, r);
                    p.rot("body", 0.15f, 0, 0, -0.2f, 0, 0, w, s, r); p.scl("blob", 1, 1, 1, 1.1f, 0.9f, 1.1f, w, s, r);
                })
                // goo spit: blob squishes and fires through the open lid
                .atk(Atk.SHOOT, 5, 13f, 3f, 60, 0x6cff3a, "poison").anim((p, e, w, s, r, age) -> {
                    p.scl("blob", 1, 1, 1, 1.25f, 0.75f, 1.25f, w, s, r); p.rot("lid", -0.6f, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.rot("body", 0.2f, 0, 0, -0.2f, 0, 0, w, s, r); p.scl("head", 1, 1, 1, 0.6f, 1.3f, 1, w, s, r);
                })
                // lid pops, toxic fumes spill out
                .atk(Atk.GAS, 2, 5f, 0, 220, 1, "").anim((p, e, w, s, r, age) -> {
                    p.pos("lid", 0, 2, 0, 0, 6, 0, w, s, r); p.rot("lid", -0.3f, 0, 0.3f, -0.5f, 0, 0.4f, w, s, r);
                    p.scl("blob", 1, 1, 1, 1.2f, 1.2f, 1.2f, w, s, r);
                    if (s > 0 && r <= 0) p.add("lid", 0, Mth.sin(age * 2f) * 0.3f, 0);
                })
                // headbutts with the whole jar
                .atk(Atk.CHARGE, 7, 10f, 4f, 180).anim((p, e, w, s, r, age) -> {
                    p.rot("body", -0.2f, 0, 0, -0.45f, 0, 0, w, s, r); p.rot("armL", 0, 0, 0, 1.2f, 0, -0.3f, w, s, r); p.rot("armR", 0, 0, 0, 1.2f, 0, 0.3f, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(age * 1.6f) * 1.0f; p.g("legL")[0] = q; p.g("legR")[0] = -q; p.g("legL2")[0] = -q; p.g("legR2")[0] = q; }
                });
    }

    /** Wooden marionette that pulls its own strings: control cross floating above its head, ball joints, painted grin. */
    static CreatureDef stringPuppeteer() {
        int wood = 0xc49a6c, coat = 0x3b2a5c;
        return CreatureDef.of("nightmare_prototype", "Nightmare Prototype", "ナイトメア・プロトタイプ").size(0.9f, 2.6f).hp(100).dmg(7).speed(0.3).kbRes(0.3).egg(wood, coat).spawn(1)
                // jerky puppet chop: limp anticipation, then snapped up by the strings
                .atk(Atk.SWIPE, 7, 3.2f, 0, 24).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", -0.3f, 0, 0.1f, 2.4f, 0.5f, -0.3f, w, s, r); p.rot("armL", -0.3f, 0, -0.1f, 0.4f, 0, -0.2f, w, s, r);
                    p.rot("head", 0.5f, 0, 0.6f, -0.2f, 0, -0.3f, w, s, r); p.rot("body", 0.3f, 0, 0.2f, -0.2f, 0.4f, 0, w, s, r);
                    p.pos("body", 0, -2, 0, 0, 1, -3, w, s, r);
                })
                // flings a string from its fingertips that yanks prey in
                .atk(Atk.WHIP, 6, 11f, 3f, 100).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.8f, 0, 0.6f, 1.57f, 0, 0, w, s, r); p.scl("armR", 1, 1, 1, 0.6f, 3.2f, 0.6f, w, s, r);
                    p.rot("cross", 0, 0, -0.4f, 0, 0, 0.3f, w, s, r); p.rot("body", 0.2f, -0.4f, 0, -0.3f, 0.3f, 0, w, s, r);
                })
                // ties the victim up in strings and dances it around
                .atk(Atk.GRAB, 6, 3f, 0, 200, 50, "").anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 2.2f, 0, -0.8f, 1.6f, 0, 0.2f, w, s, r); p.rot("armR", 2.2f, 0, 0.8f, 1.6f, 0, -0.2f, w, s, r);
                    p.rot("head", 0, 0, 0.4f, 0.2f, 0, -0.3f, w, s, r);
                    if (s >= 1 && r <= 0) { float q = Mth.sin(age * 0.7f); p.add("armL", q * 0.3f, 0, 0); p.add("armR", -q * 0.3f, 0, 0); p.add("cross", 0, 0, q * 0.3f); p.add("head", 0, 0, q * 0.2f); }
                })
                // jerks the cross and summons tin crawlers like puppets
                .atk(Atk.SUMMON, 0, 16f, 0, 400, 2, "mini_prototype").anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 3.0f, 0, -0.4f, 2.0f, 0, -0.9f, w, s, r); p.rot("armR", 3.0f, 0, 0.4f, 2.0f, 0, 0.9f, w, s, r);
                    p.pos("cross", 0, 4, 0, 0, -2, 0, w, s, r); p.rot("head", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.8f, 0, 0, w, s, r);
                });
    }

    /** Mutated carnivorous plant: thick stalk, fanged bulb head ringed by petals, thorny vine arms, root feet. */
    static CreatureDef thornBloom() {
        int stalk = 0x3f7a2c, petal = 0xc8326e, pollen = 0xffe14a;
        return CreatureDef.of("kissy_missy", "Kissy Missy", "キッシーミッシー").size(1.4f, 3.2f).hp(110).dmg(8).speed(0.22).kbRes(0.6).egg(stalk, petal).spawn(1)
                // bulb rears back, petals flare, snaps down onto the target
                .atk(Atk.BITE, 9, 3.2f, 0, 26).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.7f, 0, 0, 0.8f, 0, 0, w, s, r); p.rot("jaw", -1.0f, 0, 0, 0f, 0, 0, w, s, r);
                    p.rot("body", 0.3f, 0, 0, -0.6f, 0, 0, w, s, r); p.pos("head", 0, 2, 3, 0, -3, -6, w, s, r);
                    p.rot("pet2", 0, 0, 0.6f, 0, 0, -0.3f, w, s, r); p.rot("pet3", 0, 0, -0.6f, 0, 0, 0.3f, w, s, r);
                })
                .atk(Atk.WHIP, 7, 9f, 2.5f, 80).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.8f, -0.4f, 0.6f, 1.5f, 0.1f, 0, w, s, r); p.scl("armR", 1, 1, 1, 0.8f, 2.6f, 0.8f, w, s, r);
                    p.rot("body", 0.2f, -0.3f, 0, -0.2f, 0.3f, 0, w, s, r); p.rot("head", 0, 0.3f, 0, 0, -0.2f, 0, w, s, r);
                })
                // spits barbed poison seeds
                .atk(Atk.SHOOT, 5, 14f, 4f, 60, 0x8ad13a, "poison").anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.5f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.scl("head", 1, 1, 1, 0.9f, 1.15f, 0.9f, w, s, r); p.rot("body", 0.15f, 0, 0, -0.2f, 0, 0, w, s, r);
                })
                // vines coil the victim and lift it toward the maw
                .atk(Atk.GRAB, 6, 3.5f, 0, 180, 50, "").anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 1.8f, 0, -0.9f, 1.3f, 0.3f, 0.3f, w, s, r); p.rot("armR", 1.8f, 0, 0.9f, 1.3f, -0.3f, -0.3f, w, s, r);
                    p.rot("head", 0.5f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.9f, 0, 0, w, s, r);
                    if (s >= 1 && r <= 0) p.add("jaw", Mth.sin(age * 1.2f) * 0.35f, 0, 0);
                })
                // pollen burst
                .atk(Atk.GAS, 2, 5f, 0, 240, 1, "").anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.6f, 0, 0, -0.6f, 0, 0, w, s, r); p.scl("stamen", 1, 1, 1, 3f, 3f, 3f, w, s, r);
                    p.rot("pet2", 0, 0, 0.3f, 0, 0, 0.9f, w, s, r); p.rot("pet3", 0, 0, -0.3f, 0, 0, -0.9f, w, s, r);
                });
    }

    /** Hostile toadstool: spotted cap with gills, glowing eyes in the shade beneath, stubby limbs. */
    static CreatureDef sporecap() {
        int cap = 0x9a2fb8, spot = 0xf0e6ff;
        return CreatureDef.of("mini_bubba", "Mini Bubba", "ミニ・ババ").size(1.0f, 1.6f).hp(45).dmg(5).speed(0.26).kbRes(0.2).egg(cap, spot).spawn(2)
                // headbutt with the cap
                .atk(Atk.BITE, 5, 2.4f, 0, 22).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.4f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("head", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r);
                    p.pos("body", 0, 0, 2, 0, -1, -4, w, s, r); p.scl("jaw", 1, 1, 1, 1, 2.5f, 1, w, s, r);
                })
                // cap puffs up and releases a spore cloud
                .atk(Atk.GAS, 2, 5f, 0, 200, 1, "").anim((p, e, w, s, r, age) -> {
                    p.scl("head", 0.85f, 0.8f, 0.85f, 1.25f, 1.3f, 1.25f, w, s, r);
                    p.pos("body", 0, -2, 0, 0, 1, 0, w, s, r); p.rot("armL", 0, 0, -0.3f, 0, 0, -1.2f, w, s, r); p.rot("armR", 0, 0, 0.3f, 0, 0, 1.2f, w, s, r);
                    if (s > 0 && r <= 0) p.add("head", 0, age * 0.3f % (2 * P), 0);
                })
                // hops and lands cap-first: shockwave
                .atk(Atk.STOMP, 5, 3.5f, 0, 120).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -3, 0, 0, 0, 0, w, s, r); p.scl("body", 1, 1, 1, 1.2f, 0.8f, 1.2f, w, s, r);
                    p.scl("head", 1, 1, 1, 1.2f, 0.8f, 1.2f, w, s, r); p.rot("armL", 2.5f, 0, -0.3f, 0, 0, -0.8f, w, s, r); p.rot("armR", 2.5f, 0, 0.3f, 0, 0, 0.8f, w, s, r);
                });
    }

    /** Two-headed beast stitched from mismatched hides: one head snarls, the other screeches. */
    static CreatureDef patchworkHydra() {
        int hideA = 0x6b8a3c, hideB = 0xa0603a;
        return CreatureDef.of("nightmare_huggy", "Nightmare Huggy Wuggy", "ナイトメア・ハギーワギー").size(1.8f, 2.6f).hp(160).dmg(9).speed(0.3).kbRes(0.6).egg(hideA, hideB).spawn(1)
                // left head (snarler)
                // right head (screecher), sewn on
                // both heads bite in turn (left first, right follows)
                .atk(Atk.BITE, 9, 3f, 0, 24).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.6f, 0.3f, 0, 0.5f, -0.1f, 0, w, s, r); p.rot("jaw", -1.0f, 0, 0, 0, 0, 0, w, s, r);
                    p.rot("headB", -0.2f, -0.3f, 0, -0.5f, 0.2f, 0, w, s, r); p.rot("jawB", -0.3f, 0, 0, -1.0f, 0, 0, w, s, r);
                    p.pos("neckA", 0, 1, 2, 0, -1, -6, w, s, r); p.pos("neckB", 0, 0, 0, 0, 0, -2, w, s, r);
                    p.pos("body", 0, 0, 2, 0, -1, -3, w, s, r);
                })
                .atk(Atk.SWIPE, 8, 3.4f, 0, 30).anim((p, e, w, s, r, age) -> {
                    p.rot("legL", 1.6f, 0, -0.4f, 0.8f, 0, 0.3f, w, s, r); p.rot("body", -0.25f, 0, -0.15f, 0.1f, 0.3f, 0.05f, w, s, r);
                    p.pos("body", 0, 3, 0, 0, 0, -3, w, s, r); p.rot("head", 0.3f, 0, 0, 0, 0, 0, w, s, r);
                })
                // right head shrieks while the left recoils
                .atk(Atk.SCREAM, 3, 9f, 2f, 240).anim((p, e, w, s, r, age) -> {
                    p.rot("headB", 0.5f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("jawB", -0.5f, 0, 0, -1.3f, 0, 0, w, s, r);
                    p.rot("neckB", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("head", 0, 0, 0, 0.3f, 0.5f, 0.3f, w, s, r);
                    if (s > 0 && r <= 0) p.add("headB", 0, Mth.sin(age * 3f) * 0.2f, 0);
                })
                .atk(Atk.POUNCE, 9, 9f, 4f, 120).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -4, 2, 0, 3, -6, w, s, r); p.rot("body", 0.25f, 0, 0, -0.35f, 0, 0, w, s, r);
                    p.rot("legL", 0.4f, 0, 0, -1.4f, 0, 0, w, s, r); p.rot("legR", 0.4f, 0, 0, -1.4f, 0, 0, w, s, r);
                    p.rot("legL2", -0.4f, 0, 0, 1.2f, 0, 0, w, s, r); p.rot("legR2", -0.4f, 0, 0, 1.2f, 0, 0, w, s, r);
                    p.rot("jaw", 0, 0, 0, -0.9f, 0, 0, w, s, r); p.rot("jawB", 0, 0, 0, -0.9f, 0, 0, w, s, r);
                });
    }

    /** Small legless tin torso that drags itself on two arms; one lamp eye. Summoned by the Sovereign and Puppeteer. */
    static CreatureDef tinCrawler() {
        int tin = 0x9aa3ab, eye = 0xff4a2a;
        return CreatureDef.of("mini_prototype", "Mini Prototype", "ミニ・プロトタイプ").size(0.7f, 0.6f).hp(18).dmg(3).speed(0.36).kbRes(0).egg(tin, eye)
                .atk(Atk.BITE, 3, 1.8f, 0, 20).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.5f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.9f, 0, 0, 0, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -3, w, s, r);
                })
                .atk(Atk.POUNCE, 3, 6f, 2f, 80).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", -0.6f, 0, 0, 1.8f, 0, 0, w, s, r); p.rot("armR", -0.6f, 0, 0, 1.8f, 0, 0, w, s, r);
                    p.rot("body", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, -1, 1, 0, 2, -3, w, s, r);
                });
    }

    private BatchE() {}
}
