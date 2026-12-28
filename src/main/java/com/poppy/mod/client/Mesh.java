package com.poppy.mod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.Arrays;

/** A baked quad mesh in part space. Every material lives in one atlas, so a whole creature is a single draw batch. */
final class Mesh {
    /** Per vertex: position 3, normal 3, tile-local uv 2, baked shade (occlusion x gradient), fur length factor. */
    static final int S = 10;
    static final int COLS = 8, ROWS = 20, SHELLS = 5;
    /** Undoes the average darkening of each material tile, so model colours come out as written. */
    static final float[] BRIGHT = {1.1f, 1.22f, 1.18f, 1.12f, 1.2f, 1.22f, 1.22f, 1.3f, 1.25f, 1.3f};
    /** Atlas slot of a material; 8 and up sit in the free slots right of the fur layers. */
    static int furOf(int mat) { return (mat == 5 ? 2 : mat == 6 || mat == 8 ? 3 : 1) * COLS; }
    static int tileOf(int mat) { return mat < 8 ? mat : new int[]{14, 15, 22, 23, 30, 31}[mat - 8]; }
    /** Model pixels covered by one atlas tile on a full-size creature; Rig shrinks it for small ones. */
    static final float TILE = 32f;
    float[] v = new float[0];
    /** Vertices written since the renderer last reset it (drives adaptive level of detail). */
    static int emitted;

    int quads() { return v.length / S / 4; }

    /**
     * Rounded box: a cube grid whose outer ring is bent onto radius r, so normals are smooth and limbs read as capsules.
     * seg = steps per bevel, cell = target size of the flat interior quads (px).
     */
    static Mesh roundBox(float x0, float y0, float z0, float x1, float y1, float z1, float r, int seg, float cell, int seed, float tile) {
        float[] c = {(x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2}, h = {(x1 - x0) / 2, (y1 - y0) / 2, (z1 - z0) / 2};
        r = Math.min(r, Math.min(h[0], Math.min(h[1], h[2])));
        if (r < 0.06f || seg == 0) { r = 0; }
        float[][] g = {line(h[0], r, seg, cell), line(h[1], r, seg, cell), line(h[2], r, seg, cell)};
        float ou = Mth.frac(seed * 0.618034f), ov = Mth.frac(seed * 0.414214f);
        Mesh m = new Mesh();
        int n = 0;
        for (int a = 0; a < 3; a++) n += 2 * (g[(a + 1) % 3].length - 1) * (g[(a + 2) % 3].length - 1);
        m.v = new float[n * 4 * S];
        int o = 0;
        for (int axis = 0; axis < 3; axis++) for (int sg = -1; sg <= 1; sg += 2) {
            int U = axis == 0 ? 2 : 0, V = axis == 1 ? 2 : 1;
            float su = Math.min(1f, 2 * h[U] / tile), sv = Math.min(1f, 2 * h[V] / tile), bu = ou * (1 - su), bv = ov * (1 - sv);
            for (int i = 0; i + 1 < g[U].length; i++) for (int j = 0; j + 1 < g[V].length; j++)
                for (int k = 0; k < 4; k++) {
                    float[] p = new float[3];
                    p[axis] = sg * h[axis]; p[U] = g[U][i + (k == 1 || k == 2 ? 1 : 0)]; p[V] = g[V][j + (k >= 2 ? 1 : 0)];
                    float[] q = new float[3]; float l = 0;
                    for (int t = 0; t < 3; t++) { q[t] = p[t] - Mth.clamp(p[t], -(h[t] - r), h[t] - r); l += q[t] * q[t]; }
                    l = Mth.sqrt(l);
                    for (int t = 0; t < 3; t++) {
                        float nn = r == 0 ? (t == axis ? sg : 0) : q[t] / l;
                        m.v[o + t] = c[t] + (r == 0 ? p[t] : Mth.clamp(p[t], -(h[t] - r), h[t] - r) + nn * r);
                        m.v[o + 3 + t] = nn;
                    }
                    m.v[o + 6] = bu + su * (p[U] + h[U]) / (2 * h[U]); m.v[o + 7] = bv + sv * (p[V] + h[V]) / (2 * h[V]);
                    m.v[o + 8] = 1; m.v[o + 9] = 1;
                    o += S;
                }
        }
        return m;
    }

    /** Grid coordinates along one axis: bevel steps (equal angles), flat interior, bevel steps. */
    private static float[] line(float h, float r, int seg, float cell) {
        if (r == 0) return new float[]{-h, h};
        float in = h - r;
        int mid = in < 0.02f ? 0 : Mth.clamp(Math.round(2 * in / cell), 1, 6);
        float[] a = new float[2 * seg + mid + 1];
        for (int i = 0; i <= seg; i++) { float t = r * (float) Math.tan(Math.PI / 4 * i / seg); a[seg - i] = -in - t; a[seg + mid + i] = in + t; }
        for (int i = 1; i < mid; i++) a[seg + i] = -in + 2 * in * i / mid;
        return a;
    }

    /** Ellipsoid: a cube grid bent all the way to a sphere, then stretched. */
    static Mesh ball(float cx, float cy, float cz, float w, float h, float d, int seg, int seed, float tile) {
        float R = Math.max(w, Math.max(h, d)) / 2, sx = w / 2 / R, sy = h / 2 / R, sz = d / 2 / R;
        Mesh m = roundBox(-R, -R, -R, R, R, R, R, seg, 1e9f, seed, tile);
        for (int i = 0; i < m.v.length; i += S) {
            m.v[i] = cx + m.v[i] * sx; m.v[i + 1] = cy + m.v[i + 1] * sy; m.v[i + 2] = cz + m.v[i + 2] * sz;
            m.norm(i, m.v[i + 3] / sx, m.v[i + 4] / sy, m.v[i + 5] / sz);
        }
        return m;
    }
    /** Widens the bottom of a ball (see Part.pear); same formula as Shapes.surf. */
    Mesh pear(float cx, float cy, float cz, float h, float k) {
        if (k != 0) for (int i = 0; i < v.length; i += S) { float y = (v[i + 1] - cy) / h * 2, s = 1 - k * y, r = (v[i] - cx) * v[i + 3] + (v[i + 2] - cz) * v[i + 5]; v[i] = cx + (v[i] - cx) * s; v[i + 2] = cz + (v[i + 2] - cz) * s; norm(i, v[i + 3] / s, v[i + 4] + r * k / s * 2 / h, v[i + 5] / s); }
        return this;
    }
    private void norm(int i, float x, float y, float z) { float l = Mth.invSqrt(Math.max(1e-9f, x * x + y * y + z * z)); v[i + 3] = x * l; v[i + 4] = y * l; v[i + 5] = z * l; }

    /** Spline tubes (rows x,y,z,radius; a NaN row starts the next tube) with round or flat ends. detail 0 = finest. */
    static Mesh tube(float[] g, float sqx, float sqz, boolean flat, boolean twist, int detail, int seed, float tile) {
        float[] out = new float[0]; int n = g.length / 4, many = 1; for (int i = 0; i < n; i++) if (Float.isNaN(g[i * 4])) many++;
        for (int a = 0; a < n; ) {
            int b = a; while (b < n && !Float.isNaN(g[b * 4])) b++;
            if (b - a > 1) { float[] t = one(g, a, b - 1, flat, twist, detail, many >= 8, seed + a * 7, tile); int o = out.length; out = Arrays.copyOf(out, o + t.length); System.arraycopy(t, 0, out, o, t.length); }
            a = b + 1;
        }
        Mesh m = new Mesh(); m.v = out;
        if (sqx != 1 || sqz != 1) for (int i = 0; i < out.length; i += S) { out[i] *= sqx; out[i + 2] *= sqz; m.norm(i, out[i + 3] / sqx, out[i + 4], out[i + 5] / sqz); }
        return m;
    }
    /** many = one strand of a big bundle: cheaper rings. */
    private static float[] one(float[] g, int a, int b, boolean flat, boolean twist, int detail, boolean many, int seed, float tile) {
        int segs = b - a, sub = Mth.clamp(Math.round((detail == 0 ? many ? 6f : 56f : detail == 1 ? many ? 3f : 12f : 3f) / segs), 1, many && segs == 1 ? 1 : 5), skip = detail == 2 && segs > 12 ? 2 : 1;
        java.util.List<float[]> rings = new java.util.ArrayList<>(); // centre, radius, slope override (NaN = from neighbours)
        float big = 0;
        boolean loop = !flat && segs > 2 && way(new float[]{g[a * 4], g[a * 4 + 1], g[a * 4 + 2]}, new float[]{g[b * 4], g[b * 4 + 1], g[b * 4 + 2]})[3] < 1e-3f; int off = 0;
        if (loop) { float[] w = new float[(segs + 3) * 4]; System.arraycopy(g, (b - 1) * 4, w, 0, 4); System.arraycopy(g, a * 4, w, 4, (segs + 1) * 4); System.arraycopy(g, (a + 1) * 4, w, (segs + 2) * 4, 4); g = w; off = 1 - a; } // a closed ring: let the curve run on past its ends
        for (int i = a; i <= b; i += skip) for (int k = 0; k < (i == b ? 1 : sub); k++) { float[] c = new float[5]; com.poppy.mod.creature.Shapes.spline(g, 4, loop ? 0 : a, loop ? segs + 2 : b, i + off, k / (float) sub, c); c[3] = Math.max(0, c[3]); c[4] = Float.NaN; rings.add(c); big = Math.max(big, c[3]); }
        float[] first = rings.get(0), last = rings.get(rings.size() - 1); float[][] dir = loop ? new float[][]{way(rings.get(1), rings.get(rings.size() - 2)), way(rings.get(rings.size() - 2), rings.get(1))} : new float[][]{way(rings.get(1), first), way(rings.get(rings.size() - 2), last)};
        int head = 0, body = rings.size();
        for (int e = 0; e < 2; e++) { // close the ends: a dome, or a flat disc
            float[] c = e == 0 ? first : last; float r = c[3]; if (r < 0.02f || loop || twist && e == 0) continue;
            float[][] add = twist ? new float[][]{{0.5f, 0, 1e6f}} : flat ? new float[][]{{0, 1, 1e6f}, {0, 0, 1e6f}} : many ? new float[][]{{0.7f, 0.7f, 1f}, {1, 0, 1e6f}} : detail == 0 ? new float[][]{{0.5f, 0.866f, 0.577f}, {0.866f, 0.5f, 1.73f}, {1, 0, 1e6f}} : new float[][]{{0.75f, 0.66f, 1f}, {1, 0, 1e6f}};
            for (float[] q : add) { float[] k = {c[0] + dir[e][0] * r * q[0], c[1] + dir[e][1] * r * q[0], c[2] + dir[e][2] * r * q[0], r * q[1], e == 0 ? q[2] : -q[2]}; if (e == 0) { rings.add(0, k); head++; } else rings.add(k); }
        }
        int sides = (detail == 0 ? new int[]{16, 12, 8, 6} : detail == 1 ? new int[]{12, 8, 6, 4} : new int[]{6, 4, 4, 4})[Math.max(many ? 3 : 0, big > 4 ? 0 : big > 1.4f ? 1 : big > 0.5f ? 2 : 3)], R = rings.size();
        float[][] P = new float[R * (sides + 1)][]; org.joml.Vector3f T = new org.joml.Vector3f(), U = new org.joml.Vector3f(), W = new org.joml.Vector3f();
        float s = 0, su = Math.min(1, Mth.PI * big / tile), bu = Mth.frac(seed * 0.618034f) * (1 - su), bv = Mth.frac(seed * 0.414214f);
        for (int i = 0; i < R; i++) {
            float[] c = rings.get(i), p = rings.get(Math.max(0, i - 1)), q = rings.get(Math.min(R - 1, i + 1));
            if (i <= head) T.set(dir[0][0], dir[0][1], dir[0][2]).negate(); else if (i >= head + body - 1) T.set(dir[1][0], dir[1][1], dir[1][2]); else T.set(q[0] - p[0], q[1] - p[1], q[2] - p[2]);
            if (T.lengthSquared() < 1e-8f) T.set(0, 1, 0); T.normalize();
            if (i == 0) U.set(Math.abs(T.z) < 0.9f ? new org.joml.Vector3f(0, 0, 1) : new org.joml.Vector3f(1, 0, 0));
            U.sub(new org.joml.Vector3f(T).mul(U.dot(T))).normalize(); T.cross(U, W); // carry the frame along so the tube never twists
            float len = way(p, c)[3], span = len + way(c, q)[3]; s += len;
            float sl = Float.isNaN(c[4]) ? -(q[3] - p[3]) / Math.max(1e-3f, span) : -c[4], v = Mth.frac((s / tile + bv) / 2) * 2; if (v > 1) v = 2 - v; if (twist) v = Math.min(1, s / tile);
            for (int k = 0; k <= sides; k++) {
                float an = Mth.TWO_PI * k / sides, x = Mth.cos(an), y = Mth.sin(an), nx = U.x * x + W.x * y, ny = U.y * x + W.y * y, nz = U.z * x + W.z * y, l = Mth.invSqrt(1 + sl * sl), u = 2f * k / sides; if (u > 1) u = 2 - u; if (twist) u = (k * 0.1875f / sides - bu) / su;
                P[i * (sides + 1) + k] = new float[]{c[0] + nx * c[3], c[1] + ny * c[3], c[2] + nz * c[3], (nx + T.x * sl) * l, (ny + T.y * sl) * l, (nz + T.z * sl) * l, bu + su * u, v, 1, 1};
            }
        }
        float[] o = new float[(R - 1) * sides * 4 * S]; int at = 0;
        for (int i = 0; i + 1 < R; i++) for (int k = 0; k < sides; k++) for (int[] c : new int[][]{{0, 0}, {0, 1}, {1, 1}, {1, 0}}) { System.arraycopy(P[(i + c[0]) * (sides + 1) + k + c[1]], 0, o, at, S); at += S; }
        return o;
    }
    /** Unit direction from a to b, and the distance. */
    private static float[] way(float[] a, float[] b) { float x = b[0] - a[0], y = b[1] - a[1], z = b[2] - a[2], l = Mth.sqrt(x * x + y * y + z * z), i = l < 1e-6f ? 0 : 1 / l; return new float[]{x * i, y * i, z * i, l}; }

    /** Thin skin following the parent's surface between two curves (rows a,top,bottom): mouths, spots, belly panels. */
    static Mesh patch(com.poppy.mod.creature.CreatureDef.Part host, float[] g, float lift, boolean flat, int detail, float bowl) {
        int n = g.length / 3, sub = Mth.clamp((detail == 0 ? 12 : detail == 1 ? 9 : 4) / (n - 1), 1, 6), V = bowl > 0 ? detail == 0 ? 12 : detail == 1 ? 7 : 4 : detail == 0 ? 4 : detail == 1 ? 3 : 2, U; float[][] P; float[] c = new float[3], o = new float[6];
        float slack = lift * (detail == 0 ? 0.4f : 1); // flat facets cut through a curved host, so refine until the gap is below the lift
        for (int round = 0; ; round++) {
            U = (n - 1) * sub; P = new float[(U + 1) * (V + 1)][];
            for (int i = 0; i <= U; i++) { int k = Math.min(n - 2, i / sub); float t0 = (i - k * sub) / (float) sub; if (flat) for (int q = 0; q < 3; q++) c[q] = Mth.lerp(t0, g[k * 3 + q], g[k * 3 + 3 + q]); else com.poppy.mod.creature.Shapes.spline(g, 3, 0, n - 1, k, t0, c);
                for (int j = 0; j <= V; j++) { float t = j / (float) V; com.poppy.mod.creature.Shapes.surf(host, c[0], Mth.lerp(t, c[1], c[2]), lift * (1 + detail) + slack, o); P[i * (V + 1) + j] = new float[]{o[0], o[1], o[2], o[3], o[4], o[5], i / (float) U * 0.6f, t * 0.6f, 1, 1}; } }
            float su = 0, sv = 0;
            for (int i = 0; i <= U; i++) for (int j = 0; j <= V; j++) { float[] p = P[i * (V + 1) + j]; if (i < U) su = Math.max(su, gap(p, P[(i + 1) * (V + 1) + j])); if (j < V) sv = Math.max(sv, gap(p, P[i * (V + 1) + j + 1])); }
            if (round == 2 || detail == 2 || bowl > 0 || su < slack && sv < slack) break;
            if (su >= slack) sub *= 2; if (sv >= slack) V *= 2;
        }
        if (bowl > 0) { // push the sheet back into the head: steep at the rim, flat at the bottom
            for (int i = 0; i <= U; i++) for (int j = 0; j <= V; j++) { float x = 2f * i / U - 1, y = 2f * j / V - 1, e = (float) Math.pow((1 - x * x) * (1 - y * y), 0.4f); float[] p = P[i * (V + 1) + j]; p[0] -= (p[0] - host.cx) * 0.12f * e; p[2] += bowl * e; p[8] = 1 - 0.35f * e; }
            for (int i = 0; i <= U; i++) for (int j = 0; j <= V; j++) {
                float[] p = P[i * (V + 1) + j], a = P[Math.max(0, i - 1) * (V + 1) + j], b = P[Math.min(U, i + 1) * (V + 1) + j], d = P[i * (V + 1) + Math.max(0, j - 1)], e = P[i * (V + 1) + Math.min(V, j + 1)];
                org.joml.Vector3f w = new org.joml.Vector3f(b[0] - a[0], b[1] - a[1], b[2] - a[2]).cross(e[0] - d[0], e[1] - d[1], e[2] - d[2]); if (w.lengthSquared() < 1e-9f) continue; w.normalize(); if (w.z > 0) w.negate(); p[3] = w.x; p[4] = w.y; p[5] = w.z; }
        }
        Mesh m = new Mesh(); m.v = new float[U * V * 4 * S]; int at = 0;
        for (int i = 0; i < U; i++) for (int j = 0; j < V; j++) for (int[] q : new int[][]{{0, 0}, {1, 0}, {1, 1}, {0, 1}}) { System.arraycopy(P[(i + q[0]) * (V + 1) + j + q[1]], 0, m.v, at, S); at += S; }
        return m;
    }

    /** Height of the arc between two surface points above their chord. */
    private static float gap(float[] p, float[] q) { return Math.abs((q[0] - p[0]) * (q[3] - p[3]) + (q[1] - p[1]) * (q[4] - p[4]) + (q[2] - p[2]) * (q[5] - p[5])) / 8; }

    /** Puffy emblem: outline (x,y pairs, star-shaped around 0,0) domed to depth d at the middle, d*0.45 at the rim (flat = level faces). */
    static Mesh prism(float cx, float cy, float cz, float d, boolean flat, float[] g) {
        int n = g.length / 2; Mesh m = new Mesh(); m.v = new float[n * 3 * 4 * S]; int at = 0; float e = d * (flat ? 0.46f : 0.22f), lean = flat ? 0.08f : 0.45f;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n; float x0 = g[i * 2], y0 = g[i * 2 + 1], x1 = g[j * 2], y1 = g[j * 2 + 1], ox = y1 - y0, oy = x0 - x1, l = Mth.invSqrt(ox * ox + oy * oy); if (ox * (x0 + x1) + oy * (y0 + y1) < 0) l = -l; ox *= l; oy *= l;
            for (int sg = -1; sg <= 1; sg += 2) for (float[] q : new float[][]{{0, 0, d / 2}, {x0, y0, e}, {(x0 + x1) / 2, (y0 + y1) / 2, e}, {x1, y1, e}}) { put(m, at, cx + q[0], cy + q[1], cz + sg * q[2], ox * lean, oy * lean, sg); at += S; }
            for (float[] q : new float[][]{{x0, y0, -e}, {x1, y1, -e}, {x1, y1, e}, {x0, y0, e}}) { put(m, at, cx + q[0], cy + q[1], cz + q[2], ox, oy, 0); at += S; }
        }
        return m;
    }
    private static void put(Mesh m, int i, float x, float y, float z, float nx, float ny, float nz) { m.v[i] = x; m.v[i + 1] = y; m.v[i + 2] = z; m.norm(i, nx, ny, nz); m.v[i + 6] = 0.5f + x / TILE * 0.5f; m.v[i + 7] = 0.5f + y / TILE * 0.5f; m.v[i + 8] = 1; m.v[i + 9] = 1; }

    void drop(java.util.function.IntPredicate hidden) {
        float[] w = new float[v.length]; int o = 0;
        for (int q = 0; q < v.length; q += 4 * S) if (!hidden.test(q)) { System.arraycopy(v, q, w, o, 4 * S); o += 4 * S; }
        v = Arrays.copyOf(w, o);
    }

    /** Opens a hole where a hollow patch lies: quads under it go, those crossing its outline are pulled back to it. */
    Mesh cut(com.poppy.mod.creature.CreatureDef.Part host, com.poppy.mod.creature.CreatureDef.Part patch) {
        java.util.function.IntPredicate in = i -> com.poppy.mod.creature.Shapes.under(host, patch, v[i], v[i + 1], v[i + 2]);
        drop(q -> in.test(q) && in.test(q + S) && in.test(q + 2 * S) && in.test(q + 3 * S));
        float[] o = new float[6], g = patch.geo; int n = g.length / 3;
        for (int i = 0; i < v.length; i += S) if (in.test(i)) {
            float y = (v[i + 1] - host.cy) / host.h * 2, a = (float) Math.toDegrees(Math.atan2((v[i] - host.cx) / host.w, -(v[i + 2] - host.cz) / host.d)), b = (float) Math.toDegrees(Math.asin(Mth.clamp(y, -1, 1))); int k = 0;
            while (k < n - 2 && a > g[k * 3 + 3]) k++; float t = Mth.clamp((a - g[k * 3]) / Math.max(1e-4f, g[k * 3 + 3] - g[k * 3]), 0, 1), up = Mth.lerp(t, g[k * 3 + 1], g[k * 3 + 4]), lo = Mth.lerp(t, g[k * 3 + 2], g[k * 3 + 5]);
            float near = Math.min(up - b, b - lo), ta = a, tb = up - b < b - lo ? up : lo, cos = Mth.cos(b * Mth.DEG_TO_RAD); // nearest point of the outline: above, below, or an upright end
            for (int s = 0; s < g.length; s += g.length - 3) { float eb = Mth.clamp(b, g[s + 2], g[s + 1]), dist = (float) Math.hypot((a - g[s]) * cos, b - eb); if (dist < near) { near = dist; ta = g[s]; tb = eb; } }
            com.poppy.mod.creature.Shapes.surf(host, ta, tb, 0, o); System.arraycopy(o, 0, v, i, 6);
        }
        return this;
    }

    /** Splits off the quads a painting covers, with their uv pointing into its atlas cell: the front half of a ball (heads by angle, eyes straight on) or a whole patch. */
    Mesh paint(com.poppy.mod.creature.CreatureDef.Part p, float[] r) {
        Mesh m = new Mesh(); boolean head = p.art.startsWith("head"), ball = p.shape == com.poppy.mod.creature.Shapes.BALL;
        java.util.function.IntPredicate back = q -> { float z = 0; for (int k = 0; k < 4; k++) z += v[q + k * S + 2] - p.cz; return ball && z > -1e-3f * p.d; };
        m.v = v.clone(); m.drop(back); if (ball) drop(back.negate()); else v = new float[0];
        for (int i = 0; i < m.v.length; i += S) {
            float y = (m.v[i + 1] - p.cy) / p.h * 2, s = 1 - p.pear * y, x = (m.v[i] - p.cx) / p.w * 2 / s, z = (m.v[i + 2] - p.cz) / p.d * 2 / s, a = m.v[i + 6] / 0.6f, b = 1 - m.v[i + 7] / 0.6f, f = head ? Mth.clamp(-z * 2, 0, 1) : 1;
            if (ball && !head) { a = 0.5f + x * 0.5f; b = 0.5f + y * 0.5f; }
            if (head) {
                if (x * x + z * z < 1e-5f) { int q = i - i % (4 * S), k = 0; x = z = 0; for (; k < 4; k++) { x += m.v[q + k * S] - p.cx; z += (m.v[q + k * S + 2] - p.cz); } } // at the pole every angle meets
                a = 0.5f + (float) (Math.atan2(x, -z) / Math.PI); b = 0.5f + (float) (Math.asin(Mth.clamp(y, -1, 1)) / Math.PI);
            }
            if (ball) { m.v[i + 8] = Mth.lerp(0.65f * f, m.v[i + 8], 1); m.norm(i, m.v[i + 3], m.v[i + 4] + (head ? 0.22f * f : 0.6f), m.v[i + 5]); } // shadows are painted in; tip the normals up so faces catch the light, less and less towards the plain back of the skull
            else if (p.art.startsWith("teeth")) { m.v[i + 8] = 0.7f + 0.3f * m.v[i + 8]; m.norm(i, m.v[i + 3], m.v[i + 4] + 0.5f, m.v[i + 5]); }
            m.v[i + 6] = r[0] + r[2] * Mth.clamp(a, 0, 1); m.v[i + 7] = r[1] + r[3] * Mth.clamp(b, 0, 1);
        }
        return m;
    }

    /** Per-draw surface settings; tile -1 = the uv are already atlas coordinates (paintings). For fur, layers > 0 writes that many shells of the given length in one pass. */
    record Look(int tile, int rgb, float bright, float spec, int specPow, float rim, int layers, float length) {}

    /**
     * Transform on the CPU and write the quads. Highlights and velvet rim light are view dependent, so they are added here;
     * vanilla's entity shader supplies the diffuse term from the smooth normals. This is the hot loop: quads facing away are
     * rejected in part space before any vertex is transformed, and all fur layers share one transform.
     */
    void emit(PoseStack.Pose pose, VertexConsumer vc, Look k, int light, int ov) {
        if (v.length == 0) return;
        Matrix4f m = pose.pose(); Matrix3f n = pose.normal();
        float a0 = m.m00(), a1 = m.m01(), a2 = m.m02(), b0 = m.m10(), b1 = m.m11(), b2 = m.m12(), c0 = m.m20(), c1 = m.m21(), c2 = m.m22(), t0 = m.m30(), t1 = m.m31(), t2 = m.m32();
        float n0 = n.m00(), n1 = n.m01(), n2 = n.m02(), n3 = n.m10(), n4 = n.m11(), n5 = n.m12(), n6 = n.m20(), n7 = n.m21(), n8 = n.m22();
        org.joml.Vector3f eye = new Matrix4f(m).invertAffine().transformPosition(new org.joml.Vector3f());
        // one view direction per part is plenty for the highlight and rim terms
        float vx = v[0] - eye.x, vy = v[1] - eye.y, vz = v[2] - eye.z, wx = -(a0 * vx + b0 * vy + c0 * vz), wy = -(a1 * vx + b1 * vy + c1 * vz), wz = -(a2 * vx + b2 * vy + c2 * vz), il = Mth.invSqrt(wx * wx + wy * wy + wz * wz);
        wx *= il; wy *= il; wz *= il;
        float hx = wx + 0.18f, hy = wy + 0.72f, hz = wz + 0.5f; il = Mth.invSqrt(hx * hx + hy * hy + hz * hz); hx *= il; hy *= il; hz *= il;
        float top = Math.max(k.rgb >> 16 & 255, Math.max(k.rgb >> 8 & 255, k.rgb & 255)), br = Math.min(k.bright, 262f / Math.max(1, top)) / 255f; // clipping one channel would shift the hue
        float R = (k.rgb >> 16 & 255) * br, G = (k.rgb >> 8 & 255) * br, B = (k.rgb & 255) * br;
        float lim = 1.12f / Math.max(0.01f, top * br);
        float su = k.tile < 0 ? 1 : 0.992f / COLS, sv = k.tile < 0 ? 1 : 0.992f / ROWS; int passes = Math.max(1, k.layers), stride = 12; float[] b = SCRATCH;
        for (int p = 0; p < passes; p++) { // per fur layer: push, sag, brightness, atlas corner
            int step = k.layers == 0 ? 0 : k.layers >= SHELLS ? p : p * (SHELLS - 1) / k.layers;
            float h = (step + 1f) / SHELLS, push = k.layers == 0 ? 0 : k.length * h;
            SH[p * 5] = push; SH[p * 5 + 1] = push * 0.45f * h; SH[p * 5 + 2] = k.layers == 0 ? 1 : 0.7f + 0.5f * h; SH[p * 5 + 3] = k.tile < 0 ? 0 : ((k.tile + step) % COLS + 0.004f) / COLS; SH[p * 5 + 4] = k.tile < 0 ? 0 : ((k.tile + step) / COLS + 0.004f) / ROWS;
        }
        for (int q = 0; q < v.length; q += 4 * S) {
            int far = q + 2 * S; // opposite corners bound the quad's facing
            if ((eye.x - v[q]) * v[q + 3] + (eye.y - v[q + 1]) * v[q + 4] + (eye.z - v[q + 2]) * v[q + 5] < 0 && (eye.x - v[far]) * v[far + 3] + (eye.y - v[far + 1]) * v[far + 4] + (eye.z - v[far + 2]) * v[far + 5] < 0
                && (k.layers == 0 || (eye.x - v[q]) * (v[q + 3] + v[far + 3]) + (eye.y - v[q + 1]) * (v[q + 4] + v[far + 4]) + (eye.z - v[q + 2]) * (v[q + 5] + v[far + 5]) < -0.5f * Mth.sqrt(eye.distanceSquared(v[q], v[q + 1], v[q + 2])))) continue;
            for (int c = 0; c < 4; c++) {
                int i = q + c * S, o = c * stride; float x = v[i], y = v[i + 1], z = v[i + 2], nx = v[i + 3], ny = v[i + 4], nz = v[i + 5];
                b[o] = a0 * x + b0 * y + c0 * z + t0; b[o + 1] = a1 * x + b1 * y + c1 * z + t1; b[o + 2] = a2 * x + b2 * y + c2 * z + t2;
                float NX = n0 * nx + n3 * ny + n6 * nz, NY = n1 * nx + n4 * ny + n7 * nz, NZ = n2 * nx + n5 * ny + n8 * nz, len = NX * NX + NY * NY + NZ * NZ;
                if (len > 1.05f || len < 0.95f) { len = Mth.invSqrt(len); NX *= len; NY *= len; NZ *= len; }
                float s = v[i + 8], add = 0;
                if (k.spec > 0) { float d = NX * hx + NY * hy + NZ * hz; if (d > 0.6f) { for (int e = k.specPow; e > 1; e >>= 1) d *= d; add = d * k.spec; } }
                if (k.rim > 0) { float e = 1 - Mth.clamp(NX * wx + NY * wy + NZ * wz, 0, 1); s = Math.min(s * (1 + k.rim * e * e * e), lim); }
                if (k.layers > 0) { float f = v[i + 9]; b[o + 9] = (a0 * nx + b0 * ny + c0 * nz) * f; b[o + 10] = (a1 * nx + b1 * ny + c1 * nz) * f; b[o + 11] = (a2 * nx + b2 * ny + c2 * nz) * f; }
                b[o + 3] = NX; b[o + 4] = NY; b[o + 5] = NZ; b[o + 6] = Math.min(1, R * s + add); b[o + 7] = Math.min(1, G * s + add); b[o + 8] = Math.min(1, B * s + add);
            }
            for (int p = 0; p < passes; p++) {
                float push = SH[p * 5], sag = SH[p * 5 + 1], root = SH[p * 5 + 2], tu = SH[p * 5 + 3], tv = SH[p * 5 + 4];
                for (int c = 0; c < 4; c++) {
                    int i = q + c * S, o = c * stride; float X = b[o], Y = b[o + 1], Z = b[o + 2];
                    if (push > 0) { float f = sag * v[i + 9]; X += push * b[o + 9] - b0 * f; Y += push * b[o + 10] - b1 * f; Z += push * b[o + 11] - b2 * f; }
                    vc.vertex(X, Y, Z, Math.min(1, b[o + 6] * root), Math.min(1, b[o + 7] * root), Math.min(1, b[o + 8] * root), 1f, tu + v[i + 6] * su, tv + v[i + 7] * sv, ov, light, b[o + 3], b[o + 4], b[o + 5]);
                }
                emitted += 4;
            }
        }
    }
    /** Render thread only. */
    private static final float[] SCRATCH = new float[48], SH = new float[SHELLS * 5];
}
