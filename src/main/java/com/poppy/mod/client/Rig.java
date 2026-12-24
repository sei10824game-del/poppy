package com.poppy.mod.client;

import com.poppy.mod.creature.CreatureDef;
import com.poppy.mod.creature.CreatureDef.Part;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

/** Everything derived once per creature: baked meshes, limb chains, and which parts trail behind the motion. */
public final class Rig {
    static final class Node {
        final Part p; Node parent; final List<Node> kids = new ArrayList<>();
        final Mesh[] lod = new Mesh[3]; Mesh fur;
        /** Curved decal: 9 floats per vertex (pos, normal, uv, shade); null = flat plate. */
        float[] decal;
        float r, furLen, spec, rim; int specPow = 1;
        float x0, y0, z0, x1, y1, z1;
        boolean eye, halo;
        final Matrix4f rest = new Matrix4f(), inv = new Matrix4f();
        Node(Part p) { this.p = p; }
    }
    static final class Leg { String name, shin, foot; float phase, amp; Node[] chain; float len, restY; Vector3f end; }
    static final class Arm { String name, fore; float side; }
    /** A trailing part: which way it hangs and how loose it is. */
    static final class Loose { String name; float dirY, dirZ, k, c, gain; }

    final CreatureDef def;
    final List<Node> roots = new ArrayList<>();
    final Map<String, Node> by = new LinkedHashMap<>();
    final List<Leg> legs = new ArrayList<>();
    final List<Arm> arms = new ArrayList<>();
    final List<Loose> loose = new ArrayList<>();
    final List<String> chain = new ArrayList<>();
    /** Mean leg length (px) and model height (px). */
    float legLen = 8, height;
    boolean biped;

    private static final Map<CreatureDef, Rig> CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    static Rig of(CreatureDef d) { return CACHE.computeIfAbsent(d, Rig::new); }
    /** Bake every creature in the background at startup, so first sight never stalls a frame. */
    public static void prebake() {
        Thread t = new Thread(() -> com.poppy.mod.creature.Creatures.ALL.forEach(Rig::of), "poppy-rig-bake");
        t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
    }

    private Rig(CreatureDef d) {
        def = d;
        for (Part p : d.parts) {
            Node n = new Node(p); by.put(p.name, n);
            if (p.parent == null) roots.add(n); else { n.parent = by.get(p.parent); n.parent.kids.add(n); }
            if (n.parent != null) n.rest.set(n.parent.rest);
            n.rest.translate(p.px, p.py, p.pz).rotate(new Quaternionf().rotationZYX(p.rz, p.ry, p.rx));
            if (p.scl != 0) n.rest.scale(p.scl);
            n.inv.set(n.rest).invert();
            n.eye = p.name.matches("^(eye[WRBLR]?|iris|pupil|glint)[LR]?$");
            n.halo = p.glow && p.decal == null && p.name.matches("^(eye|pupil|iris|core|light).*") && Math.max(p.w, p.h) < 9;
            height = Math.max(height, top(n));
        }
        for (Node n : by.values()) shape(n);
        List<Node> solid = by.values().stream().filter(n -> n.p.decal == null && !n.p.glow && n.p.w * n.p.h * n.p.d > 5).toList();
        for (Node n : by.values()) if (n.p.decal == null) bake(n, solid); else bend(n);
        limbs();
    }

    private static float top(Node n) { return corner(n, true); }
    private static float corner(Node n, boolean max) {
        float best = max ? -1e9f : 1e9f; Vector3f v = new Vector3f(); Part p = n.p;
        for (int i = 0; i < 8; i++) { n.rest.transformPosition(p.cx + ((i & 1) - .5f) * p.w, p.cy + ((i >> 1 & 1) - .5f) * p.h, p.cz + ((i >> 2) - .5f) * p.d, v); best = max ? Math.max(best, v.y) : Math.min(best, v.y); }
        return best;
    }

    /** Bevel radius, surface response and joint overlap from the part's material and proportions. */
    private void shape(Node n) {
        Part p = n.p;
        float min = Math.min(p.w, Math.min(p.h, p.d));
        float k = switch (p.mat) { case 1, 5, 6 -> 0.42f; case 2 -> 0.4f; case 3 -> 0.32f; case 4 -> 0.18f; default -> 0.3f; };
        for (Node c : n.kids) if (c.p.decal != null) k = Math.min(k, 0.3f); // keep the printed face mostly flat
        n.r = p.decal != null ? 0 : Math.min(k * min, 7f);
        n.x0 = p.cx - p.w / 2; n.x1 = p.cx + p.w / 2; n.y0 = p.cy - p.h / 2; n.y1 = p.cy + p.h / 2; n.z0 = p.cz - p.d / 2; n.z1 = p.cz + p.d / 2;
        boolean ground = p.name.matches("^(foot|shoe|boot|paw|hoof|toe|claw|tread|belly|pad|decal).*");
        if (n.r > 0.2f && !ground && (p.parent != null || p.name.matches("^(leg|body|torso).*"))) {
            // rounding pulls a box away from its neighbour, so grow the end that sits on the pivot back into the joint
            float ax = Math.abs(p.cx) / p.w, ay = Math.abs(p.cy) / p.h, az = Math.abs(p.cz) / p.d, e = n.r * (p.name.matches("^(leg|arm|fore|shin|limb|seg|neck|tail).*") ? 0.95f : 0.6f) + gap(n);
            if (ay >= ax && ay >= az && ay > 0.3f) { if (p.cy < 0) n.y1 += e; else n.y0 -= e; }
            else if (ax >= az && ax > 0.3f) { if (p.cx < 0) n.x1 += e; else n.x0 -= e; }
            else if (az > 0.3f) { if (p.cz < 0) n.z1 += e; else n.z0 -= e; }
        }
        boolean wet = p.name.matches("^(eye|pupil|iris|nose|tongue|tooth|fang|glint|btn|button).*");
        switch (p.mat) {
            case 1 -> { n.rim = 0.55f; n.furLen = Mth.clamp(min * 0.1f, 0.3f, 1.1f); }
            case 5 -> { n.rim = 0.6f; n.furLen = Mth.clamp(min * 0.2f, 0.45f, 1.9f); }
            case 6 -> { n.rim = 0.4f; n.furLen = Mth.clamp(min * 0.07f, 0.3f, 0.7f); }
            case 2 -> n.rim = 0.45f;
            case 3 -> { n.spec = 0.38f; n.specPow = 32; }
            case 4 -> { n.spec = 0.5f; n.specPow = 16; }
            default -> { n.spec = wet ? 0.6f : 0.16f; n.specPow = wet ? 64 : 16; }
        }
        if (p.glow) { n.spec = 0; n.rim = 0; }
        if (min < 1.6f) n.furLen = 0;
    }

    /** Distance between this part's pivot and the rounded surface of its parent (0 if they already touch). */
    private static float gap(Node n) {
        Node b = n.parent; if (b == null || b.r == 0) return 0;
        Part p = n.p; float x = Math.max(0, Math.abs(p.px - b.p.cx) - (b.p.w / 2 - b.r)), y = Math.max(0, Math.abs(p.py - b.p.cy) - (b.p.h / 2 - b.r)), z = Math.max(0, Math.abs(p.pz - b.p.cz) - (b.p.d / 2 - b.r));
        return Mth.clamp(Mth.sqrt(x * x + y * y + z * z) - b.r, 0, b.r);
    }

    private void bake(Node n, List<Node> solid) {
        Part p = n.p;
        float big = Math.max(p.w, Math.max(p.h, p.d)), r = n.r;
        int seed = Math.abs(p.name.hashCode() % 997);
        n.lod[0] = Mesh.roundBox(n.x0, n.y0, n.z0, n.x1, n.y1, n.z1, r, big > 5f ? 2 : big > 1.1f ? 1 : 0, 5f, seed);
        n.lod[1] = Mesh.roundBox(n.x0, n.y0, n.z0, n.x1, n.y1, n.z1, r, big > 2.5f ? 1 : 0, 9f, seed);
        n.lod[2] = Mesh.roundBox(p.cx - p.w / 2, p.cy - p.h / 2, p.cz - p.d / 2, p.cx + p.w / 2, p.cy + p.h / 2, p.cz + p.d / 2, 0, 0, 1e9f, seed);
        for (Mesh m : n.lod) occlude(n, m, solid);
        if (n.furLen <= 0) return;
        n.fur = Mesh.roundBox(n.x0, n.y0, n.z0, n.x1, n.y1, n.z1, r, 1, 9f, seed);
        occlude(n, n.fur, solid);
        boolean face = false;
        for (Node c : n.kids) face |= c.p.decal != null || c.p.name.matches("^(eye|jaw|mouth|nose|snout|belly|zip).*") && c.p.pz + c.p.cz < p.cz;
        if (face) for (int i = 0; i < n.fur.v.length; i += Mesh.S) if (n.fur.v[i + 5] < -0.4f) n.fur.v[i + 9] = 0.25f; // short nap under the face
        Vector3f t = new Vector3f();
        n.fur.drop(q -> { // strands buried in a neighbouring part are never seen
            for (Node s : solid) if (s != n) {
                boolean in = true;
                for (int k = 0; k < 4 && in; k++) { n.rest.transformPosition(n.fur.v[q + k * Mesh.S], n.fur.v[q + k * Mesh.S + 1], n.fur.v[q + k * Mesh.S + 2], t); in = inside(s, t, -0.5f); }
                if (in) return true;
            }
            return false;
        });
    }

    private static boolean inside(Node s, Vector3f world, float grow) {
        Vector3f v = s.inv.transformPosition(world, new Vector3f()); Part p = s.p;
        return Math.abs(v.x - p.cx) < p.w / 2 + grow && Math.abs(v.y - p.cy) < p.h / 2 + grow && Math.abs(v.z - p.cz) < p.d / 2 + grow;
    }

    /** Contact shadows: march a few steps off the surface in the rest pose and darken where another part is in the way. */
    private void occlude(Node n, Mesh m, List<Node> solid) {
        Vector3f w = new Vector3f(), nn = new Vector3f(), t = new Vector3f();
        float unit = Math.max(0.5f, height / 45f);
        List<Node> near = new ArrayList<>();
        for (Node s : solid) if (s != n) near.add(s);
        for (int i = 0; i < m.v.length; i += Mesh.S) {
            if (n.p.glow) continue;
            n.rest.transformPosition(m.v[i], m.v[i + 1], m.v[i + 2], w); n.rest.transformDirection(m.v[i + 3], m.v[i + 4], m.v[i + 5], nn);
            float occ = 0;
            for (int k = 0; k < 3; k++) {
                t.set(nn).mul(unit * (k == 0 ? 0.6f : k == 1 ? 1.8f : 4f)).add(w); float wt = k == 0 ? 0.2f : k == 1 ? 0.17f : 0.11f;
                for (Node s : near) if (inside(s, t, 0)) { occ += wt; break; }
            }
            float up = nn.y / Math.max(1e-3f, nn.length()), hgt = Mth.clamp(w.y / Math.max(1, height), 0, 1);
            m.v[i + 8] = (1 - occ) * (0.93f + 0.07f * up) * (0.86f + 0.14f * Mth.sqrt(hgt));
        }
    }

    /** Wrap a printed plate (face, chest) around the rounded box it sits on instead of floating flat in front of it. */
    private void bend(Node n) {
        Part p = n.p; Node b = n.parent;
        if (b == null || b.p.decal != null || p.rx != 0 || p.ry != 0 || p.rz != 0) return;
        float lift = b.z0 - (p.pz + p.cz - p.d / 2);
        if (lift < -0.3f || lift > 1.4f) return;
        lift = Math.max(0.05f, lift) * 0.6f + (b.furLen > 0 ? b.furLen * 0.25f + 0.04f : 0);
        int N = 10; float[] g = new float[(N + 1) * (N + 1) * 9], o = new float[6];
        for (int j = 0; j <= N; j++) for (int i = 0; i <= N; i++) {
            float u = i / (float) N, v = j / (float) N;
            Mesh.front((b.x0 + b.x1) / 2, (b.y0 + b.y1) / 2, (b.z0 + b.z1) / 2, b.x1 - b.x0, b.y1 - b.y0, b.z1 - b.z0, b.r, p.px + p.cx + (u - .5f) * p.w, p.py + p.cy + (v - .5f) * p.h, lift, o);
            int k = (j * (N + 1) + i) * 9;
            g[k] = o[0] - p.px; g[k + 1] = o[1] - p.py; g[k + 2] = o[2] - p.pz; g[k + 3] = o[3]; g[k + 4] = o[4]; g[k + 5] = o[5]; g[k + 6] = 1 - u; g[k + 7] = 1 - v; g[k + 8] = 1;
        }
        n.decal = new float[N * N * 4 * 9];
        int q = 0;
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) for (int[] c : new int[][]{{1, 0}, {0, 0}, {0, 1}, {1, 1}}) { System.arraycopy(g, ((j + c[1]) * (N + 1) + i + c[0]) * 9, n.decal, q, 9); q += 9; }
    }

    private void limbs() {
        for (Node n : by.values()) {
            Part p = n.p; String s = p.name;
            if (s.contains("_")) continue;
            boolean under = false; for (Node a = n.parent; a != null; a = a.parent) for (Leg l : legs) under |= l.name.equals(a.p.name);
            if (!under && s.matches("^(leg|arm|limb\\d+|hind)[A-Z]?[LR]$")) {
                Node low = lowest(n);
                boolean walks = p.walkAmp != 0 || s.startsWith("leg") || s.startsWith("limb");
                if (walks && corner(low, false) < height * 0.14f + 1) {
                    Leg l = new Leg(); l.name = s; l.amp = p.walkAmp != 0 ? p.walkAmp / 0.8f : 0.8f;
                    boolean back = s.matches(".*[B-D][LR]$");
                    l.phase = p.walkAmp != 0 ? p.walkPhase : (s.endsWith("R") ? Mth.PI : 0) + (back ? Mth.PI : 0);
                    List<Node> c = new ArrayList<>();
                    for (Node a = low; a != null; a = a.parent) c.add(0, a);
                    l.chain = c.toArray(new Node[0]);
                    for (Node a : c) { if (a.p.name.startsWith("shin")) l.shin = a.p.name; if (a.p.name.matches("^(foot|paw|shoe).*")) l.foot = a.p.name; }
                    l.end = new Vector3f(low.p.cx, low.p.cy - low.p.h / 2, low.p.cz);
                    l.restY = low.rest.transformPosition(l.end, new Vector3f()).y;
                    l.len = Math.max(1.5f, n.rest.transformPosition(new Vector3f()).y - l.restY);
                    legs.add(l); continue;
                }
            }
            if (s.matches("^arm\\d?[LR]$")) {
                Arm a = new Arm(); a.name = s; a.side = s.endsWith("L") ? -1 : 1;
                for (Node k : n.kids) if (k.p.name.matches("^fore(arm)?[LR]$")) a.fore = k.p.name;
                arms.add(a);
                if (a.fore != null) loosen(by.get(a.fore), 0.3f, 0.42f, 0.35f);
            }
            if (s.matches("^seg\\d+$")) chain.add(s);
            if (s.matches("^(ear|hair|pony|braid|anten|fringe|tassel|bowTail|crown|plume|mane)[A-Za-z]*\\d*$")) loosen(n, 0.2f, 0.2f, 0.75f);
            else if (s.matches("^(tail|tongue|cable|wing|cape|curl)[A-Za-z]*\\d*$")) loosen(n, 0.13f, 0.2f, 0.9f);
            else if (s.matches("^(hand)[LR]$")) loosen(n, 0.35f, 0.4f, 0.3f);
            else if (s.equals("head")) loosen(n, 0.34f, 0.45f, 0.22f);
        }
        if (!legs.isEmpty()) { legLen = 0; for (Leg l : legs) legLen += l.len / legs.size(); }
        biped = legs.size() == 2 && by.containsKey("body");
    }
    private void loosen(Node n, float k, float c, float gain) {
        Loose l = new Loose(); Part p = n.p; float m = Math.max(1e-3f, Math.max(Math.abs(p.cx), Math.max(Math.abs(p.cy), Math.abs(p.cz))));
        l.name = p.name; l.dirY = p.cy / m; l.dirZ = p.cz / m; l.k = k; l.c = c; l.gain = gain; loose.add(l);
    }
    private static Node lowest(Node n) {
        Node b = n; float y = corner(n, false);
        for (Node k : n.kids) if (k.p.decal == null) { Node c = lowest(k); float cy = corner(c, false); if (cy < y - 1e-3f) { y = cy; b = c; } }
        return b;
    }

    /** How far the model must be shifted so its lowest foot stays on the floor for this pose (px, + = up). */
    float ground(Pose pose) {
        float low = 1e9f; Matrix4f m = new Matrix4f(); Vector3f v = new Vector3f(); Quaternionf q = new Quaternionf();
        for (Leg l : legs) {
            m.identity();
            for (Node n : l.chain) { float[] a = pose.g(n.p.name); m.translate(n.p.px + a[3], n.p.py + a[4], n.p.pz + a[5]).rotate(q.rotationZYX(a[2], a[1], a[0])).scale(a[6], a[7], a[8]); }
            low = Math.min(low, m.transformPosition(l.end, v).y - l.restY);
        }
        return legs.isEmpty() ? 0 : -low;
    }
}
