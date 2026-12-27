package com.poppy.mod.creature;

import com.poppy.mod.entity.Atk;
import com.poppy.mod.entity.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

import static com.poppy.mod.creature.FKit.*;

/**
 * Batch F – "Safe Haven" toy-town line-up. Original creatures (own designs) filling the chapter-4 / misc slots:
 * dough golem, wind-up tin croc, knitted moth, bath toad, heart beetle, pool-noodle wyrm, sewing-spider matriarch (boss),
 * candy slug, jelly gumdrop, spinning-top jester, plush night owl. See DEV_GUIDE.md.
 */
public final class BatchF {
    public static List<CreatureDef> all() {
        List<CreatureDef> l = new ArrayList<>();
        l.add(kneadKnight()); l.add(doughBlob()); l.add(clockjaw()); l.add(skeinMoth()); l.add(puddleToad()); l.add(heartshell());
        l.add(noodleWyrm()); l.add(bobbinMatriarch()); l.add(slurpSlug()); l.add(gloopGumdrop()); l.add(topsyJester()); l.add(gloamOwl());
        return l;
    }

    // =====================================================================================================
    static CreatureDef kneadKnight() {
        int dough = 0xe9cf98, crust = 0xb8803f, flour = 0xfbf6ea;
        CreatureDef d = CreatureDef.of("doey_the_doughman", "Doey the Doughman", "ドーイ・ザ・ドウマン").size(1.4f, 2.7f).hp(120).dmg(8).speed(0.27).kbRes(0.7).egg(dough, crust).spawn(1);
        row(d, "tooth", "head", 4, -4.5f, 4.5f, 3, -7.4f, 1.8f, 2, 1, -1, flour);
        return d
                // rolling-pin backhand: coil the pin behind the shoulder, whip it across, body follows through
                .atk(Atk.SWIPE, 8, 3.8f, 0, 30).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.7f, -0.9f, 0.5f, 1.1f, 1.3f, -0.2f, w, s, r); p.rot("armL", 0.3f, 0, -0.5f, -0.4f, 0, -0.2f, w, s, r);
                    p.rot("body", 0.15f, -0.6f, 0, -0.25f, 0.75f, 0, w, s, r); p.rot("head", 0.1f, 0.4f, 0, -0.1f, -0.4f, 0, w, s, r);
                    p.rot("legR", -0.3f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("legL", 0.3f, 0, 0, -0.25f, 0, 0, w, s, r);
                    p.scl("body", 1, 1.05f, 1, 1.07f, 0.94f, 1.07f, w, s, r);
                })
                // double-fist knead slam: dough stretches tall, then squashes flat on impact
                .atk(Atk.SLAM, 11, 4.5f, 0, 90).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 3.0f, 0, 0.25f, 0.6f, 0, 0.05f, w, s, r); p.rot("armR", 3.0f, 0, -0.25f, 0.6f, 0, -0.05f, w, s, r);
                    p.rot("body", 0.3f, 0, 0, -0.8f, 0, 0, w, s, r); p.pos("body", 0, 2, 3, 0, -5, -6, w, s, r);
                    p.scl("body", 0.92f, 1.15f, 0.92f, 1.2f, 0.8f, 1.2f, w, s, r); p.rot("jaw", -0.6f, 0, 0, 0.05f, 0, 0, w, s, r);
                    p.rot("head", 0.35f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("legL", 0.2f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("legR", 0.2f, 0, 0, -0.35f, 0, 0, w, s, r);
                })
                // engulf: body spreads wide, arms fold inward to knead the victim into the belly
                .atk(Atk.GRAB, 5, 3f, 0, 160, 50, "").anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 0.6f, 0, -1.3f, 1.5f, 0, 0.55f, w, s, r); p.rot("armR", 0.6f, 0, 1.3f, 1.5f, 0, -0.55f, w, s, r);
                    p.scl("body", 1, 1, 1, 1.25f, 0.95f, 1.3f, w, s, r); p.rot("jaw", -0.9f, 0, 0, -0.3f, 0, 0, w, s, r);
                    p.rot("body", 0.15f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, -1, -4, w, s, r);
                    if (s >= 1 && r <= 0) { float q = Mth.sin(age * 0.6f) * 0.07f; float[] b = p.g("body"); b[6] += q; b[8] += q; b[7] -= q; p.add("armL", q * 2, 0, 0); p.add("armR", -q * 2, 0, 0); }
                })
                // tear a glob from the fist and lob it overhand
                .atk(Atk.SHOOT, 5, 14f, 4f, 60, 0xe9cf98, "slow").anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 3.0f, 0, 0.3f, 0.8f, 0, 0.1f, w, s, r); p.scl("fistR", 1.4f, 1.4f, 1.4f, 0.7f, 0.7f, 0.7f, w, s, r);
                    p.rot("body", 0.25f, 0.3f, 0, -0.3f, -0.2f, 0, w, s, r); p.rot("head", 0.3f, 0, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("armL", -0.5f, 0, -0.4f, 0.6f, 0, -0.2f, w, s, r);
                })
                // Leaven Rise: proofs up to a huge size, then bursts outward in a sticky shockwave
                .custom(9, 4.5f, 0, 140, 22, 6, 14, (m, sp, t) -> {
                    if (t % 4 == 0 && t <= sp.wind()) puff(m, m.position().add(0, 1.5, 0), dust(0xe9cf98, 1.4f), 4, 0.8, 0.01);
                    if (t == sp.wind() + 1) {
                        m.playSound(SoundEvents.SLIME_SQUISH, 2f, 0.4f); ring(m, 3.5, dust(0xf3e0b5, 2f)); ring(m, 2, ParticleTypes.CLOUD);
                        burst(m, sp, 4.5, 1.3f, e -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2)));
                    }
                }, (p, e, w, s, r, age) -> {
                    float sw = 1 + 0.35f * Pose_e(w);
                    p.scl("body", sw, sw * 0.95f, sw, 0.9f, 1.1f, 0.9f, w, s, r); p.rot("armL", 0.2f, 0, -0.7f, 0.3f, 0, -1.6f, w, s, r); p.rot("armR", 0.2f, 0, 0.7f, 0.3f, 0, 1.6f, w, s, r);
                    p.rot("head", -0.2f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -1.0f, 0, 0, w, s, r);
                    if (w > 0 && s <= 0) p.add("body", 0, 0, Mth.sin(age * 2.2f) * 0.04f * w);
                })
                // tear dough chunks from the belly and fling them to the floor
                .atk(Atk.SUMMON, 0, 10f, 0, 400, 2, "mini_doey").anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 0.9f, 0, 0.6f, 1.4f, 0, -1.4f, w, s, r); p.rot("armR", 0.9f, 0, -0.6f, 1.4f, 0, 1.4f, w, s, r);
                    p.rot("body", -0.35f, 0, 0, 0.15f, 0, 0, w, s, r); p.scl("belly", 1, 1, 1, 0.6f, 0.6f, 1, w, s, r); p.rot("jaw", -0.3f, 0, 0, -0.8f, 0, 0, w, s, r);
                });
    }

    static float Pose_e(float x) { return com.poppy.mod.client.Pose.ease(x); }

    static CreatureDef doughBlob() {
        int light = 0xf3e0b5, dark = 0x3b2414;
        CreatureDef d = CreatureDef.of("mini_doey", "Mini Doey", "ミニ・ドーイ").size(0.6f, 0.65f).hp(18).dmg(3).speed(0.31).egg(light, dark);
        row(d, "tooth", "body", 3, -1.6f, 1.6f, 2.9f, -4.7f, 1, 1, 0.5f, -1, 0xfbf6ea);
        return d
                .atk(Atk.POUNCE, 4, 6, 2, 40).anim((p, e, w, s, r, age) -> {
                    p.scl("body", 1.25f, 0.7f, 1.25f, 0.8f, 1.35f, 0.8f, w, s, r); p.pos("body", 0, -1, 0, 0, 2, -3, w, s, r); p.rot("body", 0.2f, 0, 0, -0.5f, 0, 0, w, s, r);
                    p.rot("jaw", 0, 0, 0, -0.8f, 0, 0, w, s, r);
                })
                .atk(Atk.BITE, 3, 1.8f, 0, 20).anim((p, e, w, s, r, age) -> {
                    p.rot("jaw", -0.9f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("body", 0.3f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, 0, 1, 0, 0, -3, w, s, r);
                    p.scl("body", 0.9f, 1.1f, 0.9f, 1.1f, 0.9f, 1.1f, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef clockjaw() {
        int tin = 0x3c8c4c, tinD = 0x2a5e35, brass = 0xd6a62c;
        CreatureDef d = CreatureDef.of("allister_gator", "Allister Gator", "アリスター・ゲイター").size(1.5f, 1.1f).hp(90).dmg(7).speed(0.3).kbRes(0.5).armor(4).egg(tin, brass).spawn(1);
        row(d, "scute", "body", 1, 0, 0, 4.5f, -6, 4, 2, 4, 1, tinD);
        return d
                // snap: snout rears up gaping, then the tin jaw slams shut with a lunge
                .atk(Atk.BITE, 8, 2.8f, 0, 26).anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.55f, 0, 0, -0.15f, 0, 0, w, s, r); p.rot("jaw", -0.95f, 0, 0, 0.05f, 0, 0, w, s, r);
                    p.pos("body", 0, 0, 2, 0, -1, -5, w, s, r); p.rot("body", 0.08f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("tail", 0, 0.4f, 0, 0, -0.5f, 0, w, s, r);
                })
                // death roll: clamp on, then roll the whole tin body over twice while holding the prey
                .custom(4, 2.8f, 0, 180, 10, 30, 12, (m, sp, t) -> {
                    hold(m, sp, t, 2.8, 6, 1f, 0.9, g -> puff(m, g.position().add(0, 0.5, 0), ParticleTypes.CRIT, 8, 0.4, 0.2));
                    if (t == sp.wind() + 1) m.playSound(SoundEvents.IRON_GOLEM_HURT, 1.5f, 0.6f);
                    if (t > sp.wind() && t % 8 == 0) m.playSound(SoundEvents.CHAIN_PLACE, 1.5f, 0.5f);
                }, (p, e, w, s, r, age) -> {
                    p.rot("jaw", -0.9f, 0, 0, -0.05f, 0, 0, w, s, r); p.rot("head", 0.4f, 0, 0, 0, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, -2, -3, w, s, r);
                    if (s > 0 && r <= 0) { p.add("body", 0, 0, Pose_e(s) * P * 4); p.add("tail", 0, Mth.sin(age * 0.8f) * 0.5f, 0); p.g("keyStem")[1] += age * 0.9f; }
                })
                // wind-up rush: key cranks frantically, then it scuttles in a straight line
                .atk(Atk.CHARGE, 9, 12f, 4f, 160).anim((p, e, w, s, r, age) -> {
                    if (s <= 0 && r <= 0) { p.g("keyStem")[1] += age * 1.6f * w; p.add("body", 0, 0, Mth.sin(age * 1.8f) * 0.06f * w); }
                    p.pos("body", 0, -2, 2, 0, -1, -2, w, s, r); p.rot("head", 0.15f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -0.6f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(age * 2.2f) * 1.0f; p.g("legL")[0] = q; p.g("legR2")[0] = q; p.g("legR")[0] = -q; p.g("legL2")[0] = -q; p.add("tail", 0, Mth.sin(age * 1.1f) * 0.6f, 0); }
                })
                // spring bolt: jaw cranks wide, spring pops, a brass bolt is spat out
                .atk(Atk.SHOOT, 5, 14f, 4f, 70, 0xffd040, "").anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.5f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("jaw", -1.0f, 0, 0, -0.4f, 0, 0, w, s, r);
                    p.scl("keyBow", 1, 1, 1, 1.4f, 1.4f, 1.4f, w, s, r); p.pos("body", 0, 0, 1.5f, 0, 0, -1, w, s, r);
                })
                // tail sweep: pivot on the front legs and scythe the tail all the way round
                .custom(6, 3.5f, 0, 70, 12, 4, 10, (m, sp, t) -> {
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.6f); burst(m, sp, 3.5, 1.2f, null); ring(m, 2.5, ParticleTypes.SWEEP_ATTACK); }
                }, (p, e, w, s, r, age) -> {
                    p.rot("body", 0, 0.6f, 0, 0, -2.6f, 0, w, s, r); p.rot("tail", 0, -0.5f, 0, 0, 0.9f, 0, w, s, r); p.rot("tail2", 0, -0.4f, 0, 0, 0.7f, 0, w, s, r);
                    p.rot("head", 0, -0.3f, 0, 0, 0.3f, 0, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef skeinMoth() {
        int yarn = 0x7d4fb5, stitch = 0xe8d24a, spot = 0xf2a83a;
        CreatureDef d = CreatureDef.of("mini_yarnaby", "Mini Yarnaby", "ミニ・ヤーナビー").size(1.0f, 1.9f).hp(60).dmg(6).speed(0.32).egg(yarn, spot).spawn(1);
        row(d, "stitch", "head", 3, -2, 2, 1.5f, -4.15f, 0.6f, 2, 0.4f, 0, stitch);
        return d
                // thread lash: needle arm cocks high, wings flare, a stretched thread cracks forward
                .atk(Atk.WHIP, 6, 9f, 2f, 60).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.8f, 0.3f, 0.4f, 1.6f, -0.2f, 0, w, s, r); p.scl("armR", 1, 1, 1, 1, 2.6f, 1, w, s, r);
                    p.rot("body", 0.25f, -0.4f, 0, -0.4f, 0.3f, 0, w, s, r); p.rot("wingL", 0, 0.7f, 0, 0, -0.3f, 0, w, s, r); p.rot("wingR", 0, -0.7f, 0, 0, 0.3f, 0, w, s, r);
                    p.rot("antL", -0.4f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("antR", -0.4f, 0, 0, 0.6f, 0, 0, w, s, r);
                })
                // yarn ball: four hands roll a ball in front of the chest, then bowl it
                .atk(Atk.SHOOT, 4, 14f, 3f, 50, 0xb07ad8, "slow").anim((p, e, w, s, r, age) -> {
                    float q = Mth.sin(age * 0.9f) * 0.25f * (s <= 0 ? w : 0);
                    p.rot("armL", 1.2f + q, 0, 0.5f, 1.4f, 0, -0.2f, w, s, r); p.rot("armR", 1.2f - q, 0, -0.5f, 1.8f, 0, 0.1f, w, s, r);
                    p.rot("armL2", 1.0f - q, 0, 0.6f, 0.4f, 0, -0.3f, w, s, r); p.rot("armR2", 1.0f + q, 0, -0.6f, 1.6f, 0, 0, w, s, r);
                    p.rot("body", 0.2f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0, -0.1f, 0, 0, w, s, r);
                })
                // cocoon spin: whirls on the spot spooling thread round everything nearby
                .custom(6, 3.5f, 0, 160, 14, 24, 12, (m, sp, t) -> {
                    int hit = sp.wind() + 1;
                    if (t == hit) { m.playSound(SoundEvents.WOOL_PLACE, 2f, 0.6f); for (LivingEntity e : Fx.foes(m, m.position(), 3.5)) m.hitOnce.add(e.getId()); }
                    if (t >= hit && t < hit + sp.strike()) {
                        double a = t * 0.7; puff(m, m.position().add(Math.cos(a) * 1.5, 1 + Math.sin(t * 0.3) * 0.5, Math.sin(a) * 1.5), dust(0xf1e6cc, 1.2f), 3, 0.1, 0);
                        if ((t - hit) % 4 == 0) for (int id : List.copyOf(m.hitOnce)) if (m.level().getEntity(id) instanceof LivingEntity g && g.isAlive()) {
                            Fx.hit(m, g, sp.dmg() * 0.25f, 0, Vec3.ZERO); g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3)); g.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
                            g.setDeltaMovement(m.position().subtract(g.position()).scale(0.12)); g.hurtMarked = true; }
                    }
                }, (p, e, w, s, r, age) -> {
                    p.rot("armL", 0.2f, 0, -1.2f, 0.1f, 0, -1.5f, w, s, r); p.rot("armR", 0.2f, 0, 1.2f, 0.1f, 0, 1.5f, w, s, r);
                    p.rot("wingL", 0, -0.9f, 0, 0, -1.3f, 0, w, s, r); p.rot("wingR", 0, 0.9f, 0, 0, 1.3f, 0, w, s, r); p.rot("body", 0.15f, 0, 0, 0, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) p.add("body", 0, Pose_e(s) * P * 6, 0);
                })
                // dust flutter: rises on beating wings and showers a blinding lint cloud
                .custom(3, 5f, 0, 180, 12, 10, 10, (m, sp, t) -> {
                    int hit = sp.wind() + 1;
                    if (t == hit) { m.playSound(SoundEvents.PHANTOM_FLAP, 2f, 0.8f); cloud(m, front(m, 1.5, 0), 0xd9c4f0, 3f, 100,
                            new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1)); }
                    if (t >= hit && t < hit + sp.strike()) for (LivingEntity e : Fx.foes(m, m.position(), 4)) { Vec3 d2 = e.position().subtract(m.position()).normalize().scale(0.15); e.push(d2.x, 0.02, d2.z); e.hurtMarked = true; if (t == hit) Fx.hit(m, e, sp.dmg(), 0, Vec3.ZERO); }
                }, (p, e, w, s, r, age) -> {
                    float f = Mth.sin(age * 2.6f) * 0.9f * (r > 0 ? 1 - r : Math.max(w, s));
                    p.add("wingL", 0, f, 0); p.add("wingR", 0, -f, 0); p.add("wingL2", 0, f * 0.8f, 0); p.add("wingR2", 0, -f * 0.8f, 0);
                    p.pos("body", 0, 2, 0, 0, 5, 0, w, s, r); p.pos("legL", 0, 2, 0, 0, 5, 0, w, s, r); p.pos("legR", 0, 2, 0, 0, 5, 0, w, s, r);
                    p.rot("legL", 0.3f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("legR", 0.3f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("head", 0.2f, 0, 0, -0.3f, 0, 0, w, s, r);
                })
                // needle prick: draw back, stab the knitting needle straight in
                .atk(Atk.SWIPE, 6, 2.5f, 0, 24).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 0.6f, 0, 0.3f, 1.65f, 0, 0, w, s, r); p.pos("armR", 0, 0, 3, 0, 0, -3, w, s, r);
                    p.rot("body", 0.2f, 0.3f, 0, -0.3f, -0.2f, 0, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -3, w, s, r);
                    p.rot("legR", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("legL", 0.3f, 0, 0, -0.4f, 0, 0, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef puddleToad() {
        int rub = 0x36b39a, spot = 0xf2d23c, belly = 0xf6eecb, mouth = 0x7a1c2c, tongue = 0xff5d7a;
        return CreatureDef.of("icky_licky", "Icky Licky", "イッキー・リッキー").size(1.2f, 1.1f).hp(70).dmg(6).speed(0.28).egg(rub, spot).spawn(2)
                // tongue snare: head tilts up, mouth flies open, tongue shoots out 9x and drags the prey in
                .atk(Atk.WHIP, 6, 8f, 2f, 70).anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.35f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("jaw", -0.4f, 0, 0, -0.55f, 0, 0, w, s, r);
                    p.scl("tongue", 1, 1, 1, 1, 1, 9f, w, s, r); p.pos("body", 0, -1, 1, 0, 0, -2, w, s, r);
                    p.scl("throat", 1.2f, 1.3f, 1.2f, 1, 1, 1, w, s, r);
                })
                // belly flop: crouch deep, spring up stretched, land splayed
                .atk(Atk.POUNCE, 8, 7f, 2f, 80).anim((p, e, w, s, r, age) -> {
                    p.scl("body", 1.15f, 0.8f, 1.1f, 0.9f, 1.15f, 1.1f, w, s, r); p.pos("body", 0, -2.5f, 0, 0, 3, -4, w, s, r);
                    p.rot("body", 0.15f, 0, 0, 0.45f, 0, 0, w, s, r); p.rot("legL", -0.7f, 0, 0, 1.3f, 0, 0, w, s, r); p.rot("legR", -0.7f, 0, 0, 1.3f, 0, 0, w, s, r);
                    p.rot("armL", 0.6f, 0, -0.3f, -0.8f, 0, -0.9f, w, s, r); p.rot("armR", 0.6f, 0, 0.3f, -0.8f, 0, 0.9f, w, s, r);
                })
                // croak quake: throat sac balloons, then a booming croak rings out
                .custom(5, 4.5f, 0, 140, 16, 6, 12, (m, sp, t) -> {
                    if (t == sp.wind() + 1) {
                        m.playSound(SoundEvents.FROG_AMBIENT, 3f, 0.4f); ring(m, 3, ParticleTypes.SPLASH); ring(m, 1.5, ParticleTypes.BUBBLE_POP);
                        burst(m, sp, 4.5, 1.4f, e -> { e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1)); });
                    }
                }, (p, e, w, s, r, age) -> {
                    p.scl("throat", 2.2f, 2.4f, 2.0f, 1, 1, 1, w, s, r); p.pos("throat", 0, -1, -1.5f, 0, 0, 0, w, s, r);
                    p.rot("head", 0.4f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r);
                    p.scl("body", 1.08f, 1.08f, 1.08f, 1.15f, 0.9f, 1.15f, w, s, r); p.pos("body", 0, 1, 0, 0, -1.5f, 0, w, s, r);
                    if (s > 0 && r <= 0) p.add("body", 0, 0, Mth.sin(age * 3f) * 0.06f);
                })
                .atk(Atk.BITE, 7, 2.2f, 0, 24).anim((p, e, w, s, r, age) -> {
                    p.rot("jaw", -0.8f, 0, 0, 0.05f, 0, 0, w, s, r); p.rot("head", 0.45f, 0, 0, -0.2f, 0, 0, w, s, r);
                    p.pos("body", 0, 0, 2, 0, 0, -5, w, s, r); p.scl("tongue", 1, 1, 1, 1, 1, 2f, w, s, r);
                })
                // bubble spit: cheeks puff, a soapy bubble pops out
                .atk(Atk.SHOOT, 4, 12f, 3f, 55, 0x9fe6ff, "slow").anim((p, e, w, s, r, age) -> {
                    p.scl("head", 1.15f, 1.1f, 1, 0.95f, 0.95f, 1.05f, w, s, r); p.rot("head", 0.2f, 0, 0, 0.35f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.35f, 0, 0, w, s, r);
                    p.scl("throat", 1.5f, 1.6f, 1.5f, 0.9f, 0.9f, 0.9f, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef heartshell() {
        int shell = 0xd8336b, heart = 0xffc0d6, under = 0x2b1a24, horn = 0xf5d0dc;
        CreatureDef d = CreatureDef.of("mini_kissy", "Mini Kissy", "ミニ・キッシー").size(1.0f, 0.9f).hp(45).dmg(5).speed(0.33).armor(5).egg(shell, heart).spawn(2);
        float[] zs = {-4, 1, 6};
        return d
                // horn toss: dip the horn under the foe and flick it skyward
                .custom(6, 2.5f, 0, 60, 10, 4, 12, (m, sp, t) -> {
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.SHIELD_BLOCK, 1.5f, 1.2f);
                        for (LivingEntity e : Fx.arc(m, 2.5, 0.3)) { Fx.hit(m, e, sp.dmg(), 0.5f, Fx.flat(m)); e.setDeltaMovement(e.getDeltaMovement().add(0, 0.85, 0)); e.hurtMarked = true; puff(m, e.position(), ParticleTypes.HEART, 3, 0.3, 0); } }
                }, (p, e, w, s, r, age) -> {
                    p.rot("head", -0.5f, 0, 0, 0.8f, 0, 0, w, s, r); p.rot("body", -0.15f, 0, 0, 0.35f, 0, 0, w, s, r); p.pos("body", 0, -1.5f, 1, 0, 1, -3, w, s, r);
                    p.rot("legL", -0.4f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("legR", -0.4f, 0, 0, 0.5f, 0, 0, w, s, r);
                })
                // swoon dive: shell halves pop open, wings blur, it dives in
                .atk(Atk.POUNCE, 6, 7f, 2f, 70).anim((p, e, w, s, r, age) -> {
                    p.rot("elytraL", 0.4f, 0, -0.9f, 0.5f, 0, -1.1f, w, s, r); p.rot("elytraR", 0.4f, 0, 0.9f, 0.5f, 0, 1.1f, w, s, r);
                    float f = (r > 0 ? 1 - r : Math.max(w, s)) * Mth.sin(age * 3f) * 0.6f;
                    p.rot("wingL", 0.2f, 0.6f, -0.3f, 0.2f, 0.9f, -0.2f, w, s, r); p.rot("wingR", 0.2f, -0.6f, 0.3f, 0.2f, -0.9f, 0.2f, w, s, r);
                    p.add("wingL", 0, 0, f); p.add("wingR", 0, 0, -f); p.rot("body", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, 1, 0, 0, 4, -2, w, s, r);
                })
                // heart pulse: shell spreads, body throbs and a lovesick aura dizzies everything around
                .custom(3, 4f, 0, 150, 16, 4, 10, (m, sp, t) -> {
                    if (t < sp.wind() && t % 4 == 0) puff(m, m.position().add(0, 1, 0), ParticleTypes.HEART, 1, 0.4, 0);
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 3f, 0.6f); ring(m, 3, dust(0xff7aa8, 1.6f));
                        burst(m, sp, 4, 0.3f, e -> { e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140, 0)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1)); }); }
                }, (p, e, w, s, r, age) -> {
                    p.rot("elytraL", 0, 0, -0.6f, 0.2f, 0, -0.9f, w, s, r); p.rot("elytraR", 0, 0, 0.6f, 0.2f, 0, 0.9f, w, s, r);
                    float pulse = 1 + Mth.sin(age * 1.4f) * 0.08f * w;
                    p.scl("body", pulse, pulse, pulse, 1.2f, 1.2f, 1.2f, w, s, r); p.scl("hornHeart", 1.3f, 1.3f, 1.3f, 2f, 2f, 2f, w, s, r); p.rot("head", 0.3f, 0, 0, 0.5f, 0, 0, w, s, r);
                })
                // shell ram: elytra clamp shut, head tucks low, six legs blur
                .atk(Atk.CHARGE, 7, 10f, 3f, 120).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.3f, 0, 0, -0.4f, 0, 0, w, s, r); p.pos("body", 0, -1, 1.5f, 0, -1, -1, w, s, r);
                    if (w > 0 && s <= 0) p.add("body", 0, 0, Mth.sin(age * 2f) * 0.05f);
                    if (s > 0 && r <= 0) { float q = Mth.sin(age * 2.6f) * 1.1f; p.g("legL")[0] = q; p.g("legR2")[0] = q; p.g("legL3")[0] = q; p.g("legR")[0] = -q; p.g("legL2")[0] = -q; p.g("legR3")[0] = -q; }
                })
                // pincer nip: pincers spread, then scissor shut
                .atk(Atk.BITE, 5, 1.8f, 0, 20).anim((p, e, w, s, r, age) -> {
                    p.rot("pinchL", 0, 0.7f, 0, 0, -0.35f, 0, w, s, r); p.rot("pinchR", 0, -0.7f, 0, 0, 0.35f, 0, w, s, r);
                    p.rot("head", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r); p.pos("body", 0, 0, 1, 0, 0, -3, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef noodleWyrm() {
        int lime = 0x8fe03a, mag = 0xe03aa8;
        return CreatureDef.of("nightmare_pj", "Nightmare PJ", "ナイトメアPJ").size(1.0f, 1.6f).hp(75).dmg(7).speed(0.3).egg(lime, mag).spawn(1)
                // noodle lash: rears back coiled, then the foam neck stretches out like a whip
                .atk(Atk.WHIP, 7, 8f, 2f, 60).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.6f, 0, 0, -1.0f, 0, 0, w, s, r); p.scl("body", 1, 0.85f, 1, 0.9f, 1.7f, 0.9f, w, s, r);
                    p.rot("head", 0.4f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("jaw", -0.3f, 0, 0, -0.6f, 0, 0, w, s, r);
                    p.rot("seg0", 0, 0.4f, 0, 0, -0.3f, 0, w, s, r); p.rot("seg1", 0, -0.5f, 0, 0, 0.4f, 0, w, s, r);
                })
                // coil crush: lunges, wraps its foam body round the prey and squeezes
                .custom(4, 3f, 0, 170, 12, 40, 10, (m, sp, t) -> {
                    hold(m, sp, t, 3, 8, 1f, 0.6, g -> { g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3)); m.playSound(SoundEvents.SLIME_SQUISH_SMALL, 1.5f, 0.5f); });
                }, (p, e, w, s, r, age) -> {
                    p.rot("body", 0.3f, 0, 0, -0.7f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("jaw", -0.6f, 0, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("seg0", 0, 0, 0, 0, 1.2f, 0, w, s, r); p.rot("seg1", 0, 0, 0, 0, 1.2f, 0, w, s, r); p.rot("seg2", 0, 0, 0, 0, 1.2f, 0, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(age * 0.7f); p.add("body", 0, q * 0.25f, 0); float[] b = p.g("body"); b[6] += q * 0.06f; b[8] += q * 0.06f; }
                })
                // fang strike: cobra-style rear, hood flares, explosive lunge
                .atk(Atk.BITE, 8, 2.6f, 0, 24).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.5f, 0, 0, -0.8f, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, -1, -6, w, s, r);
                    p.rot("head", 0.5f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("jaw", -1.0f, 0, 0, 0.05f, 0, 0, w, s, r);
                    p.rot("hoodL", 0, 0, -0.6f, 0, 0, -0.3f, w, s, r); p.rot("hoodR", 0, 0, 0.6f, 0, 0, 0.3f, w, s, r);
                })
                // rattle sweep: rattle buzzes, then the whole noodle body spins round, tail first
                .custom(6, 3.5f, 0, 90, 12, 8, 10, (m, sp, t) -> {
                    if (t < sp.wind() && t % 3 == 0) m.playSound(SoundEvents.ARMOR_EQUIP_CHAIN, 1f, 1.8f);
                    if (t == sp.wind() + 2) { m.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.7f); burst(m, sp, 3.5, 1.1f, null); ring(m, 2.5, ParticleTypes.SWEEP_ATTACK); }
                }, (p, e, w, s, r, age) -> {
                    if (w > 0 && s <= 0) p.add("rattle", 0, 0, Mth.sin(age * 4f) * 0.6f);
                    p.rot("seg0", 0, 0, 0, 0, 0.6f, 0, w, s, r); p.rot("seg1", 0, 0, 0, 0, 0.5f, 0, w, s, r);
                    if (s > 0 && r <= 0) { p.add("body", 0, Pose_e(s) * P * 2, 0); p.add("seg0", 0, Pose_e(s) * P * 2, 0); }
                    p.rot("body", 0.2f, 0, 0, 0.1f, 0, 0, w, s, r);
                })
                // foam spit: hood flares, head pulls back, venomous foam fired
                .atk(Atk.SHOOT, 4, 12f, 3f, 60, 0xe03aa8, "poison").anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.5f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("jaw", -0.5f, 0, 0, -0.8f, 0, 0, w, s, r); p.rot("body", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r);
                    p.rot("hoodL", 0, 0, -0.7f, 0, 0, -0.5f, w, s, r); p.rot("hoodR", 0, 0, 0.7f, 0, 0, 0.5f, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef bobbinMatriarch() {
        int thread = 0xb3122e, cushion = 0xc8223a, steel = 0xc9ccd6;
        CreatureDef d = CreatureDef.of("yarnaby", "Yarnaby", "ヤーナビー").size(2.6f, 2.4f).hp(550).dmg(12).speed(0.3).kbRes(0.95).armor(6).egg(cushion, steel).boss();
        float[] zs = {-6, -2, 2, 6};
        return d
                // pin impale: rears up on the back legs, front needles raised high, then drives them down
                .custom(14, 4.5f, 0, 70, 18, 4, 16, (m, sp, t) -> {
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.TRIDENT_HIT, 2f, 0.6f);
                        for (LivingEntity e : Fx.arc(m, 4.5, 0.3)) { Fx.hit(m, e, sp.dmg(), 0.4f, Fx.flat(m)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2)); puff(m, e.position().add(0, 1, 0), ParticleTypes.CRIT, 12, 0.4, 0.3); } }
                }, (p, e, w, s, r, age) -> {
                    p.rot("body", 0.45f, 0, 0, -0.25f, 0, 0, w, s, r); p.pos("body", 0, 3, 2, 0, -2, -5, w, s, r);
                    p.rot("legL", 0, 0.5f, -1.3f, 0, 0.3f, -0.1f, w, s, r); p.rot("legR", 0, -0.5f, 1.3f, 0, -0.3f, 0.1f, w, s, r);
                    p.rot("legL2", 0, 0.2f, -0.8f, 0, 0, 0, w, s, r); p.rot("legR2", 0, -0.2f, 0.8f, 0, 0, 0, w, s, r);
                    p.rot("spool", -0.3f, 0, 0, 0.2f, 0, 0, w, s, r);
                })
                // snip: the scissor-blade mandibles gape, then shear shut
                .atk(Atk.BITE, 10, 3f, 0, 30).anim((p, e, w, s, r, age) -> {
                    p.rot("bladeL", 0, 0.7f, 0, 0, -0.25f, 0, w, s, r); p.rot("bladeR", 0, -0.7f, 0, 0, 0.25f, 0, w, s, r);
                    p.rot("head", 0.3f, 0, 0, -0.25f, 0, 0, w, s, r); p.pos("body", 0, 1, 2, 0, -1, -5, w, s, r); p.rot("body", 0.15f, 0, 0, -0.15f, 0, 0, w, s, r);
                })
                // needle rain: tilts the spool skyward, pins quiver, then fires a spread of steel needles
                .custom(6, 16f, 4f, 110, 16, 2, 12, (m, sp, t) -> {
                    if (t < sp.wind() && t % 4 == 0) m.playSound(SoundEvents.CHAIN_STEP, 1.5f, 1.5f);
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.ARROW_SHOOT, 2f, 0.6f); fan(m, sp.dmg(), 5, 0.18f, 0xc9ccd6, ""); }
                }, (p, e, w, s, r, age) -> {
                    p.rot("body", 0.3f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("spool", -0.5f, 0, 0, 0.3f, 0, 0, w, s, r);
                    for (int i = 0; i < 4; i++) { if (w > 0 && s <= 0) p.add("pin" + i, Mth.sin(age * 3f + i) * 0.25f * w, 0, Mth.cos(age * 3f + i) * 0.25f * w); p.rot("pin" + i, 0, 0, 0, -0.6f, 0, 0, w, s, r); }
                })
                // thread snare: the spool whirs and a loose thread lashes out to reel prey in
                .atk(Atk.WHIP, 8, 10f, 3f, 80).anim((p, e, w, s, r, age) -> {
                    if (w > 0 && r <= 0) p.add("spool", 0, 0, age * 0.8f);
                    p.rot("thread", 0.5f, 0, 0, 2.6f, 0, 0, w, s, r); p.scl("thread", 1, 1, 1, 1.5f, 5f, 1.5f, w, s, r);
                    p.rot("body", -0.15f, 0, 0, 0.15f, 0, 0, w, s, r);
                })
                // brood call: whole body shudders, spool spins, knitted moths hatch around her
                .atk(Atk.SUMMON, 0, 14f, 0, 500, 2, "mini_yarnaby").anim((p, e, w, s, r, age) -> {
                    float sh = (r > 0 ? 1 - r : w) * 0.06f; p.add("body", Mth.sin(age * 3f) * sh, 0, Mth.cos(age * 2.7f) * sh);
                    p.rot("spool", 0, 0, 0, 0, 0, 1.5f, w, s, r); p.rot("head", 0.4f, 0, 0, -0.2f, 0, 0, w, s, r);
                    p.rot("bladeL", 0, 0.6f, 0, 0, 0.6f, 0, w, s, r); p.rot("bladeR", 0, -0.6f, 0, 0, -0.6f, 0, w, s, r);
                })
                // spool quake: all eight needles lift, then she drops her full weight
                .atk(Atk.STOMP, 10, 5f, 0, 120).anim((p, e, w, s, r, age) -> {
                    for (String sfx : new String[]{"", "2", "3", "4"}) { p.rot("legL" + sfx, 0, 0, -0.5f, 0, 0, 0.15f, w, s, r); p.rot("legR" + sfx, 0, 0, 0.5f, 0, 0, -0.15f, w, s, r); }
                    p.pos("body", 0, 4, 0, 0, -4, 0, w, s, r); p.scl("body", 1, 1.05f, 1, 1.08f, 0.92f, 1.08f, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef slurpSlug() {
        int red = 0xe8304a, white = 0xfaf4f4, mouth = 0x4a0a1a, tongue = 0x9b4cff;
        int[] spr = {0xffe14a, 0x3ac8e0, 0x8fe03a, 0xff9a2e, 0xffffff};
        CreatureDef d = CreatureDef.of("bubby_chumz", "Bubby Chumz", "バビー・チャムズ").size(1.0f, 1.2f).hp(55).dmg(5).speed(0.22).egg(red, white).spawn(2);
        return d
                // long lick: head drops, mouth gapes, tongue unrolls ten-fold
                .atk(Atk.WHIP, 5, 7f, 1.5f, 50).anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.3f, 0, 0, -0.15f, 0, 0, w, s, r); p.rot("jaw", -0.5f, 0, 0, -0.2f, 0, 0, w, s, r);
                    p.scl("tongue", 1, 1, 1, 1, 1, 10f, w, s, r); p.pos("body", 0, 0, 1.5f, 0, 0, -2, w, s, r);
                    p.rot("stalkL", -0.3f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("stalkR", -0.3f, 0, 0, 0.5f, 0, 0, w, s, r);
                })
                // syrup spill: body heaves and gushes a sticky pool that glues feet in place
                .custom(2, 5f, 0, 160, 16, 10, 12, (m, sp, t) -> {
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.HONEY_BLOCK_SLIDE, 2f, 0.5f);
                        cloud(m, front(m, 1.8, 0), 0xd98a1a, 3.2f, 160, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3), new MobEffectInstance(MobEffects.JUMP, 60, 128));
                        for (LivingEntity e : Fx.arc(m, 3, 0.2)) Fx.hit(m, e, sp.dmg(), 0, Vec3.ZERO); }
                    if (t > sp.wind() && t <= sp.wind() + sp.strike()) puff(m, front(m, 1.2, 0.6), dust(0xd98a1a, 1.5f), 6, 0.3, 0.05);
                }, (p, e, w, s, r, age) -> {
                    float hv = (s <= 0 && r <= 0) ? Mth.sin(age * 1.5f) * 0.08f * w : 0;
                    p.scl("body", 1 + hv, 1.1f - hv, 1, 0.9f, 0.9f, 1.15f, w, s, r); p.rot("head", -0.3f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -1.0f, 0, 0, w, s, r);
                    p.rot("stalkL", 0.2f, 0, -0.3f, -0.4f, 0, -0.5f, w, s, r); p.rot("stalkR", 0.2f, 0, 0.3f, -0.4f, 0, 0.5f, w, s, r);
                })
                .atk(Atk.BITE, 6, 2f, 0, 24).anim((p, e, w, s, r, age) -> {
                    p.rot("jaw", -0.9f, 0, 0, 0.05f, 0, 0, w, s, r); p.rot("head", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -4, w, s, r);
                    p.scl("body", 0.95f, 1.05f, 0.9f, 1, 0.95f, 1.15f, w, s, r);
                })
                // gumball spit
                .atk(Atk.SHOOT, 4, 12f, 3f, 60, 0x6ad1ff, "slow").anim((p, e, w, s, r, age) -> {
                    p.scl("head", 1.15f, 1.15f, 1, 0.95f, 0.95f, 1.1f, w, s, r); p.rot("head", 0.3f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r);
                })
                // sugar slam: rears its front half up high, then crashes down
                .atk(Atk.SLAM, 7, 3f, 0, 80).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.9f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, 2, 2, 0, -1, -3, w, s, r);
                    p.scl("body", 0.9f, 1.15f, 0.9f, 1.2f, 0.85f, 1.1f, w, s, r); p.rot("head", -0.3f, 0, 0, 0.2f, 0, 0, w, s, r); p.rot("jaw", -0.4f, 0, 0, 0, 0, 0, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef gloopGumdrop() {
        int jelly = 0x6fd14a, gut = 0xb0235a, tooth = 0xf2efe0;
        CreatureDef d = CreatureDef.of("mini_doughman", "Mini Doughman", "ミニ・ドウマン").size(1.1f, 1.2f).hp(60).dmg(6).speed(0.3).egg(jelly, gut).spawn(2);
        row(d, "tooth", "jaw", 4, -3.5f, 3.5f, 0, -0.9f, 1.5f, 1.5f, 0.4f, -1, tooth);
        return d
                // splat pounce: squash low, stretch tall mid-air, splat open-mouthed
                .atk(Atk.POUNCE, 7, 7f, 2f, 60).anim((p, e, w, s, r, age) -> {
                    p.scl("body", 1.25f, 0.7f, 1.25f, 0.85f, 1.3f, 0.85f, w, s, r); p.pos("body", 0, -1, 0, 0, 2, -3, w, s, r);
                    p.rot("body", 0.2f, 0, 0, -0.45f, 0, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -1.0f, 0, 0, w, s, r);
                    p.rot("armL", 0, 0, -0.4f, 2.6f, 0, -0.3f, w, s, r); p.rot("armR", 0, 0, 0.4f, 2.6f, 0, 0.3f, w, s, r);
                })
                // gut spew: bloats, heaves and retches a toxic green-pink stream
                .custom(3, 5f, 0, 160, 14, 12, 10, (m, sp, t) -> {
                    int hit = sp.wind() + 1;
                    if (t == hit) { m.playSound(SoundEvents.PLAYER_BURP, 2f, 0.4f);
                        cloud(m, front(m, 2.2, 0), 0x6fd14a, 3f, 140, new MobEffectInstance(MobEffects.POISON, 80, 0), new MobEffectInstance(MobEffects.CONFUSION, 120, 0), new MobEffectInstance(MobEffects.HUNGER, 120, 1)); }
                    if (t >= hit && t < hit + sp.strike()) {
                        Vec3 o = m.getEyePosition().add(Fx.flat(m).scale(0.8));
                        puff(m, o.add(Fx.flat(m).scale((t - hit) * 0.2)), dust(t % 2 == 0 ? 0x6fd14a : 0xff6fa0, 1.6f), 6, 0.25, 0.05);
                        if ((t - hit) % 4 == 0) for (LivingEntity e : Fx.arc(m, 3.5, 0.5)) Fx.hit(m, e, sp.dmg(), 0.2f, Fx.flat(m));
                    }
                }, (p, e, w, s, r, age) -> {
                    p.scl("body", 1.18f, 1.12f, 1.18f, 0.92f, 1.0f, 0.95f, w, s, r); p.rot("body", 0.25f, 0, 0, -0.35f, 0, 0, w, s, r);
                    p.rot("jaw", -0.3f, 0, 0, -1.2f, 0, 0, w, s, r); p.pos("jaw", 0, 0, 0, 0, -1.5f, -0.5f, w, s, r);
                    if (s > 0 && r <= 0) { p.add("body", Mth.sin(age * 2.2f) * 0.08f, 0, 0); p.g("body")[7] += Mth.sin(age * 2.2f) * 0.05f; }
                })
                // glob shot: contracts, then squirts a poisonous glob
                .atk(Atk.SHOOT, 4, 12f, 3f, 50, 0x6fd14a, "poison").anim((p, e, w, s, r, age) -> {
                    p.scl("body", 0.9f, 1.1f, 0.9f, 1.1f, 0.9f, 1.1f, w, s, r); p.rot("jaw", 0, 0, 0, -0.8f, 0, 0, w, s, r); p.rot("body", 0.2f, 0, 0, -0.2f, 0, 0, w, s, r);
                })
                // engulf bite: whole face surges forward and gulps
                .atk(Atk.BITE, 7, 2.2f, 0, 22).anim((p, e, w, s, r, age) -> {
                    p.rot("jaw", -0.9f, 0, 0, 0.05f, 0, 0, w, s, r); p.scl("head", 1.1f, 1.3f, 1, 1.25f, 1.1f, 1, w, s, r);
                    p.pos("body", 0, 0, 2, 0, 0, -5, w, s, r); p.rot("body", 0.25f, 0, 0, -0.35f, 0, 0, w, s, r); p.scl("body", 1, 1, 1, 1.05f, 0.92f, 1.2f, w, s, r);
                })
                // jiggle burst: wobbles violently, then pops outward in a slimy shock ring
                .custom(5, 3.5f, 0, 110, 16, 4, 12, (m, sp, t) -> {
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.SLIME_SQUISH, 2f, 0.5f); ring(m, 2.5, ParticleTypes.ITEM_SLIME); burst(m, sp, 3.5, 1.5f, null); }
                }, (p, e, w, s, r, age) -> {
                    float j = (s <= 0 && r <= 0) ? Mth.sin(age * 3.3f) * 0.15f * w : 0;
                    p.scl("body", 1 + j, 1 - j, 1 + j, 1.35f, 0.75f, 1.35f, w, s, r); p.rot("jaw", 0, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.rot("armL", 0, 0, -0.3f, 0, 0, -1.4f, w, s, r); p.rot("armR", 0, 0, 0.3f, 0, 0, 1.4f, w, s, r);
                });
    }

    // =====================================================================================================
    static CreatureDef topsyJester() {
        int yel = 0xf6d23a, white = 0xf8f4ec, purple = 0x8a3ae6;
        CreatureDef d = CreatureDef.of("nightmare_bunzo", "Nightmare Bunzo", "ナイトメア・バンゾー").size(0.9f, 1.9f).hp(65).dmg(6).speed(0.34).egg(purple, yel).spawn(1);
        row(d, "tooth", "head", 3, -1.5f, 1.5f, 1.4f, -3.8f, 1.2f, 1, 0.4f, -1, white);
        return d
                // whirligig: arms fling out flat, the whole top spins up, hat-bells flying
                .atk(Atk.SPIN, 4, 3f, 0, 100).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 0.1f, 0, -0.6f, 0, 0, -1.55f, w, s, r); p.rot("armR", 0.1f, 0, 0.6f, 0, 0, 1.55f, w, s, r);
                    p.rot("hatL", 0, 0, -0.4f, 0, 0, -1.1f, w, s, r); p.rot("hatR", 0, 0, 0.4f, 0, 0, 1.1f, w, s, r); p.rot("body", 0.15f, 0, 0, 0, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) { float a = Pose_e(s) * P * 8; p.add("body", 0, a, 0); p.add("spinner", 0, a * 1.5f, 0); }
                    if (r > 0) p.add("head", 0, 0, Mth.sin(age * 0.9f) * 0.3f * (1 - r));
                })
                // cymbal clap: arms swing wide behind, then slam together at face height
                .atk(Atk.CLAP, 6, 3f, 0, 60).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 1.0f, 0.6f, -1.5f, 1.6f, 0, 0.15f, w, s, r); p.rot("armR", 1.0f, -0.6f, 1.5f, 1.6f, 0, -0.15f, w, s, r);
                    p.rot("body", 0.2f, 0, 0, -0.25f, 0, 0, w, s, r); p.rot("head", 0.25f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.6f, 0, 0, w, s, r);
                })
                // confetti burst: flourish overhead, then flings a blinding confetti bomb
                .atk(Atk.SHOOT, 4, 12f, 3f, 50, 0xf6d23a, "blind").anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.9f, 0, 0.4f, 1.3f, 0, -0.1f, w, s, r); p.rot("armL", 0.4f, 0, -0.9f, 0.2f, 0, -0.4f, w, s, r);
                    p.rot("body", 0.15f, 0.4f, 0, -0.2f, -0.3f, 0, w, s, r); p.rot("head", 0.2f, 0, 0.2f, -0.1f, 0, -0.1f, w, s, r);
                })
                // dizzy wobble: tilts and reels like a top losing speed; everyone nearby gets dizzy
                .custom(2, 5f, 0, 150, 14, 20, 10, (m, sp, t) -> {
                    int hit = sp.wind() + 1;
                    if (t == hit) { m.playSound(SoundEvents.NOTE_BLOCK_BELL.value(), 2f, 0.5f);
                        burst(m, sp, 5, 0.2f, e -> { e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1)); }); }
                    if (t >= hit && t < hit + sp.strike() && t % 2 == 0) { double a = t * 0.6; puff(m, m.position().add(Math.cos(a) * 2, 2, Math.sin(a) * 2), ParticleTypes.NOTE, 1, 0, 0); }
                }, (p, e, w, s, r, age) -> {
                    float k = r > 0 ? 1 - r : Math.max(w, s);
                    p.add("body", Mth.cos(age * 0.7f) * 0.25f * k, 0, Mth.sin(age * 0.7f) * 0.35f * k); p.add("spinner", Mth.cos(age * 0.7f) * 0.2f * k, age * 0.8f * k, Mth.sin(age * 0.7f) * 0.2f * k);
                    p.add("head", 0, 0, Mth.sin(age * 0.5f) * 0.4f * k); p.rot("armL", 0.2f, 0, -1.0f, 0.2f, 0, -1.2f, w, s, r); p.rot("armR", 0.2f, 0, 1.0f, 0.2f, 0, 1.2f, w, s, r);
                })
                // jack-in-the-box: torso springs up on a coil, then headbutts down onto the target
                .custom(8, 3f, 0, 80, 12, 4, 12, (m, sp, t) -> {
                    if (t == sp.wind() - 2) m.playSound(SoundEvents.CROSSBOW_LOADING_END, 2f, 1.4f);
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.ANVIL_LAND, 1f, 1.6f);
                        for (LivingEntity e : Fx.arc(m, 3, 0.3)) { Fx.hit(m, e, sp.dmg(), 0.6f, Fx.flat(m)); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2)); puff(m, e.getEyePosition(), ParticleTypes.CRIT, 8, 0.3, 0.2); } }
                }, (p, e, w, s, r, age) -> {
                    p.pos("body", 0, 9, 2, 0, 2, -5, w, s, r); p.rot("body", 0.35f, 0, 0, -1.1f, 0, 0, w, s, r);
                    p.rot("armL", -0.3f, 0, -0.6f, 2.8f, 0, -0.2f, w, s, r); p.rot("armR", -0.3f, 0, 0.6f, 2.8f, 0, 0.2f, w, s, r);
                    p.rot("jaw", -0.2f, 0, 0, -0.8f, 0, 0, w, s, r); if (w > 0 && s <= 0) p.add("body", 0, 0, Mth.sin(age * 4f) * 0.05f * w);
                });
    }

    // =====================================================================================================
    static CreatureDef gloamOwl() {
        int navy = 0x23305e, amber = 0xffb02e;
        CreatureDef d = CreatureDef.of("poe", "Poe", "ポー").size(0.9f, 1.6f).hp(50).dmg(6).speed(0.3).egg(navy, amber).spawn(2);
        return d
                // silent swoop: wings rise, it drops into a dive with talons thrown forward
                .atk(Atk.POUNCE, 7, 8f, 2f, 60).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 0.2f, 0, -2.4f, -0.3f, 0, -1.2f, w, s, r); p.rot("armR", 0.2f, 0, 2.4f, -0.3f, 0, 1.2f, w, s, r);
                    p.rot("body", 0.1f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("head", 0, 0, 0, 0.5f, 0, 0, w, s, r);
                    p.rot("legL", -0.3f, 0, 0, 1.3f, 0, 0, w, s, r); p.rot("legR", -0.3f, 0, 0, 1.3f, 0, 0, w, s, r); p.pos("body", 0, -1.5f, 0, 0, 2, -2, w, s, r);
                })
                // night screech: head cocks back, wings fan, the glowing eyes widen
                .atk(Atk.SCREAM, 3, 8f, 2f, 200).anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.6f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", -0.6f, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.rot("armL", 0.3f, 0, -1.3f, 0.4f, 0, -1.6f, w, s, r); p.rot("armR", 0.3f, 0, 1.3f, 0.4f, 0, 1.6f, w, s, r);
                    p.scl("ringL", 1, 1, 1, 1.35f, 1.35f, 1, w, s, r); p.scl("ringR", 1, 1, 1, 1.35f, 1.35f, 1, w, s, r);
                    p.rot("tuftL", 0, 0, -0.3f, 0, 0, -0.6f, w, s, r); p.rot("tuftR", 0, 0, 0.3f, 0, 0, 0.6f, w, s, r);
                    if (s > 0 && r <= 0) p.add("head", 0, 0, Mth.sin(age * 3f) * 0.1f);
                })
                // wing buffet: body winds round, then the right wing backhands across
                .atk(Atk.SWIPE, 6, 3f, 0, 26).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 0.4f, -0.6f, 1.6f, 1.2f, 1.0f, 0.4f, w, s, r); p.rot("armL", 0, 0, -0.6f, 0.2f, 0, -0.3f, w, s, r);
                    p.rot("body", 0, -0.6f, 0, -0.15f, 0.6f, 0, w, s, r); p.rot("head", 0, 0.5f, 0, 0, -0.4f, 0, w, s, r);
                })
                // talon rake: hops up and rakes with alternating feet, two hits
                .custom(4, 2.5f, 0, 50, 10, 10, 10, (m, sp, t) -> {
                    int hit = sp.wind() + 1;
                    if (t == hit) { m.setDeltaMovement(m.getDeltaMovement().add(Fx.flat(m).scale(0.25)).add(0, 0.35, 0)); m.hasImpulse = true; }
                    if (t == hit + 2 || t == hit + 7) { m.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1f, 1.4f); for (LivingEntity e : Fx.arc(m, 2.5, 0.3)) { e.invulnerableTime = 0; Fx.hit(m, e, sp.dmg(), 0.3f, Fx.flat(m)); } }
                }, (p, e, w, s, r, age) -> {
                    p.rot("armL", 0, 0, -0.5f, 0, 0, -1.8f, w, s, r); p.rot("armR", 0, 0, 0.5f, 0, 0, 1.8f, w, s, r); p.rot("body", 0.1f, 0, 0, 0.4f, 0, 0, w, s, r);
                    p.pos("body", 0, -1.5f, 0, 0, 3, 0, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(s * P * 2); p.g("legL")[0] += 0.6f + q; p.g("legR")[0] += 0.6f - q; }
                })
                // blackout: wings wrap over the face, eyes go dark, then flare as darkness spreads
                .custom(2, 6f, 0, 220, 18, 4, 14, (m, sp, t) -> {
                    if (t == sp.wind() + 1) { m.playSound(SoundEvents.WARDEN_NEARBY_CLOSE, 2f, 1.2f); puff(m, m.position().add(0, 1, 0), ParticleTypes.SQUID_INK, 40, 2, 0.05);
                        burst(m, sp, 6, 0, e -> { e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0)); e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0)); }); }
                }, (p, e, w, s, r, age) -> {
                    p.rot("armL", 1.6f, 0, 0.8f, 0.3f, 0, -1.7f, w, s, r); p.rot("armR", 1.6f, 0, -0.8f, 0.3f, 0, 1.7f, w, s, r);
                    p.scl("eyeL", 0.2f, 0.2f, 1, 1.6f, 1.6f, 1, w, s, r); p.scl("eyeR", 0.2f, 0.2f, 1, 1.6f, 1.6f, 1, w, s, r);
                    p.rot("head", -0.3f, 0, 0, 0.2f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) p.add("head", 0, Mth.sin(s * P) * 2.4f, 0); // creepy near-full head swivel
                });
    }

    private BatchF() {}
}
