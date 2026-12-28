package com.poppy.mod.client;

import com.poppy.mod.creature.CreatureDef;
import com.poppy.mod.creature.CreatureDef.Part;
import com.poppy.mod.creature.Faces;
import com.poppy.mod.creature.Shapes;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

/** Everything derived once per creature: baked meshes, limb chains, and which parts trail behind the motion. */
public final class Rig {
    static final class Node {
        final Part p; Node parent; final List<Node> kids = new ArrayList<>();
        final Mesh[] lod = new Mesh[3], art = new Mesh[3]; Mesh fur;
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
    float legLen = 8, height, tile;
    boolean biped;

    private static final Map<CreatureDef, Rig> CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    static Rig of(CreatureDef d) { return CACHE.computeIfAbsent(d, Rig::new); }
    /** Bake every creature in the background at startup, so first sight never stalls a frame. */
    public static void prebake() {
        Thread t = new Thread(() -> com.poppy.mod.creature.Creatures.ALL.forEach(Rig::of), "poppy-rig-bake");
        t.setDaemon(true); t.setPriority(Thread.MIN_PRIORITY); t.start();
    }

    Rig(CreatureDef d) {
        def = d;
        for (Part p : d.parts) {
            Node n = new Node(p); by.put(p.name, n);
            if (p.parent == null) roots.add(n); else { n.parent = by.get(p.parent); n.parent.kids.add(n); }
            if (n.parent != null) n.rest.set(n.parent.rest);
            n.rest.translate(p.px, p.py, p.pz).rotate(new Quaternionf().rotationZYX(p.rz, p.ry, p.rx));
            if (p.scl != 0) n.rest.scale(p.scl);
            n.inv.set(n.rest).invert();
            n.eye = p.name.matches("^(eye[WRBLR]?|iris|pupil|glint)[LR]?$");
            n.halo = p.glow && p.name.matches("^(eye|pupil|iris|core|light).*") && Math.max(p.w, p.h) < 9;
            height = Math.max(height, top(n));
        }
        for (Node n : by.values()) shape(n);
        List<Node> solid = by.values().stream().filter(n -> !n.p.glow && n.p.shape != Shapes.PATCH && n.p.w * n.p.h * n.p.d > 5).toList();
        do for (Node n : by.values()) bake(n, solid); while (cost() > CAP && thrift++ < 2);
        limbs();
    }

    /** Near-view vertices (all fur layers) a creature may use; busier ones are baked again with coarser small parts and fur cages. */
    private static final int CAP = 110_000;
    int thrift;
    /** Vertices in the near view; of the parts swapped in and out by Part.when only the heavier set counts. */
    int cost() {
        int[] v = new int[3]; for (Node n : by.values()) v[n.p.when] += ((n.art[0] == null ? 0 : n.art[0].v.length) + (n.fur == null ? n.lod[0].v.length : n.lod[1].v.length + n.fur.v.length * Mesh.SHELLS)) / Mesh.S;
        return v[0] + Math.max(v[1], v[2]);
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
        float min = p.shape == Shapes.TUBE ? 2 * girth(p) : Math.min(p.w, Math.min(p.h, p.d));
        float k = switch (p.mat) { case 1, 5, 6 -> 0.42f; case 2 -> 0.4f; case 3 -> 0.32f; case 4 -> 0.18f; default -> 0.3f; };
        n.r = p.shape != Shapes.BOX ? 0 : Math.min(k * min, 7f);
        n.x0 = p.cx - p.w / 2; n.x1 = p.cx + p.w / 2; n.y0 = p.cy - p.h / 2; n.y1 = p.cy + p.h / 2; n.z0 = p.cz - p.d / 2; n.z1 = p.cz + p.d / 2;
        boolean ground = p.name.matches("^(foot|shoe|boot|paw|hoof|toe|claw|tread|belly|pad).*");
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
            case 7 -> { n.spec = 0.13f; n.specPow = 16; n.rim = 0.35f; }
            case 9 -> n.rim = 0.4f;
            case 8 -> { n.rim = 0.6f; n.furLen = Mth.clamp(min * 0.2f, 0.45f, 1.9f); }
            default -> { n.spec = wet ? 0.6f : 0.16f; n.specPow = wet ? 64 : 16; }
        }
        if (p.glow) { n.spec = 0; n.rim = 0; }
        if (min < 1.6f) n.furLen = 0;
        if (p.fur >= 0) n.furLen = p.fur;
        if (p.shape == Shapes.PATCH || p.shape == Shapes.PRISM || p.glow) n.furLen = 0;
    }
    /** Largest radius of a tube part. */
    private static float girth(Part p) { float r = 0; for (int i = 3; i < p.geo.length; i += 4) if (p.geo[i] > r) r = p.geo[i]; return r; }

    /** Distance between this part's pivot and the rounded surface of its parent (0 if they already touch). */
    private static float gap(Node n) {
        Node b = n.parent; if (b == null || b.r == 0) return 0;
        Part p = n.p; float x = Math.max(0, Math.abs(p.px - b.p.cx) - (b.p.w / 2 - b.r)), y = Math.max(0, Math.abs(p.py - b.p.cy) - (b.p.h / 2 - b.r)), z = Math.max(0, Math.abs(p.pz - b.p.cz) - (b.p.d / 2 - b.r));
        return Mth.clamp(Mth.sqrt(x * x + y * y + z * z) - b.r, 0, b.r);
    }

    /** detail 0..2 = near..far, 3 = the coarser cage that carries fur. */
    private Mesh mesh(Node n, int detail) {
        Part p = n.p; float big = Math.max(p.w, Math.max(p.h, p.d)); int seed = Math.abs(p.name.hashCode() % 997), at = detail == 3 || detail == 0 && thrift > 0 && p.art == null && !p.name.matches("^(eye|pupil|iris).*") && big < height * 0.12f * thrift ? 1 : detail;
        switch (p.shape) {
            case Shapes.BALL: int[] k = p.art != null ? p.art.startsWith("head") ? n.kids.stream().anyMatch(q -> hollow(q) && q.p.geo[q.p.geo.length - 3] - q.p.geo[0] < 60) ? new int[]{14, 8, 3} : new int[]{8, 5, 2} : new int[]{5, 3, 1} : big > 20 ? new int[]{6, 3, 2} : big > 9 || p.name.equals("body") ? new int[]{4, 3, 1} : big > 4 ? new int[]{3, 2, 1} : new int[]{2, 1, 1}; Mesh ball = Mesh.ball(p.cx, p.cy, p.cz, p.w, p.h, p.d, detail == 3 ? Math.max(2, Math.min(4, k[0]) - thrift) : k[at], seed, tile).pear(p.cx, p.cy, p.cz, p.h, p.pear); for (Node c : n.kids) if (hollow(c)) ball.cut(p, c.p); return ball;
            case Shapes.TUBE: return Mesh.tube(p.geo, p.sqx, p.sqz, p.flat, p.mat == 9, at, seed, tile);
            case Shapes.PATCH: return Mesh.patch(n.parent.p, p.geo, p.cz, p.flat, at, hollow(n) ? p.bowl : 0);
            case Shapes.PRISM: return Mesh.prism(p.cx, p.cy, p.cz, p.d, p.flat, p.geo);
        }
        if (detail == 2) return Mesh.roundBox(p.cx - p.w / 2, p.cy - p.h / 2, p.cz - p.d / 2, p.cx + p.w / 2, p.cy + p.h / 2, p.cz + p.d / 2, 0, 0, 1e9f, seed, tile);
        return Mesh.roundBox(n.x0, n.y0, n.z0, n.x1, n.y1, n.z1, n.r, detail == 3 ? 1 : detail == 1 ? big > 2.5f ? 1 : 0 : big > 5f ? 2 : big > 1.1f ? 1 : 0, detail == 0 ? 5f : 9f, seed, tile);
    }

    private void bake(Node n, List<Node> all) {
        // only parts whose bounds come near this one can shade or bury it
        Vector3f c = n.rest.transformPosition(new Vector3f(n.p.cx, n.p.cy, n.p.cz)); float reach = radius(n) + Math.max(0.5f, height / 45f) * 4 + n.furLen;
        List<Node> solid = new ArrayList<>();
        for (Node s : all) if (s != n && s.rest.transformPosition(new Vector3f(s.p.cx, s.p.cy, s.p.cz)).distance(c) < reach + radius(s)) solid.add(s);
        tile = Mesh.TILE * Mth.clamp(height / 64f, 0.3f, 1f); // small toys keep fine strands instead of coarse blocks
        for (int i = 0; i < 3; i++) { n.lod[i] = mesh(n, i); occlude(n, n.lod[i], solid); if (n.p.art != null) n.art[i] = n.lod[i].paint(n.p, Faces.rect(n.p.art)); }
        if (n.furLen <= 0) return;
        n.fur = mesh(n, 3);
        occlude(n, n.fur, solid);
        boolean face = false;
        for (Node k : n.kids) face |= k.p.name.matches("^(eye|jaw|mouth|nose|snout|belly|zip).*") && k.p.pz + k.p.cz < n.p.cz;
        for (Node k : n.kids) if (k.p.shape == Shapes.PATCH || k.eye || k.p.name.matches("^(nose|tooth|teeth|lip|lid|zip|muzzle|snout).*")) for (int i = 0; i < n.fur.v.length; i += Mesh.S) { // clipped short around the features
            float[] f = n.fur.v;
            if (k.p.shape == Shapes.PATCH ? Shapes.under(n.p, k.p, f[i], f[i + 1], f[i + 2]) : inside(k, n.rest.transformPosition(f[i], f[i + 1], f[i + 2], new Vector3f()), n.furLen * 0.8f)) f[i + 9] = 0.08f;
        }
        if (face && n.p.shape == Shapes.BOX) for (int i = 0; i < n.fur.v.length; i += Mesh.S) if (n.fur.v[i + 5] < -0.4f) n.fur.v[i + 9] = 0.25f; // short nap under the face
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

    private static boolean hollow(Node n) { return n.p.bowl > 0 && n.p.when == 0 && n.parent != null && n.parent.p.shape == Shapes.BALL; }
    private static float radius(Node n) { Part p = n.p; return Mth.sqrt(p.w * p.w + p.h * p.h + p.d * p.d) / 2 * n.rest.getScale(new Vector3f()).x; }
    private static boolean inside(Node s, Vector3f world, float grow) {
        Vector3f v = s.inv.transformPosition(world, new Vector3f()); Part p = s.p;
        if (Math.abs(v.x - p.cx) >= p.w / 2 + grow || Math.abs(v.y - p.cy) >= p.h / 2 + grow || Math.abs(v.z - p.cz) >= p.d / 2 + grow) return false;
        if (p.shape == Shapes.BALL) { float y = (v.y - p.cy) / (p.h / 2 + grow), w = 1 - p.pear * y, x = (v.x - p.cx) / (p.w / 2 + grow) / w, z = (v.z - p.cz) / (p.d / 2 + grow) / w; return x * x + y * y + z * z < 1; }
        if (p.shape != Shapes.TUBE) return true;
        float[] g = p.geo; float X = v.x / p.sqx, Z = v.z / p.sqz;
        for (int i = 0; i + 7 < g.length; i += 4) {
            float dx = g[i + 4] - g[i], dy = g[i + 5] - g[i + 1], dz = g[i + 6] - g[i + 2], l = dx * dx + dy * dy + dz * dz; if (!(l >= 0)) continue;
            float t = l < 1e-6f ? 0 : Mth.clamp(((X - g[i]) * dx + (v.y - g[i + 1]) * dy + (Z - g[i + 2]) * dz) / l, 0, 1), r = Mth.lerp(t, g[i + 3], g[i + 7]) + grow, x = X - g[i] - dx * t, y = v.y - g[i + 1] - dy * t, z = Z - g[i + 2] - dz * t;
            if (r > 0 && x * x + y * y + z * z < r * r) return true;
        }
        return false;
    }

    /** Contact shadows: march a few steps off the surface in the rest pose and darken where another part is in the way. */
    private void occlude(Node n, Mesh m, List<Node> solid) {
        Vector3f w = new Vector3f(), nn = new Vector3f(), t = new Vector3f();
        float unit = Math.max(0.5f, height / 45f);
        List<Node> near = new ArrayList<>();
        for (Node s : solid) if (s != n && !(hollow(n) && s == n.parent)) near.add(s);
        for (int i = 0; i < m.v.length; i += Mesh.S) {
            if (n.p.glow) continue; float own = m.v[i + 8];
            n.rest.transformPosition(m.v[i], m.v[i + 1], m.v[i + 2], w); n.rest.transformDirection(m.v[i + 3], m.v[i + 4], m.v[i + 5], nn);
            float occ = 0;
            for (int k = 0; k < 3; k++) {
                t.set(nn).mul(unit * (k == 0 ? 0.6f : k == 1 ? 1.8f : 4f)).add(w); float wt = k == 0 ? 0.2f : k == 1 ? 0.17f : 0.11f;
                for (Node s : near) if (inside(s, t, 0)) { occ += wt; break; }
            }
            float up = nn.y / Math.max(1e-3f, nn.length()), hgt = Mth.clamp(w.y / Math.max(1, height), 0, 1);
            m.v[i + 8] = own * (1 - occ) * (0.93f + 0.07f * up) * (0.86f + 0.14f * Mth.sqrt(hgt));
        }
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
            else if (s.matches("^(tail|tongue|cable|wing|cape|curl|trunk|pendant|hang|skirt)[A-Za-z]*\\d*$")) loosen(n, 0.13f, 0.2f, 0.9f);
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
        for (Node k : n.kids) { Node c = lowest(k); float cy = corner(c, false); if (cy < y - 1e-3f) { y = cy; b = c; } }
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
