package com.poppy.mod.client;

import com.poppy.mod.creature.CreatureDef;
import com.poppy.mod.entity.Atk;
import com.poppy.mod.entity.PoppyMob;
import net.minecraft.util.Mth;

/** Pose generation: locomotion/idle from the def, then the active attack's choreography on top. */
public final class Anim {
    static final float P = (float) Math.PI;
    /** QA mode (-Dpoppy.still): freeze idle time so screenshots are reproducible. */
    static final boolean STILL = System.getProperty("poppy.still") != null;

    /** Ticks a creature takes to buckle, topple and settle (see PoppyMob.tickDeath). */
    public static final int DEATH = 34;

    static Pose compute(PoppyMob e, Rig rig, Motion mo, float pt, float age, float headYaw, float headPitch) {
        Pose p = new Pose();
        if (STILL) age = 0;
        CreatureDef d = e.def;
        float amp = STILL && Motion.FAKE == 0 ? 0 : Motion.at(mo.amp, pt), run = Motion.at(mo.run, pt), chase = Motion.at(mo.chase, pt), ph = Motion.at(mo.phase, pt), air = Motion.at(mo.air, pt);
        float gait = amp * d.gaitAmp, move = Math.min(1, amp * 3), dead = e.deathTime > 0 ? Mth.clamp((e.deathTime + pt - 1) / DEATH, 0, 1) : 0, calm = 1 - 0.7f * move;
        for (CreatureDef.Part n : d.parts) {
            float[] a = p.g(n.name);
            a[0] += n.rx; a[1] += n.ry; a[2] += n.rz;
            if (n.scl != 0) { a[6] *= n.scl; a[7] *= n.scl; a[8] *= n.scl; }
            if (n.swayAmp != 0 && dead == 0) a[n.swayAxis] += Mth.sin(age * n.swaySpeed + n.swayPhase) * n.swayAmp * (n.name.startsWith("leg") || n.name.startsWith("shin") ? 0.4f * (1 - move) : calm);
        }
        boolean shut = e.getHealth() <= 0 || e.hurtTime > 0 || blinking(e) || System.getProperty("poppy.hurt") != null || System.getProperty("poppy.blink") != null;
        if (shut) for (var n : rig.by.values()) if (n.eye) p.g(n.p.name)[7] *= 0.12f;

        // legs: long planted stance, quick lifted swing with the knee folding under the body
        float duty = duty(run);
        for (Rig.Leg l : rig.legs) {
            float u = Mth.frac((ph + l.phase) / Mth.TWO_PI), A = amp, th, knee, lift = 0;
            if (u < duty) { float k = u / duty; th = A * (1 - 2 * k); knee = Mth.sin(P * k) * 0.14f * move; }
            else { float k = (u - duty) / (1 - duty); th = A * (-1 + 2 * Pose.ease(k)) + Mth.sin(P * k) * A * 0.35f; lift = Mth.sin(P * Math.min(1, k * 1.12f)); knee = lift * (0.45f + 1.25f * run) * Math.min(1, A * 3); }
            th = Mth.lerp(air, th, l.phase > 1 ? 0.55f : -0.35f); knee = Mth.lerp(air, knee, 0.7f);
            p.g(l.name)[0] += th + knee * 0.45f;
            if (l.shin != null) p.g(l.shin)[0] -= knee; else p.g(l.name)[4] += lift * A * l.len * 0.3f;
            if (l.foot != null) p.g(l.foot)[0] -= (th - knee * 0.55f) * 0.6f;
            if (d.crouch * chase > 0) { // spider crouch: knees up past the body, shins planted wide
                float c = d.crouch * chase * (l.name.endsWith("L") ? -1 : 1); String low = l.name.replace("arm", "fore").replace("leg", "shin"), end = l.name.replace("arm", "hand").replace("leg", "foot");
                p.g(l.name)[2] += 0.6f * c; if (p.has(low)) p.g(low)[2] += 0.12f * c; if (p.has(end)) p.g(end)[2] -= 0.72f * c;
                if (l.name.startsWith("arm")) p.g(l.name)[0] += d.hunch * chase; // the trunk pitches forward, its limbs stay upright
            }
        }
        if (d.crouch * chase > 0 && p.has("neck")) { p.g("neck")[0] -= 1.05f * d.crouch * chase; p.g("head")[0] += 0.95f * d.crouch * chase; }
        for (CreatureDef.Part n : d.parts) if (n.walkAmp != 0 && rig.legs.stream().noneMatch(l -> l.name.equals(n.name))) p.g(n.name)[0] += Mth.cos(ph + n.walkPhase) * n.walkAmp * gait;

        // arms counter-swing with a trailing, bent elbow; hunters carry them forward
        float reach = rig.biped && d.h >= 1.5f ? chase * (0.35f + 0.35f * run) * d.carry : 0, wide = d.spread * Math.max(chase, Math.min(1, gait * 3)), back = d.sweep * run;
        for (Rig.Arm r : rig.arms) {
            float[] a = p.g(r.name); boolean own = rig.by.get(r.name).p.walkAmp != 0;
            float sw = own ? 0 : Mth.cos(ph + (r.side < 0 ? P : 0)) * gait * 0.95f * (1 - 0.4f * reach);
            a[0] += sw + reach * 0.75f - back; a[1] -= r.side * 0.6f * reach; /* a raised arm opens outwards about y; z would fold it over the face */ a[2] += r.side * (0.05f + 0.1f * run) * (1 - reach) + r.side * wide + air * r.side * 0.5f;
            if (r.fore != null) p.g(r.fore)[0] += rig.biped ? 0.12f + 0.55f * run + 0.2f * reach + Math.max(0, sw) * 0.6f : 0;
        }

        float w = 0, st = 0, r = 0; int at = e.atk() < d.attacks.size() ? e.atk() : -1;
        float s2 = Mth.sin(2 * ph), s1 = Mth.sin(ph), squash = Motion.at(mo.squash, pt), size = rig.legLen, two = rig.biped ? 1 : 0.35f;
        String trunk = p.has("body") ? "body" : null;
        if (trunk != null) {
            float[] b = p.g(trunk);
            b[0] += -gait * 0.10f - chase * ((0.05f + 0.13f * move) * two + d.hunch) + Motion.at(mo.lean, pt) + Motion.at(mo.gx, pt) + s2 * gait * 0.03f;
            b[1] += s1 * gait * 0.16f * two; b[2] += Mth.cos(ph) * gait * 0.09f * two * d.waddle + Motion.at(mo.bank, pt) + Motion.at(mo.gz, pt);
            b[3] += Mth.cos(ph) * gait * size * 0.05f * two * d.waddle + (rig.biped && dead == 0 ? Mth.sin(age * 0.035f) * size * 0.012f * calm : 0);
            float br = dead > 0 ? 0 : Mth.sin(age * (0.09f + 0.12f * chase)) * (0.012f + 0.008f * chase);
            b[7] *= 1 + br + squash; b[6] *= 1 + br * 0.6f - squash * 0.5f; b[8] *= 1 + br * 0.6f - squash * 0.5f;
            b[1] += -headYaw * Mth.DEG_TO_RAD * 0.18f * two;
        }
        if (p.has("head")) {
            float[] h = p.g("head"); float share = trunk == null ? 1 : 1 - 0.18f * two;
            h[1] += -headYaw * Mth.DEG_TO_RAD * share + Motion.at(mo.lookY, pt) - s1 * gait * 0.14f * two;
            h[0] += -headPitch * Mth.DEG_TO_RAD + Motion.at(mo.lookX, pt) + gait * 0.07f + chase * ((0.04f + 0.1f * move) * two + d.hunch * 0.9f) + Motion.at(mo.gx, pt) * 0.8f - s2 * gait * 0.025f;
            h[2] += -Mth.cos(ph) * gait * 0.06f * two * d.waddle + Motion.at(mo.gz, pt) * 1.2f;
        }
        for (int i = 0; i < rig.chain.size(); i++) p.g(rig.chain.get(i))[1] += Mth.sin(ph * 0.5f - i * 0.9f) * (0.05f + gait * 0.28f) * (dead > 0 ? 0 : 1);

        if (at >= 0) {
            var sp = d.attacks.get(at);
            float t = e.atkTick() + pt;
            w = Mth.clamp(t / sp.wind(), 0, 1); st = Mth.clamp((t - sp.wind()) / sp.strike(), 0, 1); r = Mth.clamp((t - sp.wind() - sp.strike()) / sp.rec(), 0, 1);
            float[] fore = new float[rig.arms.size()];
            for (int i = 0; i < fore.length; i++) if (rig.arms.get(i).fore != null) fore[i] = p.g(rig.arms.get(i).fore)[0];
            float hip = trunk == null ? 0 : p.g(trunk)[5]; p.unit = Math.min(1, d.h / 2.4f);
            if (sp.anim() != null) sp.anim().apply(p, e, w, st, r, age);
            else pose(p, sp.kind(), w, st, r, age, e);
            if (trunk != null) { hip = p.g(trunk)[5] - hip; for (Rig.Leg l : rig.legs) if (!l.chain[0].p.name.equals(trunk)) { // the hips go with a lunging trunk, the feet stay where they stand
                float[] a = p.g(l.name); float tilt = (float) Math.atan2(hip, l.len); a[5] += hip; a[0] += tilt; if (l.foot != null) p.g(l.foot)[0] -= tilt; } }
            // elbows the choreography left alone: cock during the windup, snap straight on the hit
            for (int i = 0; i < fore.length; i++) if (rig.arms.get(i).fore != null && rig.biped) { float[] a = p.g(rig.arms.get(i).fore); if (a[0] == fore[i]) a[0] += r > 0 ? 0.1f * (1 - r) : Mth.lerp(Pose.strike(st), 0.75f * Pose.wind(w), 0.08f); }
            if (w > 0.55f && st == 0 && trunk != null) { float q = (w - 0.55f) * 0.035f; p.add(trunk, Mth.sin(age * 2.9f) * q, 0, Mth.sin(age * 3.7f) * q); }
        }
        if (dead > 0) die(p, rig, dead);
        if (trunk != null) { float[] b = p.g(trunk); mo.sample(b[0], b[1], b[2]); }
        if (!STILL) mo.springs(p, pt, 1 - 0.6f * dead);
        p.rootY = (rig.ground(p) + (rig.legs.isEmpty() ? 0 : Mth.abs(s1) * gait * run * size * 0.12f)) * (1 - air);
        return p;
    }
    /** Share of the stride a foot spends on the ground: long when walking, short when running. */
    static float duty(float run) { return 0.62f - 0.2f * run; }
    static boolean blinking(PoppyMob e) { return !STILL && (e.tickCount - e.held + e.getId() * 13) % 90 < 4; }

    /** Knees give way and the limbs go slack; PoppyRenderer topples the whole model on top of this. */
    private static void die(Pose p, Rig rig, float t) {
        float k = Pose.ease(t / 0.35f), slack = Pose.ease((t - 0.25f) / 0.5f), flat = 1 - Pose.ease((t - 0.45f) / 0.35f);
        for (Rig.Leg l : rig.legs) { float b = k * (l.phase > 1 ? 1f : 0.75f) * (0.3f + 0.7f * flat); if (l.shin != null && rig.biped) { p.g(l.name)[0] += 0.55f * b; p.g(l.shin)[0] -= 1.15f * b; } else p.g(l.name)[2] += (l.name.endsWith("L") ? -1 : 1) * 0.25f * k; }
        for (Rig.Arm a : rig.arms) { float[] q = p.g(a.name); q[0] += 0.5f * k * flat - slack * 0.15f; q[2] += a.side * 0.7f * slack; if (a.fore != null) p.g(a.fore)[0] += 0.3f * slack; }
        if (p.has("head")) { float[] h = p.g("head"); h[0] -= 0.4f * k * flat; h[2] += 0.3f * slack; }
        if (p.has("body") && rig.biped) p.g("body")[0] -= 0.22f * k * flat;
    }

    /** Apply to every node whose name starts with prefix. */
    private static void each(Pose p, String prefix, java.util.function.Consumer<String> f) { for (String n : java.util.List.copyOf(p.m.keySet())) if (n.startsWith(prefix)) f.accept(n); }
    /** Arms: side sign +1 for names containing R, -1 for L; rz and ry mirrored accordingly. */
    private static void arms(Pose p, float ax, float ay, float az, float bx, float by, float bz, float w, float s, float r) {
        each(p, "arm", n -> { float sg = n.startsWith("armL") ? -1 : 1; p.rot(n, ax, ay * sg, az * sg, bx, by * sg, bz * sg, w, s, r); });
    }
    private static void legs(Pose p, float ax, float bx, float w, float s, float r) {
        each(p, "leg", n -> { float sg = n.startsWith("legL") ? -1 : 1; p.rot(n, ax * (sg > 0 ? 1 : 0.6f), 0, 0, bx * (sg > 0 ? 1 : 0.6f), 0, 0, w, s, r); });
    }

    private static void pose(Pose p, Atk k, float w, float s, float r, float age, PoppyMob e) {
        boolean hold = s >= 1 && r <= 0;
        switch (k) {
            case SWIPE -> {
                p.rot("armR", 1.5f, -1.6f, 0.15f, 1.5f, 1.4f, 0f, w, s, r); p.rot("armL", 0.4f, 0, -0.6f, 0.2f, 0, -0.3f, w, s, r);
                p.rot("body", 0.05f, -0.8f, 0, -0.1f, 0.8f, 0, w, s, r); p.rot("head", 0, 0.5f, 0, 0, -0.5f, 0, w, s, r);
                legs(p, -0.5f, 0.4f, w, s, r); p.pos("body", 0, 0, 3, 0, 0, -4, w, s, r);
            }
            case GRAB -> {
                arms(p, 1.5f, 0, 1.0f, 1.55f, 0.25f, -0.15f, w, s, r); p.rot("body", 0.3f, 0, 0, -0.45f, 0, 0, w, s, r); p.rot("head", 0.3f, 0, 0, -0.2f, 0, 0, w, s, r);
                p.pos("body", 0, 0, 4, 0, -1, -6, w, s, r);
                if (hold) { float q = Mth.sin(age * 0.9f) * 0.08f; arms(p, q, 0, q, q, 0, q, 1, 1, 0); p.pos("body", 0, 0, 0, 0, -1 + Mth.sin(age * 0.9f), -6, 1, 1, 0); }
            }
            case POUNCE -> {
                p.pos("body", 0, -7, 0, 0, 4, -10, w, s, r); p.rot("body", -0.5f, 0, 0, -1.1f, 0, 0, w, s, r);
                arms(p, -0.9f, 0, 0.3f, 2.7f, 0, 0.2f, w, s, r); legs(p, 1.0f, 0.9f, w, s, r); p.rot("head", 0.4f, 0, 0, 0.8f, 0, 0, w, s, r); p.rot("jaw", -0.2f, 0, 0, -0.8f, 0, 0, w, s, r);
                p.rot("tail", 0.2f, 0, 0, -0.5f, 0, 0, w, s, r);
            }
            case SLAM -> {
                arms(p, 3.05f, 0, 0.25f, 0.5f, 0, 0.1f, w, s, r); p.rot("body", 0.45f, 0, 0, -0.75f, 0, 0, w, s, r); p.pos("body", 0, 2, 3, 0, -5, -6, w, s, r);
                p.rot("head", 0.4f, 0, 0, -0.5f, 0, 0, w, s, r); legs(p, 0.2f, -0.3f, w, s, r);
            }
            case STOMP -> {
                p.rot("legR", 1.4f, 0, 0, 0f, 0, 0, w, s, r); p.rot("legL", -0.2f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("body", 0.25f, 0, 0, -0.25f, 0, 0, w, s, r);
                arms(p, 0.5f, 0, 1.1f, 0.2f, 0, 0.3f, w, s, r); p.pos("body", 0, 1, 0, 0, -4, -2, w, s, r);
            }
            case BITE -> {
                p.rot("jaw", -1.0f, 0, 0, 0.05f, 0, 0, w, s, r); p.rot("head", 0.7f, 0, 0, -0.5f, 0, 0, w, s, r); p.rot("body", 0.35f, 0, 0, -0.5f, 0, 0, w, s, r);
                p.pos("head", 0, 0, 2, 0, -2, -6, w, s, r); p.pos("body", 0, 0, 3, 0, 0, -7, w, s, r); arms(p, -0.4f, 0, 0.7f, 0.6f, 0, 0.4f, w, s, r);
            }
            case SPIN -> {
                arms(p, 0.1f, 0, 0.5f, 0f, 0, 1.57f, w, s, r); p.rot("body", 0.2f, 0, 0, 0.05f, 0, 0, w, s, r);
                if (s > 0 && r <= 0) p.g("body")[1] += s * Mth.TWO_PI * 3; else if (r > 0) p.g("body")[1] += Pose.ease(1 - r) * 0.0f;
                p.rot("head", 0.3f, 0, 0, 0f, 0, 0, w, s, r); legs(p, 0.2f, 0.7f, w, s, r);
                if (r > 0) p.add("head", 0, Mth.sin(age * 0.8f) * 0.3f * (1 - r), 0);
            }
            case SCREAM -> {
                p.rot("head", 0.7f, 0, 0, 0.45f, 0, 0, w, s, r); p.rot("jaw", -1.1f, 0, 0, -1.2f, 0, 0, w, s, r); p.rot("body", 0.35f, 0, 0, 0.2f, 0, 0, w, s, r);
                arms(p, 0.4f, 0, 0.6f, 0.9f, 0, 1.0f, w, s, r); p.scl("body", 1, 1, 1, 1.08f, 1.04f, 1.08f, w, s, r);
                if (s > 0 && r <= 0) { p.add("head", 0, 0, Mth.sin(age * 3f) * 0.12f); p.add("body", 0, 0, Mth.sin(age * 3.2f) * 0.05f); }
            }
            case GAS -> {
                p.scl("body", 1, 1, 1, 1.12f, 1.05f, 1.12f, w, s, r); p.rot("head", -0.35f, 0, 0, 0.1f, 0, 0, w, s, r); p.rot("jaw", -0.3f, 0, 0, -1.0f, 0, 0, w, s, r);
                p.rot("body", 0.2f, 0, 0, -0.2f, 0, 0, w, s, r); arms(p, 0.2f, 0, 0.9f, 0.6f, 0, 0.35f, w, s, r);
                if (s > 0 && r <= 0) p.add("head", Mth.sin(age * 1.4f) * 0.1f, 0, 0);
            }
            case WHIP -> {
                p.rot("armR", 2.6f, 0.3f, 0.5f, 1.57f, 0f, 0, w, s, r); p.scl("armR", 1, 1, 1, 1, 2.3f, 1, w, s, r); p.rot("armL", 0.5f, 0, -0.6f, 0.3f, 0, -0.4f, w, s, r);
                p.rot("body", 0.35f, -0.4f, 0, -0.5f, 0.3f, 0, w, s, r); p.pos("body", 0, 0, 3, 0, 0, -5, w, s, r);
            }
            case SHOOT -> {
                p.rot("armR", 2.2f, 0, 0.2f, 1.5f, 0, 0, w, s, r); p.rot("head", 0.5f, 0, 0, -0.1f, 0, 0, w, s, r); p.rot("jaw", -0.7f, 0, 0, 0f, 0, 0, w, s, r);
                p.rot("body", -0.1f, 0, 0, 0.3f, 0, 0, w, s, r); p.scl("body", 1, 1, 1, 0.94f, 0.96f, 0.94f, w, s, r);
            }
            case CHARGE -> {
                p.rot("body", -0.3f, 0, 0, -0.65f, 0, 0, w, s, r); arms(p, -1.0f, 0, 0.2f, -1.5f, 0, 0.1f, w, s, r); p.rot("head", 0.2f, 0, 0, 0.3f, 0, 0, w, s, r);
                legs(p, 0.5f, 0, w, s, r); p.pos("body", 0, -3, 0, 0, -1, -4, w, s, r);
                if (s > 0 && r <= 0) { float q = Mth.sin(age * 1.3f) * 1.2f; p.g("legR")[0] = q; p.g("legL")[0] = -q; }
            }
            case CLAP -> {
                arms(p, 1.2f, 0, 1.35f, 1.57f, 0, 0.0f, w, s, r); p.rot("body", 0.25f, 0, 0, -0.3f, 0, 0, w, s, r); p.pos("body", 0, 0, 2, 0, 0, -4, w, s, r);
            }
            case CUSTOM -> {}
            case SUMMON -> {
                arms(p, 2.8f, 0, 0.6f, 1.0f, 0, 0.5f, w, s, r); p.rot("head", 0.55f, 0, 0, -0.2f, 0, 0, w, s, r); p.pos("body", 0, 0, 0, 0, -2, 0, w, s, r);
                if (s > 0 && r <= 0) p.add("head", 0, 0, Mth.sin(age * 2f) * 0.1f);
            }
        }
    }
    private Anim() {}
}
