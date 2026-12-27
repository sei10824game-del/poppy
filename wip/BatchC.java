package com.poppy.mod.creature;

import com.poppy.mod.entity.Atk;
import com.poppy.mod.entity.Fx;
import com.poppy.mod.entity.PoppyBolt;
import com.poppy.mod.entity.PoppyMob;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Batch C – canon Poppy Playtime roster (see DEV_GUIDE.md). */
public final class BatchC {
    static final float P = (float) Math.PI;

    public static List<CreatureDef> all() {
        List<CreatureDef> l = new ArrayList<>();
        l.add(lullabyLynx());
        l.add(patchworkPup());
        l.add(brassMammoth());
        l.add(springJackalope());
        l.add(rumbleRooster());
        l.add(crayonKirin());
        l.add(truffleBoar());
        l.add(snuggleGrizzly());
        return l;
    }

    // ───────────────────────────── server-side helpers ─────────────────────────────
    static void snd(PoppyMob m, SoundEvent e, float vol, float pitch) { m.playSound(e, vol, pitch); }

    /** Radial shockwave at c: damage falls off with distance, launches upward. */
    static void ring(PoppyMob m, Vec3 c, double r, float dmg, double up, ParticleOptions pt) {
        if (!(m.level() instanceof ServerLevel lv)) return;
        for (LivingEntity e : Fx.foes(m, c, r)) {
            Fx.hit(m, e, dmg * (float) (1.0 - 0.5 * e.position().distanceTo(c) / r), 1.0f, e.position().subtract(c));
            e.setDeltaMovement(e.getDeltaMovement().add(0, up, 0)); e.hurtMarked = true;
        }
        for (int i = 0; i < 32; i++) { double a = i / 32.0 * Mth.TWO_PI; lv.sendParticles(pt, c.x + Math.cos(a) * r * 0.7, m.getY() + 0.15, c.z + Math.sin(a) * r * 0.7, 0, Math.cos(a), 0.05, Math.sin(a), 0.25); }
        lv.sendParticles(ParticleTypes.EXPLOSION, c.x, m.getY() + 0.3, c.z, 2, r * 0.25, 0, r * 0.25, 0);
    }

    /** Leap at the target when the windup ends, shockwave when landing. */
    static AttackSpec.Custom leapSlam(double up, double radius, ParticleOptions pt) {
        return (m, s, t) -> {
            if (t == s.wind() + 1) {
                snd(m, SoundEvents.SLIME_JUMP, 1.5f, 0.6f);
                Vec3 d = m.getTarget() != null ? m.getTarget().position().subtract(m.position()) : Fx.flat(m).scale(4);
                Vec3 h = new Vec3(d.x, 0, d.z); h = h.lengthSqr() < 1e-4 ? Vec3.ZERO : h.normalize().scale(Math.min(1.6, 0.3 + h.length() * 0.14));
                m.setDeltaMovement(h.x, up, h.z); m.hasImpulse = true;
            } else if (t > s.wind() + 4 && m.onGround() && m.hitOnce.add(-1)) {
                snd(m, SoundEvents.GENERIC_EXPLODE, 1.2f, 0.8f);
                ring(m, m.position(), radius, s.dmg(), 0.6, pt);
            }
        };
    }

    /** Hits in the front arc at the given strike-relative ticks (combo). */
    static AttackSpec.Custom combo(float kb, double up, SoundEvent e, int... at) {
        return (m, s, t) -> {
            for (int k = 0; k < at.length; k++) if (t == s.wind() + 1 + at[k]) {
                snd(m, e, 1.2f, 0.8f + k * 0.15f);
                Vec3 look = Fx.flat(m);
                for (LivingEntity f : Fx.arc(m, s.reach(), 0.2)) { Fx.hit(m, f, s.dmg() / at.length * 1.3f, kb, look); if (up > 0) { f.setDeltaMovement(f.getDeltaMovement().add(0, up, 0)); f.hurtMarked = true; } }
            }
        };
    }

    /** Straight lunge hitting everything along a line (horn / tusk thrust). */
    static AttackSpec.Custom thrust(float kb, double up, double lunge) {
        return (m, s, t) -> {
            if (t != s.wind() + 1 || !(m.level() instanceof ServerLevel lv)) return;
            Vec3 look = Fx.flat(m);
            m.setDeltaMovement(look.x * lunge, m.getDeltaMovement().y, look.z * lunge); m.hasImpulse = true;
            Vec3 a = m.position().add(0, m.getBbHeight() * 0.55, 0), b = a.add(look.scale(s.reach() + m.getBbWidth() * 0.5));
            for (int i = 0; i <= 10; i++) { Vec3 p = a.lerp(b, i / 10.0); lv.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0); }
            snd(m, SoundEvents.TRIDENT_THROW, 1.4f, 0.7f);
            for (LivingEntity e : Fx.line(m, a, b, 0.9)) { Fx.hit(m, e, s.dmg(), kb, look); e.setDeltaMovement(e.getDeltaMovement().add(0, up, 0)); e.hurtMarked = true; }
        };
    }

    /** Volley of bolts at the target, one per listed tick. */
    static AttackSpec.Custom volley(int color, String style, float speed, double lob, int... at) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv) || m.getTarget() == null) return;
            for (int k = 0; k < at.length; k++) if (t == s.wind() + 1 + at[k]) {
                snd(m, SoundEvents.EGG_THROW, 1.3f, 0.6f + k * 0.2f);
                Vec3 o = m.getEyePosition().subtract(0, 0.3, 0), d = m.getTarget().getEyePosition().subtract(o).normalize();
                float spread = (k - (at.length - 1) / 2f) * 0.12f;
                d = d.yRot(spread).add(0, lob, 0);
                PoppyBolt b = new PoppyBolt(lv, m, s.dmg(), color, style); b.setPos(o.x, o.y, o.z); b.shoot(d.x, d.y, d.z, speed, 1.5f); lv.addFreshEntity(b);
            }
        };
    }

    // ───────────────────────────── 1. Lullaby Lynx (boss) ─────────────────────────────
    /** Lanky nightcap-wearing lynx boss: sleep-mist breath, dream blink, double rake, pounce, star-lantern flare. */
    static CreatureDef lullabyLynx() {
        int indigo = 0x3b3a7a, gold = 0xf5d36b;
        Vector3f mistC = new Vector3f(0.55f, 0.75f, 1f);
        return CreatureDef.of("catnap", "CatNap", "キャットナップ").size(1.4f, 4.8f).hp(620).dmg(12).speed(0.33).kbRes(0.9).armor(6).egg(indigo, gold).boss()
                // double rake: right claw sweeps in, body twists, left claw back-hands
                .custom(12, 4.2f, 0, 34, 10, 10, 10, combo(0.9f, 0, SoundEvents.PLAYER_ATTACK_SWEEP, 0, 5), (p, e, w, s, r, age) -> {
                    float s1 = Mth.clamp(s * 2, 0, 1), s2 = Mth.clamp(s * 2 - 1, 0, 1);
                    p.rot("armR", 1.9f, -1.2f, 0.6f, 1.2f, 1.1f, 0.1f, w, s1, r);
                    p.rot("armL", 0.5f, 0, -0.4f, 1.6f, -1.2f, -0.2f, w, s2, r);
                    p.rot("body", -0.2f, -0.6f, 0, -0.35f, 0.5f * (1 - s2) - 0.4f * s2, 0, w, s, r);
                    p.rot("head", 0.15f, 0.4f, 0, 0.1f, -0.3f, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.5f, 0, 0, w, s, r);
                    p.pos("body", 0, -2, 3, 0, -3, -5, w, s, r); p.rot("legL", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("legR", -0.4f, 0, 0, 0.5f, 0, 0, w, s, r);
                })
                // pounce: sink low, tail flicks up, launch with both paws forward, land crouched
                .atk(Atk.POUNCE, 13, 11f, 3.5f, 140).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -10, 4, 0, 2, -12, w, s, r); p.rot("body", -0.7f, 0, 0, -1.25f, 0, 0, w, s, r);
                    p.rot("armL", 0.6f, 0, -0.3f, 2.9f, 0, -0.25f, w, s, r); p.rot("armR", 0.6f, 0, 0.3f, 2.9f, 0, 0.25f, w, s, r);
                    p.rot("legL", 1.3f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("legR", 1.3f, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.rot("head", 0.7f, 0, 0, 1.0f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.9f, 0, 0, w, s, r); p.rot("tail", -0.8f, 0, 0, 0.6f, 0, 0, w, s, r);
                    p.add("tail", 0, Mth.sin(age * 0.9f) * 0.3f * w * (1 - r), 0);
                })
                // lullaby mist: deep inhale (chest lantern swells), long sleepy exhale cone, leaves a drowsy blue cloud
                .custom(4, 9f, 2.5f, 260, 20, 26, 14, (m, s, t) -> {
                    if (!(m.level() instanceof ServerLevel lv)) return;
                    Vec3 look = Fx.flat(m);
                    if (t == 6) snd(m, SoundEvents.CAT_PURR, 3f, 0.4f);
                    if (t == s.wind() + 1) {
                        snd(m, SoundEvents.CAT_HISS, 3f, 0.5f);
                        AreaEffectCloud c = new AreaEffectCloud(lv, m.getX() + look.x * 3.5, m.getY(), m.getZ() + look.z * 3.5);
                        c.setOwner(m); c.setRadius(4f); c.setDuration(220); c.setRadiusPerTick(-0.004f); c.setParticle(new com.poppy.mod.entity.Mist(mistC, 2.4f));
                        c.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2)); c.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 160, 1));
                        c.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0)); c.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 0));
                        lv.addFreshEntity(c);
                    }
                    if (t > s.wind() && t <= s.wind() + s.strike()) {
                        Vec3 o = m.getEyePosition().subtract(0, 0.5, 0);
                        for (int i = 1; i <= 4; i++) { Vec3 q = o.add(look.scale(i * 1.6)); lv.sendParticles(new com.poppy.mod.entity.Mist(mistC, 2.2f), q.x, q.y - i * 0.25, q.z, 3, 0.25 * i, 0.2, 0.25 * i, 0.02); }
                        if (t % 6 == 0) for (LivingEntity f : Fx.arc(m, s.reach(), 0.55)) { f.hurt(m.damageSources().mobAttack(m), s.dmg()); f.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1)); }
                    }
                }, (p, e, w, s, r, age) -> {
                    p.rot("head", -0.5f, 0, 0, 0.35f, 0, 0, w, s, r); p.rot("jaw", 0.2f, 0, 0, 0.9f, 0, 0, w, s, r);
                    p.rot("body", 0.25f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, 1, 2, 0, -2, -2, w, s, r);
                    p.scl("body", 1.12f, 1.05f, 1.25f, 0.95f, 1, 0.9f, w, s, r);
                    p.scl("lantern", 1.8f, 1.8f, 1.8f, 1.2f, 1.2f, 1.2f, w, s, r);
                    p.rot("armL", 0.3f, 0, -0.7f, 0.9f, 0, -0.3f, w, s, r); p.rot("armR", 0.3f, 0, 0.7f, 0.9f, 0, 0.3f, w, s, r);
                    p.add("head", 0, Mth.sin(age * 0.5f) * 0.25f * s * (1 - r), 0); // sweeps the cone side to side
                })
                // dream blink: curls up and fades, reappears behind the target and rakes
                .custom(14, 16f, 5f, 220, 14, 6, 14, (m, s, t) -> {
                    if (!(m.level() instanceof ServerLevel lv)) return;
                    LivingEntity tg = m.getTarget();
                    if (t == s.wind() && tg != null) {
                        lv.sendParticles(ParticleTypes.REVERSE_PORTAL, m.getX(), m.getY() + 2, m.getZ(), 60, 0.6, 1.2, 0.6, 0.05);
                        Vec3 d = tg.position().subtract(m.position()); d = new Vec3(d.x, 0, d.z); d = d.lengthSqr() < 1e-4 ? Fx.flat(m) : d.normalize();
                        Vec3 to = tg.position().add(d.scale(1.6 + tg.getBbWidth() * 0.5));
                        m.teleportTo(to.x, tg.getY(), to.z);
                        float yaw = (float) (Mth.atan2(-(-d.x), -d.z) * Mth.RAD_TO_DEG);
                        m.setYRot(yaw); m.setYHeadRot(yaw); m.yBodyRot = yaw;
                        snd(m, SoundEvents.ENDERMAN_TELEPORT, 2f, 0.6f);
                        lv.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, tg.getY() + 2, to.z, 60, 0.6, 1.2, 0.6, 0.05);
                    }
                    if (t == s.wind() + 2) { snd(m, SoundEvents.PLAYER_ATTACK_STRONG, 1.5f, 0.6f);
                        for (LivingEntity f : Fx.arc(m, 3.8, 0.0)) { Fx.hit(m, f, s.dmg(), 1.1f, Fx.flat(m)); f.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0)); } }
                }, (p, e, w, s, r, age) -> {
                    float fade = w < 1 ? 1 - 0.75f * Pose_ease(w) : (s < 1 ? 0.25f + 0.75f * s * 3 : 1);
                    fade = Mth.clamp(fade, 0.25f, 1);
                    p.g("body")[6] = fade; p.g("body")[7] = fade; p.g("body")[8] = fade;
                    p.g("legL")[7] = fade; p.g("legR")[7] = fade;
                    p.rot("body", -0.9f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("armR", 0.4f, 0, 0.3f, 2.2f, 0.9f, 0, w, s, r); p.rot("armL", 0.4f, 0, -0.3f, 2.0f, -0.9f, 0, w, s, r);
                    p.rot("tail", -1.0f, 0, 0, 0.4f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.8f, 0, 0, w, s, r);
                })
                // star-lantern flare: cups the chest lantern and hurls a blinding star
                .atk(Atk.SHOOT, 9, 20f, 5f, 90, 0xf5d36b, "blind").anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 1.3f, 0.6f, 0, 1.7f, -0.2f, 0, w, s, r); p.rot("armR", 1.3f, -0.6f, 0, 2.0f, 0.5f, 0.3f, w, s, r);
                    p.rot("body", 0.3f, 0.3f, 0, -0.3f, -0.4f, 0, w, s, r); p.scl("lantern", 2.2f, 2.2f, 2.2f, 1f, 1f, 1f, w, s, r);
                    p.rot("head", 0.2f, 0, 0, -0.1f, 0, 0, w, s, r);
                })
                // call the pups: yowl with head thrown back
                .atk(Atk.SUMMON, 0, 18f, 0, 600, 2, "dogday").anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.9f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("jaw", 0.6f, 0, 0, 1.0f, 0, 0, w, s, r);
                    p.rot("armL", 0.3f, 0, -1.3f, 0.2f, 0, -0.9f, w, s, r); p.rot("armR", 0.3f, 0, 1.3f, 0.2f, 0, 0.9f, w, s, r);
                    p.rot("body", 0.25f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("tail", -1.0f, 0, 0, -0.6f, 0, 0, w, s, r);
                });
    }

    static float Pose_ease(float x) { return com.poppy.mod.client.Pose.ease(x); }

    // ───────────────────────────── 2. Patchwork Pup ─────────────────────────────
    /** Scrappy stitched-together terrier: claw flurry, lunging bite, leap, shoulder tackle. */
    static CreatureDef patchworkPup() {
        int tan = 0xc58a4b, blue = 0x4f7fb8;
        return CreatureDef.of("dogday", "DogDay", "ドッグデイ").size(0.9f, 2.3f).hp(70).dmg(7).speed(0.36).kbRes(0.2).egg(tan, blue).spawn(2)
                // claw flurry: alternating left-right scratches
                .custom(8, 3.2f, 0, 30, 8, 12, 8, combo(0.4f, 0, SoundEvents.PLAYER_ATTACK_SWEEP, 0, 4, 8), (p, e, w, s, r, age) -> {
                    float k = Mth.sin(s * P * 3);
                    p.rot("armR", 2.0f, 0, 0.3f, 1.4f + 0.7f * k, 0.6f * k, 0, w, s, r);
                    p.rot("armL", 2.0f, 0, -0.3f, 1.4f - 0.7f * k, 0.6f * k, 0, w, s, r);
                    p.rot("body", -0.1f, 0, 0, -0.45f, 0.2f * k, 0, w, s, r); p.pos("body", 0, -1, 2, 0, -1, -3, w, s, r);
                    p.rot("head", 0.3f, 0, 0, 0.2f, -0.2f * k, 0, w, s, r); p.rot("jaw", 0.4f, 0, 0, 0.6f, 0, 0, w, s, r);
                    p.rot("tail", 0.6f, 0, 0, 0.8f, 0, 0, w, s, r);
                })
                // snapping bite: head cocks back, whole body lunges, jaws clamp, shake
                .atk(Atk.BITE, 8, 2.8f, 0, 40).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.4f, 0.3f, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.9f, 0, 0, -0.05f, 0, 0, w, s, r);
                    p.rot("body", 0.15f, 0, 0, -0.7f, 0, 0, w, s, r); p.pos("body", 0, -1, 3, 0, -2, -7, w, s, r);
                    p.rot("armL", -0.4f, 0, -0.4f, 1.2f, 0, -0.2f, w, s, r); p.rot("armR", -0.4f, 0, 0.4f, 1.2f, 0, 0.2f, w, s, r);
                    p.rot("legL", 0.4f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("legR", 0.4f, 0, 0, 0.5f, 0, 0, w, s, r);
                    if (r > 0) p.add("head", 0, 0, Mth.sin(age * 2.2f) * 0.35f * (1 - r));
                })
                // leap
                .atk(Atk.POUNCE, 8, 9f, 3f, 110).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -5, 3, 0, 1, -6, w, s, r); p.rot("body", -0.4f, 0, 0, -1.0f, 0, 0, w, s, r);
                    p.rot("armL", -0.6f, 0, -0.2f, 2.6f, 0, -0.3f, w, s, r); p.rot("armR", -0.6f, 0, 0.2f, 2.6f, 0, 0.3f, w, s, r);
                    p.rot("legL", 1.1f, 0, 0, -0.7f, 0, 0, w, s, r); p.rot("legR", 1.1f, 0, 0, -0.7f, 0, 0, w, s, r);
                    p.rot("head", 0.4f, 0, 0, 0.9f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.8f, 0, 0, w, s, r);
                    p.rot("earL", 0, 0, 0, -1.2f, 0, -0.4f, w, s, r); p.rot("earR", 0, 0, 0, -1.2f, 0, 0.4f, w, s, r);
                })
                // shoulder tackle: lowered head, ears flat
                .atk(Atk.CHARGE, 7, 10f, 4f, 160).anim((p, e, w, s, r, age) -> {
                    p.rot("body", -0.2f, 0.4f, 0, -0.7f, 0.3f, 0, w, s, r); p.pos("body", 0, -2, 3, 0, -2, -2, w, s, r);
                    p.rot("head", 0.5f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("earL", -1.0f, 0, 0, -1.4f, 0, 0, w, s, r); p.rot("earR", -1.0f, 0, 0, -1.4f, 0, 0, w, s, r);
                    p.rot("armL", -0.8f, 0, -0.2f, -1.0f, 0, -0.2f, w, s, r); p.rot("armR", 0.6f, 0, 0.6f, 0.9f, 0, 0.9f, w, s, r);
                    if (s > 0 && r <= 0) { float c = Mth.cos(age * 1.8f); p.add("legL", c * 1.1f, 0, 0); p.add("legR", -c * 1.1f, 0, 0); }
                });
    }

    // ───────────────────────────── 3. Brass Mammoth ─────────────────────────────
    /** Heavy quadruped with a brass bell on its trunk: trunk slam, rearing stomp, tusk charge, tusk toss, bell blast. */
    static CreatureDef brassMammoth() {
        int slate = 0x7d8ea3, brass = 0xd4a640;
        return CreatureDef.of("bubba_bubbaphant", "Bubba Bubbaphant", "ババ・ババファント").size(2.2f, 2.9f).hp(180).dmg(10).speed(0.24).kbRes(1.0).armor(6).egg(slate, brass).spawn(1)
                // trunk slam: trunk curls high overhead, head rears, then hammers the ground ahead
                .atk(Atk.SLAM, 11, 3.6f, 0, 70).anim((p, e, w, s, r, age) -> {
                    p.rot("trunk1", 2.4f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("trunk2", 0.9f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("trunk3", 0.6f, 0, 0, 0, 0, 0, w, s, r);
                    p.rot("head", -0.5f, 0, 0, 0.45f, 0, 0, w, s, r); p.rot("body", 0.12f, 0, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("earL", 0, 0.9f, 0, 0, -0.2f, 0, w, s, r); p.rot("earR", 0, -0.9f, 0, 0, 0.2f, 0, w, s, r);
                    p.rot("legLf", 0.4f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("legRf", 0.4f, 0, 0, -0.2f, 0, 0, w, s, r);
                })
                // rearing stomp: rises on hind legs, front legs paw the air, crashes down
                .atk(Atk.STOMP, 12, 4.5f, 0, 120).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.75f, 0, 0, -0.08f, 0, 0, w, s, r); p.pos("body", 0, 2, 0, 0, -1.5f, 0, w, s, r);
                    p.rot("legLf", -1.0f + Mth.sin(age * 0.6f) * 0.3f * (1 - s), 0, 0, -0.1f, 0, 0, w, s, r); p.rot("legRf", -1.0f - Mth.sin(age * 0.6f) * 0.3f * (1 - s), 0, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("legL", -0.75f, 0, 0, 0.08f, 0, 0, w, s, r); p.rot("legR", -0.75f, 0, 0, 0.08f, 0, 0, w, s, r);
                    p.rot("trunk1", 2.0f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("trunk2", 0.8f, 0, 0, 0.2f, 0, 0, w, s, r); p.rot("head", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r);
                    p.rot("earL", 0, 1.0f, 0, 0, 0.3f, 0, w, s, r); p.rot("earR", 0, -1.0f, 0, 0, -0.3f, 0, w, s, r);
                })
                // tusk charge: head lowered, ears pinned, legs pound
                .atk(Atk.CHARGE, 12, 14f, 5f, 200).anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.2f, 0, 0, 0.55f, 0, 0, w, s, r); p.rot("trunk1", -0.4f, 0, 0, -0.9f, 0, 0, w, s, r); p.rot("trunk2", 0.2f, 0, 0, -0.4f, 0, 0, w, s, r);
                    p.rot("body", 0.05f, 0, 0, -0.08f, 0, 0, w, s, r); p.pos("body", 0, 0, 3, 0, -1, 0, w, s, r);
                    p.rot("earL", 0, -0.6f, 0, 0, -0.9f, 0, w, s, r); p.rot("earR", 0, 0.6f, 0, 0, 0.9f, 0, w, s, r);
                    if (r <= 0) { float c = Mth.cos(age * (s > 0 ? 1.5f : 0.6f)) * (s > 0 ? 0.8f : 0.3f); p.add("legLf", c, 0, 0); p.add("legR", c, 0, 0); p.add("legRf", -c, 0, 0); p.add("legL", -c, 0, 0); }
                })
                // tusk toss: dips head low, scoops and flings foes skyward
                .custom(9, 3.6f, 0, 80, 12, 4, 14, (m, s, t) -> {
                    if (t != s.wind() + 1) return;
                    snd(m, SoundEvents.RAVAGER_ATTACK, 1.5f, 0.7f); Vec3 look = Fx.flat(m);
                    for (LivingEntity f : Fx.arc(m, s.reach(), 0.2)) { Fx.hit(m, f, s.dmg(), 0.4f, look); f.setDeltaMovement(f.getDeltaMovement().add(0, 1.15, 0)); f.hurtMarked = true; }
                }, (p, e, w, s, r, age) -> {
                    p.rot("head", 0.7f, 0.25f, 0, -0.7f, -0.2f, 0, w, s, r); p.rot("body", 0.0f, 0, 0, 0.15f, 0, 0, w, s, r);
                    p.rot("trunk1", -0.2f, 0, 0, 1.2f, 0, 0, w, s, r); p.pos("body", 0, -2, 2, 0, 1, -3, w, s, r);
                    p.rot("legLf", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r);
                })
                // bell blast: trunk raised like a horn, deafening blare in a cone
                .atk(Atk.SCREAM, 4, 9f, 2.5f, 260).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.3f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("trunk1", 1.0f, 0, 0, 2.6f, 0, 0, w, s, r); p.rot("trunk2", 0.4f, 0, 0, 0.5f, 0, 0, w, s, r);
                    p.rot("trunk3", 0, 0, 0, -0.4f, 0, 0, w, s, r); p.scl("bell", 1.2f, 1.2f, 1.2f, 1.6f + Mth.sin(age * 2f) * 0.1f, 1.4f, 1.6f, w, s, r);
                    p.rot("earL", 0, 0.3f, 0, 0, 1.2f, 0, w, s, r); p.rot("earR", 0, -0.3f, 0, 0, -1.2f, 0, w, s, r); p.rot("body", 0.2f, 0, 0, 0.3f, 0, 0, w, s, r);
                });
    }

    // ───────────────────────────── 4. Spring Jackalope ─────────────────────────────
    /** Antlered bunny on coil-spring legs: sky-high leap slam, bounce stomp, double kick, antler butt. */
    static CreatureDef springJackalope() {
        int mint = 0x8fd6b0, steel = 0xb8bec6;
        return CreatureDef.of("hoppy_hopscotch", "Hoppy Hopscotch", "ホッピー・ホップスコッチ").size(0.9f, 2.6f).hp(60).dmg(6).speed(0.38).kbRes(0.1).egg(mint, steel).spawn(2)
                // giant leap: coils compress, sails high, crashes down with a shockwave
                .custom(9, 14f, 4f, 160, 14, 24, 10, leapSlam(1.05, 3.5, ParticleTypes.CLOUD), (p, e, w, s, r, age) -> {
                    p.scl("legL", 1, 0.55f, 1, 1, 1.35f, 1, w, s, r); p.scl("legR", 1, 0.55f, 1, 1, 1.35f, 1, w, s, r);
                    p.pos("body", 0, -6, 0, 0, 2, 0, w, s, r); p.rot("body", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r);
                    p.rot("armL", -0.5f, 0, -0.4f, 2.8f, 0, -0.5f, w, s, r); p.rot("armR", -0.5f, 0, 0.4f, 2.8f, 0, 0.5f, w, s, r);
                    p.rot("earL", -0.6f, 0, -0.2f, 0.9f, 0, -0.3f, w, s, r); p.rot("earR", -0.6f, 0, 0.2f, 0.9f, 0, 0.3f, w, s, r);
                    p.rot("legL", 0.4f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("legR", 0.4f, 0, 0, -0.4f, 0, 0, w, s, r);
                })
                // bounce stomp: boing-boing-BOING on the springs
                .atk(Atk.STOMP, 7, 3.2f, 0, 70).anim((p, e, w, s, r, age) -> {
                    float b = Mth.abs(Mth.sin(age * 0.9f)) * (1 - s) * w;
                    p.pos("body", 0, b * 5, 0, 0, -3, 0, w, s, r); p.g("legL")[4] += b * 5; p.g("legR")[4] += b * 5;
                    p.scl("legL", 1, 0.8f, 1, 1, 0.5f, 1, w, s, r); p.scl("legR", 1, 0.8f, 1, 1, 0.5f, 1, w, s, r);
                    p.rot("armL", 0.2f, 0, -1.2f, 0.1f, 0, -0.5f, w, s, r); p.rot("armR", 0.2f, 0, 1.2f, 0.1f, 0, 0.5f, w, s, r);
                    p.rot("earL", 0.5f, 0, -0.5f, -0.4f, 0, -0.8f, w, s, r); p.rot("earR", 0.5f, 0, 0.5f, -0.4f, 0, 0.8f, w, s, r);
                })
                // double kick: leans back on its tail, both spring feet piston forward
                .custom(8, 3.0f, 0, 60, 10, 4, 12, combo(2.0f, 0.35, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0), (p, e, w, s, r, age) -> {
                    p.rot("body", 0.6f, 0, 0, 0.35f, 0, 0, w, s, r); p.pos("body", 0, 2, 4, 0, 3, 1, w, s, r);
                    p.rot("legL", -0.6f, 0, 0, 1.6f, 0, 0, w, s, r); p.rot("legR", -0.6f, 0, 0, 1.6f, 0, 0, w, s, r);
                    p.scl("legL", 1, 0.7f, 1, 1, 1.3f, 1, w, s, r); p.scl("legR", 1, 0.7f, 1, 1, 1.3f, 1, w, s, r);
                    p.pos("legL", 0, 0, 4, 0, 3, -2, w, s, r); p.pos("legR", 0, 0, 4, 0, 3, -2, w, s, r);
                    p.rot("armL", 0.3f, 0, -1.0f, -0.8f, 0, -0.6f, w, s, r); p.rot("armR", 0.3f, 0, 1.0f, -0.8f, 0, 0.6f, w, s, r);
                    p.rot("head", -0.3f, 0, 0, 0.2f, 0, 0, w, s, r);
                })
                // antler butt
                .custom(6, 2.6f, 0, 40, 9, 4, 9, thrust(1.3f, 0.2, 0.5), (p, e, w, s, r, age) -> {
                    p.rot("head", -0.5f, 0, 0, 0.9f, 0, 0, w, s, r); p.rot("body", 0.2f, 0, 0, -0.6f, 0, 0, w, s, r);
                    p.pos("body", 0, 0, 3, 0, -2, -5, w, s, r); p.rot("earL", 0, 0, 0, -1.3f, 0, 0, w, s, r); p.rot("earR", 0, 0, 0, -1.3f, 0, 0, w, s, r);
                    p.rot("legL", 0.4f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("legR", -0.2f, 0, 0, 0.6f, 0, 0, w, s, r);
                });
    }

    // ───────────────────────────── 5. Rumble Rooster ─────────────────────────────
    /** Masked wrestling rooster: flying talon kick, peck combo, egg barrage, wing buffet. */
    static CreatureDef rumbleRooster() {
        int plume = 0xe0662a, mask = 0x2456c8, talon = 0x3a2a1a;
        return CreatureDef.of("kickin_chicken", "Kickin Chicken", "キッキンチキン").size(0.9f, 2.6f).hp(65).dmg(7).speed(0.35).kbRes(0.2).egg(plume, mask).spawn(2)
                // flying talon kick: hops, tucks, both talons strike forward
                .atk(Atk.POUNCE, 8, 9f, 3f, 110).anim((p, e, w, s, r, age) -> {
                    p.pos("body", 0, -4, 2, 0, 4, -4, w, s, r); p.rot("body", -0.3f, 0, 0, 0.7f, 0, 0, w, s, r);
                    p.rot("legL", 0.8f, 0, 0, 1.6f, 0, 0, w, s, r); p.rot("legR", 0.8f, 0, 0, 1.6f, 0, 0, w, s, r);
                    p.pos("legL", 0, 0, 0, 0, 4, -2, w, s, r); p.pos("legR", 0, 0, 0, 0, 4, -2, w, s, r);
                    p.rot("armL", 0, 0, -0.5f, 0, 0, -2.0f, w, s, r); p.rot("armR", 0, 0, 0.5f, 0, 0, 2.0f, w, s, r);
                    p.rot("head", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r);
                })
                // peck combo: three jackhammer pecks
                .custom(7, 2.6f, 0, 34, 6, 12, 8, combo(0.3f, 0, SoundEvents.CHICKEN_HURT, 0, 4, 8), (p, e, w, s, r, age) -> {
                    float k = Mth.abs(Mth.sin(s * P * 3));
                    p.rot("head", -0.4f, 0, 0, 0.1f + 1.0f * k, 0, 0, w, s, r); p.pos("head", 0, 0, 2, 0, -1, -2 - 4 * k, w, s, r);
                    p.rot("body", 0.1f, 0, 0, -0.3f - 0.3f * k, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.4f * (1 - k), 0, 0, w, s, r);
                    p.rot("armL", 0, 0, -0.6f, 0, 0, -0.4f, w, s, r); p.rot("armR", 0, 0, 0.6f, 0, 0, 0.4f, w, s, r);
                })
                // egg barrage: squats, wings flare, lobs three yolk-splatter eggs
                .custom(5, 16f, 4f, 120, 14, 10, 10, volley(0xfff4dc, "blind", 1.1f, 0.08, 0, 3, 6), (p, e, w, s, r, age) -> {
                    float k = Mth.sin(s * P * 3);
                    p.pos("body", 0, -3, 0, 0, -1, 0, w, s, r); p.rot("body", -0.2f, 0, 0, 0.2f * k, 0, 0, w, s, r);
                    p.rot("armL", 0, 0, -1.6f, 0, 0, -1.2f - 0.4f * k, w, s, r); p.rot("armR", 0, 0, 1.6f, 0, 0, 1.2f + 0.4f * k, w, s, r);
                    p.rot("tail", -0.3f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("head", -0.2f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.5f, 0, 0, 0.6f, 0, 0, w, s, r);
                })
                // wing buffet: both wings sweep forward, gust knockback
                .atk(Atk.SWIPE, 6, 3.2f, 0, 45).anim((p, e, w, s, r, age) -> {
                    p.rot("armL", 0.3f, 0.8f, -1.8f, 1.2f, -0.6f, -0.3f, w, s, r); p.rot("armR", 0.3f, -0.8f, 1.8f, 1.2f, 0.6f, 0.3f, w, s, r);
                    p.rot("body", 0.35f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, 1, 2, 0, -1, -3, w, s, r);
                    p.rot("head", -0.3f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("legL", -0.2f, 0, 0, 0.4f, 0, 0, w, s, r);
                });
    }

    // ───────────────────────────── 6. Crayon Kirin ─────────────────────────────
    /** Paper-white kirin with a wax-crayon horn and crayon-tip mane: horn thrust, paint spit, rearing hoof stomp, spin buck kick. */
    static CreatureDef crayonKirin() {
        int paper = 0xf2efe6, hoof = 0x3a3340, wax = 0xd93a3a;
        int[] mane = {0xe63946, 0xf4a261, 0xf1d04b, 0x5cc26a, 0x3a86ff, 0x8f5bd8};
        CreatureDef d = CreatureDef.of("craftycorn", "Craftycorn", "クラフティコーン").size(1.3f, 2.5f).hp(85).dmg(7).speed(0.36).kbRes(0.4).egg(paper, wax).spawn(1);
        return d
                // horn thrust: neck coils back, lunges straight through
                .custom(9, 3.8f, 0, 45, 11, 4, 12, thrust(1.6f, 0.25, 0.8), (p, e, w, s, r, age) -> {
                    p.rot("neck", -0.5f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("head", -0.3f, 0, 0, 0.7f, 0, 0, w, s, r);
                    p.rot("body", 0.1f, 0, 0, -0.1f, 0, 0, w, s, r); p.pos("body", 0, 0, 3, 0, -1, -4, w, s, r);
                    p.rot("legLf", -0.3f, 0, 0, 0.6f, 0, 0, w, s, r); p.rot("legL", 0.5f, 0, 0, -0.6f, 0, 0, w, s, r); p.rot("legR", 0.5f, 0, 0, -0.6f, 0, 0, w, s, r);
                })
                // paint spit: cheeks puff, horn glows, spits a sticky wax glob
                .atk(Atk.SHOOT, 6, 16f, 3f, 70, 0x3a86ff, "slow").anim((p, e, w, s, r, age) -> {
                    p.rot("neck", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("head", -0.4f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, 0.7f, 0, 0, w, s, r);
                    p.scl("snout", 1.3f, 1.3f, 1, 0.9f, 0.9f, 1.1f, w, s, r); p.scl("hornWax", 1.3f, 1.2f, 1.3f, 1, 1, 1, w, s, r);
                })
                // rearing hoof stomp
                .atk(Atk.STOMP, 8, 3.4f, 0, 90).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.85f, 0, 0, -0.05f, 0, 0, w, s, r); p.pos("body", 0, 2, 0, 0, -1, 0, w, s, r);
                    p.rot("legLf", -1.2f + Mth.sin(age * 0.8f) * 0.4f * (1 - s), 0, 0, -0.2f, 0, 0, w, s, r);
                    p.rot("legRf", -1.2f - Mth.sin(age * 0.8f) * 0.4f * (1 - s), 0, 0, -0.2f, 0, 0, w, s, r);
                    p.rot("legL", -0.85f, 0, 0, 0.05f, 0, 0, w, s, r); p.rot("legR", -0.85f, 0, 0, 0.05f, 0, 0, w, s, r);
                    p.rot("neck", -0.5f, 0, 0, 0.4f, 0, 0, w, s, r); p.rot("tail", -0.8f, 0, 0, 0.3f, 0, 0, w, s, r);
                })
                // spin buck kick: whips around, hind legs lash out, spins back
                .custom(9, 3.2f, 0, 70, 12, 6, 12, combo(2.2f, 0.4, SoundEvents.HORSE_ANGRY, 0), (p, e, w, s, r, age) -> {
                    float turn = (r > 0 ? 1 - Pose_ease(r) : Pose_ease(w)) * P;
                    p.g("body")[1] += turn;
                    p.rot("body", 0.0f, 0, 0, -0.55f, 0, 0, w, s, r); p.pos("body", 0, 0, 0, 0, 2, 0, w, s, r);
                    p.rot("legL", 0, 0, 0, -1.4f, 0, 0, w, s, r); p.rot("legR", 0, 0, 0, -1.4f, 0, 0, w, s, r);
                    p.rot("neck", 0, 0, 0, 0.8f, 0, 0, w, s, r); p.rot("tail", 0, 0, 0, -1.0f, 0, 0, w, s, r);
                });
    }

    // ───────────────────────────── 7. Truffle Boar ─────────────────────────────
    /** Harnessed truffle-hunting boar: tusk charge, uproot burst under the target, gnashing bite, tusk gore. */
    static CreatureDef truffleBoar() {
        int hide = 0xb07a6a, bristle = 0x5a3a30, snout = 0xe8a0a0;
        return CreatureDef.of("pickypiggy", "PickyPiggy", "ピッキーピギー").size(1.3f, 1.6f).hp(75).dmg(7).speed(0.33).kbRes(0.6).armor(3).egg(hide, bristle).spawn(2)
                // charge: paws the ground (windup), head low, gallop
                .atk(Atk.CHARGE, 9, 12f, 4f, 150).anim((p, e, w, s, r, age) -> {
                    p.rot("head", 0.2f, 0, 0, 0.45f, 0, 0, w, s, r); p.rot("body", -0.05f, 0, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("earL", -0.6f, 0, 0, -0.9f, 0, 0, w, s, r); p.rot("earR", -0.6f, 0, 0, -0.9f, 0, 0, w, s, r);
                    if (s <= 0) p.add("legRf", Mth.sin(age * 1.4f) * 0.6f * w, 0, 0);
                    else if (r <= 0) { float c = Mth.cos(age * 1.7f) * 0.9f; p.add("legLf", c, 0, 0); p.add("legRf", c, 0, 0); p.add("legL", -c, 0, 0); p.add("legR", -c, 0, 0); }
                })
                // uproot: roots its snout into the ground, the earth bursts beneath the target
                .custom(8, 7f, 0, 120, 16, 4, 12, (m, s, t) -> {
                    if (!(m.level() instanceof ServerLevel lv)) return;
                    if (t % 4 == 0 && t <= s.wind()) { Vec3 o = m.position().add(Fx.flat(m).scale(1.2)); lv.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, o.x, o.y + 0.1, o.z, 2, 0.3, 0, 0.3, 0.01); snd(m, SoundEvents.ROOTED_DIRT_BREAK, 1f, 0.8f); }
                    if (t != s.wind() + 1 || m.getTarget() == null) return;
                    Vec3 c = m.getTarget().position();
                    snd(m, SoundEvents.GENERIC_EXPLODE, 1f, 1.2f);
                    lv.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.3, c.z, 2, 0.4, 0, 0.4, 0);
                    lv.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.x, c.y + 0.2, c.z, 20, 0.6, 0.2, 0.6, 0.05);
                    for (LivingEntity f : Fx.foes(m, c, 1.8)) { Fx.hit(m, f, s.dmg(), 0, Vec3.ZERO); f.setDeltaMovement(f.getDeltaMovement().add(0, 0.95, 0)); f.hurtMarked = true; f.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1)); }
                }, (p, e, w, s, r, age) -> {
                    p.rot("head", 0.9f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("body", -0.15f, 0, 0, 0.1f, 0, 0, w, s, r);
                    if (s <= 0) p.add("head", 0, Mth.sin(age * 1.6f) * 0.25f * w, 0);
                    p.rot("legLf", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("legRf", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r);
                })
                // gnashing bite
                .atk(Atk.BITE, 7, 2.6f, 0, 35).anim((p, e, w, s, r, age) -> {
                    p.rot("head", -0.3f, 0, 0, 0.2f, 0, 0, w, s, r); p.rot("jaw", 0.7f, 0, 0, 0, 0, 0, w, s, r);
                    p.pos("body", 0, 0, 2, 0, 0, -4, w, s, r); p.rot("legLf", -0.3f, 0, 0, 0.4f, 0, 0, w, s, r);
                    if (r > 0) p.add("jaw", Mth.abs(Mth.sin(age * 1.5f)) * 0.4f * (1 - r), 0, 0);
                })
                // tusk gore: hooks head sideways, then rips upward across
                .custom(8, 3.0f, 0, 50, 10, 4, 10, combo(1.0f, 0.5, SoundEvents.RAVAGER_ATTACK, 0), (p, e, w, s, r, age) -> {
                    p.rot("head", 0.5f, -0.6f, 0.4f, -0.5f, 0.6f, -0.3f, w, s, r); p.rot("body", 0, -0.2f, 0, 0, 0.25f, 0, w, s, r);
                    p.pos("body", 0, -1, 2, 0, 1, -3, w, s, r);
                });
    }

    // ───────────────────────────── 8. Snuggle Grizzly ─────────────────────────────
    /** Plush grizzly with a honeycomb patch: crushing bear hug, claw swipe, rearing roar, belly flop. */
    static CreatureDef snuggleGrizzly() {
        int fur = 0xa86b3c, honey = 0xf2b632, claw = 0xf4ecd8;
        CreatureDef d = CreatureDef.of("bobby_bearhug", "Bobby BearHug", "ボビー・ベアハグ").size(1.4f, 3.1f).hp(130).dmg(8).speed(0.29).kbRes(0.7).armor(4).egg(fur, honey).spawn(1);
        return d
                // bear hug: arms spread wide, lurches in, crushes; rocking squeeze while holding
                .atk(Atk.GRAB, 8, 3.0f, 0, 150, 60, "").anim((p, e, w, s, r, age) -> {
                    boolean hold = s >= 1 && r <= 0;
                    p.rot("armL", 1.3f, 0, -1.4f, 1.5f, -0.9f, 0.1f, w, s, r); p.rot("armR", 1.3f, 0, 1.4f, 1.5f, 0.9f, -0.1f, w, s, r);
                    p.rot("body", 0.25f, 0, 0, -0.35f, 0, 0, w, s, r); p.pos("body", 0, 1, 3, 0, -1, -5, w, s, r);
                    p.rot("head", -0.3f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("jaw", 0.4f, 0, 0, 0.1f, 0, 0, w, s, r);
                    if (hold) { float q = Mth.sin(age * 0.7f); p.add("body", 0, 0, q * 0.12f); p.add("armL", 0, -0.1f * Mth.abs(q), 0); p.add("armR", 0, 0.1f * Mth.abs(q), 0); p.add("head", 0, 0, -q * 0.15f); }
                })
                // claw swipe: big wind-up over the shoulder, diagonal rake
                .atk(Atk.SWIPE, 9, 3.6f, 0, 35).anim((p, e, w, s, r, age) -> {
                    p.rot("armR", 2.6f, -0.4f, 0.6f, 0.6f, 0.7f, -0.3f, w, s, r); p.rot("armL", 0.3f, 0, -0.5f, 0.6f, 0, -0.2f, w, s, r);
                    p.rot("body", 0.15f, -0.6f, 0.1f, -0.35f, 0.5f, -0.05f, w, s, r); p.pos("body", 0, 0, 2, 0, -1, -4, w, s, r);
                    p.rot("head", 0.2f, 0.4f, 0, 0.1f, -0.3f, 0, w, s, r); p.rot("jaw", 0.3f, 0, 0, 0.6f, 0, 0, w, s, r);
                    p.rot("legL", -0.3f, 0, 0, 0.4f, 0, 0, w, s, r);
                })
                // rearing roar
                .atk(Atk.SCREAM, 3, 8f, 2.5f, 240).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.35f, 0, 0, -0.2f, 0, 0, w, s, r); p.pos("body", 0, 2, 0, 0, 0, -2, w, s, r);
                    p.rot("armL", 2.4f, 0, -0.6f, 1.6f, 0, -1.0f, w, s, r); p.rot("armR", 2.4f, 0, 0.6f, 1.6f, 0, 1.0f, w, s, r);
                    p.rot("head", -0.6f, 0, 0, 0.3f, 0, 0, w, s, r); p.rot("jaw", 0.4f, 0, 0, 1.1f, 0, 0, w, s, r);
                    if (s > 0 && r <= 0) p.add("head", 0, Mth.sin(age * 1.2f) * 0.15f, 0);
                })
                // belly flop: rises on tiptoes, flops forward full-length
                .atk(Atk.SLAM, 10, 3.4f, 0, 110).anim((p, e, w, s, r, age) -> {
                    p.rot("body", 0.3f, 0, 0, -1.35f, 0, 0, w, s, r); p.pos("body", 0, 3, 2, 0, -9, -8, w, s, r);
                    p.rot("armL", 3.0f, 0, -0.3f, 3.0f, 0, -0.6f, w, s, r); p.rot("armR", 3.0f, 0, 0.3f, 3.0f, 0, 0.6f, w, s, r);
                    p.rot("legL", 0.1f, 0, 0, -0.9f, 0, 0, w, s, r); p.rot("legR", 0.1f, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.rot("head", -0.3f, 0, 0, -0.7f, 0, 0, w, s, r);
                });
    }

    private BatchC() {}
}
