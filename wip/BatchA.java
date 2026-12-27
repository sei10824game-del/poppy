package com.poppy.mod.creature;

import com.poppy.mod.client.Pose;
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
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/** Batch A – canon Poppy Playtime roster (see DEV_GUIDE.md). */
public final class BatchA {
    static final float P = (float) Math.PI;

    public static List<CreatureDef> all() {
        List<CreatureDef> l = new ArrayList<>();
        l.add(snuggleScamp());
        l.add(ribbonRosie());
        l.add(tamboHare());
        l.add(discoDroid());
        l.add(crateCuddlers());
        l.add(lanternMoth());
        l.add(quiltPhantom());
        l.add(bubbleBarb());
        l.add(longarmSweeper());
        return l;
    }

    // ---------------------------------------------------------------- helpers
    /** Mirror-keyed pose on an L/R pair (ry, rz mirrored for the L side, like Anim.arms). */
    static void pair(Pose p, String l, String r, float ax, float ay, float az, float bx, float by, float bz, float w, float s, float rc) {
        p.rot(r, ax, ay, az, bx, by, bz, w, s, rc); p.rot(l, ax, -ay, -az, bx, -by, -bz, w, s, rc);
    }
    static boolean striking(float s, float r) { return s > 0 && r <= 0; }

    interface AOn { void on(PoppyMob m, LivingEntity e); }
    static AOn fx(MobEffect eff, int dur, int amp) { return (m, e) -> e.addEffect(new MobEffectInstance(eff, dur, amp)); }
    static AOn both(AOn a, AOn b) { return (m, e) -> { a.on(m, e); b.on(m, e); }; }

    /** Area/cone hit. dot <= -1 = all around (radial knockback), else cone (forward knockback). every <= 0: one hit at strike start; else pulse every n ticks during strike. */
    static AttackSpec.Custom blast(double dot, float kb, AOn extra, ParticleOptions pt, SoundEvent snd, int every) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv)) return;
            int hit = s.wind() + 1;
            if (every <= 0 ? t != hit : (t < hit || t >= hit + s.strike() || (t - hit) % every != 0)) return;
            m.playSound(snd, 1.3f, 0.8f + m.getRandom().nextFloat() * 0.4f);
            Vec3 look = Fx.flat(m);
            List<LivingEntity> es = dot <= -1 ? Fx.foes(m, m.position(), s.reach()) : Fx.arc(m, s.reach(), dot);
            for (LivingEntity e : es) {
                if (every > 0) e.invulnerableTime = 0;
                Fx.hit(m, e, s.dmg(), kb, dot <= -1 ? e.position().subtract(m.position()) : look);
                if (extra != null) extra.on(m, e);
            }
            if (pt != null) for (int i = 0; i < 24; i++) {
                double a = i / 24.0 * Mth.TWO_PI, rr = s.reach() * 0.8; Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a));
                if (dot > -1 && d.dot(look) < dot) continue;
                lv.sendParticles(pt, m.getX() + d.x * rr, m.getY() + m.getBbHeight() * 0.4, m.getZ() + d.z * rr, 1, 0.1, 0.1, 0.1, 0.01);
            }
        };
    }

    /** Fan of bolts at the target; every > 0 repeats the fan during the strike window. */
    static AttackSpec.Custom volley(int count, float spread, int color, String style, int every) {
        return (m, s, t) -> {
            if (!(m.level() instanceof ServerLevel lv) || m.getTarget() == null) return;
            int hit = s.wind() + 1;
            if (every <= 0 ? t != hit : (t < hit || t >= hit + s.strike() || (t - hit) % every != 0)) return;
            m.playSound(SoundEvents.SNOWBALL_THROW, 1.2f, 0.6f + m.getRandom().nextFloat() * 0.3f);
            Vec3 o = m.getEyePosition(), d = Fx.aim(m);
            for (int i = 0; i < count; i++) {
                Vec3 dd = d.yRot(count == 1 ? 0 : (i - (count - 1) / 2f) * spread);
                PoppyBolt b = new PoppyBolt(lv, m, s.dmg(), color, style); b.setPos(o.x, o.y - 0.2, o.z); b.shoot(dd.x, dd.y, dd.z, 1.2f, 2f); lv.addFreshEntity(b);
            }
        };
    }
    static DustParticleOptions dust(int rgb, float size) { return new DustParticleOptions(new Vector3f((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f), size); }

    // ---------------------------------------------------------------- 1. Snuggle Scamp – tiny swarm plush
    static CreatureDef snuggleScamp() {
        int teal = 0x2bb5a8, pink = 0xf7c6d9;
        return CreatureDef.of("mini_huggy", "Mini Huggy", "ミニハギー").size(0.6f, 1.0f).hp(24).dmg(3).speed(0.36).kbRes(0).egg(teal, pink).spawn(3)
                // Nibble: rear back with jaw wide, then snap forward
                .atk(Atk.BITE, 3.5f, 1.6f, 0, 25).anim((p, e, w, s, r, a) -> {
                    p.rot("body", 0.35f, 0, 0, -0.6f, 0, 0, w, s, r); p.pos("body", 0, -1, 2, 0, 0, -4, w, s, r);
                    p.rot("head", -0.5f, 0, 0, 0.4f, 0, 0, w, s, r); p.rot("jaw", -0.9f, 0, 0, 0.1f, 0, 0, w, s, r);
                    pair(p, "armL", "armR", -0.6f, 0, 0.5f, 1.4f, 0, -0.3f, w, s, r); p.rot("tail", 0, 0.6f, 0, 0, -0.6f, 0, w, s, r);
                })
                // Tumble pounce: crouch, then a rolling somersault at the target
                .atk(Atk.POUNCE, 4, 6, 2.5f, 80).anim((p, e, w, s, r, a) -> {
                    p.pos("body", 0, -2, 1, 0, 2, -4, w, s, r); p.rot("body", 0.4f, 0, 0, -0.9f, 0, 0, w, s, r);
                    pair(p, "legL", "legR", 0.9f, 0, 0, -0.6f, 0, 0, w, s, r); pair(p, "armL", "armR", -0.8f, 0, 0.3f, 2.6f, 0, 0.4f, w, s, r);
                    pair(p, "earL", "earR", 0.2f, 0, 0, 0.9f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.8f, 0, 0, w, s, r);
                    if (striking(s, r)) p.g("body")[0] -= Pose.ease(s) * P * 2;
                })
                // Cling & chew: wraps paws round the target and gnaws (rapid small hits + slowness)
                .custom(1.5f, 1.8f, 0, 110, 8, 24, 8, blast(0.2, 0, fx(MobEffects.MOVEMENT_SLOWDOWN, 30, 2), ParticleTypes.CRIT, SoundEvents.FOX_BITE, 4), (p, e, w, s, r, a) -> {
                    p.rot("body", 0.1f, 0, 0, -0.5f, 0, 0, w, s, r); p.pos("body", 0, 0, 1, 0, 1, -4, w, s, r);
                    pair(p, "armL", "armR", 1.0f, 0, 0.8f, 1.6f, 0, -0.6f, w, s, r); pair(p, "legL", "legR", 0, 0, 0, 0.7f, 0, 0, w, s, r);
                    p.rot("jaw", -0.6f, 0, 0, 0, 0, 0, w, s, r);
                    if (striking(s, r)) { p.g("jaw")[0] = -0.4f - 0.4f * Mth.sin(a * 2.4f); p.add("head", 0.15f * Mth.sin(a * 2.4f), 0.2f * Mth.sin(a * 1.2f), 0); }
                })
                // Squeak call: hops on tiptoes waving for friends
                .atk(Atk.SUMMON, 0, 10, 0, 420, 1, "mini_huggy").anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 2.8f, 0, 0.4f, 2.9f, 0, 0.9f, w, s, r); p.rot("head", 0.5f, 0, 0, 0.7f, 0, 0, w, s, r);
                    p.rot("jaw", -0.8f, 0, 0, -1.0f, 0, 0, w, s, r); p.pos("body", 0, 1, 0, 0, 2.5f, 0, w, s, r);
                    if (striking(s, r) || w > 0.5f) { p.add("armL", 0, 0, 0.4f * Mth.sin(a * 1.8f)); p.add("armR", 0, 0, -0.4f * Mth.sin(a * 1.8f)); }
                });
    }

    // ---------------------------------------------------------------- 2. Ribbon Rosie – tall lanky lavender plush with a bow
    static CreatureDef ribbonRosie() {
        int lav = 0xb58ae6, bow = 0x3cc8c0;
        return CreatureDef.of("miss_delight", "Miss Delight", "ミス・ディライト").size(1.0f, 3.1f).hp(110).dmg(7).speed(0.32).kbRes(0.5).egg(lav, bow).spawn(1)
                // Smother hug: arms flung wide, then a crushing wrap with a rocking squeeze
                .atk(Atk.GRAB, 6, 3, 0, 140, 40, "").anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 1.2f, 0, 1.3f, 1.5f, 0, -0.55f, w, s, r); p.rot("body", 0.25f, 0, 0, -0.4f, 0, 0, w, s, r);
                    p.rot("head", 0.3f, 0, 0.15f, -0.3f, 0, 0, w, s, r); p.pos("body", 0, 0, 3, 0, -1, -5, w, s, r); p.rot("jaw", -0.4f, 0, 0, -0.8f, 0, 0, w, s, r);
                    if (s >= 1 && r <= 0) { float q = Mth.sin(a * 0.5f); p.add("armL", 0, 0, 0.12f * q); p.add("armR", 0, 0, -0.12f * q); p.add("body", 0, 0, 0.08f * q); p.add("head", 0, 0, -0.12f * q); }
                })
                // Ribbon lash: right arm coils high behind, snaps out stretched
                .atk(Atk.WHIP, 6, 7, 2, 70).anim((p, e, w, s, r, a) -> {
                    p.rot("armR", 3.0f, 0.4f, 0.5f, 1.57f, -0.2f, 0, w, s, r); p.scl("armR", 1, 1, 1, 1, 1.9f, 1, w, s, r);
                    p.rot("armL", 0.6f, 0, -0.7f, -0.3f, 0, -0.3f, w, s, r); p.rot("body", 0.25f, -0.5f, 0, -0.35f, 0.4f, 0, w, s, r);
                    p.rot("head", 0, 0.3f, 0, 0, -0.3f, 0, w, s, r); p.rot("bowTail", 0.6f, 0, 0, -0.6f, 0, 0, w, s, r);
                })
                // Shove: elbows cocked back, two-handed push that launches the target
                .custom(7, 2.8f, 0, 50, 10, 4, 10, blast(0.2, 2.2f, null, ParticleTypes.SWEEP_ATTACK, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0), (p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", -0.7f, 0, 0.3f, 1.65f, 0, -0.1f, w, s, r); p.rot("body", 0.3f, 0, 0, -0.45f, 0, 0, w, s, r);
                    p.pos("body", 0, -1, 3, 0, 0.5f, -6, w, s, r); pair(p, "legL", "legR", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r);
                    p.rot("head", 0.2f, 0, 0, -0.25f, 0, 0, w, s, r);
                })
                // Double-palm floor slap
                .atk(Atk.SLAM, 8, 3.5f, 0, 110).anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 3.1f, 0, 0.35f, 0.35f, 0, 0.15f, w, s, r); p.rot("body", 0.35f, 0, 0, -0.85f, 0, 0, w, s, r);
                    p.pos("body", 0, 2, 2, 0, -6, -5, w, s, r); p.rot("head", 0.5f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("jaw", -0.3f, 0, 0, -0.9f, 0, 0, w, s, r);
                    pair(p, "legL", "legR", 0.1f, 0, 0, -0.5f, 0, 0, w, s, r);
                })
                // Lanky lope: long gangly sprint with flopping arms
                .atk(Atk.CHARGE, 7, 12, 4, 200).anim((p, e, w, s, r, a) -> {
                    p.rot("body", -0.2f, 0, 0, -0.7f, 0, 0, w, s, r); pair(p, "armL", "armR", -0.8f, 0, 0.3f, -1.3f, 0, 0.5f, w, s, r);
                    p.rot("head", 0.2f, 0, 0, 0.5f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r);
                    if (striking(s, r)) { float q = Mth.sin(a * 1.2f); p.g("legR")[0] = q * 1.1f; p.g("legL")[0] = -q * 1.1f; p.add("armL", 0.3f * q, 0, 0); p.add("armR", -0.3f * q, 0, 0); }
                });
    }

    // ---------------------------------------------------------------- 3. Tambo Hare – drum-bellied rabbit with tambourines
    static CreatureDef tamboHare() {
        int pink = 0xf29bc0, gold = 0xe8c040;
        return CreatureDef.of("bunzo_bunny", "Bunzo Bunny", "バンゾー・バニー").size(0.8f, 2.4f).hp(60).dmg(5).speed(0.33).kbRes(0.3).egg(pink, gold).spawn(2)
                // Cymbal crash: arms thrown wide, ears up, then a stunning smash together
                .atk(Atk.CLAP, 4, 3, 0, 60).anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 1.3f, 0, 1.4f, 1.6f, 0, -0.2f, w, s, r); p.rot("body", 0.3f, 0, 0, -0.3f, 0, 0, w, s, r);
                    pair(p, "earL", "earR", -0.2f, 0, 0.15f, -0.7f, 0, -0.1f, w, s, r); p.rot("jaw", -0.5f, 0, 0, -0.9f, 0, 0, w, s, r);
                    p.rot("head", -0.25f, 0, 0, 0.2f, 0, 0, w, s, r); p.pos("body", 0, 1, 2, 0, -1, -3, w, s, r);
                    if (r > 0) p.add("head", 0, 0, 0.2f * Mth.sin(a * 2.5f) * (1 - r));
                })
                // Drum roll: pounds the belly drum, each beat a shockwave
                .custom(2, 3.5f, 0, 120, 8, 24, 8, blast(-2, 0.5f, null, ParticleTypes.NOTE, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 4), (p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 1.1f, 0, -0.2f, 1.0f, 0, -0.35f, w, s, r); p.rot("body", -0.1f, 0, 0, 0.05f, 0, 0, w, s, r);
                    if (striking(s, r)) { float q = Mth.sin(a * 2.2f); p.add("armL", 0.5f * q, 0, 0); p.add("armR", -0.5f * q, 0, 0);
                        p.g("body")[4] += Math.abs(q) * 1.2f; p.add("earL", 0.2f * q, 0, 0); p.add("earR", -0.2f * q, 0, 0); p.add("head", 0, 0.15f * q, 0); }
                })
                // Bunny hop: deep crouch with ears pinned back, springing leap
                .atk(Atk.POUNCE, 4, 6, 2, 70).anim((p, e, w, s, r, a) -> {
                    p.pos("body", 0, -3, 1, 0, 3, -4, w, s, r); p.rot("body", 0.2f, 0, 0, -0.6f, 0, 0, w, s, r);
                    pair(p, "legL", "legR", 1.0f, 0, 0, -0.9f, 0, 0, w, s, r); pair(p, "earL", "earR", 0.9f, 0, 0.1f, 1.3f, 0, 0.2f, w, s, r);
                    pair(p, "armL", "armR", -0.5f, 0, 0.2f, 2.2f, 0, 0.5f, w, s, r); p.rot("jaw", 0, 0, 0, -0.6f, 0, 0, w, s, r);
                })
                // Jingle rattle: tambourines shaken overhead – dizzying noise cone
                .custom(2, 6, 0, 160, 12, 16, 10, blast(0.5, 0.3f, both(fx(MobEffects.CONFUSION, 100, 0), fx(MobEffects.MOVEMENT_SLOWDOWN, 60, 0)), ParticleTypes.NOTE, SoundEvents.NOTE_BLOCK_BELL.value(), 0), (p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 2.3f, 0, 0.6f, 2.8f, 0, 0.3f, w, s, r); p.rot("head", 0.4f, 0, 0, 0.2f, 0, 0, w, s, r); p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r);
                    if (striking(s, r) || w > 0.6f) { float q = Mth.sin(a * 3.2f); p.add("armL", 0, 0, 0.3f * q); p.add("armR", 0, 0, 0.3f * q); p.add("body", 0, 0, 0.06f * q); pair(p, "earL", "earR", 0, 0, 0.4f * q, 0, 0, 0.4f * q, 1, 1, 0); }
                })
                // Foot thump: lifts a big foot and thumps the floor
                .atk(Atk.STOMP, 4, 3, 0, 80).anim((p, e, w, s, r, a) -> {
                    p.rot("legR", 1.3f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("body", 0.25f, 0, 0.1f, -0.2f, 0, 0, w, s, r);
                    pair(p, "earL", "earR", -0.2f, 0, 0, 0.6f, 0, 0.3f, w, s, r); pair(p, "armL", "armR", 0.4f, 0, 0.9f, 0.1f, 0, 0.3f, w, s, r);
                    p.pos("body", 0, 1.5f, 0, 0, -2.5f, -1, w, s, r);
                });
    }

    // ---------------------------------------------------------------- 4. Disco Droid – mirror-ball headed dancing robot toy
    static CreatureDef discoDroid() {
        int chrome = 0xb8c2cf, mag = 0xff3fb4;
        return CreatureDef.of("boogie_bot", "Boogie Bot", "ブギーボット").size(0.9f, 2.3f).hp(70).dmg(6).speed(0.3).kbRes(0.6).armor(4).egg(chrome, mag).spawn(1)
                // Piston punch: forearm retracts, then rams out on a piston
                .custom(6, 2.6f, 0, 40, 8, 3, 10, blast(0.3, 1.6f, null, ParticleTypes.CRIT, SoundEvents.PISTON_EXTEND, 0), (p, e, w, s, r, a) -> {
                    p.rot("armR", -0.6f, 0, 0.3f, 1.6f, 0, 0, w, s, r); p.pos("foreR", 0, 2, 0, 0, -3, 0, w, s, r);
                    p.rot("body", 0, -0.5f, 0, 0, 0.35f, 0, w, s, r); p.rot("armL", 0.8f, 0, -0.3f, -0.4f, 0, -0.2f, w, s, r);
                    p.rot("head", 0, 0.3f, 0, 0, -0.2f, 0, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -3, w, s, r);
                })
                // Laser beat: classic disco point – arm up, then snapped at the target with a dazzling beam
                .atk(Atk.SHOOT, 4, 14, 3, 50, 0xff3fb4, "blind").anim((p, e, w, s, r, a) -> {
                    p.rot("armR", 3.0f, 0, 0.3f, 1.57f, 0, 0, w, s, r); p.rot("armL", 0.2f, 0, -0.9f, 0.1f, 0, -0.9f, w, s, r);
                    p.rot("body", 0, 0, 0.18f, 0, 0, -0.08f, w, s, r); p.rot("legL", -0.3f, 0, -0.2f, 0, 0, -0.1f, w, s, r);
                    p.rot("head", 0.2f, -0.3f, 0, 0, 0, 0, w, s, r); p.scl("coreDot", 1, 1, 1, 2.2f, 2.2f, 1, w, s, r);
                })
                // Mirror-ball spin: twirls with arms out, scattering blinding light
                .custom(3, 3.2f, 0, 120, 10, 20, 10, blast(-2, 0.8f, fx(MobEffects.BLINDNESS, 30, 0), dust(0xff3fb4, 1.5f), SoundEvents.AMETHYST_BLOCK_CHIME, 5), (p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 0.4f, 0, 0.6f, 0.2f, 0, 1.5f, w, s, r); p.rot("legL", 0, 0, 0, 0.9f, 0, -0.3f, w, s, r);
                    p.rot("head", -0.3f, 0, 0, -0.2f, 0, 0, w, s, r);
                    if (striking(s, r)) { p.g("body")[1] += s * P * 8; p.g("antenna")[2] += 0.5f * Mth.sin(a * 2); }
                })
                // Floor drop: high-knee dance stomp
                .atk(Atk.STOMP, 5, 3, 0, 90).anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 2.8f, 0, 0.4f, 0.4f, 0, 0.8f, w, s, r); p.rot("legR", 1.6f, 0, 0, -0.1f, 0, 0, w, s, r);
                    p.rot("body", 0.25f, 0, -0.1f, -0.25f, 0, 0, w, s, r); p.pos("body", 0, 2, 0, 0, -2.5f, 0, w, s, r); p.rot("head", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r);
                });
    }

    // ---------------------------------------------------------------- 5. Crate o' Cuddlers – shipping crate stuffed with live plush
    static CreatureDef crateCuddlers() {
        int wood = 0xb07a45, teal = 0x2bb5a8;
        return CreatureDef.of("mini_boxy_boo", "Mini Boxy Boo", "ミニ・ボクシーブー").size(1.2f, 1.6f).hp(80).dmg(5).speed(0.26).kbRes(0.8).armor(3).egg(wood, teal).spawn(1)
                // Lid snap: lid creaks open, plush heads lean out, then SLAM shut on the target
                .atk(Atk.BITE, 5, 2, 0, 40).anim((p, e, w, s, r, a) -> {
                    p.rot("jaw", 1.1f, 0, 0, 0, 0, 0, w, s, r); p.rot("body", 0.15f, 0, 0, -0.3f, 0, 0, w, s, r);
                    p.pos("head", 0, 3, -1, 0, 0, 0, w, s, r); p.pos("pk1", 0, 2, -1, 0, 0, 0, w, s, r); p.pos("pk3", 0, 3, -2, 0, 0, 0, w, s, r);
                    pair(p, "armL", "armR", -0.3f, 0, 0.5f, 1.4f, 0, -0.2f, w, s, r);
                })
                // Spill: lid flung open, crate rattles, a cuddler tumbles out
                .atk(Atk.SUMMON, 0, 10, 0, 360, 2, "mini_huggy").anim((p, e, w, s, r, a) -> {
                    p.rot("jaw", 1.4f, 0, 0, 1.9f, 0, 0, w, s, r); p.pos("head", 0, 3, 0, 0, 5, 0, w, s, r); p.pos("pk1", 0, 3, 0, 0, 6, 0, w, s, r); p.pos("pk3", 0, 2, 0, 0, 5, -2, w, s, r);
                    pair(p, "armL", "armR", 2.4f, 0, 0.6f, 2.9f, 0, 0.9f, w, s, r);
                    p.add("body", 0, 0, 0.08f * Mth.sin(a * 2.5f) * (1 - r));
                })
                // Crate ram: tips forward on scurrying legs
                .atk(Atk.CHARGE, 6, 10, 3, 160).anim((p, e, w, s, r, a) -> {
                    p.rot("body", 0.15f, 0, 0, -0.35f, 0, 0, w, s, r); pair(p, "armL", "armR", -0.8f, 0, 0.4f, -1.4f, 0, 0.3f, w, s, r);
                    p.pos("body", 0, 0, 2, 0, 0, -2, w, s, r);
                    if (striking(s, r)) { float q = Mth.sin(a * 1.8f); p.g("legL")[0] = q * 1.2f; p.g("legR")[0] = -q * 1.2f; }
                })
                // Plush pitch: reaches over the top and hurls three stuffed balls
                .custom(3, 12, 3, 80, 12, 2, 10, volley(3, 0.18f, 0xf29bc0, "slow", 0), (p, e, w, s, r, a) -> {
                    p.rot("armR", 3.0f, 0, 0.2f, 0.9f, 0, -0.2f, w, s, r); p.rot("armL", 0.4f, 0, -0.6f, 1.2f, 0, -0.2f, w, s, r);
                    p.rot("jaw", 0.7f, 0, 0, 0.9f, 0, 0, w, s, r); p.rot("body", 0.15f, 0.3f, 0, -0.15f, -0.2f, 0, w, s, r);
                    p.pos("pk3", 0, 2, 0, 0, 4, -2, w, s, r);
                });
    }

    // ---------------------------------------------------------------- 6. Lantern Moth – lightbulb-bodied moth toy
    static CreatureDef lanternMoth() {
        int bulb = 0xffe27a, brass = 0xb8892e;
        return CreatureDef.of("glowby", "Glowby", "グロウビー").size(0.9f, 1.6f).hp(40).dmg(4).speed(0.34).kbRes(0.1).egg(bulb, brass).spawn(2)
                // Wing buffet: wings swept back, then clapped forward in a gust
                .custom(4, 3, 0, 50, 10, 4, 10, blast(0.1, 1.8f, fx(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), ParticleTypes.CLOUD, SoundEvents.PHANTOM_FLAP, 0), (p, e, w, s, r, a) -> {
                    p.rot("wingL", 0, 1.0f, 0, 0, -1.2f, 0, w, s, r); p.rot("wingR", 0, -1.0f, 0, 0, 1.2f, 0, w, s, r);
                    p.rot("wingL2", 0, 0.8f, 0, 0, -1.0f, 0, w, s, r); p.rot("wingR2", 0, -0.8f, 0, 0, 1.0f, 0, w, s, r);
                    p.rot("body", 0.2f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, 0, 1, 0, 0, -2, w, s, r);
                })
                // Spark mote: lantern abdomen curls under and flicks a burning spark
                .atk(Atk.SHOOT, 3, 12, 3, 50, 0xffe27a, "fire").anim((p, e, w, s, r, a) -> {
                    p.rot("tail", -0.7f, 0, 0, 0.5f, 0, 0, w, s, r); p.scl("tail", 1, 1, 1, 1.25f, 1.25f, 1.25f, w, s, r);
                    p.rot("body", 0.15f, 0, 0, -0.25f, 0, 0, w, s, r); pair(p, "antennaL", "antennaR", -0.4f, 0, 0.2f, -0.9f, 0, 0.1f, w, s, r);
                    pair(p, "wingL", "wingR", 0, -0.5f, 0, 0, 0.3f, 0, w, s, r);
                })
                // Flash burst: dims and folds wings, then flares blinding light
                .custom(3, 5, 0, 160, 16, 4, 12, blast(-2, 0.5f, both(fx(MobEffects.BLINDNESS, 60, 0), fx(MobEffects.GLOWING, 100, 0)), ParticleTypes.END_ROD, SoundEvents.FIREWORK_ROCKET_BLAST, 0), (p, e, w, s, r, a) -> {
                    p.scl("tail", 0.8f, 0.8f, 0.8f, 1.6f, 1.6f, 1.6f, w, s, r); pair(p, "wingL", "wingR", 0, -1.2f, 0, 0, 0.6f, 0, w, s, r);
                    pair(p, "wingL2", "wingR2", 0, -1.0f, 0, 0, 0.5f, 0, w, s, r); p.pos("body", 0, -1.5f, 0, 0, 1.5f, 0, w, s, r);
                    pair(p, "armL", "armR", 0.3f, 0, -0.2f, 0.4f, 0, 1.2f, w, s, r); p.rot("head", 0.3f, 0, 0, -0.5f, 0, 0, w, s, r);
                    if (w > 0.4f && s <= 0) p.add("body", 0, 0, 0.06f * Mth.sin(a * 4));
                })
                // Flutter dive: frantic flapping, dives at the target
                .atk(Atk.POUNCE, 4, 7, 2.5f, 80).anim((p, e, w, s, r, a) -> {
                    p.rot("body", 0.2f, 0, 0, -0.8f, 0, 0, w, s, r); pair(p, "armL", "armR", -0.3f, 0, 0.2f, 1.8f, 0, 0.2f, w, s, r);
                    p.pos("body", 0, -1.5f, 0, 0, 1, -3, w, s, r);
                    float f = Mth.sin(a * 2.2f) * 0.8f * (1 - r); p.add("wingL", 0, f, 0); p.add("wingR", 0, -f, 0); p.add("wingL2", 0, f, 0); p.add("wingR2", 0, -f, 0);
                });
    }

    // ---------------------------------------------------------------- 7. Quilt Phantom – walking patchwork blanket
    static CreatureDef quiltPhantom() {
        int blue = 0x5b9bd5, yellow = 0xf0c75e;
        return CreatureDef.of("nightmare_kissy_missy", "Nightmare Kissy Missy", "ナイトメア・キッシーミッシー").size(1.0f, 2.5f).hp(75).dmg(6).speed(0.28).kbRes(0.4).egg(blue, yellow).spawn(1)
                // Swaddle: rears up spreading its flaps, then folds them shut around the victim
                .atk(Atk.GRAB, 5, 3, 0, 150, 40, "").anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 2.2f, 0, 1.0f, 1.4f, 0, -0.9f, w, s, r); p.pos("body", 0, 2, 2, 0, -1, -5, w, s, r);
                    p.rot("body", 0.25f, 0, 0, -0.45f, 0, 0, w, s, r); p.rot("head", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("jaw", -0.4f, 0, 0, -0.7f, 0, 0, w, s, r);
                    if (s >= 1 && r <= 0) { float q = Mth.sin(a * 0.7f); p.add("armL", 0.1f * q, 0, 0.1f * q); p.add("armR", -0.1f * q, 0, -0.1f * q); p.g("body")[7] = 1 + 0.05f * q; }
                })
                // Smother shroud: billows outward, dropping suffocating darkness around it
                .custom(3, 4, 0, 180, 16, 6, 12, blast(-2, 0.4f, both(fx(MobEffects.DARKNESS, 100, 0), both(fx(MobEffects.MOVEMENT_SLOWDOWN, 60, 2), fx(MobEffects.BLINDNESS, 40, 0))), ParticleTypes.SQUID_INK, SoundEvents.WOOL_PLACE, 0), (p, e, w, s, r, a) -> {
                    p.scl("body", 1, 1.15f, 1, 1.35f, 0.8f, 1.35f, w, s, r); pair(p, "armL", "armR", 0.3f, 0, 0.3f, 0.2f, 0, 1.55f, w, s, r);
                    p.rot("head", 0.5f, 0, 0, -0.2f, 0, 0, w, s, r); p.rot("jaw", -0.3f, 0, 0, -0.9f, 0, 0, w, s, r);
                    pair(p, "hem1", "hem3", 0, 0, 0, 0, 0, 0.7f, w, s, r);
                })
                // Flap slap: a wide backhanded swat with the right flap
                .atk(Atk.SWIPE, 6, 3.2f, 0, 35).anim((p, e, w, s, r, a) -> {
                    p.rot("armR", 1.4f, -1.4f, 0.4f, 1.3f, 1.3f, 0, w, s, r); p.rot("armL", 0.3f, 0, -0.5f, 0.2f, 0, -0.3f, w, s, r);
                    p.rot("body", 0, -0.7f, 0, -0.1f, 0.7f, 0, w, s, r); p.rot("flapR", 0.6f, 0, 0, -0.8f, 0, 0, w, s, r); p.rot("head", 0, 0.4f, 0, 0, -0.4f, 0, w, s, r);
                })
                // Corner flick: snaps a stretched blanket corner like a wet towel
                .atk(Atk.WHIP, 5, 6, 2, 80).anim((p, e, w, s, r, a) -> {
                    p.rot("armL", 2.8f, -0.3f, -0.5f, 1.57f, 0, 0, w, s, r); p.scl("armL", 1, 1, 1, 1, 2.3f, 1, w, s, r); p.rot("flapL", 0.9f, 0, 0, -1.0f, 0, 0, w, s, r);
                    p.rot("body", 0.25f, 0.4f, 0, -0.4f, -0.3f, 0, w, s, r); p.rot("armR", 0.5f, 0, 0.6f, 0.3f, 0, 0.4f, w, s, r);
                })
                // Drape drop: spreads like a gliding sheet and falls on the target
                .atk(Atk.POUNCE, 5, 6, 2, 90).anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 0.6f, 0, 0.5f, 0.3f, 0, 1.45f, w, s, r); p.rot("body", 0.2f, 0, 0, -1.2f, 0, 0, w, s, r);
                    p.pos("body", 0, -3, 0, 0, 2, -6, w, s, r); p.rot("head", 0.2f, 0, 0, 0.9f, 0, 0, w, s, r);
                    if (striking(s, r)) { float q = Mth.sin(a * 2f) * 0.2f; p.add("armL", 0, 0, -q); p.add("armR", 0, 0, q); }
                });
    }

    // ---------------------------------------------------------------- 8. Bubble Barb – spiky pufferfish bath toy on stubby feet
    static CreatureDef bubbleBarb() {
        int orange = 0xf5a03a, spike = 0xfff1d0, fin = 0x3fb8e0;
        CreatureDef d = CreatureDef.of("maggie_mako", "Maggie Mako", "マギー・マコ").size(1.0f, 1.3f).hp(45).dmg(4).speed(0.27).kbRes(0.3).egg(orange, fin).spawn(2);
        return d
                // Bubble spit: gulps (swells), then puffs a slowing bubble with recoil
                .atk(Atk.SHOOT, 3, 12, 3, 40, 0x9fe8ff, "slow").anim((p, e, w, s, r, a) -> {
                    p.scl("body", 1.15f, 1.1f, 1.15f, 0.9f, 0.95f, 0.9f, w, s, r); p.scl("lipU", 0.7f, 1.2f, 1.4f, 1, 1, 1, w, s, r);
                    p.rot("jaw", 0, 0, 0, -0.7f, 0, 0, w, s, r); p.rot("body", 0.2f, 0, 0, -0.1f, 0, 0, w, s, r); p.pos("body", 0, 0, 0, 0, 0, 2, w, s, r);
                })
                // Puff up: gulps air then balloons, every spike jabbing outward (poison)
                .custom(5, 2.8f, 0, 140, 14, 16, 12, (m, s, t) -> {
                    blast(-2, 1.3f, fx(MobEffects.POISON, 60, 0), ParticleTypes.BUBBLE_POP, SoundEvents.PUFFER_FISH_BLOW_UP, 0).tick(m, s, t);
                    if (t > s.wind() + 1 && t < s.wind() + s.strike() && t % 4 == 0 && m.level() instanceof ServerLevel)
                        for (LivingEntity e : Fx.foes(m, m.position(), 2.0)) { e.invulnerableTime = 0; Fx.hit(m, e, 1, 0.4f, e.position().subtract(m.position())); }
                }, (p, e, w, s, r, a) -> {
                    p.scl("body", 0.85f, 0.9f, 0.85f, 1.7f, 1.6f, 1.7f, w, s, r); p.rot("jaw", 0, 0, 0, 0.2f, 0, 0, w, s, r);
                    for (int i = 0; i < 8; i++) p.scl("spike" + i, 0.6f, 0.6f, 0.6f, 1.8f, 1.8f, 1.8f, w, s, r);
                    p.scl("eyeL", 1, 1, 1, 1.3f, 1.3f, 1, w, s, r); p.scl("eyeR", 1, 1, 1, 1.3f, 1.3f, 1, w, s, r);
                    if (striking(s, r)) p.add("body", 0, 0.05f * Mth.sin(a * 3), 0);
                })
                // Lip smack: hops forward with a huge kissy chomp
                .atk(Atk.BITE, 4, 1.8f, 0, 30).anim((p, e, w, s, r, a) -> {
                    p.rot("jaw", -1.0f, 0, 0, 0.1f, 0, 0, w, s, r); p.scl("lipU", 1, 1, 1, 1.2f, 1.4f, 1.6f, w, s, r);
                    p.pos("body", 0, 0, 2, 0, 2, -4, w, s, r); p.rot("body", 0.3f, 0, 0, -0.4f, 0, 0, w, s, r); p.rot("tail", 0, 0.6f, 0, 0, -0.7f, 0, w, s, r);
                })
                // Bubble barrage: rhythmic pumping, streams fans of bubbles
                .custom(2, 10, 2, 120, 12, 10, 10, volley(3, 0.25f, 0x9fe8ff, "slow", 4), (p, e, w, s, r, a) -> {
                    p.rot("body", 0.15f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("jaw", -0.3f, 0, 0, -0.6f, 0, 0, w, s, r);
                    if (striking(s, r) || w > 0.5f) { float q = Mth.sin(a * 1.6f); p.g("body")[6] = p.g("body")[8] = 1 + 0.12f * q; p.g("jaw")[0] -= 0.3f * Math.max(0, q); }
                });
    }

    // ---------------------------------------------------------------- 9. Longarm Sweeper – towering red/orange plush with floor-dragging arms
    static CreatureDef longarmSweeper() {
        int red = 0xd9482b, orange = 0xf08a2a, mouth = 0x18040a;
        CreatureDef d = CreatureDef.of("daddy_long_legs", "Daddy Long Legs", "ダディ・ロングレッグス").size(1.3f, 3.6f).hp(160).dmg(9).speed(0.32).kbRes(0.7).egg(red, orange).spawn(1);
        return d
                // Floor sweep (signature): coils the torso, drags the right arm back, then a low 240° sweep that bowls everything aside
                .custom(9, 5, 0, 70, 16, 6, 14, (m, s, t) -> {
                    blast(-0.5, 0, fx(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), ParticleTypes.SWEEP_ATTACK, SoundEvents.PLAYER_ATTACK_SWEEP, 0).tick(m, s, t);
                    if (t == s.wind() + 1) { Vec3 side = Fx.flat(m).yRot(-1.57f); for (LivingEntity e : Fx.arc(m, s.reach(), -0.5)) { e.setDeltaMovement(side.x * 1.6, 0.45, side.z * 1.6); e.hurtMarked = true; } }
                }, (p, e, w, s, r, a) -> {
                    p.rot("body", 0.2f, -0.9f, 0, -0.35f, 1.2f, 0, w, s, r); p.pos("body", 0, -3, 2, 0, -5, -2, w, s, r);
                    p.rot("armR", -0.7f, 0, 0.7f, 1.2f, 0, -1.0f, w, s, r); p.rot("armL", 0.7f, 0, 0.4f, -0.4f, 0, -0.9f, w, s, r);
                    p.rot("head", 0.1f, 0.7f, 0, 0, -0.9f, 0, w, s, r); p.rot("jaw", -0.3f, 0, 0, -0.6f, 0, 0, w, s, r);
                    pair(p, "legL", "legR", -0.3f, 0, 0, 0.35f, 0, 0, w, s, r);
                })
                // Long reach: arm cocked behind the head, lashes out across the room
                .atk(Atk.WHIP, 8, 9, 3, 90).anim((p, e, w, s, r, a) -> {
                    p.rot("armR", 2.9f, 0.3f, 0.4f, 1.5f, 0, 0, w, s, r); p.scl("armR", 1, 1, 1, 1, 1.5f, 1, w, s, r);
                    p.rot("body", 0.3f, -0.5f, 0, -0.4f, 0.3f, 0, w, s, r); p.rot("armL", 0.4f, 0, -0.5f, -0.4f, 0, -0.3f, w, s, r);
                    p.rot("head", 0.2f, 0.4f, 0, -0.1f, -0.2f, 0, w, s, r);
                })
                // Twin hammer: both arms raised to the ceiling, brought down in a crushing double fist
                .atk(Atk.SLAM, 10, 3.5f, 0, 110).anim((p, e, w, s, r, a) -> {
                    pair(p, "armL", "armR", 3.1f, 0, 0.2f, 0.6f, 0, 0.05f, w, s, r); p.rot("body", 0.3f, 0, 0, -0.8f, 0, 0, w, s, r);
                    p.pos("body", 0, 2, 3, 0, -6, -5, w, s, r); p.rot("head", 0.4f, 0, 0, -0.3f, 0, 0, w, s, r); p.rot("jaw", -0.9f, 0, 0, 0, 0, 0, w, s, r);
                    pair(p, "legL", "legR", 0.1f, 0, 0, -0.4f, 0, 0, w, s, r);
                })
                // Snatch: one long arm darts out, then hauls the victim up to its gnashing mouth
                .atk(Atk.GRAB, 7, 4, 0, 180, 40, "").anim((p, e, w, s, r, a) -> {
                    p.rot("armR", 0.9f, 0, 0.6f, 1.6f, 0, -0.1f, w, s, r); p.rot("armL", 0.3f, 0, -0.4f, 0.4f, 0, -0.5f, w, s, r);
                    p.rot("body", 0.15f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("head", 0.2f, 0, 0, -0.1f, 0, 0, w, s, r);
                    if (s >= 1 && r <= 0) { p.g("armR")[0] = 2.1f; p.g("armR")[2] = -0.3f; p.g("jaw")[0] = -0.5f - 0.5f * Mth.sin(a * 1.1f); p.g("head")[0] = 0.25f; }
                })
                // Roar: chest thrust out, arms flung wide, head craned forward
                .atk(Atk.SCREAM, 3, 9, 3, 260).anim((p, e, w, s, r, a) -> {
                    p.rot("head", 0.5f, 0, 0, -0.35f, 0, 0, w, s, r); p.rot("jaw", -0.6f, 0, 0, -1.2f, 0, 0, w, s, r); p.rot("body", 0.4f, 0, 0, -0.25f, 0, 0, w, s, r);
                    pair(p, "armL", "armR", 0.4f, 0, 0.5f, 0.6f, 0, 1.3f, w, s, r); p.scl("body", 1, 1, 1, 1.08f, 1.04f, 1.08f, w, s, r);
                    if (striking(s, r)) { p.add("head", 0, 0, Mth.sin(a * 3f) * 0.1f); p.add("armL", 0, 0, -Mth.sin(a * 3f) * 0.1f); p.add("armR", 0, 0, Mth.sin(a * 3f) * 0.1f); }
                });
    }

    private BatchA() {}
}
