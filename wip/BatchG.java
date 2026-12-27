package com.poppy.mod.creature;

import com.poppy.mod.entity.Atk;
import com.poppy.mod.entity.Fx;
import com.poppy.mod.entity.PoppyBolt;
import com.poppy.mod.entity.PoppyMob;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Batch G – canon Poppy Playtime roster (see DEV_GUIDE.md). */
public final class BatchG {
    static final float P = (float) Math.PI;

    public static List<CreatureDef> all() {
        List<CreatureDef> l = new ArrayList<>();
        l.add(cleaverMatron());
        l.add(rivetHound());
        l.add(gravelGrinder());
        l.add(bootstrapBert());
        l.add(grimgiggle());
        l.add(pirouette());
        l.add(taffyTyrant());
        l.add(hollowHattie());
        l.add(stingwing());
        l.add(cuddleClump());
        l.add(plushImp());
        l.add(staticSleeper());
        l.add(joystickJuggernaut());
        return l;
    }

    // ---------- shared model helpers ----------
    // ---------- shared server helpers ----------
    static void snd(PoppyMob m, SoundEvent s, float vol, float pitch) { m.playSound(s, vol, pitch); }
    static void puff(PoppyMob m, ParticleOptions p, Vec3 c, int n, double spread) {
        if (m.level() instanceof ServerLevel lv) lv.sendParticles(p, c.x, c.y, c.z, n, spread, spread * 0.5, spread, 0.05);
    }
    static Vec3 front(PoppyMob m, double dist, double up) { return m.position().add(Fx.flat(m).scale(dist)).add(0, up, 0); }
    static void bolt(PoppyMob m, float dmg, int col, String style, float speed, float spreadYaw) {
        if (!(m.level() instanceof ServerLevel lv) || m.getTarget() == null) return;
        Vec3 o = m.getEyePosition(); Vec3 d = m.getTarget().getEyePosition().subtract(o).normalize().yRot(spreadYaw);
        PoppyBolt b = new PoppyBolt(lv, m, dmg, col, style); b.setPos(o.x, o.y - 0.2, o.z); b.shoot(d.x, d.y, d.z, speed, 1f); lv.addFreshEntity(b);
    }
    static void effect(LivingEntity e, net.minecraft.world.effect.MobEffect ef, int ticks, int amp) { e.addEffect(new MobEffectInstance(ef, ticks, amp)); }

    // =====================================================================
    // 1. Cleaver Matron – porcelain-faced kitchen-play doll, two cleaver hands, apron, bun.
    static CreatureDef cleaverMatron() {
        int apron = 0xf3f0ea, dress = 0x6b2a3a;
        CreatureDef d = CreatureDef.of("lily_lovebraids", "Lily Lovebraids", "リリー・ラブブレイズ").size(1.0f, 2.6f).hp(90).dmg(7).speed(0.3).kbRes(0.3).egg(apron, dress).spawn(1);
        // Signature: double-cleaver "mince" — both arms rise behind the head, then chop down alternately.
        d.custom(8, 3.4f, 0, 50, 14, 14, 12, (m, s, t) -> {
            int h = s.wind() + 1;
            if (t >= h && t < h + s.strike() && (t - h) % 5 == 0) {
                snd(m, SoundEvents.ANVIL_PLACE, 0.6f, 1.6f + (t - h) * 0.02f);
                for (LivingEntity e : Fx.arc(m, s.reach(), 0.3)) { Fx.hit(m, e, s.dmg() * 0.45f, 0.2f, Fx.flat(m)); effect(e, MobEffects.MOVEMENT_SLOWDOWN, 30, 1); }
                puff(m, ParticleTypes.CRIT, front(m, 1.5, 1.0), 8, 0.3);
            }
        }, (p, e, w, s, r, age) -> {
            float chop = s > 0 && r <= 0 ? Mth.sin(s * P * 6) : 0;
            p.rot("armL", 2.9f, 0, -0.2f, 0.6f, 0, -0.1f, w, s, r); p.rot("armR", 2.9f, 0, 0.2f, 0.6f, 0, 0.1f, w, s, r);
            p.add("armL", chop * 1.1f, 0, 0); p.add("armR", -chop * 1.1f, 0, 0);
            p.rot("body", 0.25f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0.15f, -0.2f, 0, -0.1f, w, s, r);
            p.add("body", 0, chop * 0.15f, 0); p.pos("body", 0, 1, 2, 0, -2, -3, w, s, r);
        });
        // Wide butchering sweep with one cleaver, whole body twisting.
        d.atk(Atk.SWIPE, 7, 3.6f, 0, 30).anim((p, e, w, s, r, age) -> {
            p.rot("armR", 1.2f, -1.9f, 0.5f, 1.3f, 1.5f, 0.2f, w, s, r); p.rot("armL", -0.4f, 0, -0.5f, 0.3f, 0, -0.2f, w, s, r);
            p.rot("body", 0.05f, -1.0f, 0, -0.15f, 1.0f, 0, w, s, r); p.rot("skirt", 0, 0.3f, 0, 0, -0.4f, 0, w, s, r);
            p.rot("head", 0, 0.6f, 0, 0, -0.3f, 0, w, s, r); p.rot("legR", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r);
        });
        // Twirling cleaver tornado.
        d.atk(Atk.SPIN, 5, 3.2f, 0, 140).anim((p, e, w, s, r, age) -> {
            p.rot("armL", 0.2f, 0, -0.6f, 0.1f, 0, -1.55f, w, s, r); p.rot("armR", 0.2f, 0, 0.6f, 0.1f, 0, 1.55f, w, s, r);
            if (s > 0 && r <= 0) p.g("body")[1] += s * P * 8;
            p.rot("skirt", 0, 0, 0, 0, 0, 0, w, s, r); p.scl("skirt", 1, 1, 1, 1.35f, 0.8f, 1.35f, w, s, r);
            p.rot("head", 0.3f, 0, 0, -0.1f, 0, 0, w, s, r);
        });
        // Thrown cleaver (over-arm hurl).
        d.atk(Atk.SHOOT, 6, 14, 4, 70, 0xc8d0d8, "").anim((p, e, w, s, r, age) -> {
            p.rot("armR", 3.0f, 0, 0.3f, 0.2f, 0, -0.1f, w, s, r); p.rot("body", 0.3f, 0.4f, 0, -0.35f, -0.3f, 0, w, s, r);
            p.scl("cleaverR", 1, 1, 1, 0.01f, 0.01f, 0.01f, w, s, r); p.rot("legL", -0.5f, 0, 0, 0.3f, 0, 0, w, s, r);
        });
        return d;
    }

    // =====================================================================
    // 2. Rivet Hound – tin wind-up robo-dog, wind key, antenna, bolted panels, red visor eyes.
    static CreatureDef rivetHound() {
        int tin = 0x9aa3ad, red = 0xff3020;
        CreatureDef d = CreatureDef.of("touille", "Touille", "トゥイユ").size(0.9f, 1.2f).hp(40).dmg(5).speed(0.38).kbRes(0.2).egg(tin, red).spawn(2);
        d.atk(Atk.BITE, 5, 2.2f, 0, 25).anim((p, e, w, s, r, age) -> {
            p.rot("jaw", 0.9f, 0, 0, 0f, 0, 0, w, s, r); p.rot("head", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r);
            p.pos("body", 0, -1, 3, 0, 0, -5, w, s, r); p.rot("body", 0.15f, 0, 0, -0.1f, 0, 0, w, s, r);
            p.rot("legL", -0.6f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("legR", -0.6f, 0, 0, 0.5f, 0, 0, w, s, r);
        });
        d.atk(Atk.POUNCE, 6, 8, 3, 80);
        // Signature: "laser bark" — key winds up fast, head recoils, red bolt from visor.
        d.atk(Atk.SHOOT, 4, 14, 3, 60, 0xff3020, "fire").anim((p, e, w, s, r, age) -> {
            p.g("key")[2] += w * age * 0.8f * (r > 0 ? 0 : 1);
            p.rot("head", 0.4f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("jaw", 0.2f, 0, 0, 1.0f, 0, 0, w, s, r);
            p.pos("body", 0, -1, 1, 0, 0, 2.5f, w, s, r); p.scl("antennaTip", 1, 1, 1, 2, 2, 2, w, s, r);
        });
        d.atk(Atk.CHARGE, 6, 12, 4, 160);
        return d;
    }

    // =====================================================================
    // 3. Gravel Grinder – monster-truck toy turned beast; grille mouth, headlight eyes, four big wheels.
    static CreatureDef gravelGrinder() {
        int paint = 0x2a8a3a, trim = 0xe8c020;
        CreatureDef d = CreatureDef.of("giant_boogie_bot", "Giant Boogie Bot", "ジャイアント・ブギーボット").size(2.0f, 2.2f).hp(160).dmg(9).speed(0.32).kbRes(0.9).armor(4).egg(paint, trim).spawn(1);
        d.atk(Atk.BITE, 8, 3.2f, 0, 35).anim((p, e, w, s, r, age) -> {
            p.rot("jaw", 0.7f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("body", 0.15f, 0, 0, -0.12f, 0, 0, w, s, r); p.pos("body", 0, 1, 3, 0, -1, -5, w, s, r);
        });
        // Signature: wheelie slam – rears up on back wheels, front axle crashes down.
        d.custom(11, 4.5f, 0, 120, 18, 4, 16, (m, s, t) -> {
            if (t == s.wind() + 1) {
                snd(m, SoundEvents.GENERIC_EXPLODE, 1.2f, 0.8f); Vec3 c = front(m, 1.8, 0);
                for (LivingEntity e : Fx.foes(m, c, s.reach())) { Fx.hit(m, e, s.dmg(), 1.2f, e.position().subtract(c)); e.setDeltaMovement(e.getDeltaMovement().add(0, 0.6, 0)); e.hurtMarked = true; }
                puff(m, ParticleTypes.EXPLOSION, c, 3, 1.2); puff(m, ParticleTypes.CAMPFIRE_COSY_SMOKE, c, 20, 1.5);
            }
            if (t < s.wind() && t % 4 == 0) { snd(m, SoundEvents.MINECART_RIDING, 0.6f, 0.6f); puff(m, ParticleTypes.LARGE_SMOKE, m.position().add(Fx.flat(m).scale(-1.5)).add(0, 1.8, 0), 3, 0.2); }
        }, (p, e, w, s, r, age) -> {
            p.rot("body", 0.9f, 0, 0, -0.15f, 0, 0, w, s, r); p.pos("body", 0, 6, 4, 0, -2, -3, w, s, r);
            p.pos("legL", 0, 13, 2, 0, -1, -2, w, s, r); p.pos("legR", 0, 13, 2, 0, -1, -2, w, s, r);
            p.g("legL2")[0] += w * age * 0.6f * (r > 0 ? 0 : 1); p.g("legR2")[0] += w * age * 0.6f * (r > 0 ? 0 : 1);
            p.rot("jaw", 0.5f, 0, 0, 0.9f, 0, 0, w, s, r); p.add("body", 0, 0, Mth.sin(age * 2f) * 0.03f * (1 - s));
        });
        d.atk(Atk.CHARGE, 12, 18, 5, 140).anim((p, e, w, s, r, age) -> {
            p.rot("body", 0.12f, 0, 0, -0.08f, 0, 0, w, s, r); p.pos("body", 0, 0, 3, 0, -1, -2, w, s, r);
            float spin = (w + s) * age; p.g("legL")[0] -= spin; p.g("legR")[0] -= spin; p.g("legL2")[0] -= spin; p.g("legR2")[0] -= spin;
            p.add("body", 0, 0, Mth.sin(age * 3f) * 0.05f * w);
        });
        // Exhaust blast – black smoke cloud.
        d.atk(Atk.GAS, 2, 6, 0, 200, 0, "").anim((p, e, w, s, r, age) -> {
            p.rot("body", -0.15f, 0, 0, 0.1f, 0, 0, w, s, r); p.scl("exhaustL", 1, 1, 1, 1.3f, 1.4f, 1.3f, w, s, r); p.scl("exhaustR", 1, 1, 1, 1.3f, 1.4f, 1.3f, w, s, r);
            p.rot("jaw", 0.3f, 0, 0, 0.6f, 0, 0, w, s, r);
        });
        return d;
    }

    // =====================================================================
    // 4. Bootstrap Bert – wind-up tin "kick-me" toy: huge boot on a spring leg, sign on back, grinning face.
    static CreatureDef bootstrapBert() {
        int jacket = 0x3060b0, boot = 0x5a2a10, hat = 0xc02020;
        CreatureDef d = CreatureDef.of("goober_gutz", "Goober Gutz", "グーバー・ガッツ").size(0.8f, 1.9f).hp(45).dmg(5).speed(0.34).kbRes(0.1).egg(jacket, boot).spawn(2);
        // Signature: flying spring kick – crouch, coil the spring leg back, launch boot forward.
        d.custom(6, 2.8f, 0, 40, 12, 5, 12, (m, s, t) -> {
            if (t == s.wind() + 1) {
                snd(m, SoundEvents.PISTON_EXTEND, 1f, 1.6f); Vec3 f = Fx.flat(m);
                m.setDeltaMovement(f.x * 0.5, 0.25, f.z * 0.5); m.hasImpulse = true;
                for (LivingEntity e : Fx.arc(m, s.reach(), 0.3)) { Fx.hit(m, e, s.dmg(), 1.8f, f); e.setDeltaMovement(e.getDeltaMovement().add(0, 0.4, 0)); }
                puff(m, ParticleTypes.CLOUD, front(m, 1.2, 0.6), 6, 0.2);
            }
        }, (p, e, w, s, r, age) -> {
            p.rot("legR", -1.4f, 0, 0, 1.6f, 0, 0, w, s, r); p.scl("legR", 1, 0.7f, 1, 1, 1.3f, 1, w, s, r);
            p.rot("legL", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("body", 0.35f, 0, 0, -0.55f, 0, 0, w, s, r);
            p.pos("body", 0, -3, 2, 0, 2, -2, w, s, r);
            p.rot("armL", -0.8f, 0, -0.6f, 1.2f, 0, -1.2f, w, s, r); p.rot("armR", -0.8f, 0, 0.6f, 1.2f, 0, 1.2f, w, s, r);
            p.rot("head", 0.3f, 0, 0, 0.5f, 0, 0, w, s, r);
        });
        // Back-flip stomp onto the target.
        d.atk(Atk.POUNCE, 6, 7, 2.5f, 80).anim((p, e, w, s, r, age) -> {
            p.pos("body", 0, -4, 0, 0, 3, -6, w, s, r);
            if (s > 0 && r <= 0) p.g("body")[0] -= s * P * 2;
            p.rot("legL", 1.2f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("legR", 1.2f, 0, 0, -0.4f, 0, 0, w, s, r);
            p.rot("armL", -0.5f, 0, -0.4f, 2.8f, 0, -0.2f, w, s, r); p.rot("armR", -0.5f, 0, 0.4f, 2.8f, 0, 0.2f, w, s, r);
        });
        // Clumsy tin-fist punch.
        d.atk(Atk.SWIPE, 4, 2.6f, 0, 25);
        return d;
    }

    // =====================================================================
    // 5. Grimgiggle – jester that lives in a crank box; accordion spring torso, belled hat, painted grin.
    static CreatureDef grimgiggle() {
        int box = 0x8a1a8a, suit = 0x20a050;
        CreatureDef d = CreatureDef.of("boxy_boo", "Boxy Boo", "ボクシーブー").size(1.0f, 2.4f).hp(80).dmg(6).speed(0.22).kbRes(0.6).egg(box, suit).spawn(1);
        // Signature: spring-loaded lunge – sinks into the box, then the coil fires the head forward.
        d.custom(7, 4.2f, 0, 45, 14, 4, 14, (m, s, t) -> {
            if (t == 4) snd(m, SoundEvents.NOTE_BLOCK_CHIME.value(), 1f, 0.6f);
            if (t == s.wind() + 1) {
                snd(m, SoundEvents.PISTON_EXTEND, 1.2f, 0.7f);
                Vec3 a = m.getEyePosition(), b = a.add(Fx.flat(m).scale(s.reach()));
                for (LivingEntity e : Fx.line(m, a, b, 0.9)) { Fx.hit(m, e, s.dmg(), 1.0f, Fx.flat(m)); effect(e, MobEffects.CONFUSION, 80, 0); }
                puff(m, ParticleTypes.NOTE, a.add(Fx.flat(m).scale(2)), 6, 0.6);
            }
        }, (p, e, w, s, r, age) -> {
            p.pos("body", 0, -9, 0, 0, 6, -12, w, s, r); p.scl("body", 1, 0.4f, 1, 1, 1.5f, 1, w, s, r);
            p.rot("body", 0, 0, 0, -0.9f, 0, 0, w, s, r); p.rot("lid", -1.8f, 0, 0, -2.2f, 0, 0, w, s, r);
            p.rot("jaw", 0, 0, 0, 0.9f, 0, 0, w, s, r); p.rot("armL", 0, 0, -0.3f, 2.4f, 0, -0.3f, w, s, r); p.rot("armR", 0, 0, 0.3f, 2.4f, 0, 0.3f, w, s, r);
            p.g("crankArm")[0] += w * age * 0.9f * (r > 0 ? 0 : 1);
        });
        // Confetti blast (blinding).
        d.atk(Atk.SHOOT, 4, 14, 3, 60, 0xff60e0, "blind").anim((p, e, w, s, r, age) -> {
            p.rot("armR", 0.5f, 0, 0.4f, 2.0f, 0, -0.2f, w, s, r); p.rot("armL", 0.5f, 0, -0.4f, 2.0f, 0, 0.2f, w, s, r);
            p.rot("head", 0.3f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.6f, 0, 0, w, s, r);
        });
        // Cymbal-like glove clap (stun).
        d.atk(Atk.CLAP, 5, 3, 0, 70);
        // Laugh – shrill cackle, bells ringing.
        d.atk(Atk.SCREAM, 2, 8, 2, 220).anim((p, e, w, s, r, age) -> {
            float shake = (s > 0 && r <= 0) ? Mth.sin(age * 2.5f) * 0.3f : 0;
            p.rot("head", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("jaw", 0.2f, 0, 0, 1.1f, 0, 0, w, s, r);
            p.add("head", 0, 0, shake); p.add("hatL", shake * 2, 0, 0); p.add("hatR", -shake * 2, 0, 0);
            p.rot("body", 0.2f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("armL", 0, 0, -1, 0, 0, -2.4f, w, s, r); p.rot("armR", 0, 0, 1, 0, 0, 2.4f, w, s, r);
        });
        return d;
    }

    // =====================================================================
    // 6. Pirouette – cracked music-box ballerina; tutu, rotating pedestal leg, glass eyes.
    static CreatureDef pirouette() {
        int tutu = 0xf0a0c0, base = 0x4a2a5a;
        CreatureDef d = CreatureDef.of("rabie_baby", "Rabie Baby", "レイビー・ベイビー").size(0.8f, 2.3f).hp(60).dmg(6).speed(0.33).egg(tutu, base).spawn(1);
        // Signature: grand fouetté – whirls on the point, extended leg slicing.
        d.atk(Atk.SPIN, 6, 3.2f, 0, 90).anim((p, e, w, s, r, age) -> {
            p.rot("armL", 0, 0, -0.5f, 0, 0, -2.8f, w, s, r); p.rot("armR", 0, 0, 0.5f, 0, 0, 2.8f, w, s, r);
            p.rot("legR", 0.3f, 0, 0.4f, 0, 0, 1.5f, w, s, r);
            if (s > 0 && r <= 0) { p.g("body")[1] += s * P * 10; p.g("legL")[1] += s * P * 10; }
            p.pos("body", 0, -2, 0, 0, 1, 0, w, s, r);
        });
        // Arabesque kick: leans forward, back leg swings high then snaps.
        d.custom(6, 3, 0, 35, 10, 4, 10, (m, s, t) -> {
            if (t == s.wind() + 1) { snd(m, SoundEvents.GLASS_HIT, 1f, 1.4f);
                for (LivingEntity e : Fx.arc(m, s.reach(), 0.3)) Fx.hit(m, e, s.dmg(), 0.9f, Fx.flat(m)); }
        }, (p, e, w, s, r, age) -> {
            p.rot("body", 0.7f, 0, 0, -0.5f, 0.3f, 0, w, s, r); p.rot("legR", -2.2f, 0, 0, 1.6f, 0, 0.3f, w, s, r);
            p.rot("armL", 2.6f, 0, -0.2f, 1.2f, 0, -1.2f, w, s, r); p.rot("armR", -0.5f, 0, 0.8f, 0.3f, 0, 1.3f, w, s, r);
            p.rot("head", -0.5f, 0, 0, 0.2f, 0, 0, w, s, r);
        });
        // Music box shriek – cracked lullaby (glass shards burst).
        d.custom(3, 8, 2, 200, 16, 14, 10, (m, s, t) -> {
            if (t == 2) snd(m, SoundEvents.NOTE_BLOCK_BELL.value(), 1.5f, 0.5f);
            if (t == s.wind() + 1) { snd(m, SoundEvents.GLASS_BREAK, 1.5f, 0.6f);
                for (LivingEntity e : Fx.foes(m, m.position(), s.reach())) { Fx.hit(m, e, s.dmg(), 0.5f, e.position().subtract(m.position())); effect(e, MobEffects.MOVEMENT_SLOWDOWN, 80, 2); effect(e, MobEffects.CONFUSION, 100, 0); } }
            if (t > s.wind() && t <= s.wind() + s.strike() && t % 2 == 0) puff(m, ParticleTypes.NOTE, m.getEyePosition(), 3, 1.5);
        }, (p, e, w, s, r, age) -> {
            p.rot("head", 0.4f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.6f, 0, 0, w, s, r);
            p.rot("armL", 0, 0, -0.3f, 3.0f, 0, -0.3f, w, s, r); p.rot("armR", 0, 0, 0.3f, 3.0f, 0, 0.3f, w, s, r);
            p.add("head", 0, 0, (s > 0 && r <= 0) ? Mth.sin(age * 3) * 0.25f : 0);
        });
        return d;
    }

    // =====================================================================
    // 7. Taffy Tyrant – melted candy-shop mascot gone feral: dripping sugar body, lollipop staff arm.
    static CreatureDef taffyTyrant() {
        int taffy = 0xff8fb8, teal = 0x40d0c0;
        CreatureDef d = CreatureDef.of("giant_kissy", "Giant Kissy Missy", "ジャイアント・キッシー").size(1.6f, 3.2f).hp(200).dmg(9).speed(0.27).kbRes(0.7).egg(taffy, teal).spawn(1);
        // Signature: lollipop hammer – staff swung from behind the back over the head.
        d.atk(Atk.SLAM, 12, 4.5f, 0, 90).anim((p, e, w, s, r, age) -> {
            p.rot("armR", -1.0f, 0, 0.2f, 1.2f, 0, 0, w, s, r); p.rot("lollyStick", 2.2f, 0, 0, 0.2f, 0, 0, w, s, r);
            p.rot("armL", 2.4f, 0, -0.3f, 0.9f, 0, -0.2f, w, s, r);
            p.rot("body", 0.4f, 0, 0, -0.6f, 0, 0, w, s, r); p.pos("body", 0, 2, 3, 0, -4, -4, w, s, r);
            p.rot("head", 0.4f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("jaw", 0.1f, 0, 0, 0.6f, 0, 0, w, s, r);
            p.rot("legR", -0.4f, 0, 0, 0.4f, 0, 0, w, s, r);
        });
        d.atk(Atk.GRAB, 6, 3.4f, 0, 160, 40, "");
        // Sticky syrup spew (slows + poisons).
        d.atk(Atk.GAS, 3, 6, 0, 220, 1, "").anim((p, e, w, s, r, age) -> {
            p.rot("head", 0.5f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("jaw", 0.3f, 0, 0, 1.1f, 0, 0, w, s, r);
            p.rot("body", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.scl("tongue", 1, 1, 1, 1, 1, 2.2f, w, s, r);
        });
        d.atk(Atk.SHOOT, 6, 16, 4, 70, 0xff8fb8, "slow");
        return d;
    }

    // =====================================================================
    // 8. Hollow Hattie – antique porcelain doll; bonnet, lace dress, empty eye sockets with pinprick lights.
    static CreatureDef hollowHattie() {
        int face = 0xf2e6dc, dress = 0x2a2a50, hair = 0x7a2a1a;
        CreatureDef d = CreatureDef.of("poppy", "Poppy", "ポピー").size(0.7f, 1.6f).hp(70).dmg(6).speed(0.3).kbRes(0.2).egg(face, dress).spawn(1);
        // Signature: "unblinking stare" – head creaks 180°, sockets flare, victims are blinded and frozen.
        d.custom(4, 12, 0, 220, 20, 12, 14, (m, s, t) -> {
            if (t == 3) snd(m, SoundEvents.WOODEN_DOOR_OPEN, 1f, 0.4f);
            if (t == s.wind() + 1) { snd(m, SoundEvents.WARDEN_HEARTBEAT, 2f, 1.2f);
                LivingEntity tg = m.getTarget();
                for (LivingEntity e : Fx.arc(m, s.reach(), 0.6)) { if (!m.hasLineOfSight(e)) continue; Fx.hit(m, e, s.dmg(), 0, Vec3.ZERO); effect(e, MobEffects.BLINDNESS, 60, 0); effect(e, MobEffects.MOVEMENT_SLOWDOWN, 60, 4); }
                if (tg != null) puff(m, ParticleTypes.SCULK_SOUL, tg.getEyePosition(), 10, 0.3);
            }
        }, (p, e, w, s, r, age) -> {
            float creak = w < 1 ? Mth.sin(age * 4) * 0.05f : 0;
            p.rot("head", 0, P, 0.3f, 0, 0, -0.1f, w, s, r); p.add("head", 0, creak, 0);
            p.scl("pinL", 1, 1, 1, 4, 4, 1, w, s, r); p.scl("pinR", 1, 1, 1, 4, 4, 1, w, s, r);
            p.rot("armL", 0, 0, 0, 1.4f, 0, 0, w, s, r); p.rot("armR", 0, 0, 0, 1.4f, 0, 0, w, s, r);
            p.pos("body", 0, 0, 0, 0, 2, 0, w, s, r);
        });
        // Ribbon-hair whip.
        d.atk(Atk.WHIP, 4, 8, 2, 80).anim((p, e, w, s, r, age) -> {
            p.rot("armR", 2.6f, 0, 0.6f, 1.4f, 0, -0.2f, w, s, r); p.rot("curlR", 2.0f, 0, 0, -1.6f, 0, 0, w, s, r);
            p.scl("curlR", 1, 1, 1, 1, 4, 1, w, s, r); p.rot("body", 0, 0.5f, 0, 0, -0.4f, 0, w, s, r);
        });
        // Toddling bite with tiny porcelain teeth.
        d.atk(Atk.BITE, 5, 2, 0, 25);
        // Calls more dolls.
        d.atk(Atk.SUMMON, 0, 14, 2, 600, 2, "mini_plush").anim((p, e, w, s, r, age) -> {
            p.rot("armL", 0, 0, -0.3f, 2.9f, 0, -0.4f, w, s, r); p.rot("armR", 0, 0, 0.3f, 2.9f, 0, 0.4f, w, s, r);
            p.rot("head", 0, 0, 0, -0.5f, 0, 0.4f, w, s, r); p.pos("body", 0, 0, 0, 0, 3, 0, w, s, r);
        });
        return d;
    }

    // =====================================================================
    // 9. Stingwing – striped clockwork wasp toy; hovering, propeller wings, drill stinger.
    static CreatureDef stingwing() {
        int yel = 0xf0c020, blk = 0x181818;
        CreatureDef d = CreatureDef.of("cat_bee", "Cat-Bee", "キャットビー").size(0.9f, 1.4f).hp(35).dmg(4).speed(0.36).egg(yel, blk).spawn(2);
        // Signature: curl-under sting – abdomen tucks forward and drives the drill stinger in (poison).
        d.custom(4, 2.6f, 0, 35, 10, 4, 10, (m, s, t) -> {
            if (t == s.wind() + 1) { snd(m, SoundEvents.BEE_STING, 1.2f, 0.8f);
                for (LivingEntity e : Fx.arc(m, s.reach(), 0.4)) { Fx.hit(m, e, s.dmg(), 0.3f, Fx.flat(m)); effect(e, MobEffects.POISON, 80, 1); } }
        }, (p, e, w, s, r, age) -> {
            p.rot("tail", 0.4f, 0, 0, 2.0f, 0, 0, w, s, r); p.rot("body", -0.3f, 0, 0, 0.4f, 0, 0, w, s, r);
            p.pos("body", 0, 2, 2, 0, -1, -4, w, s, r); p.scl("stinger", 1, 1, 1, 1, 1, 1.6f, w, s, r);
        });
        d.atk(Atk.SHOOT, 3, 14, 3, 50, 0x80ff40, "poison").anim((p, e, w, s, r, age) -> {
            p.rot("tail", 0.8f, 0, 0, 1.6f, 0, 0, w, s, r); p.rot("body", -0.4f, 0, 0, 0.2f, 0, 0, w, s, r);
        });
        d.atk(Atk.POUNCE, 4, 8, 3, 70);
        d.atk(Atk.BITE, 3, 2, 0, 20).anim((p, e, w, s, r, age) -> {
            p.rot("mandL", 0, 0.8f, 0, 0, -0.3f, 0, w, s, r); p.rot("mandR", 0, -0.8f, 0, 0, 0.3f, 0, w, s, r);
            p.rot("head", -0.3f, 0, 0, 0.3f, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -4, w, s, r);
        });
        return d;
    }

    // =====================================================================
    // 10. Cuddle Clump – sewn-together playhouse mascot plush; patchwork, mismatched button eyes, stitched grin.
    static CreatureDef cuddleClump() {
        int fur = 0xa070d0, patch = 0x60c0a0;
        CreatureDef d = CreatureDef.of("mini_huggies", "Mini Huggies", "ミニ・ハギーズ").size(1.3f, 2.6f).hp(110).dmg(7).speed(0.29).kbRes(0.5).egg(fur, patch).spawn(1);
        // Signature: "hug too tight" – arms open wide, then crush.
        d.atk(Atk.GRAB, 6, 3, 0, 140, 50, "").anim((p, e, w, s, r, age) -> {
            boolean hold = s >= 1 && r <= 0; float q = hold ? Mth.sin(age * 0.7f) * 0.1f : 0;
            p.rot("armL", 1.4f, 0, -1.4f, 1.5f, 0.6f, 0.3f, w, s, r); p.rot("armR", 1.4f, 0, 1.4f, 1.5f, -0.6f, -0.3f, w, s, r);
            p.add("armL", 0, 0, q); p.add("armR", 0, 0, -q);
            p.rot("body", -0.15f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("head", -0.3f, 0, 0, 0.2f, 0, 0, w, s, r);
            p.rot("jaw", 0, 0, 0, 0.3f, 0, 0, w, s, r); p.scl("body", 1, 1, 1, 1.05f, 0.95f, 1.05f, w, s, r);
        });
        d.atk(Atk.SWIPE, 7, 3.4f, 0, 30);
        // Stuffing burst – tears its seam, spraying fluff (blindness cloud).
        d.custom(2, 6, 0, 240, 14, 10, 12, (m, s, t) -> {
            if (t == s.wind() + 1) { snd(m, SoundEvents.WOOL_BREAK, 2f, 0.6f);
                for (LivingEntity e : Fx.foes(m, m.position(), s.reach())) { Fx.hit(m, e, s.dmg(), 0.6f, e.position().subtract(m.position())); effect(e, MobEffects.BLINDNESS, 50, 0); } }
            if (t > s.wind() && t <= s.wind() + s.strike()) puff(m, ParticleTypes.WHITE_ASH, m.position().add(0, 1.4, 0), 25, 1.2);
        }, (p, e, w, s, r, age) -> {
            p.scl("body", 1, 1, 1, 1.25f, 1.1f, 1.25f, w, s, r); p.scl("stuffing", 1, 1, 1, 4, 4, 2, w, s, r);
            p.rot("armL", 0, 0, -0.4f, 0, 0, -1.4f, w, s, r); p.rot("armR", 0, 0, 0.4f, 0, 0, 1.4f, w, s, r);
            p.rot("head", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r);
        });
        d.atk(Atk.SUMMON, 0, 14, 2, 500, 3, "mini_plush");
        return d;
    }

    // 11. Plush Imp – tiny lost-toy minion (summoned by Cuddle Clump / Hollow Hattie).
    static CreatureDef plushImp() {
        int fur = 0x60c0a0, inner = 0xf0e0f0;
        CreatureDef d = CreatureDef.of("mini_plush", "Mini Plush", "ミニ・プラッシュ").size(0.5f, 0.75f).hp(14).dmg(3).speed(0.38).egg(fur, inner).spawn(2);
        d.atk(Atk.BITE, 3, 1.6f, 0, 20).atk(Atk.POUNCE, 3, 6, 2, 60);
        return d;
    }

    // =====================================================================
    // 12. Static Sleeper – nightmare-era shadow plush: frayed black body, TV-static face, long dragging arms.
    static CreatureDef staticSleeper() {
        int shadow = 0x1a1420, glowc = 0x9060ff;
        CreatureDef d = CreatureDef.of("blanky_blankz", "Blanky Blankz", "ブランキー・ブランクス").size(1.1f, 3.0f).hp(130).dmg(8).speed(0.3).kbRes(0.4).egg(shadow, glowc).spawn(1);
        // Signature: static lurch – flickers forward (short teleport) and rakes both claws.
        d.custom(9, 6, 0, 100, 14, 4, 12, (m, s, t) -> {
            if (t == 2) snd(m, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.5f, 0.3f);
            if (t == s.wind() && m.getTarget() != null) {
                Vec3 to = m.getTarget().position().subtract(m.position()); Vec3 dst = m.position().add(to.scale(Math.max(0, 1 - 1.4 / Math.max(1.4, to.length()))));
                puff(m, ParticleTypes.SQUID_INK, m.position().add(0, 1.5, 0), 20, 0.4); m.teleportTo(dst.x, m.getY(), dst.z); puff(m, ParticleTypes.SQUID_INK, dst.add(0, 1.5, 0), 20, 0.4);
            }
            if (t == s.wind() + 1) { snd(m, SoundEvents.PHANTOM_BITE, 1.5f, 0.6f);
                for (LivingEntity e : Fx.arc(m, 3, 0.2)) { Fx.hit(m, e, s.dmg(), 0.8f, Fx.flat(m)); effect(e, MobEffects.DARKNESS, 80, 0); } }
        }, (p, e, w, s, r, age) -> {
            float flick = w > 0.6f && w < 1 ? (Mth.sin(age * 9) > 0 ? 1 : 0) : 0;
            p.add("head", 0, flick * 0.4f, flick * 0.3f);
            p.rot("armL", 2.6f, 0, -0.7f, 0.4f, 0, 0.3f, w, s, r); p.rot("armR", 2.6f, 0, 0.7f, 0.4f, 0, -0.3f, w, s, r);
            p.rot("body", 0.3f, 0, 0, -0.7f, 0, 0, w, s, r); p.rot("jaw", 0.2f, 0, 0, 0.9f, 0, 0, w, s, r);
            p.pos("body", 0, 0, 3, 0, -3, -6, w, s, r);
        });
        d.atk(Atk.WHIP, 7, 9, 2.5f, 70).anim((p, e, w, s, r, age) -> {
            p.rot("armR", -0.6f, 0, 0.8f, 1.6f, 0, -0.1f, w, s, r); p.scl("armR", 1, 1, 1, 1, 1.8f, 1, w, s, r);
            p.rot("body", 0.1f, -0.6f, 0, -0.3f, 0.4f, 0, w, s, r);
        });
        d.atk(Atk.SWIPE, 8, 3.8f, 0, 30);
        // Nightmare fog – darkness cloud.
        d.atk(Atk.GAS, 2, 6, 0, 260, 0, "").anim((p, e, w, s, r, age) -> {
            p.rot("head", 0.6f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("jaw", 0.2f, 0, 0, 1.2f, 0, 0, w, s, r);
            p.rot("armL", 0, 0, -0.4f, 0, 0, -1.3f, w, s, r); p.rot("armR", 0, 0, 0.4f, 0, 0, 1.3f, w, s, r);
        });
        return d;
    }

    // =====================================================================
    // 13. Joystick Juggernaut – arcade-cabinet brute: CRT face, joystick on its head, button knuckles.
    static CreatureDef joystickJuggernaut() {
        int cab = 0x2a2a6a, pix = 0x40ff60;
        CreatureDef d = CreatureDef.of("giant_bron", "Giant Bron", "ジャイアント・ブロン").size(1.6f, 3.0f).hp(320).dmg(11).speed(0.26).kbRes(0.95).armor(6).egg(cab, pix).boss();
        // Signature: combo punch – three fast alternating jabs and an uppercut finisher.
        d.custom(4, 3.6f, 0, 70, 10, 20, 12, (m, s, t) -> {
            int h = s.wind() + 1, k = t - h;
            if (k >= 0 && k < s.strike() && k % 6 == 0) {
                boolean fin = k >= 18; snd(m, fin ? SoundEvents.ANVIL_LAND : SoundEvents.PLAYER_ATTACK_STRONG, 1f, fin ? 0.7f : 1.2f);
                for (LivingEntity e : Fx.arc(m, s.reach(), 0.3)) { Fx.hit(m, e, fin ? s.dmg() * 2 : s.dmg(), fin ? 0.6f : 0.2f, Fx.flat(m));
                    if (fin) { e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0)); e.hurtMarked = true; } }
                puff(m, ParticleTypes.CRIT, front(m, 1.8, 1.6), 6, 0.2);
            }
        }, (p, e, w, s, r, age) -> {
            p.rot("armL", 0.8f, 0, -0.2f, 0.8f, 0, -0.2f, w, s, r); p.rot("armR", 0.8f, 0, 0.2f, 0.8f, 0, 0.2f, w, s, r);
            p.rot("body", 0.15f, 0, 0, -0.1f, 0, 0, w, s, r);
            if (s > 0 && r <= 0) {
                int jab = (int) (s * 3.3f); float ph = Mth.sin((s * 3.3f - jab) * P);
                if (jab < 3) { String a = jab % 2 == 0 ? "armR" : "armL"; p.add(a, ph * 0.8f, 0, 0); p.add("body", 0, (jab % 2 == 0 ? 0.3f : -0.3f) * ph, 0); }
                else { p.add("armR", ph * 2.0f, 0, -0.3f); p.add("body", -0.3f * ph, 0, 0); }
            }
        });
        d.atk(Atk.SLAM, 12, 5, 0, 110).anim((p, e, w, s, r, age) -> {
            p.rot("armL", 3.0f, 0, 0.4f, 0.4f, 0, 0.1f, w, s, r); p.rot("armR", 3.0f, 0, -0.4f, 0.4f, 0, -0.1f, w, s, r);
            p.rot("body", 0.4f, 0, 0, -0.7f, 0, 0, w, s, r); p.pos("body", 0, 3, 2, 0, -5, -5, w, s, r);
            p.scl("screen", 1, 1, 1, 1.1f, 0.6f, 1, w, s, r); p.rot("stick", -0.8f, 0, 0, 0.9f, 0, 0, w, s, r);
        });
        // Pixel blaster from the CRT.
        d.atk(Atk.SHOOT, 7, 18, 4, 50, 0x40ff60, "").anim((p, e, w, s, r, age) -> {
            p.rot("head", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r); p.scl("screen", 1, 1, 1, 1.2f, 1.2f, 1, w, s, r); p.rot("jaw", 0, 0, 0, 0.5f, 0, 0, w, s, r);
        });
        // "Game over" triple pixel spread.
        d.custom(6, 16, 5, 160, 18, 6, 12, (m, s, t) -> {
            if (t == 5) snd(m, SoundEvents.NOTE_BLOCK_BIT.value(), 2f, 0.5f);
            if (t == s.wind() + 1) { snd(m, SoundEvents.NOTE_BLOCK_BIT.value(), 2f, 1.5f); for (int i = -1; i <= 1; i++) bolt(m, s.dmg(), 0xff40ff, "blind", 1.3f, i * 0.25f); }
        }, (p, e, w, s, r, age) -> {
            p.rot("armL", 0, 0, -0.3f, 1.5f, -0.5f, 0, w, s, r); p.rot("armR", 0, 0, 0.3f, 1.5f, 0.5f, 0, w, s, r);
            p.rot("body", -0.2f, 0, 0, 0.15f, 0, 0, w, s, r); p.g("stick")[2] += (w < 1 ? Mth.sin(age * 3) * 0.6f : 0);
        });
        d.atk(Atk.CLAP, 8, 3.5f, 0, 90);
        return d;
    }

    private BatchG() {}
}
