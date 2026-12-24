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
    static final int COLS = 8, ROWS = 4, SHELLS = 5;
    /** Model pixels covered by one atlas tile. */
    private static final float TILE = 32f;
    float[] v = new float[0];
    /** Vertices written since the renderer last reset it (drives adaptive level of detail). */
    static int emitted;

    int quads() { return v.length / S / 4; }

    /**
     * Rounded box: a cube grid whose outer ring is bent onto radius r, so normals are smooth and limbs read as capsules.
     * seg = steps per bevel, cell = target size of the flat interior quads (px).
     */
    static Mesh roundBox(float x0, float y0, float z0, float x1, float y1, float z1, float r, int seg, float cell, int seed) {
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
            float su = Math.min(1f, 2 * h[U] / TILE), sv = Math.min(1f, 2 * h[V] / TILE), bu = ou * (1 - su), bv = ov * (1 - sv);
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

    /** Depth of the front (-z) surface of a rounded box at (x,y); writes position and normal into out[0..5]. */
    static void front(float cx, float cy, float cz, float w, float h, float d, float r, float x, float y, float lift, float[] out) {
        float ix = Mth.clamp(x - cx, -(w / 2 - r), w / 2 - r), iy = Mth.clamp(y - cy, -(h / 2 - r), h / 2 - r);
        float dx = x - cx - ix, dy = y - cy - iy, l = Mth.sqrt(dx * dx + dy * dy), lim = r * 0.94f;
        if (l > lim) { dx *= lim / l; dy *= lim / l; l = lim; }
        float dz = -Mth.sqrt(Math.max(0, r * r - l * l)), inv = r < 1e-4f ? 0 : 1 / r;
        out[3] = dx * inv; out[4] = dy * inv; out[5] = r < 1e-4f ? -1 : dz * inv;
        out[0] = cx + ix + dx + out[3] * lift; out[1] = cy + iy + dy + out[4] * lift; out[2] = cz - (d / 2 - r) + dz + out[5] * lift;
    }

    void drop(java.util.function.IntPredicate hidden) {
        float[] w = new float[v.length]; int o = 0;
        for (int q = 0; q < v.length; q += 4 * S) if (!hidden.test(q)) { System.arraycopy(v, q, w, o, 4 * S); o += 4 * S; }
        v = Arrays.copyOf(w, o);
    }

    /** Per-draw surface settings. For fur, layers > 0 writes that many shells of the given length in one pass. */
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
        float R = (k.rgb >> 16 & 255) / 255f * k.bright, G = (k.rgb >> 8 & 255) / 255f * k.bright, B = (k.rgb & 255) / 255f * k.bright;
        int passes = Math.max(1, k.layers), stride = 9; float[] b = SCRATCH;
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
                if (k.rim > 0) { float e = 1 - Mth.clamp(NX * wx + NY * wy + NZ * wz, 0, 1); s *= 1 + k.rim * e * e * e; }
                b[o + 3] = NX; b[o + 4] = NY; b[o + 5] = NZ; b[o + 6] = Math.min(1, R * s + add); b[o + 7] = Math.min(1, G * s + add); b[o + 8] = Math.min(1, B * s + add);
            }
            for (int p = 0; p < passes; p++) {
                int step = k.layers == 0 ? 0 : k.layers >= SHELLS ? p : p * (SHELLS - 1) / k.layers;
                float h = (step + 1f) / SHELLS, push = k.layers == 0 ? 0 : k.length * h, sag = push * 0.45f * h, tu = (k.tile + step) % COLS, tv = (k.tile + step) / COLS;
                for (int c = 0; c < 4; c++) {
                    int i = q + c * S, o = c * stride; float X = b[o], Y = b[o + 1], Z = b[o + 2];
                    if (push > 0) { float f = push * v[i + 9], x = v[i + 3] * f, y = v[i + 4] * f - sag * v[i + 9], z = v[i + 5] * f; X += a0 * x + b0 * y + c0 * z; Y += a1 * x + b1 * y + c1 * z; Z += a2 * x + b2 * y + c2 * z; }
                    vc.vertex(X, Y, Z, b[o + 6], b[o + 7], b[o + 8], 1f, (tu + 0.004f + v[i + 6] * 0.992f) / COLS, (tv + 0.004f + v[i + 7] * 0.992f) / ROWS, ov, light, b[o + 3], b[o + 4], b[o + 5]);
                }
                emitted += 4;
            }
        }
    }
    /** Render thread only. */
    private static final float[] SCRATCH = new float[36];
}
