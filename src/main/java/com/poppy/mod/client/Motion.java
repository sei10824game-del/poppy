package com.poppy.mod.client;

import com.poppy.mod.entity.Atk;
import com.poppy.mod.entity.PoppyMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RenderShape;

/**
 * Client-side physical state of one creature, stepped once per tick: stride phase driven by the distance really covered
 * (so feet do not slide), acceleration and turn lean, and damped springs for everything that hangs off the body.
 */
final class Motion {
    /** Dev override (-Dpoppy.gait=blocksPerSecond): walk on the spot for screenshots; negative = chasing. */
    static final float FAKE = Float.parseFloat(System.getProperty("poppy.gait", "0"));

    final Rig rig;
    private int tick = -1;
    private double lx, lz, ly;
    private float lastYaw, v, bx, by, bz, lbx, lby, lbz, lookT;
    /** {previous, current} per channel, interpolated by the partial tick. */
    final float[] phase = new float[2], amp = new float[2], run = new float[2], chase = new float[2], lean = new float[2], bank = new float[2], air = new float[2], gx = new float[2], gz = new float[2], lookY = new float[2], lookX = new float[2], squash = new float[2];
    private float vgx, vgz, vsq, goalY, goalX;
    /** Springs: [part][axis x,y,z] position, previous position, velocity. */
    private final float[][] pos, old, vel;

    private Motion(Rig r) { rig = r; int n = r.loose.size(); pos = new float[n][3]; old = new float[n][3]; vel = new float[n][3]; }

    static Motion of(PoppyMob e, Rig r) {
        Motion m = (Motion) e.clientMotion;
        if (m == null) { e.clientMotion = m = new Motion(r); m.lx = e.getX(); m.ly = e.getY(); m.lz = e.getZ(); m.lastYaw = e.yBodyRot; m.tick = e.tickCount; m.phase[0] = m.phase[1] = FAKE != 0 ? 0 : e.getId() * 1.7f; }
        if (e.statue()) { m.tick = e.tickCount; m.lx = e.getX(); m.ly = e.getY(); m.lz = e.getZ(); return m; }
        for (int i = 0; m.tick < e.tickCount && i < 3; i++) { m.step(e); m.tick = i == 2 ? e.tickCount : m.tick + 1; }
        return m;
    }
    static float at(float[] a, float pt) { return Mth.lerp(pt, a[0], a[1]); }
    private static void set(float[] a, float x) { a[0] = a[1]; a[1] = x; }

    /** Body rotation actually shown last frame (locomotion + attack), so limbs lag behind whatever the body does. */
    void sample(float x, float y, float z) { bx = x; by = y; bz = z; }

    private void step(PoppyMob e) {
        var d = rig.def; var rnd = e.getRandom();
        double dx = e.getX() - lx, dz = e.getZ() - lz, dy = e.getY() - ly; lx = e.getX(); ly = e.getY(); lz = e.getZ();
        float rad = e.yBodyRot * Mth.DEG_TO_RAD, fwd = (float) (-Math.sin(rad) * dx + Math.cos(rad) * dz), dist = (float) Math.sqrt(dx * dx + dz * dz);
        if (dist > 2) dist = fwd = 0; // teleport
        float signed = Math.abs(fwd) > dist * 0.3f ? Math.signum(fwd) * dist : dist;
        if (FAKE != 0) signed = Math.abs(FAKE) / 20f;
        boolean alive = e.getHealth() > 0;
        float nv = Mth.lerp(0.45f, v, signed * 20f), acc = nv - v; v = nv;
        float yaw = Mth.wrapDegrees(e.yBodyRot - lastYaw) * Mth.DEG_TO_RAD; lastYaw = e.yBodyRot;

        // stride: cadence follows leg length (pendulum) and speed; swing angle is whatever makes the foot track the ground
        float L = Math.max(0.12f, rig.legLen * d.scale / 16f), sv = Math.abs(v), root = Mth.sqrt(L);
        float hz = Mth.sqrt(d.gaitSpeed) * 0.72f / root * (1 + 0.35f * sv / root);
        float swing = sv < 0.05f ? 0 : (float) Math.asin(Mth.clamp(sv * Anim.duty(run[1]) / (2 * L * hz), 0, 0.7f));
        set(amp, Mth.lerp(0.35f, amp[1], alive ? swing : 0));
        set(run, Mth.lerp(0.2f, run[1], Mth.clamp((sv / root - 2.2f) / 3f, 0, 1)));
        boolean hunt = alive && (e.isAggressive() || FAKE < 0);
        set(chase, Mth.lerp(0.12f, chase[1], hunt ? 1 : 0));
        float before = phase[1], adv = sv < 0.05f ? 0 : Math.signum(v) * Mth.TWO_PI * hz / 20f;
        set(phase, before + adv);
        if (adv > 0 && amp[1] > 0.12f && e.onGround()) for (Rig.Leg l : rig.legs)
            if (Mth.floor((before + l.phase) / Mth.TWO_PI) != Mth.floor((before + adv + l.phase) / Mth.TWO_PI)) footfall(e, l);

        set(lean, Mth.clamp(Mth.lerp(0.25f, lean[1], -acc * 0.10f), -0.3f, 0.3f));
        set(bank, Mth.clamp(Mth.lerp(0.2f, bank[1], -yaw * sv * 0.25f), -0.28f, 0.28f));
        set(air, Mth.lerp(0.4f, air[1], e.onGround() || e.isInWater() || FAKE != 0 || e.isNoAi() ? 0 : 1));

        // flinch: a hit kicks the torso in a random direction; landing and heavy steps compress the body
        if (e.hurtTime > 0 && e.hurtTime == e.hurtDuration - 1) { vgx += 0.10f + rnd.nextFloat() * 0.08f; vgz += (rnd.nextFloat() - 0.5f) * 0.28f; }
        vgx += -0.3f * gx[1] - 0.38f * vgx; set(gx, gx[1] + vgx); vgz += -0.3f * gz[1] - 0.38f * vgz; set(gz, gz[1] + vgz);
        if (air[1] > 0.3f && e.onGround()) vsq -= Mth.clamp((float) -dy * 0.35f + 0.05f, 0.05f, 0.2f);
        vsq += -0.35f * squash[1] - 0.42f * vsq; set(squash, squash[1] + vsq);

        // idle glances
        if (--lookT <= 0) { lookT = 25 + rnd.nextInt(70); goalY = (rnd.nextFloat() - 0.5f) * 0.7f; goalX = (rnd.nextFloat() - 0.5f) * 0.22f; if (rnd.nextInt(3) == 0) goalY = goalX = 0; }
        boolean calm = alive && !hunt && !e.attacking() && !Anim.STILL;
        set(lookY, Mth.lerp(0.22f, lookY[1], calm ? goalY : 0)); set(lookX, Mth.lerp(0.22f, lookX[1], calm ? goalX : 0));

        // trailing parts: driven against the acceleration of whatever they hang from
        float px = bx - lbx, py = by - lby, pz = bz - lbz; lbx = bx; lby = by; lbz = bz;
        float bob = sv > 0.2f ? Mth.cos(2 * phase[1]) * amp[1] * 0.06f : 0, side = yaw * sv * 0.05f;
        for (int i = 0; i < pos.length; i++) {
            Rig.Loose l = rig.loose.get(i); float[] p = pos[i], o = old[i], w = vel[i];
            float dX = (acc * 0.07f * l.dirY + bob * (Math.abs(l.dirY) + l.dirZ) + (float) Mth.clamp(dy, -1, 1) * 0.25f * l.dirZ - px * 0.8f) * l.gain;
            float dY = (yaw * 0.9f * Math.max(0.25f, Math.abs(l.dirZ)) - py * 0.8f) * l.gain, dZ = (side * l.dirY - pz * 0.8f) * l.gain;
            for (int a = 0; a < 3; a++) {
                o[a] = p[a]; w[a] += (a == 0 ? dX : a == 1 ? dY : dZ) - l.k * p[a] - l.c * w[a];
                p[a] = Mth.clamp(p[a] + w[a], -0.8f, 0.8f);
            }
        }

        if (e.attacking() && d.attacks.size() > e.atk()) {
            var s = d.attacks.get(e.atk());
            if ((s.kind() == Atk.SLAM || s.kind() == Atk.STOMP) && e.atkTick() == s.wind() + 1) { ClientFx.shake(e.position(), 0.25f + 0.13f * d.h, 8 + d.h * 3); vsq -= 0.05f; }
            if (s.kind() == Atk.SCREAM && e.atkTick() == s.wind() + 1) ClientFx.shake(e.position(), 0.5f, 18);
        }
        if (e.deathTime == 24 && d.h >= 2f) { ClientFx.shake(e.position(), 0.12f * d.h, 6 + d.h * 3); dust(e, e.position(), 10 + (int) (d.h * 4), d.h * 0.4f); }
    }

    private void footfall(PoppyMob e, Rig.Leg l) {
        float h = rig.def.h;
        if (h < 2.4f || e.distanceToSqr(net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) > 40 * 40) return;
        float force = (h - 1.6f) * (0.5f + 0.5f * run[1]) / Math.max(1, rig.legs.size() / 2f);
        e.level().playLocalSound(e.getX(), e.getY(), e.getZ(), SoundEvents.RAVAGER_STEP, e.getSoundSource(), Mth.clamp(force * 0.22f, 0.12f, 0.9f), Mth.clamp(1.5f - h * 0.14f, 0.5f, 1.2f), false);
        float s = l.name.endsWith("L") ? -1 : 1, r = e.yBodyRot * Mth.DEG_TO_RAD, w = rig.def.w * 0.3f * s;
        dust(e, e.position().add(-Mth.cos(r) * w, 0, -Mth.sin(r) * w), 2 + (int) h, 0.18f * h * 0.5f);
        if (h >= 3.2f) { ClientFx.shake(e.position(), force * 0.05f, 5 + h * 1.6f); vsq -= 0.006f; }
    }
    private static void dust(PoppyMob e, net.minecraft.world.phys.Vec3 at, int n, float spread) {
        var st = e.level().getBlockState(BlockPos.containing(at.x, at.y - 0.2, at.z));
        if (st.getRenderShape() == RenderShape.INVISIBLE) return;
        var r = e.getRandom(); var p = new BlockParticleOption(ParticleTypes.BLOCK, st);
        for (int i = 0; i < n; i++) e.level().addParticle(p, at.x + (r.nextFloat() - 0.5) * 2 * spread, at.y + 0.1, at.z + (r.nextFloat() - 0.5) * 2 * spread, (r.nextFloat() - 0.5) * 0.3, 0.12 + r.nextFloat() * 0.1, (r.nextFloat() - 0.5) * 0.3);
    }

    /** Add the spring offsets to the pose. */
    void springs(Pose p, float pt, float amount) {
        for (int i = 0; i < pos.length; i++) { float[] a = p.g(rig.loose.get(i).name); for (int k = 0; k < 3; k++) a[k] += Mth.lerp(pt, old[i][k], pos[i][k]) * amount; }
    }
}
