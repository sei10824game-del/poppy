package com.poppy.mod.creature;

import com.poppy.mod.entity.Atk;
import com.poppy.mod.entity.Fx;
import com.poppy.mod.entity.PoppyBolt;
import com.poppy.mod.entity.PoppyMob;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Batch B – "Chapter 2 slot" creatures, all ORIGINAL designs (wind-up tin toys, pillow bugs, brick dinos...) that fill the
 * gameplay roles of the assigned roster: stretchy-limbed spider boss + hatchling + giant, segmented crawler boss,
 * jack-in-the-box, brick dinosaur, larva doll, crayon skeleton, candy cat, winged critter. See DEV_GUIDE.md.
 */
public final class BatchB {
    static final float P = (float) Math.PI;

    public static List<CreatureDef> all() {
        List<CreatureDef> l = new ArrayList<>();
        l.add(coilWidow());
        l.add(coilHatchling());
        l.add(coilPatriarch());
        l.add(bolsterpede());
        l.add(crankCrate());
        l.add(brickrex());
        l.add(grublet());
        l.add(scribbleBones());
        l.add(gumdropTabby());
        l.add(mothmouse());
        return l;
    }

    // ---------------------------------------------------------------- shared server effects for custom attacks
    static int hit(AttackSpec s) { return s.wind() + 1; }

    /** Launch a line (spring arm / tongue / thread) at the aim; everything hit is reeled in to the creature's front during strike. */
    static AttackSpec.Custom reel(ParticleOptions trail) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv)) return;
            Vec3 a = m.getEyePosition().subtract(0, m.getBbHeight() * 0.2, 0), b = a.add(Fx.aim(m).scale(s.reach()));
            if (t == hit(s)) {
                m.playSound(SoundEvents.FISHING_BOBBER_THROW, 2f, 0.5f);
                for (int i = 0; i <= 20; i++) { Vec3 q = a.lerp(b, i / 20.0); lv.sendParticles(trail, q.x, q.y, q.z, 1, 0, 0, 0, 0); }
                for (LivingEntity e : Fx.line(m, a, b, 1.2)) { Fx.hit(m, e, s.dmg(), 0, Vec3.ZERO); m.hitOnce.add(e.getId()); }
            }
            if (t > hit(s) && t <= hit(s) + s.strike()) {
                Vec3 front = m.position().add(Fx.flat(m).scale(m.getBbWidth() * 0.5 + 1.0)).add(0, 0.3, 0);
                for (int id : m.hitOnce) if (lv.getEntity(id) instanceof LivingEntity e && e.isAlive()) {
                    Vec3 v = front.subtract(e.position()); if (v.lengthSqr() < 1) continue;
                    e.setDeltaMovement(v.normalize().scale(Math.min(1.1, v.length() * 0.3)).add(0, 0.06, 0)); e.hurtMarked = true; e.fallDistance = 0;
                    Vec3 q = a.lerp(e.position().add(0, 1, 0), 0.5); lv.sendParticles(trail, q.x, q.y, q.z, 2, 0.2, 0.2, 0.2, 0);
                }
            }
        };
    }

    /** Volley of n bolts in a fan at the target. */
    static AttackSpec.Custom volley(int color, String style, int n, float spread) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv) || t != hit(s)) return;
            m.playSound(SoundEvents.LLAMA_SPIT, 2f, 0.6f);
            Vec3 o = m.getEyePosition(), d = Fx.aim(m);
            for (int i = 0; i < n; i++) {
                float off = n == 1 ? 0 : (i / (float) (n - 1) - 0.5f) * spread; Vec3 v = d.yRot(off);
                PoppyBolt b = new PoppyBolt(lv, m, s.dmg(), color, style); b.setPos(o.x, o.y - 0.2, o.z); b.shoot(v.x, v.y + 0.05, v.z, 1.2f, 2f); lv.addFreshEntity(b);
            }
        };
    }

    /** Ring shockwave around the creature (or ahead by `ahead` blocks): damage falls off, launches upward, optional effect. */
    static AttackSpec.Custom quake(float ahead, float lift, MobEffect eff, ParticleOptions puff) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv) || t != hit(s)) return;
            m.playSound(SoundEvents.GENERIC_EXPLODE, 1.5f, 0.6f);
            Vec3 c = m.position().add(Fx.flat(m).scale(ahead)); double r = s.reach();
            for (LivingEntity e : Fx.foes(m, c, r)) {
                Fx.hit(m, e, s.dmg() * (float) (1 - 0.4 * e.position().distanceTo(c) / r), 0.8f, e.position().subtract(c));
                e.setDeltaMovement(e.getDeltaMovement().add(0, lift, 0)); e.hurtMarked = true;
                if (eff != null) e.addEffect(new MobEffectInstance(eff, 60, 1));
            }
            for (int i = 0; i < 48; i++) { double a = i / 48.0 * Mth.TWO_PI; lv.sendParticles(puff, c.x + Math.cos(a) * r * 0.7, m.getY() + 0.15, c.z + Math.sin(a) * r * 0.7, 0, Math.cos(a), 0.1, Math.sin(a), 0.25); }
        };
    }

    /** Cone of dust/breath in front: damage + effect, particles throughout the strike. */
    static AttackSpec.Custom cone(ParticleOptions puff, MobEffect eff, int dur) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv)) return;
            Vec3 look = Fx.flat(m);
            if (t == hit(s)) { m.playSound(SoundEvents.PHANTOM_FLAP, 2f, 0.7f); for (LivingEntity e : Fx.arc(m, s.reach(), 0.35)) { Fx.hit(m, e, s.dmg(), 0.4f, look); e.addEffect(new MobEffectInstance(eff, dur, 0)); } }
            if (t >= hit(s) && t < hit(s) + s.strike()) { Vec3 o = m.getEyePosition().add(look.scale(1.0 + (t - hit(s)) * 0.4)); lv.sendParticles(puff, o.x, o.y - 0.3, o.z, 8, 0.6, 0.4, 0.6, 0.02); }
        };
    }

    /** Strike the ground under the target from range (stilt/spike from below). */
    static AttackSpec.Custom skewer(ParticleOptions puff) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv) || m.getTarget() == null) return;
            Vec3 c = m.getTarget().position();
            if (t < hit(s) && t % 3 == 0) lv.sendParticles(ParticleTypes.CRIT, c.x, c.y + 0.1, c.z, 6, 0.6, 0, 0.6, 0.02);
            if (t != hit(s)) return;
            m.playSound(SoundEvents.TRIDENT_HIT_GROUND, 2f, 0.5f);
            for (LivingEntity e : Fx.foes(m, c, 1.8)) { Fx.hit(m, e, s.dmg(), 0, Vec3.ZERO); e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0)); e.hurtMarked = true; }
            for (int i = 0; i < 10; i++) lv.sendParticles(puff, c.x, c.y + i * 0.3, c.z, 3, 0.15, 0.1, 0.15, 0.01);
        };
    }

    /** Leap at target and land with a splash (belly flop / pop-out). */
    static AttackSpec.Custom flop(float upV, ParticleOptions puff) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv)) return;
            if (t == hit(s)) { Vec3 d = m.getTarget() != null ? m.getTarget().position().subtract(m.position()) : Fx.flat(m); Vec3 h = new Vec3(d.x, 0, d.z).normalize().scale(Math.min(1.2, 0.3 + new Vec3(d.x, 0, d.z).length() * 0.12));
                m.setDeltaMovement(h.x, upV, h.z); m.hasImpulse = true; m.playSound(SoundEvents.SLIME_JUMP, 1.5f, 0.6f); }
            if (t > hit(s) + 3 && t <= hit(s) + s.strike() && (m.onGround() || t == hit(s) + s.strike()) && m.hitOnce.add(-1)) {
                m.playSound(SoundEvents.SLIME_SQUISH, 2f, 0.5f);
                for (LivingEntity e : Fx.foes(m, m.position(), s.reach())) { Fx.hit(m, e, s.dmg(), 0.9f, e.position().subtract(m.position())); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2)); }
                lv.sendParticles(puff, m.getX(), m.getY() + 0.2, m.getZ(), 30, s.reach() * 0.4, 0.1, s.reach() * 0.4, 0.05);
            }
        };
    }

    // ================================================================= 1. COIL WIDOW (boss) – wind-up tin spider-matron with telescoping spring arms
    static CreatureDef coilWidow() {
        int brass = 0xc9a24a, teal = 0x2f8f8a;
        CreatureDef d = CreatureDef.of("mommy_long_legs", "Mommy Long Legs", "マミー・ロングレッグス").size(1.8f, 4.6f).hp(520).dmg(12).speed(0.33).kbRes(0.9).armor(6).egg(teal, brass).boss();
        return d
                .atk(Atk.SWIPE, 12, 4.5f, 0, 30).anim((p, e, w, s, r, a) -> { // two-armed claw rake: coil back right, scythe across
                    p.rot("body", 0.1f, -0.6f, 0, -0.25f, 0.75f, 0, w, s, r); p.pos("body", 0, -2, 2, 0, -3, -4, w, s, r);
                    p.rot("armR", 2.7f, -0.4f, 0.6f, 1.3f, 1.4f, 0.1f, w, s, r); p.rot("armR2", 2.3f, -0.2f, 0.7f, 1.2f, 1.2f, 0, w, s, r);
                    p.rot("armL", 0.6f, 0, -0.5f, 1.1f, 0.5f, -0.2f, w, s, r); p.rot("armL2", 0.3f, 0, -0.5f, 0.9f, 0.4f, 0, w, s, r);
                    p.rot("head", 0.2f, 0.5f, 0, -0.2f, -0.5f, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -0.6f, 0, 0, w, s, r);
                })
                .atk(Atk.WHIP, 11, 9f, 2f, 70).anim((p, e, w, s, r, a) -> { // spring lash: compress the coil, then fire it out like a slinky
                    p.rot("armR", 2.9f, 0.2f, 0.4f, 1.6f, 0, 0, w, s, r); p.scl("armR", 1, 0.6f, 1, 1, 3.2f, 1, w, s, r);
                    p.rot("body", 0.25f, -0.5f, 0, -0.45f, 0.35f, 0, w, s, r); p.pos("body", 0, -1, 3, 0, 0, -5, w, s, r);
                    p.rot("armL", 0.3f, 0, -0.9f, 0.5f, 0, -0.5f, w, s, r); p.rot("head", 0.3f, -0.3f, 0, -0.1f, 0.2f, 0, w, s, r);
                    if (s > 0 && r <= 0) p.add("armR", 0, Mth.sin(a * 2.5f) * 0.12f, 0); // spring wobble
                })
                .custom(8, 15f, 4f, 160, 16, 18, 12, reel(ParticleTypes.CRIT), (p, e, w, s, r, a) -> { // Spring Snare: all four arms shoot out, then reel the prey in
                    for (String n : new String[]{"armL", "armR", "armL2", "armR2"}) {
                        float sg = n.startsWith("armL") ? -1 : 1;
                        p.rot(n, 2.6f, 0, 0.9f * sg, 1.55f, -0.1f * sg, 0.05f * sg, w, s, r);
                        float[] g = p.g(n); if (s > 0 && r <= 0) g[7] = 4.2f - 3.2f * Pose_e(s); else if (w < 1) g[7] = 1 - 0.3f * w;
                    }
                    p.rot("body", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, -3, 4, 0, -1, -2, w, s, r);
                    p.rot("head", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.8f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) p.add("body", 0, 0, Mth.sin(a * 1.7f) * 0.06f); // straining while reeling
                })
                .atk(Atk.GRAB, 9, 3.5f, 0, 180, 60, "").anim((p, e, w, s, r, a) -> { // wrap all arms round the victim, hoist up to the lens
                    for (String n : new String[]{"armL", "armR", "armL2", "armR2"}) { float sg = n.startsWith("armL") ? -1 : 1; p.rot(n, 1.3f, 0, 1.3f * sg, 1.6f, 0.35f * sg, -0.3f * sg, w, s, r); }
                    p.rot("body", 0.3f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, -4, 3, 0, 4, -3, w, s, r);
                    p.rot("head", 0.3f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r);
                    if (s >= 1 && r <= 0) { p.add("head", 0, Mth.sin(a * 0.6f) * 0.25f, Mth.sin(a * 0.9f) * 0.15f); p.add("armR", Mth.sin(a * 1.2f) * 0.1f, 0, 0); p.add("armL", -Mth.sin(a * 1.2f) * 0.1f, 0, 0); }
                })
                .atk(Atk.POUNCE, 13, 11f, 4f, 140).anim((p, e, w, s, r, a) -> { // spider drop: squat on all legs, spring up, arms splayed down
                    p.pos("body", 0, -10, 2, 0, 6, -8, w, s, r); p.rot("body", 0.35f, 0, 0, -0.8f, 0, 0, w, s, r);
                    for (String n : new String[]{"armL", "armR", "armL2", "armR2"}) { float sg = n.startsWith("armL") ? -1 : 1; p.rot(n, -0.6f, 0, 1.5f * sg, 2.2f, 0, 0.7f * sg, w, s, r); }
                    for (String n : new String[]{"legL", "legR", "legL2", "legR2"}) { float sg = n.startsWith("legL") ? -1 : 1; p.rot(n, 0, 0, -0.5f * sg, 0, 0, 0.4f * sg, w, s, r); }
                    p.rot("head", 0.5f, 0, 0, 0.7f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.9f, 0, 0, w, s, r);
                });
    }

    /** smoothstep (Pose.ease) without importing the client package at class-init time of server code paths. */
    static float Pose_e(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }

    // ================================================================= 2. COIL HATCHLING – fist-sized tin spiderling
    static CreatureDef coilHatchling() {
        int brass = 0xc9a24a, teal = 0x2f8f8a;
        CreatureDef d = CreatureDef.of("mini_mommy", "Mini Mommy", "ミニ・マミー").size(0.8f, 0.7f).hp(26).dmg(4).speed(0.38).egg(brass, teal).spawn(2);
 // feeler-pincers
        return d
                .atk(Atk.BITE, 4, 1.8f, 0, 20).anim((p, e, w, s, r, a) -> {
                    p.rot("body", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, -1, 2, 0, 0, -4, w, s, r);
                    p.rot("jaw", -0.9f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("armL", 0, -0.6f, 0, 0, 0.3f, 0, w, s, r); p.rot("armR", 0, 0.6f, 0, 0, -0.3f, 0, w, s, r);
                })
                .atk(Atk.POUNCE, 5, 6f, 2f, 70).anim((p, e, w, s, r, a) -> {
                    p.pos("body", 0, -3, 1, 0, 2, -3, w, s, r); p.rot("body", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.9f, 0, 0, w, s, r);
                    for (String n : new String[]{"legL", "legR", "legL2", "legR2", "legL3", "legR3"}) { float sg = n.startsWith("legL") ? -1 : 1; p.rot(n, 0, 0, 0.5f * sg, 0, 0, -0.6f * sg, w, s, r); }
                })
                .custom(3, 7f, 2.5f, 90, 10, 10, 8, reel(ParticleTypes.CRIT), (p, e, w, s, r, a) -> { // tiny spring-feeler snag
                    p.rot("armR", 0, 0.3f, 0, 0, 0, 0, w, s, r); p.scl("armR", 1, 1, 0.6f, 1, 1, 4f, w, s, r); p.rot("body", 0.2f, 0, 0, -0.2f, 0, 0, w, s, r);
                    p.rot("keyBow", 0, 0, 0, 0, 0, 6f, w, s, r);
                });
    }

    // ================================================================= 3. COIL PATRIARCH (giant boss) – stilt-legged tin gentleman
    static CreatureDef coilPatriarch() {
        int brass = 0xc9a24a, navy = 0x23305e;
        CreatureDef d = CreatureDef.of("mama_long_legs", "Mama Long Legs", "ママ・ロングレッグス").size(2.4f, 7.2f).hp(950).dmg(15).speed(0.3).kbRes(1.0).armor(10).egg(navy, brass).boss();
        return d
                .atk(Atk.STOMP, 15, 5f, 0, 50).anim((p, e, w, s, r, a) -> { // lift a whole stilt leg high and drive it down
                    p.rot("legR", 1.6f, 0, -0.2f, -0.05f, 0, 0, w, s, r); p.rot("legL", -0.2f, 0, 0.05f, 0.15f, 0, 0, w, s, r);
                    p.rot("body", 0.2f, 0.2f, 0.12f, -0.3f, 0, -0.05f, w, s, r); p.pos("body", 0, 2, 2, 0, -5, -3, w, s, r);
                    p.rot("armL", 0.4f, 0, -0.9f, 0.2f, 0, -0.3f, w, s, r); p.rot("armR", 0.6f, 0, 0.8f, 0.1f, 0, 0.3f, w, s, r);
                    p.rot("head", 0.3f, 0, 0, -0.35f, 0, 0, w, s, r);
                })
                .atk(Atk.SLAM, 16, 5.5f, 0, 90).anim((p, e, w, s, r, a) -> { // two-handed cane smash
                    p.rot("armR", 3.0f, 0, -0.3f, 0.7f, 0, 0.2f, w, s, r); p.rot("armL", 3.0f, 0, 0.3f, 0.7f, 0, -0.2f, w, s, r);
                    p.rot("body", 0.4f, 0, 0, -0.7f, 0, 0, w, s, r); p.pos("body", 0, 3, 4, 0, -8, -8, w, s, r);
                    p.rot("head", 0.4f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r);
                    p.rot("legL", -0.2f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("legR", 0.1f, 0, 0, -0.4f, 0, 0, w, s, r);
                })
                .custom(14, 16f, 5f, 110, 22, 4, 16, skewer(ParticleTypes.CRIT), (p, e, w, s, r, a) -> { // Stilt Skewer: rear back, spike erupts under the target
                    p.rot("legR", 0.3f, 0, 0, -0.6f, 0, 0, w, s, r); p.pos("legR", 0, 6, 0, 0, -10, 0, w, s, r);
                    p.rot("body", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("armR", 2.2f, 0, 0.4f, 1.0f, 0, 0, w, s, r); p.rot("head", 0.4f, 0, 0, -0.5f, 0, 0, w, s, r);
                    if (w < 1) p.add("body", 0, 0, Mth.sin(a * 2f) * 0.03f * w);
                })
                .atk(Atk.SUMMON, 0, 18f, 4f, 360, 3, "mini_mommy").anim((p, e, w, s, r, a) -> { // wind his own key, spring the brood loose
                    p.rot("keyBow", 0, 0, 0, 0, 0, 9f, w, s, r); p.rot("armR", 2.2f, -0.8f, -0.6f, 0.4f, 0, 1.2f, w, s, r); p.rot("armL", 0.2f, 0, -1.1f, 0.4f, 0, -1.2f, w, s, r);
                    p.rot("head", -0.3f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.9f, 0, 0, w, s, r);
                })
                .atk(Atk.CHARGE, 13, 16f, 6f, 220).anim((p, e, w, s, r, a) -> { // hat-first ram on clattering stilts
                    p.rot("body", -0.2f, 0, 0, -0.7f, 0, 0, w, s, r); p.rot("head", 0.2f, 0, 0, 0.4f, 0, 0, w, s, r);
                    p.rot("armR", -0.6f, 0, 0.3f, -1.2f, 0, 0.2f, w, s, r); p.rot("armL", -0.6f, 0, -0.3f, -1.2f, 0, -0.2f, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(a * 1.1f) * 0.7f; p.g("legR")[0] = q; p.g("legL")[0] = -q; }
                });
    }

    // ================================================================= 4. BOLSTERPEDE (boss) – crawler stitched from striped bolster pillows
    static CreatureDef bolsterpede() {
        int lilac = 0x9a7fd1, mint = 0x8fd6b5;
        CreatureDef d = CreatureDef.of("pj_pug_a_pillar", "PJ Pug-a-Pillar", "PJパグ・ア・ピラー").size(2.2f, 2.4f).hp(560).dmg(12).speed(0.36).kbRes(0.85).armor(4).egg(lilac, mint).boss();
        return d
                .atk(Atk.BITE, 12, 3.5f, 0, 26).anim((p, e, w, s, r, a) -> { // rear back, gape, snap down
                    p.rot("body", 0.45f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, 4, 4, 0, -2, -8, w, s, r);
                    p.rot("head", 0.4f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("jaw", 0.9f, 0, 0, -0.05f, 0, 0, w, s, r);
                    p.rot("mandibleL", 0, -0.7f, 0, 0, 0.4f, 0, w, s, r); p.rot("mandibleR", 0, 0.7f, 0, 0, -0.4f, 0, w, s, r);
                    p.rot("seg1", -0.3f, 0, 0, 0.25f, 0, 0, w, s, r);
                })
                .custom(7, 14f, 4f, 80, 14, 6, 12, volley(0xf3efe6, "slow", 5, 0.8f), (p, e, w, s, r, a) -> { // Feather Spit: inflate, cough a fan of stuffing
                    p.rot("body", 0.6f, 0, 0, -0.1f, 0, 0, w, s, r); p.pos("body", 0, 6, 3, 0, 2, -2, w, s, r);
                    p.scl("body", 1.15f, 1.15f, 1.1f, 0.9f, 0.9f, 1.05f, w, s, r); p.rot("jaw", 0.2f, 0, 0, 1.1f, 0, 0, w, s, r);
                    p.rot("seg1", -0.5f, 0, 0, -0.2f, 0, 0, w, s, r);
                })
                .atk(Atk.SLAM, 14, 5f, 0, 90).anim((p, e, w, s, r, a) -> { // rear the whole front half up like a cobra, crash down
                    p.rot("body", 1.1f, 0, 0, -0.5f, 0, 0, w, s, r); p.pos("body", 0, 16, 6, 0, -4, -10, w, s, r);
                    p.rot("seg1", -0.7f, 0, 0, 0.4f, 0, 0, w, s, r); p.rot("seg2", -0.3f, 0, 0, 0.1f, 0, 0, w, s, r);
                    p.rot("head", -0.5f, 0, 0, 0.4f, 0, 0, w, s, r); p.rot("jaw", 0.5f, 0, 0, 0.9f, 0, 0, w, s, r);
                    p.rot("armL", 2.2f, 0, -0.5f, 0.5f, 0, 0, w, s, r); p.rot("armR", 2.2f, 0, 0.5f, 0.5f, 0, 0, w, s, r);
                })
                .atk(Atk.CHARGE, 12, 15f, 5f, 160).anim((p, e, w, s, r, a) -> { // head-down wriggling rush
                    p.rot("body", -0.1f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, -2, 3, 0, -3, -2, w, s, r); p.rot("head", 0.1f, 0, 0, 0.3f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) for (int i = 1; i <= 5; i++) p.add("seg" + i, 0, Mth.sin(a * 1.4f - i) * 0.35f, 0);
                })
                .atk(Atk.GAS, 4, 6f, 0, 240, 1, "").anim((p, e, w, s, r, a) -> { // shake out a cloud of stale pillow dust
                    p.scl("body", 1, 1, 1, 1.12f, 1.1f, 1.1f, w, s, r); p.rot("jaw", 0.2f, 0, 0, 0.9f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) for (int i = 1; i <= 5; i++) p.add("seg" + i, 0, 0, Mth.sin(a * 2.2f + i) * 0.2f);
                });
    }

    // ================================================================= 5. CRANK CRATE – wooden crate, brass crank, spring-necked paper-lantern head
    static CreatureDef crankCrate() {
        int green = 0x3f8a4e, brass = 0xc9a24a;
        CreatureDef d = CreatureDef.of("nightmare_boxy_boo", "Nightmare Boxy Boo", "ナイトメア・ボクシーブー").size(1.2f, 2.4f).hp(95).dmg(7).speed(0.3).kbRes(0.6).armor(3).egg(green, brass).spawn(1);
        return d
                .custom(8, 3.5f, 0, 60, 12, 4, 14, quake(0, 0.75f, null, ParticleTypes.POOF), (p, e, w, s, r, a) -> { // Pop Goes: crank winds, head bursts up, lid flies open
                    p.rot("crank", 0, 0, 0, 7f, 0, 0, w, s, r); p.pos("body", 0, -8, 0, 0, 14, 0, w, s, r); p.scl("body", 1, 0.5f, 1, 1, 2.2f, 1, w, s, r);
                    p.rot("lid", 0, 0, 0, -2.2f, 0, 0, w, s, r); p.rot("armL", 0, 0, -0.2f, 2.8f, 0, -0.6f, w, s, r); p.rot("armR", 0, 0, 0.2f, 2.8f, 0, 0.6f, w, s, r);
                    p.rot("jaw", 0, 0, 0, 0.8f, 0, 0, w, s, r); if (w < 1) p.add("box", 0, 0, Mth.sin(a * 3f) * 0.05f * w);
                })
                .atk(Atk.WHIP, 7, 7f, 0, 50).anim((p, e, w, s, r, a) -> { // accordion punch
                    p.rot("armR", 1.0f, 0.2f, 0.3f, 1.57f, 0, 0, w, s, r); p.scl("armR", 1, 0.5f, 1, 1, 3.0f, 1, w, s, r);
                    p.rot("body", 0, -0.4f, 0, -0.2f, 0.3f, 0, w, s, r); p.pos("body", 0, 0, 0, 0, 4, 0, w, s, r);
                    p.rot("head", 0, -0.3f, 0, -0.2f, 0.2f, 0, w, s, r);
                })
                .atk(Atk.GRAB, 6, 3f, 0, 140, 40, "").anim((p, e, w, s, r, a) -> { // stuff the victim towards the box mouth
                    p.rot("armL", 1.2f, 0, -1.1f, 1.6f, 0.3f, 0.1f, w, s, r); p.rot("armR", 1.2f, 0, 1.1f, 1.6f, -0.3f, -0.1f, w, s, r);
                    p.rot("lid", 0, 0, 0, -1.6f, 0, 0, w, s, r); p.pos("body", 0, 0, 0, 0, 6, -2, w, s, r); p.rot("head", 0, 0, 0, 0.4f, 0, 0, w, s, r);
                    if (s >= 1 && r <= 0) p.add("lid", Mth.sin(a * 1.5f) * 0.4f, 0, 0);
                })
                .atk(Atk.CLAP, 6, 3f, 0, 80).anim((p, e, w, s, r, a) -> { // lid snap: whole crate tips forward, lid slams like a jaw
                    p.rot("lid", -1.8f, 0, 0, 0.1f, 0, 0, w, s, r);
                    p.rot("box", 0.3f, 0, 0, -0.25f, 0, 0, w, s, r); p.pos("body", 0, 6, 0, 0, -6, 0, w, s, r);
                });
    }

    // ================================================================= 6. BRICKREX – snap-brick toy dinosaur
    static CreatureDef brickrex() {
        int yel = 0xf2b51c, blue = 0x2b6fd6;
        CreatureDef d = CreatureDef.of("bron", "Bron", "ブロン").size(1.6f, 2.6f).hp(170).dmg(9).speed(0.33).kbRes(0.7).armor(5).egg(yel, blue).spawn(1);
        return d
                .atk(Atk.BITE, 10, 3f, 0, 24).anim((p, e, w, s, r, a) -> { // neck coils back, lunges down, jaws snap
                    p.rot("body", 0.15f, 0, 0, -0.25f, 0, 0, w, s, r); p.pos("body", 0, 0, 3, 0, -1, -5, w, s, r);
                    p.rot("neck", 0.5f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("jaw", 0.9f, 0, 0, 0f, 0, 0, w, s, r);
                    p.rot("tail", -0.2f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("legL", -0.3f, 0, 0, 0.3f, 0, 0, w, s, r);
                })
                .atk(Atk.STOMP, 9, 4f, 0, 70).anim((p, e, w, s, r, a) -> { // rear up on one leg, brick-crash stomp
                    p.rot("body", 0.4f, 0, 0.1f, -0.2f, 0, 0, w, s, r); p.rot("legR", 1.3f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("legL", -0.3f, 0, 0, 0.2f, 0, 0, w, s, r);
                    p.rot("head", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.6f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("tail", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r);
                })
                .atk(Atk.CHARGE, 10, 13f, 4f, 150).anim((p, e, w, s, r, a) -> { // head down, tail stiff, stampede
                    p.rot("body", 0.1f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("neck", -0.2f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("head", 0.2f, 0, 0, 0.3f, 0, 0, w, s, r);
                    p.rot("tail", 0.1f, 0, 0, 0.25f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) { float q = Mth.sin(a * 1.4f) * 1.0f; p.g("legR")[0] = q; p.g("legL")[0] = -q; p.add("body", 0, 0, Mth.sin(a * 1.4f) * 0.06f); }
                })
                .atk(Atk.SPIN, 7, 4.5f, 0, 110).anim((p, e, w, s, r, a) -> { // tail-sweep pirouette
                    p.rot("body", 0, 0.6f, 0, 0, 0, 0, w, s, r); p.rot("tail", 0.2f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("tail2", 0, -0.4f, 0, 0, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) p.g("body")[1] += s * Mth.TWO_PI * 2;
                })
                .atk(Atk.SCREAM, 2, 8f, 0, 300).anim((p, e, w, s, r, a) -> { // toy-speaker roar
                    p.rot("neck", 0.4f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("jaw", 0.4f, 0, 0, 1.0f, 0, 0, w, s, r);
                    p.rot("armL", 0, 0, 0, 0.8f, 0, -0.6f, w, s, r); p.rot("armR", 0, 0, 0, 0.8f, 0, 0.6f, w, s, r);
                    if (s > 0 && r <= 0) p.add("head", 0, Mth.sin(a * 3f) * 0.08f, Mth.sin(a * 2.7f) * 0.08f);
                });
    }

    // ================================================================= 7. GRUBLET – chubby larva doll in a frilled bonnet, ring-mouth
    static CreatureDef grublet() {
        int cream = 0xefe0c4, bonnet = 0x8ec9e8;
        CreatureDef d = CreatureDef.of("mini_pj", "Mini PJ", "ミニPJ").size(0.8f, 1.1f).hp(34).dmg(4).speed(0.26).egg(cream, bonnet).spawn(2);
        return d
                .atk(Atk.BITE, 4, 1.8f, 0, 22).anim((p, e, w, s, r, a) -> { // rear up like a grub, chomp
                    p.rot("body", 0.4f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("jaw", 0.9f, 0, 0, 0, 0, 0, w, s, r);
                    p.scl("body", 0.9f, 1.1f, 1.1f, 1.05f, 0.95f, 0.9f, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -3, w, s, r);
                })
                .custom(5, 3f, 1.5f, 90, 12, 12, 10, flop(0.55f, ParticleTypes.ITEM_SLIME), (p, e, w, s, r, a) -> { // Belly Flop: squash, spring, flatten on landing
                    p.scl("body", 1.2f, 0.7f, 1.2f, 1, 1, 1, w, s, r); p.rot("body", 0, 0, 0, -0.4f, 0, 0, w, s, r);
                    if (r > 0 && r < 0.5f) p.g("body")[7] *= 0.7f + 0.6f * r;
                    p.rot("tail", 0, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("armL", 0, 0, 0, 0, 0, -1.2f, w, s, r); p.rot("armR", 0, 0, 0, 0, 0, 1.2f, w, s, r);
                })
                .custom(3, 9f, 2.5f, 70, 12, 2, 10, volley(0x9bd34f, "slow", 1, 0), (p, e, w, s, r, a) -> { // sticky goo spit
                    p.rot("head", -0.5f, 0, 0, 0.2f, 0, 0, w, s, r); p.rot("jaw", 0.3f, 0, 0, 1.0f, 0, 0, w, s, r); p.scl("head", 1.1f, 1.1f, 1.1f, 0.95f, 0.95f, 0.95f, w, s, r);
                    p.rot("body", 0.2f, 0, 0, -0.1f, 0, 0, w, s, r);
                });
    }

    // ================================================================= 8. SCRIBBLE BONES – a crayon doodle of a skeleton, flat as paper
    static CreatureDef scribbleBones() {
        int paper = 0xf7f3e8, ink = 0x22222b;
        CreatureDef d = CreatureDef.of("doodle_bones", "Doodle Bones", "ドゥードル・ボーンズ").size(0.7f, 2.0f).hp(48).dmg(5).speed(0.34).egg(paper, ink).spawn(2);
        return d
                .atk(Atk.SWIPE, 5, 2.5f, 0, 22).anim((p, e, w, s, r, a) -> { // crayon-slash: scratch a jagged line through the air
                    p.rot("armR", 2.6f, -0.8f, 0.4f, 0.8f, 1.2f, -0.3f, w, s, r); p.rot("body", 0, -0.5f, 0, -0.1f, 0.7f, 0, w, s, r);
                    p.rot("head", 0, 0.4f, 0, 0, -0.4f, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.5f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) p.add("armR", Mth.sin(a * 6f) * 0.3f, 0, 0); // scribbling zig-zag
                })
                .custom(4, 12f, 3f, 50, 10, 2, 10, volley(0xf7f3e8, "", 3, 0.5f), (p, e, w, s, r, a) -> { // rip off ribs and throw them
                    p.rot("armR", -0.4f, 0, 0.3f, 2.6f, 0, 0, w, s, r); p.rot("armL", 1.2f, 0.4f, 0, 0.3f, 0, -0.5f, w, s, r);
                    p.rot("body", 0, 0.5f, 0, -0.2f, -0.4f, 0, w, s, r); p.pos("rib2", 0, 0, 0, 0, 0, -2, w, s, r); p.scl("rib2", 1, 1, 1, 0.01f, 1, 1, w, s, r);
                })
                .custom(6, 7f, 2f, 90, 10, 12, 10, flop(0.45f, ParticleTypes.ASH), (p, e, w, s, r, a) -> { // Fold & Pop: crumple flat like paper, unfold mid-air onto the target
                    p.scl("body", 1, 0.3f, 1, 1.05f, 1.1f, 1, w, s, r); p.scl("legL", 1, 0.3f, 1, 1, 1, 1, w, s, r); p.scl("legR", 1, 0.3f, 1, 1, 1, 1, w, s, r);
                    p.pos("body", 0, -8, 0, 0, 3, -3, w, s, r); p.rot("armL", 0, 0, 0, 3.0f, 0, -0.4f, w, s, r); p.rot("armR", 0, 0, 0, 3.0f, 0, 0.4f, w, s, r);
                    if (s > 0 && r <= 0) p.g("body")[0] -= s * Mth.TWO_PI;
                })
                .atk(Atk.SPIN, 3, 2.5f, 0, 100).anim((p, e, w, s, r, a) -> { // spinning bone pinwheel
                    p.rot("armL", 0, 0, 0, 0, 0, -1.57f, w, s, r); p.rot("armR", 0, 0, 0, 0, 0, 1.57f, w, s, r); p.rot("head", 0.2f, 0, 0, -0.1f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) p.g("body")[1] += s * Mth.TWO_PI * 4;
                });
    }

    // ================================================================= 9. GUMDROP TABBY – a cat built from gumdrops, candy-cane tail, wrapper bow
    static CreatureDef gumdropTabby() {
        int orange = 0xff8f3a, cherry = 0xe2324a;
        CreatureDef d = CreatureDef.of("candy_cat", "Candy Cat", "キャンディ・キャット").size(0.8f, 1.3f).hp(40).dmg(5).speed(0.37).egg(orange, cherry).spawn(2);
        return d
                .atk(Atk.SWIPE, 5, 2.2f, 0, 18).anim((p, e, w, s, r, a) -> { // rear up, double paw rake
                    p.rot("body", 0.6f, 0, 0, 0.2f, 0, 0, w, s, r); p.pos("body", 0, 3, 2, 0, 1, -2, w, s, r);
                    p.rot("armR", 2.4f, -0.3f, 0.3f, 0.6f, 0.4f, 0, w, s, r); p.rot("armL", 1.8f, 0.3f, -0.3f, 1.2f, -0.2f, 0, w, s, r);
                    p.rot("head", -0.3f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("jaw", 0.5f, 0, 0, 0.7f, 0, 0, w, s, r); p.rot("tail", 0.5f, 0, 0, -0.3f, 0, 0, w, s, r);
                })
                .atk(Atk.POUNCE, 6, 7f, 2.5f, 60).anim((p, e, w, s, r, a) -> { // butt-wiggle then leap
                    p.pos("body", 0, -3, 2, 0, 3, -4, w, s, r); p.rot("body", 0.2f, 0, 0, -0.3f, 0, 0, w, s, r);
                    if (w > 0 && s <= 0) p.add("body", 0, 0, Mth.sin(a * 2.5f) * 0.12f * w);
                    p.rot("armL", -0.5f, 0, 0, 2.2f, 0, 0, w, s, r); p.rot("armR", -0.5f, 0, 0, 2.2f, 0, 0, w, s, r); p.rot("legL2", 0.5f, 0, 0, -1.0f, 0, 0, w, s, r); p.rot("legR2", 0.5f, 0, 0, -1.0f, 0, 0, w, s, r);
                    p.rot("jaw", 0, 0, 0, 0.8f, 0, 0, w, s, r);
                })
                .atk(Atk.BITE, 5, 1.8f, 0, 30).anim((p, e, w, s, r, a) -> {
                    p.rot("head", -0.3f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.9f, 0, 0, 0, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, -1, -3, w, s, r);
                })
                .custom(3, 10f, 3f, 80, 12, 2, 10, volley(0xe2324a, "slow", 3, 0.6f), (p, e, w, s, r, a) -> { // hack up a hairball of sticky gumdrops
                    p.rot("body", 0.2f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("head", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.2f, 0, 0, 1.0f, 0, 0, w, s, r);
                    if (w > 0 && s <= 0) p.add("body", Mth.sin(a * 3f) * 0.08f * w, 0, 0); // retching heave
                });
    }

    // ================================================================= 10. MOTHMOUSE – fuzzy mouse with dusty moth wings and lamp antennae
    static CreatureDef mothmouse() {
        int wing = 0xd9cba5, eyeSpot = 0x3a6fd0;
        CreatureDef d = CreatureDef.of("loopsy_noodle", "Loopsy Noodle", "ルーピー・ヌードル").size(0.7f, 1.0f).hp(28).dmg(4).speed(0.4).egg(wing, eyeSpot).spawn(2);
        return d
                .atk(Atk.BITE, 4, 1.6f, 0, 18).anim((p, e, w, s, r, a) -> {
                    p.rot("head", -0.3f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.8f, 0, 0, 0, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -3, w, s, r);
                    p.rot("wingL", 0, 0, 0.3f, 0, 0, -0.4f, w, s, r); p.rot("wingR", 0, 0, -0.3f, 0, 0, 0.4f, w, s, r);
                })
                .custom(3, 5f, 0, 120, 14, 14, 10, cone(ParticleTypes.WHITE_ASH, MobEffects.BLINDNESS, 80), (p, e, w, s, r, a) -> { // Wing Dust: wings fold high, then beat a blinding cloud
                    p.rot("wingL", 0, 0, -1.2f, 0, 0, 0, w, s, r); p.rot("wingR", 0, 0, 1.2f, 0, 0, 0, w, s, r); p.pos("body", 0, 0, 0, 0, 4, 0, w, s, r);
                    if (s > 0 && r <= 0) { float f = Mth.sin(a * 2.4f) * 1.1f; p.add("wingL", 0, 0, f); p.add("wingR", 0, 0, -f); }
                    p.rot("antennaL", 0, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("antennaR", 0, 0, 0, -0.5f, 0, 0, w, s, r);
                })
                .atk(Atk.POUNCE, 5, 7f, 2f, 60).anim((p, e, w, s, r, a) -> { // fluttering dive
                    p.pos("body", 0, -2, 1, 0, 4, -3, w, s, r); p.rot("body", 0.2f, 0, 0, -0.5f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) { float f = Mth.sin(a * 2.8f) * 0.9f; p.add("wingL", 0, 0, f); p.add("wingR", 0, 0, -f); }
                    p.rot("armL", 0, 0, 0, 1.5f, 0, 0, w, s, r); p.rot("armR", 0, 0, 0, 1.5f, 0, 0, w, s, r);
                })
                .atk(Atk.SHOOT, 3, 10f, 3f, 70, 0xfff2a0, "blind").anim((p, e, w, s, r, a) -> { // flick a spark from the antenna bulbs
                    p.rot("head", -0.4f, 0, 0, 0.2f, 0, 0, w, s, r); p.rot("antennaL", 0, 0, -0.3f, 1.0f, 0, 0, w, s, r); p.rot("antennaR", 0, 0, 0.3f, 1.0f, 0, 0, w, s, r);
                    p.scl("bulbL", 1, 1, 1, 1.8f, 1.8f, 1.8f, w, s, r); p.scl("bulbR", 1, 1, 1, 1.8f, 1.8f, 1.8f, w, s, r);
                });
    }

    private BatchB() {}
}
